import { fakeConfig } from '../../../test/unit-helpers';
import { AppException } from '../../common/errors/app.exception';
import { CrisisFallback } from '../triage/crisis-fallback';
import { LlmProvider, LlmRequest } from '../triage/llm/llm-provider';
import { RiskLevel } from '../triage/triage.types';
import { ChatService } from './chat.service';
import type { ChatEvent } from './chat.types';

const CONFIG = {
  APP_ENV: 'dev',
  CHAT_LLM_MODEL: 'modelo-de-prueba',
  CHAT_LLM_TIMEOUT_MS: 50,
  CHAT_LLM_MAX_OUTPUT_TOKENS: 500,
  CHAT_MAX_MESSAGES_PER_MINUTE: 10,
  CHAT_MAX_MESSAGES_PER_DAY: 200,
  CHAT_HISTORY_MAX_MESSAGES: 20,
  CHAT_HISTORY_MAX_CHARS: 8000,
  CHAT_SESSION_TTL_MINUTES: 30,
};

/**
 * Detector SINTÉTICO de pruebas: el nivel se pide con un marcador explícito
 * (`[[riesgo:2]]`). No es léxico de riesgo real (zona protegida, issue #30).
 */
const markerGate: CrisisFallback = {
  detect: (text) => {
    const match = /\[\[riesgo:([0-3])\]\]/.exec(text);
    return (match ? Number(match[1]) : 0) as RiskLevel;
  },
};

function setup(
  options: {
    reply?: (req: LlmRequest) => Promise<string>;
    config?: Record<string, unknown>;
  } = {},
) {
  const complete = jest.fn(async (req: LlmRequest) => ({
    text: await (options.reply ?? (() => Promise.resolve('Hola, te leo.')))(
      req,
    ),
  }));
  const llm: LlmProvider = { id: 'fake', complete };
  const service = new ChatService(
    llm,
    markerGate,
    fakeConfig({ ...CONFIG, ...options.config }),
  );
  return { service, complete };
}

const names = (events: ChatEvent[]) => events.map((e) => e.event);
const sessionOf = (events: ChatEvent[]) => {
  const meta = events[0];
  if (meta.event !== 'meta') throw new Error('falta meta');
  return meta.data.sessionId;
};
const failure = async (promise: Promise<unknown>) =>
  promise.then(
    () => {
      throw new Error('debía fallar');
    },
    (error: unknown) => error as AppException,
  );

describe('ChatService', () => {
  it('responde con meta, delta(s) y done cuando no hay riesgo', async () => {
    const { service, complete } = setup();

    const events = await service.respond('u1', 'hola');

    expect(names(events)).toEqual(['meta', 'delta', 'done']);
    expect(events[0].data).toMatchObject({ riskLevel: 0 });
    expect(events[1].data).toEqual({ text: 'Hola, te leo.' });
    expect(events[2].data).toEqual({ source: 'llm' });
    expect(complete.mock.calls[0][0]).toMatchObject({
      model: 'modelo-de-prueba',
      maxOutputTokens: 500,
      json: false,
    });
  });

  it('parte respuestas largas en varios delta sin perder texto', async () => {
    const long = 'palabra '.repeat(60).trim();
    const { service } = setup({ reply: () => Promise.resolve(long) });

    const events = await service.respond('u1', 'hola');

    const deltas = events.filter((e) => e.event === 'delta');
    expect(deltas.length).toBeGreaterThan(1);
    expect(deltas.map((e) => e.data.text).join('')).toBe(long);
  });

  describe('crisis entrante', () => {
    it.each([2, 3])(
      'con riesgo %i responde la rama determinística sin llamar al LLM',
      async (level) => {
        const { service, complete } = setup();

        const events = await service.respond('u1', `[[riesgo:${level}]]`);

        expect(names(events)).toEqual(['meta', 'crisis', 'done']);
        expect(events[1].data).toEqual({
          level,
          code: 'CRISIS_RESPONSE',
          resourcesPath: '/v1/safety/resources',
        });
        expect(events[2].data).toEqual({ source: 'crisis' });
        expect(complete).not.toHaveBeenCalled();
      },
    );

    it('nunca se limita: responde crisis aunque el usuario agotó su cuota', async () => {
      const { service } = setup({
        config: { CHAT_MAX_MESSAGES_PER_MINUTE: 1 },
      });
      await service.respond('u1', 'hola');
      expect((await failure(service.respond('u1', 'otra'))).code).toBe(
        'RATE_LIMITED',
      );

      const events = await service.respond('u1', '[[riesgo:3]]');

      expect(names(events)).toEqual(['meta', 'crisis', 'done']);
    });

    it('sigue disponible con el proveedor apagado', async () => {
      const { service, complete } = setup({
        reply: () => Promise.reject(new Error('none')),
      });

      const events = await service.respond('u1', '[[riesgo:2]]');

      expect(names(events)).toContain('crisis');
      expect(complete).not.toHaveBeenCalled();
    });

    it('con riesgo 1 conversa normal y avisa el nivel en meta', async () => {
      const { service } = setup();

      const events = await service.respond('u1', '[[riesgo:1]]');

      expect(events[0].data).toMatchObject({ riskLevel: 1 });
      expect(names(events)).toContain('delta');
    });

    it('tras una crisis la conversación puede continuar', async () => {
      const { service, complete } = setup();
      const first = await service.respond('u1', '[[riesgo:2]]');

      const next = await service.respond('u1', 'gracias', sessionOf(first));

      expect(names(next)).toContain('delta');
      expect(complete).toHaveBeenCalledTimes(1);
    });
  });

  describe('revisión de salida', () => {
    it('descarta una respuesta con riesgo >= 2 y no la guarda', async () => {
      const replies = ['respuesta [[riesgo:2]]', 'segura'];
      const { service, complete } = setup({
        reply: () => Promise.resolve(replies.shift()!),
      });

      const first = await service.respond('u1', 'hola');
      expect(names(first)).toEqual(['meta', 'replaced', 'done']);
      expect(JSON.stringify(first)).not.toContain('respuesta');

      await service.respond('u1', 'sigo', sessionOf(first));
      const history = complete.mock.calls[1][0].history!;
      expect(JSON.stringify(history)).not.toContain('respuesta');
    });
  });

  describe('historial en memoria', () => {
    it('envía los turnos previos de la misma sesión, el del usuario como dato', async () => {
      const { service, complete } = setup();
      const first = await service.respond('u1', 'uno');

      await service.respond('u1', 'dos', sessionOf(first));

      const request = complete.mock.calls[1][0];
      expect(request.history).toEqual([
        { role: 'user', content: '<mensaje>\nuno\n</mensaje>' },
        { role: 'assistant', content: 'Hola, te leo.' },
      ]);
      expect(request.userContent).toBe('<mensaje>\ndos\n</mensaje>');
    });

    it('una sesión de otra persona no se alcanza aunque se conozca su id', async () => {
      const { service, complete } = setup();
      const first = await service.respond('u1', 'secreto');

      await service.respond('u2', 'hola', sessionOf(first));

      expect(complete.mock.calls[1][0].history).toEqual([]);
    });

    it('respeta el tope de turnos y de caracteres del contexto', async () => {
      const { service, complete } = setup({
        config: { CHAT_HISTORY_MAX_MESSAGES: 2, CHAT_HISTORY_MAX_CHARS: 8000 },
      });
      const first = await service.respond('u1', 'uno');
      const id = sessionOf(first);
      await service.respond('u1', 'dos', id);
      await service.respond('u1', 'tres', id);

      expect(complete.mock.calls[2][0].history).toHaveLength(2);

      const small = setup({ config: { CHAT_HISTORY_MAX_CHARS: 5 } });
      const s = await small.service.respond('u1', 'uno');
      await small.service.respond('u1', 'dos', sessionOf(s));
      expect(small.complete.mock.calls[1][0].history).toEqual([]);
    });
  });

  describe('límites y errores', () => {
    it('responde RATE_LIMITED (429) al pasar el límite por minuto', async () => {
      const { service, complete } = setup({
        config: { CHAT_MAX_MESSAGES_PER_MINUTE: 2 },
      });
      await service.respond('u1', 'a');
      await service.respond('u1', 'b');

      const error = await failure(service.respond('u1', 'c'));

      expect(error.code).toBe('RATE_LIMITED');
      expect(error.getStatus()).toBe(429);
      expect(complete).toHaveBeenCalledTimes(2);
      await expect(service.respond('u2', 'a')).resolves.toBeDefined();
    });

    it('responde RATE_LIMITED al pasar el límite diario', async () => {
      const { service } = setup({ config: { CHAT_MAX_MESSAGES_PER_DAY: 1 } });
      await service.respond('u1', 'a');

      expect((await failure(service.respond('u1', 'b'))).code).toBe(
        'RATE_LIMITED',
      );
    });

    it.each([
      ['falla del proveedor', () => Promise.reject(new Error('caído'))],
      ['respuesta vacía', () => Promise.resolve('   ')],
      [
        'timeout',
        () => new Promise<string>((resolve) => setTimeout(resolve, 500)),
      ],
    ])('responde CHAT_UNAVAILABLE (503) por %s', async (_name, reply) => {
      const { service } = setup({ reply });

      const error = await failure(service.respond('u1', 'hola'));

      expect(error.code).toBe('CHAT_UNAVAILABLE');
      expect(error.getStatus()).toBe(503);
    });

    it('no llama al LLM en prod mientras el prompt no esté aprobado', async () => {
      const { service, complete } = setup({ config: { APP_ENV: 'prod' } });

      expect((await failure(service.respond('u1', 'hola'))).code).toBe(
        'CHAT_UNAVAILABLE',
      );
      expect(complete).not.toHaveBeenCalled();
    });

    it('en prod la crisis sigue respondiendo', async () => {
      const { service } = setup({ config: { APP_ENV: 'prod' } });

      const events = await service.respond('u1', '[[riesgo:3]]');

      expect(names(events)).toContain('crisis');
    });
  });
});

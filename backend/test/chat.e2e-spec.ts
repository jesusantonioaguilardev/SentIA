import { INestApplication } from '@nestjs/common';
import { JwtService } from '@nestjs/jwt';
import { Test } from '@nestjs/testing';
import request from 'supertest';
import { App } from 'supertest/types';
import { AppModule } from '../src/app.module';
import { configureApp } from '../src/app.setup';
import { PrismaService } from '../src/common/prisma/prisma.service';
import { ConsentService } from '../src/modules/consent/consent.service';
import { CRISIS_FALLBACK } from '../src/modules/triage/crisis-fallback';
import { LLM_PROVIDER } from '../src/modules/triage/llm/llm-provider';

/** Detector SINTÉTICO de pruebas; no es léxico de riesgo real. */
const markerGate = {
  detect: (text: string) =>
    Number(/\[\[riesgo:([0-3])\]\]/.exec(text)?.[1] ?? 0),
};

/** Parsea `text/event-stream` en [{event, data}]. */
function parseSse(body: string) {
  return body
    .trim()
    .split('\n\n')
    .map((block) => {
      const [event, data] = block.split('\n');
      return {
        event: event.replace('event: ', ''),
        data: JSON.parse(data.replace('data: ', '')) as Record<string, unknown>,
      };
    });
}

describe('POST /v1/chat (e2e)', () => {
  let app: INestApplication<App>;
  let token: string;
  const complete = jest.fn();
  const hasRequiredConsents = jest.fn();

  beforeAll(async () => {
    const moduleRef = await Test.createTestingModule({ imports: [AppModule] })
      .overrideProvider(PrismaService)
      .useValue({
        user: {
          findUnique: jest.fn().mockResolvedValue({
            status: 'active',
            tokensValidAfter: new Date(0),
          }),
        },
        $disconnect: jest.fn(),
      })
      .overrideProvider(ConsentService)
      .useValue({ hasRequiredConsents })
      .overrideProvider(LLM_PROVIDER)
      .useValue({ id: 'fake', complete })
      .overrideProvider(CRISIS_FALLBACK)
      .useValue(markerGate)
      .compile();

    app = moduleRef.createNestApplication();
    configureApp(app);
    await app.init();
    token = await app
      .get(JwtService)
      .signAsync({ sub: 'u1', sid: 's1', role: 'user' });
  });

  afterAll(async () => {
    await app.close();
  });

  beforeEach(() => {
    complete.mockReset();
    hasRequiredConsents.mockResolvedValue(true);
  });

  const post = (body: unknown, auth = true) => {
    const req = request(app.getHttpServer())
      .post('/v1/chat')
      .buffer(true)
      .parse((res, done) => {
        let raw = '';
        res.setEncoding('utf8');
        res.on('data', (c: string) => (raw += c));
        res.on('end', () => done(null, raw));
      });
    if (auth) req.set('Authorization', `Bearer ${token}`);
    return req.send(body as object);
  };

  it('transmite la respuesta como text/event-stream', async () => {
    complete.mockResolvedValue({ text: 'Aquí estoy.' });

    const res = await post({ message: 'hola' }).expect(200);

    expect(res.headers['content-type']).toContain('text/event-stream');
    const events = parseSse(res.body as string);
    expect(events.map((e) => e.event)).toEqual(['meta', 'delta', 'done']);
    expect(events[1].data).toEqual({ text: 'Aquí estoy.' });
  });

  it('con riesgo >= 2 responde crisis determinística y no llama al LLM', async () => {
    const res = await post({ message: '[[riesgo:3]]' }).expect(200);

    const events = parseSse(res.body as string);
    expect(events.map((e) => e.event)).toEqual(['meta', 'crisis', 'done']);
    expect(complete).not.toHaveBeenCalled();
  });

  it('valida el cuerpo con el formato de error común', async () => {
    const res = await post({ message: '' }).expect(400);

    expect(JSON.parse(res.body as string).error).toMatchObject({
      code: 'VALIDATION_ERROR',
      fields: ['message'],
    });
    expect(complete).not.toHaveBeenCalled();
  });

  it('responde 503 con el formato común si el proveedor falla', async () => {
    complete.mockRejectedValue(new Error('caído'));

    const res = await post({ message: 'hola' }).expect(503);

    expect(JSON.parse(res.body as string).error.code).toBe('CHAT_UNAVAILABLE');
  });

  it('exige sesión', async () => {
    const res = await post({ message: 'hola' }, false).expect(401);

    expect(JSON.parse(res.body as string).error.code).toBe('UNAUTHORIZED');
  });

  it('exige consentimiento vigente, también ante riesgo', async () => {
    hasRequiredConsents.mockResolvedValue(false);

    const res = await post({ message: '[[riesgo:3]]' }).expect(403);

    expect(JSON.parse(res.body as string).error.code).toBe('CONSENT_REQUIRED');
    expect(complete).not.toHaveBeenCalled();
  });
});

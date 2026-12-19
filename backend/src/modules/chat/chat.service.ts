import { HttpStatus, Inject, Injectable, Logger } from '@nestjs/common';
import { ConfigService } from '@nestjs/config';
import { AppException } from '../../common/errors/app.exception';
import { Env } from '../../config/env.schema';
import {
  CRISIS_FALLBACK,
  type CrisisFallback,
} from '../triage/crisis-fallback';
import { LLM_PROVIDER, type LlmProvider } from '../triage/llm/llm-provider';
import { wrapUserMessage } from '../triage/triage.prompt';
import { UsageLimiter } from '../triage/usage-limiter';
import { CHAT_PROMPT } from './chat.prompt';
import { ChatSessionStore, type ChatTurn } from './chat-session.store';
import type { ChatEvent } from './chat.types';

const DAY_MS = 24 * 60 * 60 * 1000;
const CHUNK_CHARS = 80;
const RESOURCES_PATH = '/v1/safety/resources';

/**
 * Chat de texto (issue #44). Orden fijo, sin atajos (docs/03 §Flujo de chat):
 * 1. SafetyGate sobre el mensaje entrante. Riesgo >= 2: respuesta de crisis
 *    determinística, sin LLM y sin límites (nunca se bloquea a quien está en crisis).
 * 2. Límites por usuario, luego LLM.
 * 3. SafetyGate sobre la respuesta; si no es segura se descarta y no se guarda.
 *
 * La respuesta se arma completa antes de emitirse porque la revisión de salida
 * necesita el texto entero; los `delta` son fragmentos de texto ya aprobado.
 * Los textos de crisis no viven aquí: la app muestra los suyos aprobados.
 */
@Injectable()
export class ChatService {
  private readonly logger = new Logger(ChatService.name);
  private readonly perMinute: UsageLimiter;
  private readonly perDay: UsageLimiter;
  private readonly sessions: ChatSessionStore;

  constructor(
    @Inject(LLM_PROVIDER) private readonly llm: LlmProvider,
    @Inject(CRISIS_FALLBACK) private readonly gate: CrisisFallback,
    private readonly config: ConfigService<Env, true>,
  ) {
    this.perMinute = new UsageLimiter(
      config.get('CHAT_MAX_MESSAGES_PER_MINUTE', { infer: true }),
      60_000,
    );
    this.perDay = new UsageLimiter(
      config.get('CHAT_MAX_MESSAGES_PER_DAY', { infer: true }),
      DAY_MS,
    );
    this.sessions = new ChatSessionStore(
      config.get('CHAT_SESSION_TTL_MINUTES', { infer: true }) * 60_000,
      config.get('CHAT_HISTORY_MAX_MESSAGES', { infer: true }),
    );
  }

  async respond(
    subjectId: string,
    message: string,
    requestedSessionId?: string,
  ): Promise<ChatEvent[]> {
    const { sessionId, turns } = this.sessions.open(
      subjectId,
      requestedSessionId,
    );
    const riskLevel = this.gate.detect(message);
    const meta: ChatEvent = { event: 'meta', data: { sessionId, riskLevel } };

    if (riskLevel >= 2) {
      this.sessions.append(subjectId, sessionId, {
        role: 'user',
        content: message,
      });
      return [
        meta,
        {
          event: 'crisis',
          data: {
            level: riskLevel,
            code: 'CRISIS_RESPONSE',
            resourcesPath: RESOURCES_PATH,
          },
        },
        { event: 'done', data: { source: 'crisis' } },
      ];
    }

    this.assertCanCallLlm(subjectId);
    const reply = await this.askLlm(message, turns);

    if (this.gate.detect(reply) >= 2) {
      // La respuesta generada no se entrega ni se guarda en el historial.
      this.logger.warn(
        'Respuesta del LLM descartada por la revisión de salida',
      );
      this.sessions.append(subjectId, sessionId, {
        role: 'user',
        content: message,
      });
      return [
        meta,
        { event: 'replaced', data: { code: 'SAFE_REPLACEMENT' } },
        { event: 'done', data: { source: 'replaced' } },
      ];
    }

    this.sessions.append(
      subjectId,
      sessionId,
      { role: 'user', content: message },
      { role: 'assistant', content: reply },
    );
    return [
      meta,
      ...chunk(reply).map((text): ChatEvent => ({
        event: 'delta',
        data: { text },
      })),
      { event: 'done', data: { source: 'llm' } },
    ];
  }

  private assertCanCallLlm(subjectId: string): void {
    if (
      this.config.get('APP_ENV', { infer: true }) === 'prod' &&
      !CHAT_PROMPT.clinicallyApproved
    ) {
      throw unavailable();
    }
    if (
      !this.perMinute.tryConsume(subjectId) ||
      !this.perDay.tryConsume(subjectId)
    ) {
      throw new AppException(
        'RATE_LIMITED',
        'Demasiados mensajes; intenta de nuevo más tarde',
        HttpStatus.TOO_MANY_REQUESTS,
      );
    }
  }

  private async askLlm(
    message: string,
    turns: readonly ChatTurn[],
  ): Promise<string> {
    const controller = new AbortController();
    let timer: NodeJS.Timeout | undefined;
    const timeout = new Promise<'timeout'>((resolve) => {
      timer = setTimeout(
        () => {
          controller.abort();
          resolve('timeout');
        },
        this.config.get('CHAT_LLM_TIMEOUT_MS', { infer: true }),
      );
    });

    try {
      const response = await Promise.race([
        this.llm.complete({
          model: this.config.get('CHAT_LLM_MODEL', { infer: true }),
          system: CHAT_PROMPT.text,
          history: this.contextFrom(turns),
          userContent: wrapUserMessage(message),
          maxOutputTokens: this.config.get('CHAT_LLM_MAX_OUTPUT_TOKENS', {
            infer: true,
          }),
          json: false,
          signal: controller.signal,
        }),
        timeout,
      ]);
      if (response === 'timeout') {
        this.logger.warn(`Chat sin LLM: timeout (proveedor ${this.llm.id})`);
        throw unavailable();
      }
      const text = response.text.trim();
      if (!text) {
        this.logger.warn(`Chat sin LLM: respuesta vacía (${this.llm.id})`);
        throw unavailable();
      }
      return text;
    } catch (error) {
      if (error instanceof AppException) throw error;
      // El error del proveedor podría incluir el texto enviado: no se loguea.
      this.logger.warn(`Chat sin LLM: provider_error (${this.llm.id})`);
      throw unavailable();
    } finally {
      clearTimeout(timer);
    }
  }

  /** Últimos turnos que caben en el tope de caracteres; los del usuario van como dato. */
  private contextFrom(turns: readonly ChatTurn[]): ChatTurn[] {
    const maxChars = this.config.get('CHAT_HISTORY_MAX_CHARS', { infer: true });
    const picked: ChatTurn[] = [];
    let used = 0;
    for (let i = turns.length - 1; i >= 0; i -= 1) {
      used += turns[i].content.length;
      if (used > maxChars) break;
      const { role, content } = turns[i];
      picked.unshift({
        role,
        content: role === 'user' ? wrapUserMessage(content) : content,
      });
    }
    return picked;
  }
}

function unavailable(): AppException {
  return new AppException(
    'CHAT_UNAVAILABLE',
    'El chat no está disponible en este momento',
    HttpStatus.SERVICE_UNAVAILABLE,
  );
}

/** Parte el texto en fragmentos de ~CHUNK_CHARS sin cortar palabras. */
function chunk(text: string): string[] {
  const parts: string[] = [];
  let current = '';
  for (const word of text.split(/(?<=\s)/)) {
    if (current && current.length + word.length > CHUNK_CHARS) {
      parts.push(current);
      current = '';
    }
    current += word;
  }
  if (current) parts.push(current);
  return parts;
}

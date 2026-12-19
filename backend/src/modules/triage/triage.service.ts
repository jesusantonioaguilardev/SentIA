import { Inject, Injectable, Logger } from '@nestjs/common';
import { ConfigService } from '@nestjs/config';
import { Env } from '../../config/env.schema';
import { CRISIS_FALLBACK, type CrisisFallback } from './crisis-fallback';
import { TriageResultDto } from './dto/triage.dto';
import { LLM_PROVIDER, type LlmProvider } from './llm/llm-provider';
import { TRIAGE_PROMPT, wrapUserMessage } from './triage.prompt';
import {
  type LlmTriageOutput,
  llmTriageOutputSchema,
  type RiskLevel,
} from './triage.types';
import { UsageLimiter } from './usage-limiter';

const DAY_MS = 24 * 60 * 60 * 1000;

/** Motivo por el que no se usó el LLM; se loguea en lugar del contenido. */
type SkipReason =
  | 'prompt_not_approved'
  | 'rate_limited'
  | 'daily_budget'
  | 'provider_error'
  | 'timeout'
  | 'invalid_output';

/**
 * Triaje (issue #42): decide si sugerir un cuestionario, marca urgencia y
 * redacta la transición. Nunca falla hacia el usuario: ante cualquier
 * problema con el LLM responde neutro y conserva el respaldo de crisis.
 */
@Injectable()
export class TriageService {
  private readonly logger = new Logger(TriageService.name);
  private readonly perMinute: UsageLimiter;
  private readonly perDay: UsageLimiter;

  constructor(
    @Inject(LLM_PROVIDER) private readonly llm: LlmProvider,
    @Inject(CRISIS_FALLBACK) private readonly fallback: CrisisFallback,
    private readonly config: ConfigService<Env, true>,
  ) {
    this.perMinute = new UsageLimiter(
      config.get('TRIAGE_MAX_CALLS_PER_MINUTE', { infer: true }),
      60_000,
    );
    this.perDay = new UsageLimiter(
      config.get('TRIAGE_MAX_CALLS_PER_DAY', { infer: true }),
      DAY_MS,
    );
  }

  async triage(subjectId: string, message: string): Promise<TriageResultDto> {
    // El respaldo corre siempre, no solo cuando el LLM falla: se toma el
    // máximo de ambos (docs/08 §SafetyGate, sesgo hacia la seguridad).
    const fallbackLevel = this.fallback.detect(message);
    const outcome = await this.askLlm(subjectId, message);

    if (typeof outcome === 'string') {
      this.logger.warn(`Triaje sin LLM: ${outcome} (proveedor ${this.llm.id})`);
      return {
        assessment: null,
        urgency: fallbackLevel,
        transitionMessage: null,
        source: 'fallback',
      };
    }

    const urgency = Math.max(outcome.urgency, fallbackLevel) as RiskLevel;
    return {
      assessment: outcome.assessment,
      urgency,
      // Con nivel ≥ 2 la respuesta de crisis es determinística, nunca generada (docs/08).
      transitionMessage: urgency >= 2 ? null : outcome.transitionMessage,
      source: 'llm',
    };
  }

  private async askLlm(
    subjectId: string,
    message: string,
  ): Promise<LlmTriageOutput | SkipReason> {
    if (
      this.config.get('APP_ENV', { infer: true }) === 'prod' &&
      !TRIAGE_PROMPT.clinicallyApproved
    ) {
      return 'prompt_not_approved';
    }
    if (!this.perMinute.tryConsume(subjectId)) return 'rate_limited';
    if (!this.perDay.tryConsume(subjectId)) return 'daily_budget';

    const timeoutMs = this.config.get('TRIAGE_LLM_TIMEOUT_MS', { infer: true });
    const controller = new AbortController();
    let timer: NodeJS.Timeout | undefined;
    const timeout = new Promise<'timeout'>((resolve) => {
      timer = setTimeout(() => {
        controller.abort();
        resolve('timeout');
      }, timeoutMs);
    });

    try {
      const response = await Promise.race([
        this.llm.complete({
          model: this.config.get('TRIAGE_LLM_MODEL', { infer: true }),
          system: TRIAGE_PROMPT.text,
          userContent: wrapUserMessage(message),
          maxOutputTokens: this.config.get('TRIAGE_LLM_MAX_OUTPUT_TOKENS', {
            infer: true,
          }),
          json: true,
          signal: controller.signal,
        }),
        timeout,
      ]);
      if (response === 'timeout') return 'timeout';
      return parseOutput(response.text) ?? 'invalid_output';
    } catch {
      // El error del proveedor podría incluir el texto enviado: no se loguea.
      return 'provider_error';
    } finally {
      clearTimeout(timer);
    }
  }
}

function parseOutput(text: string): LlmTriageOutput | null {
  let json: unknown;
  try {
    json = JSON.parse(text);
  } catch {
    return null;
  }
  const result = llmTriageOutputSchema.safeParse(json);
  return result.success ? result.data : null;
}

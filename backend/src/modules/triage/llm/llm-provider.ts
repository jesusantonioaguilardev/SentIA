/**
 * Contrato mínimo con un proveedor de LLM (docs/07, ADR-0003). Vive en
 * `triage/` mientras no exista `modules/ai` (AiGateway); al crearse, esta
 * interfaz se muda allá y se amplía con `stream` y `moderate`.
 */
export interface LlmRequest {
  /** Modelo por configuración; nunca escrito en código. */
  model: string;
  system: string;
  /** El texto del usuario va aparte del system prompt: se trata como dato. */
  userContent: string;
  /**
   * Turnos previos de la sesión (solo chat). Los del usuario llegan ya
   * delimitados como dato, igual que `userContent`.
   */
  history?: ReadonlyArray<{ role: 'user' | 'assistant'; content: string }>;
  maxOutputTokens: number;
  /** Pide salida JSON al proveedor (si lo soporta). */
  json: boolean;
  signal: AbortSignal;
}

export interface LlmResponse {
  text: string;
  usage?: { inputTokens: number; outputTokens: number };
}

export interface LlmProvider {
  readonly id: string;
  complete(req: LlmRequest): Promise<LlmResponse>;
}

export const LLM_PROVIDER = Symbol('LLM_PROVIDER');

/**
 * Proveedor por defecto mientras el proveedor principal siga [PENDIENTE]
 * (docs/07): siempre falla, así que el triaje responde con el resultado
 * neutro + respaldo de crisis.
 */
export class DisabledLlmProvider implements LlmProvider {
  readonly id = 'none';

  complete(): Promise<LlmResponse> {
    return Promise.reject(new Error('No hay proveedor de LLM configurado'));
  }
}

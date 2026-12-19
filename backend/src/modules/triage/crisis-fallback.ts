import { RiskLevel } from './triage.types';

/**
 * Detección de riesgo que no depende del LLM (docs/08 §SafetyGate, paso 1):
 * si el LLM falla, expira o se salta por límites, el triaje sigue usando esto.
 */
export interface CrisisFallback {
  detect(text: string): RiskLevel;
}

export const CRISIS_FALLBACK = Symbol('CRISIS_FALLBACK');

/**
 * Marcador hasta que exista el léxico versionado de SafetyGate (issue #30,
 * zona protegida). No se escribe léxico de memoria: devuelve 0 y la app
 * conserva su red local mínima (docs/08).
 * TODO(clinico): sustituir por el léxico aprobado de `modules/safety` (#30).
 */
export class PendingCrisisFallback implements CrisisFallback {
  detect(): RiskLevel {
    return 0;
  }
}

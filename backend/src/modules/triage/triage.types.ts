import { z } from 'zod';

/** Niveles de riesgo de docs/08 (0 = sin señales … 3 = riesgo inminente). */
export const RISK_LEVELS = [0, 1, 2, 3] as const;
export type RiskLevel = (typeof RISK_LEVELS)[number];

/**
 * Instrumentos que el prototipo podía sugerir. Cuándo sugerir cada uno está
 * [PENDIENTE VALIDAR-CLÍNICO] (docs/12 "Reglas de activación de tests").
 */
export const TRIAGE_ASSESSMENTS = ['ASQ', 'HAM_A', 'TOP_8'] as const;
export type TriageAssessment = (typeof TRIAGE_ASSESSMENTS)[number];

/** Salida que se exige al LLM; cualquier otra cosa se descarta. */
export const llmTriageOutputSchema = z.object({
  assessment: z.enum(TRIAGE_ASSESSMENTS).nullable(),
  urgency: z.number().int().min(0).max(3),
  transitionMessage: z.string().trim().min(1).max(500).nullable(),
});
export type LlmTriageOutput = z.infer<typeof llmTriageOutputSchema>;

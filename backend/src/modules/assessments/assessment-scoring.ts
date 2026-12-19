import { AssessmentDefinition } from './assessment-definition.schema';

export interface AssessmentScore {
  /** Puntaje real (suma), nunca redondeado ni reducido a la banda. */
  score: number;
  /** Id de la banda; null si la definición no tiene bandas o ninguna aplica. */
  bandId: string | null;
  /** Reglas de seguridad activadas. Quien consume decide el protocolo (SafetyGate). */
  triggeredSafetyRules: string[];
  scoredAt: Date;
}

export class InvalidAnswersError extends Error {}

/**
 * Calcula el resultado de un test. Función pura: sin I/O ni persistencia.
 * `answers` mapea itemId -> optionId.
 */
export function scoreAssessment(
  definition: AssessmentDefinition,
  answers: Readonly<Record<string, string>>,
  now: Date = new Date(),
): AssessmentScore {
  const itemIds = new Set(definition.items.map((i) => i.id));
  for (const itemId of Object.keys(answers)) {
    if (!itemIds.has(itemId)) {
      throw new InvalidAnswersError(`Unknown item: ${itemId}`);
    }
  }

  let score = 0;
  for (const item of definition.items) {
    const optionId = answers[item.id];
    if (optionId === undefined) {
      if (item.required) {
        throw new InvalidAnswersError(`Missing answer for item: ${item.id}`);
      }
      continue;
    }
    const option = item.options.find((o) => o.id === optionId);
    if (!option) {
      throw new InvalidAnswersError(
        `Invalid option for item ${item.id}: ${optionId}`,
      );
    }
    score += option.value;
  }

  const band = definition.bands.find((b) => score >= b.min && score <= b.max);

  const triggeredSafetyRules = definition.safetyRules
    .filter((rule) => rule.triggerOptionIds.includes(answers[rule.itemId]))
    .map((rule) => rule.id);

  return {
    score,
    bandId: band?.id ?? null,
    triggeredSafetyRules,
    scoredAt: now,
  };
}

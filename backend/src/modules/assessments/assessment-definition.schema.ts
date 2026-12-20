import { z } from 'zod';

/**
 * Esquema de una definición de test (docs/11 §Nuevo test psicológico).
 * Agregar un test = agregar `definitions/<code>.v1.json` que cumpla este esquema.
 *
 * El contenido clínico (ítems, opciones, bandas, reglas) lo aporta una hoja de
 * referencia validada [VALIDAR-CLÍNICO] [VALIDAR-LEGAL]; el motor no lo inventa.
 */
const optionSchema = z.object({
  id: z.string().min(1),
  /** Clave de texto (i18n); el texto del instrumento no vive en el motor. */
  labelKey: z.string().min(1),
  /** Puntos que aporta esta opción al puntaje total. */
  value: z.number().finite(),
});

const itemSchema = z.object({
  id: z.string().min(1),
  textKey: z.string().min(1),
  /** Los ítems opcionales (p. ej. de seguimiento) pueden omitirse. */
  required: z.boolean().default(true),
  options: z.array(optionSchema).min(1),
});

/**
 * Banda de resultado. Solo identificador y clave de texto orientativo:
 * sin etiquetas diagnósticas (docs/08 §Lenguaje seguro).
 */
const bandSchema = z.object({
  id: z.string().min(1),
  labelKey: z.string().min(1),
  min: z.number().finite(),
  max: z.number().finite(),
});

/** Regla de seguridad: si el ítem se responde con alguna de estas opciones, se marca. */
const safetyRuleSchema = z.object({
  id: z.string().min(1),
  itemId: z.string().min(1),
  triggerOptionIds: z.array(z.string().min(1)).min(1),
});

export const assessmentDefinitionSchema = z
  .object({
    code: z.string().min(1),
    version: z.number().int().positive(),
    /** Autoaplicable por el usuario (true) o heteroaplicado por especialista (false). */
    selfAdministered: z.boolean(),
    items: z.array(itemSchema).min(1),
    scoring: z.object({ method: z.literal('sum') }),
    bands: z.array(bandSchema).default([]),
    safetyRules: z.array(safetyRuleSchema).default([]),
  })
  .superRefine((def, ctx) => {
    const itemById = new Map(def.items.map((i) => [i.id, i]));
    if (itemById.size !== def.items.length) {
      ctx.addIssue({ code: 'custom', message: 'Duplicate item id' });
    }
    for (const item of def.items) {
      if (new Set(item.options.map((o) => o.id)).size !== item.options.length) {
        ctx.addIssue({
          code: 'custom',
          message: `Item ${item.id} has duplicate option ids`,
        });
      }
    }
    for (const rule of def.safetyRules) {
      const item = itemById.get(rule.itemId);
      if (!item) {
        ctx.addIssue({
          code: 'custom',
          message: `Safety rule ${rule.id} references unknown item ${rule.itemId}`,
        });
        continue;
      }
      const optionIds = new Set(item.options.map((o) => o.id));
      for (const optionId of rule.triggerOptionIds) {
        if (!optionIds.has(optionId)) {
          ctx.addIssue({
            code: 'custom',
            message: `Safety rule ${rule.id} references unknown option ${optionId}`,
          });
        }
      }
    }
    const sorted = [...def.bands].sort((a, b) => a.min - b.min);
    sorted.forEach((band, index) => {
      if (band.min > band.max) {
        ctx.addIssue({
          code: 'custom',
          message: `Band ${band.id} has min > max`,
        });
      }
      if (index > 0 && band.min <= sorted[index - 1].max) {
        ctx.addIssue({
          code: 'custom',
          message: `Band ${band.id} overlaps ${sorted[index - 1].id}`,
        });
      }
    });
  });

export type AssessmentDefinition = z.infer<typeof assessmentDefinitionSchema>;

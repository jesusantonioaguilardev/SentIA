import { mkdtempSync, writeFileSync } from 'node:fs';
import { tmpdir } from 'node:os';
import { join } from 'node:path';
import {
  AssessmentDefinition,
  assessmentDefinitionSchema,
} from './assessment-definition.schema';
import { loadAssessmentDefinitions } from './assessment-definition.loader';
import { InvalidAnswersError, scoreAssessment } from './assessment-scoring';

/**
 * Definición SINTÉTICA para probar el motor. No es ningún instrumento real:
 * los casos golden de ASQ/TOP-8 requieren la hoja de referencia validada
 * TODO(clinico) [VALIDAR-CLÍNICO].
 */
const synthetic = {
  code: 'SYNTH',
  version: 1,
  selfAdministered: true,
  items: [
    {
      id: 'q1',
      textKey: 'synth.q1',
      options: [
        { id: 'no', labelKey: 'synth.no', value: 0 },
        { id: 'yes', labelKey: 'synth.yes', value: 1 },
      ],
    },
    {
      id: 'q2',
      textKey: 'synth.q2',
      options: [
        { id: 'a', labelKey: 'synth.a', value: 0 },
        { id: 'b', labelKey: 'synth.b', value: 2 },
        { id: 'c', labelKey: 'synth.c', value: 4 },
      ],
    },
    {
      id: 'q3',
      textKey: 'synth.q3',
      required: false,
      options: [
        { id: 'no', labelKey: 'synth.no', value: 0 },
        { id: 'yes', labelKey: 'synth.yes', value: 3 },
      ],
    },
  ],
  scoring: { method: 'sum' },
  bands: [
    { id: 'low', labelKey: 'synth.band.low', min: 0, max: 2 },
    { id: 'high', labelKey: 'synth.band.high', min: 3, max: 8 },
  ],
  safetyRules: [{ id: 'q1-yes', itemId: 'q1', triggerOptionIds: ['yes'] }],
};

const definition: AssessmentDefinition =
  assessmentDefinitionSchema.parse(synthetic);
const now = new Date('2026-01-01T00:00:00Z');

describe('scoreAssessment', () => {
  it.each([
    [{ q1: 'no', q2: 'a' }, 0, 'low'],
    [{ q1: 'no', q2: 'b' }, 2, 'low'],
    [{ q1: 'yes', q2: 'b' }, 3, 'high'],
    [{ q1: 'yes', q2: 'c', q3: 'yes' }, 8, 'high'],
  ])('golden %j -> score %i, band %s', (answers, score, band) => {
    const result = scoreAssessment(definition, answers, now);
    expect(result.score).toBe(score);
    expect(result.bandId).toBe(band);
    expect(result.scoredAt).toBe(now);
  });

  it('activa la regla de seguridad en todos los casos que la cumplen', () => {
    for (const q2 of ['a', 'b', 'c']) {
      const result = scoreAssessment(definition, { q1: 'yes', q2 }, now);
      expect(result.triggeredSafetyRules).toEqual(['q1-yes']);
    }
    expect(
      scoreAssessment(definition, { q1: 'no', q2: 'c' }, now)
        .triggeredSafetyRules,
    ).toEqual([]);
  });

  it('rechaza respuestas faltantes, ítems o opciones desconocidos', () => {
    expect(() => scoreAssessment(definition, { q1: 'no' })).toThrow(
      InvalidAnswersError,
    );
    expect(() =>
      scoreAssessment(definition, { q1: 'no', q2: 'a', zz: 'a' }),
    ).toThrow(InvalidAnswersError);
    expect(() => scoreAssessment(definition, { q1: 'no', q2: 'zz' })).toThrow(
      InvalidAnswersError,
    );
  });
});

describe('assessmentDefinitionSchema', () => {
  it('rechaza reglas que apuntan a ítems u opciones inexistentes', () => {
    const bad = {
      ...synthetic,
      safetyRules: [{ id: 'x', itemId: 'q1', triggerOptionIds: ['nope'] }],
    };
    expect(() => assessmentDefinitionSchema.parse(bad)).toThrow();
  });

  it('rechaza ids de opción duplicados dentro de un ítem', () => {
    const [first, ...rest] = synthetic.items;
    const bad = {
      ...synthetic,
      items: [
        {
          ...first,
          options: [...first.options, { ...first.options[0], value: 5 }],
        },
        ...rest,
      ],
    };
    expect(() => assessmentDefinitionSchema.parse(bad)).toThrow(
      /duplicate option ids/,
    );
  });

  it('rechaza bandas solapadas', () => {
    const bad = {
      ...synthetic,
      bands: [
        { id: 'a', labelKey: 'a', min: 0, max: 3 },
        { id: 'b', labelKey: 'b', min: 3, max: 8 },
      ],
    };
    expect(() => assessmentDefinitionSchema.parse(bad)).toThrow();
  });
});

describe('loadAssessmentDefinitions', () => {
  it('carga definiciones válidas y exige el nombre <code>.v<version>.json', () => {
    const dir = mkdtempSync(join(tmpdir(), 'assess-'));
    writeFileSync(join(dir, 'synth.v1.json'), JSON.stringify(synthetic));
    expect(loadAssessmentDefinitions(dir).map((d) => d.code)).toEqual([
      'SYNTH',
    ]);

    writeFileSync(join(dir, 'other.v1.json'), JSON.stringify(synthetic));
    expect(() => loadAssessmentDefinitions(dir)).toThrow(/should be named/);
  });
});

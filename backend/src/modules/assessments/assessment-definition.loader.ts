import { readdirSync, readFileSync } from 'node:fs';
import { join } from 'node:path';
import {
  AssessmentDefinition,
  assessmentDefinitionSchema,
} from './assessment-definition.schema';

/** Carpeta por defecto: `definitions/` junto a este archivo. */
export const DEFAULT_DEFINITIONS_DIR = join(__dirname, 'definitions');

/**
 * Carga y valida todos los `<code>.v<version>.json` de una carpeta.
 * Falla al arrancar si un archivo es inválido o el nombre no coincide con su contenido.
 */
export function loadAssessmentDefinitions(
  dir: string = DEFAULT_DEFINITIONS_DIR,
): AssessmentDefinition[] {
  const files = readdirSync(dir).filter((f) => f.endsWith('.json'));
  const seen = new Set<string>();
  return files.sort().map((file) => {
    const parsed = assessmentDefinitionSchema.parse(
      JSON.parse(readFileSync(join(dir, file), 'utf8')),
    );
    const expected = `${parsed.code.toLowerCase()}.v${parsed.version}.json`;
    if (file.toLowerCase() !== expected) {
      throw new Error(`Definition file ${file} should be named ${expected}`);
    }
    if (seen.has(expected)) throw new Error(`Duplicate definition ${expected}`);
    seen.add(expected);
    return parsed;
  });
}

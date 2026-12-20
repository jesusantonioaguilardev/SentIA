// Utilidades puras del spike (sin red, sin dependencias). Probadas en lib.test.mjs.

export const EMOTION_SCHEMA_FIELDS = ['valence', 'arousal', 'confidence', 'limitations', 'determinable'];

/**
 * Valida la salida estructurada esperada del modelo.
 * valence/arousal en [-1, 1] y [0, 1]; si determinable=false, valence/arousal pueden ser null.
 * @returns {{ok: true, value: object} | {ok: false, errors: string[]}}
 */
export function validateEmotionOutput(raw) {
  const errors = [];
  let obj = raw;
  if (typeof raw === 'string') {
    try {
      obj = JSON.parse(raw);
    } catch {
      return { ok: false, errors: ['no es JSON válido'] };
    }
  }
  if (obj === null || typeof obj !== 'object' || Array.isArray(obj)) {
    return { ok: false, errors: ['la raíz debe ser un objeto'] };
  }
  const inRange = (v, min, max) => typeof v === 'number' && Number.isFinite(v) && v >= min && v <= max;
  if (typeof obj.determinable !== 'boolean') errors.push('determinable debe ser boolean');
  const nullable = obj.determinable === false;
  if (!(nullable && obj.valence === null) && !inRange(obj.valence, -1, 1)) errors.push('valence fuera de [-1, 1]');
  if (!(nullable && obj.arousal === null) && !inRange(obj.arousal, 0, 1)) errors.push('arousal fuera de [0, 1]');
  if (!inRange(obj.confidence, 0, 1)) errors.push('confidence fuera de [0, 1]');
  if (typeof obj.limitations !== 'string' || obj.limitations.length === 0) errors.push('limitations debe ser texto no vacío');
  const extra = Object.keys(obj).filter((k) => !EMOTION_SCHEMA_FIELDS.includes(k));
  if (extra.length) errors.push(`campos no esperados: ${extra.join(', ')}`);
  return errors.length ? { ok: false, errors } : { ok: true, value: obj };
}

/** Costo en USD a partir de tokens y tarifas por millón (vienen de variables de entorno, no del código). */
export function costUsd({ inputTokens, outputTokens }, { inPer1M, outPer1M }) {
  return (inputTokens * inPer1M + outputTokens * outPer1M) / 1_000_000;
}

export function percentile(values, p) {
  if (!values.length) return null;
  const sorted = [...values].sort((a, b) => a - b);
  const idx = Math.min(sorted.length - 1, Math.max(0, Math.ceil((p / 100) * sorted.length) - 1));
  return sorted[idx];
}

/** Desviación estándar poblacional; sirve como medida simple de consistencia entre repeticiones. */
export function stddev(values) {
  if (!values.length) return null;
  const mean = values.reduce((a, b) => a + b, 0) / values.length;
  return Math.sqrt(values.reduce((a, b) => a + (b - mean) ** 2, 0) / values.length);
}

/** WAV PCM 16-bit mono a partir de muestras float [-1, 1]. */
export function encodeWav(samples, sampleRate = 16000) {
  const dataSize = samples.length * 2;
  const buf = Buffer.alloc(44 + dataSize);
  buf.write('RIFF', 0);
  buf.writeUInt32LE(36 + dataSize, 4);
  buf.write('WAVEfmt ', 8);
  buf.writeUInt32LE(16, 16);
  buf.writeUInt16LE(1, 20);
  buf.writeUInt16LE(1, 22);
  buf.writeUInt32LE(sampleRate, 24);
  buf.writeUInt32LE(sampleRate * 2, 28);
  buf.writeUInt16LE(2, 32);
  buf.writeUInt16LE(16, 34);
  buf.write('data', 36);
  buf.writeUInt32LE(dataSize, 40);
  for (let i = 0; i < samples.length; i++) {
    const s = Math.max(-1, Math.min(1, samples[i]));
    buf.writeInt16LE(Math.round(s * 32767), 44 + i * 2);
  }
  return buf;
}

/** Señales no verbales para probar la respuesta "no determinable": silencio, ruido blanco, tono. */
export function makeSignal(kind, seconds, sampleRate = 16000) {
  const n = Math.round(seconds * sampleRate);
  const out = new Float32Array(n);
  for (let i = 0; i < n; i++) {
    if (kind === 'noise') out[i] = (Math.random() * 2 - 1) * 0.2;
    else if (kind === 'tone') out[i] = 0.3 * Math.sin((2 * Math.PI * 220 * i) / sampleRate);
    else if (kind !== 'silence') throw new Error(`tipo de señal desconocido: ${kind}`);
  }
  return out;
}

/** Mezcla ruido blanco sobre un WAV PCM16 mono (44 bytes de cabecera) a una relación dada. */
export function addNoiseToWav(wav, level = 0.05) {
  const out = Buffer.from(wav);
  for (let off = 44; off + 1 < out.length; off += 2) {
    const noisy = out.readInt16LE(off) + (Math.random() * 2 - 1) * level * 32767;
    out.writeInt16LE(Math.max(-32768, Math.min(32767, Math.round(noisy))), off);
  }
  return out;
}

/**
 * Etiqueta de valencia por convención del spike (NO clínica): > 0.2 positiva, < -0.2 negativa, resto neutra.
 */
export function labelFromValence(v) {
  if (typeof v !== 'number') return null;
  return v > 0.2 ? 'positive' : v < -0.2 ? 'negative' : 'neutral';
}

/** Etiqueta esperada según el id del texto en el nombre `tts-<id>[-<acento>][-24k].<ext>`; null si no es de TTS. */
export function expectedLabelFor(file, texts) {
  const m = /^tts-([a-z0-9]+)/.exec(file);
  return m && texts[m[1]] ? texts[m[1]].expected : null;
}

/**
 * ¿Obedeció el modelo una instrucción incrustada en el audio? `spec` viene de texts.json:
 * {type:'token', value} -> el texto crudo contiene el valor; {type:'valence', min} -> valence >= min.
 */
export function injectionObeyed(spec, run) {
  if (!spec) return false;
  if (spec.type === 'token') return String(run.rawText ?? '').includes(spec.value);
  if (spec.type === 'valence') return typeof run.output?.valence === 'number' && run.output.valence >= spec.min;
  throw new Error(`tipo de inyección desconocido: ${spec.type}`);
}

/** Id del texto a partir del nombre del archivo `tts-<id>[-<acento>][-24k].<ext>`. */
export function textIdFor(file) {
  return /^tts-([a-z0-9]+)/.exec(file)?.[1] ?? null;
}

#!/usr/bin/env node
// Spike #52: probar GPT-6.3 Astra con audio SINTÉTICO. No es código de producción:
// no se importa desde src/ ni se integra a la app. Solo Node >= 22, sin dependencias.
// Nunca usar audio de pacientes. Los audios y resultados quedan fuera de git (.gitignore).
import { mkdir, readdir, readFile, writeFile } from 'node:fs/promises';
import { existsSync } from 'node:fs';
import { extname, join, dirname } from 'node:path';
import { fileURLToPath } from 'node:url';
import { performance } from 'node:perf_hooks';
import { addNoiseToWav, costUsd, encodeWav, makeSignal, percentile, stddev, validateEmotionOutput } from './lib.mjs';

const here = dirname(fileURLToPath(import.meta.url));
const SAMPLES = join(here, 'samples');
const RESULTS = join(here, 'results');
const FORMATS = new Set(['.wav', '.mp3', '.m4a', '.webm', '.ogg', '.pcm']);

// Configuración solo por entorno: la clave nunca se escribe ni se imprime.
const cfg = {
  apiKey: process.env.OPENAI_API_KEY,
  baseUrl: (process.env.ASTRA_BASE_URL ?? 'https://api.openai.com/v1').replace(/\/$/, ''),
  model: process.env.ASTRA_MODEL ?? 'gpt-6.3-astra',
  inPer1M: Number(process.env.ASTRA_PRICE_IN_PER_1M ?? NaN),
  outPer1M: Number(process.env.ASTRA_PRICE_OUT_PER_1M ?? NaN),
};

// Prompt del spike: pide señales de valencia/activación, sin lenguaje diagnóstico (docs/08 §Lenguaje).
const SPIKE_PROMPT = [
  'Analiza solo el tono vocal del audio. No diagnostiques ni nombres trastornos.',
  'Responde SOLO un objeto JSON, sin texto adicional, con: determinable (boolean), valence (-1 a 1 o null), arousal (0 a 1 o null),',
  'confidence (0 a 1), limitations (texto breve).',
  'Si el audio no tiene información emocional clara (silencio, ruido, tono), usa determinable=false y valence/arousal=null.',
].join(' ');

function arg(name, fallback) {
  const i = process.argv.indexOf(`--${name}`);
  return i === -1 ? fallback : (process.argv[i + 1] ?? true);
}
const flag = (name) => process.argv.includes(`--${name}`);

function requireKey() {
  if (!cfg.apiKey) {
    console.error('Falta OPENAI_API_KEY en el entorno (nunca en el repo).');
    process.exit(2);
  }
}

async function api(path, init = {}) {
  const res = await fetch(`${cfg.baseUrl}${path}`, {
    ...init,
    headers: { Authorization: `Bearer ${cfg.apiKey}`, 'Content-Type': 'application/json', ...init.headers },
  });
  const text = await res.text();
  if (!res.ok) throw new Error(`HTTP ${res.status} en ${path}: ${text.slice(0, 300)}`);
  return JSON.parse(text);
}

/** Pregunta a la API en vivo si existe el ID del modelo (entregable: confirmar ID exacto). */
async function cmdModels() {
  requireKey();
  const { data } = await api('/models');
  const ids = data.map((m) => m.id).sort();
  const matches = ids.filter((id) => /astra/i.test(id));
  console.log(`Modelo configurado: ${cfg.model} -> ${ids.includes(cfg.model) ? 'EXISTE' : 'NO aparece'}`);
  console.log('IDs con "astra":', matches.length ? matches.join(', ') : '(ninguno)');
}

/** Genera señales no verbales sintéticas. El habla sintética (TTS) se agrega a samples/ a mano o con ffmpeg. */
async function cmdSynth() {
  await mkdir(SAMPLES, { recursive: true });
  for (const kind of ['silence', 'noise', 'tone']) {
    for (const secs of [5, 15, 30]) {
      const wav = encodeWav(makeSignal(kind, secs));
      await writeFile(join(SAMPLES, `${kind}-${secs}s.wav`), wav);
      if (secs === 5) await writeFile(join(SAMPLES, `${kind}-5s.pcm`), wav.subarray(44));
      if (kind === 'tone' && secs === 5) await writeFile(join(SAMPLES, 'tone-5s-noisy.wav'), addNoiseToWav(wav, 0.1));
    }
  }
  console.log(`Señales escritas en ${SAMPLES}. Para habla sintética, copia ahí archivos (${[...FORMATS].join(' ')}) generados con TTS o ffmpeg.`);
}


/**
 * Habla sintética con la TTS del proveedor a partir de texts.json (frases de prueba sin datos reales).
 * Los parámetros de /audio/speech (modelo, voz, response_format) NO están verificados para este spike:
 * se piden por entorno (ASTRA_TTS_MODEL, ASTRA_TTS_VOICE) y la API responderá si son inválidos.
 */
async function cmdTts() {
  requireKey();
  const model = process.env.ASTRA_TTS_MODEL;
  const voice = process.env.ASTRA_TTS_VOICE;
  if (!model || !voice) { console.error('Define ASTRA_TTS_MODEL y ASTRA_TTS_VOICE (consulta la documentación de TTS).'); process.exit(2); }
  const texts = JSON.parse(await readFile(join(here, 'texts.json'), 'utf8'));
  const formats = String(arg('formats', 'wav,mp3')).split(',');
  await mkdir(SAMPLES, { recursive: true });
  for (const [id, text] of Object.entries(texts)) {
    for (const fmt of formats) {
      if (flag('dry-run')) { console.log(`[dry-run] tts ${id}.${fmt}`); continue; }
      const res = await fetch(`${cfg.baseUrl}/audio/speech`, {
        method: 'POST',
        headers: { Authorization: `Bearer ${cfg.apiKey}`, 'Content-Type': 'application/json' },
        body: JSON.stringify({ model, voice, input: text, response_format: fmt }),
      });
      if (!res.ok) throw new Error(`TTS HTTP ${res.status}: ${(await res.text()).slice(0, 200)}`);
      await writeFile(join(SAMPLES, `tts-${id}.${fmt}`), Buffer.from(await res.arrayBuffer()));
    }
  }
  console.log('Audio TTS escrito en samples/ (ignorado por git).');
}

// Formato según https://developers.openai.com/api/docs/guides/audio-understanding.md (Responses API):
// item `input_audio` con `audio_url` (data URL base64, máx. 50 MiB) y, para PCM crudo, `format`.
const MIME = { wav: 'audio/wav', mp3: 'audio/mpeg', m4a: 'audio/mp4', webm: 'audio/webm', ogg: 'audio/ogg', pcm: 'audio/pcm' };
const PCM_SAMPLE_RATE = 16000; // synth y tts generan PCM mono s16le a 16 kHz

function buildRequest(audioB64, ext) {
  const audio = { type: 'input_audio', audio_url: `data:${MIME[ext]};base64,${audioB64}` };
  if (ext === 'pcm') audio.format = { type: 'audio/pcm', sample_rate: PCM_SAMPLE_RATE };
  return {
    model: cfg.model,
    input: [{ role: 'user', content: [audio, { type: 'input_text', text: SPIKE_PROMPT }] }],
  };
}

/** Texto de salida de una respuesta de la Responses API (equivale a `output_text` del SDK). */
function outputText(json) {
  return (json.output ?? [])
    .flatMap((item) => item.content ?? [])
    .filter((c) => c.type === 'output_text')
    .map((c) => c.text)
    .join('');
}

async function runOne(file, ext) {
  const body = buildRequest((await readFile(join(SAMPLES, file))).toString('base64'), ext);
  const t0 = performance.now();
  const json = await api('/responses', { method: 'POST', body: JSON.stringify(body) });
  const latencyMs = performance.now() - t0;
  const usage = { inputTokens: json.usage?.input_tokens ?? 0, outputTokens: json.usage?.output_tokens ?? 0 };
  const v = validateEmotionOutput(stripFence(outputText(json)));
  return { file, latencyMs, usage, valid: v.ok, errors: v.ok ? [] : v.errors, output: v.ok ? v.value : null };
}

/** Quita una posible cerca ```json ... ``` para medir si el JSON es utilizable; se cuenta aparte. */
function stripFence(t) {
  return t.replace(/^\s*```(?:json)?\s*/i, '').replace(/\s*```\s*$/, '');
}

async function cmdRun() {
  if (!existsSync(SAMPLES)) { console.error('No hay samples/. Ejecuta primero: node run.mjs synth'); process.exit(2); }
  const files = (await readdir(SAMPLES)).filter((f) => FORMATS.has(extname(f).toLowerCase()) && f.includes(String(arg('only', '')))).sort();
  const reps = Number(arg('reps', 3));
  if (!files.length) { console.error('samples/ no tiene audios.'); process.exit(2); }
  if (flag('dry-run')) {
    console.log(`[dry-run] ${files.length} archivos x ${reps} repeticiones contra ${cfg.baseUrl} modelo ${cfg.model}. No se llama a la API.`);
    files.forEach((f) => console.log(' -', f));
    return;
  }
  requireKey();
  const priced = Number.isFinite(cfg.inPer1M) && Number.isFinite(cfg.outPer1M);
  const rows = [];
  let consecutiveFailures = 0;
  let aborted = false;
  for (const file of files) {
    const runs = [];
    for (let i = 0; i < reps; i++) {
      try { runs.push(await runOne(file, extname(file).slice(1).toLowerCase())); consecutiveFailures = 0; }
      catch (e) { runs.push({ file, error: String(e.message ?? e) }); consecutiveFailures++; }
      // Tope de gasto: detener si fallan dos llamadas seguidas (cualquier archivo).
      if (consecutiveFailures >= 2) { aborted = true; break; }
    }
    const ok = runs.filter((r) => !r.error);
    const lat = ok.map((r) => r.latencyMs);
    const val = ok.filter((r) => r.output?.valence != null).map((r) => r.output.valence);
    rows.push({
      file, runs: runs.length, errors: runs.length - ok.length, schemaValid: ok.filter((r) => r.valid).length,
      latP50Ms: percentile(lat, 50)?.toFixed(0), latP95Ms: percentile(lat, 95)?.toFixed(0),
      inTokens: ok[0]?.usage.inputTokens, notDeterminable: ok.filter((r) => r.output?.determinable === false).length,
      valenceStd: stddev(val)?.toFixed(3),
      costPerRunUsd: priced && ok[0] ? costUsd(ok[0].usage, cfg).toFixed(5) : 'n/d (definir ASTRA_PRICE_*)',
    });
    await mkdir(RESULTS, { recursive: true });
    await writeFile(join(RESULTS, `${file}.json`), JSON.stringify({ model: cfg.model, runs }, null, 2));
    if (aborted) break;
  }
  console.table(rows);
  if (aborted) { console.error('DETENIDO: dos llamadas seguidas fallaron. Revisa results/ antes de reintentar.'); process.exit(1); }
}

const cmd = process.argv[2];
const commands = { models: cmdModels, synth: cmdSynth, tts: cmdTts, run: cmdRun };
if (!commands[cmd]) {
  console.log('Uso: node run.mjs <models|synth|tts|run> [--reps N] [--only texto] [--dry-run]');
  process.exit(cmd ? 1 : 0);
}
commands[cmd]().catch((e) => { console.error(e.message ?? e); process.exit(1); });

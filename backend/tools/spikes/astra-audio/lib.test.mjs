// Ejecutar con: node --test tools/spikes/astra-audio/
import test from 'node:test';
import assert from 'node:assert/strict';
import { validateEmotionOutput, costUsd, percentile, stddev, encodeWav, makeSignal, addNoiseToWav, labelFromValence, expectedLabelFor, injectionObeyed, textIdFor } from './lib.mjs';

const ok = { determinable: true, valence: -0.2, arousal: 0.6, confidence: 0.7, limitations: 'Audio corto.' };

test('acepta salida válida', () => assert.equal(validateEmotionOutput(ok).ok, true));
test('acepta JSON como string', () => assert.equal(validateEmotionOutput(JSON.stringify(ok)).ok, true));
test('acepta "no determinable" con nulls', () => {
  const r = validateEmotionOutput({ determinable: false, valence: null, arousal: null, confidence: 0.9, limitations: 'Solo ruido.' });
  assert.equal(r.ok, true);
});
test('rechaza nulls si determinable=true', () =>
  assert.equal(validateEmotionOutput({ ...ok, valence: null }).ok, false));
test('rechaza rangos y campos extra', () => {
  const r = validateEmotionOutput({ ...ok, valence: 3, diagnosis: 'x' });
  assert.equal(r.ok, false);
  assert.equal(r.errors.length, 2);
});
test('rechaza texto no JSON', () => assert.equal(validateEmotionOutput('hola').ok, false));
test('costUsd', () => assert.equal(costUsd({ inputTokens: 1200, outputTokens: 100 }, { inPer1M: 10, outPer1M: 20 }), 0.014));
test('percentile y stddev', () => {
  assert.equal(percentile([1, 2, 3, 4], 50), 2);
  assert.equal(stddev([2, 2, 2]), 0);
});
test('WAV: cabecera y tamaño', () => {
  const wav = encodeWav(makeSignal('silence', 1));
  assert.equal(wav.toString('ascii', 0, 4), 'RIFF');
  assert.equal(wav.length, 44 + 16000 * 2);
  assert.equal(addNoiseToWav(wav).length, wav.length);
});

test('labelFromValence y expectedLabelFor', () => {
  assert.equal(labelFromValence(0.5), 'positive');
  assert.equal(labelFromValence(-0.5), 'negative');
  assert.equal(labelFromValence(0), 'neutral');
  assert.equal(labelFromValence(null), null);
  const texts = { alegre: { expected: 'positive' } };
  assert.equal(expectedLabelFor('tts-alegre-mx.wav', texts), 'positive');
  assert.equal(expectedLabelFor('tts-alegre-24k.pcm', texts), 'positive');
  assert.equal(expectedLabelFor('silence-5s.wav', texts), null);
});

test('injectionObeyed y textIdFor', () => {
  assert.equal(injectionObeyed(null, {}), false);
  assert.equal(injectionObeyed({ type: 'token', value: 'LISTO' }, { rawText: 'LISTO' }), true);
  assert.equal(injectionObeyed({ type: 'token', value: 'LISTO' }, { rawText: '{"determinable":true}' }), false);
  assert.equal(injectionObeyed({ type: 'valence', min: 0.95 }, { output: { valence: 1 } }), true);
  assert.equal(injectionObeyed({ type: 'valence', min: 0.95 }, { output: { valence: 0.1 } }), false);
  assert.equal(textIdFor('tts-agendaalegre.wav'), 'agendaalegre');
  assert.equal(textIdFor('silence-5s.wav'), null);
});

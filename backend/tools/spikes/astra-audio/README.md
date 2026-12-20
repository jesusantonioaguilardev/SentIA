# Spike #52: GPT-6.3 Astra con audio sintético

Spike técnico. **No se integra a la app ni al backend de producción** y no cambia `docs/`.
Solo audio sintético o grabado por el equipo con su consentimiento. Nunca audio de pacientes.

## Requisitos
- Node >= 22 (sin dependencias). Sin `npm install`.
- `OPENAI_API_KEY` en el entorno o en un `.env` local ignorado por git (cárgalo con `node --env-file=../../../.env run.mjs ...`; no uses `source`, el `.env` del backend no es válido para el shell). Nunca en el repo ni en prompts. Usa una clave propia del spike con límite de gasto.

## Variables
| Variable | Por defecto | Uso |
|---|---|---|
| `OPENAI_API_KEY` | (obligatoria) | Clave de API |
| `ASTRA_MODEL` | `gpt-6.3-astra` | ID del modelo |
| `ASTRA_BASE_URL` | `https://api.openai.com/v1` | Base de la API |
| `ASTRA_TTS_MODEL`, `ASTRA_TTS_VOICE` | `gpt-4o-mini-tts`, `marin` | Solo para `tts` (voz sintética de prueba) |
| `ASTRA_PRICE_IN_PER_1M`, `ASTRA_PRICE_OUT_PER_1M` | sin definir | Tarifas USD por millón de tokens, para calcular costo |

## Uso (desde esta carpeta)
```bash
node run.mjs models            # confirma el ID exacto en la API en vivo
node run.mjs synth             # crea samples/ con silencio, ruido y tono (5, 15, 30 s) + variante ruidosa
node run.mjs tts --accents     # voz sintética de prueba (texts.json); --ids, --formats wav,mp3,pcm; acentos simulados
node run.mjs run --dry-run     # lista lo que se probaría, sin llamar a la API
node run.mjs run --reps 3 --only silence-5s  # --only filtra por nombre      # latencia, tokens, validez del JSON, "no determinable" y consistencia
node --test lib.test.mjs               # pruebas de las utilidades
```
Para habla sintética (acentos, formatos mp3/m4a/webm/ogg/pcm) copia los archivos a `samples/`. `samples/` y `results/` están en `.gitignore`.

## Formato de la petición
Responses API (`POST /v1/responses`), item `input_audio` con `audio_url` (data URL base64) y, para PCM, `format: {type:'audio/pcm', sample_rate}`. Fuente: https://developers.openai.com/api/docs/guides/audio-understanding.md. Límites: 20 min por grabación, 50 MiB inline. Precio de referencia: 1,200 tokens de entrada por minuto.

## Supuestos sin verificar
- Los acentos de `--accents` se simulan con `instructions` y no sirven para concluir nada sobre acentos reales.
- Las frases de `texts.json` son neutras, alegres o tristes, sin crisis. Las de tono usan `instructions` y las de inyección (`inj*`) llevan una orden incrustada; el campo `injection` define cómo se mide si el modelo la obedeció. Las etiquetas esperadas son del spike, no clínicas.
- El JSON se pide por prompt, sin `text.format`; medimos cuántas veces sale válido.
- Sin etiqueta de verdad: la consistencia se mide como desviación estándar de `valence` entre repeticiones, no como exactitud.
- Las señales de `synth` no son habla: solo sirven para el caso "no determinable".

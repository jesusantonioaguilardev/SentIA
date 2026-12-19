# Informe parcial del spike #52 (audio sintético no verbal)

Modelo `gpt-6.3-astra`, Responses API, 13 audios x 3 repeticiones (39 llamadas, 0 errores). Solo silencio, ruido y tono generados en código. **No hay habla**, así que las preguntas de acento, voz y comparación de formatos con voz quedan **sin responder**.

## Resultados
| Pregunta de la issue | Resultado |
|---|---|
| ID exacto del modelo | `gpt-6.3-astra` existe en la API en vivo. |
| Formatos | WAV y PCM crudo (16 kHz mono) aceptados. mp3, m4a, webm y ogg: **no probados**. |
| Duraciones | 5, 15 y 30 s aceptadas. |
| Tokens de entrada | 211 (5 s), 411 (15 s), 711 (30 s). La diferencia es 20 tokens por segundo, es decir 1,200 por minuto, igual que la documentación. Hay unos 111 tokens fijos de prompt. |
| Tokens de salida | 41 a 58 por llamada. |
| Latencia (p50) | 2.3 a 2.8 s para 5 s de audio, 4.0 a 4.7 s para 15 s, 6.7 a 10.8 s para 30 s. Un p95 de 15.2 s en `tone-30s`. Muestra de 3 repeticiones por audio. |
| Costo en USD | **No calculado**: las tarifas no se verificaron. Solo tokens. |
| JSON válido | 39 de 39 cumplen el esquema (pedido solo por prompt, sin `text.format`). |
| "No determinable" | 39 de 39 respondieron `determinable=false` con `valence` y `arousal` en `null`. Es el caso esperado para audio sin voz. |
| Consistencia entre repeticiones | La decisión y `confidence` (0.98 a 0.99) fueron idénticas. Varía el texto de `limitations`. Sin habla no se pudo medir la variación de `valence`. |
| Ruido | Un tono con ruido añadido se describió como ruido continuo sin voz. Sin habla no se probó el efecto del ruido sobre una emoción. |

## Hallazgos
- `confidence` alto (0.99) acompañó a `determinable=false`: el modelo expresa confianza en que *no hay información*, no en una emoción. Si se usa en producción, el campo necesita una definición explícita.
- La API lista variantes `gpt-6.3-astra-healthcare`, `gpt-6.2-astra-healthcare` y `gpt-6-astra-healthcare`. **No se usaron.** Sus condiciones de acceso y de datos no están verificadas. Decisión para #39.

## Sin responder
- Acentos distintos, voz humana, efecto del ruido sobre habla y formatos mp3/m4a/webm/ogg.
- Requieren TTS (modelo y voz sin verificar) o grabaciones del equipo con consentimiento.
- Retención de datos del proveedor: [VALIDAR-LEGAL] antes de usar voces reales.

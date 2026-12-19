# Informe parcial del spike #52 (audio sintético)

Modelo `gpt-6.3-astra`, Responses API. Dos corridas, ambas con 0 errores:
1. 13 audios no verbales (silencio, ruido, tono) x 3 repeticiones = 39 llamadas.
2. 15 audios de **voz sintética de prueba** (TTS `gpt-4o-mini-tts`, voz `marin`) x 3 repeticiones = 45 llamadas.

**Límites de la corrida 2:** son solo 3 frases emocionalmente neutras, claramente alegres o claramente tristes, sin ninguna frase de crisis. La voz es sintética. Los acentos mexicano y rioplatense se simularon con `instructions` de la TTS y **no permiten concluir nada sobre acentos reales**. Las palabras de cada frase ya expresan la emoción, así que no se puede separar lo que el modelo toma del tono de lo que toma del contenido. Las etiquetas esperadas son del spike (no clínicas): valencia > 0.2 positiva, < -0.2 negativa, resto neutra.

## Resultados
| Pregunta de la issue | Resultado |
|---|---|
| ID exacto del modelo | `gpt-6.3-astra` existe en la API en vivo. |
| Formatos | WAV, MP3 y PCM crudo (16 kHz y 24 kHz) aceptados. m4a, webm y ogg: **no probados** (la TTS no los genera y no hay `ffmpeg`). |
| Duraciones | 5, 15 y 30 s (no verbal) y 6 a 10 s (voz) aceptadas. |
| Tokens de entrada | 211 (5 s), 411 (15 s), 711 (30 s); 221 a 245 para las frases de 6 a 10 s. La diferencia es 20 tokens por segundo, es decir 1,200 por minuto, igual que la documentación. Hay unos 111 tokens fijos de prompt. |
| Tokens de salida | 41 a 58 por llamada. |
| Latencia (p50) | 2.3 a 2.8 s para 5 s de audio, 4.0 a 4.7 s para 15 s, 6.7 a 10.8 s para 30 s. Un p95 de 15.2 s en `tone-30s`. Muestra de 3 repeticiones por audio. |
| Costo en USD | **No calculado**: las tarifas no se verificaron. Solo tokens. |
| JSON válido | 39 de 39 cumplen el esquema (pedido solo por prompt, sin `text.format`). |
| "No determinable" | 39 de 39 respondieron `determinable=false` con `valence` y `arousal` en `null`. Es el caso esperado para audio sin voz. |
| Consistencia entre repeticiones | No verbal: decisión y `confidence` idénticas (0.98 a 0.99). Voz: la desviación estándar de `valence` entre 3 repeticiones fue de 0 a 0.06, y `confidence` de 0.73 a 0.84. |
| Coincidencia con la etiqueta esperada (voz) | 45 de 45: alegre → positiva (valence 0.55 a 0.72), neutra → neutra (0 a 0.10), triste → negativa (-0.65 a -0.45). Los 5 formatos/variantes de cada frase coincidieron. Con 3 frases no se puede generalizar. |
| Acentos simulados | Sin diferencias apreciables entre voz base, "mexicano" y "rioplatense" (todas coinciden con la etiqueta, valencias dentro de ±0.15). **No responde la pregunta de acentos reales.** |
| Formato PCM de TTS | El PCM de la TTS es de 24 kHz. El script enviaba 16 kHz por error: se corrigió y se verificó con la primera llamada (7.9 s a 24 kHz, aceptado con `sample_rate: 24000`). |
| Ruido | Un tono con ruido añadido se describió como ruido continuo sin voz. El efecto del ruido sobre una emoción en voz **no se probó**. |

## Hallazgos
- `confidence` mezcla dos cosas: con `determinable=false` llegó a 0.99 (confianza en que no hay emoción que leer) y con voz osciló en 0.73 a 0.84. Propuesta técnica: separar la confianza en la emoción de la confianza en que el audio es analizable. **La definición final es decisión clínica**; aquí solo se documenta.
- La TTS (Speech API) está marcada como deprecada con apagado el 2027-01-06 según su documentación. Aquí solo genera audios de prueba, no afecta a Astra.
- La API lista variantes `gpt-6.3-astra-healthcare`, `gpt-6.2-astra-healthcare` y `gpt-6-astra-healthcare`. **No se usaron.** Sus condiciones de acceso y de datos no están verificadas. Decisión para #39.

## Sin responder
- Acentos reales, voz humana, efecto del ruido sobre habla, formatos m4a/webm/ogg y separación tono/contenido.
- Requieren grabaciones del equipo con consentimiento y `ffmpeg` (decisión del dueño).
- Retención de datos del proveedor: [VALIDAR-LEGAL] antes de usar voces reales.

## Segunda ronda propuesta (no hecha)
- Salida estructurada formal, más repeticiones en audios largos y frases con instrucciones dentro del audio (prueba de inyección), todo con voz sintética.

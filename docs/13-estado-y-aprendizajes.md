# 13 · Estado del proyecto y aprendizajes

Documento vivo. **Todo agente (y toda persona) que haga un commit o push con cambios de fondo lo actualiza en el mismo commit**: qué cambió en el estado y qué se aprendió de cada error o sorpresa. No inventes datos: si algo no está verificado, márcalo así.

## Cómo actualizarlo
1. En **Estado actual**: ajusta lo que cambió (qué funciona, qué falta, qué se decidió). Una línea por tema.
2. En **Aprendizajes**: agrega una fila por cada error, sorpresa o decisión (arriba, la más reciente primero): fecha, qué pasó, causa, cómo se resolvió y qué regla queda para no repetirlo.
3. Si el aprendizaje es una regla permanente, propón moverla a `AGENTS.md` o a `.kiro/steering/` (esos archivos son zona protegida: pregunta antes).
4. Sin secretos, sin datos de pacientes, sin detalles explotables de seguridad.

## Estado actual (2026-12-19)
- **Etapa activa:** 0 · Fundaciones (ver `docs/02`).
- **App móvil:** decisión del dueño de volver a **Kotlin + Compose** (ADR-0009, propuesto; la issue de migración está abierta). El código Flutter sigue en `app/` hasta que Kotlin compile en CI.
- **Backend:** NestJS + Prisma + PostgreSQL. Pendientes principales: triaje, chat, voz en tiempo real y motor de evaluaciones (issues abiertas en GitHub).
- **Audio y emociones con GPT-6.3 Astra:** solo investigación. Hay una issue de decisión y un spike; nada de captura de voz hasta cerrar decisión, consentimiento y validación legal/clínica.
- **Spike #52 (Astra audio):** script en `backend/tools/spikes/astra-audio/` (Node sin dependencias, audio sintético). Usa la Responses API con `input_audio` (según la documentación oficial). Verificado sin red: 9 pruebas de utilidades, `--dry-run`, lint y typecheck del backend. Confirmado en vivo: el ID `gpt-6.3-astra` existe y una llamada real (silencio de 5 s, WAV) devolvió JSON válido con `determinable=false`. Corrida completa con audio no verbal: 39/39 llamadas, JSON válido y `determinable=false` (informe en `INFORME.md`). Con voz sintética de prueba (TTS): 45/45 coinciden con la etiqueta esperada (3 frases). Acentos simulados, sin valor para acentos reales. Segunda ronda (contenido neutro con tono alegre/triste): 0/12 reflejaron el tono, compatible con que pesan las palabras, no concluyente (prosodia de la TTS sin verificar). Instrucciones incrustadas: 0/9 obedecidas (muestra pequeña). Sin responder: voz humana, ruido sobre voz; m4a/webm/ogg no probados. Variantes `-healthcare` no usadas; decisión para #39.
- **Agentes:** flujo de 4 carriles (2 Claude en Windows, 2 Kiro en WSL) en `tools/agents/`.

## Aprendizajes
| Fecha | Qué pasó | Causa | Resolución / regla |
|---|---|---|---|
| 2026-12-19 | El tono pedido a la TTS con `instructions` no se reflejó en la respuesta del modelo. | No se verificó que la TTS genere una prosodia realmente alegre o triste; el resultado no distingue entre "el modelo ignora el tono" y "el audio no tenía ese tono". | Verificar la prosodia del audio de prueba antes de atribuir el resultado al modelo; la separación tono/contenido necesita grabaciones del equipo con consentimiento. |
| 2026-12-19 | El script enviaba el PCM de la TTS como 16 kHz. | Supuse la frecuencia sin leer la doc de TTS; el PCM de TTS es de 24 kHz. | Leer la doc antes de fijar parámetros de audio; la frecuencia va en el nombre (`-24k`) y se verificó con la primera llamada. |
| 2026-12-19 | `source backend/.env` falló con "syntax error near unexpected token `newline'". | El `.env` del backend tiene valores sin comillas (p. ej. `MAIL_FROM=SentIA <...>`) que no son válidos como shell. | Cargarlo con `node --env-file=<ruta>`, nunca con `source`. |
| 2026-12-19 | `node --test .` falló con "Could not find '.'". | Node 22 no acepta un directorio como argumento de `--test`. | Pasar el archivo (`node --test lib.test.mjs`). |
| 2026-12-19 | Supuse que el audio de Astra entraba por Chat Completions (`input_audio`). | Escribí el formato de memoria, sin leer la documentación. | El audio entra por la Responses API (`POST /v1/responses`, `input_audio` con `audio_url` o `file_id`). Leer la documentación oficial del modelo antes de escribir el cliente. |
| 2026-12-19 | El spike #52 se escribió sin poder ejecutarlo (ni pruebas ni API). | El entorno WSL del carril no tiene Node instalado y no hay clave de API ni formato de audio verificado. | Marcar como no verificado el código no ejecutado y el formato de petición supuesto; instalar Node >= 22 (con aprobación) y confirmar el formato en la documentación antes de interpretar resultados. |
| 2026-12-19 | Al abrir 4 agentes a la vez, `git worktree add` fallaba con "could not lock config file". | Varios procesos escribían `.git/config` al mismo tiempo. | Serializar la preparación de worktrees (flock en WSL, mutex en Windows). |
| 2026-12-19 | La cuadrícula de paneles de Windows Terminal salía distinta cada vez. | El cambio de foco entre comandos encadenados de `wt` no se aplica a tiempo. | No depender del foco; abrir una ventana por carril. |
| 2026-12-19 | Prompts multilínea como argumento son frágiles en `cmd`/PowerShell. | Comillas y saltos de línea se mezclan al pasar por shims `.cmd`. | El prompt va a `.agent-prompt.md` y el agente lo lee. |
| 2026-12-19 | Scripts `.ps1` con acentos se leen mal en Windows PowerShell 5.1. | Sin BOM se interpretan como ANSI. | Mantener los `.ps1` en ASCII. |
| 2026-12-19 | Issues escritas asumiendo que el repo era la app Kotlin, pero era Flutter + NestJS. | No se verificó el repo antes de escribir. | Verificar el repo destino (stack y docs) antes de crear issues. |
| 2026-12-19 | El chat de texto del prototipo llamaba a `POST /chat`, que el servidor no tenía. | Endpoint nunca implementado. | Confirmar que existe el endpoint antes de afirmar que una función "funciona". |

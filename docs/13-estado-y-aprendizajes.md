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
- **Backend:** NestJS + Prisma + PostgreSQL. Pendientes principales: chat, voz en tiempo real y motor de evaluaciones (issues abiertas en GitHub).
- **Triaje (#42, rama `agent/claude-1-42`):** `POST /v1/triage` listo con proveedor simulado; sin proveedor LLM real (`LLM_PROVIDER=none` → siempre respuesta neutra). Falta: proveedor principal [PENDIENTE], prompt y reglas de instrumentos [VALIDAR-CLÍNICO], léxico de respaldo (#30), registro en `risk_events` (migración), límites en Redis si hay varias instancias.
- **Audio y emociones con GPT-6.3 Astra:** solo investigación. Hay una issue de decisión y un spike; nada de captura de voz hasta cerrar decisión, consentimiento y validación legal/clínica.
- **Motor de evaluaciones (#45):** `backend/src/modules/assessments/` tiene esquema zod de definiciones, scoring puro (suma + bandas + reglas de seguridad) y cargador de `definitions/<code>.v<n>.json`; probado solo con un instrumento sintético. Sin contenido real de ASQ/TOP-8 (falta hoja de referencia, licencia y versión validadas [VALIDAR-CLÍNICO] [VALIDAR-LEGAL]), sin persistencia ni cifrado (`prisma/`, PR aparte con autorización) y sin integración con SafetyGate (bloqueada por el mapeo ASQ→nivel en `docs/12`). HAM-A queda fuera: `docs/02` la reserva al especialista; inferirla del comportamiento sería una decisión nueva con validación clínica y legal.
- **Agentes:** flujo de 4 carriles (2 Claude en Windows, 2 Kiro en WSL) en `tools/agents/`.

## Aprendizajes
| Fecha | Qué pasó | Causa | Resolución / regla |
|---|---|---|---|
| 2026-12-19 | La revisión del motor de evaluaciones encontró que ids de opción repetidos en un ítem no se detectaban (el scoring tomaba el primero). | El esquema validaba bandas y reglas de seguridad, pero no la unicidad de opciones. | El esquema ahora rechaza ids de opción duplicados por ítem. Regla: validar unicidad de ids en todo esquema de definiciones data-driven. |
| 2026-12-19 | En el carril kiro-2 (WSL) no corrían lint ni tests del backend. | WSL solo tenía el `npm` de Windows (rutas UNC no soportadas) y no había `node_modules`; además `npm ci` dio timeout de red. | Instalar Node de Linux y usar `npm ci --fetch-timeout=120000 --fetch-retries=5`. Verificar el entorno antes de escribir código; no hacer commit sin correr lint, typecheck y tests. |
| 2026-12-19 | Los carriles de Claude usaban el modelo por defecto (grande y costoso). | No había forma de elegir modelo por carril. | Columna `modelo` en `tools/agents/agents.conf` (Sonnet para código); el agente principal audita los resultados. |
| 2026-12-19 | El triaje quedó listo para conectar un LLM real aunque el respaldo de crisis seguía siendo un marcador que siempre devuelve 0. | Un marcador "temporal" puede llegar a producción si nada lo impide al configurar. | Protección de arranque en `TriageModule`: con `LLM_PROVIDER` distinto de `none` y `PendingCrisisFallback`, la app no inicia. Los marcadores en zonas de seguridad deben bloquear el arranque, no solo llevar un TODO. |
| 2026-12-19 | La issue de triaje pedía usar `LlmProvider` y el léxico de SafetyGate, pero ninguno existía en el código. | Las issues citaban la arquitectura de `docs/` como si ya estuviera implementada. | Antes de planear, buscar en el código cada pieza que la issue da por hecha; si falta, dejar un puerto con marcador y decirlo. |
| 2026-12-19 | `npm run openapi:export` falló sin mensaje en un worktree nuevo. | El export valida el entorno y el worktree no tiene `.env` (el script corre con `logger: false`). | En worktrees, exportar con las variables de solo-CI del workflow (o copiar `.env.example` y rellenar). |
| 2026-12-19 | `npm ci` avisó que bloqueó scripts de instalación (argon2, prisma, unrs-resolver). | npm pide aprobar install-scripts de dependencias. | Los tests pasaron igual; si falla argon2 nativo, revisar `npm install-scripts ls`. |
| 2026-12-19 | Al abrir 4 agentes a la vez, `git worktree add` fallaba con "could not lock config file". | Varios procesos escribían `.git/config` al mismo tiempo. | Serializar la preparación de worktrees (flock en WSL, mutex en Windows). |
| 2026-12-19 | La cuadrícula de paneles de Windows Terminal salía distinta cada vez. | El cambio de foco entre comandos encadenados de `wt` no se aplica a tiempo. | No depender del foco; abrir una ventana por carril. |
| 2026-12-19 | Prompts multilínea como argumento son frágiles en `cmd`/PowerShell. | Comillas y saltos de línea se mezclan al pasar por shims `.cmd`. | El prompt va a `.agent-prompt.md` y el agente lo lee. |
| 2026-12-19 | Scripts `.ps1` con acentos se leen mal en Windows PowerShell 5.1. | Sin BOM se interpretan como ANSI. | Mantener los `.ps1` en ASCII. |
| 2026-12-19 | Issues escritas asumiendo que el repo era la app Kotlin, pero era Flutter + NestJS. | No se verificó el repo antes de escribir. | Verificar el repo destino (stack y docs) antes de crear issues. |
| 2026-12-19 | El chat de texto del prototipo llamaba a `POST /chat`, que el servidor no tenía. | Endpoint nunca implementado. | Confirmar que existe el endpoint antes de afirmar que una función "funciona". |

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
- **App Kotlin (issue #40, en curso):** vive temporalmente en `app/android-kotlin/` porque la raíz de `app/` sigue ocupada por Flutter. **Al retirar Flutter (PR aparte) se mueve a `app/` con `git mv`.** Pantalla de estado contra `GET /v1/health` con el cliente generado (módulo `:sentia-api`). Compila `assembleDevDebug` con flavors `dev`/`staging`/`prod` (`com.sentia.app[.dev|.staging]`).
- **App Kotlin, alcance acordado con el dueño (2026-12-19):** `AuthRepository` solo como interfaz (nada de contraseñas en el cliente; auth del backend en Etapa 1). Chat con `PreviewChatRepository` **falso**: no simula respuestas de IA, no envía ni guarda nada; se reemplaza al existir `POST /v1/chat` (#44). **No se portan** del prototipo: motor de evaluaciones (#45), voz (#43), números de emergencia ni textos diagnósticos. Falta el botón de ayuda de crisis en el chat (docs/08; zona protegida, pendiente de confirmación).
- **Cliente Kotlin de la API:** generador `kotlin` (`jvm-retrofit2` + `kotlinx_serialization`) en `backend/openapitools.json`, salida en `app/android-kotlin/sentia-api`. Se regenera con `npx openapi-generator-cli generate --generator-key kotlin` desde `backend/`; **aún no está en `npm run contract`** (pendiente de aprobación del dueño). Al mover la app a `app/`, actualizar la ruta `output`.
- **Versiones Kotlin verificadas compilando (2026-12-19):** Gradle 9.9.4, AGP 9.5.3 (Kotlin integrado), Kotlin 2.4.21, KSP 2.3.16, Hilt 2.61, Compose BOM 2026.12.00, core-ktx 1.20.0, activity-compose 1.13.1, lifecycle 2.11.1, navigation-compose 2.10.2, hilt-navigation-compose 1.4.0, JDK 21, `compileSdk` 37.2, `targetSdk` 37, `minSdk` 24 (pendiente en docs/12). Pasan `assembleDevDebug`, `assembleProdRelease` (R8), `lintDevDebug` y los tests unitarios.
- **Backend:** NestJS + Prisma + PostgreSQL. Pendientes principales: triaje, chat, voz en tiempo real y motor de evaluaciones (issues abiertas en GitHub).
- **Audio y emociones con GPT-6.3 Astra:** solo investigación. Hay una issue de decisión y un spike; nada de captura de voz hasta cerrar decisión, consentimiento y validación legal/clínica.
- **Agentes:** flujo de 4 carriles (2 Claude en Windows, 2 Kiro en WSL) en `tools/agents/`.

## Aprendizajes
| Fecha | Qué pasó | Causa | Resolución / regla |
|---|---|---|---|
| 2026-12-19 | Con Kotlin 2.5.0 falló `hiltJavaCompile` ("maximum supported version is 2.4.0"). | Hilt 2.61 trae un `kotlin-metadata-jvm` que solo lee metadata hasta Kotlin 2.4. | Quedarse en Kotlin 2.4.21 hasta que Hilt soporte 2.5; subir Kotlin solo compilando con KSP/Hilt. |
| 2026-12-19 | Casi se cuela `mockwebserver` como dependencia de test sin aprobación. | Reflejo de usar la herramienta habitual. | Las dependencias de test también requieren aprobación; las APIs generadas son interfaces y se prueban con fakes. |
| 2026-12-19 | El cliente Kotlin generado convertía `birthYear` y `expiresIn` en `BigDecimal` con `@Contextual`, y su `Serializer` registraba adaptadores de `java.time` (fallan en Android < 26 sin desugaring). | En `openapi.yaml` esos campos son `type: number`, no `integer`; el generador trae infraestructura pensada para JVM. | `typeMappings: number → kotlin.Double` y excluir `Serializer`, adaptadores, `ApiClient` y `auth/` en `.openapi-generator-ignore`. Pendiente (backend): declarar esos campos como `integer`. |
| 2026-12-19 | AndroidX actual (core 1.20, Compose 1.13) no compilaba con `compileSdk 36`. | Esas versiones exigen compilar contra Android 37.1 o mayor. | Instalar `platforms;android-37.2` con `sdkmanager` y declarar `compileSdk { version = release(37) { minorApiLevel = 2 } }`. El CI de Android necesitará esa plataforma. |
| 2026-12-19 | AGP 9 rechazó `resValue` en los flavors. | En AGP 9 `resValues` viene desactivado por defecto. | Activar `buildFeatures { resValues = true }`. |
| 2026-12-19 | `local.properties` escrito con `echo` desde Git Bash rompió Gradle (error de codificación unicode). | Las barras invertidas de la ruta de Windows se interpretaron como escapes. | Escribir `sdk.dir` con barras normales (`C:/Users/...`). |
| 2026-12-19 | Al abrir 4 agentes a la vez, `git worktree add` fallaba con "could not lock config file". | Varios procesos escribían `.git/config` al mismo tiempo. | Serializar la preparación de worktrees (flock en WSL, mutex en Windows). |
| 2026-12-19 | La cuadrícula de paneles de Windows Terminal salía distinta cada vez. | El cambio de foco entre comandos encadenados de `wt` no se aplica a tiempo. | No depender del foco; abrir una ventana por carril. |
| 2026-12-19 | Prompts multilínea como argumento son frágiles en `cmd`/PowerShell. | Comillas y saltos de línea se mezclan al pasar por shims `.cmd`. | El prompt va a `.agent-prompt.md` y el agente lo lee. |
| 2026-12-19 | Scripts `.ps1` con acentos se leen mal en Windows PowerShell 5.1. | Sin BOM se interpretan como ANSI. | Mantener los `.ps1` en ASCII. |
| 2026-12-19 | Issues escritas asumiendo que el repo era la app Kotlin, pero era Flutter + NestJS. | No se verificó el repo antes de escribir. | Verificar el repo destino (stack y docs) antes de crear issues. |
| 2026-12-19 | El chat de texto del prototipo llamaba a `POST /chat`, que el servidor no tenía. | Endpoint nunca implementado. | Confirmar que existe el endpoint antes de afirmar que una función "funciona". |

# Bitácora de Desarrollo - SentIA2

Este documento registra los cambios, decisiones arquitectónicas y comandos utilizados en el proyecto para mantener un control total y facilitar el aprendizaje.

## 2026-12-19 - App Kotlin: ayuda inmediata en el chat (issue #40, zona protegida confirmada)

- `features/safety` en Kotlin: `ApiSafetyRepository` (solo `GET /v1/safety/resources`, copia local de la última respuesta del servidor), `HelpViewModel` y `HelpScreen` (llamar abre el marcador; enlace a la fuente oficial; marca de validación clínica fuera de prod).
- `CrisisHelpButton` (shared) en la barra del chat; ruta `help`. Textos [VALIDAR-CLÍNICO] en `strings.xml`.
- Verificado: 31 tests, lint, release con R8 y emulador (con servidor ficticio, con copia guardada y sin nada).
## 2026-12-19 - App Kotlin: layout responsive (issue #47)

- `shared/layout/WindowSize.kt`: clases de tamaño de ventana (Compact/Medium/Expanded en ancho y alto) con límites en `Breakpoints` del tema, margen, separación y columnas por clase; `ProvideWindowSize` en `SentiaApp`. Sin dependencias nuevas.
- `shared/layout/ResponsiveLayouts.kt`: `ResponsiveLayout`, `ConstrainedContent`, `ResponsiveGrid`, `ListDetailLayout`.
- Catálogo: desplazable, centrado, con sección de ventana y paneles, y previews en 9 tamaños (incluye plegable y texto ×2). `WindowSizeTest`.
- Sin cambios en `ChatScreen` ni `StatusScreen`.

## 2026-12-19 - App Kotlin: sistema de diseño "Serena & Calma" (issue #46)

- Tokens completados en `app/theme/Tokens.kt` (rellenos, formas, bordes, elevación, tamaños) y formas de Material en el tema. `ThemeMode` (sistema/claro/oscuro); por defecto sigue el sistema.
- Componentes en `shared/components/`: `SentiaButton` (principal/secundario/discreto), `SentiaTextField`, `SentiaCard` (tonos), `MessageBubble`, `SentiaChip` (con marca de selección), `SentiaTopBar`, `SentiaProgressBar`/`SentiaLoading`, `AiNotice` (recibe el texto; redacción [VALIDAR-LEGAL]). Catálogo en `ComponentCatalog.kt` (previews claro y oscuro).
- `ThemeContrastTest`: contraste AA en ambos temas. Sin dependencias nuevas; sin cambios en pantallas existentes.

## 2026-12-19 - App Kotlin: esqueleto (issue #40)

- `app/android-kotlin/`: proyecto Gradle (Kotlin + Compose + Hilt), flavors `dev`/`staging`/`prod` con `applicationId` `com.sentia.app`, tema "Serena & Calma", `Result`/`Failure`, `AppConfig` por flavor y pantalla de estado mínima. Sin claves de proveedores.
- Comandos (desde `app/android-kotlin/`): `./gradlew assembleDevDebug testDevDebugUnitTest`. Requiere JDK 21 y la plataforma Android 37.2.
- Cliente generado `:sentia-api` (Retrofit + kotlinx.serialization) desde `backend/openapi.yaml`; `core/network` arma Retrofit/OkHttp sin logging de cuerpos. Feature `status` completo (domain → data → ViewModel → pantalla) como referencia, con tests.
- `AuthRepository` (solo interfaz) y chat de vista previa con repositorio falso que no genera respuestas (hasta #44).
- Fuente Plus Jakarta Sans empaquetada con su licencia OFL (sin dependencia nueva). Verificado a ojo en emulador (API 36.1): estado, error de red y chat de vista previa.
- El código Flutter no se toca; se retira en un PR aparte cuando Kotlin compile en CI.
## 2026-12-19 - Triaje: POST /v1/triage (issue #42)

- Módulo `backend/src/modules/triage`: DTO con zod, `ConsentGuard`, salida del LLM validada con zod (`assessment`, `urgency`, `transitionMessage`); respuesta inválida, falla, expiración o límite = resultado neutro (`source: "fallback"`), nunca error.
- Interfaz `LlmProvider` mínima dentro de `triage/llm/` (se mudará a `modules/ai`). Único proveedor: `none` (proveedor principal [PENDIENTE]); modelo, timeout, tokens y límites por config (`TRIAGE_*`).
- Respaldo de crisis como puerto `CrisisFallback`; corre siempre y se toma el máximo. Implementación marcador (devuelve 0) hasta el léxico de #30.
- Con urgencia ≥ 2 no se devuelve texto generado (docs/08). En prod no se llama al LLM mientras el prompt no tenga aprobación clínica.
- Protección de arranque: con `LLM_PROVIDER` distinto de `none` y el respaldo marcador, la app no inicia (falta léxico de #30).
- Límite por usuario en memoria (por minuto y por día); sin tabla `risk_events` aún (requiere migración).
- `openapi.yaml` y cliente Dart regenerados.

## 2026-12-19 - Kiro, flujo multi-agente y decisión de volver a Kotlin

- Decisión del dueño: la app móvil vuelve a **Kotlin + Jetpack Compose** (ADR-0009, propuesto); el backend sigue en NestJS.
- Soporte para Kiro: `.kiro/steering/` (producto, tecnología, estructura y guardrails siempre activos; guías por tipo de archivo) y regla de "preguntar primero" en `AGENTS.md`.
- `tools/agents/`: lanzador de 4 terminales (2 Claude en Windows, 2 Kiro en WSL), cada una en su worktree y su issue.
- Gobernanza: plantilla de PR y `CODEOWNERS` para las zonas protegidas.
- Issues nuevas: UI (diseño, responsive, fluidez, accesibilidad), audio y emociones con GPT-6.3 Astra (decisión, spike, backend, consentimiento, validación) y migración a Kotlin.

## 2026-10-25 - Repo en GitHub y CI en verde

- Remoto `origin` = github.com/jesusantonioaguilardev/SentIA. Su scaffold anterior (3 commits de agosto) se integró con merge `-s ours`: se conserva el historial, se descarta el contenido. Eliminado `android_old/`.
- CI falló la primera vez y se corrigió: e2e dependía del `.env` local; un `.g.dart` desactualizado; falso positivo de gitleaks en el README de plantilla de NestJS (`.gitleaksignore`).
- Dependabot: ignora mayores de `@nestjs/*`, Prisma y `google_fonts`; agrupa menores y parches.
- Decisiones: MVP B2C (ADR-0006); alcance del borrado de cuenta propuesto (ADR-0007, falta validación legal).

---

## 2026-10-10 - Etapa 0: fundaciones

### Decisiones
- **Monorepo** `app/` + `backend/` (ADR-0005). **Bundle id** `com.sentia.app` (+ `.dev`, `.staging`).
- **Flutter 3.47.5** (antes 3.35.0). Riverpod 3, freezed 4, go_router 18, very_good_analysis 11, logger.
- Cliente de API generado con **openapi-generator (dart-dio)** en `app/packages/sentia_api`.
- Textos heredados pasan a ARB al reescribir cada pantalla; el código nuevo ya usa ARB.

### Backend (`backend/`)
NestJS 11, config validada con zod, helmet, CORS cerrado, prefijo `/v1`, pino con `traceId` y redacción, formato de error común, Prisma 7 (sin modelos), `GET /v1/health`, Swagger en `/docs`, `openapi.yaml`, docker-compose con pgvector. 4 tests unitarios + 3 e2e.

### App (`app/`)
- Reorganizada a feature-first (`app/`, `core/`, `features/`, `shared/`, `l10n/`). Código muerto eliminado (capa de datos de ánimo sobre `SharedPreferences`, que nunca se conectó; modelos y repos de chat sin uso).
- Flavors Android dev/staging/prod (`main_<flavor>.dart`), HTTP en claro solo en dev hacia 10.0.2.2.
- `Result`/`Failure`, `AppLogger` con redacción, `ResponsiveLayout` + breakpoints, tokens de diseño, shell adaptativo (bottom nav / rail), ARB.
- Feature `status` ("Hola, soy SentIA") que llama a `/v1/health` con el cliente generado.
- `MoodScreen` (existía sin ruta) conectada a la pestaña Historial.
- Corregido: `RoundedBottomNav` con altura fija se desbordaba con texto grande.
- 26 tests; `flutter analyze` sin issues.

### Problemas encontrados
- `prisma@latest` apunta a una RC (8.0.0-rc) → se fijó 7.10.0. `@nestjs/config` 12 es solo ESM → 4.x.
- `prisma init` instaló "skills" de agentes de terceros (`.agents/`, `.claude/`, `.windsurf/`) → eliminadas sin usar.
- `google_fonts` 9 requiere `material_ui` → fijado 8.2.1.
- Flutter 3.47 exige Gradle ≥ 8.14 → Gradle 9.3.1, AGP 9.1.0, Kotlin 2.4.0 (versiones del template), `resValues` habilitado.

### Pendiente para cerrar Etapa 0
- Flavors de iOS (requiere Mac). Probar `/v1/health` con BD real (Docker Desktop).

---

## 2026-10-10 - Documentación para agentes y revisión de docs/

### Tareas Realizadas:
1. **Revisión de `docs/`** (00–12 + ADRs) contra el código actual. El código es anterior a los docs; la deuda quedó inventariada en `CLAUDE.md`.
2. **Creados `CLAUDE.md` y `AGENTS.md`** en la raíz (entregable transversal de Etapa 0).
3. **Docs actualizados:** `12` (nuevas decisiones pendientes: modelo de negocio y borrado vs auditoría como bloqueantes de Etapa 1, monorepo, bundle id, feature flags, set de evaluación de crisis, edad autodeclarada); `08` (recursos de crisis empaquetados para offline; separación tuning/holdout); `03` (streaming fuera del codegen; cifrado en reposo vs envío al LLM); `02` (tareas de migración y git); `00` (enlaces a AGENTS/CLAUDE).
4. **Modo oscuro forzado temporalmente** en `lib/app.dart` (`TODO(etapa-1)`: preferencia en Ajustes).

---

## [Fecha Actual] - Resolución de Errores de Sincronización y Compilación

### Tareas Realizadas:
1. **Saneamiento de Entorno:** Se identificó un conflicto en la caché (`Invalid depfile`) y falta de archivos generados. Se estableció el flujo de limpieza profunda.
2. **Corrección de app_theme.dart:** Se cambió `CardTheme` por `CardThemeData` (clase de configuración correcta) eliminando el error de asignación de tipos en el constructor del tema.
3. **Compatibilidad de Colores:** Se migró temporalmente de `.withValues()` a `.withOpacity()` para asegurar compatibilidad con versiones del SDK de Flutter inferiores a la 3.24 si fuera el caso del usuario.
4. **Validación de Dependencias:** Se confirmó que `intl` está presente para el correcto funcionamiento del historial emocional.

### Comandos de "Rescate" (Si ves todo en rojo):
1. `flutter clean`: Borra la basura técnica de compilaciones fallidas.
2. `flutter pub get`: Descarga las librerías necesarias.
3. `dart run build_runner build --delete-conflicting-outputs`: **INDISPENSABLE**. Genera los archivos `.g.dart` de Riverpod. Sin esto, los providers no existen para Flutter.

---

## [Fecha Anterior] - Implementación de Arquitectura Legal y Flujo de Onboarding
... (Historial conservado) ...

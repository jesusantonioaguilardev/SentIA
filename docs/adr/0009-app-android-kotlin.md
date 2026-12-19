# ADR-0009: App Android nativa en Kotlin (reemplaza a Flutter)

- **Estado:** Propuesto — decisión tomada por el dueño el 2026-12-19; pendiente de revisión en el PR que la introduce.
- **Fecha:** 2026-12-19
- **Reemplaza a:** [ADR-0001](0001-flutter-app-movil.md) (en lo que respecta a la app móvil)

## Contexto
La app de SentIA se prototipó en Kotlin + Jetpack Compose (voz en tiempo real, motor de evaluaciones, chat) mientras el monorepo se fundó con Flutter. El dueño decidió volver a Kotlin. El backend (NestJS + Prisma + PostgreSQL) no cambia.

## Decisión
- La app móvil es **Kotlin + Jetpack Compose**, Android primero.
- El backend sigue siendo NestJS; el contrato es `backend/openapi.yaml` y el cliente Kotlin se **genera** (`backend/openapitools.json`).
- Las reglas de `AGENTS.md`, los módulos de seguridad y los límites legales/clínicos de `docs/` aplican igual.
- Identificador de la app: `com.sentia.app` (dev `.dev`, staging `.staging`), ya decidido en `docs/12`.

## Alternativas consideradas
- **Seguir con Flutter:** una sola base para Android e iOS y el esqueleto ya montado, pero obliga a reescribir el prototipo de voz y evaluaciones.
- **Kotlin Multiplatform más tarde:** posible para iOS; no se decide ahora.

## Consecuencias
- iOS requiere una decisión aparte (Kotlin Multiplatform, app nativa o Flutter) y un Mac para compilar.
- Hay que reescribir `docs/04` y el CI de la app; el código Flutter se retira en un PR aparte cuando Kotlin compile en CI.
- Se mantienen las reglas de responsive, accesibilidad y diseño de `docs/04` y ADR-0008, adaptadas a Compose.
- Seguimiento: issue de migración a Kotlin y issue de CI de Android.

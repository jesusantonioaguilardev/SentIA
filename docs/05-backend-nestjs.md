# 05 · Backend NestJS

Carpeta `backend/` del monorepo ([ADR-0005](adr/0005-monorepo.md)). Monolito modular TypeScript (strict).

## Stack
| Necesidad | Elección |
|---|---|
| Framework | NestJS (Node LTS) |
| ORM | Prisma (migraciones versionadas) |
| BD | PostgreSQL 16+ con `pgvector` (Etapa 5) |
| Validación | `class-validator` / DTOs; config validada al arrancar |
| Auth | Passport JWT (access 15 min, refresh rotativo con detección de reuso), argon2id |
| MFA | TOTP para especialista/admin |
| Tiempo real | `@nestjs/websockets` (Socket.IO o ws) / SSE para streaming de chat |
| Colas [ESC] | BullMQ + Redis |
| Docs API | `@nestjs/swagger` → exporta `openapi.yaml` |
| Logs | pino con redacción de campos sensibles |
| Seguridad HTTP | helmet, CORS restrictivo, rate limit (`@nestjs/throttler`) |

## Estructura
```
src/
  main.ts
  app.module.ts
  common/            # guards (Auth, Roles, Consent, Ownership), interceptors, filters, crypto, pagination
  config/
  modules/
    auth/ users/ consent/ audit/
    chat/            # sesiones y mensajes
    ai/              # AiGateway + providers/{openai,gemini}.provider.ts
    safety/          # SafetyGate, reglas, clasificador, protocolo
    memory/          # resúmenes y contexto
    mood/
    assessments/     # motor de cuestionarios + definiciones JSON
    profile/         # perfil emocional
    voice/           # Etapa 4
    notifications/   # push, correo; historial auditado
    specialists/     # vínculos, notas, metas, umbrales (Etapa 4–5)
    knowledge/       # RAG (Etapa 5)
    admin/           # Etapa 5
prisma/schema.prisma
test/                # e2e
```
Cada módulo: `*.module.ts`, `*.controller.ts`, `*.service.ts`, `dto/`, `*.spec.ts`. Controllers sin lógica de negocio.

## Convenciones de API
- REST, prefijo `/v1`. JSON camelCase. Fechas ISO-8601 UTC.
- Errores: `{ "error": { "code": "CONSENT_REQUIRED", "message": "...", "traceId": "..." } }`.
- Paginación por cursor: `?cursor=&limit=`.
- Idempotencia en POST críticos con header `Idempotency-Key`.
- Versionado: cambios incompatibles → `/v2`.

## Endpoints principales (MVP)
```
POST   /v1/auth/register | login | refresh | logout | logout-all | password/forgot | password/reset   ✔ Etapa 1
GET    /v1/me   PATCH /v1/me   DELETE /v1/me (con contraseña)   DELETE /v1/me/emergency-contact          ✔
GET    /v1/me/export                                            (ARCO)                                ✔
GET    /v1/consents/current   GET /v1/me/consents   POST /v1/consents (acepta o retira una versión)   ✔
POST   /v1/account-deletion-requests | /confirm   + páginas web /eliminar-cuenta, /restablecer-contrasena ✔
POST   /v1/triage                            (sugiere test, urgencia y transición; nunca falla al usuario) ✔ sin proveedor LLM aún
POST   /v1/chat                              (SSE; `sessionId` opcional)        ✔ sin proveedor LLM aún
GET    /v1/chat/sessions   GET /v1/chat/sessions/:id/messages   [PENDIENTE: requieren persistencia cifrada]
POST   /v1/mood/entries            GET /v1/mood/entries?from=&to=
GET    /v1/assessments             POST /v1/assessments/:code/responses
GET    /v1/profile/emotional
GET    /v1/safety/resources                  (recursos de crisis por país)
GET    /v1/health
```

## Chat: `POST /v1/chat`
Cuerpo: `{ "message": string (1–4000), "sessionId"?: uuid }`. Sin `sessionId` se abre una sesión nueva; su id llega en el evento `meta`. Guards: Auth y `ConsentGuard`. El historial vive en memoria, por usuario y con TTL (se pierde al reiniciar); la persistencia cifrada queda pendiente (`prisma/`).

Respuesta `200` con `Content-Type: text/event-stream`. Cada evento es `event: <nombre>` y `data: <JSON>`:

| Evento | Datos | Cuándo |
|---|---|---|
| `meta` | `{ sessionId, riskLevel }` (0–3) | Siempre primero |
| `delta` | `{ text }` | Fragmento de la respuesta generada; solo con riesgo < 2 |
| `crisis` | `{ level, code: "CRISIS_RESPONSE", resourcesPath }` | Riesgo entrante ≥ 2. No se llama al LLM y no hay texto generado: la app muestra su respuesta de crisis aprobada y los recursos de `resourcesPath` |
| `replaced` | `{ code: "SAFE_REPLACEMENT" }` | La revisión de salida descartó la respuesta generada; la app muestra su mensaje seguro |
| `done` | `{ source: "llm" \| "crisis" \| "replaced" }` | Siempre último |

- La respuesta se genera completa y se revisa con SafetyGate antes de emitirse; los `delta` son fragmentos de texto ya aprobado, no tokens en vivo.
- Los textos de crisis y de reemplazo no los genera ni los envía el backend ([08](08-seguridad-y-crisis.md)).
- Los errores se devuelven antes de abrir el flujo, con el formato común: `VALIDATION_ERROR` (400), `CONSENT_REQUIRED` (403), `RATE_LIMITED` (429, límites por usuario por minuto y por día) y `CHAT_UNAVAILABLE` (503: sin proveedor, timeout o respuesta vacía). La crisis entrante nunca se limita ni depende del proveedor.
- Con `LLM_PROVIDER=none` (valor por defecto) solo responde la rama de crisis; el resto da `CHAT_UNAVAILABLE`.
- Límites y topes (mensajes por minuto y día, tokens de salida, turnos y caracteres de contexto, TTL) se configuran con las variables `CHAT_*` (`backend/.env.example`).

## Autorización
- `RolesGuard` (`user`, `specialist`, `admin`) + `OwnershipGuard` (el recurso pertenece al usuario o a un paciente vinculado con consentimiento vigente).
- `ConsentGuard` en rutas que procesan datos sensibles.
- Acceso de admin a contenido de usuario: requiere motivo y queda en `audit_log`.

## Cifrado
- TLS en tránsito. Cifrado en reposo del disco/BD (proveedor).
- **Cifrado a nivel de campo** (AES-256-GCM, envelope encryption con KMS) para: contenido de mensajes, notas, respuestas de tests, transcripciones, contacto de emergencia.
- Rotación de llaves documentada.

## Borrado de cuenta
Alcance propuesto (qué se borra y qué se conserva seudonimizado): [ADR-0007](adr/0007-borrado-de-cuenta.md).
- Implementado (Etapa 1): `DELETE /v1/me` borra de inmediato cuenta, perfil y tokens (cascada); consentimientos y `audit_log` quedan ligados solo a `subject_id`. Plazo de retención de lo conservado [VALIDAR-LEGAL].
- Access tokens llevan `iatMs`; logout-all y cambio de contraseña los invalidan vía `users.tokens_valid_after`.

## Observabilidad
- `traceId` por petición; métricas (latencia, errores, costo IA por usuario); alertas de seguridad.
- Nunca loguear bodies de chat/tests.

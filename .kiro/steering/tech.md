---
inclusion: always
---

# Tecnología

| Parte | Pila | Guía |
|---|---|---|
| App Android | Kotlin + Jetpack Compose, Material 3, Hilt, MVVM/Clean (decisión del dueño, ver ADR-0009) | #[[file:docs/adr/0009-app-android-kotlin.md]] |
| Backend | NestJS 11, Prisma 7, PostgreSQL, Node ≥ 22 | #[[file:docs/05-backend-nestjs.md]] |
| Contrato | `backend/openapi.yaml` → cliente generado (`openapitools.json`) | #[[file:docs/03-arquitectura.md]] |
| IA | Solo desde el backend, detrás de interfaces de proveedor (`LlmProvider`, `SttProvider`, `TtsProvider`) | #[[file:docs/adr/0003-proveedores-ia-desacoplados.md]] |

## Reglas técnicas
- Proveedor y **modelo de IA por configuración**, nunca escritos en el código.
- La app **nunca** llama a OpenAI ni a otro proveedor de IA: solo al backend.
- Sin secretos en el repo, en `BuildConfig` ni en logs. Variables de entorno; `.env.example` sin valores reales.
- No edites archivos generados (cliente de la API). Regenera con `npm run contract`.
- Dependencias nuevas: justifícalas y espera aprobación del dueño.
- Textos de interfaz en recursos (`strings.xml` / ARB), no en el código.

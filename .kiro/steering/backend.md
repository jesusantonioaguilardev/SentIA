---
inclusion: fileMatch
fileMatchPattern: "backend/**"
---

# Backend NestJS

Guía: #[[file:docs/05-backend-nestjs.md]]. Contrato: #[[file:docs/03-arquitectura.md]].

- Un módulo por dominio en `src/modules/<dominio>`: controller, service, DTOs con validación, pruebas.
- Errores con el formato `{ error: { code, message, traceId } }`; nada de trazas ni datos sensibles hacia el cliente ni a logs.
- Guards: Auth, Ownership y Consent. No los saltes, ni siquiera para probar.
- Migraciones de Prisma y cifrado de campos: zona protegida, confirma antes.
- Si cambias la API: actualiza `openapi.yaml` y ejecuta `npm run contract`.
- Verifica antes de terminar: `npm run lint:check`, `npm run typecheck`, `npm test`, `npm run test:e2e`.
- Pruebas con el proveedor de IA simulado; nunca llames a la API real en pruebas automáticas.

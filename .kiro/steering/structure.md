---
inclusion: always
---

# Estructura del repositorio

```
app/        App móvil (hoy Flutter; migrando a Kotlin, ver ADR-0009 y la issue de migración)
backend/    API NestJS + Prisma (src/modules/<dominio>, prisma/, openapi.yaml)
docs/       Fuente de verdad: 00–12 y ADRs (docs/adr)
tools/agents/  Lanzador multi-agente (Claude + Kiro en WSL)
.kiro/      Steering y hooks de Kiro
.github/    CI, plantilla de PR, CODEOWNERS
```

- Cada módulo del backend: `controller`, `service`, `dto`, pruebas junto al código; guards de Auth, Ownership y Consent.
- App: capas `presentation → domain ← data`; la lógica de negocio no vive en composables ni widgets.
- Lee el módulo y sus pruebas antes de editar. Cambios mínimos y enfocados.
- Arquitectura detallada: #[[file:docs/03-arquitectura.md]]
- Verificaciones obligatorias antes de terminar: #[[file:docs/10-calidad-y-pruebas.md]]

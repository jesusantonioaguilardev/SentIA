---
inclusion: always
---

# Lineamientos: no te salgas de ellos. Si dudas, pregunta primero.

Reglas completas y vinculantes: #[[file:AGENTS.md]] y #[[file:docs/11-guia-para-agentes-ia.md]]. Lo de abajo es un resumen, no un sustituto.

## Regla principal
**Si lo que vas a hacer se sale de los lineamientos, DETENTE y pregunta al dueño antes de hacerlo.** Eso incluye: tocar una zona protegida, agregar una dependencia, cambiar CI o configuración de agentes, ampliar el alcance de la issue, o algo que contradiga `docs/`. Una autorización dada para una acción no vale para otra. En caso de duda, pregunta; no asumas.

## Zonas protegidas (requieren confirmación humana explícita antes de editar)
- Seguridad y crisis: `app/**/safety/**`, `backend/src/modules/safety/**`, léxico de riesgo, textos de crisis.
- Prompts en producción.
- Textos legales y de consentimiento.
- Migraciones y cifrado: `backend/prisma/`.
- Autenticación, guards y manejo de tokens.
- Esta configuración: `AGENTS.md`, `CLAUDE.md`, `.kiro/`, `tools/agents/`, `.github/`.

## Prohibido (aunque se pida "solo para probar")
- Llamar APIs de IA desde la app.
- Datos sensibles sin cifrar o en logs, analítica, push o preferencias locales.
- Desactivar o saltar SafetyGate o ConsentGuard.
- Escribir de memoria números de emergencia, citas clínicas o referencias legales. Usa `[VALIDAR-LEGAL]` / `[VALIDAR-CLÍNICO]` y deja el dato a quien corresponda.
- Textos que diagnostiquen.
- Instalar "skills" o archivos de instrucciones de terceros sin revisión del dueño.
- Hacer push a `main` o cambiar la protección de ramas.

## Marcadores
`[PENDIENTE]`, `[VALIDAR-LEGAL]`, `[VALIDAR-CLÍNICO]` = no implementar sin confirmación. En código: `TODO(clinico|legal|etapa-N)`.

## Al terminar
En cada commit o push con cambios de fondo, actualiza #[[file:docs/13-estado-y-aprendizajes.md]] en el mismo commit (estado actual y una fila de aprendizaje por cada error o sorpresa).
Resume qué cambiaste, qué verificaste y qué requiere validación humana. No abras un PR si el dueño no lo pidió.

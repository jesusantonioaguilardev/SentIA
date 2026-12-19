---
inclusion: fileMatch
fileMatchPattern: ["backend/src/modules/safety/**", "backend/src/modules/chat/**", "backend/src/modules/triage/**", "backend/src/modules/voice/**", "backend/src/modules/assessments/**", "backend/src/modules/ai/**", "app/**/safety/**", "app/**/chat/**", "app/**/assessment/**", "app/**/voice/**"]
---

# IA, seguridad y evaluaciones: lee esto antes de editar

Estás en una zona sensible. Lee primero #[[file:docs/07-ia-conversacional.md]] y #[[file:docs/08-seguridad-y-crisis.md]].

- SafetyGate evalúa entrada **y** salida de cada mensaje (texto, transcripción de voz, respuestas de tests). La respuesta de crisis es determinística.
- Ninguna señal de un modelo (tono de voz, emoción inferida, triaje) **sustituye** al léxico ni al clasificador de crisis. Un riesgo en la transcripción activa el protocolo aunque otra señal diga "tranquilo".
- Las señales emocionales son hipótesis con nivel de confianza, nunca diagnóstico y nunca texto para el paciente que diagnostique.
- Voz, audio y análisis emocional: datos sensibles/biométricos. Consentimiento específico, minimización y validación legal previos (#[[file:docs/09-legal-y-cumplimiento.md]]). **No implementar sin decisión del dueño.**
- Prompts en producción, léxico, textos de crisis y umbrales: zona protegida. **Pregunta antes de cambiarlos.**
- Aplicar o cambiar instrumentos clínicos (ASQ, TOP-8, HAM-A…): reglas de activación y versiones son `[VALIDAR-CLÍNICO]`. HAM-A es solo del portal del especialista según `docs/02`; si una issue pide otra cosa, pregunta.
- Modelo y proveedor de IA por configuración; nunca el ID del modelo escrito en el código.

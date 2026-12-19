---
inclusion: fileMatch
fileMatchPattern: ["app/**/ui/**", "app/**/presentation/**", "app/**/theme/**", "docs/design/**"]
---

# Interfaz: calma, fluidez y responsive

- Sistema de diseño "Serena & Calma": #[[file:docs/design/DESIGN.md]] y #[[file:docs/adr/0008-identidad-visual.md]].
- Todo color, tamaño y fuente sale de **tokens del tema**. Nada escrito a mano en pantallas.
- Responsive obligatorio: usa clases de tamaño de ventana (Compact, Medium, Expanded), no px fijos. Revisa teléfono, plegable, tablet y horizontal.
- Movimiento suave y breve; respeta "reducir movimiento" del sistema. Nada brusco ni llamativo.
- Accesibilidad WCAG 2.1 AA: contraste, áreas táctiles ≥ 48 dp, TalkBack, texto hasta 200 %.
- Rojo solo para crisis y errores. Sin patrones de presión (rachas, urgencia falsa).
- Botón de ayuda inmediata visible en chat, voz y resultados.
- Texto del asistente siempre rotulado como IA.

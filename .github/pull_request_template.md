## Qué cambia y por qué
<!-- Issue relacionada: Closes #N -->

## Zonas protegidas
- [ ] No toca zonas protegidas (seguridad/crisis, prompts, textos legales, migraciones/cifrado, auth, config de agentes)
- [ ] Toca una zona protegida y **el dueño lo confirmó**: quién y dónde:

## Verificaciones corridas
- [ ] Backend: `npm run lint:check`, `npm run typecheck`, `npm test`, `npm run test:e2e`
- [ ] Si cambió la API: `npm run contract` y `openapi.yaml` actualizado
- [ ] App: compilación y pruebas del módulo tocado
- [ ] Sin secretos, sin datos sensibles en logs, sin dependencias nuevas sin aprobación

## Requiere validación humana
<!-- [VALIDAR-LEGAL], [VALIDAR-CLÍNICO], decisiones de docs/12, textos de crisis o legales -->

## Hecho por agente
- [ ] Este PR lo preparó un agente de IA (nombre y carril) y no se salió de los lineamientos; las dudas se consultaron antes de actuar

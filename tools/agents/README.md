# Flujo multi-agente: 2 Claude (Windows) + 2 Kiro (WSL)

Abre **4 ventanas de Windows Terminal**, una por carril. Tú las acomodas donde quieras (Win + flechas).

| Carril | Herramienta | Dónde corre |
|---|---|---|
| `claude-1`, `claude-2` | Claude Code | **Windows** (PowerShell) |
| `kiro-1`, `kiro-2` | Kiro CLI | **Linux (WSL)** |

Cada carril trabaja en su propio *git worktree*, con su rama `agent/<carril>-<issue>` y su issue, para que no se pisen los archivos. Los de Claude usan el clon de Windows (donde está este script); los de Kiro usan un clon aparte dentro de WSL (`~/sentia`).

Los agentes **no se salen de los lineamientos**: el prompt (`prompt.tpl`) les exige leer `AGENTS.md`, proponer un plan y esperar tu visto bueno, y **parar y preguntar** ante zonas protegidas, dependencias nuevas o cambios de alcance. Ambas herramientas piden aprobación para ejecutar comandos y escribir archivos; no se usa ningún modo de aprobación automática.

## Primera vez

**Windows** (carriles de Claude): necesitas `git`, `gh` (con `gh auth login`) y `claude` en el PATH, y este repo clonado.

**WSL** (carriles de Kiro), en `wsl -d Ubuntu-26.04`:
```bash
gh repo clone jesusantonioaguilardev/SentIA ~/sentia
bash ~/sentia/tools/agents/setup-wsl.sh
```
El script solo revisa; no instala nada. Corrige lo que marque `FALTA`: `gh auth login`, `git config --global user.name / user.email` (los commits lo necesitan) y `kiro-cli login --use-device-flow` si Kiro no tiene sesión.

Mientras este PR no esté fusionado, corta los worktrees desde su rama (`-BaseRef origin/<rama-del-PR>`), porque es la que trae `.kiro/` y `AGENTS.md`. Y en el clon de WSL haz `git -C ~/sentia fetch origin` y `git -C ~/sentia checkout <rama-del-PR>` para tener `run-agent.sh`.

## Lanzar

```powershell
.\tools\agents\launch.ps1 -DryRun    # ver los comandos sin abrir nada
.\tools\agents\launch.ps1 -NoAgents # abrir las 4 ventanas sin agentes (prueba)
.\tools\agents\launch.ps1           # lanzar los 4 carriles
```
Opciones: `-Lanes claude-1,kiro-1`, `-Distro <nombre>`, `-RepoPath <ruta en WSL>`, `-BaseRef <rama>`.

## Variables de entorno (.env) para todos los worktrees

`.\tools\agents\sync-env.ps1` crea un maestro **fuera del repo** (`~\.sentia\backend.env`, con secretos de desarrollo generados al azar) y lo copia a `backend/.env` de todos los worktrees, de Windows y de WSL. Pon tu `OPENAI_API_KEY` solo en el maestro y vuelve a correr el script. `.env` está ignorado por git; la clave nunca va al repo ni al chat.

## Qué hace cada carril

Edita [agents.conf](agents.conf): `carril|herramienta|issue|alcance`. Reglas para repartir:
- Una issue por carril; que **no toquen los mismos archivos**.
- Las issues con `decision-pendiente` o `zona-protegida` te harán preguntas: el agente se detiene a preguntar.
- Archivos compartidos (`app.module.ts`, `openapi.yaml`): quien llegue segundo hace `rebase` y resuelve el conflicto.

Cada carril: hace `git fetch`, crea el worktree `<carpeta-del-clon>/../sentia-worktrees/<carril>`, escribe el prompt en `.agent-prompt.md` (ignorado por git) y abre `claude` o `kiro-cli chat` apuntando a ese archivo.

## Después
- Revisa cada rama (`git log --oneline origin/main..`). Los agentes **no hacen push ni abren PR** sin que se lo pidas.
- Limpiar un carril terminado: `git worktree remove <ruta-del-worktree>`.
- Kiro puede preguntar si confías en el espacio de trabajo la primera vez: di que sí para que cargue `.kiro/steering/`.

## Seguridad
- No pongas claves en `agents.conf` ni en los prompts. Las claves de IA solo van en variables de entorno del backend.
- No uses modos "confiar en todo" (`--trust-all-tools`, `--dangerously-skip-permissions`): rompen la regla de preguntar primero.
- `launch.ps1` abre PowerShell con `-ExecutionPolicy Bypass` **solo para ese proceso**, para poder correr `run-agent.ps1`.
- `AGENTS.md`, `.kiro/` y `tools/agents/` son zona protegida: cambios solo con tu confirmación.

#!/usr/bin/env bash
# Revisa el entorno de WSL y deja el repo clonado. No instala nada ni cambia tu configuración de git.
# Uso: setup-wsl.sh [--branch RAMA]      (ejecútalo dentro de WSL)
set -euo pipefail
GH_REPO="${SENTIA_GH_REPO:-jesusantonioaguilardev/SentIA}"
REPO="${SENTIA_REPO:-$HOME/sentia}"
BRANCH=""
[ "${1:-}" = "--branch" ] && BRANCH="${2:?falta la rama}"

ok=1
need() { # $1 comando  $2 cómo conseguirlo
  if command -v "$1" >/dev/null; then printf '  ok   %-9s %s\n' "$1" "$(command -v "$1")"
  else printf '  FALTA %-8s %s\n' "$1" "$2"; ok=0; fi
}
echo "Herramientas:"
need git      "sudo apt install git"
need gh       "sudo apt install gh  y luego: gh auth login"
need tmux     "sudo apt install tmux (opcional)"
need kiro-cli "curl -fsSL https://cli.kiro.dev/install | bash   y luego: kiro-cli login"
echo "  (Claude Code corre en Windows, no se necesita en WSL)"
command -v node >/dev/null || echo "  AVISO: sin Node en WSL; el backend necesita Node >= 22 (sudo apt install nodejs npm)."

echo "Sesiones:"
gh auth status >/dev/null 2>&1 && echo "  ok   gh con sesión" || { echo "  FALTA gh auth login"; ok=0; }
kiro-cli whoami >/dev/null 2>&1 && echo "  ok   kiro-cli con sesión" || echo "  AVISO: kiro-cli sin sesión (kiro-cli login --use-device-flow)"
[ -n "$(git config --global user.email || true)" ] && echo "  ok   git user.email" || echo "  AVISO: define git config --global user.name / user.email antes de que los agentes hagan commits"

if [ -d "$REPO/.git" ]; then
  echo "Repo: $REPO ya existe"
else
  echo "Clonando $GH_REPO en $REPO ..."
  gh repo clone "$GH_REPO" "$REPO"
fi
[ -n "$BRANCH" ] && git -C "$REPO" fetch origin "$BRANCH" && git -C "$REPO" checkout "$BRANCH"
mkdir -p "$(dirname "$REPO")/sentia-worktrees"
echo
[ "$ok" = 1 ] && echo "Listo. Lanza los carriles desde Windows con tools/agents/launch.ps1" || echo "Faltan cosas (arriba). Corrígelas y vuelve a ejecutar."

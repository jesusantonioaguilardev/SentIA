#!/usr/bin/env bash
# Carril de Kiro (corre en WSL): prepara el worktree y abre kiro-cli con un prompt acotado.
# Los carriles de Claude corren en Windows con run-agent.ps1.
# Uso: run-agent.sh <carril> [--base REF] [--no-agent]
#   --base REF    rama desde la que se corta el worktree nuevo (por defecto origin/main)
#   --no-agent    solo prepara el worktree y deja una terminal (prueba de la cuadricula)
set -euo pipefail

HERE="$(cd "$(dirname "$(readlink -f "${BASH_SOURCE[0]}")")" && pwd)"
REPO="$(git -C "$HERE" rev-parse --show-toplevel)"
WT_ROOT="${SENTIA_WORKTREES:-$(dirname "$REPO")/sentia-worktrees}"
GH_REPO="${SENTIA_GH_REPO:-jesusantonioaguilardev/SentIA}"
CONF="${SENTIA_AGENTS_CONF:-$HERE/agents.conf}"

lane="${1:?Falta el carril. Uso: run-agent.sh <carril> [--base REF] [--no-agent]}"; shift
BASE="origin/main"; NO_AGENT=0
while [ $# -gt 0 ]; do
  case "$1" in
    --base) BASE="${2:?falta valor para --base}"; shift 2 ;;
    --no-agent) NO_AGENT=1; shift ;;
    *) echo "Opción desconocida: $1" >&2; exit 2 ;;
  esac
done

line="$(grep -vE '^\s*(#|$)' "$CONF" | awk -F'|' -v l="$lane" '$1==l {print; exit}')"
[ -n "$line" ] || { echo "Carril desconocido: $lane (revisa $CONF)" >&2; exit 2; }
IFS='|' read -r _ tool issue model scope <<<"$line"
[ "$tool" = kiro ] || echo "AVISO: el carril $lane es de '$tool'; esta terminal (WSL) está pensada para Kiro." >&2
branch="agent/${lane}-${issue}"
wt="$WT_ROOT/$lane"

title="$(gh issue view "$issue" -R "$GH_REPO" --json title -q .title 2>/dev/null || true)"

printf '\n\033[1m== SentIA · carril %s · %s (WSL) · issue #%s ==\033[0m\n' "$lane" "$tool" "$issue"
printf '   %s\n   alcance : %s\n   rama    : %s\n   worktree: %s\n\n' "${title:-(sin título: ¿gh sin sesión?)}" "$scope" "$branch" "$wt"

if [ -z "$(git -C "$REPO" config user.email || true)" ]; then
  echo "AVISO: git no tiene user.name/user.email en WSL; los commits fallarán." >&2
  echo "       git config --global user.name \"Tu nombre\" && git config --global user.email \"tu@correo\"" >&2
fi

mkdir -p "$WT_ROOT"
# Los carriles arrancan a la vez y git bloquea .git/config: se serializa con un candado.
(
  flock 9
  git -C "$REPO" fetch origin --quiet || echo "AVISO: no pude hacer fetch; uso lo que hay local." >&2
  if [ ! -d "$wt" ]; then
    if git -C "$REPO" show-ref --verify --quiet "refs/heads/$branch"; then
      git -C "$REPO" worktree add "$wt" "$branch"
    else
      git -C "$REPO" worktree add --no-track -b "$branch" "$wt" "$BASE"
    fi
  fi
  excl="$(git -C "$REPO" rev-parse --path-format=absolute --git-path info/exclude)"
  grep -qxF '.agent-prompt.md' "$excl" 2>/dev/null || echo '.agent-prompt.md' >> "$excl"
) 9>"$(git -C "$REPO" rev-parse --path-format=absolute --git-common-dir)/sentia-agents.lock" || { echo "No pude preparar el worktree." >&2; exec bash -l; }
cd "$wt"

if [ ! -f AGENTS.md ] || [ ! -d .kiro/steering ]; then
  echo "AVISO: a esta rama le faltan AGENTS.md o .kiro/steering. Corta los worktrees desde una rama que los incluya (--base)." >&2
fi

# Prompt a archivo (evita problemas de comillas y saltos de línea al pasarlo como argumento).
tpl="$(cat "$HERE/prompt.tpl")"
for kv in "lane=$lane" "issue=$issue" "title=$title" "scope=$scope" "gh_repo=$GH_REPO" "branch=$branch"; do
  tpl="${tpl//\{${kv%%=*}\}/${kv#*=}}"
done
printf '%s\n' "$tpl" > .agent-prompt.md

if [ "$NO_AGENT" = 1 ]; then
  echo "(--no-agent) Terminal lista en $wt"
else
  command -v kiro-cli >/dev/null || { echo "kiro-cli no está instalado en WSL" >&2; exec bash -l; }
  echo "Kiro puede preguntar si confías en este espacio de trabajo: responde que sí para que cargue .kiro/steering."
  kiro-cli chat ${model:+--model "$model"} "Lee el archivo .agent-prompt.md de este directorio y sigue sus instrucciones al pie de la letra." || true
fi

echo; echo "La sesión terminó. Esta terminal sigue abierta en $wt"
exec bash -l

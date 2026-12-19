<#
.SYNOPSIS
  Carril de Claude Code (corre en Windows nativo): prepara el worktree y abre claude con un prompt acotado.
  Los carriles de Kiro corren en WSL con run-agent.sh.
.EXAMPLE
  .\run-agent.ps1 -Lane claude-1
#>
param(
  [Parameter(Mandatory)][string]$Lane,
  [string]$Base = 'origin/main',
  [switch]$NoAgent
)
$ErrorActionPreference = 'Stop'

$Here = $PSScriptRoot
$Repo = (& git -C $Here rev-parse --show-toplevel).Trim() -replace '/', '\'
$WtRoot = if ($env:SENTIA_WORKTREES) { $env:SENTIA_WORKTREES } else { Join-Path (Split-Path $Repo -Parent) 'sentia-worktrees' }
$GhRepo = if ($env:SENTIA_GH_REPO) { $env:SENTIA_GH_REPO } else { 'jesusantonioaguilardev/SentIA' }
$Conf = Join-Path $Here 'agents.conf'

[Console]::OutputEncoding = [Text.Encoding]::UTF8
$row = $null
foreach ($l in (Get-Content $Conf -Encoding UTF8)) {
  if ($l -match '^\s*(#|$)') { continue }
  $f = $l.Split('|', 5)
  if ($f[0] -eq $Lane) { $row = $f; break }
}
if (-not $row) { Write-Host "Carril desconocido: $Lane (revisa agents.conf)" -ForegroundColor Red; return }
$tool = $row[1]; $issue = $row[2]; $model = $row[3]; $scope = $row[4]
if ($tool -ne 'claude') { Write-Warning "El carril $Lane es de '$tool'; esta terminal (Windows) esta pensada para Claude." }
$branch = "agent/$Lane-$issue"
$wt = Join-Path $WtRoot $Lane

$title = ''
try { $title = (& gh issue view $issue -R $GhRepo --json title -q .title 2>$null) -join '' } catch {}

Write-Host ''
Write-Host "== SentIA - carril $Lane - $tool (Windows) - issue #$issue ==" -ForegroundColor Cyan
if ($title) { Write-Host "   $title" } else { Write-Host '   (sin titulo: gh sin sesion?)' }
Write-Host "   alcance : $scope"
Write-Host "   rama    : $branch"
Write-Host "   worktree: $wt"
Write-Host ''

if (-not (& git -C $Repo config user.email)) {
  Write-Warning 'git no tiene user.name/user.email; los commits fallaran.'
}

New-Item -ItemType Directory -Force -Path $WtRoot | Out-Null
# Los carriles arrancan a la vez y git bloquea .git/config: se serializa con un mutex.
$mutex = New-Object System.Threading.Mutex($false, 'Global\sentia-agents-worktree')
[void]$mutex.WaitOne()
try {
  & git -C $Repo fetch origin --quiet
  if ($LASTEXITCODE -ne 0) { Write-Warning 'No pude hacer fetch; uso lo que hay local.' }
  if (-not (Test-Path $wt)) {
    & git -C $Repo show-ref --verify --quiet "refs/heads/$branch"
    if ($LASTEXITCODE -eq 0) { & git -C $Repo worktree add $wt $branch }
    else { & git -C $Repo worktree add --no-track -b $branch $wt $Base }
    if ($LASTEXITCODE -ne 0) { throw 'No pude preparar el worktree.' }
  }
  $excl = (& git -C $Repo rev-parse --path-format=absolute --git-path info/exclude).Trim()
  if (-not ((Test-Path $excl) -and (Select-String -Path $excl -SimpleMatch -Quiet '.agent-prompt.md'))) {
    Add-Content -Path $excl -Value '.agent-prompt.md'
  }
} catch {
  Write-Host $_.Exception.Message -ForegroundColor Red
  return
} finally { $mutex.ReleaseMutex() }

Set-Location $wt
if (-not ((Test-Path 'AGENTS.md') -and (Test-Path '.kiro\steering'))) {
  Write-Warning 'A esta rama le faltan AGENTS.md o .kiro/steering. Corta los worktrees desde una rama que los incluya (-BaseRef).'
}

# Prompt a archivo UTF-8 sin BOM (evita problemas de comillas y saltos de linea al pasarlo como argumento).
$tpl = [IO.File]::ReadAllText((Join-Path $Here 'prompt.tpl'), [Text.Encoding]::UTF8)
foreach ($kv in @{ lane = $Lane; issue = $issue; title = $title; scope = $scope; gh_repo = $GhRepo; branch = $branch }.GetEnumerator()) {
  $tpl = $tpl.Replace('{' + $kv.Key + '}', [string]$kv.Value)
}
[IO.File]::WriteAllText((Join-Path $wt '.agent-prompt.md'), $tpl, (New-Object Text.UTF8Encoding($false)))

if ($NoAgent) {
  Write-Host "(-NoAgent) Terminal lista en $wt"
} elseif (-not (Get-Command claude -ErrorAction SilentlyContinue)) {
  Write-Host 'claude no esta instalado en Windows (o no esta en el PATH).' -ForegroundColor Red
} else {
  $modelArgs = @()
  if ($model) { $modelArgs = @('--model', $model) }
  & claude @modelArgs -n "SentIA $Lane #$issue" 'Lee el archivo .agent-prompt.md de este directorio y sigue sus instrucciones al pie de la letra.'
}
Write-Host ''
Write-Host "La sesion termino. Esta terminal sigue abierta en $wt"

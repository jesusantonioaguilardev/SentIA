<#
.SYNOPSIS
  Abre una ventana de Windows Terminal por carril (4 por defecto): las de Claude corren en
  Windows (PowerShell) y las de Kiro en Linux (WSL). Cada una trabaja en su worktree e issue.
  Tu las acomodas donde quieras (Win + flechas).

.EXAMPLE
  .\launch.ps1                       # los 4 carriles de agents.conf
  .\launch.ps1 -DryRun               # solo muestra los comandos, no abre nada
  .\launch.ps1 -NoAgents             # abre las ventanas sin lanzar agentes (prueba)
  .\launch.ps1 -Lanes claude-1,kiro-1
  .\launch.ps1 -BaseRef origin/chore/kiro-agentes-kotlin   # cortar worktrees desde una rama concreta
#>
[CmdletBinding()]
param(
  [string]$Distro = 'Ubuntu-26.04',
  [string]$RepoPath,                 # ruta del repo DENTRO de WSL (por defecto ~/sentia)
  [string[]]$Lanes = @('claude-1', 'claude-2', 'kiro-1', 'kiro-2'),
  [string]$BaseRef = 'origin/main',
  [switch]$NoAgents,
  [switch]$DryRun
)
$ErrorActionPreference = 'Stop'

if (-not (Get-Command wt.exe -ErrorAction SilentlyContinue)) { throw 'No encuentro wt.exe (Windows Terminal). Instalalo desde Microsoft Store.' }

$winRepo = (Resolve-Path (Join-Path $PSScriptRoot '..\..')).Path
$conf = Join-Path $PSScriptRoot 'agents.conf'
function Get-LaneTool([string]$lane) {
  foreach ($l in (Get-Content $conf -Encoding UTF8)) {
    if ($l -match '^\s*(#|$)') { continue }
    $f = $l.Split('|')
    if ($f[0] -eq $lane) { return $f[1] }
  }
  throw "Carril '$lane' no esta en agents.conf"
}

$tools = @{}
foreach ($l in $Lanes) { $tools[$l] = Get-LaneTool $l }

# HOME dentro de WSL (wsl -e no expande ~). Solo hace falta si hay carriles de Kiro.
$script = $null
if ($tools.Values -contains 'kiro') {
  $wslHome = (& wsl.exe -d $Distro -e printenv HOME).Trim()
  if (-not $wslHome) { throw "No pude leer HOME en la distro '$Distro'. Revisa -Distro (wsl -l -v)." }
  if (-not $RepoPath) { $RepoPath = "$wslHome/sentia" }
  $script = "$RepoPath/tools/agents/run-agent.sh"
}

# Claude corre en Windows (PowerShell); Kiro corre en Linux (WSL).
function New-PaneCommand([string]$lane) {
  if ($tools[$lane] -eq 'claude') {
    $cmd = "powershell.exe -NoLogo -NoExit -ExecutionPolicy Bypass -File `"$winRepo\tools\agents\run-agent.ps1`" -Lane $lane -Base $BaseRef"
    if ($NoAgents) { $cmd += ' -NoAgent' }
    return $cmd
  }
  $extra = "--base $BaseRef"
  if ($NoAgents) { $extra += ' --no-agent' }
  # Cada ventana es su propio PowerShell; el de Kiro entra a WSL desde ahi.
  return "powershell.exe -NoLogo -NoExit -Command wsl.exe -d $Distro -e bash -l $script $lane $extra"
}

foreach ($lane in $Lanes) {
  $wtArgs = "-w new new-tab --title `"SentIA $lane`" --suppressApplicationTitle $(New-PaneCommand $lane)"
  if ($DryRun) { Write-Host "wt.exe $wtArgs"; continue }
  Start-Process -FilePath wt.exe -ArgumentList $wtArgs
  Start-Sleep -Milliseconds 700
  Write-Host "Abierto: $lane ($($tools[$lane]))"
}

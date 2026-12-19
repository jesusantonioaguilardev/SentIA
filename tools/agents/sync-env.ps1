<#
.SYNOPSIS
  Crea (si no existe) un .env maestro FUERA del repo y lo copia a backend/.env de todos los worktrees
  (Windows y WSL). Los secretos de desarrollo (JWT, sal, llave de cifrado) se generan al azar.
  La clave de OpenAI NO se genera: la pones tu en el archivo maestro, nunca en el repo ni en el chat.

.EXAMPLE
  .\sync-env.ps1            # crea el maestro si falta y lo copia a todos los worktrees
  .\sync-env.ps1 -Edit      # ademas abre el maestro en el Bloc de notas
#>
[CmdletBinding()]
param(
  [string]$Distro = 'Ubuntu-26.04',
  [string]$WinWorktrees = (Join-Path (Split-Path (Resolve-Path (Join-Path $PSScriptRoot '..\..')).Path -Parent) 'sentia-worktrees'),
  [switch]$Edit
)
$ErrorActionPreference = 'Stop'

$master = Join-Path $HOME '.sentia\backend.env'
$example = Join-Path (Resolve-Path (Join-Path $PSScriptRoot '..\..')).Path 'backend\.env.example'

function New-Secret([int]$bytes, [switch]$Url) {
  $b = New-Object byte[] $bytes
  [Security.Cryptography.RandomNumberGenerator]::Create().GetBytes($b)
  $s = [Convert]::ToBase64String($b)
  if ($Url) { $s = $s.TrimEnd('=').Replace('+', '-').Replace('/', '_') }
  return $s
}

if (-not (Test-Path $master)) {
  New-Item -ItemType Directory -Force -Path (Split-Path $master) | Out-Null
  $text = Get-Content $example -Raw -Encoding UTF8
  $text = $text -replace '(?m)^JWT_ACCESS_SECRET=.*$', ('JWT_ACCESS_SECRET=' + (New-Secret 48 -Url))
  $text = $text -replace '(?m)^IP_HASH_SALT=.*$', ('IP_HASH_SALT=' + (New-Secret 48 -Url))
  $text = $text -replace '(?m)^FIELD_ENCRYPTION_KEY=.*$', ('FIELD_ENCRYPTION_KEY=' + (New-Secret 32))
  $text += "`n# Solo para el spike de Astra (issue #52). Clave NUEVA con limite de gasto; nunca la subas ni la pegues en el chat.`nOPENAI_API_KEY=`n"
  [IO.File]::WriteAllText($master, $text, (New-Object Text.UTF8Encoding($false)))
  Write-Host "Creado el maestro: $master (secretos de desarrollo generados)"
} else {
  Write-Host "Usando el maestro existente: $master"
}

$count = 0
if (Test-Path $WinWorktrees) {
  foreach ($d in Get-ChildItem $WinWorktrees -Directory) {
    $be = Join-Path $d.FullName 'backend'
    if (Test-Path $be) { Copy-Item $master (Join-Path $be '.env') -Force; $count++; Write-Host "  Windows: $($d.Name)" }
  }
}

$wslSrc = (& wsl.exe -d $Distro -e wslpath -u $master).Trim()
if ($wslSrc) {
  $bash = 'for d in "$HOME"/sentia-worktrees/*/backend; do [ -d "$d" ] && cp "SRC" "$d/.env" && echo "  WSL: $(basename "$(dirname "$d")")"; done'
  # Comillas como argumento y stdin (CRLF) rompen bash desde PowerShell 5.1: se usa un archivo temporal con LF.
  $tmp = Join-Path $env:TEMP 'sentia-sync-env.sh'
  [IO.File]::WriteAllText($tmp, ($bash.Replace('SRC', $wslSrc) + "`n"), (New-Object Text.UTF8Encoding($false)))
  $wslTmp = (& wsl.exe -d $Distro -e wslpath -u $tmp).Trim()
  $out = & wsl.exe -d $Distro -e bash -l $wslTmp
  Remove-Item $tmp -ErrorAction SilentlyContinue
  $out | ForEach-Object { Write-Host $_; $count++ }
}
Write-Host "Listo: .env copiado a $count worktrees. Edita OPENAI_API_KEY en el maestro y vuelve a correr este script."
if ($Edit) { notepad.exe $master }

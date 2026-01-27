param(
    [string]$SalonCode = "default",
    [string]$TargetDir = "C:\Backups\PeluSoft"
)

$root = Get-Location
$dataDir = Join-Path $env:USERPROFILE "pelusoft-data"
$db = Join-Path $dataDir ("pelusoft-" + $SalonCode + ".db")

if (-Not (Test-Path $db)) { Write-Host "DB no encontrada: $db" -ForegroundColor Yellow; exit 1 }
if (-Not (Test-Path $TargetDir)) { New-Item -ItemType Directory -Path $TargetDir -Force | Out-Null }

$timestamp = Get-Date -Format "yyyyMMdd-HHmmss"
$dest = Join-Path $TargetDir ("pelusoft-" + $SalonCode + "-" + $timestamp + ".db")
Copy-Item -Path $db -Destination $dest -Force
Write-Host "Backup creado: $dest"


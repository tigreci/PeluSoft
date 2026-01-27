param(
    [string]$InstallDir = "C:\Program Files\PeluSoft"
)

Write-Host "Instalando PeluSoft service (WinSW) en $InstallDir"

if (-Not (Test-Path $InstallDir)) { New-Item -ItemType Directory -Path $InstallDir -Force | Out-Null }

# Copy files (assumes PeluSoft.jar and winsw.exe are in current folder)
Copy-Item -Path "*PeluSoft*.jar" -Destination $InstallDir -Force -ErrorAction SilentlyContinue
Copy-Item -Path "winsw.exe" -Destination $InstallDir -Force -ErrorAction SilentlyContinue
Copy-Item -Path "service\winsw\PeluSoft.xml" -Destination (Join-Path $InstallDir "PeluSoft.xml") -Force

Push-Location $InstallDir
if (Test-Path "winsw.exe") {
    & .\winsw.exe install
    & .\winsw.exe start
    Write-Host "Servicio instalado y arrancado (si winsw.exe presente)."
} else {
    Write-Host "winsw.exe no encontrado en $InstallDir. Copia winsw.exe y ejecuta manualmente." -ForegroundColor Yellow
}
Pop-Location


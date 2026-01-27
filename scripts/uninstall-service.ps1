param(
    [string]$InstallDir = "C:\Program Files\PeluSoft"
)

Write-Host "Desinstalando PeluSoft service en $InstallDir"
Push-Location $InstallDir
if (Test-Path "winsw.exe") {
    & .\winsw.exe stop
    & .\winsw.exe uninstall
    Write-Host "Servicio detenido y desinstalado."
} else {
    Write-Host "winsw.exe no encontrado en $InstallDir." -ForegroundColor Yellow
}
Pop-Location


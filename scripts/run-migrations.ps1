param(
    [string]$SalonCode = "default",
    [string]$Profile = "dev"
)

Write-Host "Aplicando migraciones Flyway para salon: $SalonCode (profile=$Profile)"

$jar = Join-Path -Path (Get-Location) -ChildPath "target\PeluSoft-1.0-SNAPSHOT.jar"
if (-Not (Test-Path $jar)) {
    Write-Host "Jar no encontrado en $jar. Ejecuta 'mvn package' o ajusta la ruta al jar." -ForegroundColor Yellow
    exit 1
}

# Ejecutar la clase utilitaria que aplica las migraciones; si no existe se puede invocar Flyway CLI.
# Para el prototipo, invocamos directamente java con un helper (DatabaseManager.applyMigrations)

$java = "java"
$cmd = "$java -cp `"$jar`" com.tigreci.pelusoft.db.MigrationRunner $SalonCode"
Write-Host "Ejecutando: $cmd"
Invoke-Expression $cmd


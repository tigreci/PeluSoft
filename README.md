PeluSoft - Prototipo

Resumen:
- Java 17, JavaFX UI
- SQLite local (dev) / SQLCipher (prod)
- Flyway para migraciones (manual via scripts/run-migrations.ps1)
- SymmetricDS (hub-and-spoke) para sincronización
- Windows service wrappers: WinSW (recommended) and Procrun example

Quick start (dev):
1. Compilar: mvn clean package -Pdev
2. Ejecutar en desarrollo: mvn javafx:run -Pdev
3. Crear directorio de datos (opcional): set -Dpelusoft.home=C:\pelusoft-data
4. Aplicar migraciones: ensure target jar exists then run: .\scripts\run-migrations.ps1 -SalonCode S001 -Profile dev

Profiles:
- dev: usa org.xerial sqlite-jdbc para facilidad
- prod: configurar SQLCipher driver y librerías nativas; la passphrase debe almacenarse de forma segura (DPAPI o Java KeyStore)

Servicio Windows (WinSW):
- Copiar PeluSoft.jar y winsw.exe al directorio de destino, colocar service/winsw/PeluSoft.xml y ejecutar scripts/install-service.ps1

Notas:
- No almacenes la passphrase en texto plano. En producción, registra la passphrase con DPAPI o en un Keystore y otorga permisos sólo a la cuenta de servicio.
- SymmetricDS configuration y despliegue en docs/sync/README-sync.md


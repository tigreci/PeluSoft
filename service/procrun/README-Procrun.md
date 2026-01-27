Procrun (Commons Daemon) - Ejemplo de instalación de servicio para PeluSoft

Ejemplo de comando para instalar con prunsrv.exe (ajustar rutas):

prunsrv //IS//PeluSoft --Install="C:\path\to\prunsrv.exe" --Jvm=auto --StartMode=jvm --StartClass=com.tigreci.pelusoft.MainApp --Classpath="C:\path\to\PeluSoft.jar" --JvmMs=128 --JvmMx=512 --StartMethod=main --StartParams=start

Notas:
- Procrun requiere configurar la JVM y parámetros de arranque correctamente.
- Usar cuentas de servicio con permisos adecuados para acceder al directorio de datos.


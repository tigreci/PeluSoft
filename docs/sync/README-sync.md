PeluSoft - Sincronización (SymmetricDS) - Hub and Spoke

Resumen:
- Patrón: hub-and-spoke. El hub central coordina replicación.
- Nodos: cada peluquería ejecuta un cliente SymmetricDS apuntando al hub.

Pasos básicos:
1. Desplegar SymmetricDS en el hub y crear node group 'hub' y 'client'.
2. Registrar nodos cliente con `external.id` igual al código de la peluquería.
3. Definir routers y triggers desde el hub para las tablas a replicar: `clients`, `appointments`, `inventory`, (y `roles` si aplica).
4. Política de conflictos: por defecto last-write-win basada en timestamp; para casos críticos habilitar revisión manual.
5. Seguridad: habilitar TLS entre nodos y usar autenticación/credenciales en sync.url.

Notas operativas:
- Por defecto en PeluSoft auto.sync.enabled=false; la sincronización se invoca manualmente desde la UI o por script.
- Revisar `src/main/resources/symmetric/engine.properties` para plantilla de configuración por nodo.


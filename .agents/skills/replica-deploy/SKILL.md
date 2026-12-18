---
name: replica-deploy
description: Prepara la distribución de builds verificados de ALERTA EC por los canales de prueba y estable.
---
# Replica Deploy

- Verificar mismo SHA entre CI, Automator, APK, checksum y manifiesto OTA.
- Comprobar package, versionName/versionCode, ABI y certificado esperado.
- Separar prerelease de pruebas y Release estable; no mezclar canales.
- Comprobar permisos del token de publicación, assets, hashes y URL del manifiesto.
- No instalar en dispositivos ni publicar Release estable sin autorización explícita.
- Registrar rollback y procedimiento de recuperación.

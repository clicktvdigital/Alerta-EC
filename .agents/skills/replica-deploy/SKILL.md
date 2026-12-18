---
name: replica-deploy
description: Prepara versiones de prueba y estables verificando SHA, firma, ABI, hashes, assets y manifiesto OTA.
---
# Replica Deploy

- Verificar mismo SHA entre CI, Automator, APK, checksum y manifiesto OTA.
- Comprobar package, versionName, versionCode, certificado esperado y ABI.
- Separar prerelease de pruebas y Release estable.
- Comprobar permisos del token, assets, hashes y URL del manifiesto.
- No publicar Release estable ni instalar sin aprobación explícita.
- Registrar rollback y recuperación.
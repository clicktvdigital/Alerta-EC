# ALERTA EC — Informe Fase 10.8: voz y comunicación sonora

Fecha: 2026-12-15  
Rama: `validation/phase-10-4`  
ApplicationId: `com.clicktvdigital.alertaec`

## Resumen

La auditoría encontró una implementación de voz local ya integrada en ALERTA EC. No se sustituyó por un servicio externo ni se añadieron credenciales, red adicional o recopilación de datos personales.

Estado global: **BLOQUEADO para aprobación funcional**, porque la compilación Android local está bloqueada por la ausencia de SDK y todavía no se ha instalado una APK que contenga esta corrección en los dispositivos.

## Componentes revisados

- `alertaec/accessibility/AlertVoice.kt`: TTS en pantalla y en segundo plano, selección de voz en español, `AudioFocusRequest`, cancelación, timeout y deduplicación.
- `alertaec/accessibility/AlertVoicePolicy.kt`: límites de velocidad, elegibilidad, mensajes concisos y recomendaciones deterministas.
- `alertaec/tv/AlertaEcEmergencyVoice.kt`: voz de emergencia para Android TV, prioridad de audio y liberación del motor.
- `alertaec/AlertaEcNotifier.kt`: coordinación de tono, vibración, notificación y voz.
- `AlertaEcAudibleGate.kt` y pruebas existentes: una comunicación sonora por ciclo, con prioridad para eventos críticos.
- `NotificationsSettingsScreen.kt` y `SettingsManager.kt`: preferencias de voz, sonido y prueba manual.
- Recursos `res/raw/alertaec_*.wav`: tonos diferenciados de fenómenos y alertas.

## Hallazgo corregido

**Medio — liberación incompleta del motor TTS en errores modernos.** Algunos motores llaman a `UtteranceProgressListener.onError(String, Int)`. Las rutas implementaban únicamente la firma antigua, por lo que una reproducción fallida podía dejar referencias vivas o mantener el estado de reproducción.

Corrección aplicada:

- Se implementó la firma moderna `onError(String?, Int)` en `AlertVoice` para limpiar la voz de segundo plano y la voz en pantalla.
- Se aplicó la misma limpieza en `AlertaEcEmergencyVoice`.
- Se conserva la cancelación existente, la deduplicación y el respeto al foco de audio.

## Controles de seguridad y privacidad

- La voz utiliza el motor TTS del sistema; no se envían textos a un proveedor externo.
- La voz automática respeta las preferencias del usuario, volumen, modo silencio/No molestar, estado de pantalla, foco de audio y actividad de música.
- Las alertas de emergencia usan datos ya aceptados por la aplicación; no existe generación de hechos meteorológicos mediante IA.
- No se agregaron permisos ni secretos.

## Pruebas

| Prueba | Estado | Resultado |
|---|---|---|
| `python3 scripts/validate_alerta_ec.py` | APROBADO | 40/40 comprobaciones estáticas |
| Revisión de deduplicación y prioridad | APROBADO | Cubierta por `AlertaEcAudibleGateTest` y políticas existentes |
| Revisión de fallback `es-EC`/`es` | APROBADO | Implementado en `AlertVoice` y voz TV |
| Limpieza de `onError` moderno | CORREGIDO LOCALMENTE | Código actualizado; falta APK ejecutada |
| Suite JVM Gradle | BLOQUEADO | Falta SDK Android: no existe `ANDROID_HOME` ni `sdk.dir` válido |
| Prueba TTS Samsung | NO PROBADO | Requiere APK compilada con estos cambios |
| Prueba TTS Skyworth | NO PROBADO | Requiere APK compilada con estos cambios |
| Prueba de voz sin conexión | NO PROBADO | Requiere ejecución física con motor instalado |
| Prueba de interrupción de música/TV | NO PROBADO | Requiere ejecución física |

## OTA en curso

En esta misma rama existe además una corrección local de la ruta OTA iniciada en Fase 10.7: manifiesto por ABI, validación HTTPS del dominio autorizado, SHA-256, package name, versionCode superior y validación del archivo antes del instalador del sistema. Esa parte aún requiere compilación cloud y revisión independiente; no se considera publicada ni verificada en dispositivos.

## Riesgos pendientes

1. La calidad de la voz depende del motor instalado en cada dispositivo; no se puede garantizar una voz femenina o masculina concreta sin inspeccionar el catálogo real del motor.
2. Android puede limitar el audio en segundo plano, No molestar y dispositivos de TV según fabricante.
3. La interfaz de personalización avanzada de nombre, género y velocidad todavía no está completa; actualmente existen controles de voz, sonido y prueba.
4. No se ha demostrado la reproducción real posterior a la nueva corrección.

## Dictamen

**NO LISTA PARA RELEASE.** La arquitectura local de voz es razonable y el cierre de errores TTS quedó aplicado, pero las pruebas Android, la ejecución física de voz y la validación cloud de la compilación siguen pendientes.

No se hizo commit, push, tag, Release, despliegue, instalación ni modificación remota durante esta fase.

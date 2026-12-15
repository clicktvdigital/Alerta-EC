# ALERTA EC — Fase 10.13
## Auditoría visual y funcional sobre Release 0.1.33

Fecha: 2026-12-15  
Rama: validation/phase-10-4  
Commit inspeccionado: 48df17015  
APK inspeccionada: Alerta-EC-v0.1.33.apk, versionCode 135  
Package: com.clicktvdigital.alertaec

## Alcance y estado de seguridad

La auditoría se realizó sobre la variante Release instalada, no sobre Debug:

- Skyworth: 192.168.100.11:5555, armeabi-v7a.
- Samsung: 192.168.100.166:5555, arm64-v8a.
- emulator-5554 fue excluido de las pruebas físicas.
- No se instaló, desinstaló ni limpió datos durante esta auditoría.
- No se modificó applicationId, firma, secreto, keystore ni workflow.

La APK 0.1.33 contiene las referencias compiladas a SupportSection, HourlyTrendAdapter, DailyTrendAdapter, DetailScreen, ReleaseService, AlertaEcEmergencyVoice y los recursos alertaec_marca_payphone, alertaec_marca_binance_limpia, alertaec_marca_pichincha_profesional y alertaec_marca_pichincha_sobre_blanco.

## Matriz de evidencia

| Función solicitada | Archivo responsable | Estado del código | Estado visual | Resultado de prueba | Corrección necesaria |
|---|---|---|---|---|---|
| Banco Pichincha sin fondo blanco innecesario | SupportSection.kt; recurso pichincha | Implementado mediante recurso alternativo y además Box blanco con borde negro | No cumple: el fondo se fuerza en runtime | Causa confirmada estáticamente; pantalla de aportes no inspeccionada en esta pasada | Eliminar marco/fondo forzado y conservar proporción/transparencia |
| PayPhone con tamaño legible | SupportSection.kt; alertaec_marca_payphone.xml | Vector 140dp x 20dp dentro de área fija de 88dp | Riesgo confirmado de logo reducido por altura intrínseca | No aprobado visualmente en esta pasada | Ajustar área/renderizado por marca sin deformar el vector |
| Binance con tamaño suficiente | SupportSection.kt; alertaec_marca_binance_limpia.png | PNG 337 x 70 con ContentScale.Fit en área fija | No hay evidencia visual suficiente para aprobarlo | Pendiente de captura directa | Definir tamaño mínimo por marca y comprobar TV/teléfono |
| Consistencia de logos en teléfono y TV | SupportSection.kt; DonationsViewHolder.kt; AboutScreen.kt | Se reutiliza SupportSection sin escala específica por dispositivo | No aprobada | No se capturó pantalla de aportes | Crear reglas adaptativas y validar ambas pantallas |
| Pronóstico por horas y tarjetas horizontales | HourlyViewHolder.kt; layout hourly; HourlyTrendAdapter.kt | MaterialButtonGroup con overflow menu y lista configurable | Parcial: Skyworth muestra seis botones y tres en overflow | Capturas reales trend.png y hourly-overflow.png | No ocultar opciones requeridas por filtro/overflow; incluir visibilidad/temperatura según contrato |
| Pronóstico diario y luz solar | DailyViewHolder.kt; DailyTrendAdapter.kt | Existe bloque separado y TAG_SUNSHINE | No se verificó presencia en el desplegable horizontal solicitado | No aprobada | Definir/unificar selector común si el requisito lo exige |
| Menú de tres puntos con todos los apartados | DetailScreen.kt; DetailsScreen.kt; HomeFragment.kt | DetailScreen filtra por datos y marca TAG_FEELS_LIKE como false; menú de Home solo tiene acciones generales | No cumple literalmente: Sensación térmica no aparece independiente y son menús distintos | Código y APK inspeccionados | Separar menú de acciones del menú de datos y no excluir TAG_FEELS_LIKE |
| Navegación D-pad y foco | TvDpadScroll.kt; TvListFocus.kt; HourlyTrendAdapter.kt | Código de foco TV presente | Aprobada parcialmente | Skyworth: D-pad, foco y selección probados en 0.1.33 | Probar overflow y todos los estados de foco |
| Navegación táctil | HomeFragment.kt; MainActivity.kt; Compose | Código presente | Aprobada parcialmente | Samsung: introducción/Home y mapa probados en Fase 10.12 | Repetir tarjetas, soporte y detalles con capturas controladas |
| Introducción y botón Omitir | AlertaEcVideoIntro.kt; HomeFragment.kt | Implementado | Aprobada en Samsung; Skyworth ya omitida | Samsung mostró Omitir introducción y llegó a Home | Ninguna corrección basada solo en esta auditoría |
| Reportes comunitarios y evidencias | RainNowViewHolder.kt; InamhiMapViewHolder.kt; AlertaEcFeedbackEntry.kt | Componentes presentes | Parcial | Skyworth abrió Colaborar; no se envió reporte/evidencia | Ejecutar flujo completo en entorno de prueba |
| Notificaciones y TTS | NotificationForecastSummary.kt; WidgetNotificationIMP.kt; AlertVoice.kt; AlertaEcEmergencyVoice.kt | Código incluido; canales/widget registrados | No aprobada la voz real | dumpsys confirmó canales/RemoteViews; no se disparó alerta real | Ejecutar alerta controlada y revisar audio/logcat |
| OTA y novedades | ReleaseService.kt; Release.kt; AppUpdateInstaller.kt; AboutScreen.kt | Código incluido | Pendiente | Acceso directo a AboutActivity bloqueado por SecurityException; no se instaló OTA | Probar desde ruta UI normal sin instalar todavía |
| BasicRelease, teléfono y TV | app/build.gradle.kts; alerta-ec-release-test.yml | Package/version/firma/splits definidos | Release instalada correctamente | Cloud 49472964997 aprobó assembleBasicRelease, package, versión, certificado y ABI | No generar nueva Release hasta corregir y verificar |

## Trazabilidad desde 0.1.32

Desde v0.1.31 hasta 48df17015 los cambios recientes se concentraron en compilación, validación, OTA, voz, notificaciones, introducción, foco TV y soporte. La corrección de imports de 48df17015 no alteró ninguna interfaz. La última modificación relevante de logos fue anterior (9dcb1f482/8175b12bb) y añadió el recurso blanco de Pichincha; no existe en la cadena reciente una corrección específica de tamaño para PayPhone/Binance. HourlyViewHolder, DailyViewHolder, HourlyTrendAdapter y DailyTrendAdapter siguen siendo la ruta activa.

## Evidencia física guardada

- Skyworth: release-home.png, three-dot-menu.png, trend.png, hourly-overflow.png.
- Samsung: release-home-final.png, home-after-omit.png, three-dot-menu.png.
- Las capturas están separadas por IP en artifacts/phase-10-13-evidence/.

## Conclusión previa a correcciones

La APK 0.1.33 contiene el código nuevo de validación/OTA/voz/notificaciones, pero no contiene una unificación completa de la experiencia visual solicitada. La discrepancia visual se reproduce sobre Release 0.1.33 y se debe principalmente a:

1. SupportSection conserva un marco blanco forzado para Pichincha y una escala común que no atiende PayPhone/Binance.
2. El selector horario usa una lista configurable, filtra elementos inválidos y distribuye opciones al overflow; no garantiza todos los apartados pedidos.
3. El menú superior de Home y el menú de datos de DetailsScreen son componentes distintos.
4. TAG_FEELS_LIKE está excluido deliberadamente de DetailScreen.toDetailScreenList().

Estado: auditoría completada; correcciones de código aún no aplicadas; nueva Release no preparada.

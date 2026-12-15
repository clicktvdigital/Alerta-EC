# ALERTA EC — Mapa de arquitectura

Fecha: 2026-12-15  
Rama: validation/phase-10-4  
Base: 48df17015  
Release de referencia: 0.1.33 / 135

## Fuente del mapa

Graphify 0.9.108 se ejecutó en modo code-only:

- 1.652 archivos de código indexados.
- 13.069 nodos y 37.414 relaciones.
- Se excluyeron builds y directorios ignorados.
- JSON/Python/SQL no quedaron completamente representados por dependencias tree-sitter ausentes.

## Flujo principal

MainActivity → HomeFragment → FitTabletRecyclerView/MainAdapter → AbstractMainViewHolder.

Tarjetas activas:

- HourlyViewHolder → HourlyTrendAdapter → temperatura, aire, viento, UV, precipitación, sensación térmica, humedad, presión, nubosidad y visibilidad.
- DailyViewHolder → DailyTrendAdapter → temperatura, aire, viento, UV, precipitación, luz solar y sensación térmica.
- RainNowViewHolder → recomendaciones, mapa y colaboración.
- InamhiMapViewHolder → mapa y reporte/evidencia.
- DonationsViewHolder → SupportSection.

## Selector de detalles

DetailsScreen presenta DetailsDropdownMenu. La lista procede de DetailScreen.toDetailScreenList(Location), que filtra según datos disponibles. Las vistas se resuelven en DetailsConditions, DetailsPrecipitation, DetailsWind, DetailsAirQuality, DetailsUV, DetailsHumidity, DetailsPressure, DetailsCloudCover, DetailsVisibility y DetailsSunMoon.

## TV y entrada

HomeFragment coordina selección remota, D-pad, foco y desplazamiento. TvDpadScroll, TvListFocus, TvFocusDiagnostics y FitTabletRecyclerView son los componentes de navegación TV. Las celdas horarias reciben foco desde HourlyTrendAdapter; los botones se crean dinámicamente por HourlyViewHolder y DailyViewHolder.

## Pagos y soporte

DonationsViewHolder y AboutScreen reutilizan SupportSection. Cada Apoyo asocia nombre, QR, logo y URL. PaymentBrand renderiza recursos con ContentScale.Fit y no debe modificar píxeles ni deformar logos.

## OTA, notificaciones y widgets

- OTA: ReleaseService → Release → AppUpdateInstaller → AboutViewModel/AboutScreen.
- Notificaciones: Notifications, NotificationForecastSummary, WidgetNotificationIMP y NativeWidgetNotificationIMP.
- Voz: AlertVoice, AlertaEcEmergencyVoice y AlertaEcCurrentConditionVoice.
- Widgets: remoteviews, presenters de tendencias y widgets Material You.

## Configuración de Release

Release mantiene com.clicktvdigital.alertaec, la firma de producción y splits arm64-v8a/armeabi-v7a. La APK 0.1.33 fue verificada en Cloud run 49472964997 y está instalada en Skyworth 192.168.100.11:5555 y Samsung 192.168.100.166:5555.

## Riesgos

1. Selectores clásicos de Views y pantallas Compose requieren pruebas separadas de foco.
2. El menú superior de Home contiene acciones generales y no debe confundirse con el selector meteorológico.
3. isValid(Location) filtra tendencias; debe probarse para no ocultar variables válidas.
4. No hay Android SDK local; una nueva APK requiere runner Cloud autorizado.

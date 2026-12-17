# ALERTA EC - PLAN MAESTRO

## IDENTIDAD Y OBJETIVO
Sistema integral de informacion, prevencion y seguimiento de fenomenos naturales del Ecuador.
Repositorio: clicktvdigital/Alerta-EC
Rama de produccion: alerta-ec
Rama de trabajo: validation/phase-10-4
Application ID: com.clicktvdigital.alertaec
Conservar firma original y compatibilidad OTA.

## PLATAFORMAS
Android TV 1080p.
TV Box ARMv7 720p.
Celulares ARMv7 y ARM64 en vertical.
Termux con Fish para edicion y ADB.
Compilacion Android exclusivamente en GitHub Actions.

## COLUMNA VERTEBRAL
01 Arquitectura central y normalizacion de datos.
02 Meteorologia y pronosticos.
03 Estaciones meteorologicas y pluviometros cercanos por GPS.
04 Hidrologia, rios e inundaciones.
05 Geologia, deslaves, deslizamientos y socavones.
06 Sismos, terremotos y tsunamis.
07 Volcanes y ceniza.
08 Incendios forestales.
09 Satelites, mapas y capas geograficas.
10 Alertas, recomendaciones y notificaciones.
11 Comunidad, Supabase y reportes ciudadanos.
12 Telegram, WhatsApp, Facebook y X mediante APIs autorizadas.
13 Ubicacion, privacidad y seguridad.
14 Interfaz movil y accesibilidad.
15 Android TV, DPAD, foco y navegacion.
16 Rendimiento CPU, GPU, RAM y almacenamiento.
17 Firma, compilacion, actualizaciones y pruebas.

## FUENTES CANDIDATAS
INAMHI, IG-EPN, INOCAR, Gestion de Riesgos, ECU 911, IIGE.
Open-Meteo, NOAA GOES-19, GLM, NASA GPM IMERG, LHASA, FIRMS.
USGS, Copernicus, GEOGloWS, Google Weather y Google Flood Hub.
RainViewer, Amaru, Windy y Ventusky como referencias.
Verificar cobertura, licencias, costos, antiguedad y permisos antes de integrar.

## REPOSITORIOS CANDIDATOS
Breezy Weather, Open-Meteo, PySTEPS, MapLibre Native, GDAL, PostGIS, ObsPy, Satpy, Xarray y OpenLayers.

## AGENTES Y SKILLS
Arquitectura, meteorologia, hidrologia, geologia, sismologia, vulcanologia, satelites, mapas, comunidad, Android movil, Android TV, rendimiento, seguridad, QA y Release.
Reutilizar skills existentes de .agents/skills y crear especializaciones meteorologicas.
Los agentes propuestos no se consideran activos hasta verificar su ejecucion.

## REGLAS PERMANENTES
Conservar lo que funciona.
Reparar lo defectuoso.
Sustituir componentes solamente cuando este justificado.
No eliminar funcionalidades para ocultar errores.
No inventar datos meteorologicos.
Separar observaciones, pronosticos, estimaciones y alertas oficiales.
No publicar reportes ciudadanos como alertas oficiales sin verificacion.
No exponer secretos ni claves privadas.
No compilar Android en Termux.
No publicar produccion sin autorizacion y pruebas.

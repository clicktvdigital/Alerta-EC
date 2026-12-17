# Investigación e integración territorial de Ecuador — ALERTA EC

**Fecha:** 2026-12-17. **Estado:** fuentes públicas identificadas; datasets y endpoints aún deben validarse antes de declarar integración.

## Objetivo

Ampliar ALERTA EC a una plataforma territorial ecuatoriana: provincia, cantón, parroquia civil, localidad/barrio/sector, código postal y parroquia eclesiástica solo cuando exista fuente propia verificable. Conservar coordenadas WGS84, precisión GPS, proveedor, hora de captura y elevación. Incorporar infraestructura pública de salud, educación, bomberos y emergencias, además de mapas y rutas.

## Fuentes investigadas

| Dominio | Fuente | Uso propuesto | Condiciones / límites |
|---|---|---|---|
| Infraestructura geográfica | IEDG descargas: https://www.iedg.gob.ec/servicios/descargas/ | Descargas oficiales de establecimientos de salud (MSP), establecimientos educativos (Ministerio de Educación y Deporte) y organización territorial parroquial, cantonal y provincial. Prioridad: descargar y empaquetar GeoPackage/SQLite con hash y versión para consulta offline. | Es un catálogo de descargas; no asumir que sea una API REST. Revisar cada metadato, licencia, CRS, fecha y campos antes de redistribuir. |
| Salud | MSP GeoSalud: https://geosalud.msp.gob.ec/ ; https://www.salud.gob.ec/informacion-georreferenciada/ | Base de establecimientos de salud; publicación declarada mensual. GeoSalud permite localizar centros y consultar unicódigo, nombre, dirección, teléfono, nivel y descripción geográfica. | Confirmar endpoint/descarga real y fecha efectiva. Un visualizador no equivale a API documentada. |
| Salud complementaria | INEC: https://www.datosabiertos.gob.ec/dataset/recursos-y-actividades-de-salud-inec | CSV/XLS anual de establecimientos públicos y privados, desagregación nacional, provincial, cantonal y parroquial. | Complemento estadístico; no sustituye coordenadas puntuales si el archivo no las incluye. |
| Educación | IEDG, capa Establecimientos Educativos: https://www.iedg.gob.ec/servicios/descargas/ | Ubicación de infraestructura educativa, fuente Ministerio de Educación, Deporte y Cultura, catálogo 2026. Asociar AMIE si el dataset lo incluye. | Inspeccionar descarga, campos, fecha y cobertura. AMIE es identificador/registro, no asumir API pública masiva. |
| Límites territoriales | IEDG + IGM: https://www.geoportaligm.gob.ec/ | Polígonos oficiales y servicios OGC WMS/WFS/WMTS. Resolver provincia/cantón/parroquia por point-in-polygon, preferentemente con dataset versionado offline. | Seleccionar versión y escala por metadatos; algunas descargas históricas 1:50k/1:250k están desactualizadas. Cartografía referencial no sirve como precisión catastral. |
| Código postal | Portal oficial: https://www.codigopostal.gob.ec/ | Consulta por provincia, cantón, calle/intersección/sector o sitio/código postal. Investigar endpoint del backend o servicio oficial. | El portal advierte que su cartografía es referencial y no debe usarse para proyectos de precisión. No inventar endpoint ni automatizar scraping sin autorización. Código postal no equivale a parroquia. |
| Geocodificación | Nominatim: https://nominatim.org/ | Search/reverse para direcciones y objetos OSM; adaptador sustituible, caché y atribución. No usar como autoridad de parroquia ni código postal. | Servidor público OSMF: máximo 1 solicitud/segundo para toda la app, sin autocomplete, sin consultas sistemáticas ni reverse en grilla; User-Agent identificable y caché. Política: https://operations.osmfoundation.org/policies/nominatim/ |
| POI | OpenStreetMap Overpass API | Complementar directorios oficiales con hospitales, clínicas, escuelas, bomberos, refugios y vías. Deduplicar por ID OSM y guardar fecha/etiquetas. | No hacer consultas masivas por usuario ni depender de instancia comunitaria como SLA. Respetar límites y ODbL. Evaluar descarga regional/instancia propia. |
| Mapas | MapLibre + OpenStreetMap | Mantener MapLibre existente con estilos/capas propios, atribución y proveedor de tiles intercambiable. | Los tiles públicos estándar OSM no son CDN ilimitado; revisar política y usar proveedor o tiles propios para escala. |
| Rutas | OSRM | Crear interfaz RouteProvider para driving/foot/bike; evaluar OSRM autoalojado con extracto Ecuador. | Demo público no comercial, máximo 1 req/s, sin garantías. No llamar una ruta “segura” hasta cruzar cada segmento con peligros. Política: https://github.com/Project-OSRM/osrm-backend/wiki/Demo-server |
| Elevación | Open-Meteo Elevation: https://open-meteo.com/en/docs/elevation-api | Elevación global Copernicus DEM GLO-90, resolución 90 m, múltiples coordenadas por solicitud. Caché y etiqueta de precisión aproximada. | API sin clave para uso no comercial; uso comercial requiere plan. GLO-90 no da altura exacta de edificio/calle. |
| Meteorología | GeoServer INAMHI: https://geoservicios.inamhi.gob.ec/geoserver/ | Inspeccionar GetCapabilities, WMS/WFS/WCS/WMTS, unidades, CRS, tiempo, cobertura y metadatos. WMS para visualización, WFS para entidades cuando esté habilitado. | No asumir que toda capa es observación en tiempo real ni que una tesela confirma lluvia puntual. |
| Lluvia Quito | EPMAPS/CLIMATICA: https://paramh2o.aguaquito.gob.ec/telemetria/multiestacion_precipitacion/ | El código actual consulta el formulario web con CSRF, cache de 10 min y acumulado de 2 h. Mantener temporalmente con manejo de fallos. | No se encontró API formal documentada; el formulario puede cambiar. Corregir el nombre del campo: no es acumulación de última hora. Una estación cercana no representa el domicilio. |

## Modelo de integración

1. Crear módulo de dominio territory independiente de pantallas y proveedores concretos.
2. Adaptadores: OfficialBoundaryProvider, PostalCodeProvider, GeocodingProvider, ElevationProvider, HealthFacilityProvider, EducationFacilityProvider, EmergencyFacilityProvider, PoiProvider y RoutingProvider.
3. No poner URLs de proveedores en ViewHolders. Usar repositorios y modelos normalizados.
4. Cada atributo guarda valor, fuente, fecha de consulta/descarga, ID/versión/hash de dataset, método (GPS, polígono, geocodificación, usuario), confianza y estado CONFIRMED/APPROXIMATE/UNKNOWN/CONFLICTING.
5. Separar parroquia civil de parroquia eclesiástica. La segunda solo se llena desde directorios eclesiásticos verificables; nunca inferirla de INEC, barrio o Nominatim.
6. Conservar GPS original: lat/lon, accuracy, provider, wall-clock y elapsedRealtime. Dirección enriquecida nunca sobrescribe coordenadas.
7. Resolver límites por point-in-polygon oficial; manejar puntos en frontera y geometrías inválidas.
8. Código postal solo desde fuente oficial validada. Nominatim/OSM puede sugerir dirección, no validar código postal ecuatoriano.
9. Infraestructura pública con fuente, fecha, distancia, categoría, ID oficial (unicódigo MSP/AMIE si existe), teléfono y estado operativo solo si está respaldado.
10. Rutas: cruzar segmentos con inundación, deslizamientos, cierres y alertas. Hasta entonces decir “ruta calculada”, nunca “ruta segura”.
11. Diseñar registro de proveedores para poder cambiar geocodificación, tiles y rutas sin publicar versión; ninguna clave privada dentro del APK.
12. Para producción, preferir datasets versionados offline y servicios propios/proxy cacheado. No depender de servidores comunitarios como infraestructura ilimitada.

## Cartera de implementación

| ID | Prioridad | Trabajo | Criterio de cierre |
|---|---|---|---|
| GEO-006 | P0 | Inventario de datasets IEDG/IGM/MSP/MinEduc/INEC. | URL real, metadatos, hash, campos, CRS, licencia, fecha y descarga reproducible. |
| GEO-007 | P1 | Modelo territorial y procedencia por campo. | Tests de coordenadas, fronteras, datos ausentes y conflictos. |
| GEO-008 | P1 | Límites oficiales provincia/cantón/parroquia. | Dataset offline y point-in-polygon probado con puntos conocidos. |
| GEO-009 | P1 | Código postal oficial. | API documentada validada o búsqueda manual asistida; sin scraping no autorizado. |
| GEO-010 | P1 | Adaptador de elevación GLO-90. | Caché, límites, licencia y precisión aproximada visibles. |
| POI-001 | P1 | Directorio MSP/GeoSalud. | Hospitales/centros/dispensarios con unicódigo, nivel, teléfono, fuente y fecha. |
| POI-002 | P1 | Directorio Ministerio de Educación/IEDG. | Instituciones, AMIE si está disponible, coordenadas y fuente. |
| POI-003 | P1 | Bomberos, SNGR, refugios y emergencias. | Fuentes oficiales por institución/GAD; no asumir un directorio nacional único. |
| MAP-001 | P1 | Complemento OSM/Overpass. | Consultas acotadas, caché, atribución y deduplicación. |
| ROUTE-001 | P2 | OSRM propio/proveedor. | Ruta real y ETA; evaluación de peligros antes de afirmar seguridad. |
| WX-005 | P0 | Corregir EPMAPS 2 h vs “última hora” y ventana real de pronóstico 3 h. | Campos/unidades coherentes y pruebas. |
| WX-006 | P1 | Inventario de capas INAMHI: lluvia, hidrología, ríos y alertas. | Capa con unidad, escala, CRS, vigencia, cobertura y uso permitido. |

## Próxima tanda de código

- Inspeccionar NominatimService.kt, EcuadorAddressMapper.kt, DetailedLocationProvider, modelos GPS, MapLibre y repositorios INAMHI existentes para evitar duplicados.
- Corregir primero measuredLastHourMm: EPMAPS consulta WINDOW_HOURS = 2.
- Cambiar conteo comunitario: solo categorías de lluvia/inundación/deslizamiento relevantes; exigir coordenadas dentro de radio explícito; reportes sin ubicación no contribuyen al riesgo geográfico.
- No cambiar umbrales de riesgo hasta tener pruebas y datos históricos de calibración.

## Evidencia pública

- MSP georreferenciación: https://www.salud.gob.ec/informacion-georreferenciada/
- MSP datos abiertos: https://www.salud.gob.ec/datos-abiertos-2/
- GeoSalud 3: https://www.salud.gob.ec/se-presento-geo-salud-version-3-un-sistema-de-informacion-para-la-salud-publica/
- INEC salud: https://www.datosabiertos.gob.ec/dataset/recursos-y-actividades-de-salud-inec
- IEDG descargas: https://www.iedg.gob.ec/servicios/descargas/
- IEDG metadatos: https://www.iedg.gob.ec/servicios/metadatos/
- IGM: https://www.geoportaligm.gob.ec/portal/index.php/descargas/cartografia-de-libre-acceso/registro/
- Código Postal: https://www.codigopostal.gob.ec/ y https://www.codigopostal.gob.ec/html/ayuda.html
- Nominatim policy: https://operations.osmfoundation.org/policies/nominatim/
- INAMHI GeoServer: https://geoservicios.inamhi.gob.ec/geoserver/
- Open-Meteo Elevation: https://open-meteo.com/en/docs/elevation-api
- OSRM demo policy: https://github.com/Project-OSRM/osrm-backend/wiki/Demo-server

**Conclusión:** se identificaron fuentes oficiales y servicios abiertos candidatos. Ningún dataset se declara descargado o integrado todavía. La primera implementación debe corregir EPMAPS y reportes comunitarios, y construir el modelo territorial reutilizable.

## Actualización de investigación — 2026-12-17: AMARU, parroquias eclesiásticas y Overpass

### AMARU: funciones públicas observadas para análisis comparativo
- Web app pública: https://amaruapp.com/app . Se observan capas para satélites NASA, alertas, calles con agua, radar/rayos, reportes, ciudades, centrales y ríos; permite reportar en un punto con foto y gravedad, muestra niveles y explicación del índice.
- Página pública: https://amaruapp.com/ . Describe mapa de impacto, lluvia/pronóstico, ríos vigilados, reportes ciudadanos, avisos de zonas seguidas, alertas por ruta y asistente conversacional.
- Google Play: https://play.google.com/store/apps/details?id=ec.bonsai.amaru . La ficha pública describe mapa de riesgo, consulta horaria, seguimiento de ubicaciones, notificaciones al subir el riesgo y reportes con foto.
- Reportaje Primicias: https://www.primicias.ec/ciencia-tecnologia/lluvias-inundaciones-ecuador-guayaquil-amaru-aplicacion-alertas-135827/ . Describe uso de Google Flood Forecasting, RainViewer, Open-Meteo, OpenStreetMap y CARTO como algunas fuentes, y aclara que Amaru no es fuente oficial.
- Reportaje Teleamazonas: https://www.teleamazonas.com/tendencias/entretenimiento/tecnologia/amaru-quienes-son-creadores-plataforma-alerta-sobre-lluvias-e-inundaciones-135295/ . Describe integración de datos satelitales, meteorológicos, geográficos y reportes ciudadanos.
- Decisión ALERTA EC: estudiar conceptos, capas, flujos, accesibilidad, explicación del riesgo, seguimiento de puntos y ruta. No copiar código privado, marca, textos, recursos gráficos ni diseño propietario. Construir UI y backend propios con atribución/licencias de las fuentes.

### Parroquias eclesiásticas
- La Conferencia Episcopal Ecuatoriana publica el listado de jurisdicciones eclesiásticas: https://www.conferenciaepiscopal.ec/ .
- Arquidiócesis de Quito publica un directorio de parroquias y vicarías territoriales: https://arquidiocesisdequito.com.ec/parroquias.html .
- Diócesis de Santo Domingo publica parroquias organizadas por zonas pastorales con direcciones/teléfonos: https://diocesisdestodgo.org/parroquias-2/ .
- Arquidiócesis de Guayaquil publica información de parroquias y vicarías: https://arquidiocesisdeguayaquil.org.ec/ .
- Decisión: no existe evidencia de una API nacional abierta unificada. Crear catálogo normalizado por jurisdicción, extraer solo información pública autorizada, conservar fuente y fecha, permitir corrección manual y geocodificar dirección de cada templo/parroquia con verificación. No inferir parroquia eclesiástica a partir de límites civiles. Primero prototipo de Quito con fuente oficial de la Arquidiócesis y luego ampliar diócesis.

### Código postal
- Ayuda oficial del portal: https://www.codigopostal.gob.ec/html/ayuda.html . El flujo documentado exige provincia, cantón, calle principal/localidad y calle de intersección antes de entregar código postal. La página consultada no documenta una API pública.
- Decisión: mantener la búsqueda oficial asistida hasta confirmar endpoint/permiso de integración. No inventar API ni usar scraping frágil del formulario. Un punto GPS por sí solo podría no determinar código postal con exactitud en zonas de límite; solicitar dirección/localidad cuando el proveedor lo requiera.

### Overpass
- Referencia de instancias públicas y límites: https://wiki.openstreetmap.org/wiki/Overpass_API .
- No existe garantía general de “API gratuita ilimitada” para producción en instancias comunitarias. Para cargas pequeñas, cachear y limitar consultas; para cobertura nacional o muchos usuarios, descargar extracto OSM de Ecuador y autoalojar Overpass/servicio de consulta, o contratar proveedor con SLA.

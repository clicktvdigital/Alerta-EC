# ALERTA EC — Fase 10.30: informe de sincronización, mapas, pronósticos e icono

Fecha: 15 de diciembre de 2026  
Rama: `validation/phase-10-4`  
Package: `com.clicktvdigital.alertaec`  
Referencia instalada: `0.1.33` / `135`

## Estado inicial y conservación

- HEAD inicial de esta fase: `2afd0923f` (`fix(phase10.28): empaquetar icono condor en BasicRelease`).
- No se ejecutaron `reset`, `clean`, restauraciones destructivas, `pm clear` ni desinstalaciones.
- Se creó `artifacts/phase-10-30-backup/` con SHA-256 de los archivos que se editaron.
- Los artefactos y reportes históricos no rastreados se conservaron fuera del commit.
- Graphify consultado antes de editar: grafo actualizado con 13.156 nodos y 37.071 relaciones.

## Correcciones implementadas localmente

### Pronósticos horario y diario — PARCIALMENTE APROBADO

Causa demostrada: ambos adaptadores eliminaban mediante `filter { it.isValid(location) }` las variables sin datos temporales. Por eso Samsung podía quedar con solo dos botones, aunque la preferencia y el enum conservaran más variables.

Corrección:

- `HourlyTrendAdapter.kt` y `DailyTrendAdapter.kt` conservan todos los adaptadores configurados y completan preferencias antiguas.
- `HourlyViewHolder.kt` y `DailyViewHolder.kt` muestran las variables sin datos con el sufijo `· sin datos`, sin fabricar valores.
- La selección persistida continúa usando el nombre base, sin guardar el sufijo informativo.
- El overflow de `MaterialButtonGroup` sigue disponible; la visibilidad final en Samsung y Skyworth requiere una APK nueva.

Estado: código corregido; compilación cloud y validación visual de esta modificación aún no ejecutadas porque esta fase no autoriza commit/push.

### Sincronización meteorológica — PARCIAL

La cadena existente usa `Location.latitude/longitude`, `timeZone`, `forecastSource` y `Weather.base.forecastUpdateTime`. La tarjeta de lluvia ahora expone fuente, hora de actualización y coordenadas dentro de “¿Por qué este nivel?”, para distinguir observación, pronóstico y caché.

No se forzaron valores idénticos entre dispositivos ni se combinaron silenciosamente fuentes incompatibles. Samsung y Skyworth deben compararse con coordenadas y marcas de actualización visibles en una nueva prueba física.

### Capas WMS — PARCIALMENTE IMPLEMENTADO / PENDIENTE DE APK

Causa demostrada en el código anterior: registrar `RasterSource`/`RasterLayer` solo alcanzaba el estado `REQUESTED`; no verificaba que `GetMap` entregara una imagen con píxeles meteorológicos.

Corrección local:

- `InamhiWmsTiles.probe()` realiza un `GetMap` acotado al centro y zoom del mapa.
- Valida HTTP, `Content-Type`, tamaño, decodificación PNG y cantidad de píxeles no transparentes.
- `MapFragment` deja la capa en `NO_DATA` y la retira si no hay píxeles; usa `DATA_RECEIVED` solo después de una respuesta raster válida.
- No se marca `VISIBLE`: todavía falta una confirmación fiable del renderizado efectivo de MapLibre.

No se inventaron colores ni capas. El proveedor, cobertura, `TIME`, CRS y BBOX deben confirmarse con logs de una APK que contenga este cambio.

### Icono — FALLIDO en APK anterior; CORRECCIÓN LOCAL PENDIENTE DE VALIDACIÓN

La APK cloud `49586811356` demostró que `BasicRelease` usaba `res_breezy`, donde el icono empaquetado era genérico. La captura real `artifacts/phase-10-28-evidence/samsung/alerta_10_28_samsung_postback.png` mostró el robot Android en el launcher Samsung.

Corrección local en `res_breezy`:

- Adaptive icon y round icon apuntan al foreground seguro del cóndor existente.
- Se reutilizó `res_fork/drawable/ic_launcher_foreground.png` sin redibujarlo.
- Se incorporaron background, monochrome y fallbacks por densidad.
- Manifest, package, certificado y banner no se modificaron.

Estado: FALLIDO para la APK anterior; la corrección nueva requiere compilación, inspección con `aapt` e instalación controlada antes de aprobarla.

## Validación ejecutada

| Comprobación | Resultado |
|---|---|
| `graphify query` focalizado | APROBADA |
| `python3 scripts/validate_alerta_ec.py` | APROBADA |
| `git diff --check` | APROBADA |
| Compilación local Kotlin | BLOQUEADA: falta Android SDK/local.properties |
| Workflow cloud `49592306293` | APROBADO; commit `2afd0923f`, workflow exclusivo de prueba, sin publicación |
| Compilación de los cambios locales de Fase 10.30 | PENDIENTE: no se hizo push por falta de autorización |
| JVM / instrumentadas | BLOQUEADAS por SDK local y APK nueva no generada |
| GetCapabilities/GetMap desde dispositivo | PENDIENTE |
| Icono real en launcher Samsung con la corrección local | PENDIENTE |
| Icono real en Skyworth con la corrección local | PENDIENTE |
| Cinco opciones visuales en ambos dispositivos con la corrección local | PENDIENTE |

## Evidencia física disponible

La APK instalada en ambos equipos es la candidata anterior de `49586811356`:

- Samsung `192.168.100.166:5555`: instalación `adb install -r` aprobada; el launcher mostró el robot Android, por lo que el icono quedó FALLIDO.
- Skyworth `192.168.100.11:5555`: instalación `adb install -r` aprobada; Home visible con Atucucho, Quito y datos meteorológicos.
- No se utilizó `emulator-5554`.
- No se declara aprobada la nueva lista de selectores ni el nuevo diagnóstico WMS porque aún no están instalados.

## Cambios de archivos

- `app/src/main/kotlin/org/breezyweather/ui/main/adapters/trend/HourlyTrendAdapter.kt`
- `app/src/main/kotlin/org/breezyweather/ui/main/adapters/trend/DailyTrendAdapter.kt`
- `app/src/main/kotlin/org/breezyweather/ui/main/adapters/main/holder/HourlyViewHolder.kt`
- `app/src/main/kotlin/org/breezyweather/ui/main/adapters/main/holder/DailyViewHolder.kt`
- `app/src/main/kotlin/org/breezyweather/ui/main/adapters/main/holder/RainNowViewHolder.kt`
- `app/src/main/kotlin/org/breezyweather/ui/map/InamhiWmsTiles.kt`
- `app/src/main/kotlin/org/breezyweather/ui/map/MapFragment.kt`

No commit ni push de estos cambios locales. No se ejecutó ningún workflow de publicación.

## Riesgos y pendientes

1. La sonda WMS confirma entrega raster, pero no basta para aprobar el renderizado visual MapLibre; se necesita captura/log de teselas en ambos equipos.
2. La sonda puede devolver `NO_DATA` si el centro está fuera de cobertura o si `TIME` no existe; esto debe quedar visible, no convertido en “despejado”.
3. La lista completa necesita una APK nueva para comprobar que el overflow y el D-pad siguen funcionando.
4. La OTA continúa bloqueada por el manifiesto oficial obsoleto y por no existir un staging autorizado superior a versionCode 135.
5. El TTS y la notificación visual preventiva requieren emisión real controlada; no se declaran aprobados por presencia de clases.

## Dictamen

**FASE 10.30: PARCIAL.** Se corrigieron dos causas concretas en código: filtrado silencioso de variables y ausencia de validación raster real antes de presentar una capa. El icono fue corregido en el source set correcto, pero sigue pendiente la prueba empaquetada y física. No se recomienda publicar ni instalar una APK nueva hasta compilar y verificar estos cambios en Samsung y Skyworth.

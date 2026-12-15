# ALERTA EC — Fase 10.27: estado de capas del mapa

La corrección existente mantiene separados `REQUESTED`, `DATA_RECEIVED`, `VISIBLE`, `NO_DATA`, `EXPIRED` y `ERROR`. Registrar una `RasterSource` no se considera renderizado. `MapFragment` cancela solicitudes obsoletas y evita duplicarlas mientras otra consulta está cargando.

La leyenda cambia con la capa activa, muestra variable y unidad, conserva rangos recibidos o marca el fallback como `orientativa`, y ahora incluye fuente INAMHI y fecha WMS cuando el catálogo entregó una hora. Se posiciona debajo de la dirección GPS.

No se ejecutó en esta tanda una sonda GetCapabilities/GetMap completa ni se obtuvieron capturas de cada capa. Por ello precipitación, temperatura, humedad, viento, satélite, rayos y UV geográfico quedan **PENDIENTES/BLOQUEADOS**, no aprobados.

El endpoint, sus capas, `TIME`, cobertura Quito, Content-Type, PNG válido, píxeles no transparentes y renderizado MapLibre deben comprobarse en una APK nueva y en ambos dispositivos. No se simularon datos ni colores.

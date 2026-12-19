# Recon (clean-room): patrones de UX de amaruapp.com/app aplicados a ALERTA EC

Fuente pública única: https://amaruapp.com/app (página web, leída el 2026-11-25 con `graphify add`).
Regla: se estudian **funciones y flujos**, no se copia código, textos, marca, iconos ni datos.
Todo lo implementado en ALERTA EC está escrito desde cero con nombres, colores y textos propios.

## Pantallas / bloques observados (S##)

| ID | Bloque | Propósito |
| --- | --- | --- |
| S01 | Mapa principal con capas | lluvia, satélite, rayos, reportes, ciudades, ríos |
| S02 | Panel "dónde hay problemas" | lista de zonas con incidencias, filtro por país |
| S03 | Ficha de punto del mapa | seguir zona, reportar aquí, perfil de ciudad |
| S04 | Formulario de reporte | foto opcional, gravedad en 4 niveles, guía de privacidad, normas |
| S05 | Denuncia de reporte | motivos, ocultación inmediata y revisión humana |
| S06 | Leyenda de niveles | 4 niveles de color + índice 0-100 que combina varias fuentes y explica el porqué |
| S07 | Cuenta opcional | la app funciona sin cuenta |
| S08 | Asistente de preguntas | consultas en lenguaje natural |

## Matriz de funciones → decisión para ALERTA EC

| Función | Prioridad | Estado en ALERTA EC |
| --- | --- | --- |
| Índice de riesgo de lluvia 0-100 con 4 niveles y "por qué" | must | Implementado, pero se corrigió el estado sin datos: ahora es `UNKNOWN` y no se presenta como riesgo bajo. |
| Gravedad en el reporte comunitario | must | **Nuevo**: Leve / Moderada / Alta / Crítica en el formulario y en Supabase |
| Guía de privacidad al adjuntar evidencia | must | **Nuevo**: aviso propio (sin rostros, placas ni documentos) |
| Denunciar reporte + ocultación automática | must | **Nuevo**: tabla `report_flags` + trigger que oculta con 3 denuncias |
| Capas de satélite, rayos y lluvia | should | Ya existía (GOES-19 Nubes/Lluvia/Rayos/Amplia, capas INAMHI) |
| App usable sin cuenta | should | Ya existía (sin cuentas; Supabase anónimo con RLS) |
| Seguir zonas y avisos | should | Ya existía (ubicaciones + notificaciones de lluvia/alertas) |
| Ríos, mareas, embalses, apagones | could | No adoptado: sin fuente libre verificada para Ecuador en la app |
| Asistente conversacional | could | No adoptado: requiere un servicio de IA de pago y moderación |


## Revisión ampliada de fuentes públicas — 2026-12-17

Fuentes consultadas:
- Mapa y controles públicos: https://amaruapp.com/app
- Cómo funciona y fuentes: https://amaruapp.com/info.php
- Método y niveles: https://amaruapp.com/como-medimos
- Página principal: https://amaruapp.com/
- Ficha Google Play: https://play.google.com/store/apps/details?id=ec.bonsai.amaru
- Contexto independiente: https://www.primicias.ec/ciencia-tecnologia/lluvias-inundaciones-ecuador-guayaquil-amaru-aplicacion-alertas-135827/

La interfaz pública observada expone capas de satélite, alertas, calles con agua, radar/rayos, reportes, ciudades, centrales y ríos; selección de cualquier punto; seguimiento de zona; perfil de ciudad; formulario de reporte con foto opcional y gravedad; lista de incidencias; rutas; apagones y un asistente. La disponibilidad de cada módulo puede variar por cobertura y estado de carga.

Amaru explica públicamente que el índice de riesgo 0–100 combina tormentas en vivo, lluvia observada, pronóstico, terreno, ríos y reportes ciudadanos; en zonas costeras también considera marea/oleaje. Sus cuatro niveles son Normal, Atención, Alerta y Peligro. Declara que los datos faltantes no deben tratarse como señal positiva o negativa y que un pronóstico no equivale a observación. La aplicación declara no reemplazar avisos oficiales. No reproducir su fórmula privada ni asumir que conocemos sus pesos internos.

## Comparación con ALERTA EC: inventario verificado en el repositorio

| Área | Evidencia existente en ALERTA EC | Diferencia / brecha frente al patrón observado | Próxima acción |
|---|---|---|---|
| Índice lluvia 0–100 | `AlertaEcRainRisk.kt` ya calcula un score con probabilidad, acumulación prevista, lluvia EPMAPS, INAMHI y conteo de reportes. | No incorpora explícitamente tormentas en vivo, terreno, ríos/mareas; el conteo de reportes no refleja confianza/confirmación. La suma máxima teórica de contribuciones es 110 y se limita a 100. Se mantiene como pendiente calibrar pesos con datos históricos antes de cambiar ponderaciones. | Auditar entradas reales, unidades, frescura y calibración con datos históricos. |
| Observación vs pronóstico | `AlertaEcWeatherAdapter.kt` etiqueta los eventos horarios como `FORECAST`; EPMAPS tiene selector y consulta de pluviómetros. | La tarjeta de inicio reportada por el usuario muestra «Lluvia» aun con 0,0 mm medidos y mezcla etiquetas. | Prioridad P0: separar condición/código meteorológico, observación medida y lluvia futura; textos de UI inequívocos. |
| Mapas/capas | Recursos MapLibre, capas INAMHI y GOES-19 ya están en el repositorio. | Falta verificar experiencia de selección de punto, leyenda permanente, filtros y usabilidad de TV; no se ha probado equivalencia funcional de todas las capas. | Inventario de capas/fuentes, pruebas de interacción y leyendas con unidades/frescura. |
| Reportes comunitarios | `AlertaEcCommunity.kt` permite publicar reportes, reseñas, denuncias y leer reportes recientes. SQL define RLS, severidad y ocultación tras 3 denuncias. | No se observa en este cliente adjunto multimedia; las reseñas se escriben pero no tienen lectura pública en el cliente; no hay votos/confirmaciones de veracidad. La ocultación por tres flags es un umbral simple vulnerable a abuso coordinado. | Auditar UI, backend y RLS; diseñar confirmación/confianza, límites antiabuso y almacenamiento privado de evidencias antes de implementar. |
| Seguimiento de zonas | El modelo Breezy conserva ubicaciones y notificaciones existentes. | Debe probarse el flujo completo de seguir zona y alertar por cambio de nivel, sin duplicados ni falsas alarmas. | Prueba de integración en móvil y TV; definir cuándo y cómo se actualiza. |
| Rutas seguras | No se ha verificado aún un motor de rutas de riesgo implementado. | Requiere rutas reales, segmentos, cierres y datos con cobertura; no basta con trazar una línea entre origen/destino. | Propuesta P2, investigar proveedores abiertos y cobertura ecuatoriana; no mostrar «ruta segura» sin validación. |
| Apagones / energía | No se verificó módulo de datos de cortes en el inventario de código inspeccionado. | Falta fuente pública oficial con cobertura y actualización verificadas. | Mantener como propuesta; no inventar información ni scraping no autorizado. |
| Asistente de IA | Decisión del proyecto: no añadir Gemini API ni otra IA pagada como dependencia. | El asistente de Amaru no justifica un coste de tokens ni una clave dentro del APK. | No implementar por ahora. Priorizar respuestas deterministas desde datos disponibles, con fuentes y hora. |
| Pagos/donaciones | No se verificó pasarela de pagos en ALERTA EC. | Implica proveedor, backend, conciliación, seguridad, comisiones y soporte. | Solo investigar opciones locales y costos; cualquier integración requiere aprobación expresa. |

## Criterios obligatorios de adaptación

1. ALERTA EC conserva su identidad, arquitectura, código, textos, iconografía y diseño propios. Este benchmark es de funciones y patrones de interacción, no una especificación para copiar pantallas.
2. «Sin datos» es un estado propio; nunca se convierte en cero, normal, seco o sin riesgo.
3. Cada dato muestra tipo (observación, pronóstico, alerta oficial o reporte ciudadano), proveedor, hora de actualización, periodo y distancia/cobertura cuando corresponda.
4. Un reporte ciudadano no se convierte por sí solo en alerta oficial. La confianza debe considerar antigüedad, proximidad, corroboraciones independientes y moderación.
5. Los niveles y colores de riesgo deben tener leyenda y texto accesible consistente en mapa, ficha, tarjeta, notificación, Android TV y móvil.
6. El mapa debe poder consultar un punto arbitrario, no solo la ubicación GPS ni una lista cerrada de ciudades.
7. No integrar pagos, asistente con IA, nuevos permisos ni proveedores con coste sin propuesta de costo/riesgo y autorización del propietario.

## Orden recomendado de trabajo

- **Fase A (P0):** corregir «Lluvia» engañosa; separar observado/previsto/sin datos; auditar estación más cercana y frescura; explicar temperatura.
- **Fase B (P1):** arreglar DPAD/OK/foco de mapa y comunidad en Android TV; validar leyendas y selección de punto.
- **Fase C (P1):** auditar el índice de riesgo actual, añadir tests de datos faltantes y evitar doble conteo; no añadir fuentes hasta comprobar APIs/licencias/cobertura.
- **Fase D (P1):** robustecer reportes/evidencias, confianza, confirmaciones, denuncias y moderación; revisar RLS y privacidad.
- **Fase E (P2):** evaluar ríos/terreno, rutas y cortes eléctricos según disponibilidad de fuentes abiertas.
- **Fase F (P3):** evaluar donaciones/pagos y asistente solo tras aprobación, sin comprometer el funcionamiento básico gratuito.

**Estado:** investigación y comparación documental. No implica que estas funciones se hayan implementado, que los endpoints de Amaru sean públicos ni que se haya accedido a su backend.

## Metodología de réplica automatizada para ALERTA EC

El flujo y los contratos de los perfiles están integrados en `.agents/skills/alerta-ec-multiagent/SKILL.md`. Los diez perfiles funcionales son: `replica-recon`, `replica-architect`, `replica-design`, `replica-backend`, `replica-diff`, `replica-test`, `replica-build`, `replica-deploy`, `replica-brand`, `replica-launch` y `replica-entrepreneur`.

Estado: metodología coordinada integrada; carpetas individuales de skills aún pendientes de materializar porque la herramienta GitHub Contents API rechazó la creación de rutas nuevas con HTTP 422. No afirmar que los skills locales de Claude se recuperaron: sus contenidos originales no estaban accesibles desde este entorno. Las especificaciones deben convertirse en `.agents/skills/replica-*/SKILL.md` y luego declararse en los agentes correspondientes.

### Orden para el benchmark Amaru
Reconocimiento verificable → mapa de pantallas/flujos → comparación con ALERTA EC → arquitectura propia → integración de fuentes autorizadas → pruebas de regresión y dispositivos. La referencia es funcional; no copiar código, marca, activos, textos protegidos ni APIs privadas.


## Estado de instalación de skills individuales (2026-12-18)

La limitación de creación quedó resuelta mediante Git Blobs/Tree/Commit. Las diez carpetas individuales ya están publicadas en `.agents/skills/` en el commit `c42f34798eaa1b940d8cf3873ac1acc3547e3972`: replica-recon, replica-architect, replica-design, replica-backend, replica-diff, replica-test, replica-build, replica-deploy, replica-brand, replica-launch y replica-entrepreneur. Cada carpeta contiene su `SKILL.md`.

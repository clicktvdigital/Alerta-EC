# Bitácora de auditoría funcional — ALERTA EC 0.1.39

Fecha: 18-12-2026  
Rama de trabajo: `testing`  
Versión candidata: `0.1.39` · `versionCode 141`  
Base observada: capturas de prueba del usuario en Samsung Android.

## Hallazgos confirmados en capturas y código

| ID | Área | Hallazgo | Estado |
|---|---|---|---|
| WX-01 | Condición actual | La pantalla muestra «Lluvia» y anima lluvia por el código meteorológico del proveedor aunque el pluviómetro cercano marque 0,0 mm/2 h. El texto aclara parcialmente que la estación no representa el domicilio, pero la jerarquía visual no separa observación y pronóstico. | Pendiente |
| WX-02 | Temperatura | 15 °C, sensación 14 °C, día 17 °C y noche 11 °C carecen de etiquetas explicativas suficientemente visibles. | Pendiente |
| WX-03 | Riesgo | La escala Bajo/Atento/Precaución/Peligro está dentro de «por qué» y el nivel principal no tiene color semántico destacado. | Pendiente |
| WX-04 | Pronóstico horario | El selector MaterialButtonGroup manda demasiadas variables al menú de desbordamiento; el usuario ve solo «Condiciones». | Pendiente |
| WX-05 | Pronóstico diario | Debe compartir la misma jerarquía y selección visible que el pronóstico horario. | Pendiente |
| WX-06 | Resumen por intervalos | +1 h, +2 h, +3 h y +6 h necesitan iconos/colores y etiquetas de intensidad legibles, con hora local y datos disponibles. | Pendiente |
| MAP-01 | Capas INAMHI | La leyenda puede mostrarse aunque la tesela no pinte; el estado de capa debe diferenciar «activada», «solicitando», «visible», «sin datos» y «error». | En investigación |
| MAP-02 | Intervalos INAMHI | El registro de capas no contiene una capa de precipitación de 1 h. El código confirma precipitación 3 h y 24 h; las capas de 1 h disponibles son temperatura y humedad. No inventar una capa de precipitación horaria. | Confirmado; falta mejorar UX |
| SAT-01 | NOAA | La consulta puede quedarse en «Consultando imágenes NOAA…» y tarda demasiado. La carga actual consulta primero el listado y después descarga el cuadro; el reproductor usa una cola/descarga de cuadros. | Pendiente |
| SAT-02 | Cobertura | Los modos sectoriales aplican un recorte aproximado de Ecuador; el modo «Amplia» descarga disco completo sin recorte. Revisar georreferenciación del recorte y decidir cobertura por GPS. | En investigación |
| TV-01 | Android TV / TV Box | No hay evidencia de esta ronda en televisor. Ejecutar pruebas de memoria, foco, capas y satélite en equipos TV/TV Box después de la compilación. | Pendiente |

## Cambios ya aplicados en OTA (antes de esta auditoría visual)

- Comparación conjunta de candidato estable en GitHub Pages y versión preliminar de GitHub.
- Elección por `versionCode`, de modo que la versión estable posterior sustituya a la preliminar sin instalar otra aplicación.
- Instalador permite los dos orígenes previamente autorizados y conserva validación SHA-256 y certificado.
- Candidata actualizada a 0.1.39 / código 141.

## Plan de corrección para 0.1.39

1. Separar condición informada por proveedor, precipitación observada y lluvia prevista. La animación no debe presentarse como medición local confirmada.
2. Añadir etiquetas «Temperatura actual», «Sensación térmica», «Máxima prevista hoy» y «Mínima prevista esta noche», con unidades y fuente/actualización.
3. Mostrar el nivel de riesgo arriba con color e icono persistentes; dejar el detalle y las razones desplegables.
4. Rediseñar los selectores horario y diario para mostrar varias variables importantes directamente y reservar el menú para variables secundarias. No ocultar casi todo el contenido en tres puntos.
5. Presentar intervalos +1 h/+2 h/+3 h/+6 h con hora, icono, intensidad y color coherentes; mostrar «sin datos» cuando corresponda.
6. Revisar WMS con solicitudes de teselas reales y capturas de mapa. No marcar una capa como visible por tener solamente una leyenda o por recibir HTTP 200.
7. Mantener las capas reales de INAMHI y mostrar su intervalo verdadero. Si no existe precipitación 1 h, no etiquetar precipitación 3 h como 1 h.
8. Optimizar NOAA: petición inicial limitada, carga del cuadro más reciente primero, caché, cancelación de trabajos antiguos, tiempos límite razonables y mensajes de estado. Validar recorte de Ecuador para cada producto; «Amplia» debe identificarse claramente si muestra disco completo.
9. Ejecutar pruebas automatizadas y de regresión para Android móvil, Android TV y TV Box ARMv7.

## Criterios de aceptación

- La app nunca afirma que llueve ahora basándose solo en probabilidad o precipitación futura.
- Cada temperatura incluye su significado.
- El nivel de riesgo se ve sin abrir «por qué» y usa color accesible más texto.
- Al menos cuatro variables meteorológicas útiles se ven sin abrir el menú de tres puntos en móvil; el resto sigue accesible.
- Horas y días mantienen el mismo patrón visual y muestran la hora/fecha local.
- Las capas INAMHI muestran estado real de teselas, no solo el estado del interruptor.
- NOAA muestra primero una imagen útil, no una pantalla vacía durante toda la consulta; cobertura y fecha quedan claras.
- CI, tests, Android Automator y firma APK pasan. No publicar OTA si falla cualquiera de estos criterios.

## Pendientes para cerrar

- [ ] Corregir y probar WX-01 a WX-06.
- [ ] Diagnosticar MAP-01 con teselas WMS y evidencia visual.
- [ ] Optimizar y validar SAT-01/SAT-02.
- [ ] Completar pruebas Android TV/TV Box.
- [ ] Añadir novedades verificadas al manifiesto OTA.
- [ ] Confirmar CI, Automator, APK, firma y actualización OTA desde 0.1.38.

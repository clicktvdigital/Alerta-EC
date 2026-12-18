# Bitácora de auditoría funcional — ALERTA EC 0.1.39

Fecha: 18-12-2026  
Rama de trabajo: `testing`  
Versión candidata: `0.1.39` · `versionCode 141`  
Base observada: capturas de prueba del usuario en Samsung Android.

## Hallazgos confirmados en capturas y código

| ID | Área | Hallazgo | Estado |
|---|---|---|---|
| WX-01 | Condición actual | La pantalla mezclaba condición de lluvia del proveedor con lluvia observada. Ahora el texto identifica «lluvia reportada por el proveedor» y la animación de fondo solo usa lluvia minuto a minuto activa. Falta validar en móvil con datos reales. | Corrección incorporada; prueba pendiente |
| WX-02 | Temperatura | Se añadió «Temperatura actual»; sensación térmica mantiene su etiqueta y el rango diario ahora indica máxima prevista hoy y mínima prevista esta noche. | Corrección incorporada; prueba visual pendiente |
| WX-03 | Riesgo | El nivel de riesgo se movió a la parte superior de la tarjeta y usa verde/amarillo/naranja/rojo según el nivel. El detalle sigue desplegable. | Corrección incorporada; prueba visual pendiente |
| WX-04 | Pronóstico horario | Los nombres de las variables se acortaron y se redujo el tamaño de los botones para dejar más opciones visibles antes del desbordamiento. | Corrección incorporada; comprobar número visible en teléfono |
| WX-05 | Pronóstico diario | Se aplicó el mismo sistema de nombres compactos y botones al pronóstico diario. | Corrección incorporada; prueba visual pendiente |
| WX-06 | Resumen por intervalos | Los encabezados de +1 h/+2 h/+3 h/+6 h cambian de color según probabilidad y acumulación de lluvia. Falta revisar iconos y la misma codificación en el pronóstico diario. | Parcial; pendiente |
| MAP-01 | Capas INAMHI | Se aclaró que el interruptor significa «solicitada», no «visible». El diagnóstico del dibujo WMS sigue pendiente: la leyenda no demuestra que las teselas se rendericen. | Pendiente de diagnóstico con teselas reales |
| MAP-02 | Intervalos INAMHI | Confirmado por el registro del código y la documentación oficial: precipitación WRF 3 h y 24 h; no hay capa oficial de precipitación 1 h. Las capas horarias disponibles incluyen temperatura/humedad. | Aclaración incorporada |
| SAT-01 | NOAA | Se redujo el producto regional a 900×540, se limitaron los cuadros iniciales, se acortaron los tiempos de conexión/lectura y se conserva la imagen anterior al cambiar de modo. | Optimización incorporada; prueba de red pendiente |
| SAT-02 | Cobertura | Nubes/lluvia/rayos usan el recorte regional configurado para Ecuador; el modo «Amplia» sigue siendo de disco completo. Falta validar el encuadre exacto en el teléfono. | Parcial; pendiente |
| TV-01 | Android TV / TV Box | No hay evidencia de esta ronda en televisor. Ejecutar pruebas de memoria, foco, capas y satélite en equipos TV/TV Box después de la compilación. | Pendiente |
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

## Soluciones incorporadas en esta ronda

- Separación explícita entre lluvia reportada por el proveedor, lluvia observada y lluvia prevista.
- Animación de lluvia en la pantalla principal condicionada a evidencia de precipitación minuto a minuto activa.
- Etiqueta de temperatura actual y etiquetas completas para máxima y mínima previstas.
- Nivel de riesgo visible y coloreado sin abrir «por qué».
- Etiquetas compactas para variables de pronóstico horario y diario.
- Color de los encabezados de pronóstico horario según probabilidad y acumulación previstas.
- Descarga NOAA más ligera, menos cuadros iniciales, límites de conexión menores y conservación del último cuadro al cambiar de modo.
- Nota visible sobre los intervalos WRF que INAMHI realmente publica.

## Pendientes para cerrar

- [ ] Verificar WX-01 en el teléfono con proveedor que reporte lluvia y estación cercana en 0,0 mm; confirmar que la animación no induzca a error.
- [ ] Revisar en móvil y TV el número real de variables visibles en pronóstico horario/diario.
- [ ] Completar iconos y colores de los resúmenes diarios.
- [ ] Diagnosticar MAP-01 con teselas WMS reales, no solo leyenda y HTTP 200; confirmar que se dibujan sobre MapLibre.
- [ ] Validar el recorte de Ecuador en Nubes/Lluvia/Rayos y decidir si «Amplia» debe mantenerse como vista global o convertirse en vista regional.
- [ ] Medir el tiempo real de primera imagen NOAA en conexión móvil y Wi-Fi.
- [ ] Completar pruebas Android TV/TV Box ARMv7.
- [ ] Actualizar novedades del manifiesto OTA con cambios efectivamente publicados.
- [ ] Confirmar CI, Automator, APK firmado y actualización OTA desde 0.1.38 antes de distribuir la versión candidata.

## Regresiones observadas después de la publicación

El usuario informó que el dispositivo se actualizó automáticamente a 0.1.38 / versionCode 140, sin pulsar «Actualizar». Esto confirma que actuó algún mecanismo de actualización, pero NO demuestra que se haya instalado la estable 0.1.39 / código 141.

Hallazgo de arquitectura OTA: ReleaseService consulta primero https://clicktvdigital.github.io/Alerta-EC/version.json. Ese archivo lo genera el workflow manual .github/workflows/alerta-ec-descargas.yml. El workflow de Release estable publica GitHub Releases, pero no despliega GitHub Pages. Por tanto, la publicación de la Release no basta para que la OTA estable esté disponible. El despliegue de Pages/version.json desde el mismo SHA validado es un bloqueo P0.

Regresiones confirmadas por las nuevas capturas:
- La notificación duplica Atucucho y mezcla sector, Cochabamba y San José. Unificar administrativeLine y AlertaEcLocationLabel en una única etiqueta normalizada y deduplicada. Para el punto probado, validar Atucucho · Cochapamba · Quito; no asignar San José/El Condado sin evidencia territorial precisa.
- El icono/logo de la notificación expandida se ve pequeño o recortado. Revisar el smallIcon monocromo obligatorio y el largeIcon de marca, además del layout expandido.
- El usuario sigue viendo animación de lluvia aunque no llueve desde hace horas. El modelo de texto separa lluvia del proveedor y observación, pero el comportamiento real de animación debe verificarse con observación minuto a minuto válida y reciente.
- En pronóstico horario y diario solo aparece «Condiciones»; el resto queda en el menú de tres puntos. El MaterialButtonGroup compacto no resolvió la distribución. Reemplazar por selector horizontal desplazable/adaptable con varias variables visibles.
- Las capas INAMHI siguen sin producir cambios visibles. No declarar visible una capa por mostrar leyenda o por HTTP 200; validar teselas meteorológicas reales y renderizado MapLibre.
- La recomendación preventiva no tiene jerarquía visual suficiente. Aplicar color semántico, icono y contraste accesible a Bajo/Atento/Precaución/Peligro.

## Prioridades para la siguiente actualización

1. P0: desplegar GitHub Pages/version.json para 0.1.39 código 141 desde el mismo SHA aprobado; verificar versión, código, SHA-256, certificado y APK por perfil. Garantizar que una prerelease de código inferior nunca sustituya una estable de código superior.
2. P1: corregir deduplicación geográfica y presentación del icono de notificación.
3. P1: corregir la fuente de verdad de la animación de lluvia y añadir prueba que impida animación de lluvia cuando no hay observación actual válida.
4. P1: rediseñar los selectores horario/diario para mostrar al menos cuatro variables sin abrir overflow.
5. P1: instrumentar WMS/MapLibre y marcar visible solo después de comprobar teselas meteorológicas no transparentes.
6. P2: mejorar visualmente recomendaciones y niveles de riesgo.
7. P2: ampliar Android Automator para comprobar contenido visible, ubicación sin duplicados, animación, botones de variables, capas renderizadas, iconos y OTA RC 140 a estable 141.
8. Repetir pruebas en Samsung, Android TV FHD y TV Box ARMv7.

No publicar otra etiqueta estable hasta cerrar P0 y validar las regresiones P1. No marcar como resuelto un cambio únicamente porque compile o porque Android Automator consiga abrir la actividad.

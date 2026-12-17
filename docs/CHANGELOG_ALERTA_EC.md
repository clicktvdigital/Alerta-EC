# Cambios de ALERTA EC

## En desarrollo — 2026-12-17 (PR #12)

- Ampliado el benchmark funcional clean-room de Amaru y la matriz de diferencias con ALERTA EC.
- Primera corrección meteorológica: la condición del proveedor ahora se identifica como tal en Ecuador para no confundir «Lluvia» con la medición puntual EPMAPS.
- Añadida prueba JVM para el texto de procedencia meteorológica.
- **Pendiente:** CI, compilación y pruebas en Android TV/teléfono. Esta entrada no representa una versión publicada ni un APK estable.


Registro en español de las compilaciones de ALERTA EC (rama `alerta-ec`). Lo más reciente va arriba.
Los 4 perfiles de APK de cada compilación se describen en [README.md](../README.md#descargas-directas).

## 🗓️ Resumen del 25-11-2026

<img src="../artwork/alerta-ec/alerta-ec-master.png" alt="ALERTA EC" width="120" align="right" />

Jornada de tres versiones (**v0.1.23 → v0.1.25**) centrada en que cada aviso se escuche **una sola vez y con el sonido correcto**:

- 🔔 Un canal por fenómeno, tono propio para la niebla, voz de lluvia próxima y aviso al despejar.
- 🏠 Tarjeta de alertas del inicio que se cierra deslizando o con X, y que se puede ubicar arriba, abajo u ocultar.
- 🔄 Buscador de actualizaciones y «Novedades» alineados con la versión publicada.
- 🚀 Notas de Release preparadas en [docs/releases/v0.1.25.md](releases/v0.1.25.md). *Corrección (v0.1.26): la etiqueta `v0.1.25` nunca se publicó; el primer Release después de v0.1.22 es `v0.1.26`.*
- 🛠️ Mantenimiento: la prueba de Release firmada (`alerta-ec-release-test.yml`) lee la versión desde Gradle en lugar de exigir v0.1.11. La firma de producción y los 4 perfiles de APK no cambian.
- 🧹 Se cerraron los PR #1 y #2 (v0.1.15 y README antiguo), ya reemplazados por la línea actual.
- 📦 **Obtainium:** el Release estable de GitHub ahora adjunta los 4 perfiles (`alertaec-phone-arm64-v8a.apk`, `alertaec-phone-armeabi-v7a.apk`, `alertaec-tv-fhd-armeabi-v7a.apk`, `alertaec-tvbox-hd-armeabi-v7a.apk`) y `SHA256SUMS.txt`, además del APK universal. Obtainium mostraba 0.1.22 porque era el último Release publicado. La configuración por equipo está en el README.
- 🍏 **Nueva Web App oficial para iPhone** en https://clicktvdigital.github.io/Alerta-EC/iphone/ (PWA para Safari iOS, fuentes en `docs/web-iphone/`):
  - Clima actual, sensación térmica, lluvia, pronóstico por horas y 7 días (Open-Meteo, con respaldo de MET Norway), por GPS, ciudad o sector de Ecuador.
  - Índice de riesgo de lluvia 0-100 (🟢 Tranquilo, 🟡 Atento, 🟠 Precaución, 🔴 Peligro) con la misma fórmula que la app de Android.
  - Mapa ligero de Ecuador y reportes de la comunidad (Supabase, clave pública `anon` inyectada en el despliegue): ver, enviar y denunciar.
  - Guía de instalación en 2 pasos (Compartir → «Agregar a inicio»), funcionamiento a pantalla completa y caché básica sin conexión.
  - Se publica con el mismo workflow de descargas; los 4 APK y `version.json` no cambian.

## v0.1.28 (130) · 25-11-2026

- **Control remoto en Configuración y Acerca de, verificado en Android TV:** la v0.1.27 compilaba pero en el TV real ABAJO seguía sin salir de la barra superior (Atrás / `i`), aunque todas las filas eran enfocables (comprobado con `uiautomator`).
  - Causa real: en el TV, la búsqueda geométrica de foco de Compose no cruza de la barra superior a las filas de la lista, así que `DPAD_DOWN` quedaba sin manejar.
  - `tvDpadList` registra un `OnUnhandledKeyEventListener` en la vista de Compose: si ABAJO llega sin manejar y el foco está fuera de la lista, entra a la primera fila visible mediante `FocusRequester` sobre el `focusGroup`.
  - Dentro de la lista, ARRIBA/ABAJO usan la búsqueda geométrica y, si falla, el orden de las filas (`Next`/`Previous`). Si no hay más filas, la lista se desplaza por pasos. La fila enfocada siempre se desplaza a la vista.
  - `focusProperties { onExit }`: el foco nunca sale de la lista hacia abajo y solo sube a la barra superior cuando ya se ve el inicio de la lista.
- Firma de producción, iconos y los 4 perfiles de APK sin cambios.

## v0.1.27 (129) · 25-11-2026

- **Corrección real del control remoto en Configuración y Acerca de (Smart TV y TV Box):** en la v0.1.26 ARRIBA/ABAJO seguían sin moverse por las opciones; solo funcionaban Atrás, la `i` e IZQUIERDA/DERECHA.
  - Causa: `tvDpadScroll` añadía `.focusable()` al contenedor de la lista. Al bajar desde la barra superior, Compose enfocaba la lista entera (invisible) en lugar de la primera opción, y desde ahí `moveFocus` no encontraba ninguna fila.
  - Solución: nuevo modificador `tvDpadList` (en `TvDpadScroll.kt`) que convierte la lista en `focusGroup()` sin ser destino de foco. El foco entra directo a la fila más cercana, ARRIBA/ABAJO van fila por fila y la fila enfocada se desplaza a la vista con animación. Si ya no hay filas pero queda contenido, la lista baja o sube por pasos. Mientras la lista todavía puede subir, `focusProperties { onExit }` impide que el foco salte a la barra superior.
  - Se aplica a todas las pantallas de Configuración (`PreferenceScreen`), Autosoporte y Acerca de. Detalles y Alertas mantienen `tvDpadScroll` sin cambios.
  - IZQUIERDA/DERECHA y OK/ENTER mantienen su comportamiento; el foco neón cian sin fondo morado de la v0.1.26 se conserva.
- *Nota (v0.1.28): esta corrección no bastó en el Android TV real; ver v0.1.28.*
- Firma de producción, iconos y los 4 perfiles de APK sin cambios.

## v0.1.26 (128) · 25-11-2026

- **Control remoto en Configuración y Acerca de (Smart TV y TV Box):**
  - Todas las pantallas de Configuración (`PreferenceScreen`) y Autosoporte usan `tvDpadScroll`: ARRIBA/ABAJO mueven el foco a la siguiente opción y la lista la muestra (bring into view); si no hay más opciones y queda contenido, la lista toma el foco y se desplaza por pasos, sin que el foco se pierda fuera de la pantalla.
  - Si el foco iba a salir hacia la barra superior mientras la lista aún puede subir, se queda en la lista y sube primero.
  - IZQUIERDA/DERECHA y OK/ENTER conservan su comportamiento en los controles de cada fila.
  - Foco neón cian (`TvNeonCyan`) con borde de 3 dp y brillo en las tarjetas de Configuración; el realce de foco ya no usa el morado del tema.
  - Detección de TV ampliada: leanback, television o equipos sin pantalla táctil (TV Box genéricos).
- **Alertas en el inicio:** se mantiene el cierre deslizando a izquierda o derecha, la X enfocable y la posición arriba/abajo/oculta (v0.1.24).
- **GitHub Releases y Obtainium:** el workflow `alerta-ec-release.yml` solo publica al subir una etiqueta `v*`; después de `v0.1.22` no se subió ninguna, por eso Obtainium y GitHub mostraban 0.1.22. Se publica la etiqueta `v0.1.26` con los 4 perfiles de APK y `SHA256SUMS.txt`.
- Firma de producción, iconos y los 4 perfiles de APK sin cambios.

## v0.1.25 (127) · 25-11-2026

- **Buscar actualizaciones (Acerca de):**
  - Compara el `versionCode` publicado en `version.json` del sitio de descargas y, si falta, compara el `versionName` parte por parte.
  - Abre la página del perfil correcto (`celular`, `celular-v7` o `tv`). Si no hay novedades, muestra la versión y el código instalados.
  - Las versiones 0.1.23 y anteriores todavía consultan GitHub Releases (última: v0.1.22), así que no pueden ver las nuevas hasta actualizar una vez a mano.
- **Sonidos sin duplicados:**
  - Hay un solo canal por fenómeno, con nombre en español: Lluvia, Tormenta y rayos, Granizo, Viento fuerte, Niebla y neblina, Sismo y tsunami, Inundación y deslizamiento, Actividad volcánica e incendios, y Alerta crítica.
  - Se eliminan las copias «sin vibración» de la v5, que tenían el mismo nombre. La app vibra con el patrón del fenómeno si la vibración está activada.
  - Los canales de solo vibración y sin sonido muestran su variante en el nombre.
- **Sonido del fenómeno real:**
  - La niebla y la neblina tienen un tono propio, nuevo y original.
  - Al despejar tras lluvia, tormenta, niebla o viento suena un tono suave y la voz dice «Ya despejó en …».
- **Sin silencio:** todos los canales de sonido de ALERTA EC tienen importancia alta, con aviso emergente y sonido. Alertas, lluvia, sonido, vibración y voz vienen activados.
- **Voz de lluvia próxima:** «Atención, va a llover pronto en …», una vez por episodio de lluvia.
- **Una sola notificación sonora y una sola voz por actualización:**
  - Si en el mismo ciclo coinciden alerta oficial, lluvia próxima, eventos y condición actual, solo suena el primero en ese orden; los demás se publican en silencio.
  - Las alertas extremas oficiales siempre suenan.

## v0.1.24 (126) · 25-11-2026

- **Alertas en el inicio:**
  - La tarjeta de alertas meteorológicas se cierra deslizándola a la izquierda o a la derecha, o con su botón X. El botón se puede enfocar con el control remoto (D-pad + OK) y tocar en el celular.
  - Vuelve sola cuando llega una alerta nueva.
  - Un botón «Mover abajo / Mover arriba» dentro de la tarjeta cambia su posición, y el ajuste «Pantalla principal → Alertas en el inicio» deja elegir Arriba, Abajo u Ocultas.
- **Versión alineada:**
  - El buscador de actualizaciones y el enlace «Novedades» ahora usan el sitio de descargas (`version.json`), que siempre tiene la compilación actual.
  - Antes consultaban GitHub Releases, donde la última publicación sigue siendo v0.1.22. Eso hacía aparecer la 0.1.22 estando en la 0.1.23, y además el enlace de novedades llevaba a una página inexistente.

## v0.1.23 (125) · 25-11-2026

- Nueva versión para que Android y los usuarios reconozcan la actualización respecto a v0.1.22 (124). Incluye todos los cambios listados abajo y las descargas directas firmadas.

## v0.1.22 · compilaciones del 24 y 25-11-2026

### Descargas y compilación
- Descargas directas en GitHub Pages con una página corta por perfil (vista previa para WhatsApp/redes y descarga automática). Los 4 APK van firmados con la clave de producción y se verifica el certificado SHA-256 antes de publicar. No se crean etiquetas ni Releases (`.github/workflows/alerta-ec-descargas.yml`, `scripts/build_download_site.py`).
- La clave pública de Supabase (`ALERTAEC_SUPABASE_ANON_KEY`) se inyecta desde GitHub Secrets en CI, Release y Descargas. Gradle rechaza claves `service_role`/`sb_secret_` y avisa si la clave falta.

### Notificaciones, sonido y voz
- La notificación fija del clima usa un canal silencioso nuevo (`widget_silent_v2`) y el canal antiguo con tono genérico de Android se elimina.
- Al actualizar con novedad (niebla, lluvia, tormenta, granizo, viento o nieve) suena el tono propio de ALERTA EC del fenómeno y luego la voz, p. ej. «Estamos con niebla ahorita en Quito. 12 grados. Usa luces bajas.» Una sola vez por cambio (no se repite en 2 horas).
- Cada notificación o evento se dice en voz alta una sola vez.
- Vienen activados por defecto: notificación del clima por horas, temperatura en la barra de estado, sensación térmica, sonido y vibración de lluvia e iconos monocromos.

### Inicio y pronóstico
- Tarjeta «Lluvia ahora» con un índice de riesgo de 0 a 100 (Tranquilo, Atento, Precaución o Peligro) y el botón «¿Por qué este nivel?» con sus razones: probabilidad, milímetros previstos, minuto a minuto, pluviómetros EPMAPS, INAMHI WRF y reportes de la comunidad.
- Botones de estilo neón transparentes con foco visible. Los de «Abrir mapa» y «Colaborar» se apilan en celulares para que no se corten.
- Pronóstico diario extendido a 16 días con Open-Meteo después del último día de MET Norway.
- Bloque de reloj por defecto, recomendaciones de abrigo, calor y conducción, y guía de intensidad alineada.
- Unidades de Ecuador por defecto (°C, mm, km/h, km, hPa), con una explicación y un ejemplo práctico en cada bloque de «Apariencia → Unidades».

### Mapa y satélite
- Mapa centrado en Ecuador, con flechas, zoom con OK, retroceso por capas y foco neón para el control remoto.
- Capas INAMHI de lluvia 3 h, humedad 1 h, temperatura 1 h y 3 h y viento, con reproducción y pausa, leyenda de colores y «Capa zona».
- Satélite GOES-19 (NOAA) en modos Nubes, Lluvia, Rayos y Amplia, con tamaño compacto en TV y equipos con poca memoria.

### Comunidad (Supabase)
- Reportes comunitarios con severidad (Leve, Moderada, Alta o Crítica), lista de reportes cercanos y denuncias. Tres denuncias ocultan un reporte.
- Solo usa la clave pública. Las reglas RLS y los límites anti-abuso están en `docs/supabase/alerta_ec_comunidad.sql`.
- Las coordenadas se redondean a unos 1 km y solo se envían si el usuario lo marca.

### Autosoporte
- Si un dato no trae fecha propia, se usa la fecha real de la última actualización que lo guardó, así que ya no aparece «No consta fecha de adquisición verificable». Si los datos están viejos, el autosoporte pide una actualización segura por sí mismo.
- En Android TV, la falta de GPS ya no cuenta como fallo.

### Televisión y arranque
- Intro adaptada a cada perfil (TV FHD, TV Box HD y celular vertical), banner 16:9 de TV y navegación completa con el control remoto (D-pad).
- Fuentes de Ecuador (EPMAPS e INAMHI) en la cabecera y actualización inmediata al elegir una ubicación.

## Corrección de CI — 2026-12-17 (PR #12)

- **Causa raíz:** dos referencias antiguas quedaron después del cambio de contrato EPMAPS: `WeatherUpdateJob.kt` llamaba `lastHour()` y `HeaderViewHolder.kt` leía `lastHourMm`.
- **Evidencia:** Verificación continua run `50140448278` y Android Release Automator run `50140448548`, ambos fallaron en `:app:compileBasicDebugKotlin`. El resto de los pasos anteriores, incluidos los siete perfiles de auditoría, terminó correctamente.
- **Corrección:** se actualizaron ambos usos a `lastTwoHours()` y `accumulatedTwoHoursMm`.
- **Prevención:** `scripts/validate_alerta_ec.py` ahora detecta referencias EPMAPS obsoletas en todos los Kotlin de producción antes de ejecutar Gradle.
- **Pendiente:** validar el nuevo commit en GitHub Actions. No representa una versión publicada ni un APK estable.

## Prevención de ejecuciones CI duplicadas — 2026-12-17

- Se detectó una cadena de ejecuciones simultáneas de Verificación continua y Android Release Automator porque cada commit consecutivo de la rama disparaba ambos workflows.
- Se añadió `concurrency.group` por workflow + PR/ref y `cancel-in-progress: true` en ambos archivos de workflow.
- La corrección de referencias EPMAPS quedó validada por Verificación continua run `50141676428` (SUCCESS). Android Release Automator y la última pareja de ejecuciones aún deben cerrar en PASS.
- Las ejecuciones antiguas creadas antes de añadir `concurrency` no se cancelan retroactivamente.

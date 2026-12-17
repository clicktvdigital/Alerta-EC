# ALERTA EC — Plan maestro, continuidad y cartera de cambios

**Última actualización:** 2026-12-17  
**Rama de documentación:** `docs/plan-maestro-continuidad-20261217`  
**Base de código:** `alerta-ec` en `c8f9834c0b322018a4f9fc16ef8f6cbf326567d9`  
**Propósito:** mantener una fuente única y persistente de errores, correcciones, decisiones, propuestas, pruebas y trabajo futuro. Este documento no declara implementado nada que no tenga evidencia.

## 1. Reglas de continuidad y gobierno

1. Este archivo es la cartera maestra. `docs/CONTINUAR_AQUI.md` es el punto de entrada para retomar el trabajo y debe enlazar aquí.
2. Cada hallazgo recibe un ID estable (por ejemplo `TV-001`, `GEO-001`, `WX-001`). No se borra al resolverse: cambia a `RESUELTO` con versión, commit, prueba y evidencia.
3. Estados permitidos: `REPORTADO`, `REPRODUCIDO`, `EN ANÁLISIS`, `PROPUESTO`, `PENDIENTE DE APROBACIÓN`, `APROBADO`, `EN IMPLEMENTACIÓN`, `BLOQUEADO`, `RESUELTO`, `DESCARTADO`.
4. Prioridades: `P0` seguridad/alertas incorrectas/funciones críticas; `P1` fallos funcionales de uso frecuente; `P2` mejoras importantes; `P3` ideas futuras.
5. Un PASS estático no demuestra comportamiento real. Separar evidencia estática, unit tests, instrumentación, CI, prueba en dispositivo y validación del usuario.
6. Las correcciones necesarias y de bajo riesgo pueden implementarse en una rama de trabajo. Cambios comerciales, pagos, recopilación de datos, permisos nuevos, servicios de pago, rediseños grandes y cambios de política requieren aprobación explícita.
7. No publicar Releases, modificar firma, applicationId, secretos, permisos sensibles ni borrar ramas sin autorización.
8. Antes de cada tanda: leer este documento, `CONTINUAR_AQUI.md`, el changelog y los informes más recientes; revisar Git status y commit real.
9. Después de cada tanda: actualizar estado, pruebas, evidencias, changelog, versión objetivo y recomendaciones. No cerrar una tarea solo porque compiló.
10. No mantener un «pendiente» oculto: todo bloqueo debe tener responsable lógico, causa, siguiente acción y condición de cierre.

## 2. Línea base verificada al abrir esta cartera

- Repositorio: [clicktvdigital/Alerta-EC](https://github.com/clicktvdigital/Alerta-EC).
- Rama estable observada: `alerta-ec`.
- Commit observado: `c8f9834c0b322018a4f9fc16ef8f6cbf326567d9` (mensaje: documentar auditoría funcional v0.1.37 y evidencia Automator).
- La rama estable no está protegida según la lectura de GitHub; crear ramas de trabajo y PR antes de integrar.
- El README del commit consultado todavía menciona v0.1.31 en su bloque de novedades. Debe contrastarse con Gradle, version.json, Releases y CI; posible documentación desactualizada, no asumir que el APK instalado corresponde a esa versión.
- El repositorio ya contiene `docs/replica/recon-amaruapp.md`, `scripts/alerta_ec_autonomous.py`, el wrapper Fish `scripts/alerta-ec-multiagent.fish`, Graphify, JCodeMunch, perfiles de agentes y workflows de Android Automator.
- El wrapper Fish delega a `scripts/alerta_ec_autonomous.py`. El informe del 17-12-2026 encontró que Graphify update falló por la opción no admitida `--no-viz`; Graphify query y el índice JCodeMunch sí respondieron. JCodeMunch registró una advertencia de parser C# de Tree-sitter, pero el índice Kotlin fue generado. Corregir compatibilidad del comando sin ocultar errores.
- La auditoría multiagente anterior fue estática. Los siete perfiles no equivalen a siete LLM que modificaron y probaron el producto.

## 3. Incidencias reportadas y cartera inicial

### Android TV / navegación

| ID | Prioridad | Estado | Hallazgo | Criterio de cierre |
|---|---|---|---|---|
| TV-001 | P1 | REPORTADO | «Omitir introducción» no responde al control remoto. | Prueba UIAutomator/Compose en TV: OK activa, foco visible y transición correcta. |
| TV-002 | P1 | REPORTADO | Bloques de mapa meteorológico, reseñas, redactar reportes, adjuntar evidencias, ver reportes comunitarios y apoyar al proyecto no aceptan OK ni navegación DPAD consistente. | Recorrido completo con arriba/abajo/izquierda/derecha/OK/Back; ningún control interactivo queda fuera del foco. |
| TV-003 | P1 | REPORTADO | «Mover abajo» y X de la tarjeta de alertas meteorológicas no funcionan. | Verificar acción real, accesibilidad, foco y gesto; pruebas instrumentadas y dispositivo. |
| TV-004 | P2 | REPORTADO | Consejo preventivo aparece blanco y sin jerarquía visual suficiente. | Contraste, tema claro/oscuro, TV 1080p/720p y leyenda comprensible. |
| TV-005 | P2 | EN ANÁLISIS | El XML UIAutomator muestra controles Compose con bounds y semántica/clickability no propagadas como se espera. | Comparar semantics tree Compose, árbol UIAutomator y acción de click real. No inferir causa solo del XML. |

### Meteorología y estaciones

| ID | Prioridad | Estado | Hallazgo | Criterio de cierre |
|---|---|---|---|---|
| WX-001 | P0 | REPORTADO | La interfaz muestra «Lluvia» aunque la estación EPMAPS P03 Rumihurco-Machángara informa 0,0 mm medidos. | Separar claramente observación actual, acumulado, pronóstico y probabilidad. No etiquetar como lluvia observada si la medición es cero o no existe. |
| WX-002 | P1 | REPORTADO | La explicación meteorológica no aclara 19 °C, sensación térmica, máxima diurna y mínima nocturna. | Etiquetas y textos explicativos sencillos; distinguir temperatura actual, sensación térmica y extremos previstos. |
| WX-003 | P1 | EN ANÁLISIS | Se selecciona estación P03 a 1,4 km; comprobar si existen estaciones más cercanas y si la distancia se calcula desde el GPS vigente. | Mostrar coordenadas de usuario/estación, distancia geodésica, frescura y calidad; selección por proximidad y validez, no por nombre. |
| WX-004 | P1 | PROPUESTO | Motor de riesgo multifuente inspirado funcionalmente en Amaru: lluvia observada y prevista, tormentas, terreno, ríos, costa y reportes ciudadanos. | Modelo calibrado, explicación de contribuciones, datos faltantes como desconocidos y validación histórica antes de elevar alertas. |

### Geolocalización y territorio Ecuador

| ID | Prioridad | Estado | Hallazgo / mejora | Criterio de cierre |
|---|---|---|---|---|
| GEO-001 | P0 | EN ANÁLISIS | Verificar que la dirección Atucucho/Unión La Paz corresponda a coordenadas actuales y no a una etiqueta o caché antigua. | Prueba de ubicación, geocodificación y cambio de sector con trazabilidad. |
| GEO-002 | P1 | PROPUESTO | País, provincia, cantón, distrito con tipo institucional, parroquia civil, ciudad, barrio, sector, código postal y parroquia eclesiástica cuando exista evidencia. | Resolver por polígonos oficiales y fuentes verificables; registrar fuente, fecha y confianza por campo. |
| GEO-003 | P1 | EN ANÁLISIS | Revisar `DetailedLocationProvider`, caché de 30 minutos, enriquecimiento Android/Nominatim y `applyUserVerifiedZone` de 75 m. | No mezclar campos incompatibles; conservar GPS original; invalidar caché por distancia/edad; datos del usuario solo como etiqueta confirmada y con alcance limitado. |
| GEO-004 | P1 | PROPUESTO | Usar INEC/IGM para límites y divisiones administrativas, OSM/Nominatim para direcciones y lugares, portal oficial de código postal para validación y directorios eclesiásticos para parroquias religiosas. | Confirmar licencias, cobertura, formatos y disponibilidad de API/descargas. No inventar endpoints ni declarar API abierta si solo existe portal web. |
| GEO-005 | P2 | PROPUESTO | Paquetes territoriales offline para Ecuador. | Dataset con licencia compatible, fecha de actualización, hash y estrategia de actualización. |

### Comunidad, evidencias y soporte

| ID | Prioridad | Estado | Hallazgo / mejora | Criterio de cierre |
|---|---|---|---|---|
| COM-001 | P1 | REPORTADO | Crear reseñas/reportes, adjuntar evidencias y ver reportes no funcionan bien en Android TV. | Flujo móvil y TV con foco, validación, errores recuperables y pruebas de integración. |
| COM-002 | P1 | PROPUESTO | Moderación de reportes: confirmaciones, desacuerdos, denuncias, confianza y revisión humana. | Protección antiabuso, límites, RLS, trazabilidad y política de retención. |
| COM-003 | P1 | PROPUESTO | Privacidad de evidencias: avisar sobre rostros, placas, documentos y metadatos EXIF. | Sanitización y consentimiento antes de subir; pruebas de eliminación y acceso. |
| COM-004 | P2 | PROPUESTO | Historial y estado de reportes del usuario sin exigir datos personales innecesarios. | Modelo de privacidad aprobado y amenaza revisada. |

### Copia de informes / automatización / agentes

| ID | Prioridad | Estado | Hallazgo | Criterio de cierre |
|---|---|---|---|---|
| OPS-001 | P1 | REPORTADO | «Copy total» no entrega el informe recién generado y puede copiar una salida anterior. | Ordenar por ejecución/fecha, seleccionar el artefacto de la sesión actual, validar hash y contenido, y probar dos informes consecutivos distintos. |
| OPS-002 | P1 | REPORTADO | Los comandos de Termux no siempre copian el resultado correcto al portapapeles. | Un helper común escribe archivo, verifica que exista/no esté vacío, copia ese path exacto y confirma resultado; fallback visible si falta Termux:API. |
| OPS-003 | P1 | IMPLEMENTADO EN RAMA / PENDIENTE DE VALIDACIÓN | El orquestador usaba `--no-viz`, opción rechazada por la versión instalada. | Cambio en `3292c113`: usar `graphify update .` y `graphify .` sin flags adicionales. Falta ejecutar el orquestador en Termux, comprobar actualización del grafo, query y código de salida. |
| OPS-004 | P1 | EN ANÁLISIS | JCodeMunch informa warning del parser C# de Tree-sitter en Termux. | Comprobar que Kotlin/Java/XML/Gradle requeridos estén indexados; warning no debe ocultar indexación incompleta. |
| OPS-005 | P1 | PROPUESTO | Orquestador con agentes por dominio y contrato común de tareas. | Cada agente entrega hallazgos, archivos, evidencia, propuesta, riesgo y pruebas; coordinador resuelve conflictos y evita ediciones simultáneas. |
| OPS-006 | P1 | PROPUESTO | Recomendaciones separadas de cambios automáticos. | Autocorrección solo para defectos aprobados y acotados; nuevas funciones requieren decisión del propietario. |
| OPS-007 | P2 | PROPUESTO | Informe único y actualizado por ejecución, con índice de evidencias. | Cada ejecución tiene ID único, timestamp, rama, commit, artefactos y manifest; «último informe» apunta al ID más reciente, nunca a un nombre fijo obsoleto. |

### Rendimiento, seguridad y distribución

| ID | Prioridad | Estado | Hallazgo / mejora | Criterio de cierre |
|---|---|---|---|---|
| PERF-001 | P2 | EN ANÁLISIS | Captura TV: janky frames 2,76%; percentil 90 de 8 ms; se reportaron contadores altos de latencia de entrada. | Repetir medición con mismo dispositivo, escenario, duración y versión; analizar trazas de input/UI thread antes de atribuir causa. |
| QA-001 | P1 | CONFIRMADO / PENDIENTE DE IMPLEMENTACIÓN | `app/build.gradle.kts` configura `testInstrumentationRunner = AndroidJUnitRunner`, pero en `dependencies` solo aparece `testImplementation(libs.bundles.test)` y `testRuntimeOnly(libs.junit.platform)`. No aparecen dependencias `androidTestImplementation` para AndroidX Test, Compose UI Testing, UIAutomator ni Espresso. La ruta `app/src/androidTest` no existe en la rama inspeccionada. El workflow CI ejecuta pruebas JVM `:app:testBasicDebugUnitTest`, compila y ensambla Debug, pero no ejecuta `connected...AndroidTest` ni pruebas UI en emulador/dispositivo. | Añadir dependencias y catálogo versionado compatibles con AGP/Kotlin/Compose actuales; crear pruebas instrumentadas reales; habilitar emulador o dispositivo de pruebas en CI; ejecutar DPAD/OK/Back en Android TV físico con Automator. No confundir runner configurado con pruebas disponibles. |
| SEC-001 | P0 | PROPUESTO | Revisar privacidad de ubicación, reportes, adjuntos, permisos, claves y RLS. | Auditoría estática + pruebas dinámicas; ninguna clave service_role en APK. |
| REL-001 | P1 | EN ANÁLISIS | README, version.json, Gradle, Releases y APK podrían no estar sincronizados. | Una única fuente de versión; validar los cuatro perfiles, firmas, hashes, versionCode y changelog. |

## 4. Benchmark clean-room de Amaru

Fuentes públicas revisadas el 2026-12-17:
- Sitio: https://amaruapp.com/
- Mapa web: https://amaruapp.com/app
- Cómo funciona: https://amaruapp.com/info.php
- Método de riesgo: https://amaruapp.com/como-medimos
- Soporte: https://amaruapp.com/soporte
- Apoyo: https://amaruapp.com/apoyar.php
- Google Play: https://play.google.com/store/apps/details?id=ec.bonsai.amaru
- Prensa de contexto: https://www.primicias.ec/ciencia-tecnologia/lluvias-inundaciones-ecuador-guayaquil-amaru-aplicacion-alertas-135827/

La documentación pública de Amaru describe la combinación de tormentas, lluvia observada, pronóstico, terreno, ríos, mareas/oleaje y reportes comunitarios. Publica niveles Normal, Atención, Alerta y Peligro, explica por qué se activa un nivel, permite seguir zonas, reportar con fotos y revisar rutas. También declara que es una herramienta informativa y no sustituye a autoridades.

### Qué estudiar para ALERTA EC

| Área | Investigación / propuesta | Decisión |
|---|---|---|
| Mapa | Capas, filtros, selección de cualquier punto, ficha y leyenda persistente. | Prototipo propio; conservar MapLibre y fuentes con licencia compatible. |
| Riesgo | Índice explicable y multifuente, separado de la lluvia puntual. | Diseñar y validar; no copiar fórmula propietaria ni afirmar equivalencia. |
| Reportes | Tipo, severidad, descripción, foto, confirmaciones y denuncias. | Revisar el Supabase actual antes de duplicar funciones. |
| Rutas | Evaluación por segmentos y avisos durante viaje. | Propuesta futura P2; requiere fuentes de vías y motor de rutas. |
| Zonas seguidas | Casa, trabajo, escuela y otras ubicaciones con alertas de cambios. | Auditar sistema actual; mejorar deduplicación y preferencias. |
| Ayuda/IA | Preguntas en lenguaje natural con datos actuales y fuentes citadas. | Propuesta P3; requiere presupuesto, seguridad y límites de respuesta. |
| Donaciones | Amaru publica opciones de tarjeta/Apple Pay/Google Pay y PayPal. | Estudiar opciones locales como PayPhone/PayPal; no integrar ni almacenar pagos sin aprobación. |
| Privacidad | Sin cuenta obligatoria, reportes anónimos y controles de borrado. | Mantener minimización de datos y auditar políticas actuales. |

**Límite legal y técnico:** no se ha verificado un repositorio público oficial con el código fuente de Amaru. La referencia será funcional y visual mediante observación pública. No copiar APK, código, marca, textos, iconos, recursos ni endpoints privados. Implementar de forma independiente y respetar licencias de mapas/datos.

## 5. Fuentes de geodatos para Ecuador

Candidatos a verificar antes de integrar:
- INEC: división político-administrativa, códigos y cartografía estadística: https://www.ecuadorencifras.gob.ec/
- IGM / Geoportal: cartografía y servicios geográficos: https://www.geoportaligm.gob.ec/
- OpenStreetMap / Nominatim: https://www.openstreetmap.org/ y https://nominatim.org/
- Código Postal Ecuador: https://www.codigopostal.gob.ec/
- Directorios de diócesis/arquidiócesis: fuente para parroquia eclesiástica, no para límites civiles.

No afirmar que cada portal tiene una API REST abierta. Confirmar servicios, formatos, licencias, límites de uso, atribución y actualizaciones. Preferir descargas oficiales versionadas y consultas espaciales locales cuando sea viable.

Cada campo geográfico debe incluir: valor, fuente, fecha de consulta/edición, tipo de evidencia, nivel de confianza y estado (confirmado, aproximado, no disponible, conflictivo). GPS debe conservar latitud/longitud, accuracy, provider, elapsedRealtime y wall-clock timestamp. No presentar la precisión del GPS como precisión de la dirección.

## 6. Organización de agentes y skills

Perfiles de trabajo sugeridos:
1. Arquitectura Android: dependencias, módulos, compatibilidad, límites de capas.
2. Especialista Android TV: foco DPAD, OK, back, navegación y 720p/1080p.
3. UX/accesibilidad: semántica Compose, contraste, tamaños, TalkBack y foco visible.
4. Móvil/GPS: permisos, ubicación, precisión, caché, lifecycle y batería.
5. Meteorología: unidades, observaciones, pronósticos, calidad y riesgo.
6. Mapas/geoespacial: MapLibre, WMS, estaciones, polígonos y geocodificación.
7. Comunidad/backend: Supabase, RLS, moderación, evidencias y privacidad.
8. QA/Automator: pruebas JVM, instrumentadas, UIAutomator y dispositivos reales.
9. Seguridad: secretos, permisos, dependencias, supply chain y superficie de ataque.
10. Rendimiento: Perfetto, gfxinfo, memoria, ANR y latencia.
11. Release/CI: workflows, APK, firma, versionado y artefactos.
12. Integrador/orquestador: desduplicar hallazgos, priorizar y mantener este documento.

Cada agente debe devolver obligatoriamente:
- ID de hallazgo relacionado o ID nuevo.
- Evidencia exacta y comandos reproducibles.
- Causa confirmada o hipótesis claramente marcada.
- Archivos afectados y dependencias.
- Corrección propuesta y riesgo de regresión.
- Pruebas antes/después.
- Recomendación: corregir ahora / pedir aprobación / descartar.
- Estado actualizado y condición de cierre.

No permitir que dos agentes editen simultáneamente el mismo archivo. Usar análisis en paralelo y cambios por tandas serializadas, con revisión integradora.

## 7. Ciclo de trabajo por versión

1. Capturar commit, rama, versión instalada, dispositivos y Git status.
2. Leer cartera, continuidad, changelog y último informe de Automator/CI.
3. Actualizar Graphify y JCodeMunch con comandos compatibles con las versiones instaladas.
4. Ejecutar perfiles relevantes y cruzar resultados.
5. Clasificar hallazgos P0–P3 y deduplicar.
6. Implementar primero una corrección pequeña con prueba que falle antes y pase después.
7. Ejecutar validador, pruebas JVM, instrumentadas, build y análisis de seguridad.
8. Revisar diff y actualizar esta cartera, continuidad y changelog.
9. Crear PR; no publicar Release automáticamente.
10. Instalar en Samsung y Android TV/TV Box; ejecutar recorridos reales y conservar evidencia.
11. Cerrar únicamente con CI y pruebas de dispositivo aprobadas. Si falta una prueba, queda explícitamente pendiente.

### Condición de una versión candidata
- Cero fallos P0 abiertos.
- Ningún P1 declarado resuelto sin evidencia.
- CI requerida en verde.
- Cuatro perfiles APK verificados cuando aplique.
- Firma, SHA-256, versionCode y versionName correctos.
- Pruebas de TV y móvil documentadas.
- Changelog y continuidad actualizados.
- Propuestas no aprobadas separadas del alcance de la versión.

### Auditoría de pruebas Android — 2026-12-17\n\nEvidencia inspeccionada en `alerta-ec`: `app/build.gradle.kts` (runner configurado en `defaultConfig`; bloque `dependencies` solo incluye `testImplementation(libs.bundles.test)` y `testRuntimeOnly(libs.junit.platform)`); `gradle/libs.versions.toml` (sin alias de AndroidX Test, Compose UI Test o UIAutomator); `.github/workflows/alerta-ec-ci.yml` (ejecuta `:app:testBasicDebugUnitTest`, `:app:compileBasicReleaseKotlin` y `:app:assembleBasicDebug`, sin tarea `connected...AndroidTest`); no existe `app/src/androidTest` en el árbol consultado.\n\nConclusión: el runner es configuración, no evidencia de que haya tests instrumentados. Las pruebas JVM actuales no prueban DPAD, foco Compose, clics reales, navegación del mando ni flujos en Android TV. La ausencia de Espresso no es el problema principal porque la interfaz usa Compose; prioridad: Compose UI Test + AndroidX Test + UIAutomator. Espresso se añade solo si existen pantallas View que realmente lo necesiten.\n\nNo se agregaron dependencias en esta auditoría: primero hay que comprobar la matriz de versiones del proyecto (AGP 9.4.0, Kotlin 2.4.20, Compose BOM 2026.09.00) y resolver compatibilidad con el plugin de convenciones. No introducir versiones supuestas ni actualizar AGP/Compose como efecto colateral.\n\n## 8. Próxima secuencia recomendada

**Tanda A — recuperar confianza en herramientas**
1. Reparar OPS-001/002: informe más reciente y Copy total.
2. Reparar OPS-003: Graphify update sin bandera inválida.
3. Verificar OPS-004 y cobertura real del índice JCodeMunch.
4. Hacer que el orquestador produzca un manifest único por ejecución y enlace inequívoco al informe actual.

**Tanda B — Android TV**
1. Reproducir TV-001 a TV-005.
2. Auditar semántica y foco Compose en cada bloque interactivo.
3. Añadir pruebas instrumentadas para DPAD/OK/Back y controles de tarjeta.
4. Corregir por tandas pequeñas y validar en TV real.

**Tanda C — GPS y meteorología**
1. Capturar coordenadas, precisión, antigüedad y provider del dispositivo.
2. Comparar coordenadas con estación P03 y estaciones candidatas.
3. Corregir etiquetas de lluvia observada vs pronóstico.
4. Implementar la ficha territorial con procedencia por campo.
5. Validar límites INEC/IGM y cobertura de barrio/sector/código postal.

**Tanda D — benchmark Amaru**
1. Actualizar recon clean-room con capturas y flujos públicos.
2. Comparar cada función con lo que ya existe en ALERTA EC.
3. Emitir recomendaciones priorizadas y estimación de coste/dependencias.
4. Solicitar aprobación solo para nuevas funciones, pagos y cambios de privacidad.

### Cambio inicial en rama de trabajo — 2026-12-17\n\n- `scripts/alerta_ec_autonomous.py`: retiradas las opciones Graphify `--no-viz` y `--code-only` tanto de actualización como de creación inicial. Se usa la sintaxis documentada en README (`graphify update .`).\n- Commit: `3292c113dc5234f8551e28ac755619b40f1e0239`.\n- **No validado en Termux:** no declarar OPS-003 resuelto hasta ejecutar el script y comprobar Graphify update/query, JCodeMunch y los validadores.\n\n## 9. Registro de decisiones

| Fecha | Decisión | Estado |
|---|---|---|
| 2026-12-17 | Mantener `alerta-ec` como línea base; abrir rama separada para esta documentación. | Aplicado en esta rama de documentación. |
| 2026-12-17 | Adoptar Amaru como referencia clean-room, no como fuente de código para clonar. | Acordado como criterio de trabajo. |
| 2026-12-17 | Mantener correcciones comprobadas separadas de propuestas sujetas a aprobación. | Acordado. |
| 2026-12-17 | Esta cartera será la fuente de verdad de pendientes y recomendaciones. | En adopción; falta integrar la rama. |

## 10. Evidencias consultadas

- Auditoría multiagente estática: `build/alerta-ec-multiagent/20261217-183955/`.
- Evidencia Automator Android TV: sesión del 2026-12-17, dispositivo `192.168.100.11:5555`.
- Árbol UIAutomator suministrado por el usuario: tarjeta de alertas, controles «Mover abajo» y «Cerrar alertas», texto meteorológico y temperatura.
- Diagnóstico GPS y archivos Kotlin suministrados por el usuario en esta conversación.
- Documentación pública de Amaru indicada en la sección 4.

**Este documento es una cartera inicial basada en la evidencia disponible. No representa una auditoría completa del código ni afirma que los cambios funcionales estén implementados.**


## Actualización de trabajo — 2026-12-17 (Amaru + primera corrección meteorológica)

### Benchmark Amaru ampliado
- Se amplió `docs/replica/recon-amaruapp.md` con revisión pública actualizada de mapa/capas, ficha de punto, niveles 0–100, reportes, seguimiento de zonas, rutas, apagones y asistente.
- Fuentes consultadas: `https://amaruapp.com/app`, `/info.php`, `/como-medimos`, ficha Google Play y artículo de Primicias.
- Diferencias clave detectadas: ALERTA EC ya dispone de `AlertaEcRainRisk`, capas GOES/INAMHI, selección de pluviómetros, reportes y reseñas en cliente; faltan validar integración real y UX. El riesgo actual no integra expresamente terreno/ríos/tormentas/marea y los reportes no aportan confianza/corroboración al índice. Rutas seguras y cortes no están verificados como funciones implementadas.
- No se va a copiar código, marca, textos, recursos ni endpoints privados de Amaru. No se añade Gemini API ni asistente de pago. Pagos/donaciones quedan sujetos a autorización expresa.

### Primera corrección funcional en revisión
- Hallazgo: en la cabecera de Ecuador se mostraba directamente `current.weatherText` (por ejemplo «Lluvia») junto a la medición EPMAPS, lo que podía hacer parecer que la palabra era una medición local. La estación a 1,4 km es una observación puntual, no una medición del domicilio.
- Cambio: nuevo helper `AlertaEcWeatherPresentation.currentConditionText`; en Ecuador antepone «Condición informada por el proveedor:» al texto meteorológico. Los demás países conservan el texto original.
- Pruebas JVM añadidas: Ecuador, otros países y texto vacío.
- Archivos: `app/src/main/kotlin/org/breezyweather/alertaec/AlertaEcWeatherPresentation.kt`, `app/src/main/kotlin/org/breezyweather/ui/main/adapters/main/holder/HeaderViewHolder.kt`, `app/src/test/kotlin/org/breezyweather/alertaec/AlertaEcWeatherPresentationTest.kt`.
- Commits de la rama de trabajo: `0185d3d72b752047ee9d6455e087120e296deff1`, `2ba71b367d4ba291990368db92f425842a2b9462`, `1551194d3358b477f266636298724a9a50cafd28`.
- Estado: código y prueba escritos en rama del PR; **pendiente de CI/compilación y validación en TV/celular**. No está resuelto hasta pasar esas pruebas.

### Siguiente tanda obligatoria
1. Ejecutar CI del PR y corregir cualquier fallo hasta obtener verde; no crear builds/release manuales.
2. Revisar el flujo de tarjeta meteorológica completo: condición del proveedor, medición EPMAPS, pronóstico minutely/hourly, INAMHI, score y explicaciones. Agregar tests para cero, dato ausente, dato vencido y lluvia prevista sin observación actual.
3. Reproducir y corregir DPAD/OK/Back en botones de mapa, comunidad, reportes, evidencias, apoyo, mover abajo y cerrar tarjeta.
4. Auditar el índice `AlertaEcRainRisk`: pesos, doble conteo, calidad/antigüedad y confianza de reportes. No agregar terreno/ríos hasta identificar fuentes y cobertura verificables.
5. Auditar los reportes comunitarios y RLS antes de adjuntos multimedia o confirmaciones.
6. Mantener pagos, rutas, apagones y cualquier IA de pago como propuestas; no integrar sin aprobación.



## 11. Continuidad operativa y entorno de compilación — actualización 2026-12-17

### Regla obligatoria de entorno
- Android SDK, Gradle, pruebas JVM Android y compilaciones APK se ejecutan en GitHub Actions.
- Termux no debe ejecutar `./gradlew`, tareas `:app:test...`, `:app:compile...`, `:app:assemble...` ni `:app:connected...` en el flujo normal.
- No pedir instalar Android SDK en Samsung para resolver `SDK location not found` producido por ejecutar Gradle en Termux.
- Termux se reserva para Fish, Git, Graphify, JCodeMunch, validación estática ligera, ADB, logs y operaciones de instalación/dispositivo.
- Evidencia del incidente: 2026-12-17, `:app:testBasicDebugUnitTest` lanzado en Termux falló por ausencia de SDK local. Clasificación: entorno incorrecto; no demuestra fallo de código ni necesidad de SDK en el teléfono.
- Regla añadida al inicio de `docs/CONTINUAR_AQUI.md`, commit `3b93b7f3dc0f178960e23fcd1ab402ac296525ef`.

### Estado de continuidad
- Rama activa: `work/continuidad-y-graphify-20261217`.
- Sincronización local confirmada: `HEAD == origin/work/continuidad-y-graphify-20261217`, sin commits ahead/behind.
- Carpeta local no rastreada preservada: `instaladores/alertaec-samsung.apk`, `instaladores/alertaec-tv.apk`. No borrar ni añadir automáticamente.
- PR #12 abierto; CI disparado para commit `3b93b7f3dc0f178960e23fcd1ab402ac296525ef`. Runs observados en curso: Android Release Automator #46 (run 50139476713) y Verificación continua #307 (run 50139476665). No marcar PASS hasta conclusión terminal.

### Hallazgos meteorológicos que deben resolverse
- `QuitoRainGauges.WINDOW_HOURS = 2`; los métodos/campos `lastHour`, `lastHourMm` y `measuredLastHourMm` inducen a error aunque la consulta devuelve acumulación de dos horas. Renombrar semánticamente y actualizar todos los usos/pruebas/UI.
- `RainNowViewHolder.forecastInputs` filtra horas desde `now - 1 h` hasta `now + 3 h`, aunque el texto/documentación dice próximas tres horas. Definir ventana futura sin incluir hora pasada, validar cómo el proveedor marca inicio/fin de cada bloque horario y probar bordes.
- Los reportes comunitarios se cuentan actualmente con `category != "Error de aplicación"`, es decir, casi cualquier categoría aporta riesgo. La consulta usa un bounding box de ±0.5° (~55 km), no radio real. Debe sustituirse por clasificación explícita de categorías de lluvia/inundación/deslizamiento, coordenadas obligatorias y filtro geodésico con radio configurable; reportes de otras categorías no suman.
- La consulta de EPMAPS está basada en formulario web/CSRF no documentado. Tratar como integración frágil, con timeout/cache/fallback y sin presentarla como API contractual.
- No cambiar umbrales ni pesos hasta corregir períodos, duplicidad entre pronósticos y validación espacial/temporal de observaciones.

### Fuentes oficiales verificadas en web
- MSP publica enlace GEOSALUD como base de establecimientos de salud con frecuencia mensual: https://www.salud.gob.ec/informacion-georreferenciada/ .
- IEDG publica capas de ubicación de establecimientos de salud (fuente MSP, 2026) y establecimientos educativos (fuente Ministerio de Educación, Deporte y Cultura, 2026): https://www.iedg.gob.ec/servicios/descargas/ .
- GeoServer INAMHI está disponible anónimamente y anuncia servicios WMS/WMTS/WFS/WCS; catálogo observado de aproximadamente 300 capas, sujeto a cambios: https://geoservicios.inamhi.gob.ec/geoserver/ .
- Nominatim público OSMF limita el uso agregado a máximo 1 req/s, exige User-Agent/Referer identificable, atribución, caché y posibilidad de cambiar proveedor: https://operations.osmfoundation.org/policies/nominatim/ .
- Open-Meteo Elevation usa Copernicus DEM GLO-90 (90 m), hasta 100 coordenadas por consulta; licencia de datos libre no equivale a API ilimitada/gratuita para cualquier uso comercial: https://open-meteo.com/en/docs/elevation-api .
- INEC RAS ofrece establecimientos públicos y privados con desagregación nacional/provincial/cantonal/parroquial y publicación anual: https://www.datosabiertos.gob.ec/dataset/recursos-y-actividades-de-salud-inec .
- IGM publica documentación de geoservicios WMS/WFS; elegir capas por metadatos, escala y fecha: https://www.geoportaligm.gob.ec/ .

### Cartera territorial priorizada
- GEO-006 P0: inventario reproducible de datasets oficiales IEDG/IGM/MSP/MinEduc/INEC con URL real, hash, metadatos, CRS, licencia y fecha.
- GEO-007 P1: modelo territorial con procedencia/confianza por campo y separación parroquia civil/eclesiástica.
- GEO-008 P1: polígonos oficiales y resolución point-in-polygon para provincia/cantón/parroquia.
- GEO-009 P1: código postal oficial; no inferir con Nominatim ni hacer scraping no autorizado.
- GEO-010 P1: altitud aproximada Copernicus GLO-90, con resolución y datum declarados.
- POI-001 P1: establecimientos MSP/GeoSalud, unicódigo y nivel de atención.
- POI-002 P1: establecimientos educativos IEDG/Ministerio, AMIE cuando el dataset lo incluya.
- POI-003 P1: bomberos, SNGR, refugios y atención de emergencia por fuentes oficiales GAD/institución.
- MAP-001 P1: Overpass/OSM como complemento, caché, atribución y límites.
- ROUTE-001 P2: OSRM propio/proveedor; no llamar “ruta segura” hasta cruzar riesgos por segmento.


## 12. Ejecución real y nuevos hallazgos — sesión 2026-12-17

### Cambios de código realizados (pendientes de CI)
- `AlertaEcRainRisk.Inputs.measuredLastTwoHoursMm` sustituye el nombre ambiguo `measuredLastHourMm`.
- `QuitoRainGauges.Reading.accumulatedTwoHoursMm` y `QuitoRainGauges.lastTwoHours()` sustituyen nombres que afirmaban una hora cuando el formulario consulta dos.
- `RainNowViewHolder` y `HeaderViewHolder` actualizados para presentar el periodo de 2 horas.
- Validación de `rainingWithinMinutes` solo entre 0 y 60.
- Pruebas actualizadas para el nuevo campo y periodo real.
- Ventana horaria de pronóstico ajustada para no sumar timestamps anteriores a `now`; falta validar si el proveedor fecha cada bucket por inicio o fin y cómo representa acumulación. No considerar calibrado hasta resolver WX-007.
- Commits de código: 764d046, 0c44c07, 6c07de9, 17262e8, 7bca920.
- Estado CI observado para 7bca920: Verificación continua #310 (50140237371) y Android Release Automator #49 (50140237432), ambos IN_PROGRESS al momento de documentar. Consultar conclusión real antes de integrar.

### Nuevos problemas del sistema comunitario
- `RainNowViewHolder` cuenta todo reporte cuyo category no sea “Error de aplicación”. Esto significa que categorías no meteorológicas pueden aumentar el índice de lluvia.
- `AlertaEcCommunity.recentReports()` usa un rectángulo de ±0.5 grados (aprox. 55 km) y máximo 30 resultados, no un radio geodésico. Coordenadas opcionales también requieren validación.
- WX-008: crear clasificador explícito de categorías relacionadas con lluvia, inundación/anegamiento, crecida de río y deslizamiento; categorías no relacionadas no suman riesgo.
- WX-009: usar bounding box como pre-filtro eficiente y después distancia geodésica real configurable; ordenar por distancia y antigüedad.
- WX-010: reportes sin coordenadas válidas no suman riesgo local. Mostrar reportes regionales por separado, si se decide, sin incorporarlos al índice del punto.

### Investigación AMARU y diseño de producto
- Sitio y mapa público muestran capas NASA, alertas, calles con agua, radar/rayos, reportes, ciudades, centrales y ríos; también flujo de reporte en mapa con foto/gravedad y explicación del índice: https://amaruapp.com/app .
- Sitio describe mapa de impacto, ríos vigilados, seguimiento de ubicaciones, avisos por zona, alertas de ruta y asistente: https://amaruapp.com/ .
- Google Play describe mapa de riesgo, pronóstico horario, ubicaciones seguidas, notificaciones y reportes fotográficos: https://play.google.com/store/apps/details?id=ec.bonsai.amaru .
- Fuentes mencionadas públicamente por reportajes: Google Flood Forecasting, RainViewer, Open-Meteo, OpenStreetMap y CARTO. No asumir endpoints o convenios privados de Amaru; implementar conectores propios con licencias y pruebas.
- MAP-002: estudiar conceptos y flujos de usuario, no copiar código, marca, textos ni recursos propietarios.

### Parroquia eclesiástica y código postal
- Conferencia Episcopal Ecuatoriana enumera jurisdicciones eclesiásticas: https://www.conferenciaepiscopal.ec/ .
- Arquidiócesis de Quito mantiene directorio de parroquias y vicarías: https://arquidiocesisdequito.com.ec/parroquias.html .
- Diócesis de Santo Domingo mantiene parroquias por zonas pastorales con dirección/teléfono: https://diocesisdestodgo.org/parroquias-2/ .
- GEO-011: no se identificó API nacional unificada de parroquias eclesiásticas; construir catálogo verificable por diócesis y mantenerlo separado de parroquia civil.
- Portal oficial de código postal explica consulta con provincia, cantón, calle principal/localidad e intersección: https://www.codigopostal.gob.ec/html/ayuda.html . No se verificó API pública documentada; GEO-009 sigue pendiente de endpoint oficial o integración asistida.

### Próxima prioridad de ingeniería
1. Cerrar CI y revisar logs; corregir únicamente fallos reales.
2. Corregir filtro de reportes comunitarios y radio geodésico.
3. Validar ventanas de forecast por semántica del proveedor.
4. Inventariar GetCapabilities de INAMHI y descargar metadatos de capas relevantes.
5. Construir primer adaptador de elevación con caché y condiciones de uso.
6. Procesar datasets oficiales IEDG de salud/educación y límites administrativos, con CRS, hash, licencia y fecha.
7. Probar en Samsung y TV mediante APK de Actions.


## 13. Incidente de compilación reproducible y prevención — 2026-12-17

**ID:** CI-2026-12-17-02  
**Prioridad:** P0 para la rama candidata (bloqueaba toda compilación).  
**Estado:** CORREGIDO EN CÓDIGO; CI posterior pendiente.

### Causa raíz demostrada
Los workflows Verificación continua #311 (run 50140448278) y Android Release Automator #50 (run 50140448548) fallaron en el mismo paso `:app:compileBasicDebugKotlin`.
Logs exactos:
- `WeatherUpdateJob.kt:344`: unresolved reference `QuitoRainGauges.lastHour`.
- `HeaderViewHolder.kt:203`: unresolved reference `lastHourMm` en `QuitoRainGauges.Reading`.
- `Cannot infer type parameter R` en WeatherUpdateJob fue error derivado de la llamada no resuelta.
Las etapas previas de checkout, Java 21, Gradle, siete perfiles de auditoría, validación documental y preparación de recursos finalizaron correctamente. No fue un problema de SDK ni de infraestructura.

### Correcciones
- WeatherUpdateJob llama ahora a `lastTwoHours`.
- HeaderViewHolder usa ahora `accumulatedTwoHoursMm`.
- `scripts/validate_alerta_ec.py` recorre `app/src/main/**/*.kt` y bloquea referencias antiguas: `QuitoRainGauges.lastHour(`, `.lastHourMm`, `measuredLastHourMm`.
- Como este validador corre antes de Gradle en el workflow continuo, un error equivalente debe detectarse temprano antes de consumir minutos de compilación.
- Commits: `c0a83ed`, `6efc058`, `b1b0092`.

### Causa de proceso
El refactor se hizo por etapas en archivos distintos y no se realizó búsqueda global de usos después de cambiar el contrato. Los siete perfiles deterministas del script revisan estructura y alcance, no realizan análisis semántico exhaustivo ni garantizan encontrar referencias obsoletas. Graphify/JCodeMunch tampoco sustituyen una búsqueda global y compilación.

### Acción preventiva obligatoria
- Para renombrar/eliminar API: buscar definición y todos los call sites en el árbol completo, actualizar todos en un mismo cambio lógico, añadir prueba/guard de regresión, revisar diff y ejecutar validador estático.
- No iniciar dos workflows equivalentes como sustituto de una puerta previa; ambos consumen el mismo error de compilación. Mantener CI principal y Automator, pero reconocer que comparten el mismo gate Kotlin.
- Leer logs de cada fallo antes de reintentar. No repetir fallos deterministas sin corregir código.
- Diferenciar explícitamente siete perfiles versionados de nueve agentes declarados por el usuario. El repositorio inspeccionado tiene siete archivos `.claude/agents` y el orquestador declara siete roles. No afirmar que se ejecutaron nueve hasta integrar/verificar las dos definiciones faltantes.

### Criterio de cierre
CI posterior al commit correctivo debe pasar el validador, compilar Kotlin, ejecutar pruebas JVM y compilar Release. Solo entonces se cierra la falla de compilación. Las pruebas en dispositivos y el APK no se consideran hechos hasta que existan evidencias independientes.


### Seguimiento de corrección
- Corregidas las dos referencias detectadas en logs: `WeatherUpdateJob.lastHour()` y `HeaderViewHolder.lastHourMm`.
- Se añadió un guard global de API antigua a `scripts/validate_alerta_ec.py`, que recorre todo el Kotlin de producción y se ejecuta antes de Gradle.
- También se corrigió el texto de 0.0 mm para que muestre el mismo período de dos horas.
- Runs nuevos para el último commit de código `71e4a3e7e630afd01b63a387423025293ca87586`: verificación `50141676428` y Automator `50141676466`, ambos en curso al registrar esta nota. No cerrar incidente hasta obtener PASS en ambos.
- Configuración comprobada: siete perfiles deterministas en el repositorio, no nueve agentes LLM. La coordinación multiagente fue aclarada para no exagerar lo que realmente ejecuta el script.


## 14. Evitar ejecuciones duplicadas de CI/Automator — 2026-12-17

**ID:** CI-2026-12-17-03  
**Prioridad:** P1 (consumo de recursos, demora y diagnóstico confuso).  
**Estado:** mitigación configurada; confirmar en los siguientes runs.

### Evidencia
La API de GitHub Actions mostró múltiples ejecuciones de ambos workflows en commits consecutivos de PR #12, con varios jobs Gradle en progreso simultáneo. La sucesión de commits para actualizar varios archivos de documentación activó una pareja nueva de workflows por cada commit.

### Causa raíz
Los workflows `.github/workflows/alerta-ec-ci.yml` y `.github/workflows/android-automator.yml` no tenían `concurrency`; GitHub permitió que las ejecuciones antiguas siguieran activas al llegar commits posteriores.

### Corrección
Ambos workflows ahora usan un grupo por workflow + número de PR (o ref) y `cancel-in-progress: true`. CI y Automator mantienen grupos separados para que cada flujo complete su función, pero las ejecuciones obsoletas del mismo flujo/ref se cancelan al llegar una nueva.

### Límites y estado
Las ejecuciones iniciadas antes de introducir `concurrency` no reciben la política retroactivamente. Al registrar este incidente, la verificación continua `50141676428` había terminado SUCCESS en el commit `71e4a3e`; la pareja más reciente con concurrencia `50143222563` y `50143222677` seguía IN_PROGRESS. No declarar el Automator cerrado hasta PASS de compilación firmada y smoke tests.

### Regla permanente
- Preparar cambios relacionados y guardar los documentos en una sola operación lógica/commit.
- No disparar workflows repetidos para cada archivo de una misma tarea.
- Revisar la lista de ejecuciones y los logs antes de reintentar.
- Solo la ejecución más reciente del mismo workflow/PR debe considerarse candidata para validación final.


---

# ESTADO VERIFICADO — 17-12-2026 16:27 (Ecuador)

## GitHub Actions: VERDE
- HEAD de la rama de continuidad: `d82b666650a2bbc411f21309984a18a1174f48b0`.
- Verificación continua: run `50148497285`, job `verify`, SUCCESS. Incluye pruebas JVM, compilación Kotlin Release y APK Debug de prueba.
- Android Release Automator: run `50148497360`, job `Build + Native ADB/UIAutomator smoke tests`, SUCCESS. Compiló APK Release, verificó firma v2 y ejecutó smoke test con emulador y UIAutomator: PASS.
- Artefactos no expirados: `alerta-ec-signed-apk-50148497360` y `alerta-ec-android-automator-50148497360`. Son artefactos de Actions, no una publicación GitHub Release.
- La última Release pública consultada es `v0.1.31` (11-12-2026); el Gradle de esta rama declara `0.1.37`. No afirmar que v0.1.37 está publicada.

## Ramas y PR: NO están limpias ni unificadas
- GitHub devuelve 22 ramas. Existe una rama estable/base `alerta-ec`, una rama activa de validación/trabajo `work/continuidad-y-graphify-20261217`, ramas antiguas `validation/*`, `pruebas/*`, `wip/*`, `feature/*`, y una rama legacy `release/v0.1.15`.
- La rama `release/v0.1.15` está 212 commits detrás de `alerta-ec`; no debe usarse para publicar.
- PR #12 sigue OPEN y DRAFT, de `work/continuidad-y-graphify-20261217` hacia `alerta-ec`. Los cambios verdes todavía no están integrados en la rama estable.
- PR #4 también sigue OPEN, de `alerta-ec-control-satelite` hacia `alerta-ec`.
- Ninguna rama aparece protegida en el inventario consultado. No borrar ramas ni fusionar PR sin revisión/permiso.

## Política objetivo propuesta (pendiente de aprobación)
- `alerta-ec`: única rama estable/producción.
- `testing`: única rama permanente de integración y pruebas, donde se agrupan mejoras antes del PR hacia `alerta-ec`.
- Releases: usar tags `vMAJOR.MINOR.PATCH` y GitHub Releases generadas desde commits aprobados. No usar `release/v0.1.15` como rama activa; archivarla/eliminarla solo después de comprobar referencias y autorización.
- Mantener como máximo una rama temporal de trabajo por tanda; integrar en `testing` y cerrar las ramas temporales tras validar.
- Antes de cualquier limpieza: inventariar PR, commits exclusivos y archivos únicos de cada rama; preservar respaldos y no borrar automáticamente.

## Mejoras verificadas en el código de esta rama (no confundir CI verde con validación física)
- Índice de riesgo de lluvia 0–100 ya existe: probabilidad, pronóstico a 3 h, lluvia EPMAPS a 2 h, INAMHI WRF a 3 h y reportes comunitarios. Tiene pruebas unitarias; falta calibración/frescura/doble conteo y validación meteorológica real.
- Corrección de presentación: la condición del proveedor en Ecuador se rotula como informada por el proveedor y no como medición del pluviómetro; nueva prueba JVM. Falta contrastar en sectores reales.
- Tarjeta de donativos de ALERTA EC se hizo más visible después de pronóstico/alertas, con aportes voluntarios y acceso a medios existentes; se adelantó también en Acerca de. No atribuir colaboración a Amaru.
- Perfiles: nueve definiciones Claude, nueve TOML Codex y nueve roles en el orquestador.
- Código territorial que ya existía: Nominatim reverse con límites/caché, consulta oficial de código postal por WFS y elevación Open-Meteo. No significa que salud, educación o parroquia eclesiástica estén integradas.
- Investigación territorial documenta IEDG, MSP/GeoSalud, Ministerio de Educación, IGM, OSM/Nominatim, MapLibre, OSRM y Open-Meteo Elevation. Los datasets/servicios de salud y educación y las parroquias eclesiásticas siguen pendientes de validar e integrar.

## Siguiente tanda priorizada
1. P0: validar en Samsung la diferencia entre condición del proveedor, lluvia medida y pronóstico; revisar el riesgo para evitar pesos/doble conteo y datos vencidos.
2. P1: arreglar Android TV (Omitir introducción, foco D-pad, mapa, reportes, reseñas, adjuntos, aportes, mover abajo y cerrar alertas) con prueba física en TV y TV Box.
3. P1: cerrar la ficha territorial: límites oficiales INEC/IGM, código postal oficial, elevación, coordenadas y precisión; luego integrar establecimientos de salud MSP y educativos del Ministerio desde datasets oficiales con fecha/licencia.
4. P1: buscar fuente verificable para parroquia eclesiástica; no inferirla de parroquia civil ni de Nominatim.
5. P1: auditoría Supabase/RLS, reportes, denuncias, moderación, privacidad de fotos y EXIF.
6. P2: MapLibre, capas de lluvia/satélite/rayos, leyenda, selección de punto y rutas OSRM con advertencia de que ruta no equivale a ruta segura.
7. P2: medición de rendimiento y consumo en Samsung, Android TV y TV Box; no afirmar optimizaciones sin mediciones comparables.

**Regla de evidencia:** PASS de CI/Emulador no equivale a PASS en Samsung/TV. No publicar ni instalar una versión nueva solo porque Actions esté verde.

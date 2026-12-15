# ALERTA EC — referencia controlada Fase 8.2

Fecha de ejecución: 2026-12-14. Esta referencia corresponde a la versión instalada `0.1.31`, `versionCode 133`; no es una comparación entre compilaciones.

## Smart TV ARMv7

Serial: `192.168.100.11:5555`  
Modelo: `SWTV-20SA`  
Android: 11 / API 30  
ABI: `armeabi-v7a`  
Pantalla: 1920×1080 a 60 Hz  
Actividad: `MainActivity` en primer plano durante las 9 repeticiones.

Mediciones ADB del laboratorio:

- `adb shell true`, 10 ejecuciones: 63.13–97.68 ms; mediana 89.90 ms; media 83.46 ms.
- `input keyevent KEYCODE_DPAD_DOWN`, 10 ejecuciones: 1079.85–1185.79 ms; mediana 1123.49 ms; media 1126.86 ms.
- Una llamada agrupada con 10 códigos `KEYCODE_DPAD_DOWN`: 1161.26 ms, retorno 0.
- La llamada agrupada no usó `--longpress`; se trata como prueba del parser de múltiples keycodes, no como sustituto de validar semántica UI individual.

Navegación, 3 repeticiones de cada escenario con 10 eventos y 250 ms entre eventos:

| Escenario | Repeticiones | Completados | Duración aproximada | Foco antes/después |
|---|---:|---:|---:|---|
| DOWN | 3 | 10/10 cada una | 13.5–14.0 s | `true/true` |
| UP | 3 | 10/10 cada una | 13.8–14.8 s | `true/true` |
| Alternado | 3 | 10/10 cada una | 14.6–15.3 s | `true/true` |

Reposo:

- 30 s: PSS 198060→198124 KB; frames 65→1931.
- 60 s: PSS 198100→197912 KB; frames 65→3736.

La pantalla siguió renderizando aproximadamente 60–62 frames/s durante reposo. Esto demuestra renderizado continuo o actividad de superficie, pero no demuestra por sí solo una fuga de memoria. El PSS no mostró crecimiento sostenido en esta muestra.

## Samsung ARM64

Serial inicial: `192.168.100.166:5555`  
Modelo: `SM-G990U2`  
Android: 16 / API 36  
ABI: `arm64-v8a`  
Pantalla: 1080×2340; modos 60/120 Hz; modo observado 60 Hz.

El Samsung inició la ronda en `TermuxActivity`. El intento controlado de abrir `MainActivity` terminó con pérdida de la conexión TCP ADB y posteriormente `connection refused`. Por ello todas las mediciones funcionales del Samsung quedan `BLOQUEADAS`, no fallidas.

## GPU y memoria gráfica

La medición aportada para el Smart TV fue: GPU total 38,933,404 bytes, RenderTarget 28.77 MiB/16 entradas, Image Texture 4.10 MiB/49 entradas, Scratch Texture 4 MiB y pipeline Skia OpenGL. Estos datos no prueban una fuga. Deben compararse en futuras rondas con la misma pantalla, estado de foco, temperatura y contador `gfxinfo` reiniciado.

## Archivos de evidencia

Los datos completos están en:

`build/alerta-ec-controlled-lab-phase8-2-rerun/192.168.100.11_5555/`

Incluyen `device.json`, `lab-summary.json`, capturas PNG, PSS antes/después, `gfxinfo` por escenario y logs filtrados de ANR/excepciones/foco. El primer intento, que reveló la decodificación no UTF-8 de `logcat`, está en `build/alerta-ec-controlled-lab-phase8-2/`.

## Interpretación

La causa comprobada de los timeouts anteriores es la suma de aproximadamente 1.1 s por proceso `adb shell input keyevent`, más el intervalo configurado; 100 eventos no caben en 90 s. No se ha demostrado que ese tiempo sea latencia interna de ALERTA EC: incluye transporte ADB, creación del proceso remoto y retorno del comando.

El cuello de botella adicional observado es el renderizado continuo durante reposo. Antes de modificar Kotlin se debe repetir el reposo con trazas de animación/foco y revisar especialmente animadores de entrada, iconos meteorológicos, gráficos y cualquier `postInvalidateOnAnimation`. La selección de foco permaneció en la actividad, pero el script no puede demostrar por sí solo qué View concreta estaba enfocada.

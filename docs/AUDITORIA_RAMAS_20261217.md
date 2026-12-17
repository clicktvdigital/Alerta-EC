# Auditoría y consolidación de ramas ALERTA EC

**Fecha:** 2026-12-17 (Ecuador)  
**Objetivo:** conservar únicamente `testing` y `alerta-ec`, rescatar cambios útiles y retirar ramas históricas sin perder funciones.

## Política final

- `testing`: única rama de trabajo, integración, agentes, skills, documentación y pruebas.
- `alerta-ec`: única rama estable para promociones aprobadas y Releases.
- Versiones históricas: tags y GitHub Releases, nunca ramas permanentes.
- No crear ramas por tarea, agente, skill, dispositivo, versión o workflow.

## Consolidación ejecutada

- PR #12 fue integrado en `testing` mediante merge commit `6b65758ee945e4512634e7c1e2bf0089f2e55885`.
- El PR incorporó 52 commits y 31 archivos del trabajo de continuidad, meteorología, Amaru, NOAA, automatización OTA, pruebas y perfiles.
- El PR #12 estaba validado en su HEAD original por CI y Android Release Automator: ambos SUCCESS. Ese APK era 0.1.37/code 139; no es OTA 0.1.38/140.
- Se recuperó la skill `.agents/skills/alerta-ec-cloud-audit/SKILL.md` y la integración de GitHub Copilot cloud desde `setup/cloud-agentic-audit`.
- Se alineó el conjunto cloud con los nueve perfiles actuales: se añadieron los perfiles de datos territoriales y rendimiento/confiabilidad y se actualizó el coordinador y la skill. Los nueve perfiles Claude y los nueve TOML Codex ya estaban en `testing`.
- Se actualizaron `AGENTS.md` y `COORDINACION_MULTIAGENTE.md` para fijar la política de dos ramas y nueve perfiles.

## Inventario de ramas observado (23 ramas)

| Rama | Evidencia encontrada | Decisión |
|---|---|---|
| `alerta-ec` | Rama estable; contiene la base anterior a la integración de testing. | **CONSERVAR** |
| `testing` | Rama de integración; recibió PR #12 y la consolidación de nueve agentes. | **CONSERVAR** |
| `work/continuidad-y-graphify-20261217` | 52 commits/31 archivos; PR #12 integrado en testing. | RETIRAR tras verificar CI del nuevo HEAD |
| `feature/ota-automatico-integrado` | PR #11 integrado en alerta-ec; 25 commits del PR y cambios OTA ya incluidos en estable. La divergencia de commits se explica por merge/squash y evolución posterior. | RETIRAR tras comprobar equivalencia de archivos |
| `alerta-ec-control-satelite` | Un commit NOAA; cambio ya incluido por PR #4 en el trabajo consolidado y en PR #12. La versión actual de `NoaaSatellitePlayer.kt` contiene mejoras posteriores. | RETIRAR; no sobrescribir la versión actual |
| `alerta-ec-sonido-temperatura` | Un commit con IDs de canal v2; el código de testing usa perfiles versionados v6 y sonidos por fenómeno. | RETIRAR; v2 está superado y no debe reintroducirse |
| `diag/intro-retorno` | Último commit añade trazas `AlertaEcDiag` y se identifica expresamente como NO fusionar; la corrección histórica está en la línea estable. | RETIRAR; no integrar trazas temporales |
| `docs/continuidad-flujo` | Documento antiguo con instrucciones de rama y entorno superadas. | RETIRAR |
| `docs/plan-maestro-continuidad-20261217` | Plan maestro y punto de continuidad integrados en PR #12. | RETIRAR |
| `setup/cloud-agentic-audit` | Nueve archivos exclusivos: skill cloud y siete agentes Copilot. Se recuperaron y alinearon a nueve perfiles en testing. | RETIRAR tras verificar los nueve archivos recuperados |
| `limpieza-publica` | README alternativo que presenta como planificadas funciones ya existentes. | RETIRAR; no sustituir README actual |
| `limpieza-publica-ci` | Variante del mismo README alternativo. | RETIRAR |
| `claude/clima-launcher-por-defecto` | Sin commits exclusivos frente a testing (solo está detrás). | RETIRAR |
| `claude/lucid-galileo-kaf294` | Sin commits exclusivos frente a testing (solo está detrás). | RETIRAR |
| `feat/weather-tts-multidevice` | Sin commits exclusivos frente a testing (solo está detrás). | RETIRAR |
| `pruebas/auditoria-integral-2026` | Sin commits exclusivos frente a testing; su integración anterior está en el historial estable. | RETIRAR |
| `release/v0.1.15` | Rama histórica de release; la versión debe conservarse por tag/Release. | RETIRAR |
| `respaldo/breezy-wip-20261119` | Sin commits exclusivos frente a testing (solo está detrás); respaldo antiguo. | RETIRAR |
| `test/alerta-ec-tv-panoramico` | Sin commits exclusivos frente a testing (solo está detrás). | RETIRAR |
| `tv-control-remoto` | Sin commits exclusivos frente a testing (solo está detrás). | RETIRAR |
| `validation/phase-10-4` | Sin commits exclusivos frente a testing; la auditoría se integró anteriormente. | RETIRAR |
| `wip/v0115-foco` | Sin commits exclusivos frente a testing (solo está detrás). | RETIRAR |
| `wip/v0116-intro` | Sin commits exclusivos frente a testing (solo está detrás). | RETIRAR |

## Pull Requests históricos

- PR #12: integrado en `testing`.
- PR #11 (OTA): merged en `alerta-ec`; no volver a aplicar sus commits sobre código actual.
- PR #4 (NOAA): merged en el trabajo consolidado; no volver a copiar una versión antigua del reproductor.
- PR #3 (auditoría integral): merged.
- PR #5 (sonido v2): cerrado sin merge; sustituido por perfiles v6.
- PR #6 (trazas de intro): cerrado sin merge; diagnóstico temporal explícitamente no apto para Release.
- PR #7 (continuidad antigua): cerrado sin merge; sustituido por documentos actuales.
- PR #8 (README alternativo): cerrado sin merge; no usar porque su matriz de funciones está desactualizada.
- PR #9 (siete agentes cloud): cerrado sin merge; se recuperó su skill y configuración Copilot, ampliándolas a nueve perfiles.
- PR #10 (Automator): cerrado como experimento; la implementación vigente ya está en workflows actuales.

## Reglas para eliminar

Antes de eliminar ramas remotas:
1. Confirmar que `testing` contiene todos los nueve archivos `.github/agents/`, la skill cloud, nueve perfiles Claude y nueve TOML Codex.
2. Confirmar CI y Automator SUCCESS en el HEAD actual de `testing`, no solo en el HEAD anterior al merge del PR #12.
3. Confirmar que el diff de cada rama que se retira no revela cambios únicos no rescatados.
4. Eliminar únicamente las 21 ramas marcadas RETIRAR. Mantener `testing` y `alerta-ec`.
5. No borrar tags ni GitHub Releases.

**Limitación de ejecución:** la integración GitHub disponible en esta sesión permite leer, crear y actualizar refs/archivos/PRs, pero no expone una operación para borrar refs de ramas. La eliminación remota debe ejecutarse desde Termux/Fish con `git push origin --delete`; no se debe afirmar que las ramas ya están borradas hasta comprobar el resultado en GitHub.

## Próxima acción

Esperar CI/Automator del HEAD final de `testing`. Después ejecutar la limpieza remota de las 21 ramas indicadas, comprobar que solo queden `testing` y `alerta-ec`, y registrar fecha/hora y resultado. La promoción a `alerta-ec` y la OTA 0.1.38/code 140 son tareas posteriores, separadas de esta limpieza.


## Verificación adicional de agentes y skills — 17-12-2026

- Perfiles Claude: 9 definiciones.
- Perfiles Codex: 9 definiciones TOML.
- Perfiles GitHub Copilot: 9 especialistas más el coordinador.
- Skills del repositorio: 46 directorios y 46 archivos `SKILL.md`; no se detectaron directorios sin su archivo principal.
- Se revisaron las referencias de skills declaradas por los nueve perfiles Claude: todas las skills referenciadas existen (0 faltantes).
- Esto confirma integridad de archivos y referencias, no que cada skill haya ejecutado todos sus procedimientos. Los skills se activan por especialidad y alcance; los nueve perfiles deterministas deben reportar qué cargaron y qué validaron.
- Los workflows CI y Automator se actualizaron para ejecutarse tanto en `testing` como en `alerta-ec`. Antes solo escuchaban la rama estable, lo que habría dejado sin validación automática los cambios de testing.

### Validación del HEAD consolidado

- HEAD de `testing`: `f7ea36e4ef2a9f17f709b93f29cfdb0ae60ca188`.
- Verificación continua: run `50168924383` (pendiente/en cola al registrar).
- Android Release Automator: run `50168924463` (en ejecución al registrar).
- Se generó una ejecución anterior de CI para el commit intermedio `5ce5d3494cb7e0ba7a390bf24bfcf58824f6a262`, run `50168913905`; no usarla como validación final porque el HEAD avanzó.
- Esperar ambos workflows del SHA `f7ea36e4...` y revisar todos los jobs y artefactos antes de borrar ramas.

### Limpieza remota pendiente

La auditoría ya clasificó 21 ramas para retiro, pero ninguna se ha borrado. La conexión GitHub usada en esta sesión no ofrece una acción de eliminación de refs. Tras aprobar CI/Automator, ejecutar la lista segura desde Termux/Fish y comprobar que el repositorio conserve exactamente `testing` y `alerta-ec`.


## Corrección de auditoría comparativa contra testing — 2026-12-17 17:35 Ecuador

La comparación inicial no era suficiente para autorizar el borrado. Se compararon nuevamente las 21 ramas contra el HEAD actual de `testing`. Resultado:

### 8 ramas con commits exclusivos: NO BORRAR TODAVÍA

| Rama | Commits exclusivos | Archivos | Acción |
|---|---:|---:|---|
| `alerta-ec-control-satelite` | 1 | `NoaaSatellitePlayer.kt` | Comparar con la versión actual y rescatar solo mejoras útiles |
| `alerta-ec-sonido-temperatura` | 1 | Notifier + NotificationAppearance | Revisar el cambio contra perfiles de sonido v6; no descartar sin diff |
| `diag/intro-retorno` | 1 | MainActivity + ReturnIntro | Revisar; rama marcada NO fusionar por contener diagnóstico temporal |
| `docs/continuidad-flujo` | 1 | `ALERTA_EC_CONTINUIDAD.md` | Comparar y conservar información no obsoleta |
| `feature/ota-automatico-integrado` | 25 | 11 archivos OTA/worker/UI/workflow/docs | Auditar commits y diferencias; PR #11 merged en estable no prueba que todo esté en testing |
| `limpieza-publica` | 1 | README | Comparar contra README actual y rescatar solo contenido vigente |
| `limpieza-publica-ci` | 2 | README | Comparar contra README actual y rescatar solo contenido vigente |
| `setup/cloud-agentic-audit` | 9 | Skill cloud + 8 definiciones de agentes | Integrar/confirmar los nueve perfiles Copilot y skill antes de retirar |

### 13 ramas sin commits exclusivos: aptas para retiro

`claude/clima-launcher-por-defecto`, `claude/lucid-galileo-kaf294`, `docs/plan-maestro-continuidad-20261217`, `feat/weather-tts-multidevice`, `pruebas/auditoria-integral-2026`, `release/v0.1.15`, `respaldo/breezy-wip-20261119`, `test/alerta-ec-tv-panoramico`, `tv-control-remoto`, `validation/phase-10-4`, `wip/v0115-foco`, `wip/v0116-intro`, `work/continuidad-y-graphify-20261217`.

Para estas 13, GitHub Compare reportó `ahead_by=0` frente a `testing`; sus cambios alcanzables ya están en testing o son ancestros. Se pueden retirar una vez validado el script desde Termux.

### Protección añadida

El script `scripts/cleanup-obsolete-branches.fish` fue corregido en commit `875fcc6bc5d097f51183728f1aeb5a696ca9b6b5`: ahora contiene solo las 13 ramas sin commits exclusivos. Las 8 ramas con cambios únicos quedan excluidas del borrado. No ejecutar una copia antigua del script.

### Estado de respaldos locales comunicado por Termux

- Rama local actual: `testing`, sincronizada con `origin/testing` en `028b40ad2` antes del commit de corrección del script.
- `git rev-list --left-right --count origin/testing...testing`: `0 0`.
- Bundle completo creado dos veces (1.3 GB cada uno); mantener uno validado y no generar copias adicionales.
- Dos archivos tar de skills (8 MB cada uno) creados; el listado mostrado confirma al menos el repositorio Superpowers. Verificar explícitamente que Android Skills y Trail of Bits estén dentro del tar antes de borrar o mover la carpeta original.
- Stashes presentes: `stash@{0}` en testing, `stash@{1}` de pruebas/auditoria y `stash@{2}` histórico de alerta-ec. No hacer pop/drop hasta inspeccionar.
- La carpeta `tools/agent-skill-sources/` sigue sin seguimiento en Git. No eliminarla; el stash `-u` informó que ignoró rutas internas de repositorios anidados.

### CI

La validación CI `50169296569` y Automator `50169296639` terminaron SUCCESS para el HEAD `028b40ad2`. El commit `875fcc6` modifica únicamente el inventario del script de limpieza; esperar validación del HEAD nuevo antes de ejecutar la limpieza.


## Incidencia de Termux y regla permanente de operación — 2026-12-17 17:45 Ecuador

### Diagnóstico
- En Termux, `git status --short` mostró únicamente `?? tools/agent-skill-sources/`.
- `git diff --name-status` y `git diff --cached --name-status` no mostraron cambios rastreados.
- `git rev-list --left-right --count origin/testing...testing` devolvió `0 0`.
- Por tanto, el bloqueo de la limpieza era un falso positivo del chequeo Fish de estado, no una modificación rastreada ni un desajuste de rama.
- Se corrigió el script en el commit `a750d4dd208ee19dd6bdc0788fb97bf3fbfe4035`: ahora usa `git diff --quiet` y `git diff --cached --quiet` por separado, y conserva intactos los archivos no rastreados.

### Regla operativa permanente: nube primero
- El teléfono/Termux es únicamente terminal ligera de control, Git y ADB; no compilar APK, no instalar SDK/NDK/Gradle localmente ni descargar dependencias pesadas al almacenamiento del teléfono.
- Las compilaciones, pruebas, análisis, generación de APK/AAB y artefactos se ejecutan en GitHub Actions/infraestructura cloud con SDK disponible en la nube.
- En el dispositivo solo se mantienen herramientas esenciales y se usa ADB para instalar/verificar artefactos generados en la nube.
- Antes de pedir trabajo al usuario, revisar esta bitácora y el estado real del repositorio; no pedir que repita contexto ni reconstruir auditorías ya registradas.

### Regla de salida Termux
- Todo comando de diagnóstico/operación entregado al usuario debe venir como un bloque único Fish, completo y pegable, con salida visible y copia automática: `begin ... end 2>&1 | tee /dev/tty | termux-clipboard-set`.
- No enviar secuencias de líneas que requieran pegar una por una ni instrucciones ambiguas para “añadir al final”.
- La copia se ejecuta al finalizar el bloque; verificar que `termux-api` y `termux-clipboard-set` estén disponibles si el comando informa que no puede copiar.

### Estado tras la corrección
- Rama de trabajo: `testing`.
- Los cambios locales rastreados están limpios según las comprobaciones aportadas por Termux.
- `tools/agent-skill-sources/` permanece como contenido no rastreado y debe conservarse.
- Limpieza remota aún no ejecutada. Revalidar CI del commit `a750d4d`, actualizar Termux y correr simulación antes de autorizar borrado de las 13 ramas listadas en esta auditoría.


## Cierre de limpieza local y estado remoto — 2026-12-17 18:48:48 Ecuador

### Confirmado desde Termux/Fish

- Rama activa: `testing`.
- Ramas locales eliminadas correctamente: `main`, `pruebas/auditoria-integral-2026` y `respaldo/breezy-wip-20261119`.
- Ramas locales de trabajo restantes: `testing` y `alerta-ec`.
- La rama local `alerta-ec` apunta a `c0a04be3e` y aparece 380 commits detrás de `origin/alerta-ec`; no sincronizar, resetear ni promoverla sin auditar primero su divergencia.
- `testing` estaba sincronizada con `origin/testing` en `5bae95241` al momento del diagnóstico.
- No hay cambios rastreados modificados; permanece sin seguimiento `tools/agent-skill-sources/`. Mantenerla intacta hasta verificar sus tres fuentes de skills y su respaldo.
- Stashes conservados sin aplicar ni eliminar: `stash@{0}`, `stash@{1}`, `stash@{2}`.
- Bundles y archivos TAR de skills conservados; no borrar duplicados hasta verificar integridad y contenido completo.

### Estado de ramas remotas observado en GitHub

En la consulta posterior al borrado local, GitHub todavía mostraba estas ocho ramas remotas pendientes de decisión: `alerta-ec-control-satelite`, `alerta-ec-sonido-temperatura`, `diag/intro-retorno`, `docs/continuidad-flujo`, `feature/ota-automatico-integrado`, `limpieza-publica`, `limpieza-publica-ci` y `setup/cloud-agentic-audit`. Por tanto, no afirmar que la limpieza remota está terminada. La auditoría previa las clasificó con commits exclusivos y exige comprobar la integración real antes de eliminarlas.

### Validación CI del HEAD observado

- HEAD `5bae95241`: Verificación continua run `50184780965` terminó SUCCESS.
- Android Release Automator run `50184780971` seguía IN_PROGRESS al consultar; no declarar el conjunto verde hasta que termine y se inspeccionen jobs/artefactos.
- Esta validación no acredita por sí sola OTA `0.1.38 / code 140`, compatibilidad funcional de Android TV/TV Box ni pruebas en dispositivos físicos.

### Próximas acciones

1. Inspeccionar las diferencias de las ocho ramas remotas y consolidar selectivamente cada mejora útil en `testing`, sin sobrescribir implementaciones posteriores.
2. Ejecutar CI y Automator en el nuevo HEAD después de cada integración agrupada.
3. Retirar las ocho ramas remotas únicamente después de verificar que sus cambios útiles están presentes o que sus cambios fueron descartados con motivo documentado.
4. Auditar el contenido de los tres stashes y de los bundles/TAR antes de depurarlos.
5. Auditar la divergencia de `alerta-ec` (380 commits detrás localmente) antes de cualquier promoción.

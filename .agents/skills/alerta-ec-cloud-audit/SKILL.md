---
name: alerta-ec-cloud-audit
description: Ejecuta una auditoría multiagente de ALERTA EC en GitHub Copilot cloud, con siete especialistas, Graphify/JCodeMunch cuando estén disponibles, validación en GitHub Actions y PR revisable.
---

# ALERTA EC Cloud Audit

## Cuándo usar
Cuando se solicite auditar, mejorar, corregir, preparar una actualización o investigar una regresión de ALERTA EC desde GitHub Copilot cloud.

## Secuencia
1. Leer `AGENTS.md`, `COORDINACION_MULTIAGENTE.md` y `.agents/skills/alerta-ec-multiagent/SKILL.md`.
2. Confirmar rama actual y estado del repositorio. No descartar cambios.
3. Consultar `graphify-out/graph.json` y `graphify-out/GRAPH_REPORT.md` si existen. Ejecutar Graphify solo si el comando está disponible en el runner.
4. Consultar JCodeMunch solo si existe un servidor MCP o binario configurado. No instalarlo en Termux ni afirmar que se ejecutó si no está disponible.
5. Delegar en los siete custom agents de `.github/agents/`. Registrar ejecución real de cada uno.
6. Consolidar hallazgos P0-P3, evidencia y archivos afectados. No tratar hipótesis como defectos confirmados.
7. Preparar cambios pequeños, con un solo responsable por archivo. Mantener fase inicial de diagnóstico en solo lectura.
8. Ejecutar tests, validadores y GitHub Actions disponibles. Registrar comandos, salidas y artefactos.
9. Crear Pull Request hacia `alerta-ec`; no hacer merge ni publicar APK/OTA.
10. Entregar informe completo con agentes, skills, hallazgos, cambios, pruebas, bloqueos y enlace al PR.

## Reglas de seguridad
- Nunca instalar herramientas, Gradle o Android SDK en el teléfono.
- Nunca usar ADB desde cloud para afirmar acceso a dispositivos locales.
- Android Automator es respaldo físico: usarlo solo cuando exista ADB autorizado; de lo contrario marcar BLOCKED.
- No tocar package/applicationId, firma, keystore, secretos, versionCode/versionName ni canales de publicación sin autorización expresa.
- No publicar Release, tags ni OTA automáticamente.
- Nunca afirmar que Graphify, JCodeMunch, un agente o una prueba se ejecutó sin evidencia.
- El resultado siempre debe ser revisable por Pull Request.

---
name: replica-backend
description: Analiza e integra de forma segura fuentes, API, datos y servicios necesarios para capacidades inspiradas en aplicaciones de referencia.
---
# Replica Backend

1. Inventariar proveedores, endpoints, contratos, licencia, límites, cobertura, latencia, atribución y frescura.
2. No inferir APIs privadas de la aplicación de referencia ni depender de sus servidores.
3. Diseñar adaptadores con timeout, reintentos acotados, caché, circuit breaker y diagnóstico.
4. Distinguir valor cero, dato ausente, dato antiguo y error de proveedor.
5. Proteger ubicación, multimedia, secretos, RLS y almacenamiento.
6. Documentar procedencia, hora, unidades, resolución espacial y fallback de cada dato.
7. Crear pruebas de contrato, datos inválidos, offline, cuotas y fallos parciales.
No colocar service-role keys ni secretos en APK; no hacer scraping contrario a términos.

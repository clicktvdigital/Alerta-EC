---
name: replica-backend
description: Evalúa e integra fuentes de datos, API y servicios con trazabilidad, seguridad y tolerancia a fallos.
---
# Replica Backend

1. Inventariar proveedores, endpoints públicos, contratos, licencia, atribución, límites, cobertura, latencia y frescura.
2. No inferir ni consumir APIs privadas de la aplicación de referencia.
3. Diseñar adaptadores con timeout, reintentos acotados, caché, circuit breaker y diagnóstico.
4. Diferenciar cero, dato ausente, dato antiguo y error del proveedor.
5. Proteger ubicación, multimedia, secretos y políticas RLS.
6. Documentar procedencia, hora, unidades, resolución espacial y fallback.
7. Crear pruebas de contrato, datos inválidos, offline, cuotas y fallos parciales.
Nunca incluir service-role keys ni secretos en el APK.
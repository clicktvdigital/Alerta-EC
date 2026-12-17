# Propuesta e implementación UX: colaboración y experiencia móvil/TV

Fecha: 2026-12-17  
Rama: `work/continuidad-y-graphify-20261217`  
Base revisada: `ecc144a19b292c2724ccf61be0f94419b6bffbeb`

## Decisión de diseño tomada por revisión de producto

Se compararon tres opciones:
1. Botón flotante permanente: descartado porque puede tapar datos meteorológicos y controles en pantallas pequeñas.
2. Banner al inicio absoluto: descartado porque compite con alertas meteorológicas y el estado del tiempo.
3. Tarjeta visible después de pronósticos y alertas, más acceso adelantado en Acerca de: seleccionada porque mantiene primero la información de seguridad y mejora el descubrimiento de donativos.

## Cambios implementados en esta tanda

1. Home móvil y Android TV: la tarjeta de aportes se muestra antes del mapa complementario INAMHI, después de pronósticos y alertas.
2. Tarjeta de aportes: usa el color de contenedor principal del tema para diferenciarse; aclara que ALERTA EC es independiente y gratuita.
3. Transparencia: informa que los aportes son voluntarios, no hay cobros automáticos y donar no modifica la prioridad de alertas.
4. Accesibilidad: conserva controles Compose y foco D-pad; el acceso a los medios existentes reutiliza `SupportSection`, sin duplicar enlaces ni QR.
5. Acerca de: la sección completa de colaboración se adelanta, antes de los detalles generales de la aplicación y créditos.

No se añadieron credenciales ni APIs meteorológicas de pago. No se atribuye colaboración ni crédito a AMARU; se mantiene como referencia funcional independiente.

## Revisión funcional y límites conocidos

- Los medios de aporte ya existentes en `SupportSection.kt`: PayPhone, Banco Pichincha/Deuna, Deuna, Binance Pay, PayPal, Patreon y GitHub Sponsors.
- Los enlaces y QR existentes se conservan sin alteración.
- El Home comparte el mismo adaptador para móvil y Android TV; el orden de foco sigue el orden de la lista.
- El botón de la tarjeta expande el detalle de aportes dentro del Home. Se conserva para esta tanda; una futura prueba de usabilidad deberá medir navegación larga y foco en TV antes de cambiarlo a diálogo o pantalla dedicada.
- El cambio de orden no debe colocar aportes antes de alertas meteorológicas ni antes del pronóstico.

## Opciones de mejora siguientes, ordenadas por impacto

### Móvil
1. Resumen de riesgo de lluvia con fuente, hora de actualización y nivel de confianza.
2. Acceso directo a mapa/radar desde la tarjeta de lluvia.
3. Reporte comunitario con categoría, foto opcional, ubicación aproximada y moderación/antifraude.
4. Ficha territorial: parroquia, cantón, provincia, código postal cuando exista fuente verificable, altitud y coordenadas.
5. Directorio público de salud y educación con fecha de actualización y navegación.

### Android TV
1. Orden D-pad consistente y foco visible en todas las tarjetas.
2. Acciones principales con objetivos grandes y navegación sin pantalla táctil.
3. Resumen de lluvia y alertas legible a distancia.
4. Mapa con leyenda simple, escala y controles aptos para mando.
5. Sección de aportes compacta, sin bloquear el pronóstico ni requerir navegación extensa.

## Validación obligatoria

- Compilar Kotlin y ejecutar pruebas JVM en GitHub Actions (no buscar Android SDK en Termux).
- Ejecutar Android Release Automator, verificar firma y paquete.
- Revisar captura de pantalla y jerarquía UIAutomator.
- Probar físicamente en Samsung y Android TV antes de afirmar que el diseño quedó validado en ambos dispositivos.
- No afirmar que los cambios de interfaz fueron vistos en hardware real solo por pasar pruebas de compilación/emulador.

## Nota sobre agentes

El orquestador versionado actualmente ejecuta siete perfiles deterministas y no nueve agentes LLM. Sus reportes son auditorías estáticas; deben complementarse con pruebas automatizadas y revisión funcional. No declarar pruebas visuales ni interacción real si no hay evidencia.

# AEIDSA ACCESS para Android

Aplicación Android basada actualmente en una WebView que abre https://aeidsa.wordpress.com/.

## Funciones técnicas incluidas
- Carga HTTPS del sitio de AEIDSA.
- JavaScript y almacenamiento DOM para compatibilidad con WordPress.
- Solicitud de permiso de ubicación al sistema Android cuando la página solicita geolocalización.
- Navegación atrás dentro de la WebView.
- Bloqueo de contenido mixto HTTP y acceso local a archivos.

## Compilación
Requiere JDK 17 y Android SDK 35. Ejecutar `./gradlew --no-daemon clean assembleDebug`.

## Alcance
Esta versión es una base Android funcional para el sitio web. No incorpora todavía las funciones completas del proyecto AEIDSA ACCESS (consulta de accesibilidad de lugares, directorio internacional, ayudas y subvenciones, APIs externas ni asistente IA). Tampoco incluye el logotipo original, pendiente de recuperar el archivo gráfico correcto.

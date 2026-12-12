# AEIDSA ACCESS — proyecto Android 0.1.0

Este proyecto genera un **APK de prueba (debug)** mediante GitHub Actions. No es todavía una versión comercial ni incluye IA conectada a un servidor.

## Cómo obtener el APK usando GitHub

1. Entra en https://github.com y crea una cuenta o inicia sesión.
2. Pulsa **New repository**. Nombre sugerido: `aeidsa-access-android`. Déjalo como **Private** si prefieres.
3. En el repositorio, pulsa **Add file → Upload files**.
4. Descomprime este ZIP en tu ordenador y arrastra el contenido de la carpeta (incluida `.github`) a GitHub. No subas la carpeta ZIP dentro del repositorio.
5. Pulsa **Commit changes** y confirma en la rama `main`.
6. Abre la pestaña **Actions**. Espera a que termine el flujo **Build AEIDSA ACCESS APK** en verde.
7. Abre esa ejecución, baja a **Artifacts** y descarga `aeidsa-access-debug-apk`. Dentro estará `app-debug.apk`.
8. Pasa el APK a tu Android y permite la instalación desde esa fuente cuando el teléfono lo solicite.

## Qué incluye esta primera prueba

- Aplicación Android con WebView local.
- Lectura de texto mediante el motor de voz del dispositivo (español).
- Controles de tamaño de texto y contraste.
- Interfaz inicial en español.

## Limitaciones importantes

- Es un APK **debug** para pruebas, no una versión firmada para distribución comercial.
- La voz utiliza el motor instalado en el móvil; no garantiza una voz femenina concreta.
- No incluye todavía reconocimiento de voz, traducción, IA remota, pagos, cuentas ni panel BUSINESS.
- Antes de venderla habrá que implementar privacidad, consentimiento, backend seguro, firma de release y pruebas de accesibilidad.
- No incluyas contraseñas, claves privadas ni datos bancarios en el repositorio.

# AEIDSA ACCESS para Android

Versión 1.5: interfaz Android propia, con búsquedas geolocalizadas ampliadas y dictado por voz nativo.

## Funciones
- Búsqueda geolocalizada de lugares con etiquetas de accesibilidad en OpenStreetMap/Overpass.
- Categorías de búsqueda para aseos adaptados, aparcamiento, accesos, transporte, restauración y salud.
- Radio configurable: 1, 3, 5, 10 y 20 km.
- Consulta a varios servidores Overpass como alternativa si uno no responde.
- Dictado por voz mediante el reconocedor instalado en Android, con selector de idioma y permiso de micrófono solicitado en el momento de uso.
- Lectura en voz alta con selección de voz/idioma cuando el motor de síntesis del dispositivo dispone de esa voz.
- Controles de tamaño de texto, directorio de entidades y enlaces a fuentes oficiales de ayudas.
- Pictograma Android y logotipo de cabecera actualizados con manos superpuestas en colores pastel.

## Idiomas de voz
Incluye opciones de español, inglés, francés, alemán, italiano, portugués, catalán, euskera, gallego, árabe, chino, japonés, hindi, ruso, neerlandés, polaco, turco, sueco, coreano y ucraniano. La disponibilidad real depende de los paquetes y servicios de reconocimiento/síntesis instalados en cada móvil o tablet. El selector configura el idioma de dictado y lectura, pero esta versión no traduce automáticamente toda la interfaz ni las consultas.

## Límites y fiabilidad
Los datos de OpenStreetMap son colaborativos, pueden estar incompletos o desactualizados y deben confirmarse con el establecimiento. La falta de una etiqueta no demuestra que un lugar sea inaccesible. Los servidores Overpass son servicios públicos sujetos a límites de uso y disponibilidad. La aplicación intenta varios servidores, pero no puede garantizar que estén siempre operativos.
Los enlaces de ayudas y entidades son puntos de acceso, no un registro exhaustivo ni una comprobación automática de convocatorias. El asistente aún no integra un modelo IA propio ni un backend de traducción.

## Compilación
Requiere JDK 17 y Android SDK 35. Ejecutar `./gradlew --no-daemon clean assembleDebug`.

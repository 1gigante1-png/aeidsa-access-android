# AEIDSA ACCESS para Android

Versión 1.2: primera interfaz propia de AEIDSA ACCESS integrada como recurso local Android.

## Módulos incluidos
- Buscador geolocalizado de lugares con etiquetas de accesibilidad en OpenStreetMap/Overpass (radio inicial de 3 km).
- Directorio de enlaces a entidades y recursos de accesibilidad.
- Acceso a portales oficiales de ayudas y subvenciones estatales, autonómicas y europeas.
- Módulo de orientación básica y acceso al asistente IA web.
- Lectura en voz alta mediante la síntesis de voz del dispositivo y controles de tamaño de texto.

## Límites importantes
Los datos de OpenStreetMap son colaborativos, pueden estar incompletos o desactualizados y deben confirmarse con el establecimiento. Los enlaces del directorio y las ayudas son puntos de acceso, no un registro exhaustivo ni una comprobación automática de convocatorias. El módulo de orientación aún no integra un modelo IA propio ni envía consultas a un servidor de AEIDSA. El logotipo original está pendiente de incorporar cuando se disponga del archivo correcto.

## Compilación
Requiere JDK 17 y Android SDK 35. Ejecutar `./gradlew --no-daemon clean assembleDebug`.

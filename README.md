# AEIDSA Access Android

Proyecto Android mínimo reconstruido para compilar una primera APK WebView de AEIDSA Access.

## Importante
Este ZIP es una **reconstrucción técnica inicial**, no el ZIP original ni una copia verificada del documento funcional anterior. La aplicación abre `https://aeidsa.wordpress.com/`. Para reproducir las funciones específicas descritas en el documento original `webAEIDSA_ACCESS.docx`, hay que volver a incorporar ese documento y sus recursos.

## Compilar
Requiere JDK 17 y Android SDK 35. En un equipo con Gradle disponible: `gradle assembleDebug`. En Linux/macOS, `./gradlew assembleDebug` descarga Gradle 8.7 automáticamente.

En GitHub, el workflow `.github/workflows/android.yml` compila con JDK 17 y publica el APK como artefacto de la ejecución.

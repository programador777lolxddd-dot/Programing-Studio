# Programing Studio (Android IDE)

Aplicación Android nativa ligera diseñada para programar, probar código y recibir asistencia sintáctica directamente desde el teléfono.

## Características
- **Editor de código con numeración de líneas** y barra de símbolos rápidos.
- **Ejecución instantánea offline**: motor JavaScript y vista previa HTML/CSS.
- **Asistente Dev**: analizador de sintaxis, sugerencias y snippets.
- **Puente nativo Android**: guardado de proyectos y portapapeles.

## Compilaciones automáticas
Cada push a `main` compila el APK con GitHub Actions, usando caché de Gradle, y lo publica en **Releases**. También es posible lanzar el workflow desde **Actions → Run workflow**.

El APK distribuido inicialmente es una compilación **debug firmada automáticamente** en el runner. La clave cambia entre runners, por lo que las actualizaciones podrían exigir desinstalar la versión anterior y perder datos. Para publicar actualizaciones instalables sobre una app existente se requiere firma release persistente, almacenada mediante secretos, nunca en el repositorio.

## Compilación local
`gradle assembleDebug` genera `app/build/outputs/apk/debug/app-debug.apk`.

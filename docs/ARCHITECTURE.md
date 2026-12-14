# Arquitectura inicial

**Capas** (dependencias de arriba abajo):

1. `ui/*` — Compose. Solo lee `StateFlow` del `MainViewModel` y llama a sus funciones.
2. `MainViewModel` — estado de navegación (pestaña + pila de pantallas superpuestas), escaneo, ajustes y acciones.
3. `data/*` — repositorios (`LibraryRepository`, `FolderRepository`, `SettingsRepository`, `ImageStore`) y `MediaScanner`.
4. Room (`videos` = índice reconstruible, `video_meta` = personalización del usuario) y DataStore.

**Decisiones**
- Navegación propia (sin Navigation Compose): tres pestañas con transición 3D y una pila de pantallas superpuestas con transiciones de hoja. Menos dependencias y control total del movimiento.
- Índice y personalización separados: borrar la biblioteca no pierde favoritos ni portadas salvo que el usuario lo pida.
- Detección por MediaStore (con permiso) y por carpetas SAF (sin permiso general). Los duplicados se descartan por nombre y tamaño.
- La biblioteca se actualiza con un `ContentObserver` de MediaStore (con antirrebote) y al volver a la app.
- Una sola instancia de ExoPlayer por pantalla que reproduce (Shorts o Reproductor); se libera al salir.
- Rendimiento: el fondo animado solo redibuja; las transformaciones 3D se leen en la fase de capa, sin recomponer.

**Pendiente de diseño (futuro)**: obtención de información desde un enlace; fuentes online.

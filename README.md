# QuasarYV

**Quasar: Your Videos** — reproductor multimedia nativo para Android con identidad visual propia (Liquid Glass, azules espaciales y cyan). Primera etapa: **vídeos locales**.

- Kotlin + Jetpack Compose · minSdk 26 · targetSdk 35
- Reproducción con Media3 (ExoPlayer) · Índice con Room · Preferencias con DataStore · Portadas con Coil
- GitHub Actions: comprueba la compilación, ejecuta pruebas y publica el APK de depuración como artefacto

## Qué incluye la versión 0.1.1

| Apartado | Estado |
|---|---|
| Barra flotante (Inicio · Shorts · Biblioteca) + botón de Ajustes independiente | Hecho |
| Transiciones notorias: giro 3D entre apartados, hojas que suben con escala | Hecho |
| Inicio: carrusel vertical 3D, «Continuar viendo», recomendaciones | Hecho |
| Shorts (≤ 60 s): paginación vertical, pausa, silencio, favorito, barra de progreso | Hecho |
| Biblioteca: portadas, duración, fecha, información de archivo, búsqueda, filtros, orden, cuadrícula/lista | Hecho |
| Permisos por versión de Android, explicación propia, acceso completo/parcial/denegado | Hecho |
| Carpetas autorizadas (selector del sistema) con permisos persistentes | Hecho |
| Edición por vídeo: portadas vertical/horizontal, título, creador, imagen, categoría, descripción | Hecho |
| Ajustes: Borrar Biblioteca, Acceso a Carpetas, Día/Noche, Modo Puro, Información | Hecho |
| Reproductor renovado: controles gruesos, pausa centrada, barra de progreso ancha, velocidad y orientación | Hecho |\n| Gestos del reproductor: deslizar a la izquierda para brillo, derecha para volumen; doble toque por lado para saltar 10 s | Hecho |\n| Pantalla encendida durante la reproducción y restauración del brillo al salir | Hecho |\n| Fondo espacial optimizado: animaciones invalidan el dibujo del Canvas sin recomponer la pantalla completa | Hecho |
| Autocompletar información desde un enlace / contenido online | **Pendiente (futuro)** |

## Estructura

```
app/src/main/java/com/quasaryv/app/
├── core/          Contenedor de dependencias, utilidades
├── data/
│   ├── db/        Room: catálogo (videos) y personalización (video_meta)
│   ├── library/   MediaScanner, LibraryRepository, FolderRepository, ImageStore
│   ├── model/     Video, MetaEdit, categorías
│   └── prefs/     DataStore (tema, Modo Puro, banderas)
├── permissions/   Permisos de vídeo por versión de Android
└── ui/
    ├── theme/     Paleta, colores animados, movimiento, tipografía
    ├── components/ Material Liquid Glass, interacciones, controles, barra, diálogos
    ├── navigation/ Pantallas superpuestas
    ├── home/ shorts/ library/ settings/ edit/ player/
    ├── AppRoot.kt  Composición raíz y transiciones
    └── MainViewModel.kt
```

## Sistema de interacciones

Todo elemento pulsable usa `Modifier.quasarPress(...)` (`ui/components/Interactions.kt`): escalado con rebote, reflejo que nace en el punto exacto del toque, háptica opcional y pulsación larga. Los componentes `GlassButton`, `GlassIconButton`, `GlassChip`, `GlassSwitch`, `GlassSlider`, `GlassSegmented`, `GlassTextField`, `GlassRow` y la barra de navegación lo reutilizan.

## Privacidad y permisos

- No se pide ningún permiso al iniciar. Antes del diálogo del sistema se muestra «Analizar contenido multimedia».
- Android 14+: acceso completo (`READ_MEDIA_VIDEO`) o parcial (`READ_MEDIA_VISUAL_USER_SELECTED`). Android 13: `READ_MEDIA_VIDEO`. Android ≤ 12: `READ_EXTERNAL_STORAGE`.
- No se usa `MANAGE_EXTERNAL_STORAGE`. Alternativa sin permiso general: autorizar carpetas concretas.
- «Borrar Biblioteca» borra solo el índice de QuasarYV. Nunca toca archivos del teléfono.

## Compilar en GitHub Actions

El flujo instala Gradle 8.9 directamente y ejecuta las tareas `compileDebugKotlin`, `testDebugUnitTest` y `assembleDebug`. El APK queda como artefacto **QuasarYV-debug-apk**.

El JAR binario del wrapper incluido en el ZIP original no se pudo trasladar mediante la conexión de GitHub; por eso el flujo de Actions no depende de `./gradlew`. Los lanzadores `gradlew` y `gradlew.bat` usan una instalación de Gradle disponible en PATH si no existe el JAR.

## Compilación local

Requiere JDK 17, Android SDK API 35 y Gradle 8.9.

```bash
gradle :app:assembleDebug
gradle :app:testDebugUnitTest
```

La versión que muestra Ajustes sale de `versionName` en `app/build.gradle.kts` (actual: **0.1.1**).

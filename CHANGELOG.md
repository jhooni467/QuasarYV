# Cambios

## 0.1.1 — Reproductor y rendimiento
- Rediseño del reproductor inspirado en la referencia: controles principales centrados, más grandes y gruesos, barra de progreso más ancha e información inferior mejor alineada.
- La pantalla permanece encendida mientras el reproductor está abierto; al salir se restaura el comportamiento anterior.
- Deslizar verticalmente en la mitad izquierda ajusta el brillo de la ventana; en la mitad derecha ajusta el volumen multimedia. Durante el gesto se ocultan los controles y aparece únicamente el icono con el porcentaje en el centro.
- Doble toque a la izquierda/derecha retrocede/avanza 10 segundos sin depender de botones adicionales.
- Optimización del fondo animado: los valores de movimiento se leen dentro del dibujo del Canvas para evitar recomponer la pantalla en cada fotograma.


## 0.1.0 — Base inicial
- Proyecto nativo (Kotlin + Compose) desde cero.
- Identidad visual Liquid Glass con fondo vivo, tema Día/Noche y Modo Puro.
- Navegación flotante con transiciones 3D; Ajustes como botón independiente.
- Inicio (carrusel 3D), Shorts, Biblioteca, edición por vídeo y reproductor.
- Permisos por versión de Android y carpetas autorizadas.
- GitHub Actions: compilación, pruebas y APK de depuración como artefacto.

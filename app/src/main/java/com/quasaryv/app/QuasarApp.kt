package com.quasaryv.app

import android.app.Application
import coil.ImageLoader
import coil.ImageLoaderFactory
import coil.decode.VideoFrameDecoder
import coil.memory.MemoryCache
import com.quasaryv.app.core.AppContainer

/**
 * Punto de entrada de la aplicación. Crea el contenedor de dependencias manual
 * y configura Coil para extraer miniaturas directamente de los vídeos.
 */
class QuasarApp : Application(), ImageLoaderFactory {

    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }

    override fun newImageLoader(): ImageLoader =
        ImageLoader.Builder(this)
            .components { add(VideoFrameDecoder.Factory()) }
            .memoryCache { MemoryCache.Builder(this).maxSizePercent(0.20).build() }
            .crossfade(true)
            .build()
}

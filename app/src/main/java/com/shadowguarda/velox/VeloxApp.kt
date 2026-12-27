package com.shadowguarda.velox

import android.app.Application
import coil3.ImageLoader
import coil3.PlatformContext
import coil3.SingletonImageLoader
import coil3.disk.DiskCache
import coil3.memory.MemoryCache
import coil3.network.okhttp.OkHttpNetworkFetcherFactory
import coil3.request.crossfade
import com.shadowguarda.velox.core.di.AppContainer
import okio.Path.Companion.toOkioPath

class VeloxApp : Application(), SingletonImageLoader.Factory {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }

    override fun newImageLoader(context: PlatformContext): ImageLoader {
        return ImageLoader.Builder(context)
            .components {
                add(OkHttpNetworkFetcherFactory(callFactory = { container.okHttpClient }))
            }
            .memoryCache {
                MemoryCache.Builder()
                    // Keep memory footprint friendly for mid-range 4GB/6GB RAM devices (e.g. Realme Narzo 50A)
                    .maxSizePercent(context, 0.18)
                    .build()
            }
            .diskCache {
                DiskCache.Builder()
                    .directory(container.coilCacheDir.toOkioPath())
                    .maxSizeBytes(120L * 1024L * 1024L) // 120 MB disk cache
                    .build()
            }
            .crossfade(220)
            .build()
    }
}

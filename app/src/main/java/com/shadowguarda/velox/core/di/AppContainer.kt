package com.shadowguarda.velox.core.di

import android.content.Context
import com.shadowguarda.velox.core.data.local.VeloxDatabase
import com.shadowguarda.velox.core.data.prefs.VeloxPreferences
import com.shadowguarda.velox.core.data.prefs.VeloxSettings
import com.shadowguarda.velox.core.data.repository.CatalogRepository
import com.shadowguarda.velox.core.network.ConnectionTester
import com.shadowguarda.velox.core.network.DynamicBaseUrlInterceptor
import com.shadowguarda.velox.core.network.VeloxApiService
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.serialization.json.Json
import okhttp3.Cache
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory
import java.io.File
import java.util.concurrent.TimeUnit

class AppContainer(val context: Context) {
    private val appScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    val json: Json = Json {
        ignoreUnknownKeys = true
        isLenient = true
        coerceInputValues = true
    }

    val preferences = VeloxPreferences(context)

    val settingsState: StateFlow<VeloxSettings> = preferences.settingsFlow
        .stateIn(appScope, SharingStarted.Eagerly, VeloxSettings())

    val httpCacheDir: File = File(context.cacheDir, "velox_http_cache")
    val coilCacheDir: File = File(context.cacheDir, "velox_image_cache")

    val okHttpClient: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .cache(Cache(httpCacheDir, 24L * 1024L * 1024L)) // 24 MB HTTP disk cache
            .connectTimeout(12, TimeUnit.SECONDS)
            .readTimeout(15, TimeUnit.SECONDS)
            .addInterceptor(
                DynamicBaseUrlInterceptor(
                    baseUrlProvider = { settingsState.value.apiBaseUrl },
                    apiKeyProvider = { settingsState.value.apiKey }
                )
            )
            .build()
    }

    val apiService: VeloxApiService by lazy {
        Retrofit.Builder()
            .baseUrl(DynamicBaseUrlInterceptor.PLACEHOLDER_BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
            .build()
            .create(VeloxApiService::class.java)
    }

    val connectionTester: ConnectionTester by lazy {
        ConnectionTester(okHttpClient)
    }

    val database: VeloxDatabase by lazy {
        VeloxDatabase.create(context)
    }

    val repository: CatalogRepository by lazy {
        CatalogRepository(
            apiService = apiService,
            dao = database.veloxDao(),
            preferences = preferences,
            json = json
        )
    }

    fun getRoomDbSizeBytes(): Long {
        val dbFile = context.getDatabasePath(VeloxDatabase.DB_NAME)
        val walFile = File(dbFile.path + "-wal")
        val shmFile = File(dbFile.path + "-shm")
        return listOf(dbFile, walFile, shmFile).sumOf { if (it.exists()) it.length() else 0L }
    }

    fun getFolderSizeBytes(dir: File): Long {
        if (!dir.exists()) return 0L
        return dir.walkTopDown().filter { it.isFile }.sumOf { it.length() }
    }

    fun clearHttpCache() {
        runCatching { okHttpClient.cache?.evictAll() }
    }
}

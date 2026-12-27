package com.shadowguarda.velox.core.data.repository

import com.shadowguarda.velox.core.data.local.CachedMediaEntity
import com.shadowguarda.velox.core.data.local.FavoriteEntity
import com.shadowguarda.velox.core.data.local.VeloxDao
import com.shadowguarda.velox.core.data.local.WatchHistoryEntity
import com.shadowguarda.velox.core.data.mock.MockCatalogProvider
import com.shadowguarda.velox.core.data.prefs.VeloxPreferences
import com.shadowguarda.velox.core.model.MediaItem
import com.shadowguarda.velox.core.model.WatchProgressInfo
import com.shadowguarda.velox.core.network.CdnUrlResolver
import com.shadowguarda.velox.core.network.VeloxApiService
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

data class CatalogLoadResult(
    val items: List<MediaItem>,
    val sourceLabel: String
)

data class HistoryRecord(
    val item: MediaItem,
    val progress: WatchProgressInfo
)

class CatalogRepository(
    private val apiService: VeloxApiService,
    private val dao: VeloxDao,
    private val preferences: VeloxPreferences,
    private val json: Json
) {
    suspend fun loadCatalog(page: Int = 1, genre: String? = null, sort: String? = null): CatalogLoadResult =
        withContext(Dispatchers.IO) {
            val settings = preferences.settingsFlow.first()
            val cdnBase = settings.cdnBaseUrl

            if (settings.apiBaseUrl.isNotBlank()) {
                val remote = runCatching {
                    apiService.getCatalog(page = page, genre = genre, sort = sort)
                }.getOrNull()

                if (remote != null && remote.items.isNotEmpty()) {
                    val resolved = remote.items.map { CdnUrlResolver.resolveMediaItem(it, cdnBase) }
                    val now = System.currentTimeMillis()
                    dao.upsertCachedMedia(
                        resolved.map { item ->
                            CachedMediaEntity(
                                id = item.id,
                                payloadJson = json.encodeToString(item),
                                updatedAt = now
                            )
                        }
                    )
                    return@withContext CatalogLoadResult(resolved, "Live API")
                }
            }

            // Try Room cache next
            val cached = dao.getAllCachedMedia()
                .mapNotNull { entity -> runCatching { json.decodeFromString<MediaItem>(entity.payloadJson) }.getOrNull() }
            if (cached.isNotEmpty()) {
                return@withContext CatalogLoadResult(cached, "Offline Cache")
            }

            // Fallback built-in showcase dataset
            val fallback = MockCatalogProvider.items.map { CdnUrlResolver.resolveMediaItem(it, cdnBase) }
            CatalogLoadResult(fallback, "Built-in Showcase")
        }

    suspend fun getMediaDetail(id: String): MediaItem? = withContext(Dispatchers.IO) {
        val settings = preferences.settingsFlow.first()
        val cdnBase = settings.cdnBaseUrl

        if (settings.apiBaseUrl.isNotBlank()) {
            val remote = runCatching { apiService.getMediaDetail(id) }.getOrNull()
            if (remote != null) {
                val resolved = CdnUrlResolver.resolveMediaItem(remote, cdnBase)
                dao.upsertCachedMedia(
                    listOf(
                        CachedMediaEntity(
                            id = resolved.id,
                            payloadJson = json.encodeToString(resolved),
                            updatedAt = System.currentTimeMillis()
                        )
                    )
                )
                return@withContext resolved
            }
        }

        dao.getCachedMediaById(id)?.let { entity ->
            runCatching { json.decodeFromString<MediaItem>(entity.payloadJson) }.getOrNull()
        }?.let { return@withContext it }

        MockCatalogProvider.items.firstOrNull { it.id == id }
            ?.let { CdnUrlResolver.resolveMediaItem(it, cdnBase) }
    }

    suspend fun searchCatalog(query: String): List<MediaItem> = withContext(Dispatchers.IO) {
        val trimmed = query.trim()
        val settings = preferences.settingsFlow.first()
        val cdnBase = settings.cdnBaseUrl

        if (trimmed.isNotEmpty() && settings.apiBaseUrl.isNotBlank()) {
            val remote = runCatching { apiService.search(trimmed) }.getOrNull()
            if (remote != null) {
                return@withContext remote.items.map { CdnUrlResolver.resolveMediaItem(it, cdnBase) }
            }
        }

        val pool = loadCatalog().items
        if (trimmed.isEmpty()) return@withContext pool
        pool.filter { item ->
            item.title.contains(trimmed, ignoreCase = true) ||
                item.synopsis.contains(trimmed, ignoreCase = true) ||
                item.genres.any { it.contains(trimmed, ignoreCase = true) } ||
                item.format.contains(trimmed, ignoreCase = true)
        }
    }

    fun observeFavorites(): Flow<List<MediaItem>> = dao.observeFavorites().map { list ->
        list.mapNotNull { entity ->
            runCatching { json.decodeFromString<MediaItem>(entity.payloadJson) }.getOrNull()
        }
    }

    fun observeIsFavorite(mediaId: String): Flow<Boolean> = dao.observeIsFavorite(mediaId)

    suspend fun toggleFavorite(item: MediaItem, currentlyFavorite: Boolean) = withContext(Dispatchers.IO) {
        if (currentlyFavorite) {
            dao.removeFavorite(item.id)
        } else {
            dao.addFavorite(
                FavoriteEntity(
                    mediaId = item.id,
                    payloadJson = json.encodeToString(item),
                    addedAt = System.currentTimeMillis()
                )
            )
        }
    }

    fun observeWatchHistory(): Flow<List<HistoryRecord>> = dao.observeWatchHistory().map { list ->
        list.mapNotNull { entity ->
            val item = runCatching { json.decodeFromString<MediaItem>(entity.payloadJson) }.getOrNull()
                ?: return@mapNotNull null
            HistoryRecord(
                item = item,
                progress = WatchProgressInfo(
                    mediaId = entity.mediaId,
                    episodeId = entity.episodeId,
                    episodeLabel = entity.episodeLabel,
                    positionMs = entity.positionMs,
                    durationMs = entity.durationMs,
                    updatedAt = entity.updatedAt
                )
            )
        }
    }

    suspend fun saveWatchProgress(
        item: MediaItem,
        episodeId: String?,
        episodeLabel: String,
        positionMs: Long,
        durationMs: Long
    ) = withContext(Dispatchers.IO) {
        dao.upsertWatchHistory(
            WatchHistoryEntity(
                mediaId = item.id,
                episodeId = episodeId,
                episodeLabel = episodeLabel,
                positionMs = positionMs.coerceAtLeast(0L),
                durationMs = durationMs.coerceAtLeast(1L),
                payloadJson = json.encodeToString(item),
                updatedAt = System.currentTimeMillis()
            )
        )
    }

    suspend fun clearCatalogCache() = withContext(Dispatchers.IO) {
        dao.clearCachedMedia()
    }

    suspend fun clearWatchHistory() = withContext(Dispatchers.IO) {
        dao.clearWatchHistory()
    }
}

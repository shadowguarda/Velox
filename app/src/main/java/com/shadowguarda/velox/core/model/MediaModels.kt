package com.shadowguarda.velox.core.model

import kotlinx.serialization.Serializable

@Serializable
data class CatalogPageResponse(
    val page: Int = 1,
    val totalPages: Int = 1,
    val items: List<MediaItem> = emptyList()
)

@Serializable
data class MediaItem(
    val id: String,
    val title: String,
    val synopsis: String = "",
    val posterUrl: String = "",
    val backdropUrl: String = "",
    val year: Int = 2025,
    val rating: Double = 8.0,
    val format: String = "Movie", // Movie, Series, Anime, Documentary
    val genres: List<String> = emptyList(),
    val cast: List<String> = emptyList(),
    val durationMinutes: Int = 120,
    val accentHex: String = "#9D4EDD",
    val isTrending: Boolean = false,
    val isNew: Boolean = false,
    val streamUrl: String = "",
    val qualities: List<StreamQuality> = emptyList(),
    val subtitles: List<SubtitleTrack> = emptyList(),
    val episodes: List<Episode> = emptyList()
)

@Serializable
data class Episode(
    val id: String,
    val number: Int,
    val season: Int = 1,
    val title: String,
    val synopsis: String = "",
    val durationMinutes: Int = 24,
    val thumbnailUrl: String = "",
    val streamUrl: String = "",
    val subtitles: List<SubtitleTrack> = emptyList()
)

@Serializable
data class StreamQuality(
    val label: String,     // e.g. "Auto", "1080p", "720p", "480p"
    val url: String
)

@Serializable
data class SubtitleTrack(
    val label: String,     // e.g. "English", "Japanese"
    val language: String,  // ISO code e.g. "en", "ja"
    val url: String,
    val mimeType: String = "text/vtt"
)

data class ConnectionTestResult(
    val success: Boolean,
    val statusCode: Int?,
    val latencyMs: Long,
    val message: String
)

data class WatchProgressInfo(
    val mediaId: String,
    val episodeId: String?,
    val episodeLabel: String,
    val positionMs: Long,
    val durationMs: Long,
    val updatedAt: Long
) {
    val progress: Float
        get() = if (durationMs <= 0L) 0f else (positionMs.toFloat() / durationMs.toFloat()).coerceIn(0f, 1f)
}

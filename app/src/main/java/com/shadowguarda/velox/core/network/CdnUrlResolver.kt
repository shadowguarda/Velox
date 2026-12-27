package com.shadowguarda.velox.core.network

import com.shadowguarda.velox.core.model.Episode
import com.shadowguarda.velox.core.model.MediaItem
import com.shadowguarda.velox.core.model.StreamQuality
import com.shadowguarda.velox.core.model.SubtitleTrack

/**
 * Resolves relative asset paths (e.g. "/posters/123.webp", "/streams/123/master.m3u8")
 * against the user-configured CDN Base URL while leaving absolute URLs untouched.
 */
object CdnUrlResolver {
    fun resolve(path: String, cdnBaseUrl: String): String {
        val trimmed = path.trim()
        if (trimmed.isEmpty()) return ""
        if (trimmed.startsWith("http://", ignoreCase = true) ||
            trimmed.startsWith("https://", ignoreCase = true) ||
            trimmed.startsWith("content://", ignoreCase = true) ||
            trimmed.startsWith("file://", ignoreCase = true) ||
            trimmed.startsWith("android.resource://", ignoreCase = true)
        ) {
            return trimmed
        }
        val cleanBase = cdnBaseUrl.trim().trimEnd('/')
        if (cleanBase.isEmpty()) return trimmed
        val cleanPath = if (trimmed.startsWith("/")) trimmed else "/$trimmed"
        return "$cleanBase$cleanPath"
    }

    fun resolveMediaItem(item: MediaItem, cdnBaseUrl: String): MediaItem {
        return item.copy(
            posterUrl = resolve(item.posterUrl, cdnBaseUrl),
            backdropUrl = resolve(item.backdropUrl, cdnBaseUrl),
            streamUrl = resolve(item.streamUrl, cdnBaseUrl),
            qualities = item.qualities.map { q: StreamQuality ->
                q.copy(url = resolve(q.url, cdnBaseUrl))
            },
            subtitles = item.subtitles.map { s: SubtitleTrack ->
                s.copy(url = resolve(s.url, cdnBaseUrl))
            },
            episodes = item.episodes.map { ep: Episode ->
                ep.copy(
                    thumbnailUrl = resolve(ep.thumbnailUrl, cdnBaseUrl),
                    streamUrl = resolve(ep.streamUrl, cdnBaseUrl),
                    subtitles = ep.subtitles.map { sub ->
                        sub.copy(url = resolve(sub.url, cdnBaseUrl))
                    }
                )
            }
        )
    }
}

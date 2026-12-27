package com.shadowguarda.velox

import com.shadowguarda.velox.core.data.mock.MockCatalogProvider
import com.shadowguarda.velox.core.model.MediaItem
import com.shadowguarda.velox.core.model.StreamQuality
import com.shadowguarda.velox.core.model.SubtitleTrack
import com.shadowguarda.velox.core.network.CdnUrlResolver
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class CdnUrlResolverTest {
    @Test
    fun resolvesRelativePathAgainstCdnBase() {
        val result = CdnUrlResolver.resolve("/posters/123.webp", "https://cdn.velox.app/")
        assertEquals("https://cdn.velox.app/posters/123.webp", result)
    }

    @Test
    fun keepsAbsoluteUrlUnchanged() {
        val url = "https://other.cdn.example/streams/master.m3u8"
        assertEquals(url, CdnUrlResolver.resolve(url, "https://cdn.velox.app"))
    }

    @Test
    fun resolvesFullMediaItemPaths() {
        val raw = MediaItem(
            id = "m1",
            title = "Test",
            posterUrl = "posters/m1.webp",
            backdropUrl = "/backdrops/m1.webp",
            streamUrl = "/streams/m1/master.m3u8",
            qualities = listOf(StreamQuality("1080p", "/streams/m1/1080.mp4")),
            subtitles = listOf(SubtitleTrack("English", "en", "/subs/m1-en.vtt"))
        )
        val resolved = CdnUrlResolver.resolveMediaItem(raw, "https://cdn.example.com")
        assertEquals("https://cdn.example.com/posters/m1.webp", resolved.posterUrl)
        assertEquals("https://cdn.example.com/backdrops/m1.webp", resolved.backdropUrl)
        assertEquals("https://cdn.example.com/streams/m1/master.m3u8", resolved.streamUrl)
        assertEquals("https://cdn.example.com/streams/m1/1080.mp4", resolved.qualities.first().url)
        assertEquals("https://cdn.example.com/subs/m1-en.vtt", resolved.subtitles.first().url)
    }

    @Test
    fun mockCatalogIsPopulatedAndValid() {
        assertTrue(MockCatalogProvider.items.size >= 6)
        assertTrue(MockCatalogProvider.items.all { it.id.isNotBlank() && it.streamUrl.startsWith("https://") })
    }
}

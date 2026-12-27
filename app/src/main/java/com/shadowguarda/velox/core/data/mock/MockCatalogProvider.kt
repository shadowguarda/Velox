package com.shadowguarda.velox.core.data.mock

import com.shadowguarda.velox.core.model.Episode
import com.shadowguarda.velox.core.model.MediaItem
import com.shadowguarda.velox.core.model.StreamQuality
import com.shadowguarda.velox.core.model.SubtitleTrack

/**
 * Built-in open-licensed showcase catalog so Velox works cleanly out of the box
 * before the user configures a custom REST API + CDN endpoint in Settings.
 */
object MockCatalogProvider {
    private const val STREAM_BBB = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/BigBuckBunny.mp4"
    private const val STREAM_SINTEL = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/Sintel.mp4"
    private const val STREAM_TOS = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/TearsOfSteel.mp4"
    private const val STREAM_ED = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ElephantsDream.mp4"
    private const val STREAM_BLAZES = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ForBiggerBlazes.mp4"
    private const val STREAM_ESCAPES = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ForBiggerEscapes.mp4"
    private const val STREAM_HLS_MUX = "https://test-streams.mux.dev/x36xhzz/x36xhzz.m3u8"

    val items: List<MediaItem> = listOf(
        MediaItem(
            id = "sintel-2025",
            title = "Sintel: Horizon",
            synopsis = "A lone wanderer crosses sunlit wastes and frozen peaks in search of a lost companion, uncovering an ancient bond that bends time.",
            posterUrl = "https://upload.wikimedia.org/wikipedia/commons/thumb/8/8f/Sintel_poster.jpg/440px-Sintel_poster.jpg",
            backdropUrl = "https://peach.blender.org/wp-content/uploads/title_anouncement.jpg?x11217",
            year = 2025,
            rating = 8.9,
            format = "Movie",
            genres = listOf("Fantasy", "Adventure", "Animation"),
            cast = listOf("Halina Reijn", "Thom Hoffman", "Colin Levy"),
            durationMinutes = 115,
            accentHex = "#9D4EDD",
            isTrending = true,
            isNew = true,
            streamUrl = STREAM_HLS_MUX,
            qualities = listOf(
                StreamQuality("Auto (HLS)", STREAM_HLS_MUX),
                StreamQuality("1080p MP4", STREAM_SINTEL),
                StreamQuality("720p MP4", STREAM_BLAZES)
            ),
            subtitles = listOf(
                SubtitleTrack("English (CC)", "en", "https://raw.githubusercontent.com/mdn/learning-area/main/html/multimedia-and-embedding/video-and-audio-content/subtitles/vtt/sintel-en.vtt", "text/vtt")
            )
        ),
        MediaItem(
            id = "tears-of-steel",
            title = "Tears of Steel",
            synopsis = "In a neon-soaked future Amsterdam, a squad of fighters and scientists races to rewrite a pivotal memory and stop an autonomous uprising.",
            posterUrl = "https://upload.wikimedia.org/wikipedia/commons/thumb/7/70/Tos-poster.png/440px-Tos-poster.png",
            backdropUrl = "https://mango.blender.org/wp-content/uploads/2013/05/01_thom_celia_bridge.jpg",
            year = 2026,
            rating = 8.6,
            format = "Sci-Fi",
            genres = listOf("Sci-Fi", "Action", "Thriller"),
            cast = listOf("Derek de Lint", "Sergio Hasselbaink", "Rogier Schippers"),
            durationMinutes = 128,
            accentHex = "#00B4D8",
            isTrending = true,
            isNew = false,
            streamUrl = STREAM_TOS,
            qualities = listOf(
                StreamQuality("1080p MP4", STREAM_TOS),
                StreamQuality("HLS Adaptive", STREAM_HLS_MUX)
            )
        ),
        MediaItem(
            id = "big-buck-bunny",
            title = "Springwood Chronicles",
            synopsis = "A gentle giant living in a vibrant woodland sanctuary decides enough is enough when three mischievous forest pranksters cross the line.",
            posterUrl = "https://upload.wikimedia.org/wikipedia/commons/thumb/c/c5/Big_buck_bunny_poster_big.jpg/440px-Big_buck_bunny_poster_big.jpg",
            backdropUrl = "https://peach.blender.org/wp-content/uploads/bbb-splash.png",
            year = 2025,
            rating = 8.4,
            format = "Series",
            genres = listOf("Animation", "Comedy", "Family"),
            cast = listOf("Sacha Goedegebure", "Enrico Valenza", "Nathan Vegdahl"),
            durationMinutes = 24,
            accentHex = "#48CAE4",
            isTrending = true,
            isNew = true,
            streamUrl = STREAM_BBB,
            episodes = listOf(
                Episode(
                    id = "ep-1",
                    number = 1,
                    title = "Quiet Morning in the Glade",
                    synopsis = "Spring arrives early and wakes an unlikely hero.",
                    durationMinutes = 22,
                    thumbnailUrl = "https://peach.blender.org/wp-content/uploads/bbb-splash.png",
                    streamUrl = STREAM_BBB
                ),
                Episode(
                    id = "ep-2",
                    number = 2,
                    title = "The Canopy Chase",
                    synopsis = "An escalating prank turns the whole meadow upside down.",
                    durationMinutes = 24,
                    thumbnailUrl = "https://peach.blender.org/wp-content/uploads/title_anouncement.jpg?x11217",
                    streamUrl = STREAM_BLAZES
                ),
                Episode(
                    id = "ep-3",
                    number = 3,
                    title = "Lanterns Over Dusk",
                    synopsis = "A truce is struck under a glowing twilight sky.",
                    durationMinutes = 26,
                    thumbnailUrl = "https://mango.blender.org/wp-content/uploads/2013/05/01_thom_celia_bridge.jpg",
                    streamUrl = STREAM_ESCAPES
                )
            )
        ),
        MediaItem(
            id = "elephants-dream",
            title = "Echoes of the Machine",
            synopsis = "Two travelers wander an infinite clockwork labyrinth where architecture shifts with every whispered memory.",
            posterUrl = "https://upload.wikimedia.org/wikipedia/commons/thumb/0/0c/ElephantsDreamPoster.jpg/440px-ElephantsDreamPoster.jpg",
            backdropUrl = "https://mango.blender.org/wp-content/uploads/2012/09/tears_of_steel_1080p.jpg",
            year = 2024,
            rating = 8.1,
            format = "Anime",
            genres = listOf("Mystery", "Sci-Fi", "Drama"),
            cast = listOf("Tygo Gernandt", "Cas Jansen"),
            durationMinutes = 42,
            accentHex = "#C77DFF",
            isTrending = false,
            isNew = true,
            streamUrl = STREAM_ED,
            episodes = listOf(
                Episode(
                    id = "ed-1",
                    number = 1,
                    title = "Sector Zero",
                    synopsis = "The gears awaken after a century of silence.",
                    durationMinutes = 24,
                    thumbnailUrl = "https://mango.blender.org/wp-content/uploads/2012/09/tears_of_steel_1080p.jpg",
                    streamUrl = STREAM_ED
                ),
                Episode(
                    id = "ed-2",
                    number = 2,
                    title = "Signal Drift",
                    synopsis = "A phantom broadcast guides them deeper into the spire.",
                    durationMinutes = 24,
                    thumbnailUrl = "https://peach.blender.org/wp-content/uploads/bbb-splash.png",
                    streamUrl = STREAM_SINTEL
                )
            )
        ),
        MediaItem(
            id = "for-bigger-blazes",
            title = "Apex Ignition",
            synopsis = "A high-velocity documentary following nocturnal engineers pushing experimental electric propulsion across desert salt flats.",
            posterUrl = "https://upload.wikimedia.org/wikipedia/commons/thumb/c/c5/Big_buck_bunny_poster_big.jpg/440px-Big_buck_bunny_poster_big.jpg",
            backdropUrl = "https://mango.blender.org/wp-content/uploads/2013/05/01_thom_celia_bridge.jpg",
            year = 2026,
            rating = 8.7,
            format = "Documentary",
            genres = listOf("Documentary", "Action"),
            cast = listOf("Maya Lin", "Devon Brooks"),
            durationMinutes = 58,
            accentHex = "#FF6B6B",
            isTrending = true,
            isNew = true,
            streamUrl = STREAM_BLAZES
        ),
        MediaItem(
            id = "night-escapes",
            title = "Velvet Drift",
            synopsis = "Across coastal mountain passes and monsoon cities, four strangers trade nocturnal stories on a midnight express train.",
            posterUrl = "https://upload.wikimedia.org/wikipedia/commons/thumb/8/8f/Sintel_poster.jpg/440px-Sintel_poster.jpg",
            backdropUrl = "https://peach.blender.org/wp-content/uploads/bbb-splash.png",
            year = 2025,
            rating = 8.2,
            format = "Series",
            genres = listOf("Drama", "Adventure"),
            cast = listOf("Rina Sato", "Kenji Mori"),
            durationMinutes = 46,
            accentHex = "#0096C7",
            isTrending = false,
            isNew = true,
            streamUrl = STREAM_ESCAPES
        ),
        MediaItem(
            id = "cobalt-atlas",
            title = "Cobalt Atlas",
            synopsis = "Deep-sea cartographers chart an uncharted bioluminescent trench while decoding acoustic patterns older than civilization.",
            posterUrl = "https://upload.wikimedia.org/wikipedia/commons/thumb/7/70/Tos-poster.png/440px-Tos-poster.png",
            backdropUrl = "https://mango.blender.org/wp-content/uploads/2012/09/tears_of_steel_1080p.jpg",
            year = 2024,
            rating = 8.5,
            format = "Documentary",
            genres = listOf("Documentary", "Mystery", "Sci-Fi"),
            cast = listOf("Nadia Patel", "Lucas Meyer"),
            durationMinutes = 74,
            accentHex = "#00B4D8",
            isTrending = true,
            isNew = false,
            streamUrl = STREAM_HLS_MUX
        ),
        MediaItem(
            id = "violet-static",
            title = "Violet Static",
            synopsis = "An indie sound designer discovers a hidden cassette archive that predicts fleeting moments of city life 24 hours ahead.",
            posterUrl = "https://upload.wikimedia.org/wikipedia/commons/thumb/0/0c/ElephantsDreamPoster.jpg/440px-ElephantsDreamPoster.jpg",
            backdropUrl = "https://peach.blender.org/wp-content/uploads/title_anouncement.jpg?x11217",
            year = 2026,
            rating = 9.0,
            format = "Anime",
            genres = listOf("Mystery", "Drama", "Fantasy"),
            cast = listOf("Hana Takahashi", "Renji Kuro"),
            durationMinutes = 98,
            accentHex = "#9D4EDD",
            isTrending = true,
            isNew = true,
            streamUrl = STREAM_SINTEL
        )
    )

    val allGenres: List<String> = items.flatMap { it.genres }.distinct().sorted()
    val allFormats: List<String> = items.map { it.format }.distinct().sorted()
    val allYears: List<Int> = items.map { it.year }.distinct().sortedDescending()
}

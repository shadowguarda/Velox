# Velox

A fast, lightweight, open-source Android media catalog & streaming app built with **Kotlin**, **Jetpack Compose**, **Material 3**, **AndroidX Media3 (ExoPlayer)**, **Coil 3**, **Room**, and **Retrofit 2**.

Optimized for mid-range ARM64 Android devices (such as Realme Narzo 50A): low RAM usage, 60fps scrolling, aggressive image & HTTP disk caching, and hardware-accelerated video decoding.

## Key Features

- **AMOLED Liquid Glass UI:** True OLED black (`#000000`) backdrop with subtle hero-tinted ambient radial glow, lightweight translucent glass surfaces (`1.dp` hairline borders, zero heavy GPU blur lag), Purple (`#9D4EDD`) & Electric Blue (`#00B4D8`) accents, and a clean **Light / System Mode toggle**.
- **Dynamic API & CDN Engine:** Configure your **API Base URL**, **CDN Base URL**, and optional **API Key / Bearer Token** at runtime in Settings. Includes a built-in **Test Connection** tool (HTTP status + latency in ms) and an offline **showcase fallback catalog**.
- **Media3 ExoPlayer:** Streams HLS (`.m3u8`), DASH (`.mpd`), and MP4 with external subtitles (`.srt` / `.vtt`), glass overlay controls, ±10s seek, playback speed, quality/subtitle selectors, vertical brightness/volume swipe gestures, and Picture-in-Picture (PiP).
- **Offline Storage:** Room caches catalog metadata, favorites, and continue-watching progress; Preferences DataStore persists API/CDN endpoints, theme, and player defaults.
- **Zero-Cost Open Source Stack:** No paid SDKs, ads, or proprietary trackers.

## Screens

1. **Home / Discover:** Hero snap-fling carousel, Continue Watching rail, Trending, Fresh Arrivals, and genre rails.
2. **Search & Browse:** Debounced real-time search with Genre, Format, and Year filter chips.
3. **Media Detail:** Full backdrop header, metadata badges, synopsis, Play/Resume CTA, Favorites toggle, and episode selector.
4. **Media3 Player:** Custom frosted glass controls, swipe gestures, and PiP.
5. **Library:** Favorites grid and Watch History list with progress bars.
6. **Settings:** API/CDN Source Manager, Connection Tester, Cache Manager (Coil + Room sizes & clear), Theme toggle, and Player defaults.

## Build & Verify

```bash
./gradlew testDebugUnitTest assembleDebug
```

See [API_SPEC.md](API_SPEC.md) for the expected REST API and CDN contract, and [THIRD_PARTY_NOTICES.md](THIRD_PARTY_NOTICES.md) for attributions (`medium-gh/scancore` and `Project-DeepSync/Yugen`).

## License

Licensed under the GNU General Public License v3.0. See [LICENSE](LICENSE).

# Third-Party Notices

Velox adapts design patterns, motion curves, and UI component concepts from the following open-source projects, all of which are licensed under GPL-3.0 or permissive licenses.

## Adapted Reference Repositories

### 1. medium-gh/scancore
- **Repository:** https://github.com/medium-gh/scancore
- **License:** GNU General Public License v3.0 (GPL-3.0)
- **What was adapted:**
  - `src/qml/theme/Motion.qml` → `VeloxMotion.kt`: easing curves (`standard`, `emphasized`, `decelerate`, `accelerate`, `spring`), timing scale, stagger delay capping, and pop-in/pop-out transition philosophy.
  - `src/qml/theme/Theme.qml` → `VeloxTheme.kt` & `GlassSurface.kt`: OLED black (`#000000`) and light palette structure, translucent frosted-glass surface styling without heavy GPU blur passes for smooth 60fps performance on mid-range hardware.

### 2. Project-DeepSync/Yugen
- **Repository:** https://github.com/Project-DeepSync/Yugen
- **License:** GNU General Public License v3.0 (GPL-3.0)
- **What was adapted:**
  - `org.koitharu.kotatsu.main.ui.nav.FloatingNavBar` → `FloatingGlassNavBar.kt`: floating glass pill navigation bar with animated pill expansion, scale feedback, and haptic response.
  - `org.koitharu.kotatsu.home.ui.HomeShelves` → `HomeScreen.kt`: snap-fling hero carousel focus scaling (`0.93f + 0.07f * focus`) and alpha curve (`0.76f + 0.24f * focus`), plus Coil 3 prefetching ahead of horizontal scroll.

## Open-Source Libraries (Zero-Cost Policy)

- **Jetpack Compose, Material 3, Navigation Compose, Lifecycle, Core KTX** — Apache 2.0
- **AndroidX Media3 (ExoPlayer, HLS, DASH, UI, Session)** — Apache 2.0
- **AndroidX Room & DataStore** — Apache 2.0
- **Coil 3 (`coil-compose`, `coil-network-okhttp`)** — Apache 2.0
- **Retrofit 2 & OkHttp 4** — Apache 2.0
- **Kotlinx Coroutines & Kotlinx Serialization** — Apache 2.0
- **JUnit 4** — EPL 1.0

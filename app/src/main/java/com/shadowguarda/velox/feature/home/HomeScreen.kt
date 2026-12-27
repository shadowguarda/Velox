package com.shadowguarda.velox.feature.home

import androidx.compose.foundation.gestures.snapping.SnapPosition
import androidx.compose.foundation.gestures.snapping.rememberSnapFlingBehavior
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil3.SingletonImageLoader
import coil3.request.ImageRequest
import com.shadowguarda.velox.core.data.repository.CatalogRepository
import com.shadowguarda.velox.core.data.repository.HistoryRecord
import com.shadowguarda.velox.core.model.MediaItem
import com.shadowguarda.velox.core.ui.components.AmbientBackdrop
import com.shadowguarda.velox.core.ui.components.ContinueWatchingCard
import com.shadowguarda.velox.core.ui.components.HeroSpotlightCard
import com.shadowguarda.velox.core.ui.components.PosterMediaCard
import com.shadowguarda.velox.core.ui.components.SectionHeader
import com.shadowguarda.velox.core.ui.components.VeloxPillBadge
import com.shadowguarda.velox.core.ui.components.parseHexColor
import com.shadowguarda.velox.core.ui.theme.LocalVeloxGlass
import com.shadowguarda.velox.core.ui.theme.VeloxPalette
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.launch
import kotlin.math.abs

/**
 * Home / Discover screen combining scancore's OLED ambient aesthetic with
 * Project-DeepSync/Yugen's snap-fling hero carousel and Coil 3 scroll prefetching.
 */
@Composable
fun HomeScreen(
    repository: CatalogRepository,
    onOpenDetail: (String) -> Unit,
    onPlayMedia: (String, String?) -> Unit,
    onOpenSearch: () -> Unit
) {
    val tokens = LocalVeloxGlass.current
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var items by remember { mutableStateOf<List<MediaItem>>(emptyList()) }
    var sourceLabel by remember { mutableStateOf("Loading...") }
    var isLoading by remember { mutableStateOf(true) }
    val history by repository.observeWatchHistory().collectAsState(initial = emptyList())

    fun reload() {
        scope.launch {
            isLoading = true
            val res = repository.loadCatalog()
            items = res.items
            sourceLabel = res.sourceLabel
            isLoading = false
        }
    }

    LaunchedEffect(Unit) { reload() }

    val heroItems = remember(items) { items.filter { it.isTrending }.ifEmpty { items.take(4) } }
    val trendingItems = remember(items) { items.filter { it.isTrending } }
    val newReleases = remember(items) { items.filter { it.isNew } }
    val sciFiAndMystery = remember(items) {
        items.filter { it.genres.any { g -> g.equals("Sci-Fi", true) || g.equals("Mystery", true) } }
    }

    val heroListState = rememberLazyListState()
    val heroSnap = rememberSnapFlingBehavior(lazyListState = heroListState, snapPosition = SnapPosition.Start)
    val activeHeroIndex by remember {
        derivedStateOf { heroListState.firstVisibleItemIndex.coerceIn(0, (heroItems.size - 1).coerceAtLeast(0)) }
    }
    val activeGlowColor = remember(heroItems, activeHeroIndex) {
        parseHexColor(heroItems.getOrNull(activeHeroIndex)?.accentHex, VeloxPalette.Purple)
    }

    // Prefetch upcoming poster images ahead of scroll (adapted from Yugen HomeShelves.kt)
    val trendingRowState = rememberLazyListState()
    LaunchedEffect(trendingRowState, trendingItems) {
        snapshotFlow { trendingRowState.firstVisibleItemIndex }
            .distinctUntilChanged()
            .collect { first ->
                val loader = SingletonImageLoader.get(context)
                for (i in first + 2..first + 4) {
                    val next = trendingItems.getOrNull(i) ?: break
                    loader.enqueue(ImageRequest.Builder(context).data(next.posterUrl).build())
                }
            }
    }

    val screenWidth = LocalConfiguration.current.screenWidthDp.dp
    val heroCardWidth = (screenWidth - 44.dp).coerceAtLeast(280.dp)

    AmbientBackdrop(glowColor = activeGlowColor) {
        if (isLoading && items.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = tokens.accentPrimary)
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(bottom = 112.dp),
                verticalArrangement = Arrangement.spacedBy(22.dp)
            ) {
                item(key = "header") {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .statusBarsPadding()
                            .padding(horizontal = 16.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "Velox",
                                color = tokens.textPrimary,
                                style = MaterialTheme.typography.displaySmall.copy(fontWeight = FontWeight.ExtraBold)
                            )
                            Text(
                                text = "Discover & Stream",
                                color = tokens.textMuted,
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                        VeloxPillBadge(
                            text = sourceLabel.uppercase(),
                            tint = if (sourceLabel == "Live API") VeloxPalette.ElectricBlue else tokens.accentPrimary
                        )
                    }
                }

                if (heroItems.isNotEmpty()) {
                    item(key = "hero_carousel") {
                        LazyRow(
                            state = heroListState,
                            flingBehavior = heroSnap,
                            contentPadding = PaddingValues(horizontal = 16.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            itemsIndexed(heroItems, key = { _, it -> "hero_${it.id}" }) { index, item ->
                                val offset by remember {
                                    derivedStateOf {
                                        val raw = index - heroListState.firstVisibleItemIndex -
                                            (heroListState.firstVisibleItemScrollOffset / 900f)
                                        raw
                                    }
                                }
                                val focus = (1f - abs(offset)).coerceIn(0f, 1f)
                                HeroSpotlightCard(
                                    item = item,
                                    onOpenDetail = { onOpenDetail(item.id) },
                                    onPlayNow = { onPlayMedia(item.id, item.episodes.firstOrNull()?.id) },
                                    modifier = Modifier
                                        .width(heroCardWidth)
                                        .graphicsLayer {
                                            // Yugen HomeShelves.kt hero focus physics
                                            val s = 0.93f + 0.07f * focus
                                            scaleX = s
                                            scaleY = s
                                            alpha = 0.76f + 0.24f * focus
                                        }
                                )
                            }
                        }
                    }
                }

                if (history.isNotEmpty()) {
                    item(key = "continue_watching") {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            SectionHeader(
                                title = "Continue Watching",
                                subtitle = "Pick up right where you left off"
                            )
                            LazyRow(
                                contentPadding = PaddingValues(horizontal = 16.dp),
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                items(history, key = { "cw_${it.item.id}" }) { record: HistoryRecord ->
                                    ContinueWatchingCard(
                                        item = record.item,
                                        progress = record.progress.progress,
                                        episodeLabel = record.progress.episodeLabel,
                                        onClick = { onPlayMedia(record.item.id, record.progress.episodeId) }
                                    )
                                }
                            }
                        }
                    }
                }

                if (trendingItems.isNotEmpty()) {
                    item(key = "trending_rail") {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            SectionHeader(
                                title = "Trending Now",
                                action = {
                                    TextButton(onClick = onOpenSearch) {
                                        Text("See all", color = tokens.accentSecondary)
                                    }
                                }
                            )
                            LazyRow(
                                state = trendingRowState,
                                contentPadding = PaddingValues(horizontal = 16.dp),
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                items(trendingItems, key = { "tr_${it.id}" }) { item ->
                                    PosterMediaCard(
                                        item = item,
                                        onClick = { onOpenDetail(item.id) }
                                    )
                                }
                            }
                        }
                    }
                }

                if (newReleases.isNotEmpty()) {
                    item(key = "new_rail") {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            SectionHeader(
                                title = "Fresh Arrivals",
                                subtitle = "Latest additions to your catalog"
                            )
                            LazyRow(
                                contentPadding = PaddingValues(horizontal = 16.dp),
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                items(newReleases, key = { "new_${it.id}" }) { item ->
                                    PosterMediaCard(
                                        item = item,
                                        onClick = { onOpenDetail(item.id) }
                                    )
                                }
                            }
                        }
                    }
                }

                if (sciFiAndMystery.isNotEmpty()) {
                    item(key = "genre_rail") {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            SectionHeader(
                                title = "Sci-Fi & Mystery",
                                subtitle = "Curated nocturnal picks"
                            )
                            LazyRow(
                                contentPadding = PaddingValues(horizontal = 16.dp),
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                items(sciFiAndMystery, key = { "sf_${it.id}" }) { item ->
                                    PosterMediaCard(
                                        item = item,
                                        onClick = { onOpenDetail(item.id) }
                                    )
                                }
                            }
                        }
                    }
                }

                item { Spacer(modifier = Modifier.height(12.dp)) }
            }
        }
    }
}

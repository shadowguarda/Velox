package com.shadowguarda.velox.feature.library

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.shadowguarda.velox.core.data.repository.CatalogRepository
import com.shadowguarda.velox.core.data.repository.HistoryRecord
import com.shadowguarda.velox.core.ui.components.AmbientBackdrop
import com.shadowguarda.velox.core.ui.components.EmptyStateView
import com.shadowguarda.velox.core.ui.components.PosterMediaCard
import com.shadowguarda.velox.core.ui.components.VeloxAsyncImage
import com.shadowguarda.velox.core.ui.components.parseHexColor
import com.shadowguarda.velox.core.ui.theme.GlassCard
import com.shadowguarda.velox.core.ui.theme.LocalVeloxGlass
import com.shadowguarda.velox.core.ui.theme.VeloxPalette

@Composable
fun LibraryScreen(
    repository: CatalogRepository,
    onOpenDetail: (String) -> Unit,
    onPlayMedia: (String, String?) -> Unit
) {
    val tokens = LocalVeloxGlass.current
    var selectedTab by remember { mutableIntStateOf(0) }
    val favorites by repository.observeFavorites().collectAsState(initial = emptyList())
    val history by repository.observeWatchHistory().collectAsState(initial = emptyList())

    AmbientBackdrop(glowColor = VeloxPalette.Purple) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "Library",
                    color = tokens.textPrimary,
                    style = MaterialTheme.typography.headlineMedium
                )
                Row(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(tokens.glassFill)
                        .border(1.dp, tokens.glassBorder, CircleShape)
                        .padding(4.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    listOf("Favorites (${favorites.size})", "History (${history.size})").forEachIndexed { idx, label ->
                        val active = selectedTab == idx
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(CircleShape)
                                .then(
                                    if (active) {
                                        Modifier.background(
                                            Brush.horizontalGradient(
                                                listOf(tokens.accentPrimary, tokens.accentSecondary)
                                            )
                                        )
                                    } else Modifier
                                )
                                .clickable { selectedTab = idx }
                                .padding(vertical = 9.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = label,
                                color = if (active) Color.White else tokens.textSecondary,
                                style = MaterialTheme.typography.labelMedium
                            )
                        }
                    }
                }
            }

            if (selectedTab == 0) {
                if (favorites.isEmpty()) {
                    EmptyStateView(
                        title = "No favorites yet",
                        message = "Bookmark movies, series, or anime to find them here offline."
                    )
                } else {
                    LazyVerticalGrid(
                        columns = GridCells.Adaptive(minSize = 112.dp),
                        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 112.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        items(favorites, key = { it.id }) { item ->
                            PosterMediaCard(
                                item = item,
                                onClick = { onOpenDetail(item.id) },
                                modifier = Modifier.fillMaxWidth(),
                                cardWidth = 140.dp
                            )
                        }
                    }
                }
            } else {
                if (history.isEmpty()) {
                    EmptyStateView(
                        title = "Watch history is empty",
                        message = "Start watching any title and Velox will track your progress automatically."
                    )
                } else {
                    LazyColumn(
                        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 112.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        items(history, key = { "hist_${it.item.id}" }) { record: HistoryRecord ->
                            val accent = parseHexColor(record.item.accentHex, VeloxPalette.ElectricBlue)
                            GlassCard(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { onPlayMedia(record.item.id, record.progress.episodeId) },
                                shape = RoundedCornerShape(18.dp)
                            ) {
                                Row(
                                    modifier = Modifier.padding(10.dp),
                                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .width(116.dp)
                                            .aspectRatio(16f / 9f)
                                            .clip(RoundedCornerShape(12.dp))
                                    ) {
                                        VeloxAsyncImage(
                                            url = record.item.backdropUrl,
                                            contentDescription = record.item.title,
                                            accentFallback = accent,
                                            modifier = Modifier.fillMaxSize()
                                        )
                                        Box(
                                            modifier = Modifier
                                                .align(Alignment.BottomStart)
                                                .fillMaxWidth()
                                                .height(3.dp)
                                                .background(Color(0x55FFFFFF))
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .fillMaxWidth(record.progress.progress.coerceIn(0.03f, 1f))
                                                    .height(3.dp)
                                                    .background(
                                                        Brush.horizontalGradient(
                                                            listOf(tokens.accentPrimary, tokens.accentSecondary)
                                                        )
                                                    )
                                            )
                                        }
                                    }
                                    Column(
                                        modifier = Modifier.weight(1f),
                                        verticalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Text(
                                            text = record.item.title,
                                            color = tokens.textPrimary,
                                            style = MaterialTheme.typography.titleMedium,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = record.progress.episodeLabel,
                                            color = tokens.textMuted,
                                            style = MaterialTheme.typography.bodySmall,
                                            maxLines = 1
                                        )
                                        Spacer(modifier = Modifier.height(2.dp))
                                        Text(
                                            text = "${(record.progress.progress * 100).toInt()}% watched",
                                            color = tokens.accentSecondary,
                                            style = MaterialTheme.typography.labelSmall
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

package com.shadowguarda.velox.feature.detail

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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.shadowguarda.velox.core.data.repository.CatalogRepository
import com.shadowguarda.velox.core.model.Episode
import com.shadowguarda.velox.core.model.MediaItem
import com.shadowguarda.velox.core.ui.components.AmbientBackdrop
import com.shadowguarda.velox.core.ui.components.VeloxAsyncImage
import com.shadowguarda.velox.core.ui.components.VeloxPillBadge
import com.shadowguarda.velox.core.ui.components.parseHexColor
import com.shadowguarda.velox.core.ui.theme.GlassCard
import com.shadowguarda.velox.core.ui.theme.LocalVeloxGlass
import com.shadowguarda.velox.core.ui.theme.VeloxPalette
import kotlinx.coroutines.launch

@Composable
fun DetailScreen(
    mediaId: String,
    repository: CatalogRepository,
    onBack: () -> Unit,
    onPlay: (String, String?) -> Unit
) {
    val tokens = LocalVeloxGlass.current
    val haptics = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()

    var item by remember { mutableStateOf<MediaItem?>(null) }
    var isLoading by remember { mutableStateOf(true) }
    val isFavorite by repository.observeIsFavorite(mediaId).collectAsState(initial = false)

    LaunchedEffect(mediaId) {
        isLoading = true
        item = repository.getMediaDetail(mediaId)
        isLoading = false
    }

    val current = item
    val accent = remember(current?.accentHex) { parseHexColor(current?.accentHex, VeloxPalette.Purple) }

    AmbientBackdrop(glowColor = accent) {
        if (isLoading || current == null) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = tokens.accentPrimary)
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(bottom = 40.dp)
            ) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(310.dp)
                    ) {
                        VeloxAsyncImage(
                            url = current.backdropUrl,
                            contentDescription = current.title,
                            accentFallback = accent,
                            modifier = Modifier.fillMaxSize()
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.verticalGradient(
                                        0.0f to Color(0x66000000),
                                        0.55f to Color.Transparent,
                                        1.0f to tokens.background
                                    )
                                )
                        )
                        Box(
                            modifier = Modifier
                                .statusBarsPadding()
                                .padding(16.dp)
                                .size(42.dp)
                                .clip(CircleShape)
                                .background(Color(0x99000000))
                                .border(1.dp, Color(0x44FFFFFF), CircleShape)
                                .clickable { onBack() },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                contentDescription = "Back",
                                tint = Color.White
                            )
                        }
                    }
                }

                item {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Text(
                            text = current.title,
                            color = tokens.textPrimary,
                            style = MaterialTheme.typography.displaySmall
                        )
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            VeloxPillBadge(text = current.format.uppercase(), tint = accent)
                            VeloxPillBadge(
                                text = "${current.year}",
                                tint = tokens.glassFillStrong,
                                textColor = tokens.textPrimary
                            )
                            VeloxPillBadge(
                                text = "${current.durationMinutes} min",
                                tint = tokens.glassFillStrong,
                                textColor = tokens.textPrimary
                            )
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(3.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Star,
                                    contentDescription = null,
                                    tint = Color(0xFFFBBF24),
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = String.format("%.1f", current.rating),
                                    color = tokens.textPrimary,
                                    style = MaterialTheme.typography.labelMedium
                                )
                            }
                        }

                        // Play / Resume + Favorite actions
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(50.dp)
                                    .clip(RoundedCornerShape(18.dp))
                                    .background(
                                        Brush.horizontalGradient(
                                            listOf(tokens.accentPrimary, tokens.accentSecondary)
                                        )
                                    )
                                    .clickable {
                                        haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                        onPlay(current.id, current.episodes.firstOrNull()?.id)
                                    },
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.PlayArrow,
                                    contentDescription = "Play",
                                    tint = Color.White,
                                    modifier = Modifier.size(22.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = if (current.episodes.isNotEmpty()) "Play Ep 1" else "Play Now",
                                    color = Color.White,
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                                )
                            }
                            Box(
                                modifier = Modifier
                                    .size(50.dp)
                                    .clip(RoundedCornerShape(18.dp))
                                    .background(tokens.glassFillStrong)
                                    .border(1.dp, tokens.glassBorder, RoundedCornerShape(18.dp))
                                    .clickable {
                                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        scope.launch {
                                            repository.toggleFavorite(current, isFavorite)
                                        }
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = if (isFavorite) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                                    contentDescription = "Favorite",
                                    tint = if (isFavorite) tokens.accentSecondary else tokens.textPrimary
                                )
                            }
                        }

                        if (current.genres.isNotEmpty()) {
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                items(current.genres) { genre ->
                                    Box(
                                        modifier = Modifier
                                            .clip(CircleShape)
                                            .background(tokens.glassFill)
                                            .border(1.dp, tokens.glassBorder, CircleShape)
                                            .padding(horizontal = 12.dp, vertical = 5.dp)
                                    ) {
                                        Text(
                                            text = genre,
                                            color = tokens.textSecondary,
                                            style = MaterialTheme.typography.labelMedium
                                        )
                                    }
                                }
                            }
                        }

                        Text(
                            text = current.synopsis,
                            color = tokens.textSecondary,
                            style = MaterialTheme.typography.bodyMedium
                        )

                        if (current.cast.isNotEmpty()) {
                            Text(
                                text = "Cast: ${current.cast.joinToString(", ")}",
                                color = tokens.textMuted,
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                    }
                }

                if (current.episodes.isNotEmpty()) {
                    item {
                        Spacer(modifier = Modifier.height(24.dp))
                        Text(
                            text = "Episodes",
                            color = tokens.textPrimary,
                            style = MaterialTheme.typography.titleLarge,
                            modifier = Modifier.padding(horizontal = 16.dp)
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                    }
                    items(current.episodes, key = { it.id }) { ep: Episode ->
                        GlassCard(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 5.dp)
                                .clickable { onPlay(current.id, ep.id) },
                            shape = RoundedCornerShape(16.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(10.dp),
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .width(104.dp)
                                        .aspectRatio(16f / 9f)
                                        .clip(RoundedCornerShape(10.dp))
                                ) {
                                    VeloxAsyncImage(
                                        url = ep.thumbnailUrl.ifBlank { current.backdropUrl },
                                        contentDescription = ep.title,
                                        accentFallback = accent,
                                        modifier = Modifier.fillMaxSize()
                                    )
                                }
                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(3.dp)
                                ) {
                                    Text(
                                        text = "E${ep.number} • ${ep.title}",
                                        color = tokens.textPrimary,
                                        style = MaterialTheme.typography.titleMedium,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = ep.synopsis,
                                        color = tokens.textMuted,
                                        style = MaterialTheme.typography.bodySmall,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                Text(
                                    text = "${ep.durationMinutes}m",
                                    color = tokens.accentSecondary,
                                    style = MaterialTheme.typography.labelMedium
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

package com.shadowguarda.velox.feature.search

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.unit.dp
import com.shadowguarda.velox.core.data.mock.MockCatalogProvider
import com.shadowguarda.velox.core.data.repository.CatalogRepository
import com.shadowguarda.velox.core.model.MediaItem
import com.shadowguarda.velox.core.ui.components.AmbientBackdrop
import com.shadowguarda.velox.core.ui.components.EmptyStateView
import com.shadowguarda.velox.core.ui.components.PosterMediaCard
import com.shadowguarda.velox.core.ui.theme.LocalVeloxGlass
import com.shadowguarda.velox.core.ui.theme.VeloxPalette
import com.shadowguarda.velox.core.ui.theme.veloxGlass
import kotlinx.coroutines.delay

@Composable
fun SearchScreen(
    repository: CatalogRepository,
    onOpenDetail: (String) -> Unit
) {
    val tokens = LocalVeloxGlass.current
    var query by remember { mutableStateOf("") }
    var selectedGenre by remember { mutableStateOf<String?>(null) }
    var selectedFormat by remember { mutableStateOf<String?>(null) }
    var selectedYear by remember { mutableStateOf<Int?>(null) }
    var rawResults by remember { mutableStateOf<List<MediaItem>>(emptyList()) }

    // Debounced real-time search
    LaunchedEffect(query) {
        delay(220)
        rawResults = repository.searchCatalog(query)
    }

    val filteredResults = remember(rawResults, selectedGenre, selectedFormat, selectedYear) {
        rawResults.filter { item ->
            val genreOk = selectedGenre == null || item.genres.any { it.equals(selectedGenre, true) }
            val formatOk = selectedFormat == null || item.format.equals(selectedFormat, true)
            val yearOk = selectedYear == null || item.year == selectedYear
            genreOk && formatOk && yearOk
        }
    }

    AmbientBackdrop(glowColor = VeloxPalette.ElectricBlue) {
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
                    text = "Explore",
                    color = tokens.textPrimary,
                    style = MaterialTheme.typography.headlineMedium
                )
                // Glass search bar
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .veloxGlass(shape = RoundedCornerShape(18.dp), strong = true)
                        .padding(horizontal = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Search,
                        contentDescription = "Search",
                        tint = tokens.textSecondary,
                        modifier = Modifier.size(20.dp)
                    )
                    Box(modifier = Modifier.weight(1f)) {
                        if (query.isEmpty()) {
                            Text(
                                text = "Search titles, genres, formats...",
                                color = tokens.textMuted,
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }
                        BasicTextField(
                            value = query,
                            onValueChange = { query = it },
                            singleLine = true,
                            textStyle = MaterialTheme.typography.bodyMedium.copy(color = tokens.textPrimary),
                            cursorBrush = SolidColor(tokens.accentSecondary),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                    if (query.isNotEmpty()) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Clear",
                            tint = tokens.textSecondary,
                            modifier = Modifier
                                .size(20.dp)
                                .clickable { query = "" }
                        )
                    }
                }
            }

            // Filter chips (Genre, Format, Year)
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                item {
                    FilterChipPill(
                        label = "All",
                        selected = selectedGenre == null && selectedFormat == null && selectedYear == null,
                        onClick = {
                            selectedGenre = null
                            selectedFormat = null
                            selectedYear = null
                        }
                    )
                }
                items(MockCatalogProvider.allFormats) { fmt ->
                    FilterChipPill(
                        label = fmt,
                        selected = selectedFormat == fmt,
                        onClick = { selectedFormat = if (selectedFormat == fmt) null else fmt }
                    )
                }
                items(MockCatalogProvider.allGenres) { genre ->
                    FilterChipPill(
                        label = genre,
                        selected = selectedGenre == genre,
                        onClick = { selectedGenre = if (selectedGenre == genre) null else genre }
                    )
                }
                items(MockCatalogProvider.allYears) { year ->
                    FilterChipPill(
                        label = year.toString(),
                        selected = selectedYear == year,
                        onClick = { selectedYear = if (selectedYear == year) null else year }
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            if (filteredResults.isEmpty()) {
                EmptyStateView(
                    title = "No matches found",
                    message = "Try adjusting your search query or clearing active filters."
                )
            } else {
                LazyVerticalGrid(
                    columns = GridCells.Adaptive(minSize = 112.dp),
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 112.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(filteredResults, key = { it.id }) { item ->
                        PosterMediaCard(
                            item = item,
                            onClick = { onOpenDetail(item.id) },
                            modifier = Modifier.fillMaxWidth(),
                            cardWidth = 140.dp
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun FilterChipPill(
    label: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    val tokens = LocalVeloxGlass.current
    Box(
        modifier = Modifier
            .clip(CircleShape)
            .then(
                if (selected) {
                    Modifier.background(
                        Brush.horizontalGradient(listOf(tokens.accentPrimary, tokens.accentSecondary))
                    )
                } else {
                    Modifier
                        .background(tokens.glassFill)
                        .border(1.dp, tokens.glassBorder, CircleShape)
                }
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 7.dp)
    ) {
        Text(
            text = label,
            color = if (selected) Color.White else tokens.textSecondary,
            style = MaterialTheme.typography.labelMedium
        )
    }
}

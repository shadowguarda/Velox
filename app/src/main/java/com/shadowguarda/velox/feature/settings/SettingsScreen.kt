package com.shadowguarda.velox.feature.settings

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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.NetworkCheck
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import coil3.SingletonImageLoader
import com.shadowguarda.velox.core.data.prefs.VeloxSettings
import com.shadowguarda.velox.core.di.AppContainer
import com.shadowguarda.velox.core.model.ConnectionTestResult
import com.shadowguarda.velox.core.ui.components.AmbientBackdrop
import com.shadowguarda.velox.core.ui.theme.GlassCard
import com.shadowguarda.velox.core.ui.theme.LocalVeloxGlass
import com.shadowguarda.velox.core.ui.theme.ThemeMode
import com.shadowguarda.velox.core.ui.theme.VeloxPalette
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
fun SettingsScreen(
    container: AppContainer,
    settings: VeloxSettings
) {
    val tokens = LocalVeloxGlass.current
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var apiBaseUrl by remember(settings.apiBaseUrl) { mutableStateOf(settings.apiBaseUrl) }
    var cdnBaseUrl by remember(settings.cdnBaseUrl) { mutableStateOf(settings.cdnBaseUrl) }
    var apiKey by remember(settings.apiKey) { mutableStateOf(settings.apiKey) }
    var savedBanner by remember { mutableStateOf<String?>(null) }

    var testing by remember { mutableStateOf(false) }
    var testResult by remember { mutableStateOf<ConnectionTestResult?>(null) }

    var imageCacheBytes by remember { mutableLongStateOf(0L) }
    var dbSizeBytes by remember { mutableLongStateOf(0L) }

    var speed by remember(settings.defaultPlaybackSpeed) { mutableFloatStateOf(settings.defaultPlaybackSpeed) }
    var autoPlay by remember(settings.autoPlayNext) { mutableStateOf(settings.autoPlayNext) }
    var hwDecode by remember(settings.hardwareDecoding) { mutableStateOf(settings.hardwareDecoding) }

    suspend fun refreshSizes() {
        withContext(Dispatchers.IO) {
            imageCacheBytes = container.getFolderSizeBytes(container.coilCacheDir)
            dbSizeBytes = container.getRoomDbSizeBytes()
        }
    }

    LaunchedEffect(Unit) { refreshSizes() }

    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = tokens.accentSecondary,
        unfocusedBorderColor = tokens.glassBorder,
        focusedTextColor = tokens.textPrimary,
        unfocusedTextColor = tokens.textPrimary,
        focusedLabelColor = tokens.accentSecondary,
        unfocusedLabelColor = tokens.textMuted,
        cursorColor = tokens.accentSecondary
    )

    AmbientBackdrop(glowColor = tokens.accentSecondary) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 120.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Text(
                    text = "Settings",
                    color = tokens.textPrimary,
                    style = MaterialTheme.typography.headlineMedium
                )
            }

            // Runtime API & CDN Source Manager
            item {
                GlassCard(shape = RoundedCornerShape(22.dp)) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = "API & CDN Source Manager",
                            color = tokens.textPrimary,
                            style = MaterialTheme.typography.titleMedium
                        )
                        Text(
                            text = "Connect any custom REST API & CDN at runtime. Leave blank to use the built-in showcase catalog.",
                            color = tokens.textMuted,
                            style = MaterialTheme.typography.bodySmall
                        )
                        OutlinedTextField(
                            value = apiBaseUrl,
                            onValueChange = { apiBaseUrl = it },
                            label = { Text("API Base URL") },
                            placeholder = { Text("https://api.example.com/v1") },
                            singleLine = true,
                            colors = fieldColors,
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = cdnBaseUrl,
                            onValueChange = { cdnBaseUrl = it },
                            label = { Text("CDN Base URL") },
                            placeholder = { Text("https://cdn.example.com") },
                            singleLine = true,
                            colors = fieldColors,
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = apiKey,
                            onValueChange = { apiKey = it },
                            label = { Text("API Key / Bearer Token (optional)") },
                            singleLine = true,
                            visualTransformation = PasswordVisualTransformation(),
                            colors = fieldColors,
                            modifier = Modifier.fillMaxWidth()
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(44.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(
                                        Brush.horizontalGradient(
                                            listOf(tokens.accentPrimary, tokens.accentSecondary)
                                        )
                                    )
                                    .clickable {
                                        scope.launch {
                                            container.preferences.updateSourceConfig(apiBaseUrl, cdnBaseUrl, apiKey)
                                            savedBanner = "Source settings saved"
                                        }
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "Save Config",
                                    color = Color.White,
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold)
                                )
                            }
                            Row(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(44.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(tokens.glassFillStrong)
                                    .border(1.dp, tokens.glassBorder, RoundedCornerShape(14.dp))
                                    .clickable(enabled = !testing) {
                                        scope.launch {
                                            testing = true
                                            testResult = container.connectionTester.test(apiBaseUrl, apiKey)
                                            testing = false
                                        }
                                    },
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                if (testing) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(16.dp),
                                        strokeWidth = 2.dp,
                                        color = tokens.accentSecondary
                                    )
                                } else {
                                    Icon(
                                        imageVector = Icons.Rounded.NetworkCheck,
                                        contentDescription = "Test",
                                        tint = tokens.textPrimary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.size(6.dp))
                                    Text(
                                        text = "Test Connection",
                                        color = tokens.textPrimary,
                                        style = MaterialTheme.typography.labelMedium
                                    )
                                }
                            }
                        }

                        testResult?.let { res ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(
                                        if (res.success) VeloxPalette.Success.copy(alpha = 0.14f)
                                        else VeloxPalette.Danger.copy(alpha = 0.14f)
                                    )
                                    .padding(horizontal = 12.dp, vertical = 9.dp),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = if (res.success) Icons.Rounded.CheckCircle else Icons.Rounded.ErrorOutline,
                                    contentDescription = null,
                                    tint = if (res.success) VeloxPalette.Success else VeloxPalette.Danger,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = res.message,
                                    color = tokens.textPrimary,
                                    style = MaterialTheme.typography.bodySmall
                                )
                            }
                        }
                        savedBanner?.let {
                            Text(text = it, color = VeloxPalette.Success, style = MaterialTheme.typography.labelSmall)
                        }
                    }
                }
            }

            // Theme Toggle
            item {
                GlassCard(shape = RoundedCornerShape(22.dp)) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = "Appearance",
                            color = tokens.textPrimary,
                            style = MaterialTheme.typography.titleMedium
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            ThemeMode.entries.forEach { mode ->
                                val selected = settings.themeMode == mode
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(CircleShape)
                                        .then(
                                            if (selected) {
                                                Modifier.background(
                                                    Brush.horizontalGradient(
                                                        listOf(tokens.accentPrimary, tokens.accentSecondary)
                                                    )
                                                )
                                            } else {
                                                Modifier
                                                    .background(tokens.glassFill)
                                                    .border(1.dp, tokens.glassBorder, CircleShape)
                                            }
                                        )
                                        .clickable {
                                            scope.launch { container.preferences.updateThemeMode(mode) }
                                        }
                                        .padding(vertical = 10.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = mode.label,
                                        color = if (selected) Color.White else tokens.textSecondary,
                                        style = MaterialTheme.typography.labelMedium
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Player Defaults
            item {
                GlassCard(shape = RoundedCornerShape(22.dp)) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = "Player Defaults",
                            color = tokens.textPrimary,
                            style = MaterialTheme.typography.titleMedium
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Hardware Video Decoding", color = tokens.textPrimary, style = MaterialTheme.typography.bodyMedium)
                                Text("Recommended for mid-range ARM64 chips", color = tokens.textMuted, style = MaterialTheme.typography.bodySmall)
                            }
                            Switch(
                                checked = hwDecode,
                                onCheckedChange = {
                                    hwDecode = it
                                    scope.launch { container.preferences.updatePlayerDefaults(speed, autoPlay, it) }
                                },
                                colors = SwitchDefaults.colors(checkedTrackColor = tokens.accentPrimary)
                            )
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Auto-play Next Episode", color = tokens.textPrimary, style = MaterialTheme.typography.bodyMedium)
                                Text("Continuously stream episodic catalogs", color = tokens.textMuted, style = MaterialTheme.typography.bodySmall)
                            }
                            Switch(
                                checked = autoPlay,
                                onCheckedChange = {
                                    autoPlay = it
                                    scope.launch { container.preferences.updatePlayerDefaults(speed, it, hwDecode) }
                                },
                                colors = SwitchDefaults.colors(checkedTrackColor = tokens.accentPrimary)
                            )
                        }
                    }
                }
            }

            // Cache Manager (Coil + Room)
            item {
                GlassCard(shape = RoundedCornerShape(22.dp)) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = "Cache Manager",
                            color = tokens.textPrimary,
                            style = MaterialTheme.typography.titleMedium
                        )
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Image Disk Cache (Coil 3)", color = tokens.textSecondary, style = MaterialTheme.typography.bodyMedium)
                            Text(formatBytes(imageCacheBytes), color = tokens.accentSecondary, style = MaterialTheme.typography.labelMedium)
                        }
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Catalog & History DB (Room)", color = tokens.textSecondary, style = MaterialTheme.typography.bodyMedium)
                            Text(formatBytes(dbSizeBytes), color = tokens.accentSecondary, style = MaterialTheme.typography.labelMedium)
                        }
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(44.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(VeloxPalette.Danger.copy(alpha = 0.16f))
                                .border(1.dp, VeloxPalette.Danger.copy(alpha = 0.4f), RoundedCornerShape(14.dp))
                                .clickable {
                                    scope.launch {
                                        withContext(Dispatchers.IO) {
                                            SingletonImageLoader.get(context).memoryCache?.clear()
                                            container.coilCacheDir.deleteRecursively()
                                            container.clearHttpCache()
                                            container.repository.clearCatalogCache()
                                        }
                                        refreshSizes()
                                        savedBanner = "Cache cleared"
                                    }
                                },
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.DeleteOutline,
                                contentDescription = "Clear cache",
                                tint = VeloxPalette.Danger,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.size(6.dp))
                            Text(
                                text = "Clear Image & Catalog Cache",
                                color = VeloxPalette.Danger,
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold)
                            )
                        }
                    }
                }
            }
        }
    }
}

private fun formatBytes(bytes: Long): String {
    if (bytes < 1024L) return "$bytes B"
    val kb = bytes / 1024.0
    if (kb < 1024.0) return String.format("%.1f KB", kb)
    val mb = kb / 1024.0
    return String.format("%.1f MB", mb)
}

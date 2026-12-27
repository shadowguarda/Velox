package com.shadowguarda.velox.core.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.shadowguarda.velox.core.ui.theme.LocalVeloxGlass
import com.shadowguarda.velox.core.ui.theme.VeloxMotion
import com.shadowguarda.velox.core.ui.theme.veloxGlass

data class VeloxNavItem(
    val route: String,
    val label: String,
    val icon: ImageVector,
    val selectedIcon: ImageVector = icon
)

/**
 * Floating frosted-glass bottom navigation pill adapted from
 * Project-DeepSync/Yugen (org.koitharu.kotatsu.main.ui.nav.FloatingNavBar, GPL-3.0).
 * Uses spring-animated pill expansion, subtle scale feedback, and crisp haptics.
 */
@Composable
fun FloatingGlassNavBar(
    items: List<VeloxNavItem>,
    selectedRoute: String,
    onSelect: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val tokens = LocalVeloxGlass.current
    val haptics = LocalHapticFeedback.current
    val pillShape = RoundedCornerShape(32.dp)

    Box(
        modifier = modifier
            .navigationBarsPadding()
            .padding(horizontal = 20.dp, vertical = 12.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(
            modifier = Modifier
                .shadow(
                    elevation = if (tokens.isDark) 18.dp else 12.dp,
                    shape = pillShape,
                    ambientColor = tokens.accentPrimary.copy(alpha = 0.25f),
                    spotColor = Color.Black.copy(alpha = 0.5f)
                )
                .veloxGlass(
                    shape = pillShape,
                    strong = true,
                    tint = if (tokens.isDark) Color(0xCC111116) else Color(0xEBFFFFFF)
                )
                .padding(horizontal = 8.dp, vertical = 7.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            items.forEach { item ->
                val isSelected = selectedRoute == item.route
                val scale by animateFloatAsState(
                    targetValue = if (isSelected) 1.04f else 0.96f,
                    animationSpec = VeloxMotion.bouncySpring(),
                    label = "navScale"
                )
                val contentColor by animateColorAsState(
                    targetValue = if (isSelected) {
                        if (tokens.isDark) Color.White else tokens.accentPrimary
                    } else {
                        tokens.textSecondary
                    },
                    animationSpec = tween(VeloxMotion.FAST_MS),
                    label = "navColor"
                )
                val horizontalPad by animateDpAsState(
                    targetValue = if (isSelected) 16.dp else 12.dp,
                    animationSpec = VeloxMotion.snappySpring(),
                    label = "navPad"
                )
                val interactionSource = remember { MutableInteractionSource() }

                val bgModifier = if (isSelected) {
                    Modifier.background(
                        brush = Brush.horizontalGradient(
                            colors = listOf(
                                tokens.accentPrimary.copy(alpha = if (tokens.isDark) 0.42f else 0.16f),
                                tokens.accentSecondary.copy(alpha = if (tokens.isDark) 0.34f else 0.14f)
                            )
                        ),
                        shape = RoundedCornerShape(24.dp)
                    )
                } else {
                    Modifier
                }

                Row(
                    modifier = Modifier
                        .graphicsLayer {
                            scaleX = scale
                            scaleY = scale
                        }
                        .clip(RoundedCornerShape(24.dp))
                        .then(bgModifier)
                        .semantics {
                            selected = isSelected
                            role = Role.Tab
                        }
                        .clickable(
                            interactionSource = interactionSource,
                            indication = null
                        ) {
                            if (!isSelected) {
                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onSelect(item.route)
                            }
                        }
                        .height(44.dp)
                        .padding(horizontal = horizontalPad),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = if (isSelected) item.selectedIcon else item.icon,
                        contentDescription = item.label,
                        tint = contentColor,
                        modifier = Modifier.size(21.dp)
                    )
                    AnimatedVisibility(
                        visible = isSelected,
                        enter = expandHorizontally(tween(VeloxMotion.NORMAL_MS, easing = VeloxMotion.EmphasizedEasing)) +
                            fadeIn(tween(VeloxMotion.FAST_MS)),
                        exit = shrinkHorizontally(tween(VeloxMotion.FAST_MS)) +
                            fadeOut(tween(VeloxMotion.INSTANT_MS))
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = item.label,
                                color = contentColor,
                                style = MaterialTheme.typography.labelMedium,
                                maxLines = 1
                            )
                        }
                    }
                }
            }
        }
    }
}

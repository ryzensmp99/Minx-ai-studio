package com.minxaistudio.app.ui.glass

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AcUnit
import androidx.compose.material.icons.rounded.BlurOn
import androidx.compose.material.icons.rounded.Build
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.FolderCopy
import androidx.compose.material.icons.rounded.Grain
import androidx.compose.material.icons.rounded.NightsStay
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Terminal
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun LiquidGlassMainScreen(
    state: LiquidStudioUiState,
    controller: LiquidStudioController
) {
    val palette = LocalLiquidPalette.current

    Box(modifier = Modifier.fillMaxSize()) {
        // Persistent Live Animated Background Engine behind all screens
        AnimatedLiquidBackground(
            style = state.backgroundStyle,
            palette = palette,
            intensity = state.animationIntensity,
            batterySaver = state.batterySaver
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .imePadding()
        ) {
            // Top Floating Glass Header Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp)
                    .clip(CircleShape)
                    .background(
                        Brush.horizontalGradient(
                            listOf(Color(0xC2121A32), Color(0xB80B1022))
                        )
                    )
                    .border(
                        1.dp,
                        Brush.horizontalGradient(
                            listOf(Color(0x45FFFFFF), palette.secondary.copy(alpha = 0.35f), Color(0x30FFFFFF))
                        ),
                        CircleShape
                    )
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    LiquidGlassLogo(size = 36.dp, animated = true)
                    Spacer(Modifier.width(10.dp))
                    Column {
                        Text(
                            text = "Minx AI Studio",
                            color = palette.textPrimary,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = 0.2.sp
                        )
                        Text(
                            text = "Liquid Glass • v2.0",
                            color = palette.secondary,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }

                // Quick Animated Background Cycle Toggle Pill
                val bgIcon = when (state.backgroundStyle) {
                    BackgroundStyle.SNOW -> Icons.Rounded.AcUnit
                    BackgroundStyle.STARS -> Icons.Rounded.NightsStay
                    BackgroundStyle.AURORA -> Icons.Rounded.BlurOn
                    BackgroundStyle.PARTICLES -> Icons.Rounded.Grain
                    BackgroundStyle.STATIC -> Icons.Rounded.DarkMode
                }
                Row(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(palette.primary.copy(alpha = 0.16f))
                        .border(1.dp, palette.secondary.copy(alpha = 0.48f), CircleShape)
                        .clickable { controller.cycleBackground() }
                        .padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = bgIcon,
                        contentDescription = "Cycle background",
                        tint = palette.secondary,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(Modifier.width(5.dp))
                    Text(
                        text = state.backgroundStyle.displayName.substringBefore(" "),
                        color = palette.textPrimary,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            // Smooth Tab Content Container
            Box(modifier = Modifier.weight(1f)) {
                AnimatedContent(
                    targetState = state.activeTab,
                    transitionSpec = {
                        fadeIn(tween(240)) togetherWith fadeOut(tween(180))
                    },
                    label = "tab_transition"
                ) { tab ->
                    when (tab) {
                        GlassTab.BUILD -> BuildTabScreen(state = state, controller = controller)
                        GlassTab.LIVE -> LiveTabScreen(state = state, controller = controller)
                        GlassTab.PROJECTS -> ProjectsTabScreen(state = state, controller = controller)
                        GlassTab.SETTINGS -> SettingsTabScreen(state = state, controller = controller)
                    }
                }
            }
        }

        // Floating Liquid Glass Bottom Navigation Capsule
        FloatingGlassBottomNav(
            activeTab = state.activeTab,
            hasUnreadSuccess = state.autoHeal.isSuccess,
            onSelectTab = { controller.selectTab(it) },
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(horizontal = 18.dp, vertical = 12.dp)
        )

        // Floating Glass Toast Pill
        AnimatedVisibility(
            visible = state.toastMessage != null,
            enter = fadeIn() + slideInVertically { -it },
            exit = fadeOut() + slideOutVertically { -it },
            modifier = Modifier
                .align(Alignment.TopCenter)
                .statusBarsPadding()
                .padding(top = 68.dp)
        ) {
            state.toastMessage?.let { msg ->
                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(Color(0xE810182E))
                        .border(
                            1.dp,
                            Brush.horizontalGradient(listOf(palette.secondary, palette.primary)),
                            CircleShape
                        )
                        .padding(horizontal = 16.dp, vertical = 9.dp)
                ) {
                    Text(
                        text = msg,
                        color = palette.textPrimary,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        // Full-Screen In-App Live Preview Overlay
        AnimatedVisibility(
            visible = state.previewProject != null,
            enter = fadeIn(tween(240)) + slideInVertically(tween(300)) { it / 4 },
            exit = fadeOut(tween(180)) + slideOutVertically(tween(220)) { it / 4 }
        ) {
            state.previewProject?.let { proj ->
                AppPreviewOverlay(
                    project = proj,
                    onClose = { controller.closePreview() },
                    onOpenInBuild = { controller.openProjectInBuild(proj) }
                )
            }
        }
    }
}

@Composable
private fun FloatingGlassBottomNav(
    activeTab: GlassTab,
    hasUnreadSuccess: Boolean,
    onSelectTab: (GlassTab) -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalLiquidPalette.current
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(66.dp)
            .clip(CircleShape)
            .background(
                Brush.horizontalGradient(
                    listOf(Color(0xDD0E152B), Color(0xE2121A35), Color(0xDD0E152B))
                )
            )
            .border(
                1.2.dp,
                Brush.horizontalGradient(
                    listOf(
                        Color(0x52FFFFFF),
                        palette.primary.copy(alpha = 0.45f),
                        palette.secondary.copy(alpha = 0.45f),
                        Color(0x38FFFFFF)
                    )
                ),
                CircleShape
            )
            .padding(horizontal = 8.dp, vertical = 6.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        GlassTab.entries.forEach { tab ->
            val selected = tab == activeTab
            val icon = when (tab) {
                GlassTab.BUILD -> Icons.Rounded.Build
                GlassTab.LIVE -> Icons.Rounded.Terminal
                GlassTab.PROJECTS -> Icons.Rounded.FolderCopy
                GlassTab.SETTINGS -> Icons.Rounded.Settings
            }
            val scale by animateFloatAsState(
                targetValue = if (selected) 1.04f else 0.96f,
                animationSpec = spring(dampingRatio = 0.58f, stiffness = Spring.StiffnessMedium),
                label = "nav_item_scale"
            )
            Box(
                modifier = Modifier
                    .weight(1f)
                    .scale(scale)
                    .height(52.dp)
                    .clip(RoundedCornerShape(26.dp))
                    .background(
                        if (selected) Brush.horizontalGradient(
                            listOf(palette.primary.copy(alpha = 0.30f), palette.secondary.copy(alpha = 0.24f))
                        ) else Brush.horizontalGradient(listOf(Color.Transparent, Color.Transparent))
                    )
                    .border(
                        width = if (selected) 1.dp else 0.dp,
                        color = if (selected) palette.secondary.copy(alpha = 0.58f) else Color.Transparent,
                        shape = RoundedCornerShape(26.dp)
                    )
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = { onSelectTab(tab) }
                    ),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Box {
                        Icon(
                            imageVector = icon,
                            contentDescription = tab.label,
                            tint = if (selected) palette.secondary else palette.textMuted,
                            modifier = Modifier.size(20.dp)
                        )
                        if (tab == GlassTab.LIVE && hasUnreadSuccess) {
                            Box(
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .size(7.dp)
                                    .clip(CircleShape)
                                    .background(palette.success)
                            )
                        }
                    }
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = tab.label,
                        color = if (selected) palette.textPrimary else palette.textMuted,
                        fontSize = 10.sp,
                        fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.Medium
                    )
                }
            }
        }
    }
}

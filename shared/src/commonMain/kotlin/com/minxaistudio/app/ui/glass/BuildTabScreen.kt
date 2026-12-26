package com.minxaistudio.app.ui.glass

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Android
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Clear
import androidx.compose.material.icons.rounded.DesktopWindows
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Extension
import androidx.compose.material.icons.rounded.Memory
import androidx.compose.material.icons.rounded.RocketLaunch
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.Widgets
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.minxaistudio.app.engine.GEMINI_FALLBACK_MODELS

private val promptStarters = listOf(
    "Neon Glass Fitness Tracker",
    "Crypto Portfolio Dashboard",
    "Minimal Habit Streak App",
    "Paper 1.21 Skyblock Economy",
    "Desktop Note Vault EXE"
)

@Composable
fun BuildTabScreen(
    state: LiquidStudioUiState,
    controller: LiquidStudioController
) {
    val palette = LocalLiquidPalette.current
    val scrollState = rememberScrollState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(horizontal = 16.dp)
            .padding(top = 8.dp, bottom = 112.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Hero Liquid Glass Status Header
        GlassCard(
            cornerRadius = 26.dp,
            strongSurface = true,
            contentPadding = PaddingValues(18.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "AUTONOMOUS BUILDER",
                            color = palette.secondary,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.4.sp
                        )
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = "Craft Your Next App",
                            color = palette.textPrimary,
                            fontSize = 22.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                    StatusPill(
                        text = if (state.isPipelineRunning) "Building" else "Engine Live",
                        color = if (state.isPipelineRunning) palette.warning else palette.success,
                        pulsing = true
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    EngineMetricBadge(
                        label = "Gemini",
                        value = if (state.isGeminiConfigured) "API Ready" else "Local Mock",
                        color = if (state.isGeminiConfigured) palette.success else palette.info,
                        modifier = Modifier.weight(1f)
                    )
                    EngineMetricBadge(
                        label = "GitHub",
                        value = if (state.isGitHubConfigured) {
                            state.githubUsername.ifBlank { "Saved" }
                        } else "Optional",
                        color = if (state.isGitHubConfigured) palette.primary else palette.textMuted,
                        modifier = Modifier.weight(1f)
                    )
                    EngineMetricBadge(
                        label = "Cascade",
                        value = "6 Models",
                        color = palette.secondary,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // Target Architecture Section
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Target Architecture",
                color = palette.textPrimary,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = state.selectedTarget.artifactExt,
                color = palette.secondary,
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold
            )
        }

        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                TargetGlassCard(
                    target = GlassTarget.ANDROID_APK,
                    icon = Icons.Rounded.Android,
                    accent = Color(0xFF34D399),
                    selected = state.selectedTarget == GlassTarget.ANDROID_APK,
                    onClick = { controller.selectTarget(GlassTarget.ANDROID_APK) },
                    modifier = Modifier.weight(1f)
                )
                TargetGlassCard(
                    target = GlassTarget.WINDOWS_EXE,
                    icon = Icons.Rounded.DesktopWindows,
                    accent = Color(0xFF38BDF8),
                    selected = state.selectedTarget == GlassTarget.WINDOWS_EXE,
                    onClick = { controller.selectTarget(GlassTarget.WINDOWS_EXE) },
                    modifier = Modifier.weight(1f)
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                TargetGlassCard(
                    target = GlassTarget.KMP_SHARED,
                    icon = Icons.Rounded.Widgets,
                    accent = Color(0xFFC084FC),
                    selected = state.selectedTarget == GlassTarget.KMP_SHARED,
                    onClick = { controller.selectTarget(GlassTarget.KMP_SHARED) },
                    modifier = Modifier.weight(1f)
                )
                TargetGlassCard(
                    target = GlassTarget.MINECRAFT_PLUGIN,
                    icon = Icons.Rounded.Extension,
                    accent = Color(0xFFFBBF24),
                    selected = state.selectedTarget == GlassTarget.MINECRAFT_PLUGIN,
                    onClick = { controller.selectTarget(GlassTarget.MINECRAFT_PLUGIN) },
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // Prompt Composer Card
        GlassCard(
            cornerRadius = 24.dp,
            contentPadding = PaddingValues(16.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.AutoAwesome,
                            contentDescription = null,
                            tint = palette.secondary,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(7.dp))
                        Text(
                            text = "App Blueprint Prompt",
                            color = palette.textPrimary,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    if (state.buildPrompt.isNotBlank()) {
                        Icon(
                            imageVector = Icons.Rounded.Clear,
                            contentDescription = "Clear prompt",
                            tint = palette.textMuted,
                            modifier = Modifier
                                .size(20.dp)
                                .clickable { controller.updatePrompt("") }
                        )
                    }
                }

                OutlinedTextField(
                    value = state.buildPrompt,
                    onValueChange = { controller.updatePrompt(it) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 128.dp),
                    placeholder = {
                        Text(
                            text = "Describe your app screens, theme, animations, features, and workflow...",
                            color = palette.textMuted,
                            fontSize = 13.sp
                        )
                    },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = Color(0x70070B17),
                        unfocusedContainerColor = Color(0x55070B17),
                        focusedBorderColor = palette.secondary.copy(alpha = 0.78f),
                        unfocusedBorderColor = palette.glassBorderSide,
                        focusedTextColor = palette.textPrimary,
                        unfocusedTextColor = palette.textPrimary,
                        cursorColor = palette.secondary
                    ),
                    shape = RoundedCornerShape(16.dp)
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    promptStarters.forEach { starter ->
                        Box(
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(palette.primary.copy(alpha = 0.14f))
                                .border(1.dp, palette.primary.copy(alpha = 0.36f), CircleShape)
                                .clickable {
                                    controller.updatePrompt(
                                        "Build a sleek $starter with frosted liquid glass cards, smooth animations, dark neon UI, and intuitive navigation."
                                    )
                                }
                                .padding(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Text(
                                text = starter,
                                color = palette.textSecondary,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "${state.buildPrompt.length} chars",
                        color = palette.textMuted,
                        fontSize = 11.sp
                    )
                    Text(
                        text = "Signing safe • isMinifyEnabled = false",
                        color = palette.success.copy(alpha = 0.85f),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }

        // Primary Liquid Glow Launch Button
        if (state.isPipelineRunning) {
            LiquidGlowButton(
                text = "STOP ACTIVE BUILD",
                onClick = { controller.cancelBuild() },
                icon = Icons.Rounded.Stop,
                gradientColors = listOf(Color(0xFFFB7185), Color(0xFFF59E0B)),
                modifier = Modifier.fillMaxWidth()
            )
        } else {
            LiquidGlowButton(
                text = "LAUNCH AUTONOMOUS BUILD",
                onClick = { controller.launchAutonomousBuild() },
                icon = Icons.Rounded.RocketLaunch,
                modifier = Modifier.fillMaxWidth()
            )
        }

        // Collapsible Model Fallback Pipeline Card
        GlassCard(
            cornerRadius = 22.dp,
            contentPadding = PaddingValues(16.dp),
            onClick = { controller.toggleFallbackExpanded() }
        ) {
            Column {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.Memory,
                            contentDescription = null,
                            tint = palette.primary,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        Column {
                            Text(
                                text = "Model Fallback Cascade",
                                color = palette.textPrimary,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Active: ${state.autoHeal.activeModel}",
                                color = palette.textMuted,
                                fontSize = 11.sp
                            )
                        }
                    }
                    Icon(
                        imageVector = if (state.fallbackExpanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                        contentDescription = null,
                        tint = palette.textSecondary
                    )
                }

                AnimatedVisibility(
                    visible = state.fallbackExpanded,
                    enter = expandVertically() + fadeIn(),
                    exit = shrinkVertically() + fadeOut()
                ) {
                    Column(
                        modifier = Modifier.padding(top = 12.dp),
                        verticalArrangement = Arrangement.spacedBy(7.dp)
                    ) {
                        GEMINI_FALLBACK_MODELS.forEachIndexed { idx, model ->
                            val isActive = model == state.autoHeal.activeModel
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(
                                        if (isActive) palette.secondary.copy(alpha = 0.16f)
                                        else Color(0x45090F20)
                                    )
                                    .border(
                                        1.dp,
                                        if (isActive) palette.secondary.copy(alpha = 0.6f)
                                        else Color(0x22FFFFFF),
                                        RoundedCornerShape(12.dp)
                                    )
                                    .padding(horizontal = 12.dp, vertical = 8.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "${idx + 1}. $model",
                                    color = if (isActive) palette.textPrimary else palette.textSecondary,
                                    fontSize = 12.sp,
                                    fontWeight = if (isActive) FontWeight.Bold else FontWeight.Medium
                                )
                                Text(
                                    text = if (isActive) "ACTIVE" else "STANDBY",
                                    color = if (isActive) palette.secondary else palette.textMuted,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TargetGlassCard(
    target: GlassTarget,
    icon: ImageVector,
    accent: Color,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalLiquidPalette.current
    GlassCard(
        modifier = modifier,
        cornerRadius = 20.dp,
        selected = selected,
        accentColor = accent,
        contentPadding = PaddingValues(14.dp),
        onClick = onClick
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(
                            Brush.linearGradient(
                                listOf(accent.copy(alpha = 0.30f), accent.copy(alpha = 0.08f))
                            )
                        )
                        .border(1.dp, accent.copy(alpha = if (selected) 0.85f else 0.38f), RoundedCornerShape(12.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = accent,
                        modifier = Modifier.size(20.dp)
                    )
                }
                Text(
                    text = target.badge,
                    color = if (selected) accent else palette.textMuted,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 0.6.sp
                )
            }
            Text(
                text = target.title,
                color = palette.textPrimary,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = target.subtitle,
                color = palette.textMuted,
                fontSize = 11.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun EngineMetricBadge(
    label: String,
    value: String,
    color: Color,
    modifier: Modifier = Modifier
) {
    val palette = LocalLiquidPalette.current
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(Color(0x5A070C1A))
            .border(1.dp, color.copy(alpha = 0.30f), RoundedCornerShape(14.dp))
            .padding(horizontal = 10.dp, vertical = 8.dp)
    ) {
        Text(
            text = label.uppercase(),
            color = palette.textMuted,
            fontSize = 9.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 0.8.sp
        )
        Spacer(Modifier.height(2.dp))
        Text(
            text = value,
            color = color,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

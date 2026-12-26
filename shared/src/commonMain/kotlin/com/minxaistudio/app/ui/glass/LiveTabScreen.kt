package com.minxaistudio.app.ui.glass

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Preview
import androidx.compose.material.icons.rounded.Terminal
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun LiveTabScreen(
    state: LiquidStudioUiState,
    controller: LiquidStudioController
) {
    val palette = LocalLiquidPalette.current
    val clipboard = LocalClipboardManager.current
    val uriHandler = LocalUriHandler.current
    val listState = rememberLazyListState()
    val heal = state.autoHeal
    val latestProject = state.lastBuiltProject

    LaunchedEffect(state.logs.size) {
        if (state.logs.isNotEmpty()) {
            listState.animateScrollToItem(state.logs.lastIndex)
        }
    }

    val statusColor = when {
        heal.isFailed -> palette.error
        heal.isSuccess -> palette.success
        state.isPipelineRunning -> palette.secondary
        else -> palette.primary
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
            .padding(top = 8.dp, bottom = 104.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Animated Progress & Auto-Heal Status Card
        GlassCard(
            cornerRadius = 24.dp,
            strongSurface = true,
            selected = state.isPipelineRunning || heal.isSuccess,
            accentColor = statusColor,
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
                            imageVector = if (heal.isSuccess) Icons.Rounded.Verified else Icons.Rounded.AutoAwesome,
                            contentDescription = null,
                            tint = statusColor,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(7.dp))
                        Text(
                            text = when {
                                heal.isSuccess -> "Build Completed"
                                heal.isFailed -> "Build Failed"
                                state.isPipelineRunning -> "Autonomous Pipeline"
                                else -> "Live Build Telemetry"
                            },
                            color = palette.textPrimary,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    StatusPill(
                        text = "Attempt ${heal.currentAttempt.coerceAtLeast(if (state.isPipelineRunning) 1 else 0)}/${heal.maxAttempts}",
                        color = statusColor,
                        pulsing = state.isPipelineRunning
                    )
                }

                Text(
                    text = heal.currentStep,
                    color = palette.textSecondary,
                    fontSize = 12.sp,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )

                LiquidProgressBar(
                    progress = heal.progressRatio,
                    height = 10.dp,
                    animatedShimmer = state.isPipelineRunning || heal.isSuccess
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Model: ${heal.activeModel}",
                        color = palette.secondary,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    Text(
                        text = "${(heal.progressRatio * 100).toInt()}%",
                        color = palette.textPrimary,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
            }
        }

        // Prominent Review / Preview UI Banner on Build Completion
        AnimatedVisibility(
            visible = heal.isSuccess && latestProject != null,
            enter = fadeIn() + slideInVertically { -it / 2 }
        ) {
            latestProject?.let { proj ->
                GlassCard(
                    cornerRadius = 22.dp,
                    selected = true,
                    accentColor = palette.success,
                    contentPadding = PaddingValues(14.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Ready to Inspect",
                                color = palette.success,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 0.8.sp
                            )
                            Text(
                                text = "${proj.name} • ${proj.artifactSize}",
                                color = palette.textPrimary,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.ExtraBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Spacer(Modifier.width(10.dp))
                        LiquidGlowButton(
                            text = "Review / Preview UI",
                            onClick = { controller.openPreview(proj) },
                            icon = Icons.Rounded.Preview,
                            compact = true,
                            gradientColors = listOf(palette.success, palette.secondary)
                        )
                    }
                }
            }
        }

        // Cyber-Terminal Frosted Glass Console
        GlassCard(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            cornerRadius = 24.dp,
            strongSurface = true,
            contentPadding = PaddingValues(0.dp)
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                // Console Chrome Bar
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color(0x99060914))
                        .border(0.5.dp, Color(0x22FFFFFF))
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(Modifier.size(9.dp).clip(CircleShape).background(Color(0xFFFB7185)))
                        Spacer(Modifier.width(6.dp))
                        Box(Modifier.size(9.dp).clip(CircleShape).background(Color(0xFFFBBF24)))
                        Spacer(Modifier.width(6.dp))
                        Box(Modifier.size(9.dp).clip(CircleShape).background(Color(0xFF34D399)))
                        Spacer(Modifier.width(10.dp))
                        Icon(
                            imageVector = Icons.Rounded.Terminal,
                            contentDescription = null,
                            tint = palette.secondary,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(Modifier.width(5.dp))
                        Text(
                            text = "minx-cyber-console",
                            color = palette.textSecondary,
                            fontSize = 11.sp,
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                    Text(
                        text = "${state.logs.size} lines",
                        color = palette.textMuted,
                        fontSize = 10.sp,
                        fontFamily = FontFamily.Monospace
                    )
                }

                LazyColumn(
                    state = listState,
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color(0x6603060E))
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    items(state.logs, key = { it.id }) { entry ->
                        val levelColor = when (entry.level) {
                            GlassLogLevel.SUCCESS -> palette.success
                            GlassLogLevel.INFO -> palette.info
                            GlassLogLevel.WARN -> palette.warning
                            GlassLogLevel.ERROR -> palette.error
                            GlassLogLevel.BUILD -> palette.buildPurple
                        }
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                                .background(levelColor.copy(alpha = 0.06f))
                                .padding(horizontal = 8.dp, vertical = 5.dp),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = entry.timestamp,
                                color = palette.textMuted,
                                fontSize = 10.sp,
                                fontFamily = FontFamily.Monospace
                            )
                            Text(
                                text = "[${entry.tag}]",
                                color = levelColor,
                                fontSize = 10.sp,
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = entry.message,
                                color = palette.textPrimary.copy(alpha = 0.92f),
                                fontSize = 11.sp,
                                fontFamily = FontFamily.Monospace,
                                lineHeight = 15.sp,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }
        }

        // Floating Quick Action Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            GlassPillButton(
                text = "Copy Logs",
                icon = Icons.Rounded.ContentCopy,
                tint = palette.info,
                onClick = {
                    clipboard.setText(AnnotatedString(controller.formattedLogsText()))
                    controller.showToast("Copied ${state.logs.size} log lines")
                }
            )
            GlassPillButton(
                text = "Clear",
                icon = Icons.Rounded.DeleteOutline,
                tint = palette.warning,
                onClick = { controller.clearLogs() }
            )
            GlassPillButton(
                text = "GitHub Repo",
                icon = Icons.Rounded.OpenInNew,
                tint = palette.primary,
                onClick = {
                    val url = latestProject?.repositoryUrl ?: "https://github.com/ryzensmp99/Minx-AI-Studio"
                    runCatching { uriHandler.openUri(url) }
                }
            )
            LiquidGlowButton(
                text = "Download APK",
                icon = Icons.Rounded.Download,
                compact = true,
                onClick = {
                    val url = latestProject?.downloadUrl ?: "https://github.com/ryzensmp99/Minx-AI-Studio/actions"
                    runCatching { uriHandler.openUri(url) }
                }
            )
        }
    }
}

package com.minxaistudio.app.ui.glass

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Android
import androidx.compose.material.icons.rounded.Clear
import androidx.compose.material.icons.rounded.DesktopWindows
import androidx.compose.material.icons.rounded.Extension
import androidx.compose.material.icons.rounded.FolderCopy
import androidx.compose.material.icons.rounded.OpenInNew
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Preview
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Sync
import androidx.compose.material.icons.rounded.Terminal
import androidx.compose.material.icons.rounded.Widgets
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun ProjectsTabScreen(
    state: LiquidStudioUiState,
    controller: LiquidStudioController
) {
    val palette = LocalLiquidPalette.current
    val uriHandler = LocalUriHandler.current

    val filtered = remember(state.projects, state.searchQuery, state.filterTarget) {
        state.projects.filter { project ->
            val matchesFilter = state.filterTarget == null || project.target == state.filterTarget
            val q = state.searchQuery.trim()
            val matchesQuery = q.isEmpty() ||
                project.name.contains(q, ignoreCase = true) ||
                project.packageId.contains(q, ignoreCase = true) ||
                project.target.title.contains(q, ignoreCase = true)
            matchesFilter && matchesQuery
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
            .padding(top = 8.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Search & Sync Row
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedTextField(
                value = state.searchQuery,
                onValueChange = { controller.updateSearchQuery(it) },
                modifier = Modifier.weight(1f),
                singleLine = true,
                placeholder = {
                    Text("Search repos, packages...", color = palette.textMuted, fontSize = 13.sp)
                },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Rounded.Search,
                        contentDescription = null,
                        tint = palette.secondary,
                        modifier = Modifier.size(18.dp)
                    )
                },
                trailingIcon = {
                    if (state.searchQuery.isNotBlank()) {
                        Icon(
                            imageVector = Icons.Rounded.Clear,
                            contentDescription = "Clear",
                            tint = palette.textMuted,
                            modifier = Modifier
                                .size(18.dp)
                                .clickable { controller.updateSearchQuery("") }
                        )
                    }
                },
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = Color(0x9E0E1529),
                    unfocusedContainerColor = Color(0x880C1224),
                    focusedBorderColor = palette.secondary.copy(alpha = 0.72f),
                    unfocusedBorderColor = palette.glassBorderSide,
                    focusedTextColor = palette.textPrimary,
                    unfocusedTextColor = palette.textPrimary,
                    cursorColor = palette.secondary
                ),
                shape = CircleShape
            )

            GlassPillButton(
                text = if (state.isSyncingRepos) "Sync..." else "Sync",
                icon = Icons.Rounded.Sync,
                tint = palette.secondary,
                enabled = !state.isSyncingRepos,
                onClick = { controller.verifyGitHubTokenAndSync() }
            )
        }

        // Platform Filter Chips
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            FilterGlassChip(
                label = "All (${state.projects.size})",
                selected = state.filterTarget == null,
                onClick = { controller.selectFilterTarget(null) }
            )
            GlassTarget.entries.forEach { target ->
                FilterGlassChip(
                    label = target.title,
                    selected = state.filterTarget == target,
                    onClick = { controller.selectFilterTarget(target) }
                )
            }
        }

        if (filtered.isEmpty()) {
            EmptyProjectsGlassState(
                onReset = {
                    controller.updateSearchQuery("")
                    controller.selectFilterTarget(null)
                }
            )
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(bottom = 112.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(filtered, key = { it.id }) { project ->
                    ProjectGlassCard(
                        project = project,
                        onOpenBuild = { controller.openProjectInBuild(project) },
                        onOpenLive = { controller.selectTab(GlassTab.LIVE) },
                        onOpenGitHub = { runCatching { uriHandler.openUri(project.repositoryUrl) } },
                        onPreview = { controller.openPreview(project) }
                    )
                }
            }
        }
    }
}

@Composable
private fun ProjectGlassCard(
    project: GlassProject,
    onOpenBuild: () -> Unit,
    onOpenLive: () -> Unit,
    onOpenGitHub: () -> Unit,
    onPreview: () -> Unit
) {
    val palette = LocalLiquidPalette.current
    val targetColor = when (project.target) {
        GlassTarget.ANDROID_APK -> Color(0xFF34D399)
        GlassTarget.WINDOWS_EXE -> Color(0xFF38BDF8)
        GlassTarget.KMP_SHARED -> Color(0xFFC084FC)
        GlassTarget.MINECRAFT_PLUGIN -> Color(0xFFFBBF24)
    }
    val targetIcon = when (project.target) {
        GlassTarget.ANDROID_APK -> Icons.Rounded.Android
        GlassTarget.WINDOWS_EXE -> Icons.Rounded.DesktopWindows
        GlassTarget.KMP_SHARED -> Icons.Rounded.Widgets
        GlassTarget.MINECRAFT_PLUGIN -> Icons.Rounded.Extension
    }
    val statusColor = when (project.lastStatus.uppercase()) {
        "SUCCESS" -> palette.success
        "SYNCED" -> palette.info
        "READY" -> palette.secondary
        else -> palette.warning
    }

    GlassCard(
        cornerRadius = 24.dp,
        contentPadding = PaddingValues(16.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(
                                Brush.linearGradient(
                                    listOf(targetColor.copy(alpha = 0.28f), targetColor.copy(alpha = 0.08f))
                                )
                            )
                            .border(1.dp, targetColor.copy(alpha = 0.55f), RoundedCornerShape(14.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = targetIcon,
                            contentDescription = null,
                            tint = targetColor,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = project.name,
                            color = palette.textPrimary,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.ExtraBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = project.packageId,
                            color = palette.textMuted,
                            fontSize = 11.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                Spacer(Modifier.width(8.dp))
                StatusPill(text = project.lastStatus, color = statusColor)
            }

            Text(
                text = project.promptSummary,
                color = palette.textSecondary,
                fontSize = 12.sp,
                lineHeight = 17.sp,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(targetColor.copy(alpha = 0.14f))
                        .border(1.dp, targetColor.copy(alpha = 0.36f), CircleShape)
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = project.target.title,
                        color = targetColor,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
                Text(
                    text = "${project.fileCount} files",
                    color = palette.textMuted,
                    fontSize = 11.sp
                )
                Text(
                    text = "•",
                    color = palette.textMuted,
                    fontSize = 11.sp
                )
                Text(
                    text = project.artifactSize,
                    color = palette.textSecondary,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium
                )
                Spacer(Modifier.weight(1f))
                Text(
                    text = project.timestamp,
                    color = palette.textMuted,
                    fontSize = 11.sp
                )
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                GlassPillButton(
                    text = "Update",
                    icon = Icons.Rounded.PlayArrow,
                    tint = palette.secondary,
                    onClick = onOpenBuild
                )
                GlassPillButton(
                    text = "Logs",
                    icon = Icons.Rounded.Terminal,
                    tint = palette.info,
                    onClick = onOpenLive
                )
                GlassPillButton(
                    text = "GitHub",
                    icon = Icons.Rounded.OpenInNew,
                    tint = palette.primary,
                    onClick = onOpenGitHub
                )
                LiquidGlowButton(
                    text = "Preview",
                    icon = Icons.Rounded.Preview,
                    compact = true,
                    onClick = onPreview
                )
            }
        }
    }
}

@Composable
private fun FilterGlassChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    val palette = LocalLiquidPalette.current
    Box(
        modifier = Modifier
            .clip(CircleShape)
            .background(
                if (selected) Brush.horizontalGradient(listOf(palette.primary, palette.secondary))
                else Brush.horizontalGradient(listOf(Color(0x88131B32), Color(0x880C1224)))
            )
            .border(
                1.dp,
                if (selected) Color.White.copy(alpha = 0.5f) else palette.glassBorderSide,
                CircleShape
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 7.dp)
    ) {
        Text(
            text = label,
            color = if (selected) Color(0xFF04070E) else palette.textSecondary,
            fontSize = 12.sp,
            fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.Medium
        )
    }
}

@Composable
private fun EmptyProjectsGlassState(onReset: () -> Unit) {
    val palette = LocalLiquidPalette.current
    val transition = rememberInfiniteTransition(label = "empty_float")
    val scale by transition.animateFloat(
        initialValue = 0.94f,
        targetValue = 1.06f,
        animationSpec = infiniteRepeatable(tween(1800, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "empty_scale"
    )
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 48.dp),
        contentAlignment = Alignment.Center
    ) {
        GlassCard(
            cornerRadius = 26.dp,
            contentPadding = PaddingValues(28.dp)
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Box(
                    modifier = Modifier
                        .size(64.dp)
                        .scale(scale)
                        .clip(CircleShape)
                        .background(palette.primary.copy(alpha = 0.16f))
                        .border(1.dp, palette.secondary.copy(alpha = 0.5f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.FolderCopy,
                        contentDescription = null,
                        tint = palette.secondary,
                        modifier = Modifier.size(28.dp)
                    )
                }
                Spacer(Modifier.height(14.dp))
                Text(
                    text = "No Matching Projects",
                    color = palette.textPrimary,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "Try clearing your search query or platform filter.",
                    color = palette.textMuted,
                    fontSize = 12.sp
                )
                Spacer(Modifier.height(16.dp))
                LiquidGlowButton(
                    text = "Reset Filters",
                    compact = true,
                    onClick = onReset
                )
            }
        }
    }
}

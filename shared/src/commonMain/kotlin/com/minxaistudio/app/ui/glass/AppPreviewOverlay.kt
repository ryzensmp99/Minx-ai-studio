package com.minxaistudio.app.ui.glass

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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.LaptopMac
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Smartphone
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun AppPreviewOverlay(
    project: GlassProject,
    onClose: () -> Unit,
    onOpenInBuild: () -> Unit
) {
    val palette = LocalLiquidPalette.current
    val uriHandler = LocalUriHandler.current
    var desktopFrame by remember(project.id) { mutableStateOf(project.target == GlassTarget.WINDOWS_EXE) }
    var selectedScreenIdx by remember(project.id) { mutableIntStateOf(0) }
    var selectedDetailTab by remember(project.id) { mutableIntStateOf(0) }

    val activeScreen = project.previewScreens.getOrNull(selectedScreenIdx) ?: project.previewScreens.firstOrNull()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xE804060D))
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp)
                .padding(top = 10.dp, bottom = 14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Top Preview Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "LIVE IN-APP PREVIEW",
                        color = palette.secondary,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 1.4.sp
                    )
                    Text(
                        text = project.name,
                        color = palette.textPrimary,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.ExtraBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(Color(0xAA10182E))
                            .border(1.dp, palette.glassBorderSide, CircleShape)
                            .clickable { desktopFrame = !desktopFrame }
                            .padding(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = if (desktopFrame) Icons.Rounded.LaptopMac else Icons.Rounded.Smartphone,
                                contentDescription = null,
                                tint = palette.secondary,
                                modifier = Modifier.size(15.dp)
                            )
                            Spacer(Modifier.width(5.dp))
                            Text(
                                text = if (desktopFrame) "Desktop" else "Phone",
                                color = palette.textPrimary,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                    IconButton(
                        onClick = onClose,
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(Color(0xAA141C33))
                            .border(1.dp, palette.glassBorderSide, CircleShape)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Close preview",
                            tint = palette.textPrimary,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(14.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Interactive Device Mockup Frame
                Box(
                    modifier = Modifier
                        .fillMaxWidth(if (desktopFrame) 1f else 0.78f)
                        .clip(RoundedCornerShape(if (desktopFrame) 18.dp else 32.dp))
                        .background(
                            Brush.linearGradient(
                                listOf(Color(0xFF0A1022), Color(0xFF141B34), Color(0xFF090D1C))
                            )
                        )
                        .border(
                            width = 2.dp,
                            brush = Brush.linearGradient(listOf(palette.secondary, palette.primary)),
                            shape = RoundedCornerShape(if (desktopFrame) 18.dp else 32.dp)
                        )
                        .padding(if (desktopFrame) 10.dp else 12.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        // Frame Top Chrome
                        if (desktopFrame) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                                    Box(Modifier.size(8.dp).clip(CircleShape).background(Color(0xFFFB7185)))
                                    Box(Modifier.size(8.dp).clip(CircleShape).background(Color(0xFFFBBF24)))
                                    Box(Modifier.size(8.dp).clip(CircleShape).background(Color(0xFF34D399)))
                                }
                                Text(
                                    text = "${project.name} — Desktop Window",
                                    color = palette.textMuted,
                                    fontSize = 10.sp
                                )
                                Text(text = project.target.artifactExt, color = palette.secondary, fontSize = 10.sp)
                            }
                        } else {
                            Box(
                                modifier = Modifier
                                    .align(Alignment.CenterHorizontally)
                                    .width(74.dp)
                                    .height(14.dp)
                                    .clip(CircleShape)
                                    .background(Color(0xFF04060D))
                                    .border(0.5.dp, Color(0x33FFFFFF), CircleShape)
                            )
                        }

                        // Inner Rendered App Screen
                        if (activeScreen != null) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(if (desktopFrame) 12.dp else 20.dp))
                                    .background(
                                        Brush.verticalGradient(
                                            listOf(palette.deepTint, Color(0xFF080D1C))
                                        )
                                    )
                                    .border(1.dp, Color(0x28FFFFFF), RoundedCornerShape(if (desktopFrame) 12.dp else 20.dp))
                                    .padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Text(
                                    text = activeScreen.title,
                                    color = palette.textPrimary,
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.ExtraBold
                                )
                                Text(
                                    text = activeScreen.subtitle,
                                    color = palette.secondary,
                                    fontSize = 11.sp
                                )

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    activeScreen.metrics.forEach { (k, v) ->
                                        Column(
                                            modifier = Modifier
                                                .weight(1f)
                                                .clip(RoundedCornerShape(12.dp))
                                                .background(Color(0x88131E3A))
                                                .border(1.dp, palette.primary.copy(alpha = 0.35f), RoundedCornerShape(12.dp))
                                                .padding(vertical = 8.dp, horizontal = 8.dp)
                                        ) {
                                            Text(k.uppercase(), color = palette.textMuted, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                                            Text(v, color = palette.textPrimary, fontSize = 13.sp, fontWeight = FontWeight.ExtraBold, maxLines = 1)
                                        }
                                    }
                                }

                                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    activeScreen.items.forEach { item ->
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clip(RoundedCornerShape(10.dp))
                                                .background(Color(0x6615203C))
                                                .border(0.6.dp, Color(0x24FFFFFF), RoundedCornerShape(10.dp))
                                                .padding(horizontal = 10.dp, vertical = 8.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Box(
                                                Modifier
                                                    .size(7.dp)
                                                    .clip(CircleShape)
                                                    .background(palette.secondary)
                                            )
                                            Spacer(Modifier.width(8.dp))
                                            Text(
                                                text = item,
                                                color = palette.textPrimary.copy(alpha = 0.9f),
                                                fontSize = 11.sp,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                    }
                                }

                                // Interactive Mockup Bottom Tabs
                                if (project.previewScreens.size > 1) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(CircleShape)
                                            .background(Color(0x99060A16))
                                            .border(0.8.dp, Color(0x24FFFFFF), CircleShape)
                                            .padding(4.dp),
                                        horizontalArrangement = Arrangement.SpaceEvenly
                                    ) {
                                        project.previewScreens.forEachIndexed { idx, spec ->
                                            val active = idx == selectedScreenIdx
                                            Box(
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .clip(CircleShape)
                                                    .background(
                                                        if (active) palette.primary.copy(alpha = 0.34f)
                                                        else Color.Transparent
                                                    )
                                                    .clickable { selectedScreenIdx = idx }
                                                    .padding(vertical = 6.dp),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Text(
                                                    text = spec.tabLabel,
                                                    color = if (active) palette.textPrimary else palette.textMuted,
                                                    fontSize = 10.sp,
                                                    fontWeight = if (active) FontWeight.Bold else FontWeight.Medium
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // Summary Tab Switcher (Files / Features / Info)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf("Files (${project.files.size})", "Features", "Build Info").forEachIndexed { idx, label ->
                        val active = idx == selectedDetailTab
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(CircleShape)
                                .background(
                                    if (active) Brush.horizontalGradient(listOf(palette.primary, palette.secondary))
                                    else Brush.horizontalGradient(listOf(Color(0x8810182E), Color(0x8810182E)))
                                )
                                .border(1.dp, if (active) Color.White.copy(alpha = 0.5f) else palette.glassBorderSide, CircleShape)
                                .clickable { selectedDetailTab = idx }
                                .padding(vertical = 8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = label,
                                color = if (active) Color(0xFF04070E) else palette.textSecondary,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                GlassCard(cornerRadius = 22.dp, contentPadding = PaddingValues(14.dp)) {
                    when (selectedDetailTab) {
                        0 -> Column(verticalArrangement = Arrangement.spacedBy(7.dp)) {
                            project.files.forEach { file ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(Color(0x55080D1A))
                                        .padding(horizontal = 10.dp, vertical = 8.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                        Icon(
                                            imageVector = Icons.Rounded.Code,
                                            contentDescription = null,
                                            tint = palette.secondary,
                                            modifier = Modifier.size(15.dp)
                                        )
                                        Spacer(Modifier.width(8.dp))
                                        Text(
                                            text = file.path,
                                            color = palette.textPrimary,
                                            fontSize = 11.sp,
                                            fontFamily = FontFamily.Monospace,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    Spacer(Modifier.width(8.dp))
                                    Text(file.sizeLabel, color = palette.textMuted, fontSize = 10.sp)
                                }
                            }
                        }
                        1 -> Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            project.features.forEach { feat ->
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Rounded.CheckCircle,
                                        contentDescription = null,
                                        tint = palette.success,
                                        modifier = Modifier.size(17.dp)
                                    )
                                    Spacer(Modifier.width(8.dp))
                                    Text(feat, color = palette.textPrimary, fontSize = 13.sp, fontWeight = FontWeight.Medium)
                                }
                            }
                        }
                        else -> Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            InfoRow("Package ID", project.packageId)
                            InfoRow("Target Platform", project.target.title)
                            InfoRow("Artifact Size", project.artifactSize)
                            InfoRow("Build Status", project.lastStatus)
                            InfoRow("Model Used", project.modelUsed)
                            InfoRow("Total Files", "${project.fileCount} files")
                        }
                    }
                }
            }

            // Bottom Action Bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                GlassPillButton(
                    text = "Open in Build",
                    icon = Icons.Rounded.PlayArrow,
                    tint = palette.secondary,
                    onClick = onOpenInBuild,
                    modifier = Modifier.weight(1f)
                )
                LiquidGlowButton(
                    text = "Download / Actions",
                    icon = Icons.Rounded.Download,
                    compact = true,
                    onClick = { runCatching { uriHandler.openUri(project.downloadUrl) } },
                    modifier = Modifier.weight(1.3f)
                )
            }
        }
    }
}

@Composable
private fun InfoRow(label: String, value: String) {
    val palette = LocalLiquidPalette.current
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, color = palette.textMuted, fontSize = 12.sp)
        Text(value, color = palette.textPrimary, fontSize = 12.sp, fontWeight = FontWeight.Bold)
    }
}

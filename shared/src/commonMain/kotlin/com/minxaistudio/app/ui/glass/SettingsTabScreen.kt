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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AcUnit
import androidx.compose.material.icons.rounded.BatterySaver
import androidx.compose.material.icons.rounded.BlurOn
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Grain
import androidx.compose.material.icons.rounded.Key
import androidx.compose.material.icons.rounded.Memory
import androidx.compose.material.icons.rounded.NightsStay
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.Sync
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.minxaistudio.app.engine.GEMINI_FALLBACK_MODELS

@Composable
fun SettingsTabScreen(
    state: LiquidStudioUiState,
    controller: LiquidStudioController
) {
    val palette = LocalLiquidPalette.current
    var geminiInput by remember(state.geminiApiKey) { mutableStateOf(state.geminiApiKey) }
    var githubInput by remember(state.githubToken) { mutableStateOf(state.githubToken) }
    var showGemini by remember { mutableStateOf(false) }
    var showGithub by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp)
            .padding(top = 8.dp, bottom = 112.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Theme Accent Color Section
        GlassCard(cornerRadius = 24.dp, contentPadding = PaddingValues(16.dp)) {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                SectionHeader(
                    icon = Icons.Rounded.Palette,
                    title = "Theme Accent Color",
                    subtitle = "Instant neon liquid glass tint",
                    tint = palette.primary
                )
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    LiquidAccentPreset.entries.forEach { preset ->
                        val selected = preset == state.accentPreset
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(16.dp))
                                .background(
                                    if (selected) preset.primary.copy(alpha = 0.16f)
                                    else Color(0x52090F20)
                                )
                                .border(
                                    width = if (selected) 1.4.dp else 1.dp,
                                    brush = Brush.horizontalGradient(
                                        if (selected) listOf(preset.primary, preset.secondary)
                                        else listOf(Color(0x28FFFFFF), Color(0x18FFFFFF))
                                    ),
                                    shape = RoundedCornerShape(16.dp)
                                )
                                .clickable { controller.selectAccent(preset) }
                                .padding(horizontal = 12.dp, vertical = 11.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(28.dp)
                                    .clip(CircleShape)
                                    .background(Brush.linearGradient(listOf(preset.primary, preset.secondary)))
                                    .border(1.dp, Color.White.copy(alpha = 0.55f), CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                if (selected) {
                                    Icon(
                                        imageVector = Icons.Rounded.Check,
                                        contentDescription = null,
                                        tint = Color(0xFF050810),
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = preset.displayName,
                                    color = palette.textPrimary,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = preset.subtitle,
                                    color = palette.textMuted,
                                    fontSize = 11.sp
                                )
                            }
                            if (selected) {
                                StatusPill(text = "Active", color = preset.secondary)
                            }
                        }
                    }
                }
            }
        }

        // Animated Background Engine Picker
        GlassCard(cornerRadius = 24.dp, contentPadding = PaddingValues(16.dp)) {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                SectionHeader(
                    icon = Icons.Rounded.BlurOn,
                    title = "Animated Background Style",
                    subtitle = "Real-time Compose Canvas ambience",
                    tint = palette.secondary
                )
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    BackgroundStyle.entries.forEach { bg ->
                        val selected = bg == state.backgroundStyle
                        val icon = when (bg) {
                            BackgroundStyle.SNOW -> Icons.Rounded.AcUnit
                            BackgroundStyle.STARS -> Icons.Rounded.NightsStay
                            BackgroundStyle.AURORA -> Icons.Rounded.BlurOn
                            BackgroundStyle.PARTICLES -> Icons.Rounded.Grain
                            BackgroundStyle.STATIC -> Icons.Rounded.DarkMode
                        }
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(16.dp))
                                .background(
                                    if (selected) palette.secondary.copy(alpha = 0.16f)
                                    else Color(0x52090F20)
                                )
                                .border(
                                    1.dp,
                                    if (selected) palette.secondary.copy(alpha = 0.72f)
                                    else Color(0x22FFFFFF),
                                    RoundedCornerShape(16.dp)
                                )
                                .clickable { controller.selectBackground(bg) }
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(palette.secondary.copy(alpha = if (selected) 0.25f else 0.10f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = icon,
                                    contentDescription = null,
                                    tint = if (selected) palette.secondary else palette.textSecondary,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = bg.displayName,
                                    color = palette.textPrimary,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = bg.description,
                                    color = palette.textMuted,
                                    fontSize = 11.sp
                                )
                            }
                            if (selected) {
                                Icon(
                                    imageVector = Icons.Rounded.Check,
                                    contentDescription = null,
                                    tint = palette.secondary,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        // Animation Intensity & Battery Saver
        GlassCard(cornerRadius = 24.dp, contentPadding = PaddingValues(16.dp)) {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                SectionHeader(
                    icon = Icons.Rounded.Speed,
                    title = "Motion & Battery Saver",
                    subtitle = "Tune animation speed for any device",
                    tint = palette.tertiary
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    AnimationIntensity.entries.forEach { level ->
                        val selected = state.animationIntensity == level
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(CircleShape)
                                .background(
                                    if (selected) Brush.horizontalGradient(listOf(palette.primary, palette.secondary))
                                    else Brush.horizontalGradient(listOf(Color(0x660B1222), Color(0x660B1222)))
                                )
                                .border(
                                    1.dp,
                                    if (selected) Color.White.copy(alpha = 0.55f) else palette.glassBorderSide,
                                    CircleShape
                                )
                                .clickable { controller.selectAnimationIntensity(level) }
                                .padding(vertical = 9.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = level.label,
                                color = if (selected) Color(0xFF04070E) else palette.textSecondary,
                                fontSize = 12.sp,
                                fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.Medium
                            )
                        }
                    }
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(Color(0x52090F20))
                        .border(1.dp, palette.glassBorderSide, RoundedCornerShape(16.dp))
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                        Icon(
                            imageVector = Icons.Rounded.BatterySaver,
                            contentDescription = null,
                            tint = if (state.batterySaver) palette.success else palette.textSecondary,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(Modifier.width(10.dp))
                        Column {
                            Text(
                                text = "Ultra Battery Saver",
                                color = palette.textPrimary,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Forces minimal static dark glass backdrop",
                                color = palette.textMuted,
                                fontSize = 11.sp
                            )
                        }
                    }
                    Switch(
                        checked = state.batterySaver,
                        onCheckedChange = { controller.toggleBatterySaver(it) },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = Color(0xFF04070E),
                            checkedTrackColor = palette.success
                        )
                    )
                }
            }
        }

        // Gemini API Key & Model Fallback Order
        GlassCard(cornerRadius = 24.dp, contentPadding = PaddingValues(16.dp)) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    SectionHeader(
                        icon = Icons.Rounded.Key,
                        title = "Gemini API Key",
                        subtitle = "Powers 6-model autonomous cascade",
                        tint = palette.secondary,
                        modifier = Modifier.weight(1f)
                    )
                    StatusPill(
                        text = if (state.isGeminiConfigured) "Saved" else "Empty",
                        color = if (state.isGeminiConfigured) palette.success else palette.warning
                    )
                }

                OutlinedTextField(
                    value = geminiInput,
                    onValueChange = { geminiInput = it },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    placeholder = { Text("AIzaSy...", color = palette.textMuted, fontSize = 13.sp) },
                    visualTransformation = if (showGemini) VisualTransformation.None else PasswordVisualTransformation(),
                    trailingIcon = {
                        IconButton(onClick = { showGemini = !showGemini }) {
                            Icon(
                                imageVector = if (showGemini) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                                contentDescription = null,
                                tint = palette.textSecondary
                            )
                        }
                    },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = Color(0x70070B17),
                        unfocusedContainerColor = Color(0x55070B17),
                        focusedBorderColor = palette.secondary.copy(alpha = 0.78f),
                        unfocusedBorderColor = palette.glassBorderSide,
                        focusedTextColor = palette.textPrimary,
                        unfocusedTextColor = palette.textPrimary
                    ),
                    shape = RoundedCornerShape(14.dp)
                )

                LiquidGlowButton(
                    text = "Save Gemini Key",
                    compact = true,
                    onClick = { controller.saveGeminiApiKey(geminiInput) },
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(Modifier.height(4.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Rounded.Memory,
                        contentDescription = null,
                        tint = palette.primary,
                        modifier = Modifier.size(15.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = "Fallback Priority Order",
                        color = palette.textSecondary,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
                Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                    GEMINI_FALLBACK_MODELS.forEachIndexed { idx, model ->
                        Text(
                            text = "${idx + 1}. $model",
                            color = if (idx == 0) palette.secondary else palette.textMuted,
                            fontSize = 11.sp
                        )
                    }
                }
            }
        }

        // GitHub Token & Repo Status
        GlassCard(cornerRadius = 24.dp, contentPadding = PaddingValues(16.dp)) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    SectionHeader(
                        icon = Icons.Rounded.Shield,
                        title = "GitHub Token & Sync",
                        subtitle = state.githubStatusMessage,
                        tint = palette.primary,
                        modifier = Modifier.weight(1f)
                    )
                    StatusPill(
                        text = if (state.githubUsername.isNotBlank()) "Live" else if (state.isGitHubConfigured) "Saved" else "Idle",
                        color = if (state.githubUsername.isNotBlank()) palette.success else palette.info
                    )
                }

                OutlinedTextField(
                    value = githubInput,
                    onValueChange = { githubInput = it },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    placeholder = { Text("ghp_... or github_pat_...", color = palette.textMuted, fontSize = 13.sp) },
                    visualTransformation = if (showGithub) VisualTransformation.None else PasswordVisualTransformation(),
                    trailingIcon = {
                        IconButton(onClick = { showGithub = !showGithub }) {
                            Icon(
                                imageVector = if (showGithub) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                                contentDescription = null,
                                tint = palette.textSecondary
                            )
                        }
                    },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = Color(0x70070B17),
                        unfocusedContainerColor = Color(0x55070B17),
                        focusedBorderColor = palette.primary.copy(alpha = 0.78f),
                        unfocusedBorderColor = palette.glassBorderSide,
                        focusedTextColor = palette.textPrimary,
                        unfocusedTextColor = palette.textPrimary
                    ),
                    shape = RoundedCornerShape(14.dp)
                )

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    LiquidGlowButton(
                        text = "Save & Verify",
                        compact = true,
                        icon = Icons.Rounded.Sync,
                        onClick = { controller.saveGitHubToken(githubInput) },
                        modifier = Modifier.weight(1f)
                    )
                    GlassPillButton(
                        text = "Clear All",
                        icon = Icons.Rounded.DeleteOutline,
                        tint = palette.error,
                        onClick = {
                            geminiInput = ""
                            githubInput = ""
                            controller.clearCredentials()
                        }
                    )
                }
            }
        }

        // About / App Version Card
        GlassCard(cornerRadius = 24.dp, strongSurface = true, contentPadding = PaddingValues(18.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                LiquidGlassLogo(size = 54.dp, animated = true)
                Spacer(Modifier.width(14.dp))
                Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Text(
                        text = "Minx AI Studio",
                        color = palette.textPrimary,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Text(
                        text = "Extreme Liquid Glass Edition • v2.0",
                        color = palette.secondary,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = "com.minxaistudio.app • Signing Preserved",
                        color = palette.textMuted,
                        fontSize = 11.sp
                    )
                }
            }
        }
    }
}

@Composable
private fun SectionHeader(
    icon: ImageVector,
    title: String,
    subtitle: String,
    tint: Color,
    modifier: Modifier = Modifier
) {
    val palette = LocalLiquidPalette.current
    Row(modifier = modifier, verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(34.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(tint.copy(alpha = 0.16f))
                .border(1.dp, tint.copy(alpha = 0.42f), RoundedCornerShape(10.dp)),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(18.dp))
        }
        Spacer(Modifier.width(10.dp))
        Column {
            Text(
                text = title,
                color = palette.textPrimary,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = subtitle,
                color = palette.textMuted,
                fontSize = 11.sp
            )
        }
    }
}

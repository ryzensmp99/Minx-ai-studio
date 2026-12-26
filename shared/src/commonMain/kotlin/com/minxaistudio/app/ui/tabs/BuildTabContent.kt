package com.minxaistudio.app.ui.tabs

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoFixHigh
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.Computer
import androidx.compose.material.icons.filled.Extension
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.RocketLaunch
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.minxaistudio.app.state.BuildTarget
import com.minxaistudio.app.state.StudioStateHolder
import com.minxaistudio.app.state.StudioUiState
import com.minxaistudio.app.theme.MinxNeonTheme
import com.minxaistudio.app.ui.components.neonSpringClick
import com.minxaistudio.app.ui.components.pulsingNeonBorder

@Composable
fun BuildTabContent(
    state: StudioUiState,
    stateHolder: StudioStateHolder
) {
    val neon = MinxNeonTheme.colors
    val scrollState = rememberScrollState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        // Header status indicator
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(Color(0xFF0F1524))
                .border(1.dp, Color(0x33FFFFFF), RoundedCornerShape(12.dp))
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.Bolt,
                    contentDescription = null,
                    tint = neon.primary,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Autonomous Studio Engine v1.0.0",
                    color = Color.White,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .clip(RoundedCornerShape(4.dp))
                        .background(if (state.isGeminiConfigured) neon.primary else Color(0xFFF59E0B))
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = if (state.isGeminiConfigured) "Gemini Ready" else "Gemini Standby",
                    color = neon.textSecondary,
                    fontSize = 11.sp
                )
            }
        }

        // Target Selector Grid
        Text(
            text = "TARGET ARCHITECTURE",
            color = neon.secondary,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 1.2.sp
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            BuildTarget.entries.forEach { target ->
                val isSelected = target == state.selectedTarget
                val bgAnim by animateColorAsState(
                    if (isSelected) neon.primary.copy(alpha = 0.2f) else Color(0xFF0E1322),
                    label = "targetBg"
                )
                val borderAnim by animateColorAsState(
                    if (isSelected) neon.primary else Color(0x22FFFFFF),
                    label = "targetBorder"
                )

                val icon: ImageVector = when (target) {
                    BuildTarget.ANDROID_APK -> Icons.Default.PhoneAndroid
                    BuildTarget.WINDOWS_EXE -> Icons.Default.Computer
                    BuildTarget.KMP_SHARED -> Icons.Default.Code
                    BuildTarget.MINECRAFT_PLUGIN -> Icons.Default.Extension
                }

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(12.dp))
                        .background(bgAnim)
                        .border(1.2.dp, borderAnim, RoundedCornerShape(12.dp))
                        .neonSpringClick { stateHolder.selectBuildTarget(target) }
                        .padding(vertical = 12.dp, horizontal = 6.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = target.title,
                        tint = if (isSelected) neon.primary else neon.textSecondary,
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = target.title,
                        color = if (isSelected) Color.White else neon.textSecondary,
                        fontSize = 10.5.sp,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                        maxLines = 1
                    )
                    Text(
                        text = target.artifactExt,
                        color = if (isSelected) neon.secondary else Color(0xFF64748B),
                        fontSize = 9.sp,
                        fontFamily = FontFamily.Monospace
                    )
                }
            }
        }

        // Prompt text input
        Text(
            text = "AUTONOMOUS PROMPT SPECIFICATION",
            color = neon.secondary,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 1.2.sp
        )

        OutlinedTextField(
            value = state.buildPrompt,
            onValueChange = { stateHolder.updateBuildPrompt(it) },
            modifier = Modifier
                .fillMaxWidth()
                .height(130.dp),
            placeholder = {
                Text(
                    text = "Describe the application or feature to autonomously construct (e.g. High-performance offline cache + reactive neon charts with 10-attempt auto-heal)...",
                    color = Color(0xFF64748B),
                    fontSize = 12.5.sp
                )
            },
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = Color(0xFF090D17),
                unfocusedContainerColor = Color(0xFF090D17),
                focusedBorderColor = neon.primary,
                unfocusedBorderColor = Color(0x33FFFFFF),
                focusedTextColor = Color.White,
                unfocusedTextColor = Color(0xFFE2E8F0)
            ),
            shape = RoundedCornerShape(12.dp)
        )

        // Actions: Launch Autonomous Build (pulsing neon border) & Reset / Retry Buttons
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(
                    Brush.horizontalGradient(
                        listOf(neon.primary, neon.secondary)
                    )
                )
                .pulsingNeonBorder(shape = RoundedCornerShape(14.dp), pulseColor = neon.primary)
                .neonSpringClick {
                    stateHolder.launchAutonomousBuild()
                }
                .padding(vertical = 15.dp),
            contentAlignment = Alignment.Center
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.RocketLaunch,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = "LAUNCH AUTONOMOUS BUILD",
                    color = Color.White,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Black,
                    letterSpacing = 1.5.sp
                )
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Reset for New Build button
            Box(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(10.dp))
                    .background(Color(0xFF141926))
                    .border(1.dp, Color(0x33FFFFFF), RoundedCornerShape(10.dp))
                    .neonSpringClick { stateHolder.resetBuildForm() }
                    .padding(vertical = 11.dp),
                contentAlignment = Alignment.Center
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Refresh,
                        contentDescription = null,
                        tint = neon.textSecondary,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Reset Form",
                        color = Color.White,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            // Retry Cached Build
            val hasCached = state.cachedLastPrompt.isNotBlank()
            Box(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(10.dp))
                    .background(if (hasCached) Color(0xFF1A1A30) else Color(0xFF101420))
                    .border(
                        1.dp,
                        if (hasCached) neon.primary.copy(alpha = 0.5f) else Color(0x1AFFFFFF),
                        RoundedCornerShape(10.dp)
                    )
                    .neonSpringClick(enabled = hasCached) { stateHolder.retryLastBuild() }
                    .padding(vertical = 11.dp),
                contentAlignment = Alignment.Center
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.AutoFixHigh,
                        contentDescription = null,
                        tint = if (hasCached) neon.primary else Color(0xFF555566),
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Retry Last Input",
                        color = if (hasCached) Color.White else Color(0xFF666677),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }

        // Engine specs summary card
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(Color(0xFF090D18))
                .border(1.dp, Color(0x22FFFFFF), RoundedCornerShape(12.dp))
                .padding(14.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "MULTI-MODEL SYNTHESIZER CAPABILITIES",
                    color = neon.primary,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp
                )
                Text(
                    text = "• Fallback Engine: helium → flash → hydrogen → flash-lite → neon → pro-preview\n• Auto-Heal Controller: 10 autonomous healing iterations with AST verification\n• Extended model timeout: 120s–180s with 2s–4s fast backoff on HTTP 404/429/503",
                    color = neon.textSecondary,
                    fontSize = 11.sp,
                    lineHeight = 16.sp,
                    fontFamily = FontFamily.Monospace
                )
            }
        }
    }
}

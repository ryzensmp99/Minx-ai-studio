package com.minxaistudio.app.ui.tabs

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.VpnKey
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.minxaistudio.app.state.StudioStateHolder
import com.minxaistudio.app.state.StudioUiState
import com.minxaistudio.app.theme.MinxNeonTheme
import com.minxaistudio.app.theme.MinxThemePreset
import com.minxaistudio.app.ui.components.neonSpringClick

@Composable
fun SettingsTabContent(
    state: StudioUiState,
    stateHolder: StudioStateHolder
) {
    val neon = MinxNeonTheme.colors
    val scrollState = rememberScrollState()

    var gitHubInput by remember(state.githubToken) { mutableStateOf(state.githubToken) }
    var geminiInput by remember(state.geminiApiKey) { mutableStateOf(state.geminiApiKey) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        // Theme Switcher Section
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.Palette,
                    contentDescription = null,
                    tint = neon.primary,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "DYNAMIC THEME & NEON ACCENTS",
                    color = Color.White,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.2.sp
                )
            }
            Text(
                text = "Select an accent color palette to update all buttons, active tabs, glowing borders, progress bars, and logo aura:",
                color = neon.textSecondary,
                fontSize = 11.5.sp
            )

            // Glowing Circular Swatches: Neon Purple, Neon Pink, Cyber Cyan, Emerald Green, Sunset Orange
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(Color(0xFF0D1222))
                    .border(1.dp, Color(0x2BFFFFFF), RoundedCornerShape(14.dp))
                    .padding(14.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                MinxThemePreset.entries.forEach { preset ->
                    val isSelected = preset == state.selectedTheme
                    val borderAnim by animateColorAsState(
                        if (isSelected) Color.White else Color.Transparent,
                        tween(300),
                        label = "swatchBorder"
                    )

                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(46.dp)
                                .shadow(
                                    elevation = if (isSelected) 16.dp else 4.dp,
                                    shape = CircleShape,
                                    spotColor = preset.primaryColor,
                                    ambientColor = preset.glowColor
                                )
                                .clip(CircleShape)
                                .background(preset.primaryColor)
                                .border(if (isSelected) 2.5.dp else 0.dp, borderAnim, CircleShape)
                                .neonSpringClick {
                                    stateHolder.selectTheme(preset)
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            if (isSelected) {
                                Icon(
                                    imageVector = Icons.Default.Check,
                                    contentDescription = "Selected",
                                    tint = Color.White,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                        }

                        Text(
                            text = preset.displayName,
                            color = if (isSelected) Color.White else neon.textSecondary,
                            fontSize = 10.sp,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                        )
                    }
                }
            }
        }

        // API Credentials Section
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.VpnKey,
                    contentDescription = null,
                    tint = neon.secondary,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "API CREDENTIALS & INTEGRATIONS",
                    color = Color.White,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.2.sp
                )
            }

            // GitHub Token Input
            Text(
                text = "GitHub Personal Access Token (CI/CD sync & artifact upload)",
                color = neon.textSecondary,
                fontSize = 11.sp
            )
            OutlinedTextField(
                value = gitHubInput,
                onValueChange = { gitHubInput = it },
                modifier = Modifier.fillMaxWidth(),
                placeholder = { Text("ghp_xxxxxxxxxxxxxxxxxxxx", color = Color(0xFF64748B), fontSize = 12.sp) },
                visualTransformation = PasswordVisualTransformation(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = Color(0xFF0A0E1A),
                    unfocusedContainerColor = Color(0xFF0A0E1A),
                    focusedBorderColor = neon.primary,
                    unfocusedBorderColor = Color(0x33FFFFFF),
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color(0xFFE2E8F0)
                ),
                shape = RoundedCornerShape(10.dp)
            )

            // Gemini API Key Input
            Text(
                text = "Google Gemini API Key (Multi-fallback autonomous synthesizer)",
                color = neon.textSecondary,
                fontSize = 11.sp
            )
            OutlinedTextField(
                value = geminiInput,
                onValueChange = { geminiInput = it },
                modifier = Modifier.fillMaxWidth(),
                placeholder = { Text("AIzaSyxxxxxxxxxxxxxxxxxxxx", color = Color(0xFF64748B), fontSize = 12.sp) },
                visualTransformation = PasswordVisualTransformation(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = Color(0xFF0A0E1A),
                    unfocusedContainerColor = Color(0xFF0A0E1A),
                    focusedBorderColor = neon.primary,
                    unfocusedBorderColor = Color(0x33FFFFFF),
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color(0xFFE2E8F0)
                ),
                shape = RoundedCornerShape(10.dp)
            )

            // Save Credentials Button
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(neon.primary)
                    .neonSpringClick {
                        stateHolder.saveGitHubToken(gitHubInput)
                        stateHolder.saveGeminiApiKey(geminiInput)
                    }
                    .padding(vertical = 12.dp),
                contentAlignment = Alignment.Center
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Save,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Save Persistent Credentials",
                        color = Color.White,
                        fontSize = 12.5.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            // Clear Keys Button
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(Color(0xFF1B141C))
                    .border(1.dp, Color(0xFFEF4444).copy(alpha = 0.5f), RoundedCornerShape(10.dp))
                    .neonSpringClick {
                        gitHubInput = ""
                        geminiInput = ""
                        stateHolder.clearCredentials()
                    }
                    .padding(vertical = 11.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Clear All Stored Credentials",
                    color = Color(0xFFFCA5A5),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}

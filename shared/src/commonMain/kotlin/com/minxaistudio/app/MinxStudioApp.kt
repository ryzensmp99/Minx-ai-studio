package com.minxaistudio.app

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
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
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.minxaistudio.app.storage.PlatformStorage

enum class StudioTab(val title: String, val icon: ImageVector) {
    BUILD("Build", Icons.Default.Build),
    LIVE("Live", Icons.Default.PlayArrow),
    PROJECTS("Projects", Icons.Default.List),
    SETTINGS("Settings", Icons.Default.Settings)
}

@Composable
fun MinxStudioApp(storage: PlatformStorage? = null) {
    var activeTab by remember { mutableStateOf(StudioTab.BUILD) }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = Color(0xFF060913)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(
                            Color(0xFF070B16),
                            Color(0xFF0B1124),
                            Color(0xFF050811)
                        )
                    )
                )
        ) {
            // 1. Minx AI Studio Top Header Bar
            StudioHeaderBar()

            // 2. Liquid Glass Pill-Shaped Tab Switcher right below the header
            LiquidGlassTabSwitcher(
                activeTab = activeTab,
                onTabSelected = { activeTab = it }
            )

            // 3. Screen Content (Bottom Navigation Bar removed)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
            ) {
                when (activeTab) {
                    StudioTab.BUILD -> BuildScreenContent()
                    StudioTab.LIVE -> LiveScreenContent()
                    StudioTab.PROJECTS -> ProjectsScreenContent()
                    StudioTab.SETTINGS -> SettingsScreenContent()
                }
            }
        }
    }
}

@Composable
private fun StudioHeaderBar() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .windowInsetsPadding(WindowInsets.statusBars)
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color(0xF00B1124),
                        Color(0xE0070B16)
                    )
                )
            )
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(
                        Brush.linearGradient(
                            listOf(Color(0xFF00E5FF), Color(0xFFA855F7))
                        )
                    )
                    .border(1.dp, Color(0x66FFFFFF), RoundedCornerShape(12.dp)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "M",
                    color = Color.White,
                    fontWeight = FontWeight.Black,
                    fontSize = 20.sp
                )
            }
            Spacer(modifier = Modifier.width(10.dp))
            Column {
                Text(
                    text = "Minx AI Studio",
                    color = Color.White,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.5.sp
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(6.dp)
                            .clip(CircleShape)
                            .background(Color(0xFF10B981))
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "NEURAL ENGINE ACTIVE",
                        color = Color(0xFF00E5FF),
                        fontSize = 9.sp,
                        fontWeight = FontWeight.SemiBold,
                        letterSpacing = 0.8.sp
                    )
                }
            }
        }

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(16.dp))
                    .background(Color(0x2200E5FF))
                    .border(1.dp, Color(0x4400E5FF), RoundedCornerShape(16.dp))
                    .padding(horizontal = 10.dp, vertical = 4.dp)
            ) {
                Text(
                    text = "v2.0",
                    color = Color(0xFF00E5FF),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
private fun LiquidGlassTabSwitcher(
    activeTab: StudioTab,
    onTabSelected: (StudioTab) -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp, vertical = 6.dp)
    ) {
        // Pill-shaped Liquid Glass outer container
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(32.dp))
                .background(
                    Brush.horizontalGradient(
                        listOf(
                            Color(0xCC0D1426),
                            Color(0xCC111B34),
                            Color(0xCC0D1426)
                        )
                    )
                )
                .border(
                    width = 1.2.dp,
                    brush = Brush.horizontalGradient(
                        listOf(
                            Color(0x6600E5FF),
                            Color(0x44A855F7),
                            Color(0x6600E5FF)
                        )
                    ),
                    shape = RoundedCornerShape(32.dp)
                )
                .padding(4.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                StudioTab.entries.forEach { tab ->
                    val isSelected = activeTab == tab
                    val bgBrush = if (isSelected) {
                        Brush.horizontalGradient(
                            listOf(
                                Color(0xDD00E5FF),
                                Color(0xDDA855F7)
                            )
                        )
                    } else {
                        Brush.horizontalGradient(
                            listOf(Color.Transparent, Color.Transparent)
                        )
                    }

                    val iconColor by animateColorAsState(
                        targetValue = if (isSelected) Color.White else Color(0xFF94A3B8),
                        animationSpec = tween(220)
                    )
                    val textColor by animateColorAsState(
                        targetValue = if (isSelected) Color.White else Color(0xFF94A3B8),
                        animationSpec = tween(220)
                    )

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(26.dp))
                            .background(bgBrush)
                            .clickable { onTabSelected(tab) }
                            .padding(vertical = 8.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                imageVector = tab.icon,
                                contentDescription = tab.title,
                                tint = iconColor,
                                modifier = Modifier.size(15.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = tab.title,
                                color = textColor,
                                fontSize = 12.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun BuildScreenContent() {
    val engines = listOf(
        "Claude 3.5 Sonnet" to "Anthropic (200k context)",
        "GPT-4o Omni" to "OpenAI (High reasoning)",
        "DeepSeek-R1" to "DeepSeek (Code synth)",
        "Gemini 1.5 Pro" to "Google (1M context)",
        "Minx Neural v2.5" to "Built-in (Ultra low latency)"
    )
    var selectedEngine by remember { mutableStateOf(engines[0].first) }

    val workflows = listOf(
        "Full App Synthesis",
        "Liquid Glass Refactor",
        "Agentic Test Suite",
        "CI/CD Release Pipeline"
    )
    var selectedWorkflow by remember { mutableStateOf(workflows[0]) }

    var promptText by remember {
        mutableStateOf("Synthesize a sleek Liquid Glass dashboard with real-time hardware telemetry and dynamic animations.")
    }
    var isGenerating by remember { mutableStateOf(false) }
    var consoleLogs by remember {
        mutableStateOf(
            listOf(
                "[Minx Engine] Initialized neural context.",
                "[Minx Engine] Architecture set to Compose Multiplatform.",
                "[Minx Engine] Ready for synthesis request."
            )
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Engine Selector Card
        GlassCard {
            Column(modifier = Modifier.padding(14.dp)) {
                Text(
                    text = "AI Neural Engine",
                    color = Color(0xFF00E5FF),
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    engines.forEach { (name, _) ->
                        val isSel = selectedEngine == name
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(14.dp))
                                .background(if (isSel) Color(0x3300E5FF) else Color(0x18FFFFFF))
                                .border(
                                    1.dp,
                                    if (isSel) Color(0xFF00E5FF) else Color(0x28FFFFFF),
                                    RoundedCornerShape(14.dp)
                                )
                                .clickable { selectedEngine = name }
                                .padding(horizontal = 12.dp, vertical = 7.dp)
                        ) {
                            Text(
                                text = name,
                                color = if (isSel) Color(0xFF00E5FF) else Color(0xFFCBD5E1),
                                fontSize = 12.sp,
                                fontWeight = if (isSel) FontWeight.Bold else FontWeight.Normal
                            )
                        }
                    }
                }
            }
        }

        // Autonomous Workflow Selector
        GlassCard {
            Column(modifier = Modifier.padding(14.dp)) {
                Text(
                    text = "Autonomous Workflow",
                    color = Color(0xFFA855F7),
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    workflows.forEach { wf ->
                        val isSel = selectedWorkflow == wf
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(14.dp))
                                .background(if (isSel) Color(0x33A855F7) else Color(0x18FFFFFF))
                                .border(
                                    1.dp,
                                    if (isSel) Color(0xFFA855F7) else Color(0x28FFFFFF),
                                    RoundedCornerShape(14.dp)
                                )
                                .clickable { selectedWorkflow = wf }
                                .padding(horizontal = 12.dp, vertical = 7.dp)
                        ) {
                            Text(
                                text = wf,
                                color = if (isSel) Color(0xFFD8B4FE) else Color(0xFFCBD5E1),
                                fontSize = 12.sp,
                                fontWeight = if (isSel) FontWeight.Bold else FontWeight.Normal
                            )
                        }
                    }
                }
            }
        }

        // Specification & Prompt Editor
        GlassCard {
            Column(modifier = Modifier.padding(14.dp)) {
                Text(
                    text = "Build Specification",
                    color = Color.White,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = promptText,
                    onValueChange = { promptText = it },
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color(0xFFE2E8F0),
                        focusedBorderColor = Color(0xFF00E5FF),
                        unfocusedBorderColor = Color(0x33FFFFFF),
                        cursorColor = Color(0xFF00E5FF)
                    ),
                    shape = RoundedCornerShape(12.dp),
                    minLines = 3,
                    maxLines = 5
                )
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(20.dp))
                            .background(
                                Brush.horizontalGradient(
                                    listOf(Color(0xFF00E5FF), Color(0xFF6366F1))
                                )
                            )
                            .clickable {
                                isGenerating = true
                                consoleLogs = consoleLogs + listOf(
                                    "[Minx Engine] Dispatching workflow '$selectedWorkflow' via $selectedEngine...",
                                    "[Minx Engine] Synthesizing liquid glass components... OK",
                                    "[Minx Engine] Generated 14 source files with zero lint warnings."
                                )
                                isGenerating = false
                            }
                            .padding(horizontal = 18.dp, vertical = 9.dp)
                    ) {
                        Text(
                            text = if (isGenerating) "Synthesizing..." else "Synthesize Codebase",
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp
                        )
                    }
                }
            }
        }

        // Real-time Terminal Log
        GlassCard {
            Column(modifier = Modifier.padding(14.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Engine Console",
                        color = Color(0xFF64748B),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = "Latency: 28ms",
                        color = Color(0xFF10B981),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(Color(0xFF050811))
                        .border(1.dp, Color(0x20FFFFFF), RoundedCornerShape(10.dp))
                        .padding(10.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    consoleLogs.takeLast(6).forEach { log ->
                        Text(
                            text = log,
                            color = Color(0xFF94A3B8),
                            fontSize = 11.sp,
                            fontFamily = FontFamily.Monospace
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun LiveScreenContent() {
    var deviceMode by remember { mutableStateOf("Phone") }
    var counterValue by remember { mutableStateOf(42) }
    var toggleState by remember { mutableStateOf(true) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Device Selector Row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Live Interactive Sandbox",
                color = Color.White,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold
            )
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                listOf("Phone", "Tablet", "Desktop").forEach { mode ->
                    val isSel = deviceMode == mode
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .background(if (isSel) Color(0x3300E5FF) else Color(0x18FFFFFF))
                            .border(1.dp, if (isSel) Color(0xFF00E5FF) else Color(0x28FFFFFF), RoundedCornerShape(12.dp))
                            .clickable { deviceMode = mode }
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = mode,
                            color = if (isSel) Color(0xFF00E5FF) else Color(0xFF94A3B8),
                            fontSize = 11.sp,
                            fontWeight = if (isSel) FontWeight.Bold else FontWeight.Normal
                        )
                    }
                }
            }
        }

        // Live Rendered UI Preview Card
        GlassCard {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Quantum Metric Card",
                        color = Color.White,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(Color(0x3310B981))
                            .padding(horizontal = 8.dp, vertical = 3.dp)
                    ) {
                        Text(
                            text = "60 FPS • HOT RELOAD",
                            color = Color(0xFF10B981),
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                // Interactive Controls inside Preview
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Active Shaders: $counterValue",
                        color = Color(0xFFCBD5E1),
                        fontSize = 13.sp
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .clip(CircleShape)
                                .background(Color(0x28FFFFFF))
                                .clickable { counterValue-- },
                            contentAlignment = Alignment.Center
                        ) {
                            Text("-", color = Color.White, fontWeight = FontWeight.Bold)
                        }
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .clip(CircleShape)
                                .background(Color(0xFF00E5FF))
                                .clickable { counterValue++ },
                            contentAlignment = Alignment.Center
                        ) {
                            Text("+", color = Color.Black, fontWeight = FontWeight.Bold)
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Dynamic Frosted Refraction",
                        color = Color(0xFFCBD5E1),
                        fontSize = 13.sp
                    )
                    Switch(
                        checked = toggleState,
                        onCheckedChange = { toggleState = it },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = Color.White,
                            checkedTrackColor = Color(0xFF00E5FF),
                            uncheckedThumbColor = Color(0xFF94A3B8),
                            uncheckedTrackColor = Color(0x33FFFFFF)
                        )
                    )
                }
            }
        }

        // Diagnostics telemetry
        GlassCard {
            Column(modifier = Modifier.padding(14.dp)) {
                Text(
                    text = "Runtime Glass Telemetry",
                    color = Color(0xFF94A3B8),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    TelemetryItem("Frame Time", "16.4 ms", Color(0xFF10B981))
                    TelemetryItem("Memory", "48 MB", Color(0xFF00E5FF))
                    TelemetryItem("GPU Load", "22%", Color(0xFFA855F7))
                    TelemetryItem("Backdrop", "Aurora", Color(0xFFF59E0B))
                }
            }
        }
    }
}

@Composable
private fun TelemetryItem(label: String, value: String, color: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(text = value, color = color, fontSize = 14.sp, fontWeight = FontWeight.Bold)
        Text(text = label, color = Color(0xFF64748B), fontSize = 10.sp)
    }
}

@Composable
private fun ProjectsScreenContent() {
    val projects = listOf(
        Triple("Minx-AI-Studio", "ryzensmp99/Minx-AI-Studio", "main • Success"),
        Triple("LiquidGlass-Kit", "ryzensmp99/liquidglass-kit", "main • Ready"),
        Triple("Neural-Agent-Flow", "ryzensmp99/neural-agent-flow", "dev • Building"),
        Triple("Obsidian-Glass-UI", "ryzensmp99/obsidian-glass-ui", "v2.0 • Ready")
    )

    var searchQuery by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Search Field
        OutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            modifier = Modifier.fillMaxWidth(),
            placeholder = {
                Text("Search projects, repositories...", color = Color(0xFF64748B), fontSize = 13.sp)
            },
            leadingIcon = {
                Icon(Icons.Default.Search, contentDescription = null, tint = Color(0xFF00E5FF))
            },
            colors = OutlinedTextFieldDefaults.colors(
                focusedTextColor = Color.White,
                unfocusedTextColor = Color(0xFFE2E8F0),
                focusedBorderColor = Color(0xFF00E5FF),
                unfocusedBorderColor = Color(0x33FFFFFF)
            ),
            shape = RoundedCornerShape(16.dp),
            singleLine = true
        )

        // Projects List
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(projects.filter { it.first.contains(searchQuery, ignoreCase = true) }) { (name, repo, status) ->
                GlassCard {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text(
                                text = name,
                                color = Color.White,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = repo,
                                color = Color(0xFF00E5FF),
                                fontSize = 11.sp
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = status,
                                color = Color(0xFF94A3B8),
                                fontSize = 10.sp
                            )
                        }

                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(14.dp))
                                .background(Color(0x2400E5FF))
                                .border(1.dp, Color(0x4400E5FF), RoundedCornerShape(14.dp))
                                .clickable { }
                                .padding(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Text(
                                text = "Inspect",
                                color = Color(0xFF00E5FF),
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SettingsScreenContent() {
    val accents = listOf("Cyan", "Violet", "Emerald", "Rose", "Amber", "Cobalt")
    var selectedAccent by remember { mutableStateOf("Cyan") }

    val backdropStyles = listOf("Aurora", "Stars", "Snow", "Particles", "Static")
    var selectedBackdrop by remember { mutableStateOf("Aurora") }

    var ambientShaderEnabled by remember { mutableStateOf(true) }
    var hapticFeedbackEnabled by remember { mutableStateOf(true) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Accent Color Selection
        GlassCard {
            Column(modifier = Modifier.padding(14.dp)) {
                Text(
                    text = "Liquid Glass Accent Preset",
                    color = Color.White,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    accents.forEach { accent ->
                        val isSel = selectedAccent == accent
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(14.dp))
                                .background(if (isSel) Color(0x3300E5FF) else Color(0x18FFFFFF))
                                .border(
                                    1.dp,
                                    if (isSel) Color(0xFF00E5FF) else Color(0x28FFFFFF),
                                    RoundedCornerShape(14.dp)
                                )
                                .clickable { selectedAccent = accent }
                                .padding(horizontal = 12.dp, vertical = 7.dp)
                        ) {
                            Text(
                                text = accent,
                                color = if (isSel) Color(0xFF00E5FF) else Color(0xFFCBD5E1),
                                fontSize = 12.sp,
                                fontWeight = if (isSel) FontWeight.Bold else FontWeight.Normal
                            )
                        }
                    }
                }
            }
        }

        // Backdrop Animation Style
        GlassCard {
            Column(modifier = Modifier.padding(14.dp)) {
                Text(
                    text = "Backdrop Shader Simulation",
                    color = Color.White,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    backdropStyles.forEach { style ->
                        val isSel = selectedBackdrop == style
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(14.dp))
                                .background(if (isSel) Color(0x33A855F7) else Color(0x18FFFFFF))
                                .border(
                                    1.dp,
                                    if (isSel) Color(0xFFA855F7) else Color(0x28FFFFFF),
                                    RoundedCornerShape(14.dp)
                                )
                                .clickable { selectedBackdrop = style }
                                .padding(horizontal = 12.dp, vertical = 7.dp)
                        ) {
                            Text(
                                text = style,
                                color = if (isSel) Color(0xFFD8B4FE) else Color(0xFFCBD5E1),
                                fontSize = 12.sp,
                                fontWeight = if (isSel) FontWeight.Bold else FontWeight.Normal
                            )
                        }
                    }
                }
            }
        }

        // Engine & Glass Settings Toggles
        GlassCard {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "Glass Engine Preferences",
                    color = Color.White,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Ambient Glass Overlay", color = Color(0xFFCBD5E1), fontSize = 13.sp)
                    Switch(
                        checked = ambientShaderEnabled,
                        onCheckedChange = { ambientShaderEnabled = it },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = Color.White,
                            checkedTrackColor = Color(0xFF00E5FF)
                        )
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Tactile Glass Haptics", color = Color(0xFFCBD5E1), fontSize = 13.sp)
                    Switch(
                        checked = hapticFeedbackEnabled,
                        onCheckedChange = { hapticFeedbackEnabled = it },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = Color.White,
                            checkedTrackColor = Color(0xFF00E5FF)
                        )
                    )
                }
            }
        }

        // App & Build Info Card
        GlassCard {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = "Minx AI Studio",
                    color = Color(0xFF00E5FF),
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold
                )
                Text("Package: com.minxaistudio.app", color = Color(0xFF94A3B8), fontSize = 11.sp)
                Text("Repository: ryzensmp99/Minx-AI-Studio", color = Color(0xFF94A3B8), fontSize = 11.sp)
                Text("Build Status: Verified CI Release Pipeline Active", color = Color(0xFF10B981), fontSize = 11.sp)
            }
        }
    }
}

@Composable
private fun GlassCard(content: @Composable () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xCC0E1528)),
        border = CardDefaults.outlinedCardBorder().copy(
            width = 1.dp,
            brush = Brush.horizontalGradient(
                listOf(
                    Color(0x3300E5FF),
                    Color(0x22A855F7),
                    Color(0x3300E5FF)
                )
            )
        )
    ) {
        content()
    }
}

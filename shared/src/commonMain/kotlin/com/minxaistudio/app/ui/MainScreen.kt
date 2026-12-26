package com.minxaistudio.app.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.FolderSpecial
import androidx.compose.material.icons.filled.PlayCircle
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.minxaistudio.app.state.StudioStateHolder
import com.minxaistudio.app.state.StudioTab
import com.minxaistudio.app.state.StudioUiState
import com.minxaistudio.app.theme.MinxNeonTheme
import com.minxaistudio.app.ui.components.neonSpringClick
import com.minxaistudio.app.ui.tabs.BuildTabContent
import com.minxaistudio.app.ui.tabs.LiveTabContent
import com.minxaistudio.app.ui.tabs.ProjectsTabContent
import com.minxaistudio.app.ui.tabs.SettingsTabContent

@Composable
fun MainScreen(
    state: StudioUiState,
    stateHolder: StudioStateHolder
) {
    val neon = MinxNeonTheme.colors

    Scaffold(
        containerColor = neon.background,
        bottomBar = {
            StudioBottomBar(activeTab = state.activeTab, onTabSelected = { stateHolder.selectTab(it) })
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .statusBarsPadding()
        ) {
            // Studio Top Neon Header
            StudioTopHeader(selectedThemeDisplayName = state.selectedTheme.displayName)

            // Fluid AnimatedContent Tab Transitions
            AnimatedContent(
                targetState = state.activeTab,
                transitionSpec = { (fadeIn(tween(250)) + slideInHorizontally(tween(250)) { it / 5 })
                    .togetherWith(fadeOut(tween(200)) + slideOutHorizontally(tween(200)) { -it / 5 }) },
                label = "tabTransition",
                modifier = Modifier.weight(1f)
            ) { tab ->
                when (tab) {
                    StudioTab.BUILD -> BuildTabContent(state = state, stateHolder = stateHolder)
                    StudioTab.LIVE -> LiveTabContent(state = state, stateHolder = stateHolder)
                    StudioTab.PROJECTS -> ProjectsTabContent(state = state, stateHolder = stateHolder)
                    StudioTab.SETTINGS -> SettingsTabContent(state = state, stateHolder = stateHolder)
                }
            }
        }
    }
}

@Composable
private fun StudioTopHeader(selectedThemeDisplayName: String) {
    val neon = MinxNeonTheme.colors

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            // Logo aura
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .shadow(10.dp, CircleShape, spotColor = neon.glow, ambientColor = neon.primary)
                    .clip(CircleShape)
                    .background(Color(0xFF0F1424))
                    .border(1.5.dp, neon.primary, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "M",
                    color = neon.primary,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Black,
                    fontFamily = FontFamily.Monospace
                )
            }
            Spacer(modifier = Modifier.width(10.dp))
            Column {
                Text(
                    text = "MINX AI STUDIO",
                    color = Color.White,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Black,
                    letterSpacing = 1.2.sp
                )
                Text(
                    text = "AUTONOMOUS IDE • $selectedThemeDisplayName",
                    color = neon.secondary,
                    fontSize = 9.sp,
                    letterSpacing = 1.sp
                )
            }
        }
    }
}

@Composable
private fun StudioBottomBar(
    activeTab: StudioTab,
    onTabSelected: (StudioTab) -> Unit
) {
    val neon = MinxNeonTheme.colors

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp))
            .background(Color(0xFF0A0E1A))
            .border(1.dp, Color(0x22FFFFFF), RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp))
            .padding(horizontal = 8.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceAround,
        verticalAlignment = Alignment.CenterVertically
    ) {
        StudioTab.entries.forEach { tab ->
            val isSelected = tab == activeTab
            val icon: ImageVector = when (tab) {
                StudioTab.BUILD -> Icons.Default.Build
                StudioTab.LIVE -> Icons.Default.PlayCircle
                StudioTab.PROJECTS -> Icons.Default.FolderSpecial
                StudioTab.SETTINGS -> Icons.Default.Settings
            }

            val animColor by animateColorAsState(
                if (isSelected) neon.primary else Color(0xFF64748B),
                tween(300),
                label = "tabColor"
            )

            Column(
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .neonSpringClick { onTabSelected(tab) }
                    .padding(horizontal = 14.dp, vertical = 6.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = tab.label,
                    tint = animColor,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.height(3.dp))
                Text(
                    text = tab.label,
                    color = animColor,
                    fontSize = 10.5.sp,
                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                )
            }
        }
    }
}

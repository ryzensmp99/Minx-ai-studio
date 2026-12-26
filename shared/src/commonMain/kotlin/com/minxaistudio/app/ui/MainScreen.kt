package com.minxaistudio.app.ui

import androidx.compose.animation.Crossfade
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Build
import androidx.compose.material.icons.rounded.Folder
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Terminal
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.minxaistudio.app.state.StudioStateHolder
import com.minxaistudio.app.state.StudioTab
import com.minxaistudio.app.state.StudioUiState
import com.minxaistudio.app.theme.LocalMinxTheme
import com.minxaistudio.app.ui.components.MinxLogo
import com.minxaistudio.app.ui.screens.BuildScreen
import com.minxaistudio.app.ui.screens.LiveScreen
import com.minxaistudio.app.ui.screens.ProjectsScreen
import com.minxaistudio.app.ui.screens.SettingsScreen

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen(
    state: StudioUiState,
    stateHolder: StudioStateHolder
) {
    val theme = LocalMinxTheme.current

    BoxWithConstraints(modifier = Modifier.fillMaxSize().background(theme.background)) {
        val useRail = maxWidth >= 680.dp

        Scaffold(
            containerColor = theme.background,
            topBar = {
                Column {
                    TopAppBar(
                        colors = TopAppBarDefaults.topAppBarColors(
                            containerColor = theme.surface,
                            titleContentColor = theme.textPrimary
                        ),
                        title = {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                MinxLogo(size = 32.dp, glowIntensity = 0.55f)
                                Spacer(modifier = Modifier.width(12.dp))
                                Column {
                                    Text(
                                        text = "Minx AI Studio",
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 18.sp,
                                        color = theme.textPrimary
                                    )
                                    Text(
                                        text = state.activeTab.label.uppercase() + " WORKSPACE",
                                        fontFamily = FontFamily.Monospace,
                                        fontSize = 10.sp,
                                        color = theme.primaryNeon
                                    )
                                }
                            }
                        },
                        actions = {
                            Surface(
                                color = theme.surfaceElevated,
                                modifier = Modifier.padding(end = 12.dp)
                            ) {
                                Text(
                                    text = state.selectedTheme.displayName,
                                    color = theme.textSecondary,
                                    fontFamily = FontFamily.Monospace,
                                    fontSize = 11.sp,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                )
                            }
                        }
                    )
                    HorizontalDivider(color = theme.border, thickness = 1.dp)
                }
            },
            bottomBar = {
                if (!useRail) {
                    Column {
                        HorizontalDivider(color = theme.border, thickness = 1.dp)
                        NavigationBar(
                            containerColor = theme.surface,
                            contentColor = theme.textPrimary
                        ) {
                            StudioTab.entries.forEach { tab ->
                                val selected = state.activeTab == tab
                                NavigationBarItem(
                                    selected = selected,
                                    onClick = { stateHolder.selectTab(tab) },
                                    icon = {
                                        Icon(
                                            imageVector = tabIcon(tab),
                                            contentDescription = tab.label
                                        )
                                    },
                                    label = {
                                        Text(
                                            text = tab.label,
                                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                            fontSize = 11.sp
                                        )
                                    },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = theme.primaryNeon,
                                        selectedTextColor = theme.primaryNeon,
                                        indicatorColor = theme.primaryNeon.copy(alpha = 0.14f),
                                        unselectedIconColor = theme.textSecondary,
                                        unselectedTextColor = theme.textSecondary
                                    )
                                )
                            }
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (useRail) {
                    NavigationRail(
                        containerColor = theme.surface,
                        modifier = Modifier.fillMaxHeight()
                    ) {
                        Spacer(modifier = Modifier.height(12.dp))
                        StudioTab.entries.forEach { tab ->
                            val selected = state.activeTab == tab
                            NavigationRailItem(
                                selected = selected,
                                onClick = { stateHolder.selectTab(tab) },
                                icon = {
                                    Icon(
                                        imageVector = tabIcon(tab),
                                        contentDescription = tab.label
                                    )
                                },
                                label = {
                                    Text(
                                        text = tab.label,
                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                        fontSize = 11.sp
                                    )
                                },
                                colors = NavigationRailItemDefaults.colors(
                                    selectedIconColor = theme.primaryNeon,
                                    selectedTextColor = theme.primaryNeon,
                                    indicatorColor = theme.primaryNeon.copy(alpha = 0.14f),
                                    unselectedIconColor = theme.textSecondary,
                                    unselectedTextColor = theme.textSecondary
                                )
                            )
                        }
                    }
                    Box(
                        modifier = Modifier
                            .width(1.dp)
                            .fillMaxHeight()
                            .background(theme.border)
                    )
                }

                Box(modifier = Modifier.weight(1f).fillMaxHeight()) {
                    Crossfade(targetState = state.activeTab) { activeTab ->
                        when (activeTab) {
                            StudioTab.BUILD -> BuildScreen(
                                state = state,
                                onSelectTarget = stateHolder::selectBuildTarget,
                                onPromptChange = stateHolder::updateBuildPrompt,
                                onQueueBuildPlan = stateHolder::queueLocalBuildPlan,
                                onOpenSettings = { stateHolder.selectTab(StudioTab.SETTINGS) }
                            )
                            StudioTab.PROJECTS -> ProjectsScreen(
                                state = state,
                                onOpenProjectInBuild = { project ->
                                    stateHolder.updateBuildPrompt("Extend ${project.name} (${project.repository})")
                                    stateHolder.selectTab(StudioTab.BUILD)
                                }
                            )
                            StudioTab.LIVE -> LiveScreen(
                                state = state,
                                onRunDiagnostic = stateHolder::runDiagnosticCheck,
                                onClearLogs = stateHolder::clearLogs
                            )
                            StudioTab.SETTINGS -> SettingsScreen(
                                state = state,
                                onSaveGitHubToken = stateHolder::saveGitHubToken,
                                onSaveGeminiApiKey = stateHolder::saveGeminiApiKey,
                                onClearCredentials = stateHolder::clearCredentials,
                                onSelectTheme = stateHolder::selectTheme
                            )
                        }
                    }
                }
            }
        }
    }
}

private fun tabIcon(tab: StudioTab): ImageVector = when (tab) {
    StudioTab.BUILD -> Icons.Rounded.Build
    StudioTab.PROJECTS -> Icons.Rounded.Folder
    StudioTab.LIVE -> Icons.Rounded.Terminal
    StudioTab.SETTINGS -> Icons.Rounded.Settings
}

package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AllInclusive
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Storefront
import androidx.compose.material.icons.outlined.TaskAlt
import androidx.compose.material.icons.rounded.AllInclusive
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material.icons.rounded.TaskAlt
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.GameMode
import com.example.ui.AppTab
import com.example.ui.GameViewModel
import com.example.ui.components.SettingsDialog
import com.example.ui.screens.CreativeScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.MissionsScreen
import com.example.ui.screens.PlayScreen
import com.example.ui.screens.ShopScreen
import com.example.ui.theme.CoinGold
import com.example.ui.theme.DeepSlate
import com.example.ui.theme.MetroCyan
import com.example.ui.theme.MetroRunnerTheme
import com.example.ui.theme.MidnightBg
import com.example.ui.theme.ModeCreativeColor
import com.example.ui.theme.StreetAmber
import com.example.ui.theme.TextSecondary

class MainActivity : ComponentActivity() {
    private val viewModel: GameViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
        )
        setContent {
            MetroRunnerTheme {
                MetroRunnerApp(viewModel = viewModel)
            }
        }
    }
}

private data class NavItemSpec(
    val tab: AppTab,
    val label: String,
    val activeIcon: ImageVector,
    val inactiveIcon: ImageVector,
    val testTag: String
)

private val navItems = listOf(
    NavItemSpec(AppTab.HOME, "Ana", Icons.Rounded.Home, Icons.Outlined.Home, "nav_home"),
    NavItemSpec(AppTab.SHOP, "Mağaza", Icons.Rounded.Storefront, Icons.Outlined.Storefront, "nav_shop"),
    NavItemSpec(AppTab.MISSIONS, "Tapşırıq", Icons.Rounded.TaskAlt, Icons.Outlined.TaskAlt, "nav_missions"),
    NavItemSpec(AppTab.CREATIVE, "Kreativ", Icons.Rounded.AllInclusive, Icons.Outlined.AllInclusive, "nav_creative")
)

@Composable
private fun MetroRunnerApp(viewModel: GameViewModel) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val runSessionKey by viewModel.runSessionKey.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    var showSettings by remember { mutableStateOf(false) }

    LaunchedEffect(state.toastMessage) {
        val msg = state.toastMessage ?: return@LaunchedEffect
        snackbarHostState.showSnackbar(msg)
        viewModel.clearToast()
    }

    if (state.isPlaying) {
        PlayScreen(
            state = state,
            sessionKey = runSessionKey,
            soundFeedback = viewModel.soundFeedback,
            onRunFinished = viewModel::onRunFinished,
            onRestart = { viewModel.startRun() },
            onExit = { tab -> viewModel.exitRun(goToTab = tab) }
        )
        return
    }

    // Back handler on non-home tabs returns to Home
    if (state.currentTab != AppTab.HOME) {
        BackHandler { viewModel.selectTab(AppTab.HOME) }
    }

    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .background(MidnightBg),
        containerColor = MidnightBg,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        bottomBar = {
            NavigationBar(
                containerColor = DeepSlate,
                modifier = Modifier.windowInsetsPadding(WindowInsets.navigationBars)
            ) {
                navItems.forEach { item ->
                    val selected = state.currentTab == item.tab
                    val activeAccent = if (item.tab == AppTab.CREATIVE) ModeCreativeColor else StreetAmber
                    NavigationBarItem(
                        selected = selected,
                        onClick = { viewModel.selectTab(item.tab) },
                        modifier = Modifier.testTag(item.testTag),
                        icon = {
                            if (item.tab == AppTab.MISSIONS && state.unclaimedMissionsCount > 0) {
                                BadgedBox(
                                    badge = {
                                        Badge(containerColor = CoinGold, contentColor = MidnightBg) {
                                            Text(state.unclaimedMissionsCount.toString())
                                        }
                                    }
                                ) {
                                    Icon(
                                        imageVector = if (selected) item.activeIcon else item.inactiveIcon,
                                        contentDescription = item.label
                                    )
                                }
                            } else {
                                Icon(
                                    imageVector = if (selected) item.activeIcon else item.inactiveIcon,
                                    contentDescription = item.label
                                )
                            }
                        },
                        label = {
                            Text(
                                text = item.label,
                                style = MaterialTheme.typography.labelSmall
                            )
                        },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = Color.White,
                            selectedTextColor = activeAccent,
                            indicatorColor = activeAccent.copy(alpha = 0.25f),
                            unselectedIconColor = TextSecondary,
                            unselectedTextColor = TextSecondary
                        )
                    )
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = innerPadding.calculateBottomPadding())
                .windowInsetsPadding(WindowInsets.statusBars)
        ) {
            when (state.currentTab) {
                AppTab.HOME -> HomeScreen(
                    state = state,
                    onSelectMode = viewModel::selectMode,
                    onStartGame = { viewModel.startRun() },
                    onOpenShop = { viewModel.selectTab(AppTab.SHOP) },
                    onOpenCreative = { viewModel.selectTab(AppTab.CREATIVE) },
                    onOpenSettings = { showSettings = true }
                )
                AppTab.SHOP -> ShopScreen(
                    state = state,
                    onSelectOrBuyCharacter = viewModel::selectOrBuyCharacter,
                    onUpgradeBooster = viewModel::upgradeBooster,
                    onBuyHoverboards = viewModel::buyHoverboardPack
                )
                AppTab.MISSIONS -> MissionsScreen(
                    state = state,
                    onClaimMission = viewModel::claimMission,
                    onRefreshMissions = viewModel::refreshMissions
                )
                AppTab.CREATIVE -> CreativeScreen(
                    state = state,
                    onGrantCoins = viewModel::grantCreativeCoins,
                    onUnlockAllCharacters = viewModel::unlockAllCharacters,
                    onMaxAllBoosters = viewModel::maxAllBoosters,
                    onUpdateConfig = viewModel::updateCreativeConfig,
                    onStartCreativeRun = { viewModel.startRun(GameMode.CREATIVE) }
                )
            }
        }
    }

    if (showSettings) {
        SettingsDialog(
            soundEnabled = state.profile.soundEnabled,
            hapticsEnabled = state.profile.hapticsEnabled,
            onToggleSound = viewModel::toggleSound,
            onToggleHaptics = viewModel::toggleHaptics,
            onDismiss = { showSettings = false }
        )
    }
}

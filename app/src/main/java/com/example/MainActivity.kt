package com.example

import android.content.res.Configuration
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BatteryChargingFull
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.outlined.BatteryChargingFull
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Speed
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.data.model.AnimationStyle
import com.example.data.model.AppLanguage
import com.example.ui.screens.AnimationGalleryScreen
import com.example.ui.screens.AnimationPreviewScreen
import com.example.ui.screens.AppUsageAnalyzerScreen
import com.example.ui.screens.BatteryDoctorScreen
import com.example.ui.screens.BatteryIconStudioScreen
import com.example.ui.screens.BatteryModesScreen
import com.example.ui.screens.BatteryReportsScreen
import com.example.ui.screens.ChargingAssistantScreen
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.FastChargingMonitorScreen
import com.example.ui.screens.HeatProtectionScreen
import com.example.ui.screens.LanguageSelectionScreen
import com.example.ui.screens.MonitorHubScreen
import com.example.ui.screens.PermissionsExplanationScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.SmartOptimizationScreen
import com.example.ui.screens.SplashScreen
import com.example.ui.screens.WelcomeScreen
import com.example.ui.theme.SmartBatteryTheme
import com.example.ui.viewmodel.SmartBatteryViewModel
import java.util.Locale

private object Routes {
    const val SPLASH = "splash"
    const val WELCOME = "welcome"
    const val DASHBOARD = "dashboard"
    const val MONITOR = "monitor"
    const val ANIMATIONS = "animations"
    const val SETTINGS = "settings"

    const val SMART_OPTIMIZE = "smart_optimize"
    const val BATTERY_DOCTOR = "battery_doctor"
    const val FAST_CHARGING = "fast_charging"
    const val CHARGING_ASSISTANT = "charging_assistant"
    const val BATTERY_MODES = "battery_modes"
    const val APP_USAGE = "app_usage"
    const val HEAT_PROTECTION = "heat_protection"
    const val BATTERY_REPORTS = "battery_reports"
    const val ICON_STUDIO = "icon_studio"
    const val ANIMATION_PREVIEW = "animation_preview/{styleId}"
    const val LANGUAGE = "language"
    const val PERMISSIONS = "permissions"

    fun animationPreview(style: AnimationStyle) = "animation_preview/${style.id}"
}

private data class TopNavItem(
    val route: String,
    val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = androidx.activity.SystemBarStyle.light(
                android.graphics.Color.TRANSPARENT,
                android.graphics.Color.TRANSPARENT
            ),
            navigationBarStyle = androidx.activity.SystemBarStyle.light(
                android.graphics.Color.TRANSPARENT,
                android.graphics.Color.TRANSPARENT
            )
        )
        setContent {
            SmartBatteryTheme {
                SmartBatteryRoot()
            }
        }
    }
}

@Composable
fun SmartBatteryRoot(vm: SmartBatteryViewModel = viewModel()) {
    val state by vm.uiState.collectAsStateWithLifecycle()
    val language = state.preferences.language

    // Apply locale + RTL dynamically for English, Urdu, Hindi, French, Arabic
    val baseContext = LocalContext.current
    val baseConfig = LocalConfiguration.current
    val localizedContext = remember(language, baseContext, baseConfig) {
        val locale = Locale.forLanguageTag(language.code)
        Locale.setDefault(locale)
        val newConfig = Configuration(baseConfig)
        newConfig.setLocale(locale)
        newConfig.setLayoutDirection(locale)
        baseContext.createConfigurationContext(newConfig)
    }
    val layoutDirection = if (language.isRtl) LayoutDirection.Rtl else LayoutDirection.Ltr

    // Re-check permissions & real battery readings on resume
    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                vm.refreshSnapshot()
                vm.refreshPermissionsAndUsage()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    CompositionLocalProvider(
        LocalContext provides localizedContext,
        LocalLayoutDirection provides layoutDirection
    ) {
        SmartBatteryScaffold(state = state, vm = vm)
    }
}

@Composable
private fun SmartBatteryScaffold(
    state: com.example.ui.viewmodel.SmartBatteryUiState,
    vm: SmartBatteryViewModel
) {
    val navController = rememberNavController()
    val snackbarHostState = remember { SnackbarHostState() }
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDest = navBackStackEntry?.destination
    val currentRoute = currentDest?.route

    LaunchedEffect(state.statusMessage) {
        val msg = state.statusMessage ?: return@LaunchedEffect
        snackbarHostState.showSnackbar(msg)
        vm.clearStatusMessage()
    }

    val topLevelTabs = remember {
        listOf(
            TopNavItem(
                Routes.DASHBOARD,
                R.string.nav_dashboard,
                Icons.Filled.BatteryChargingFull,
                Icons.Outlined.BatteryChargingFull,
                "nav_dashboard"
            ),
            TopNavItem(
                Routes.MONITOR,
                R.string.nav_monitor,
                Icons.Filled.Speed,
                Icons.Outlined.Speed,
                "nav_monitor"
            ),
            TopNavItem(
                Routes.ANIMATIONS,
                R.string.nav_animations,
                Icons.Filled.Palette,
                Icons.Outlined.Palette,
                "nav_animations"
            ),
            TopNavItem(
                Routes.SETTINGS,
                R.string.nav_settings,
                Icons.Filled.Settings,
                Icons.Outlined.Settings,
                "nav_settings"
            )
        )
    }

    val showChrome = currentRoute in setOf(
        Routes.DASHBOARD,
        Routes.MONITOR,
        Routes.ANIMATIONS,
        Routes.SETTINGS
    )

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 600.dp

        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = MaterialTheme.colorScheme.background,
            snackbarHost = { SnackbarHost(snackbarHostState) },
            bottomBar = {
                if (showChrome && !useRail) {
                    NavigationBar(
                        containerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
                        tonalElevation = 0.dp
                    ) {
                        topLevelTabs.forEach { item ->
                            val selected = currentDest?.hierarchy?.any { it.route == item.route } == true
                            NavigationBarItem(
                                selected = selected,
                                onClick = {
                                    navController.navigate(item.route) {
                                        popUpTo(navController.graph.findStartDestination().id) {
                                            saveState = true
                                        }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                        contentDescription = stringResource(item.labelRes)
                                    )
                                },
                                label = {
                                    Text(
                                        text = stringResource(item.labelRes),
                                        style = MaterialTheme.typography.labelSmall
                                    )
                                },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = MaterialTheme.colorScheme.primary,
                                    selectedTextColor = MaterialTheme.colorScheme.primary,
                                    indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                                ),
                                modifier = Modifier.testTag(item.testTag)
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .then(
                        if (currentRoute?.startsWith("animation_preview") == true) {
                            Modifier
                        } else {
                            Modifier.padding(innerPadding)
                        }
                    )
            ) {
                if (showChrome && useRail) {
                    NavigationRail(
                        containerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
                        modifier = Modifier.safeDrawingPadding()
                    ) {
                        topLevelTabs.forEach { item ->
                            val selected = currentDest?.hierarchy?.any { it.route == item.route } == true
                            NavigationRailItem(
                                selected = selected,
                                onClick = {
                                    navController.navigate(item.route) {
                                        popUpTo(navController.graph.findStartDestination().id) {
                                            saveState = true
                                        }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                        contentDescription = stringResource(item.labelRes)
                                    )
                                },
                                label = { Text(stringResource(item.labelRes)) },
                                modifier = Modifier.testTag(item.testTag)
                            )
                        }
                    }
                }

                Box(modifier = Modifier.weight(1f).fillMaxSize()) {
                    NavHost(
                        navController = navController,
                        startDestination = Routes.SPLASH
                    ) {
                        composable(Routes.SPLASH) {
                            SplashScreen(
                                onFinished = {
                                    val dest = if (state.preferences.onboardingCompleted) {
                                        Routes.DASHBOARD
                                    } else {
                                        Routes.WELCOME
                                    }
                                    navController.navigate(dest) {
                                        popUpTo(Routes.SPLASH) { inclusive = true }
                                    }
                                }
                            )
                        }

                        composable(Routes.WELCOME) {
                            WelcomeScreen(
                                onGetStarted = {
                                    vm.completeOnboarding()
                                    navController.navigate(Routes.DASHBOARD) {
                                        popUpTo(Routes.WELCOME) { inclusive = true }
                                    }
                                }
                            )
                        }

                        composable(Routes.DASHBOARD) {
                            DashboardScreen(
                                state = state,
                                onRefresh = { vm.refreshSnapshot() },
                                onSmartOptimize = { navController.navigate(Routes.SMART_OPTIMIZE) },
                                onBatteryDoctor = { navController.navigate(Routes.BATTERY_DOCTOR) },
                                onFastCharging = { navController.navigate(Routes.FAST_CHARGING) },
                                onChargingAnimation = { navController.navigate(Routes.ANIMATIONS) },
                                onBatteryModes = { navController.navigate(Routes.BATTERY_MODES) },
                                onBatteryReports = { navController.navigate(Routes.BATTERY_REPORTS) },
                                onIconStudio = { navController.navigate(Routes.ICON_STUDIO) },
                                onHeatProtection = { navController.navigate(Routes.HEAT_PROTECTION) },
                                onAppUsage = { navController.navigate(Routes.APP_USAGE) }
                            )
                        }

                        composable(Routes.MONITOR) {
                            MonitorHubScreen(
                                state = state,
                                onOpenFastCharging = { navController.navigate(Routes.FAST_CHARGING) },
                                onOpenChargingAssistant = { navController.navigate(Routes.CHARGING_ASSISTANT) },
                                onOpenHeatProtection = { navController.navigate(Routes.HEAT_PROTECTION) },
                                onOpenAppUsage = { navController.navigate(Routes.APP_USAGE) },
                                onOpenBatteryModes = { navController.navigate(Routes.BATTERY_MODES) }
                            )
                        }

                        composable(Routes.ANIMATIONS) {
                            AnimationGalleryScreen(
                                state = state,
                                onUpdateConfig = { vm.updateAnimationConfig(it) },
                                onPreviewFullScreen = { style ->
                                    navController.navigate(Routes.animationPreview(style))
                                }
                            )
                        }

                        composable(Routes.SETTINGS) {
                            SettingsScreen(
                                state = state,
                                onOpenLanguage = { navController.navigate(Routes.LANGUAGE) },
                                onOpenPermissions = { navController.navigate(Routes.PERMISSIONS) },
                                onToggleBgMonitoring = { vm.setBackgroundMonitoring(it) },
                                onToggleChargingAnimation = {
                                    vm.updateAnimationConfig(state.preferences.animationConfig.copy(enabled = it))
                                },
                                onToggleHeatAlerts = {
                                    vm.setHeatAlertSettings(it, state.preferences.heatAlertThresholdC)
                                },
                                onSetRetentionDays = { vm.setRetentionDays(it) },
                                onClearHistory = { vm.clearAllHistory() }
                            )
                        }

                        composable(Routes.SMART_OPTIMIZE) {
                            SmartOptimizationScreen(
                                state = state,
                                onBack = { navController.popBackStack() },
                                onRunOptimize = { vm.runSmartOptimize() },
                                onPerformAction = { vm.performOptimizationAction(it) }
                            )
                        }

                        composable(Routes.BATTERY_DOCTOR) {
                            BatteryDoctorScreen(
                                state = state,
                                onBack = { navController.popBackStack() },
                                onRefresh = { vm.refreshSnapshot() }
                            )
                        }

                        composable(Routes.FAST_CHARGING) {
                            FastChargingMonitorScreen(
                                state = state,
                                onBack = { navController.popBackStack() },
                                onOpenAnimations = {
                                    navController.navigate(
                                        Routes.animationPreview(state.preferences.animationConfig.style)
                                    )
                                }
                            )
                        }

                        composable(Routes.CHARGING_ASSISTANT) {
                            ChargingAssistantScreen(
                                state = state,
                                onBack = { navController.popBackStack() },
                                onUpdateChargeReminder = { en, pct -> vm.setChargingReminderSettings(en, pct) },
                                onUpdateLowBattery = { vm.setLowBatteryAlertPercent(it) },
                                onUpdateDrainAlarm = { en, rate -> vm.setDrainAlarmSettings(en, rate) }
                            )
                        }

                        composable(Routes.BATTERY_MODES) {
                            BatteryModesScreen(
                                state = state,
                                onBack = { navController.popBackStack() },
                                onSelectMode = { vm.setBatteryMode(it) },
                                onOpenSystemPowerSaver = {
                                    vm.openSystemIntent(android.provider.Settings.ACTION_BATTERY_SAVER_SETTINGS)
                                }
                            )
                        }

                        composable(Routes.APP_USAGE) {
                            AppUsageAnalyzerScreen(
                                state = state,
                                onBack = { navController.popBackStack() },
                                onRequestUsageAccess = {
                                    vm.openSystemIntent(android.provider.Settings.ACTION_USAGE_ACCESS_SETTINGS)
                                },
                                onRefresh = { vm.refreshPermissionsAndUsage() }
                            )
                        }

                        composable(Routes.HEAT_PROTECTION) {
                            HeatProtectionScreen(
                                state = state,
                                onBack = { navController.popBackStack() },
                                onUpdateHeatAlert = { en, c -> vm.setHeatAlertSettings(en, c) }
                            )
                        }

                        composable(Routes.BATTERY_REPORTS) {
                            BatteryReportsScreen(
                                state = state,
                                onBack = { navController.popBackStack() },
                                onRefresh = { vm.refreshReports() },
                                onExportCsv = { days, cb -> vm.exportReportCsv(days, cb) }
                            )
                        }

                        composable(Routes.ICON_STUDIO) {
                            BatteryIconStudioScreen(
                                state = state,
                                onBack = { navController.popBackStack() },
                                onUpdateConfig = { vm.updateIconStudioConfig(it) }
                            )
                        }

                        composable(
                            route = Routes.ANIMATION_PREVIEW,
                            arguments = listOf(navArgument("styleId") { type = NavType.StringType })
                        ) { entry ->
                            val styleId = entry.arguments?.getString("styleId") ?: AnimationStyle.NEON_CIRCLE.id
                            AnimationPreviewScreen(
                                style = AnimationStyle.fromId(styleId),
                                state = state,
                                onDismiss = { navController.popBackStack() }
                            )
                        }

                        composable(Routes.LANGUAGE) {
                            LanguageSelectionScreen(
                                currentLanguage = state.preferences.language,
                                onBack = { navController.popBackStack() },
                                onSelectLanguage = { lang: AppLanguage ->
                                    vm.setLanguage(lang)
                                }
                            )
                        }

                        composable(Routes.PERMISSIONS) {
                            PermissionsExplanationScreen(
                                state = state,
                                onBack = { navController.popBackStack() },
                                onRefreshPermissions = { vm.refreshPermissionsAndUsage() },
                                onOpenSystemIntent = { vm.openSystemIntent(it) }
                            )
                        }
                    }
                }
            }
        }
    }
}

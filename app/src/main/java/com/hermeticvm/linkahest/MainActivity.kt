package com.hermeticvm.linkahest

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContentTransitionScope.SlideDirection
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavBackStackEntry
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.hermeticvm.linkahest.data.models.Frontend
import com.hermeticvm.linkahest.data.models.UserSettings
import com.hermeticvm.linkahest.ui.screens.FrontendSettingsScreen
import com.hermeticvm.linkahest.ui.screens.HistoryScreen
import com.hermeticvm.linkahest.ui.screens.HistoryViewModel
import com.hermeticvm.linkahest.ui.screens.HistoryViewModelFactory
import com.hermeticvm.linkahest.ui.screens.SettingsScreen
import com.hermeticvm.linkahest.ui.screens.SettingsViewModel
import com.hermeticvm.linkahest.ui.screens.SettingsViewModelFactory
import com.hermeticvm.linkahest.ui.theme.LinkahestTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        setContent {
            val application = application as LinkahestApplication
            val settings by application.settingsRepository.userSettings
                .collectAsStateWithLifecycle(initialValue = null)

            LinkahestTheme(settings) {
                AppNavigation(settings = settings ?: UserSettings())
            }
        }
    }
}

private const val NAV_DURATION = 380

@Composable
fun AppNavigation(settings: UserSettings) {
    val navController = rememberNavController()
    val application = LocalContext.current.applicationContext as LinkahestApplication
    val settingsRepository = application.settingsRepository
    val settingsViewModelFactory = SettingsViewModelFactory(settingsRepository)

    NavHost(
        navController = navController,
        startDestination = "main",
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.surface),
        enterTransition = {
            slideIntoContainer(SlideDirection.Start, tween(NAV_DURATION), initialOffset = { it / 4 }) +
                fadeIn(tween(NAV_DURATION))
        },
        exitTransition = { fadeOut(tween(NAV_DURATION / 2)) },
        popEnterTransition = { fadeIn(tween(NAV_DURATION)) },
        popExitTransition = {
            slideOutOfContainer(SlideDirection.End, tween(NAV_DURATION), targetOffset = { it / 4 }) +
                fadeOut(tween(NAV_DURATION / 2))
        }
    ) {
        composable("main") {
            MainScreen(
                settings = settings,
                onNavigateToSettings = { navController.navigate("settings") },
                onNavigateToHistory = { navController.navigate("history") },
                onNavigateToFrontend = { navController.navigate("settings/frontend/${it.route}") }
            )
        }
        composable("settings") {
            val viewModel: SettingsViewModel = viewModel(factory = settingsViewModelFactory)
            SettingsScreen(
                viewModel = viewModel,
                onNavigateBack = { navController.popBackStack() },
                onOpenFrontend = { navController.navigate("settings/frontend/${it.route}") }
            )
        }
        composable("settings/frontend/{frontend}") { entry: NavBackStackEntry ->
            val frontend = Frontend.fromRoute(entry.arguments?.getString("frontend"))
                ?: return@composable
            val viewModel: SettingsViewModel = viewModel(factory = settingsViewModelFactory)
            FrontendSettingsScreen(
                frontend = frontend,
                viewModel = viewModel,
                onNavigateBack = { navController.popBackStack() }
            )
        }
        composable("history") {
            val viewModel: HistoryViewModel = viewModel(
                factory = HistoryViewModelFactory(application.repository, settingsRepository)
            )
            HistoryScreen(
                viewModel = viewModel,
                onNavigateBack = { navController.popBackStack() },
                onOpenSettings = { navController.navigate("settings") }
            )
        }
    }
}

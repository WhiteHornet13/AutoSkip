package dev.whitehornet.autoskip

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import dev.whitehornet.autoskip.feature.home.HomeViewModel
import dev.whitehornet.autoskip.feature.home.ServiceStatus
import dev.whitehornet.autoskip.feature.home.screens.AccessibilitySetupScreen
import dev.whitehornet.autoskip.feature.home.screens.ActiveServiceScreen
import dev.whitehornet.autoskip.feature.home.screens.HomeScreen

private object Routes {
    const val HOME = "home"
    const val SETUP = "setup"
    const val ACTIVE = "active"
}

@Composable
fun AutoSkipNavHost(
    viewModel: HomeViewModel,
    onOpenAccessibilitySettings: () -> Unit,
    onOpenAppInfo: () -> Unit,
) {
    val navController = rememberNavController()
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    NavHost(navController = navController, startDestination = Routes.HOME) {
        composable(Routes.HOME) {
            HomeScreen(
                state = state,
                onToggle = { checked ->
                    if (!state.isServiceEnabledInSystem) {
                        // No se puede activar sin el servicio: guiar al usuario.
                        navController.navigate(Routes.SETUP)
                    } else {
                        viewModel.setEnabled(checked)
                    }
                },
                onActivateService = { navController.navigate(Routes.SETUP) },
                onShowActiveState = { navController.navigate(Routes.ACTIVE) },
                onOpenAccessibilitySettings = onOpenAccessibilitySettings,
            )
        }
        composable(Routes.SETUP) {
            // Al volver de los ajustes de Android, el estado se vuelve a leer (onResume).
            LaunchedEffect(state.isServiceEnabledInSystem) {
                if (state.isServiceEnabledInSystem) navController.popBackStack()
            }
            AccessibilitySetupScreen(
                onBack = { navController.popBackStack() },
                onOpenAccessibilitySettings = onOpenAccessibilitySettings,
                onOpenAppInfo = onOpenAppInfo,
            )
        }
        composable(Routes.ACTIVE) {
            // Nunca afirmar «activo» si el estado real no lo es.
            LaunchedEffect(state.status) {
                if (state.status != ServiceStatus.Ready) navController.popBackStack()
            }
            ActiveServiceScreen(onDeactivate = { viewModel.setEnabled(false) })
        }
    }
}

package com.tinytots.study3d.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.tinytots.study3d.ui.screens.AlphabetScreen
import com.tinytots.study3d.ui.screens.AnimalsScreen
import com.tinytots.study3d.ui.screens.ColorsScreen
import com.tinytots.study3d.ui.screens.HomeScreen
import com.tinytots.study3d.ui.screens.NumbersScreen
import com.tinytots.study3d.ui.screens.ParentGateScreen
import com.tinytots.study3d.ui.screens.ProgressScreen
import com.tinytots.study3d.ui.screens.SettingsScreen
import com.tinytots.study3d.ui.screens.ShapesScreen
import com.tinytots.study3d.ui.screens.SplashScreen

@Composable
fun AppNavHost(navController: NavHostController = rememberNavController()) {
    NavHost(navController = navController, startDestination = Routes.SPLASH) {
        composable(Routes.SPLASH) {
            SplashScreen(onFinished = {
                navController.navigate(Routes.HOME) {
                    popUpTo(Routes.SPLASH) { inclusive = true }
                }
            })
        }
        composable(Routes.HOME) {
            HomeScreen(
                onNavigate = { route -> navController.navigate(route) },
                onOpenParentGate = { navController.navigate(Routes.PARENT_GATE) }
            )
        }
        composable(Routes.SHAPES) { ShapesScreen(onBack = { navController.popBackStack() }) }
        composable(Routes.NUMBERS) { NumbersScreen(onBack = { navController.popBackStack() }) }
        composable(Routes.ALPHABET) { AlphabetScreen(onBack = { navController.popBackStack() }) }
        composable(Routes.COLORS) { ColorsScreen(onBack = { navController.popBackStack() }) }
        composable(Routes.ANIMALS) { AnimalsScreen(onBack = { navController.popBackStack() }) }
        composable(Routes.PROGRESS) { ProgressScreen(onBack = { navController.popBackStack() }) }
        composable(Routes.PARENT_GATE) {
            ParentGateScreen(
                onPassed = {
                    navController.navigate(Routes.SETTINGS) {
                        popUpTo(Routes.PARENT_GATE) { inclusive = true }
                    }
                },
                onCancel = { navController.popBackStack() }
            )
        }
        composable(Routes.SETTINGS) { SettingsScreen(onBack = { navController.popBackStack() }) }
    }
}

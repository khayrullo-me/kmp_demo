package uz.mrkhayrullo.demo.navigation

// androidApp/src/main/java/uz/mrkhayrullo/demo/navigation/AppNavigation.kt

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import uz.mrkhayrullo.demo.ui.LoginScreen
import uz.mrkhayrullo.demo.ui.MainScreen


// ── Route konstantalar ────────────────────────────────────────────────────────

sealed class Screen(val route: String) {
    data object Login : Screen("login")
    data object Main : Screen("main/{userId}") {
        fun createRoute(userId: String) = "main/$userId"
    }

    data object History : Screen("history/{userId}") {
        fun createRoute(userId: String) = "history/$userId"
    }

    data object Loyalty : Screen("loyalty/{userId}") {
        fun createRoute(userId: String) = "loyalty/$userId"
    }
}

// ── Root Navigation ───────────────────────────────────────────────────────────

@Composable
fun AppNavigation(
    navController: NavHostController = rememberNavController()
) {
    NavHost(
        navController = navController,
        startDestination = Screen.Login.route
    ) {

        // ── Login ─────────────────────────────────────────────────────────────
        composable(route = Screen.Login.route) {
            LoginScreen(
                onLoginSuccess = { user ->
                    navController.navigate(Screen.Main.createRoute(user)) {
                        // Login screenni backstack dan olib tashlash
                        popUpTo(Screen.Login.route) { inclusive = true }
                    }
                }
            )
        }

        // ── Main (BottomNav) ──────────────────────────────────────────────────
        composable(
            route = Screen.Main.route,
            arguments = listOf(navArgument("userId") { type = NavType.StringType })
        ) { backStack ->
            val userId = backStack.arguments?.getString("userId") ?: return@composable
            MainScreen(
                userId = userId,
                onLogout = {
                    navController.navigate(Screen.Login.route) {
                        popUpTo(0) { inclusive = true }
                    }
                }
            )
        }
    }
}
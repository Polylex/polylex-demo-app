package dev.calmtide

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable

@Composable
fun CalmTideNavGraph(
    navController: NavHostController,
    viewModel: HomeViewModel,
) {
    NavHost(navController = navController, startDestination = "home") {
        composable("home") {
            HomeScreen(
                viewModel = viewModel,
                onSessionClick = { session ->
                    navController.navigate("detail/${session.id}")
                },
            )
        }
        composable("detail/{sessionId}") { backStackEntry ->
            val sessionId = backStackEntry.arguments?.getString("sessionId") ?: return@composable
            val session = sessions.find { it.id == sessionId } ?: return@composable
            SessionDetailScreen(
                session = session,
                onBack = { navController.popBackStack() },
            )
        }
    }
}

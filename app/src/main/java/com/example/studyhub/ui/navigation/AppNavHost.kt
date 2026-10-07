package com.example.studyhub.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.example.studyhub.ui.home.HomeScreen
import com.example.studyhub.ui.login.CreateAccountScreen
import com.example.studyhub.ui.login.LoginScreen
import kotlinx.serialization.Serializable

@Serializable
object LoginRoute

@Serializable
object CreateAccountRoute

@Serializable
data class HomeScreenRoute(val userId: String)

@Serializable
data class AdminHomeScreenRoute(val userId: String)


@Composable
fun AppNavHost() {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = LoginRoute
    ) {
        composable<LoginRoute> {
            LoginScreen(
                onNavigateToCreate = {
                    navController.navigate(CreateAccountRoute) {
                        launchSingleTop = true
                    }
                },
                onLoginSuccess = { user ->
                    navController.navigate(HomeScreenRoute(user.id)) {
                        popUpTo(LoginRoute) { inclusive = true }
                        launchSingleTop = true
                    }
                }
            )
        }

        composable<CreateAccountRoute> {
            CreateAccountScreen(
                onNavigateBack = navController::popBackStack
            )
        }

        composable<HomeScreenRoute> { backStackEntry ->
            val route = backStackEntry.toRoute<HomeScreenRoute>()
            HomeScreen(userId = route.userId)
        }
    }
}
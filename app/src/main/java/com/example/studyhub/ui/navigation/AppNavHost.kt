package com.example.studyhub.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.example.studyhub.models.UserRole
import com.example.studyhub.ui.home.AdminHomeScreen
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
object AdminHomeScreenRoute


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
                    val destination = when (user.role) {
                        UserRole.ADMIN -> AdminHomeScreenRoute
                        UserRole.STUDENT -> HomeScreenRoute(user.id)
                        UserRole.GROUP_LEADER -> HomeScreenRoute(user.id)
                    }
                    navController.navigate(destination) {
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

        composable<AdminHomeScreenRoute> {
            AdminHomeScreen()
        }
    }
}
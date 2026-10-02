package com.example.studyhub.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.studyhub.ui.login.CreateAccountScreen
import com.example.studyhub.ui.login.LoginScreen
import kotlinx.serialization.Serializable

@Serializable
object LoginRoute

@Serializable
object CreateAccountRoute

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
                }
                //TODO:
                // onLoginSuccess = {
                //     navController.navigate(MainMenuRoute) {
                //         popUpTo<LoginRoute> {
                //             inclusive = true
                //         }
                //         launchSingleTop = true
                //     }
                // },
            )
        }
        composable<CreateAccountRoute> {
            CreateAccountScreen(
                onNavigateBack = navController::popBackStack
            )
        }

        //TODO:
        // composable<MainMenuRoute> {
        //     MainMenuScreen()
        // }
    }
}

package com.example.studyhub.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.example.studyhub.models.UserRole
import com.example.studyhub.ui.admin.AdminCategoriesScreen
import com.example.studyhub.ui.admin.AdminCreateCategoryScreen
import com.example.studyhub.ui.admin.AdminEditCategoryRoute
import com.example.studyhub.ui.admin.AdminHomeScreen
import com.example.studyhub.ui.admin.AdminStudentGroupsScreen
import com.example.studyhub.ui.admin.AdminUsersScreen
import com.example.studyhub.ui.login.CreateAccountScreen
import com.example.studyhub.ui.login.LoginScreen
import com.example.studyhub.ui.student.HomeScreen
import com.example.studyhub.ui.student.course.CourseDetailsScreen
import com.example.studyhub.ui.student.course.CreateCourseScreen
import com.example.studyhub.ui.student.course.EditCourseScreen
import kotlinx.serialization.Serializable

@Serializable
object LoginRoute

@Serializable
object CreateAccountRoute

@Serializable
data class HomeScreenRoute(val userId: String)

@Serializable
object AdminHomeScreenRoute

@Serializable
object AdminUsersScreenRoute

@Serializable
object AdminCategoriesScreenRoute

@Serializable
object AdminCreateCategoryScreenRoute

@Serializable
data class AdminEditCategoryScreenRoute(
    val categoryId: String
)

@Serializable
object AdminStudentGroupsScreenRoute


@Serializable
object CreateCourseScreenRoute

@Serializable
data class EditCourseScreenRoute(
    val courseId: String
)

@Serializable
data class CourseDetailsScreenRoute(
    val courseId: String
)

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
            HomeScreen(
                userId = route.userId,
                onSignOut = {
                    navController.navigate(LoginRoute) {
                        popUpTo(LoginRoute) { inclusive = true }
                        launchSingleTop = true
                    }
                },
                onNavigateToCreateCourse = {
                    navController.navigate(CreateCourseScreenRoute)
                },
                onCourseClick = { courseId ->
                    navController.navigate(CourseDetailsScreenRoute(courseId))
                }
            )
        }

        composable<AdminHomeScreenRoute> {
            AdminHomeScreen(
                onSignOut = {
                    navController.navigate(LoginRoute) {
                        popUpTo<LoginRoute> {
                            inclusive = true
                        }
                        launchSingleTop = true
                    }
                },
                onNavigateToUsers = {
                    navController.navigate(AdminUsersScreenRoute)
                },
                onNavigateToCategories = {
                    navController.navigate(AdminCategoriesScreenRoute)
                },
                onNavigateToStudentGroups = {
                    navController.navigate(AdminStudentGroupsScreenRoute)
                }
            )
        }

        composable<AdminUsersScreenRoute> {
            AdminUsersScreen(onNavigateBack = navController::popBackStack)
        }

        composable<AdminCategoriesScreenRoute> {
            AdminCategoriesScreen(
                onNavigateBack = navController::popBackStack,
                onCreateCategory = {
                    navController.navigate(AdminCreateCategoryScreenRoute)
                },
                onEditCategory = { category ->
                    navController.navigate(
                        AdminEditCategoryScreenRoute(
                            categoryId = category.id
                        )
                    )
                }
            )
        }

        composable<AdminCreateCategoryScreenRoute> {
            AdminCreateCategoryScreen(
                onNavigateBack = navController::popBackStack,
                onCreateCategory = { _, _ ->
                    navController.popBackStack()
                }
            )
        }

        composable<AdminEditCategoryScreenRoute> { backStackEntry ->
            val route = backStackEntry.toRoute<AdminEditCategoryScreenRoute>()
            AdminEditCategoryRoute(
                categoryId = route.categoryId,
                onNavigateBack = navController::popBackStack,
                onCategoryUpdated = {
                    navController.popBackStack()
                }
            )
        }

        composable<AdminStudentGroupsScreenRoute> {
            AdminStudentGroupsScreen(onNavigateBack = navController::popBackStack)
        }

        composable<CreateCourseScreenRoute> {
            CreateCourseScreen(
                onNavigateBack = navController::popBackStack,
                onCreateCourse = { navController.popBackStack() }
            )
        }

        composable<EditCourseScreenRoute> { backStackEntry ->
            val route = backStackEntry.toRoute<EditCourseScreenRoute>()
            EditCourseScreen(
                courseId = route.courseId,
                onNavigateBack = navController::popBackStack,
                onCourseUpdated = { navController.popBackStack() }
            )
        }

        composable<CourseDetailsScreenRoute> { backStackEntry ->
            val route = backStackEntry.toRoute<CourseDetailsScreenRoute>()

            CourseDetailsScreen(
                courseId = route.courseId,
                onBackClick = navController::popBackStack,
                onEditClick = { course ->
                    navController.navigate(EditCourseScreenRoute(course.id))
                }
            )
        }
    }
}
package com.example.uthsmarttasks.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument

// --- DANH SÁCH "THIỆP MỜI" ĐẦY ĐỦ ---
import com.example.uthsmarttasks.ui.Screen.LoginScreen
import com.example.uthsmarttasks.ui.Screen.ProfileScreen
import com.example.uthsmarttasks.ui.create.CreateTaskScreen
import com.example.uthsmarttasks.ui.detail.DetailScreen// <-- ✅ "THIỆP MỜI" BỊ THIẾU CỦA BẠN LÀ ĐÂY
import com.example.uthsmarttasks.ui.home.HomeScreen
import com.google.firebase.auth.FirebaseAuth

/**
 * Quản lý tất cả các đường dẫn (routes) trong ứng dụng.
 */
object AppRoutes {
    const val LOGIN = "login"
    const val PROFILE = "profile"
    const val HOME = "home"
    const val DETAIL = "detail/{taskId}"
    const val CREATE_TASK = "create_task"

    fun detailRoute(taskId: String) = "detail/$taskId"
}

@Composable
fun AppNavGraph(navController: NavHostController) {

    NavHost(navController, startDestination = AppRoutes.LOGIN) {

        // Màn hình Login
        composable(AppRoutes.LOGIN) {
            LoginScreen(
                onLoginSuccess = {
                    navController.navigate(AppRoutes.HOME) {
                        popUpTo(AppRoutes.LOGIN) { inclusive = true }
                    }
                }
            )
        }

        // Màn hình Home
        composable(AppRoutes.HOME) {
            HomeScreen(
                onTaskClick = { taskId ->
                    navController.navigate(AppRoutes.detailRoute(taskId))
                },
                onProfileClick = {
                    navController.navigate(AppRoutes.PROFILE)
                },
                onCreateTaskClick = {
                    navController.navigate(AppRoutes.CREATE_TASK)
                }
            )
        }

        // Màn hình Detail
        composable(
            route = AppRoutes.DETAIL,
            arguments = listOf(navArgument("taskId") { type = NavType.StringType })
        ) {
            // ✅ "Bảo vệ" giờ sẽ thấy "thiệp mời" và cho phép gọi dòng này
            DetailScreen(navController = navController)
        }

        // Màn hình Profile
        composable(AppRoutes.PROFILE) {
            val user = FirebaseAuth.getInstance().currentUser
            ProfileScreen(user, navController)
        }

        // Màn hình Create Task
        composable(AppRoutes.CREATE_TASK) {
            CreateTaskScreen(navController = navController)
        }
    }
}
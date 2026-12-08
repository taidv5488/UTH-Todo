package com.example.bt4_oop

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.bt4_oop.data.model.onboardingPages
import com.example.bt4_oop.ui.screens.EditTaskScreen
import com.example.bt4_oop.ui.screens.HomeScreen
import com.example.bt4_oop.ui.screens.NewTaskScreen
import com.example.bt4_oop.ui.screens.OnboardingScreen
import com.example.bt4_oop.ui.screens.ProfileScreen
import com.example.bt4_oop.ui.screens.SplashScreen
import com.example.bt4_oop.ui.screens.TodoShell
import com.example.bt4_oop.ui.theme.BT4OOPTheme
import com.example.bt4_oop.ui.viewmodel.TodoViewModel
import com.google.firebase.analytics.FirebaseAnalytics
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.messaging.FirebaseMessaging

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS)
                != PackageManager.PERMISSION_GRANTED
            ) {
                requestPermissions(
                    arrayOf(Manifest.permission.POST_NOTIFICATIONS),
                    100
                )
            }
        }
        FirebaseMessaging.getInstance().token
            .addOnCompleteListener { task ->
                if (!task.isSuccessful) {
                    Log.e("FCM_TOKEN", "Không lấy được token", task.exception)
                    return@addOnCompleteListener
                }

                val token = task.result
                Log.d("FCM_TOKEN", token)
            }
        val analytics = FirebaseAnalytics.getInstance(this)
        val bundle = Bundle().apply { putString("screen_name", "main") }
        analytics.logEvent("test_event", bundle)
        enableEdgeToEdge()
        setContent {
            BT4OOPTheme {
                Scaffold(
                    modifier = Modifier.fillMaxSize()
                ) { innerPadding ->
                    AppNavigation(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                    )
                }
            }
        }
    }
}

// ---------------------------------------------------------------
// ĐIỀU HƯỚNG
// ---------------------------------------------------------------

sealed class Screen(val route: String) {
    object Splash : Screen("splash_screen")
    object Main : Screen("main_screen")
    object Detail : Screen("detail_screen")
    object Third : Screen("third_screen")
    object Home : Screen("home_screen")
    object Dashboard : Screen("dashboard_screen")
    object NewTask : Screen("new_task_screen")
    object Profile : Screen("profile_screen")
    object TaskDetail : Screen("task_detail/{taskId}?from={from}") {
        fun createRoute(id: Int, from: String) = "task_detail/$id?from=$from"
    }
    object EditTask : Screen("edit_task/{taskId}") {
        fun createRoute(id: Int) = "edit_task/$id"
    }
}

@Composable
fun AppNavigation(
    modifier: Modifier = Modifier,
    todoViewModel: TodoViewModel = viewModel()
) {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = Screen.Splash.route,
        modifier = modifier
    ) {
        // Màn 1: Splash
        composable(Screen.Splash.route) {
            SplashScreen(
                onNavigateToMain = {
                    navController.navigate(Screen.Main.route) {
                        popUpTo(Screen.Splash.route) { inclusive = true }
                    }
                }
            )
        }

        // Màn 2: Onboarding 1
        composable(Screen.Main.route) {
            OnboardingScreen(
                page = onboardingPages[0],
                onNext = { navController.navigate(Screen.Detail.route) }
            )
        }

        // Màn 3: Onboarding 2
        composable(Screen.Detail.route) {
            OnboardingScreen(
                page = onboardingPages[1],
                onNext = { navController.navigate(Screen.Third.route) }
            )
        }

        // Màn 4: Onboarding 3
        composable(Screen.Third.route) {
            OnboardingScreen(
                page = onboardingPages[2],
                onNext = { navController.navigate(Screen.Home.route) }
            )
        }

        // Màn 5: Home (Đăng nhập Google hoặc Dùng thử)
        composable(Screen.Home.route) {
            val context = LocalContext.current
            HomeScreen(
                onGoogleSignIn = {
                    Toast.makeText(context, "Đăng nhập bằng Google đang phát triển", Toast.LENGTH_SHORT).show()
                },
                onGuestLogin = {
                    todoViewModel.handleGuestLogin(
                        context = context,
                        onSuccess = {
                            Toast.makeText(context, "Đăng nhập khách thành công", Toast.LENGTH_SHORT).show()
                            navController.navigate(Screen.Dashboard.route) {
                                popUpTo(Screen.Home.route) { inclusive = true }
                            }
                        },
                        onFailure = { err ->
                            Toast.makeText(context, "Lỗi: $err", Toast.LENGTH_LONG).show()
                        }
                    )
                }
            )
        }

        // Màn 6: Dashboard (4 Tab chính)
        composable(Screen.Dashboard.route) {
            TodoShell(
                viewModel = todoViewModel,
                onAddClick = { navController.navigate(Screen.NewTask.route) },
                onOpenProfile = { navController.navigate(Screen.Profile.route) },
                onOpenTask = { id, from -> navController.navigate(Screen.TaskDetail.createRoute(id, from)) }
            )
        }

        // Màn 7: Tạo công việc mới
        composable(Screen.NewTask.route) {
            NewTaskScreen(
                viewModel = todoViewModel,
                onCancel = { navController.popBackStack() },
                onSave = { newTask ->
                    todoViewModel.addTask(newTask)
                    navController.popBackStack()
                }
            )
        }

        // Màn 8: Hồ sơ cá nhân
        composable(Screen.Profile.route) {
            ProfileScreen(
                viewModel = todoViewModel,
                onBack = { navController.popBackStack() },
                onLogout = {
                    FirebaseAuth.getInstance().signOut()
                    navController.navigate(Screen.Home.route) {
                        popUpTo(0) { inclusive = true }
                    }
                }
            )
        }

        // Màn 9: Chi tiết công việc (V2)
        composable(
            route = Screen.TaskDetail.route,
            arguments = listOf(
                navArgument("taskId") { type = NavType.IntType },
                navArgument("from") { type = NavType.StringType; defaultValue = "home" }
            )
        ) { entry ->
            val id = entry.arguments?.getInt("taskId") ?: -1
            val from = entry.arguments?.getString("from") ?: "home"
            TaskDetailScreenV2(
                viewModel = todoViewModel,
                taskId = id,
                backLabel = if (from == "list") "Danh sách" else "Trang chủ",
                onBack = { navController.popBackStack() },
                onEditTask = { taskId -> navController.navigate(Screen.EditTask.createRoute(taskId)) }
            )
        }

        // Màn 10: Sửa công việc
        composable(
            route = Screen.EditTask.route,
            arguments = listOf(
                navArgument("taskId") { type = NavType.IntType }
            )
        ) { entry ->
            val id = entry.arguments?.getInt("taskId") ?: -1
            EditTaskScreen(
                viewModel = todoViewModel,
                taskId = id,
                onCancel = { navController.popBackStack() },
                onSaveSuccess = { navController.popBackStack() }
            )
        }
    }
}

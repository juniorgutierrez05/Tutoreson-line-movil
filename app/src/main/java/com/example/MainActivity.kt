package com.example

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.model.UserRole
import com.example.ui.screens.*
import com.example.ui.theme.MyApplicationTheme
import com.example.viewmodel.TutoresViewModel
import kotlinx.coroutines.flow.collectLatest

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val viewModel: TutoresViewModel = viewModel()
            val isDarkState = viewModel.isDarkMode.collectAsState()

            MyApplicationTheme(darkTheme = isDarkState.value) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    val context = LocalContext.current
                    val navController = rememberNavController()

                    // Toast message collections
                    LaunchedEffect(key1 = true) {
                        viewModel.toastMessage.collectLatest { msg ->
                            Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                        }
                    }

                    NavHost(
                        navController = navController,
                        startDestination = "splash"
                    ) {
                        composable("splash") {
                            SplashScreen(
                                onSplashFinished = {
                                    navController.navigate("welcome") {
                                        popUpTo("splash") { inclusive = true }
                                    }
                                }
                            )
                        }

                        composable("welcome") {
                            WelcomeScreen(
                                onNavigateToLogin = { role ->
                                    navController.navigate("login/${role.name}")
                                }
                            )
                        }

                        composable(
                            route = "login/{role}",
                            arguments = listOf(navArgument("role") { type = NavType.StringType })
                        ) { backStackEntry ->
                            val roleString = backStackEntry.arguments?.getString("role") ?: "ESTUDIANTE"
                            val role = UserRole.valueOf(roleString)

                            LoginScreen(
                                role = role,
                                viewModel = viewModel,
                                onNavigateToRegister = {
                                    if (role == UserRole.ESTUDIANTE) {
                                        navController.navigate("register_student")
                                    } else {
                                        navController.navigate("register_tutor")
                                    }
                                },
                                onNavigateToDashboard = {
                                    if (role == UserRole.ESTUDIANTE) {
                                        navController.navigate("student_dashboard") {
                                            popUpTo("welcome") { inclusive = true }
                                        }
                                    } else if (role == UserRole.TUTOR) {
                                        navController.navigate("tutor_dashboard") {
                                            popUpTo("welcome") { inclusive = true }
                                        }
                                    } else {
                                        navController.navigate("admin_dashboard") {
                                            popUpTo("welcome") { inclusive = true }
                                        }
                                    }
                                    viewModel.refreshData()
                                },
                                onBack = {
                                    navController.popBackStack()
                                }
                            )
                        }

                        composable("register_student") {
                            RegisterStudentScreen(
                                viewModel = viewModel,
                                onNavigateBack = {
                                    navController.popBackStack()
                                },
                                onNavigateToDashboard = {
                                    navController.navigate("student_dashboard") {
                                        popUpTo("welcome") { inclusive = true }
                                    }
                                }
                            )
                        }

                        composable("register_tutor") {
                            RegisterTutorScreen(
                                viewModel = viewModel,
                                onNavigateBack = {
                                    navController.popBackStack()
                                },
                                onNavigateToDashboard = {
                                    navController.navigate("tutor_dashboard") {
                                        popUpTo("welcome") { inclusive = true }
                                    }
                                }
                            )
                        }

                        composable("student_dashboard") {
                            StudentMainLayout(
                                viewModel = viewModel,
                                onLogout = {
                                    viewModel.logout()
                                    navController.navigate("welcome") {
                                        popUpTo(0)
                                    }
                                }
                            )
                        }

                        composable("tutor_dashboard") {
                            TutorMainLayout(
                                viewModel = viewModel,
                                onLogout = {
                                    viewModel.logout()
                                    navController.navigate("welcome") {
                                        popUpTo(0)
                                    }
                                }
                            )
                        }

                        composable("admin_dashboard") {
                            AdminMainLayout(
                                viewModel = viewModel,
                                onLogout = {
                                    viewModel.logout()
                                    navController.navigate("welcome") {
                                        popUpTo(0)
                                    }
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}

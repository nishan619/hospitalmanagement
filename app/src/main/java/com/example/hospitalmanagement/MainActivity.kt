package com.example.hospitalmanagement

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.hospitalmanagement.ui.screens.admin.AddEditDoctorScreen
import com.example.hospitalmanagement.ui.screens.admin.AdminDashboard
import com.example.hospitalmanagement.ui.screens.admin.DoctorListScreen
import com.example.hospitalmanagement.ui.screens.auth.*
import com.example.hospitalmanagement.ui.screens.user.AppointmentListScreen
import com.example.hospitalmanagement.ui.screens.user.BookEditAppointmentScreen
import com.example.hospitalmanagement.ui.screens.user.UserDashboard
import com.example.hospitalmanagement.ui.theme.HospitalManagementTheme
import com.example.hospitalmanagement.viewmodel.AppointmentViewModel
import com.example.hospitalmanagement.viewmodel.AuthViewModel
import com.example.hospitalmanagement.viewmodel.DoctorViewModel
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            HospitalManagementTheme {
                AppNavigation()
            }
        }
    }
}

@Composable
fun AppNavigation() {
    val navController = rememberNavController()
    val authViewModel: AuthViewModel = viewModel()
    val doctorViewModel: DoctorViewModel = viewModel()
    val appointmentViewModel: AppointmentViewModel = viewModel()

    NavHost(navController = navController, startDestination = "splash") {
        composable("splash") {
            SplashScreen(
                viewModel = authViewModel,
                onNavigateToLogin = {
                    navController.navigate("login") {
                        popUpTo("splash") { inclusive = true }
                    }
                },
                onNavigateToDashboard = { role ->
                    val destination = if (role == "admin") "admin_dashboard" else "user_dashboard"
                    navController.navigate(destination) {
                        popUpTo("splash") { inclusive = true }
                    }
                }
            )
        }
        
        composable("login") {
            LoginScreen(
                viewModel = authViewModel,
                onNavigateToRegister = { navController.navigate("register") },
                onNavigateToForgotPassword = { navController.navigate("forgot_password") },
                onLoginSuccess = { role ->
                    val destination = if (role == "admin") "admin_dashboard" else "user_dashboard"
                    navController.navigate(destination) {
                        popUpTo("login") { inclusive = true }
                    }
                }
            )
        }
        
        composable("register") {
            RegisterScreen(
                viewModel = authViewModel,
                onNavigateToLogin = { navController.popBackStack() },
                onRegisterSuccess = {
                    navController.navigate("user_dashboard") {
                        popUpTo("register") { inclusive = true }
                    }
                }
            )
        }
        
        composable("forgot_password") {
            ForgotPasswordScreen(
                viewModel = authViewModel,
                onNavigateBack = { navController.popBackStack() }
            )
        }
        
        composable("admin_dashboard") {
            AdminDashboard(
                authViewModel = authViewModel,
                onNavigateToDoctorList = { navController.navigate("doctor_list") },
                onNavigateToAppointmentList = { navController.navigate("admin_appointment_list") },
                onLogout = {
                    navController.navigate("login") {
                        popUpTo("admin_dashboard") { inclusive = true }
                    }
                }
            )
        }
        
        composable("user_dashboard") {
            UserDashboard(
                authViewModel = authViewModel,
                onNavigateToDoctorList = { navController.navigate("doctor_list") },
                onNavigateToAppointmentList = { navController.navigate("user_appointment_list") },
                onLogout = {

                    navController.navigate("login") {
                        popUpTo("user_dashboard") { inclusive = true }
                    }
                }
            )
        }

        composable("doctor_list") {
            val user by authViewModel.currentUser.collectAsState()

            DoctorListScreen(
                viewModel = doctorViewModel,
                isAdmin = user?.role == "admin",
                onNavigateToAddEdit = { doctorId ->
                    if (user?.role == "admin") {
                        navController.navigate("add_edit_doctor?doctorId=$doctorId")
                    } else {
                        navController.navigate("book_appointment?doctorId=$doctorId")
                    }
                },
                onNavigateBack = { navController.popBackStack() }
            )
        }
        
        composable(
            "add_edit_doctor?doctorId={doctorId}",
            arguments = listOf(navArgument("doctorId") { nullable = true; type = NavType.StringType })
        ) { backStackEntry ->
            val doctorId = backStackEntry.arguments?.getString("doctorId")
            AddEditDoctorScreen(
                viewModel = doctorViewModel,
                doctorId = doctorId,
                onNavigateBack = { navController.popBackStack() }
            )
        }
        
        composable(
            "book_appointment?doctorId={doctorId}",
            arguments = listOf(navArgument("doctorId") { nullable = true; type = NavType.StringType })
        ) { backStackEntry ->
            val doctorId = backStackEntry.arguments?.getString("doctorId")
            BookEditAppointmentScreen(
                viewModel = appointmentViewModel,
                doctorViewModel = doctorViewModel,
                authViewModel = authViewModel,
                doctorId = doctorId,
                onNavigateBack = { navController.popBackStack() }
            )
        }
        
        composable("user_appointment_list") {
            AppointmentListScreen(
                viewModel = appointmentViewModel,
                authViewModel = authViewModel,
                isAdmin = false,
                onNavigateToEdit = { appointmentId ->
                    navController.navigate("edit_appointment?appointmentId=$appointmentId")
                },
                onNavigateBack = { navController.popBackStack() }
            )
        }
        
        composable("admin_appointment_list") {
            AppointmentListScreen(
                viewModel = appointmentViewModel,
                authViewModel = authViewModel,
                isAdmin = true,
                onNavigateToEdit = {},
                onNavigateBack = { navController.popBackStack() }
            )
        }
        
        composable(
            "edit_appointment?appointmentId={appointmentId}",
            arguments = listOf(navArgument("appointmentId") { type = NavType.StringType })
        ) { backStackEntry ->
            val appointmentId = backStackEntry.arguments?.getString("appointmentId")
            BookEditAppointmentScreen(
                viewModel = appointmentViewModel,
                doctorViewModel = doctorViewModel,
                authViewModel = authViewModel,
                appointmentId = appointmentId,
                onNavigateBack = { navController.popBackStack() }
            )
        }
    }
}

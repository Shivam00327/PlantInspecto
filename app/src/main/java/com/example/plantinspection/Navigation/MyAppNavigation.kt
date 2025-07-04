package com.example.plantinspection.Navigation

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.plantinspection.Admin.AdminDashboardScreen
import com.example.plantinspection.Admin.PlantCheckpointsScreen
import com.example.plantinspection.Admin.ReportScreen
import com.example.plantinspection.HomeScreen
import com.example.plantinspection.SignUpLogin.LoginScreen
import com.example.plantinspection.SignUpLogin.SignUpScreen
import com.example.plantinspection.User.UserCheckpointScreen
import com.example.plantinspection.User.UserDashboardScreen
import com.example.plantinspection.ViewModel.AuthViewModel


@Composable
fun MyAppNavigation(modifier: Modifier, authViewModel: AuthViewModel) {
    val navController = rememberNavController()
    NavHost(
        navController = navController,
        startDestination = "login"
    ) {
        composable("login") {
            LoginScreen(
                modifier = modifier,
                navController = navController,
                authViewModel = authViewModel
            )
        }
        composable("signup") {
            SignUpScreen(
                modifier = modifier,
                navController = navController,
                authViewModel = authViewModel
            )
        }


        composable("home") {
            HomeScreen(
                modifier = modifier,
                navController = navController,
                authViewModel = authViewModel
            )
        }


        composable("admin_dashboard") {
            AdminDashboardScreen(
                modifier = modifier,
                navController = navController,
                authViewModel = authViewModel
            )
        }

        composable("user_dashboard") {
            UserDashboardScreen(
                modifier = modifier,
                navController = navController,
                authViewModel = authViewModel
            )
        }


        composable(
            route = "plant_checkpoints/{plantId}",
            arguments = listOf(navArgument("plantId") { type = NavType.StringType })
        ) { backStackEntry ->
            val plantId = backStackEntry.arguments?.getString("plantId") ?: ""
            PlantCheckpointsScreen(
                plantId = plantId,
                navController = navController
            )
        }

        composable(
            "user_checkpoints/{plantId}/{plantName}",
            arguments = listOf(
                navArgument("plantId") { type = NavType.StringType },
                navArgument("plantName") { type = NavType.StringType }
            )
        ) { backStackEntry ->
            val plantId = backStackEntry.arguments?.getString("plantId") ?: ""
            val plantName = backStackEntry.arguments?.getString("plantName") ?: ""


            UserCheckpointScreen(
                plantId = plantId,
                plantName=plantName,
                authViewModel = authViewModel
            )
        }
        composable(
            "report/{plantId}",
            arguments = listOf(navArgument("plantId") { type = NavType.StringType })
        ) {backStackEntry ->
            val plantId = backStackEntry.arguments?.getString("plantId") ?: ""
            ReportScreen(plantId = plantId)
        }

    }
}

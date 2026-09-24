package com.it.support.ticketing

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.it.support.ticketing.theme.MedITTheme
import com.it.support.ticketing.theme.Surface
import com.it.support.ticketing.viewmodels.TicketViewModel
import com.it.support.ticketing.views.*

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MedITTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = Surface
                ) {
                    MedITApp()
                }
            }
        }
    }
}

@Composable
fun MedITApp() {
    val navController = rememberNavController()
    val viewModel: TicketViewModel = viewModel()

    NavHost(
        navController = navController,
        startDestination = "login"
    ) {
        // 1. Login Screen
        composable("login") {
            LoginScreen(
                viewModel = viewModel,
                onLoginSuccess = {
                    navController.navigate("dashboard") {
                        popUpTo("login") { inclusive = true }
                    }
                },
                onEmergencyCall = { }
            )
        }

        // 2. User Dashboard Screen
        composable("dashboard") {
            DashboardScreen(
                viewModel = viewModel,
                onNavigateToCreate = { navController.navigate("create") },
                onNavigateToTickets = { navController.navigate("tickets") },
                onNavigateToDetail = { ticket ->
                    viewModel.selectTicket(ticket)
                    navController.navigate("detail")
                },
                onNavigateToProfile = { navController.navigate("profile") },
                onNavigateToNotifications = { navController.navigate("notifications") },
                onEmergencyCall = { }
            )
        }

        // 3. Ticket List Screen
        composable("tickets") {
            TicketListScreen(
                viewModel = viewModel,
                onNavigateToCreate = { navController.navigate("create") },
                onNavigateToDetail = { ticket ->
                    viewModel.selectTicket(ticket)
                    navController.navigate("detail")
                },
                onNavigateToDashboard = { navController.navigate("dashboard") },
                onNavigateToProfile = { navController.navigate("profile") },
                onNavigateToNotifications = { navController.navigate("notifications") }
            )
        }

        // 4. Create Ticket Screen
        composable("create") {
            CreateTicketScreen(
                viewModel = viewModel,
                onSubmitSuccess = {
                    navController.navigate("tickets") {
                        popUpTo("dashboard")
                    }
                },
                onNavigateToDashboard = { navController.navigate("dashboard") },
                onNavigateToTickets = { navController.navigate("tickets") },
                onNavigateToProfile = { navController.navigate("profile") }
            )
        }

        // 5. Ticket Detail Screen
        composable("detail") {
            DetailTicketScreen(
                viewModel = viewModel,
                onBackClick = { navController.popBackStack() },
                onNavigateToProfile = { navController.navigate("profile") },
                onEmergencyCall = { }
            )
        }

        // 6. User Profile Screen
        composable("profile") {
            ProfileScreen(
                viewModel = viewModel,
                onNavigateToDashboard = { navController.navigate("dashboard") },
                onNavigateToCreate = { navController.navigate("create") },
                onNavigateToTickets = { navController.navigate("tickets") },
                onNavigateToNotifications = { navController.navigate("notifications") },
                onLogout = {
                    navController.navigate("login") {
                        popUpTo(0) { inclusive = true }
                    }
                },
                onEmergencyCall = { }
            )
        }

        // 7. Notification Settings Screen
        composable("notifications") {
            NotificationSettingsScreen(
                viewModel = viewModel,
                onBackClick = { navController.popBackStack() },
                onNavigateToProfile = { navController.navigate("profile") }
            )
        }
    }
}

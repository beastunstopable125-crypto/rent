package com.manage.rent.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.manage.rent.ui.screens.auth.LoginScreen
import com.manage.rent.ui.screens.dashboard.DashboardScreen
import com.manage.rent.ui.screens.splash.SplashScreen
import com.manage.rent.ui.screens.tenants.TenantListScreen
import com.manage.rent.ui.screens.tenants.AddTenantScreen
import com.manage.rent.ui.screens.tenants.TenantDetailsScreen
import com.manage.rent.ui.screens.payments.PaymentScreen
import com.manage.rent.ui.screens.analytics.AnalyticsScreen
import com.manage.rent.ui.screens.caretaker.CaretakerScreen
import com.manage.rent.ui.screens.settings.SettingsScreen
import com.manage.rent.ui.screens.settings.ProfileScreen

@Composable
fun NavGraph(navController: NavHostController) {
    NavHost(
        navController = navController,
        startDestination = Screen.Splash.route
    ) {
        composable(Screen.Splash.route) {
            SplashScreen(onSplashFinished = { isLoggedIn ->
                val destination = if (isLoggedIn) Screen.Dashboard.route else Screen.Login.route
                navController.navigate(destination) {
                    popUpTo(Screen.Splash.route) { inclusive = true }
                }
            })
        }
        composable(Screen.Login.route) {
            LoginScreen(onLoginSuccess = {
                navController.navigate(Screen.Dashboard.route) {
                    popUpTo(Screen.Login.route) { inclusive = true }
                }
            })
        }
        composable(Screen.Dashboard.route) {
            DashboardScreen(navController = navController)
        }
        composable(Screen.TenantList.route) {
            TenantListScreen(navController = navController)
        }
        composable(Screen.AddTenant.route) {
            AddTenantScreen(navController = navController)
        }
        composable(
            route = Screen.TenantDetails.route,
            arguments = listOf(navArgument("tenantId") { type = NavType.StringType })
        ) { backStackEntry ->
            val tenantId = backStackEntry.arguments?.getString("tenantId") ?: ""
            TenantDetailsScreen(tenantId = tenantId, navController = navController)
        }
        composable(
            route = Screen.Payment.route,
            arguments = listOf(navArgument("tenantId") { type = NavType.StringType })
        ) { backStackEntry ->
            val tenantId = backStackEntry.arguments?.getString("tenantId") ?: ""
            PaymentScreen(tenantId = tenantId, navController = navController)
        }
        composable(Screen.Analytics.route) {
            AnalyticsScreen(navController = navController)
        }
        composable(Screen.Caretaker.route) {
            CaretakerScreen(navController = navController)
        }
        composable(Screen.Settings.route) {
            SettingsScreen(navController = navController)
        }
        composable(Screen.Profile.route) {
            ProfileScreen(navController = navController)
        }
    }
}

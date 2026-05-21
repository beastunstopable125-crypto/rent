package com.manage.rent.ui.navigation

sealed class Screen(val route: String) {
    object Splash : Screen("splash")
    object Login : Screen("login")
    object Dashboard : Screen("dashboard")
    object TenantList : Screen("tenant_list")
    object AddTenant : Screen("add_tenant")
    object TenantDetails : Screen("tenant_details/{tenantId}") {
        fun createRoute(tenantId: String) = "tenant_details/$tenantId"
    }
    object Payment : Screen("payment/{tenantId}") {
        fun createRoute(tenantId: String) = "payment/$tenantId"
    }
    object Analytics : Screen("analytics")
    object Caretaker : Screen("caretaker")
    object Settings : Screen("settings")
    object Profile : Screen("profile")
}

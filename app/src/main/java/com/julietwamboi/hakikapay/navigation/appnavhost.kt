package com.julietwamboi.hakikapay.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.julietwamboi.hakikapay.*
import com.julietwamboi.hakikapay.admin.AdminDashboard
import com.julietwamboi.hakikapay.buyerdashboard.BuyerDashboard
import com.julietwamboi.hakikapay.orders.OrdersScreen
import com.julietwamboi.hakikapay.products.AddProductScreen
import com.julietwamboi.hakikapay.products.UpdateProductScreen
import com.julietwamboi.hakikapay.sellerdashboard.SellerDashboard

@Composable
fun AppNavHost(
    modifier: Modifier = Modifier,
    navController: NavHostController = rememberNavController(),
    startDestination: String = ROUTE_SPLASH
) {

    NavHost(
        navController = navController,
        modifier = modifier,
        startDestination = startDestination
    ) {

        // Splash Screen
        composable(ROUTE_SPLASH) {
            SplashScreen(navController)
        }

        // Home Screen
        composable(ROUTE_HOME) {
            HomeScreen(
                onLoginClick = { navController.navigate(ROUTE_LOGIN) },
                onRegisterClick = { navController.navigate(ROUTE_REGISTER) }
            )
        }

        // Login Screen
        composable(ROUTE_LOGIN) {
            LoginScreen(
                navController = navController,
                onNavigateToRegister = { navController.navigate(ROUTE_REGISTER) },
                onNavigateToForgotPassword = { navController.navigate(ROUTE_FORGOT_PASSWORD) }
            )
        }

        // Register Screen
        composable(ROUTE_REGISTER) {
            RegisterScreen(
                navController = navController,
                onNavigateToLogin = { navController.navigate(ROUTE_LOGIN) }
            )
        }

        // Forgot Password Screen
        composable(ROUTE_FORGOT_PASSWORD) {
            ForgotPasswordScreen(
                onNavigateToLogin = { navController.navigate(ROUTE_LOGIN) }
            )
        }

        // Dashboard Screen
        composable("$ROUTE_DASHBOARD/{role}") { backStackEntry ->
            val role = backStackEntry.arguments?.getString("role") ?: "Buyer"
            when {
                role.equals("Admin", ignoreCase = true) -> {
                    AdminDashboard(navController)
                }
                role.equals("Seller", ignoreCase = true) -> {
                    SellerDashboard(navController)
                }
                else -> {
                    BuyerDashboard(navController)
                }
            }
        }
        
        // Add Product Screen
        composable(ROUTE_ADD_PRODUCT) {
            AddProductScreen(navController)
        }

        // Update Product Screen
        composable("$ROUTE_UPDATE_PRODUCT/{productId}") { backStackEntry ->
            val productId = backStackEntry.arguments?.getString("productId") ?: ""
            UpdateProductScreen(navController, productId)
        }

        // Orders Screen
        composable(ROUTE_ORDERS) {
            OrdersScreen(navController)
        }
        
        // Explicit Admin Route if needed
        composable(ROUTE_ADMIN) {
            AdminDashboard(navController)
        }
    }
}

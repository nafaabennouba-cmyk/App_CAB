package com.example.app_cab

import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.navigation.compose.currentBackStackEntryAsState

// Variable globale simple pour retenir le rôle de l'utilisateur connecté dans l'app
var currentUserRole by mutableStateOf("admin")
var currentUserId by mutableStateOf(1) // 1 par défaut, ou l'ID récupéré lors du login

@Composable
fun AppNavigation() {
    val navController = rememberNavController()
    val apiServiceInstance = ApiService.create()

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    val screensWithBottomNav = listOf("home_screen", "stocks", "history", "admin_home_screen", "user_home_screen", "account")
    val showBottomBar = currentRoute in screensWithBottomNav

    Scaffold(
        bottomBar = {
            if (showBottomBar) {
                val activeKey = when (currentRoute) {
                    "admin_home_screen", "user_home_screen", "home_screen" -> "home"
                    "stocks" -> "stock"
                    "history" -> "history"
                    "account" -> "account"
                    else -> "home"
                }

                BottomNav(
                    active = activeKey,
                    onNavigate = { routeKey ->
                        when (routeKey) {
                            "home" -> {
                                val destination = if (currentUserRole == "admin") "admin_home_screen" else "user_home_screen"
                                navController.navigate(destination) {
                                    popUpTo(destination) { inclusive = false }
                                    launchSingleTop = true
                                }
                            }
                            "stock" -> navController.navigate("stocks") { launchSingleTop = true }
                            "scan" -> navController.navigate("scan") { launchSingleTop = true }
                            "history" -> navController.navigate("history") { launchSingleTop = true }
                            "account" -> navController.navigate("account") { launchSingleTop = true }
                        }
                    }
                )
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
        ) {
            NavHost(
                navController = navController,
                startDestination = "login_screen"
            ) {

                composable("login_screen") {
                    LoginScreen(navController)
                }

                composable("forgot_password") {
                    ForgotPasswordScreen(
                        navController = navController,
                        apiService = apiServiceInstance
                    )
                }

                composable("admin_home_screen") {
                    currentUserRole = "admin"
                    HomeScreen(navController)
                }

                composable(route = "user_home_screen") {
                    currentUserRole = "user"
                    UserHomeScreen(
                        navController = navController,
                        apiService = apiServiceInstance,
                        currentUserId = currentUserId
                    )
                }

                composable("stocks") {
                    StockScreen(
                        apiService = apiServiceInstance,
                        onBackClick = { navController.popBackStack() })
                }

                composable("scan") {
                    val productViewModel: ProductViewModel = androidx.lifecycle.viewmodel.compose.viewModel()

                    ScanScreen(
                        viewModel = productViewModel,
                        currentUserId = currentUserId, // <--- Transmis ici pour l'historique par utilisateur
                        onProductFound = { product ->
                            val id = product.remoteId ?: 0
                            navController.navigate("update_stock/$id/${product.nom}/${product.quantite}/${product.codeBarre}")
                        },
                        onNewProduct = { barcode ->
                            navController.navigate("add_product/$barcode")
                        },
                        onBackClick = {
                            navController.popBackStack()
                        }
                    )
                }

                composable(route = "product_list") {
                    ProductListScreen(navController = navController)
                }

                composable("account") {
                    AccountScreen(
                        navController = navController,
                        apiService = apiServiceInstance,
                        onLogout = {
                            currentUserRole = "user"
                            currentUserId = 1

                            navController.navigate("login_screen") {
                                popUpTo(0) { inclusive = true }
                            }
                        }
                    )
                }

                composable("add_product/{barcode}") { backStackEntry ->
                    val barcodeArg = backStackEntry.arguments?.getString("barcode") ?: ""
                    val targetHome = if (currentUserRole == "admin") "admin_home_screen" else "user_home_screen"

                    // On instancie le ViewModel ici pour l'écran d'ajout offline-first
                    val productViewModel: ProductViewModel = androidx.lifecycle.viewmodel.compose.viewModel()

                    AddProductScreen(
                        barcode = barcodeArg,
                        viewModel = productViewModel,
                        userId = currentUserId,
                        onSuccess = {
                            navController.navigate(targetHome) {
                                popUpTo(targetHome) { inclusive = true }
                            }
                        },
                        onBackClick = { navController.popBackStack() }
                    )
                }

                composable("update_stock/{id}/{nom}/{quantite}/{codeBarre}") { backStackEntry ->
                    val idArg = backStackEntry.arguments?.getString("id")?.toIntOrNull() ?: 0
                    val nomArg = backStackEntry.arguments?.getString("nom") ?: ""
                    val quantiteArg = backStackEntry.arguments?.getString("quantite")?.toIntOrNull() ?: 0
                    val codeBarreArg = backStackEntry.arguments?.getString("codeBarre") ?: ""
                    val targetHome = if (currentUserRole == "admin") "admin_home_screen" else "user_home_screen"

                    UpdateStockScreen(
                        navController = navController,
                        productId = idArg,
                        initialCodeBarre = codeBarreArg,
                        initialNom = nomArg,
                        initialQuantite = quantiteArg,
                        apiService = apiServiceInstance,
                        currentUserRole = currentUserRole,
                        currentUserId = currentUserId,
                        onSuccess = {
                            navController.navigate(targetHome) {
                                popUpTo(targetHome) { inclusive = false }
                            }
                        }
                    )
                }

                composable("history") {
                    HistoryScreen(navController = navController)
                }

                composable("alerts") {
                    AlertsScreen(
                        navController = navController,
                    )
                }

                composable("alerts_screen") {
                    AlertsScreen(
                        navController = navController,
                    )
                }
            }
        }
    }
}
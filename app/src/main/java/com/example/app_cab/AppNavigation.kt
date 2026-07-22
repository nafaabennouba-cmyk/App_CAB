package com.example.app_cab

import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.compose.ui.platform.LocalContext
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.navigation.compose.currentBackStackEntryAsState

@Composable
fun AppNavigation() {
    val navController = rememberNavController()
    val apiServiceInstance = ApiService.create()

    // Permet de savoir sur quel écran on se trouve actuellement pour gérer la BottomBar
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    // Liste des écrans où l'on veut afficher la barre de navigation du bas
    val screensWithBottomNav = listOf("home_screen", "stocks", "history")
    val showBottomBar = currentRoute in screensWithBottomNav

    Scaffold(
        bottomBar = {
            if (showBottomBar) {
                // On mappe ta route actuelle avec la clé attendue par ton composant BottomNav
                val activeKey = when (currentRoute) {
                    "home_screen" -> "home"
                    "stocks" -> "stock"
                    "history" -> "history"
                    else -> "home"
                }

                BottomNav(
                    active = activeKey,
                    onNavigate = { routeKey ->
                        // Action lorsqu'on clique sur un onglet de la barre
                        when (routeKey) {
                            "home" -> navController.navigate("home_screen") {
                                popUpTo("home_screen") { inclusive = false }
                                launchSingleTop = true
                            }
                            "stock" -> navController.navigate("stocks") {
                                launchSingleTop = true
                            }
                            "scan" -> navController.navigate("scan") {
                                launchSingleTop = true
                            }
                            "history" -> navController.navigate("history") {
                                launchSingleTop = true
                            }
                            "alerts" -> {
                                // TODO: Ajoute ta route d'alertes ici si tu l'as créée
                                // navController.navigate("alerts")
                            }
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

                composable("home_screen") {
                    HomeScreen(navController)
                }

                composable("stocks") {
                    StockScreen(
                        apiService = apiServiceInstance,
                        onBackClick = { navController.popBackStack() })
                }

                composable("scan") {
                    ScanScreen(
                        apiService = apiServiceInstance,
                        onProductFound = { product ->
                            navController.navigate("update_stock/${product.id}/${product.nom}/${product.quantite}")
                        },
                        onNewProduct = { barcode ->
                            navController.navigate("add_product/$barcode")
                        },
                        onBackClick = {
                            navController.popBackStack()
                        }
                    )
                }

                composable("add_product/{barcode}") { backStackEntry ->
                    val barcodeArg = backStackEntry.arguments?.getString("barcode") ?: ""

                    AddProductScreen(
                        barcode = barcodeArg,
                        apiService = apiServiceInstance,
                        onSuccess = {
                            navController.navigate("home_screen") {
                                popUpTo("home_screen") { inclusive = true }
                            }
                        },
                        onBackClick = { navController.popBackStack() }
                    )
                }

                composable("update_stock/{id}/{nom}/{quantite}") { backStackEntry ->
                    val idArg = backStackEntry.arguments?.getString("id")?.toIntOrNull() ?: 0
                    val nomArg = backStackEntry.arguments?.getString("nom") ?: ""
                    val quantiteArg = backStackEntry.arguments?.getString("quantite")?.toIntOrNull() ?: 0

                    UpdateStockScreen(
                        productId = idArg,
                        initialNom = nomArg,
                        initialQuantite = quantiteArg,
                        apiService = apiServiceInstance,
                        onSuccess = {
                            navController.navigate("home_screen") {
                                popUpTo("home_screen") { inclusive = true }
                            }
                        },
                        onBackClick = { navController.popBackStack() }
                    )
                }

                // CORRIGÉ ICI : HistoryScreen prend uniquement le navController comme l'écran Home ou Login
                composable("history") {
                    HistoryScreen(navController = navController)
                }

                composable("alerts") {
                    AlertsScreen(
                        navController = navController,
                        apiService = apiServiceInstance
                    )
                }
            }
        }
    }
}
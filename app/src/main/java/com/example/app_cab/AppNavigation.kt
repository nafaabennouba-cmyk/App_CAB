package com.example.app_cab

import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import android.widget.Toast
import androidx.compose.ui.platform.LocalContext

@Composable
fun AppNavigation() {
    val navController = rememberNavController()
    val apiServiceInstance = ApiService.create()

    // Structure demandée avec le paramètre builder explicite
    NavHost(
        navController = navController,
        startDestination = "login_screen",
        builder = {
            // Écran de Connexion
            composable("login_screen") {
                LoginScreen(navController)
            }

            // Écran Principal (Menu)
            composable("home_screen") {
                HomeScreen(navController)
            }

            composable("stocks") {
                StockScreen(
                    apiService = apiServiceInstance,
                    onBackClick = { navController.popBackStack() })
            }

            // 1. Ton bloc "scan" modifié
            composable("scan") {
                val context = LocalContext.current

                ScanScreen(
                    apiService = apiServiceInstance,
                    onProductFound = { product ->
                        // SCÉNARIO A (Finalisé) : Le produit existe ➔ On ouvre l'écran de modification avec ses infos !
                        navController.navigate("update_stock/${product.id}/${product.nom}/${product.quantite}")
                    },
                    onNewProduct = { barcode ->
                        // SCÉNARIO B (Déjà validé) : Le code-barres n'existe pas ➔ On ouvre le formulaire d'ajout
                        navController.navigate("add_product/$barcode")
                    },
                    onBackClick = {
                        navController.popBackStack()
                    }
                )
            }

// 2. LA ROUTE MANQUANTE À AJOUTER ICI :
            composable("add_product/{barcode}") { backStackEntry ->
                // Extraction de la variable passée dans la route
                val barcodeArg = backStackEntry.arguments?.getString("barcode") ?: ""

                AddProductScreen(
                    barcode = barcodeArg,
                    apiService = apiServiceInstance,
                    onSuccess = {
                        // Retour au menu après l'ajout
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

            composable("history") {
                HistoryScreen(
                    apiService = apiServiceInstance,
                    onBackClick = { navController.popBackStack() }
                )
            }


        }
    )
}


package com.example.app_cab

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier

@Composable
fun MainAppContainer(apiService: ApiService) {
    // État pour mémoriser l'écran actif ("home" par défaut)
    var currentScreen by remember { mutableStateOf("home") }

    Scaffold(
        bottomBar = {
            BottomNav(
                active = currentScreen,
                onNavigate = { route -> currentScreen = route }
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
        ) {
            // Affichage dynamique selon l'onglet actif
            when (currentScreen) {
                "home" -> {
                    // Écran d'Accueil (tu pourras remplacer par ton composant Dashboard)
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text(text = "Écran d'Accueil")
                    }
                }
                "stock" -> {
                    // Écran de Stock
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text(text = "Vision du stock")
                    }
                }
                "scan" -> {
                    // Ton écran de Scan existant
                    ScanScreen(
                        apiService = apiService,
                        onProductFound = { /* Action produit trouvé */ },
                        onNewProduct = { /* Action nouveau produit */ },
                        onBackClick = { currentScreen = "home" }
                    )
                }
                "history" -> {
                    // Écran d'Historique
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text(text = "Historique des scans")
                    }
                }
                "alerts" -> {
                    // Écran des Alertes
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text(text = "Alertes critiques")
                    }
                }
            }
        }
    }
}

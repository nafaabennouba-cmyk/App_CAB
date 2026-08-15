package com.example.app_cab

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProductListScreen(navController: NavController, viewModel: ProductViewModel = viewModel()) {
    val productList by viewModel.products.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Stock Local (Room)") },
                navigationIcon = {
                    // Bouton Retour adapté au rôle de l'utilisateur
                    IconButton(onClick = {
                        val targetHome = if (currentUserRole == "admin") "admin_home_screen" else "user_home_screen"
                        navController.navigate(targetHome) {
                            popUpTo(targetHome) { inclusive = true }
                        }
                    }) {
                        Icon(imageVector = Icons.Default.ArrowBack, contentDescription = "Retour à l'accueil")
                    }
                },
                actions = {
                    // Bouton de rafraîchissement intelligent (Anti-duplication)
                    IconButton(onClick = { viewModel.refreshProducts() }) {
                        Icon(imageVector = Icons.Default.Refresh, contentDescription = "Synchroniser")
                    }
                }
            )
        }
    ) { paddingValues ->
        Surface(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues),
            color = MaterialTheme.colorScheme.background
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp)
            ) {
                if (productList.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .weight(1f),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = "Aucun produit en cache local.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Button(onClick = { viewModel.refreshProducts() }) {
                                Text("Synchroniser maintenant")
                            }
                        }
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(productList) { product ->
                            Card(
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(16.dp)) {
                                    Text(text = product.nom, style = MaterialTheme.typography.titleMedium)
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(text = "Quantité : ${product.quantite}", style = MaterialTheme.typography.bodyMedium)
                                    Text(text = "Emplacement : ${product.emplacement}", style = MaterialTheme.typography.bodyMedium)

                                    // Indicateur visuel si le produit a des modifications locales non synchronisées
                                    if (!product.isSynced) {
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(
                                            text = "Modifié hors-ligne (En attente de synco)",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.error
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
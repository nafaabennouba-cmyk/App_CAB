package com.example.app_cab

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController

@Composable
fun HomeScreen(navController: NavController) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(text = "Menu Principal", style = MaterialTheme.typography.headlineLarge)

        Spacer(modifier = Modifier.height(32.dp))


        Button(
            onClick = {
                // 🏁 On déclenche la route vers l'historique qu'on a créée dans AppNavigation
                navController.navigate("history")
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.secondary // Une couleur différente pour le différencier
            )
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Tu peux laisser le texte seul ou ajouter une icône si tu veux
                Text("Historique des Scans", fontSize = 18.sp)
            }
        }

        // Ce bouton lancera l'appareil photo dans la Phase 3 de ton projet !
        Button(
            onClick = { navController.navigate("scan") },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Scanner un Code-Barres")
        }

        Spacer(modifier = Modifier.height(16.dp))

        Button(
            onClick = {navController.navigate("stocks") },
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary)
        ) {
            Text("Consulter l'état des Stocks")
        }
    }
}
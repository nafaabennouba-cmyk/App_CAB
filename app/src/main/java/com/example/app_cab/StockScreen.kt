package com.example.app_cab

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack // Ou Icons.Default.Home
import androidx.navigation.NavController

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StockScreen(apiService: ApiService, onBackClick: () -> Unit) {
    var products by remember { mutableStateOf<List<Product>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()

    // Charger les données au démarrage de l'écran
    LaunchedEffect(Unit) {
        scope.launch {
            try {
                val response = apiService.getProducts()
                if (response.success) {
                    products = response.products
                } else {
                    errorMessage = "Impossible de récupérer les articles"
                }
            } catch (e: Exception) {
                errorMessage = "Erreur réseau : ${e.localizedMessage}"
            } finally {
                isLoading = false
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Vision du Stock") },
                navigationIcon = {
                    IconButton(onClick = {
                        onBackClick() // 🪄 On utilise la fonction de retour existante !
                    }) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Retour Accueil"
                        )
                    }
                }
            )
        }
    ){ paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .background(Color(0xFFF7F9FC)),
            contentAlignment = Alignment.Center
        ) {
            if (isLoading) {
                CircularProgressIndicator(color = Color(0xFF4A5D82))
            } else if (errorMessage != null) {
                Text(text = errorMessage!!, color = Color.Red, fontSize = 16.sp)
            } else if (products.isEmpty()) {
                Text(text = "Aucun médicament en stock.", fontSize = 16.sp, color = Color.Gray)
            } else {
                // Liste optimisée et déroulante pour les médicaments
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(products) { product ->
                        ProductItem(product)
                    }
                }
            }
        }
    }
}

@Composable
fun ProductItem(product: Product) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = product.nom,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF333333)
                )
                // Pastille de quantité
                Box(
                    modifier = Modifier
                        .background(
                            color = if (product.quantite > 50) Color(0xFFE2F0D9) else Color(0xFFFCE4D6),
                            shape = RoundedCornerShape(8.dp)
                        )
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = "Qté: ${product.quantite}",
                        color = if (product.quantite > 50) Color(0xFF385723) else Color(0xFFC65911),
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(text = "Forme: ${product.forme} (${product.dosage})", fontSize = 14.sp, color = Color.Gray)
            Text(text = "Emplacement: ${product.emplacement}", fontSize = 14.sp, color = Color.Gray)

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = "Périme le : ${product.date_peremption}",
                fontSize = 12.sp,
                color = Color(0xFFC00000),
                fontWeight = FontWeight.Medium
            )
        }
    }
}
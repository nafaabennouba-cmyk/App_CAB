package com.example.app_cab



import androidx.compose.foundation.background

import androidx.compose.foundation.layout.*

import androidx.compose.foundation.lazy.LazyColumn

import androidx.compose.foundation.lazy.items

import androidx.compose.foundation.shape.RoundedCornerShape

import androidx.compose.material.icons.Icons

import androidx.compose.material.icons.automirrored.filled.ArrowBack

import androidx.compose.material.icons.filled.Clear

import androidx.compose.material.icons.filled.Search

import androidx.compose.material.icons.filled.Delete

import androidx.compose.material3.*

import androidx.compose.runtime.*

import androidx.compose.ui.Alignment

import androidx.compose.ui.Modifier

import androidx.compose.ui.draw.clip

import androidx.compose.ui.graphics.Color

import androidx.compose.ui.text.font.FontWeight

import androidx.compose.ui.unit.dp

import androidx.compose.ui.unit.sp

import androidx.lifecycle.viewmodel.compose.viewModel



@OptIn(ExperimentalMaterial3Api::class)

@Composable

fun StockScreen(

    apiService: ApiService,

    onBackClick: () -> Unit,

    viewModel: ProductViewModel = viewModel() // On récupère le ViewModel Room

) {

// On observe la liste des produits directement depuis Room via le StateFlow du ViewModel

    val products by viewModel.products.collectAsState()

    var searchQuery by remember { mutableStateOf("") }



// Filtrer les produits de manière sécurisée contre les plantages (null safety)

    val filteredProducts = products.filter { product ->

        val nom = product.nom ?: ""

        val codeBarre = product.codeBarre ?: ""

        val emplacement = product.emplacement ?: ""



        nom.contains(searchQuery, ignoreCase = true) ||

                codeBarre.contains(searchQuery, ignoreCase = true) ||

                emplacement.contains(searchQuery, ignoreCase = true)

    }



    Scaffold(

        containerColor = Color(0xFFF8FAFC),

        topBar = {

            TopAppBar(

                title = { Text("Stock Local (Room)", fontWeight = FontWeight.ExtraBold) },

                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color(0xFFF8FAFC)),

                navigationIcon = {

                    IconButton(onClick = onBackClick) {

                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Retour")

                    }

                }

            )

        }

    ) { paddingValues ->

        Column(

            modifier = Modifier

                .fillMaxSize()

                .padding(paddingValues)

                .padding(horizontal = 16.dp)

        ) {

            Spacer(modifier = Modifier.height(8.dp))



// --- BARRE DE RECHERCHE ---

            OutlinedTextField(

                value = searchQuery,

                onValueChange = { searchQuery = it },

                placeholder = { Text("Rechercher un produit, code-barres...", color = Color(0xFF94A3B8)) },

                leadingIcon = {

                    Icon(Icons.Default.Search, contentDescription = "Recherche", tint = Color(0xFF0EA5E9))

                },

                trailingIcon = {

                    if (searchQuery.isNotEmpty()) {

                        IconButton(onClick = { searchQuery = "" }) {

                            Icon(Icons.Default.Clear, contentDescription = "Effacer", tint = Color.Gray)

                        }

                    }

                },

                modifier = Modifier.fillMaxWidth(),

                shape = RoundedCornerShape(16.dp),

                singleLine = true,

                colors = OutlinedTextFieldDefaults.colors(

                    focusedBorderColor = Color(0xFF0EA5E9),

                    unfocusedBorderColor = Color(0xFFE2E8F0),

                    focusedContainerColor = Color.White,

                    unfocusedContainerColor = Color.White

                )

            )



            Spacer(modifier = Modifier.height(16.dp))



// --- CONTENU PRINCIPAL ---

            Box(

                modifier = Modifier

                    .fillMaxSize()

                    .weight(1f)

            ) {

                if (filteredProducts.isEmpty()) {

                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {

                        Text(text = "Aucun produit trouvé", color = Color(0xFF64748B), fontWeight = FontWeight.Medium)

                    }

                } else {

                    LazyColumn(

                        modifier = Modifier.fillMaxSize(),

                        verticalArrangement = Arrangement.spacedBy(12.dp),

                        contentPadding = PaddingValues(bottom = 16.dp)

                    ) {

                        items(filteredProducts) { productEntity ->

                            ProductEntityItem(

                                product = productEntity,

                                onDelete = {

// Utilise la fonction de suppression du ViewModel (MySQL + Room)

                                    viewModel.deleteProduct(productEntity)

                                }

                            )

                        }

                    }

                }

            }

        }

    }

}



@Composable

fun ProductEntityItem(product: ProductEntity, onDelete: () -> Unit) {

    Card(

        modifier = Modifier.fillMaxWidth(),

        shape = RoundedCornerShape(20.dp),

        colors = CardDefaults.cardColors(containerColor = Color.White),

        elevation = CardDefaults.cardElevation(defaultElevation = 0.5.dp)

    ) {

        Column(modifier = Modifier.padding(20.dp)) {

            Row(

                modifier = Modifier.fillMaxWidth(),

                horizontalArrangement = Arrangement.SpaceBetween,

                verticalAlignment = Alignment.Top

            ) {

                Column(modifier = Modifier.weight(1f)) {

                    Text(text = product.nom, fontSize = 18.sp, fontWeight = FontWeight.ExtraBold, color = Color(0xFF1E293B))

                    Text(text = "Code-barres : ${product.codeBarre}", fontSize = 13.sp, color = Color(0xFF64748B))

                }



                Row(verticalAlignment = Alignment.CenterVertically) {

                    if (currentUserRole == "admin") {

                        IconButton(onClick = onDelete) {

                            Icon(

                                imageVector = Icons.Default.Delete,

                                contentDescription = "Supprimer",

                                tint = Color(0xFFB91C1C)

                            )

                        }

                        Spacer(modifier = Modifier.width(4.dp))

                    }



                    Box(

                        modifier = Modifier

                            .clip(RoundedCornerShape(8.dp))

                            .background(if (product.quantite > 50) Color(0xFFE0F2FE) else Color(0xFFFEE2E2))

                            .padding(horizontal = 10.dp, vertical = 6.dp)

                    ) {

                        Text(

                            text = "${product.quantite} en stock",

                            color = if (product.quantite > 50) Color(0xFF0EA5E9) else Color(0xFFB91C1C),

                            fontWeight = FontWeight.Bold,

                            fontSize = 12.sp

                        )

                    }

                }

            }



            Spacer(modifier = Modifier.height(16.dp))

            HorizontalDivider(color = Color(0xFFF8FAFC), thickness = 1.dp)

            Spacer(modifier = Modifier.height(12.dp))



            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {

                Text(text = "📍 ${product.emplacement.ifEmpty { "Inconnu" }}", fontSize = 12.sp, color = Color(0xFF64748B), fontWeight = FontWeight.Medium)

                Text(text = "Sync : ${if (product.isSynced) "Oui" else "Non"}", fontSize = 12.sp, color = Color(0xFF64748B), fontWeight = FontWeight.Medium)

            }

        }

    }

}


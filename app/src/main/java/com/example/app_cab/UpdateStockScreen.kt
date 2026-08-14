package com.example.app_cab



import android.widget.Toast

import androidx.compose.foundation.layout.*

import androidx.compose.foundation.shape.RoundedCornerShape

import androidx.compose.foundation.text.KeyboardOptions

import androidx.compose.material.icons.Icons

import androidx.compose.material.icons.filled.ArrowBack

import androidx.compose.material3.*

import androidx.compose.runtime.*

import androidx.compose.ui.Alignment

import androidx.compose.ui.Modifier

import androidx.compose.ui.platform.LocalContext

import androidx.compose.ui.text.input.KeyboardType

import androidx.compose.ui.unit.dp

import androidx.compose.ui.unit.sp

import kotlinx.coroutines.launch

import androidx.compose.material.icons.filled.Delete

import androidx.compose.ui.graphics.Color

import androidx.compose.ui.text.font.FontWeight

import androidx.navigation.NavController



@OptIn(ExperimentalMaterial3Api::class)

@Composable

fun UpdateStockScreen(

    navController: NavController,

    productId: Int,

    initialNom: String,

    initialQuantite: Int,

    apiService: ApiService,

    currentUserId: Int,

    currentUserRole: String,

    onSuccess: () -> Unit

) {

    var quantiteInput by remember { mutableStateOf(initialQuantite.toString()) }

    var isLoading by remember { mutableStateOf(false) }



    val context = LocalContext.current

    val scope = rememberCoroutineScope()



    Scaffold(

        topBar = {

            TopAppBar(

                title = { Text("Modifier le Stock") },

                navigationIcon = {

                    IconButton(onClick = { navController.popBackStack() }) {

                        Icon(imageVector = Icons.Default.ArrowBack, contentDescription = "Retour")

                    }

                }

            )

        }

    ) { paddingValues ->

        Column(

            modifier = Modifier

                .fillMaxSize()

                .padding(paddingValues)

                .padding(16.dp),

            verticalArrangement = Arrangement.spacedBy(16.dp),

            horizontalAlignment = Alignment.CenterHorizontally

        ) {

// Affichage des infos du produit sélectionné

            Card(

                modifier = Modifier.fillMaxWidth(),

                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)

            ) {

                Column(modifier = Modifier.padding(16.dp)) {

                    Text(text = "Médicament : $initialNom", fontSize = 18.sp, style = MaterialTheme.typography.titleMedium)

                    Spacer(modifier = Modifier.height(4.dp))

                    Text(text = "Quantité actuelle en BDD : $initialQuantite", fontSize = 14.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)

                }

            }



// Champ de saisie pour la nouvelle quantité

            OutlinedTextField(

                value = quantiteInput,

                onValueChange = { quantiteInput = it },

                label = { Text("Nouvelle Quantité") },

                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),

                modifier = Modifier.fillMaxWidth(),

                singleLine = true

            )



            Spacer(modifier = Modifier.weight(1f))



// Bouton de validation

            Button(

                onClick = {

                    val nouvelleQuantite = quantiteInput.toIntOrNull()

                    if (nouvelleQuantite == null || nouvelleQuantite < 0) {

                        Toast.makeText(context, "Veuillez saisir une quantité valide", Toast.LENGTH_SHORT).show()

                        return@Button

                    }



                    isLoading = true

                    scope.launch {

                        try {

                            val response = apiService.updateStock(

                                id = productId,

                                quantite = nouvelleQuantite,

                                userId = currentUserId

                            )



                            if (response.success) {

                                Toast.makeText(context, "Quantité mise à jour !", Toast.LENGTH_SHORT).show()

                                onSuccess()

                            } else {

                                Toast.makeText(context, "Erreur lors de la mise à jour du stock", Toast.LENGTH_LONG).show()

                            }

                        } catch (e: Exception) {

                            Toast.makeText(context, "Erreur réseau : ${e.localizedMessage}", Toast.LENGTH_LONG).show()

                        } finally {

                            isLoading = false

                        }

                    }

                },

                modifier = Modifier.fillMaxWidth().height(50.dp),

                enabled = !isLoading

            ) {

                if (isLoading) {

                    CircularProgressIndicator(color = MaterialTheme.colorScheme.onPrimary, modifier = Modifier.size(24.dp))

                } else {

                    Text("Enregistrer la modification", fontSize = 16.sp)

                }

            }



// Bouton de suppression affiché uniquement si l'utilisateur est admin

            if (currentUserRole == "admin") {

                Spacer(modifier = Modifier.height(8.dp))



                Button(

                    onClick = {

                        scope.launch {

                            try {

                                val response = apiService.deleteProduct(productId)

                                if (response.success) {

                                    Toast.makeText(context, "Article supprimé avec succès", Toast.LENGTH_SHORT).show()

                                    navController.popBackStack()

                                } else {

                                    Toast.makeText(context, "Erreur lors de la suppression", Toast.LENGTH_SHORT).show()

                                }

                            } catch (e: Exception) {

                                Toast.makeText(context, "Erreur réseau : ${e.localizedMessage}", Toast.LENGTH_LONG).show()

                            }

                        }

                    },

                    modifier = Modifier

                        .fillMaxWidth()

                        .height(50.dp),

                    shape = RoundedCornerShape(14.dp),

                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFEE2E2))

                ) {

                    Icon(

                        imageVector = Icons.Default.Delete,

                        contentDescription = "Supprimer",

                        tint = Color(0xFFB91C1C)

                    )

                    Spacer(modifier = Modifier.width(8.dp))

                    Text(

                        text = "Supprimer cet article",

                        color = Color(0xFFB91C1C),

                        fontSize = 15.sp,

                        fontWeight = FontWeight.Bold

                    )

                }

            }

        }

    }

}
package com.example.app_cab

import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp

import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddProductScreen(
    barcode: String,
    apiService: ApiService,
    onSuccess: () -> Unit,
    onBackClick: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    // États pour mémoriser les saisies de l'utilisateur
    var name by remember { mutableStateOf("") }
    var quantity by remember { mutableStateOf("") }
    var dosage by remember { mutableStateOf("") }
    var form by remember { mutableStateOf("") }
    var location by remember { mutableStateOf("") }

    var isLoading by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Ajouter un Médicament") },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Retour"
                        )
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
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Champ Code-barres (Désactivé car non modifiable)
            OutlinedTextField(
                value = barcode,
                onValueChange = {},
                label = { Text("Code-barres scanné") },
                enabled = false,
                modifier = Modifier.fillMaxWidth()
            )

            // Nom du médicament
            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text("Nom du médicament *") },
                modifier = Modifier.fillMaxWidth()
            )

            // Quantité initiale
            OutlinedTextField(
                value = quantity,
                onValueChange = { quantity = it },
                label = { Text("Quantité initiale *") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.fillMaxWidth()
            )

            // Dosage (ex: 500mg)
            OutlinedTextField(
                value = dosage,
                onValueChange = { dosage = it },
                label = { Text("Dosage (ex: 1g, 500mg)") },
                modifier = Modifier.fillMaxWidth()
            )

            // Forme (ex: Gélule, Sirop)
            OutlinedTextField(
                value = form,
                onValueChange = { form = it },
                label = { Text("Forme (ex: Comprimé, Gélule)") },
                modifier = Modifier.fillMaxWidth()
            )

            // Emplacement dans le stock
            OutlinedTextField(
                value = location,
                onValueChange = { location = it },
                label = { Text("Emplacement (ex: Étagère A1)") },
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Bouton de validation
            Button(
                onClick = {
                    if (name.isBlank() || quantity.isBlank()) {
                        Toast.makeText(context, "Veuillez remplir les champs obligatoires (*)", Toast.LENGTH_SHORT).show()
                        return@Button
                    }

                    val qtyInt = quantity.toIntOrNull()
                    if (qtyInt == null || qtyInt < 0) {
                        Toast.makeText(context, "Quantité invalide", Toast.LENGTH_SHORT).show()
                        return@Button
                    }

                    isLoading = true
                    scope.launch {
                        try {
                            val response = apiService.addProduct(
                                barcode = barcode,
                                name = name,
                                quantity = qtyInt,
                                dosage = dosage,
                                form = form,
                                location = location
                            )
                            isLoading = false
                            if (response.success) {
                                Toast.makeText(context, response.message, Toast.LENGTH_LONG).show()
                                onSuccess() // Retour ou rafraîchissement
                            } else {
                                Toast.makeText(context, response.message, Toast.LENGTH_LONG).show()
                            }
                        } catch (e: Exception) {
                            isLoading = false
                            Toast.makeText(context, "Erreur réseau : ${e.localizedMessage}", Toast.LENGTH_LONG).show()
                        }
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                enabled = !isLoading
            ) {
                if (isLoading) {
                    CircularProgressIndicator(color = MaterialTheme.colorScheme.onPrimary, modifier = Modifier.size(24.dp))
                } else {
                    Text("Enregistrer le produit")
                }
            }
        }
    }
}
package com.example.app_cab

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddProductScreen(
    barcode: String,
    viewModel: ProductViewModel,
    userId: Int,
    onSuccess: () -> Unit,
    onBackClick: () -> Unit
) {
    val context = LocalContext.current

    var name by remember { mutableStateOf("") }
    var quantity by remember { mutableStateOf("") }
    var dosage by remember { mutableStateOf("") }
    var form by remember { mutableStateOf("") }
    var location by remember { mutableStateOf("") }

    val bg = Color(0xFFF8FAFC)
    val primary = Color(0xFF0EA5E9)

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Nouveau produit", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Retour")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = bg)
            )
        },
        containerColor = bg
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {

            CustomField("Code-barres", barcode, {}, Icons.Default.QrCode, enabled = false, primaryColor = primary)
            CustomField("Nom du produit *", name, { name = it }, Icons.Default.Info, primaryColor = primary)
            CustomField("Quantité *", quantity, { quantity = it }, Icons.Default.ShoppingCart, keyboardType = KeyboardType.Number, primaryColor = primary)

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                CustomField("Dosage / Capacité", dosage, { dosage = it }, Icons.Default.Layers, modifier = Modifier.weight(1f), primaryColor = primary)
                CustomField("Type / Forme", form, { form = it }, Icons.Default.Category, modifier = Modifier.weight(1f), primaryColor = primary)
            }

            CustomField("Emplacement", location, { location = it }, Icons.Default.LocationOn, primaryColor = primary)

            Spacer(modifier = Modifier.height(16.dp))

            Button(
                onClick = {
                    if (name.isBlank() || quantity.isBlank()) {
                        Toast.makeText(context, "Champs obligatoires manquants", Toast.LENGTH_SHORT).show()
                        return@Button
                    }
                    val qtyInt = quantity.toIntOrNull() ?: 0

                    // Création de l'entité intégrant bien le dosage et la forme saisis
                    val newProduct = ProductEntity(
                        codeBarre = barcode,
                        nom = name,
                        quantite = qtyInt,
                        dosage = dosage,
                        form = form,
                        emplacement = location,
                        isSynced = false
                    )

                    // Enregistrement via le ViewModel (Offline-First) avec le produit et l'ID utilisateur
                    viewModel.insertNewProduct(newProduct, userId)

                    Toast.makeText(context, "Produit enregistré avec succès !", Toast.LENGTH_SHORT).show()
                    onSuccess()
                },
                modifier = Modifier.fillMaxWidth().height(52.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = primary)
            ) {
                Text("Enregistrer le produit", fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
fun CustomField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    icon: ImageVector,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    keyboardType: KeyboardType = KeyboardType.Text,
    primaryColor: Color
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        leadingIcon = { Icon(icon, contentDescription = null, tint = primaryColor) },
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        enabled = enabled,
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = primaryColor,
            unfocusedContainerColor = Color.White
        )
    )
}
package com.example.app_cab

import android.widget.Toast
import androidx.camera.core.*
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import kotlinx.coroutines.launch

@Composable
fun ScanScreen(
    viewModel: ProductViewModel,
    currentUserId: Int, // <--- Ajouté ici pour récupérer le bon ID utilisateur
    onProductFound: (ProductEntity) -> Unit,
    onNewProduct: (String) -> Unit,
    onBackClick: () -> Unit
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val scope = rememberCoroutineScope()
    var isLoading by remember { mutableStateOf(false) }

    // Instance Retrofit dédiée et isolée pour l'historique (sans toucher au ViewModel)
    val apiService = remember { ApiService.create() }

    Box(modifier = Modifier.fillMaxSize()) {
        // Aperçu de la caméra (Rétabli pour éviter l'écran blanc)
        AndroidView(
            modifier = Modifier.fillMaxSize(),
            factory = { ctx ->
                val previewView = PreviewView(ctx)
                val cameraProviderFuture = ProcessCameraProvider.getInstance(ctx)
                cameraProviderFuture.addListener({
                    val cameraProvider = cameraProviderFuture.get()
                    val preview = Preview.Builder().build().also { it.setSurfaceProvider(previewView.surfaceProvider) }
                    try {
                        cameraProvider.unbindAll()
                        cameraProvider.bindToLifecycle(lifecycleOwner, CameraSelector.DEFAULT_BACK_CAMERA, preview)
                    } catch (e: Exception) { e.printStackTrace() }
                }, ContextCompat.getMainExecutor(ctx))
                previewView
            }
        )

        // Cadre de visée
        Canvas(modifier = Modifier.fillMaxSize()) {
            val rectSize = 300.dp.toPx()
            val canvasWidth = size.width
            val canvasHeight = size.height
            drawRect(
                color = Color.White.copy(alpha = 0.5f),
                topLeft = androidx.compose.ui.geometry.Offset((canvasWidth - rectSize) / 2, (canvasHeight - rectSize) / 2),
                size = androidx.compose.ui.geometry.Size(rectSize, rectSize),
                style = Stroke(width = 4.dp.toPx())
            )
        }

        // Bouton Retour
        IconButton(
            onClick = onBackClick,
            modifier = Modifier.padding(16.dp).align(Alignment.TopStart).statusBarsPadding()
        ) {
            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Retour", tint = Color.White)
        }

        // Bouton Scan / Test (Recherche locale Room + Notification Historique Serveur)
        FloatingActionButton(
            onClick = {
                val testBarcode = "1245346578769" // <--- Ton vrai code-barres de test en dur
                isLoading = true

                scope.launch {
                    // 1. Appel dynamique à l'API avec le VRAI id de l'utilisateur connecté
                    try {
                        apiService.checkBarcode(barcode = testBarcode, userId = currentUserId)
                    } catch (e: Exception) {
                        // En cas de panne réseau, on ignore l'erreur pour ne pas bloquer le scan local
                        e.printStackTrace()
                    }

                    // 2. Recherche locale Room habituelle (pour garder ton comportement offline-first intact)
                    viewModel.searchProductForScan(testBarcode) { product ->
                        isLoading = false
                        if (product != null) {
                            // Le produit existe dans Room -> on peut le modifier (quantité, etc.)
                            onProductFound(product)
                        } else {
                            // Le produit n'existe pas -> on l'ajoute comme nouveau médicament
                            onNewProduct(testBarcode)
                        }
                    }
                }
            },
            modifier = Modifier.align(Alignment.BottomEnd).padding(24.dp),
            containerColor = Color(0xFF0EA5E9),
            contentColor = Color.White
        ) {
            if (isLoading) {
                CircularProgressIndicator(color = Color.White, modifier = Modifier.size(24.dp))
            } else {
                Text("Scan / Test", modifier = Modifier.padding(8.dp))
            }
        }
    }
}
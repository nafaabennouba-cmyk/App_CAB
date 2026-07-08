package com.example.app_cab

import android.annotation.SuppressLint
import android.util.Log
import androidx.camera.core.*
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import com.google.mlkit.vision.barcode.BarcodeScanning
import com.google.mlkit.vision.common.InputImage
import kotlinx.coroutines.launch
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack

@Composable
fun ScanScreen(
    apiService: ApiService,
    onProductFound: (Product) -> Unit,
    onNewProduct: (String) -> Unit,
    onBackClick: () -> Unit
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val scope = rememberCoroutineScope()
    var isScanningEnabled by remember { mutableStateOf(true) }

    Box(modifier = Modifier.fillMaxSize()) {
        // Aperçu de la Caméra en arrière-plan
        AndroidView(
            factory = { ctx ->
                val previewView = PreviewView(ctx)
                val cameraProviderFuture = ProcessCameraProvider.getInstance(ctx)

                cameraProviderFuture.addListener({
                    val cameraProvider = cameraProviderFuture.get()

                    // Configurer l'affichage de la caméra
                    val preview = Preview.Builder().build().also {
                        it.setSurfaceProvider(previewView.surfaceProvider)
                    }

                    // Configurer l'analyse d'image (ML Kit)
                    val imageAnalyzer = ImageAnalysis.Builder()
                        .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                        .build()
                        .also { analysis ->
                            analysis.setAnalyzer(ContextCompat.getMainExecutor(ctx)) { imageProxy ->
                                if (isScanningEnabled) {
                                    processImageProxy(imageProxy) { barcode ->
                                        // Dès qu'un code-barres est détecté
                                        isScanningEnabled = false // On stoppe le scan pour éviter les boucles

                                        scope.launch {
                                            try {
                                                val response = apiService.checkBarcode(barcode)
                                                if (response.success) {
                                                    if (response.exists && response.product != null) {
                                                        // SCÉNARIO A : Le produit existe déjà -> Direction Mise à jour
                                                        onProductFound(response.product)
                                                    } else {
                                                        // SCÉNARIO B : Nouveau produit -> Direction Formulaire d'ajout
                                                        onNewProduct(barcode)
                                                    }
                                                }
                                            } catch (e: Exception) {
                                                Log.e("ScanScreen", "Erreur API", e)
                                                isScanningEnabled = true // Réactiver le scan en cas d'échec réseau
                                            }
                                        }
                                    }
                                } else {
                                    imageProxy.close()
                                }
                            }
                        }

                    val cameraSelector = CameraSelector.DEFAULT_BACK_CAMERA

                    try {
                        cameraProvider.unbindAll()
                        cameraProvider.bindToLifecycle(
                            lifecycleOwner, cameraSelector, preview, imageAnalyzer
                        )
                    } catch (exc: Exception) {
                        Log.e("ScanScreen", "Erreur d'initialisation caméra", exc)
                    }
                }, ContextCompat.getMainExecutor(ctx))

                previewView
            },
            modifier = Modifier.fillMaxSize()
        )
        IconButton(
            onClick = { onBackClick() },
            modifier = Modifier
                .statusBarsPadding() // Évite de se cacher sous la barre de batterie/notifications
                .padding(start = 16.dp, top = 16.dp)
                .align(Alignment.TopStart)
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = "Retour",
                tint = androidx.compose.ui.graphics.Color.White // Couleur blanche pour ressortir sur la caméra
            )
        }

        Button(
            onClick = {
                // On simule la détection du Doliprane (code de l'image 1)
                val fakeBarcode = "3400934924712"

                // On stoppe le scan (virtuel)
                isScanningEnabled = false

                // On lance l'appel API (virtuel)
                scope.launch {
                    try {
                        val response = apiService.checkBarcode(fakeBarcode)
                        if (response.success) {
                            if (response.exists && response.product != null) {
                                // Trouvé ! -> Direction Mise à jour
                                onProductFound(response.product)
                            } else {
                                // Nouveau ! -> Direction Formulaire
                                onNewProduct(fakeBarcode)
                            }
                        }
                    } catch (e: Exception) {
                        // Erreur réseau (virtuelle)
                        isScanningEnabled = true
                    }
                }
            },
            modifier = Modifier
                .align(Alignment.Center) // Au milieu de l'écran noir
                .padding(16.dp)
        ) {
            Text("SIMULER SCAN")
        }

        // Superposition (UI textuelle par-dessus la caméra)
        Text(
            text = "Alignez le code-barres dans le cadre",
            style = MaterialTheme.typography.bodyLarge,
            color = androidx.compose.ui.graphics.Color.White,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 48.dp)
        )
    }
}

// Fonction d'analyse d'image avec ML Kit
@SuppressLint("UnsafeOptInUsageError")
private fun processImageProxy(
    imageProxy: ImageProxy,
    onBarcodeDetected: (String) -> Unit
) {
    val mediaImage = imageProxy.image
    if (mediaImage != null) {
        val image = InputImage.fromMediaImage(mediaImage, imageProxy.imageInfo.rotationDegrees)
        val scanner = BarcodeScanning.getClient()

        scanner.process(image)
            .addOnSuccessListener { barcodes ->
                for (barcode in barcodes) {
                    val rawValue = barcode.rawValue
                    if (rawValue != null) {
                        onBarcodeDetected(rawValue)
                        break
                    }
                }
            }
            .addOnCompleteListener {
                imageProxy.close()
            }
    } else {
        imageProxy.close()
    }
}
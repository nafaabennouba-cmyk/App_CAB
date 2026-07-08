package com.example.app_cab

import android.view.ViewGroup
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
import androidx.compose.foundation.shape.RoundedCornerShape

@Composable
fun ScanScreen(
    apiService: ApiService,
    onProductFound: (Product) -> Unit,
    onNewProduct: (String) -> Unit,
    onBackClick: () -> Unit
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    Box(modifier = Modifier.fillMaxSize()) {
        // 1. LA CAMÉRA (Le moteur)
        AndroidView(
            modifier = Modifier.fillMaxSize(),
            factory = { ctx ->
                val previewView = PreviewView(ctx).apply {
                    layoutParams = ViewGroup.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.MATCH_PARENT
                    )
                }

                val cameraProviderFuture = ProcessCameraProvider.getInstance(ctx)
                cameraProviderFuture.addListener({
                    val cameraProvider = cameraProviderFuture.get()
                    val preview = Preview.Builder().build().also {
                        it.setSurfaceProvider(previewView.surfaceProvider)
                    }
                    val cameraSelector = CameraSelector.DEFAULT_BACK_CAMERA

                    try {
                        cameraProvider.unbindAll()
                        cameraProvider.bindToLifecycle(lifecycleOwner, cameraSelector, preview)
                    } catch (e: Exception) {
                        e.printStackTrace()
                    }
                }, ContextCompat.getMainExecutor(ctx))

                previewView
            }
        )


        // 2. CADRE DE VISÉE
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

        // 3. UI (Retour et Instruction)
        IconButton(
            onClick = onBackClick,
            modifier = Modifier.padding(16.dp).align(Alignment.TopStart).statusBarsPadding()
        ) {
            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Retour", tint = Color.White)
        }
        FloatingActionButton(
            onClick = {
                val fakeBarcode = "3400934924712"
                onNewProduct(fakeBarcode)
            },
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(24.dp),
            containerColor = Color(0xFF0EA5E9), // Bleu Medical
            contentColor = Color.White
        ) {
            Text("Test", modifier = Modifier.padding(8.dp))
        }

        Surface(
            modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 64.dp),
            color = Color.Black.copy(alpha = 0.6f),
            shape = RoundedCornerShape(24.dp)
        ) {
            Text(
                text = "Alignez le code-barres dans le cadre",
                color = Color.White,
                modifier = Modifier.padding(horizontal = 24.dp, vertical = 12.dp)
            )
        }
    }
}
package com.example.barkod

import android.Manifest
import android.content.Context
import android.content.Intent
import android.graphics.Rect
import android.net.Uri
import android.provider.MediaStore
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.ActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.CameraControl
import androidx.camera.core.CameraSelector
import androidx.camera.core.ExperimentalGetImage
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.FlashlightOff
import androidx.compose.material.icons.filled.FlashlightOn
import androidx.compose.material.icons.filled.Image
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.LifecycleOwner
import androidx.navigation.NavController
import com.example.barkod.BarcodeAnalyzer
import com.example.barkod.ProductDB
import com.example.barkod.processGalleryImage
import com.google.accompanist.permissions.ExperimentalPermissionsApi
import com.google.accompanist.permissions.isGranted
import com.google.accompanist.permissions.rememberPermissionState
import com.google.mlkit.vision.common.InputImage
import kotlinx.coroutines.launch
import java.util.concurrent.Executors

@OptIn(ExperimentalGetImage::class, ExperimentalPermissionsApi::class)
@Composable
fun BarcodeScannerScreen(navController: NavController) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    var scannedCode by remember { mutableStateOf<String?>(null) }
    var isTorchOn by remember { mutableStateOf(false) }
    var barcodeBox by remember { mutableStateOf<Rect?>(null) }

    val cameraProviderFuture = remember { ProcessCameraProvider.getInstance(context) }


    val cameraPermissionState = rememberPermissionState(Manifest.permission.CAMERA)

    val galleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result: ActivityResult ->
        result.data?.data?.let { uri ->
            processGalleryImage(context, uri) { code ->
                scannedCode = code
            }
        }
    }

    val executor = remember { Executors.newSingleThreadExecutor() }
    val preview = remember { Preview.Builder().build() }

    var previewView: PreviewView? by remember { mutableStateOf(null) }

    var cameraControl by remember { mutableStateOf<CameraControl?>(null) }

    val imageAnalysis = remember {
        ImageAnalysis.Builder()
            .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
            .build()
    }

    LaunchedEffect(cameraPermissionState.status.isGranted) {
        if (cameraPermissionState.status.isGranted) {
            val cameraProvider = cameraProviderFuture.get()
            val cameraSelector = CameraSelector.DEFAULT_BACK_CAMERA

            try {
                cameraProvider.unbindAll()
                val boundCamera = cameraProvider.bindToLifecycle(
                    lifecycleOwner, cameraSelector, preview, imageAnalysis
                )
                cameraControl = boundCamera.cameraControl

                imageAnalysis.setAnalyzer(executor, BarcodeAnalyzer { code, rect ->
                    if (scannedCode == null) {
                        scannedCode = code
                        barcodeBox = rect
                    }
                })
            } catch (_: Exception) { }
        }
    }

    LaunchedEffect(scannedCode) {
        scannedCode?.let { code ->
            val ingredients = ProductDB.get(code)
            if (ingredients != null) {
                navController.navigate("ingredients_display/$code") {
                    popUpTo(navController.graph.startDestinationId) { inclusive = true }
                }
            } else {
                navController.navigate("ingredients_capture/$code") {
                    popUpTo(navController.graph.startDestinationId) { inclusive = true }
                }
            }
            scannedCode = null
        }
    }


    LaunchedEffect(isTorchOn) {
        cameraControl?.enableTorch(isTorchOn)
    }

    if (!cameraPermissionState.status.isGranted) {
        LaunchedEffect(Unit) { cameraPermissionState.launchPermissionRequest() }
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("Kamera izni gerekli", color = Color.Gray)
        }
        return
    }

    Box(modifier = Modifier.fillMaxSize()) {
        AndroidView(
            factory = { ctx ->
                PreviewView(ctx).also { pv ->
                    preview.setSurfaceProvider(pv.surfaceProvider)
                    previewView = pv
                }
            },
            modifier = Modifier.fillMaxSize()
        )

        barcodeBox?.let { rect ->
            previewView?.let { pv ->
                val scaleX = pv.width / rect.width().toFloat()
                val scaleY = pv.height / rect.height().toFloat()

                val left = rect.left * scaleX
                val top = rect.top * scaleY
                val width = rect.width() * scaleX
                val height = rect.height() * scaleY

                Box(
                    modifier = Modifier
                        .offset((left).dp, (top).dp)
                        .size((width).dp, (height).dp)
                        .border(3.dp, Color(0xFF2ECC71), RoundedCornerShape(8.dp))
                )
            }
        }

        Column(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = 80.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "Barkod Tarayın",
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF2ECC71),
                textAlign = TextAlign.Center
            )
        }

        Row(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 40.dp)
                .fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            IconButton(
                onClick = {
                    val intent = Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI)
                    galleryLauncher.launch(intent)
                },
                modifier = Modifier
                    .size(60.dp)
                    .shadow(4.dp, RoundedCornerShape(30.dp))
                    .background(Color(0xFF2ECC71), CircleShape)
            ) {
                Icon(
                    imageVector = Icons.Default.Image,
                    contentDescription = "Galeriden Seç",
                    tint = Color.White,
                    modifier = Modifier.size(24.dp)
                )
            }

            IconButton(
                onClick = { isTorchOn = !isTorchOn },
                modifier = Modifier
                    .size(60.dp)
                    .shadow(4.dp, RoundedCornerShape(30.dp))
                    .background(Color(0xFF2ECC71), CircleShape)
            ) {
                Icon(
                    imageVector = if (isTorchOn) Icons.Default.FlashlightOn else Icons.Default.FlashlightOff,
                    contentDescription = "Işık",
                    tint = Color.White,
                    modifier = Modifier.size(24.dp)
                )
            }
        }
    }
}
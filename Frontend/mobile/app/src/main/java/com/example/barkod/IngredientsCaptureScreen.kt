package com.example.barkod

import android.Manifest
import android.content.ContentValues
import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.ImageFormat
import android.graphics.Matrix
import android.graphics.Rect
import android.graphics.YuvImage
import android.media.Image
import android.net.Uri
import android.os.Environment
import android.provider.MediaStore
import android.util.Log
import android.util.Size
import android.widget.Toast
import androidx.camera.core.CameraControl
import androidx.camera.core.CameraSelector
import androidx.camera.core.ExperimentalGetImage
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.camera.core.ImageProxy
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectDragGestures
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
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.PointerInputChange
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.LifecycleOwner
import androidx.navigation.NavController
import com.google.accompanist.permissions.ExperimentalPermissionsApi
import com.google.accompanist.permissions.isGranted
import com.google.accompanist.permissions.rememberPermissionState
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.latin.TextRecognizerOptions
import java.io.ByteArrayOutputStream
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.concurrent.Executors
import java.util.regex.Pattern
import kotlin.math.absoluteValue
import kotlin.math.roundToInt

@OptIn(ExperimentalGetImage::class, ExperimentalPermissionsApi::class)
@Composable
fun IngredientsCaptureScreen(barcode: String, navController: NavController) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val density = LocalDensity.current
    val configuration = LocalConfiguration.current

    var isTorchOn by remember { mutableStateOf(false) }
    val cameraProviderFuture = remember { ProcessCameraProvider.getInstance(context) }

    // Kamera izni
    val cameraPermissionState = rememberPermissionState(Manifest.permission.CAMERA)

    val executor = remember { Executors.newSingleThreadExecutor() }
    val preview = remember { Preview.Builder().build() }
    val imageCapture = remember {
        ImageCapture.Builder()
            .setCaptureMode(ImageCapture.CAPTURE_MODE_MAXIMIZE_QUALITY)
            .build()
    }

    var previewView: PreviewView? by remember { mutableStateOf(null) }
    var cameraControl by remember { mutableStateOf<CameraControl?>(null) }
    var previewSize by remember { mutableStateOf(Size(0, 0)) }


    var frameWidth by remember { mutableStateOf(280.dp) }
    var frameHeight by remember { mutableStateOf(350.dp) }
    var frameOffsetX by remember { mutableStateOf(((configuration.screenWidthDp - 280) / 2).dp) }
    var frameOffsetY by remember { mutableStateOf((configuration.screenHeightDp * 0.25).dp) }

    val textRecognizer = remember { TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS) }

    LaunchedEffect(cameraPermissionState.status.isGranted) {
        if (cameraPermissionState.status.isGranted) {
            val cameraProvider = cameraProviderFuture.get()
            val cameraSelector = CameraSelector.DEFAULT_BACK_CAMERA

            try {
                cameraProvider.unbindAll()
                val boundCamera = cameraProvider.bindToLifecycle(
                    lifecycleOwner, cameraSelector, preview, imageCapture
                )
                cameraControl = boundCamera.cameraControl
            } catch (_: Exception) { }
        }
    }

    LaunchedEffect(isTorchOn) {
        cameraControl?.enableTorch(isTorchOn)
    }

    fun ImageProxy.toRotatedBitmap(rotationDegrees: Int): Bitmap? {
        return when (format) {
            ImageFormat.YUV_420_888, ImageFormat.NV21 -> {
                // YUV conversion
                val yBuffer = planes[0].buffer
                val uBuffer = planes[1].buffer
                val vBuffer = planes[2].buffer

                yBuffer.rewind()
                uBuffer.rewind()
                vBuffer.rewind()

                val ySize = yBuffer.remaining()
                val uSize = uBuffer.remaining()
                val vSize = vBuffer.remaining()

                val nv21 = ByteArray(ySize + uSize + vSize)

                yBuffer.get(nv21, 0, ySize)
                vBuffer.get(nv21, ySize, vSize)
                uBuffer.get(nv21, ySize + vSize, uSize)

                val yuvImage = YuvImage(nv21, ImageFormat.NV21, this.width, this.height, null)
                val out = ByteArrayOutputStream()
                val yuvRect = Rect(0, 0, this.width, this.height)
                yuvImage.compressToJpeg(yuvRect, 100, out)
                val imageBytes = out.toByteArray()
                out.close()
                var bitmap = BitmapFactory.decodeByteArray(imageBytes, 0, imageBytes.size)

                bitmap?.let {
                    val matrix = Matrix()
                    matrix.postRotate(rotationDegrees.toFloat())
                    bitmap = Bitmap.createBitmap(it, 0, 0, it.width, it.height, matrix, true)
                }
                bitmap
            }
            ImageFormat.JPEG -> {
                val buffer = planes[0].buffer
                buffer.rewind()
                val byteArray = ByteArray(buffer.remaining())
                buffer.get(byteArray)
                var bitmap = BitmapFactory.decodeByteArray(byteArray, 0, byteArray.size)

                bitmap?.let {
                    val matrix = Matrix()
                    matrix.postRotate(rotationDegrees.toFloat())
                    bitmap = Bitmap.createBitmap(it, 0, 0, it.width, it.height, matrix, true)
                }
                bitmap
            }
            ImageFormat.RGB_565 -> {
                val buffer = planes[0].buffer
                buffer.rewind()
                val byteArray = ByteArray(buffer.remaining())
                buffer.get(byteArray)
                val shortArray = ByteBuffer.wrap(byteArray).order(ByteOrder.LITTLE_ENDIAN).asShortBuffer()
                val pixels = IntArray(shortArray.remaining())
                for (i in pixels.indices) {
                    val rgb565 = shortArray[i].toInt() and 0xFFFF
                    val r = ((rgb565 shr 11) and 0x1F) * 255 / 31
                    val g = ((rgb565 shr 5) and 0x3F) * 255 / 63
                    val b = (rgb565 and 0x1F) * 255 / 31
                    pixels[i] = (0xFF shl 24) or (r shl 16) or (g shl 8) or b
                }
                var bitmap = Bitmap.createBitmap(this.width, this.height, Bitmap.Config.ARGB_8888)
                bitmap.setPixels(pixels, 0, this.width, 0, 0, this.width, this.height)

                val matrix = Matrix()
                matrix.postRotate(rotationDegrees.toFloat())
                bitmap = Bitmap.createBitmap(bitmap, 0, 0, bitmap.width, bitmap.height, matrix, true)
                bitmap
            }
            else -> {
                Log.w("BitmapConversion", "Desteklenmeyen format: $format")
                null
            }
        }
    }

    fun cropBitmapToFrame(bitmap: Bitmap, frameLeftDp: Float, frameTopDp: Float, frameWidthDp: Float, frameHeightDp: Float): Bitmap? {
        val frameLeftPx = with(density) { frameLeftDp.dp.roundToPx().toInt() }
        val frameTopPx = with(density) { frameTopDp.dp.roundToPx().toInt() }
        val frameWidthPx = with(density) { frameWidthDp.dp.roundToPx().toInt() }
        val frameHeightPx = with(density) { frameHeightDp.dp.roundToPx().toInt() }

        val previewWidth = previewSize.width.takeIf { it > 0 } ?: bitmap.width
        val previewHeight = previewSize.height.takeIf { it > 0 } ?: bitmap.height
        val scaleX = bitmap.width.toFloat() / previewWidth
        val scaleY = bitmap.height.toFloat() / previewHeight

        val left = (frameLeftPx * scaleX).toInt().coerceAtLeast(0)
        val top = (frameTopPx * scaleY).toInt().coerceAtLeast(0)
        val width = (frameWidthPx * scaleX).toInt().coerceAtMost(bitmap.width - left)
        val height = (frameHeightPx * scaleY).toInt().coerceAtMost(bitmap.height - top)

        return if (left >= 0 && top >= 0 && width > 0 && height > 0) {
            Bitmap.createBitmap(bitmap, left, top, width, height)
        } else null
    }

    fun parseIngredientsText(fullText: String): String {
        val lines = fullText.lines().filter { it.isNotBlank() }
        val pattern = Pattern.compile("([A-Z][a-zçğıöşü]+)\\s+(\\d+[,.]?\\d*)\\s*(g|mg|kcal|kJ|%)?", Pattern.CASE_INSENSITIVE)
        val parsed = mutableMapOf<String, String>()

        lines.forEach { line ->
            val matcher = pattern.matcher(line.trim())
            if (matcher.find()) {
                val nutrient = matcher.group(1)?.trim()?.capitalize() ?: ""
                val value = matcher.group(2)?.trim()?.replace(",", ".") ?: ""
                val unit = matcher.group(3)?.trim() ?: ""
                if (nutrient.isNotEmpty() && value.isNotEmpty()) {
                    val fullValue = "$value $unit".trim()
                    parsed[nutrient] = fullValue
                }
            } else {
                val words = line.split("\\s+".toRegex())
                if (words.size >= 2) {
                    val potentialNutrient = words[0].trim().capitalize()
                    val potentialValue = words.drop(1).joinToString(" ").trim()
                    if (potentialNutrient.matches(Regex("[A-Z][a-zçğıöşü]+")) && potentialValue.matches(Regex("(\\d+[,.]?\\d*)\\s*(g|mg|kcal|kJ|%)?"))) {
                        parsed[potentialNutrient] = potentialValue
                    }
                }
            }
        }

        return if (parsed.isNotEmpty()) {
            parsed.entries.joinToString("\n") { "${it.key}: ${it.value}" }
        } else {
            fullText.trim()
        }
    }

    fun saveBitmapToGallery(bitmap: Bitmap, context: Context, fileName: String) {
        val values = ContentValues().apply {
            put(MediaStore.Images.Media.DISPLAY_NAME, fileName)
            put(MediaStore.Images.Media.MIME_TYPE, "image/jpeg")
            put(MediaStore.Images.Media.RELATIVE_PATH, Environment.DIRECTORY_PICTURES + "/BarkodApp")
            put(MediaStore.Images.Media.IS_PENDING, 1)
        }
        val uri: Uri? = context.contentResolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values)
        uri?.let {
            context.contentResolver.openOutputStream(it)?.use { outputStream ->
                bitmap.compress(Bitmap.CompressFormat.JPEG, 100, outputStream)
            }
            values.clear()
            values.put(MediaStore.Images.Media.IS_PENDING, 0)
            context.contentResolver.update(it, values, null, null)
            Toast.makeText(context, "Görüntü galeriye kaydedildi: $fileName", Toast.LENGTH_SHORT).show()
        } ?: run {
            Toast.makeText(context, "Galeriye kaydetme hatası", Toast.LENGTH_SHORT).show()
        }
    }

    fun captureImage() {
        imageCapture.takePicture(
            ContextCompat.getMainExecutor(context),
            object : ImageCapture.OnImageCapturedCallback() {
                override fun onError(exception: ImageCaptureException) {
                    Log.e("Capture", "Fotoğraf hatası: ${exception.message}")
                    Toast.makeText(context, "Fotoğraf çekilemedi", Toast.LENGTH_SHORT).show()
                }

                @androidx.annotation.OptIn(ExperimentalGetImage::class)
                override fun onCaptureSuccess(image: ImageProxy) {
                    val rotatedBitmap = image.toRotatedBitmap(90)
                    rotatedBitmap?.let { fullBitmap ->
                        val frameLeftDp = frameOffsetX.value
                        val frameTopDp = frameOffsetY.value
                        val frameWidthDp = frameWidth.value
                        val frameHeightDp = frameHeight.value

                        val croppedBitmap = cropBitmapToFrame(fullBitmap, frameLeftDp, frameTopDp, frameWidthDp, frameHeightDp)
                        val targetBitmap = croppedBitmap ?: fullBitmap

                        val inputImage = InputImage.fromBitmap(targetBitmap, 0)
                        textRecognizer.process(inputImage)
                            .addOnSuccessListener { visionText ->
                                val rawText = visionText.text
                                val parsedIngredients = parseIngredientsText(rawText)
                                if (parsedIngredients.isNotEmpty()) {
                                    ProductDB.put(barcode, parsedIngredients)
                                    navController.navigate("ingredients_display/$barcode") {
                                        popUpTo(navController.graph.startDestinationId) { inclusive = true }
                                    }
                                } else {
                                    Toast.makeText(context, "Metin algılanamadı, tekrar deneyin", Toast.LENGTH_SHORT).show()
                                }
                            }
                            .addOnFailureListener { e ->
                                Log.e("OCR", "OCR hatası: ${e.message}")
                                Toast.makeText(context, "OCR hatası oluştu", Toast.LENGTH_SHORT).show()
                            }

                        val timeStamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(Date())
                        val prefix = if (croppedBitmap != null) "Cropped" else "Full"
                        val fileName = "Barkod_${barcode}_${prefix}_Ingredients_${timeStamp}.jpg"
                        saveBitmapToGallery(targetBitmap, context, fileName)
                    } ?: run {
                        Log.e("BitmapConversion", "Rotated bitmap oluşturulamadı, format: ${image.format}")
                        Toast.makeText(context, "Bitmap oluşturulamadı", Toast.LENGTH_SHORT).show()
                    }

                    image.close()
                }
            }
        )
    }

    if (!cameraPermissionState.status.isGranted) {
        LaunchedEffect(Unit) { cameraPermissionState.launchPermissionRequest() }
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("Kamera izni gerekli", color = Color.Gray)
        }
        return
    }

    val screenWidthDp = configuration.screenWidthDp.dp
    val screenHeightDp = configuration.screenHeightDp.dp

    Box(modifier = Modifier.fillMaxSize()) {
        AndroidView(
            factory = { ctx ->
                PreviewView(ctx).also { pv ->
                    preview.setSurfaceProvider(pv.surfaceProvider)
                    previewView = pv
                    pv.post {
                        previewSize = Size(pv.width, pv.height)
                    }
                }
            },
            modifier = Modifier.fillMaxSize()
        )

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.7f))
        ) {
            Box(
                modifier = Modifier
                    .offset(x = frameOffsetX, y = frameOffsetY)
                    .size(frameWidth, frameHeight)
                    .border(
                        BorderStroke(3.dp, Color.White),
                        RoundedCornerShape(12.dp)
                    )
                    .pointerInput(Unit) {
                        detectDragGestures { change, dragAmount ->
                            val frameLeft = 0.dp
                            val frameTop = 0.dp
                            val frameRight = frameWidth
                            val frameBottom = frameHeight

                            val localOffset = change.position - Offset(frameLeft.value.dp.toPx(), frameTop.value.dp.toPx())
                            val dragPxX = dragAmount.x
                            val dragPxY = dragAmount.y

                            val sensitivity = with(density) { 20.dp.toPx() }

                            if (localOffset.x.absoluteValue < sensitivity) {
                                frameOffsetX = (frameOffsetX.value + dragPxX / density.density).dp
                                frameWidth = (frameWidth.value - dragPxX / density.density).dp.coerceAtLeast(50.dp)
                            }
                            else if ((localOffset.x - frameWidth.value.dp.toPx()).absoluteValue < sensitivity) {
                                frameWidth = (frameWidth.value + dragPxX / density.density).dp.coerceAtMost(screenWidthDp)
                            }
                            else if (localOffset.y.absoluteValue < sensitivity) {
                                frameOffsetY = (frameOffsetY.value + dragPxY / density.density).dp
                                frameHeight = (frameHeight.value - dragPxY / density.density).dp.coerceAtLeast(50.dp)
                            }
                            else if ((localOffset.y - frameHeight.value.dp.toPx()).absoluteValue < sensitivity) {
                                frameHeight = (frameHeight.value + dragPxY / density.density).dp.coerceAtMost(screenHeightDp)
                            }
                            else {
                                frameOffsetX = (frameOffsetX.value + dragPxX / density.density).dp
                                frameOffsetY = (frameOffsetY.value + dragPxY / density.density).dp
                            }
                        }
                    }
            )
        }

        Column(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = 60.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "İçindekiler Bölümünü",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White,
                textAlign = TextAlign.Center
            )
            Text(
                text = "Çerçeve Kenarlarını Sürükleyerek Ayarlayın",
                fontSize = 16.sp,
                color = Color.White,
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

            Button(
                onClick = { captureImage() },
                modifier = Modifier
                    .fillMaxWidth(0.6f)
                    .padding(horizontal = 16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2ECC71))
            ) {
                Text("Görüntüyü Çek", color = Color.White, fontSize = 16.sp)
            }
        }
    }
}
package com.leksin.app.ui.screens.child.game

import android.Manifest
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.view.Surface
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.foundation.Image
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.exifinterface.media.ExifInterface
import com.leksin.app.R
import com.leksin.app.ui.components.BackArrowIcon
import com.leksin.app.ui.components.LeksinPillButton
import com.leksin.app.ui.screens.child.LetterRecognizer
import com.leksin.app.ui.screens.child.MlKitLetterRecognizer
import com.leksin.app.ui.theme.LeksinPrimary
import com.leksin.app.ui.theme.Spacing
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

@Composable
fun ScanLetterScreen(
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier,
    recognizer: LetterRecognizer = remember {
        MlKitLetterRecognizer()
    },
    expectedLetter: Char? = null,
    instruction: String? = null,
    onCorrect: () -> Unit = {}
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val coroutineScope = rememberCoroutineScope()

    var hasCameraPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.CAMERA
            ) == PackageManager.PERMISSION_GRANTED
        )
    }

    var permissionDenied by remember {
        mutableStateOf(false)
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasCameraPermission = granted
        permissionDenied = !granted
    }

    LaunchedEffect(Unit) {
        if (!hasCameraPermission) {
            permissionLauncher.launch(Manifest.permission.CAMERA)
        }
    }

    var previewView by remember {
        mutableStateOf<PreviewView?>(null)
    }

    var imageCapture by remember {
        mutableStateOf<ImageCapture?>(null)
    }

    var cameraError by remember {
        mutableStateOf<String?>(null)
    }

    var isProcessing by remember {
        mutableStateOf(false)
    }

    var detectedLetter by remember {
        mutableStateOf<Char?>(null)
    }

    var recognitionError by remember {
        mutableStateOf<String?>(null)
    }

    var showResultDialog by remember {
        mutableStateOf(false)
    }

    var hasCompleted by remember {
        mutableStateOf(false)
    }

    val normalizedExpectedLetter = expectedLetter
        ?.uppercaseChar()

    val isCorrect = detectedLetter != null &&
            (
                    normalizedExpectedLetter == null ||
                            detectedLetter == normalizedExpectedLetter
                    )

    /*
     * Camera lifecycle.
     *
     * CameraX is bound to the current LifecycleOwner.
     * The camera is released when this screen leaves composition.
     */
    DisposableEffect(
        hasCameraPermission,
        previewView,
        lifecycleOwner
    ) {
        val currentPreviewView = previewView

        if (!hasCameraPermission || currentPreviewView == null) {
            imageCapture = null
            onDispose {
                imageCapture = null
            }
        } else {
            val cameraProviderFuture =
                ProcessCameraProvider.getInstance(context)

            val executor = ContextCompat.getMainExecutor(context)

            cameraProviderFuture.addListener(
                {
                    try {
                        val cameraProvider =
                            cameraProviderFuture.get()

                        val preview = Preview.Builder()
                            .build()
                            .also {
                                it.surfaceProvider = currentPreviewView.surfaceProvider
                            }

                        val capture = ImageCapture.Builder()
                            .setCaptureMode(
                                ImageCapture.CAPTURE_MODE_MINIMIZE_LATENCY
                            )
                            .setTargetRotation(
                                currentPreviewView.display?.rotation
                                    ?: Surface.ROTATION_0
                            )
                            .build()

                        cameraProvider.unbindAll()

                        cameraProvider.bindToLifecycle(
                            lifecycleOwner,
                            CameraSelector.DEFAULT_BACK_CAMERA,
                            preview,
                            capture
                        )

                        imageCapture = capture
                        cameraError = null
                    } catch (exception: Exception) {
                        imageCapture = null
                        cameraError = exception.message
                            ?: "Kamera tidak dapat dijalankan."
                    }
                },
                executor
            )

            onDispose {
                imageCapture = null

                if (cameraProviderFuture.isDone) {
                    runCatching {
                        cameraProviderFuture.get().unbindAll()
                    }
                }
            }
        }
    }

    fun captureAndRecognize() {
        val capture = imageCapture ?: return

        if (isProcessing) return

        isProcessing = true
        detectedLetter = null
        recognitionError = null

        val outputFile = runCatching {
            File.createTempFile(
                "leksin_letter_",
                ".jpg",
                context.cacheDir
            )
        }.getOrElse {
            isProcessing = false
            recognitionError = "Gagal menyiapkan foto."
            return
        }

        val outputOptions = ImageCapture.OutputFileOptions
            .Builder(outputFile)
            .build()

        capture.takePicture(
            outputOptions,
            ContextCompat.getMainExecutor(context),
            object : ImageCapture.OnImageSavedCallback {

                override fun onImageSaved(
                    outputFileResults: ImageCapture.OutputFileResults
                ) {
                    coroutineScope.launch {
                        try {
                            val bitmap = withContext(Dispatchers.IO) {
                                decodeCapturedImage(outputFile)
                            }

                            if (bitmap == null) {
                                recognitionError =
                                    "Foto tidak dapat diproses. Coba ambil gambar lagi."
                                return@launch
                            }

                            val result = try {
                                recognizer.recognize(bitmap)
                            } finally {
                                bitmap.recycle()
                            }

                            detectedLetter = result?.uppercaseChar()

                            if (detectedLetter == null) {
                                recognitionError =
                                    "Huruf belum dapat dikenali. Pastikan tulisan jelas dan pencahayaan cukup."
                            }

                            showResultDialog = true
                        } catch (exception: Exception) {
                            recognitionError = exception.message
                                ?: "Terjadi kesalahan saat mengenali tulisan."

                            showResultDialog = true
                        } finally {
                            outputFile.delete()
                            isProcessing = false
                        }
                    }
                }

                override fun onError(
                    exception: ImageCaptureException
                ) {
                    outputFile.delete()
                    isProcessing = false

                    recognitionError = exception.message
                        ?: "Gagal mengambil foto."
                }
            }
        )
    }

    Box(
        modifier = modifier.fillMaxSize()
    ) {
        Image(
            painter = painterResource(R.drawable.gradien),
            contentDescription = null,
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(Spacing.xl),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Header(
                onBackClick = onBackClick,
                expectedLetter = normalizedExpectedLetter
            )

            Spacer(
                modifier = Modifier.height(Spacing.lg)
            )

            if (!instruction.isNullOrBlank()) {
                Text(
                    text = instruction,
                    style = MaterialTheme.typography.bodyMedium,
                    color = LeksinPrimary
                )

                Spacer(
                    modifier = Modifier.height(Spacing.md)
                )
            }

            if (normalizedExpectedLetter != null) {
                TargetLetterCard(
                    expectedLetter = normalizedExpectedLetter
                )

                Spacer(
                    modifier = Modifier.height(Spacing.lg)
                )
            }

            when {
                !hasCameraPermission -> {
                    PermissionCard(
                        permissionDenied = permissionDenied,
                        onRequestPermission = {
                            permissionLauncher.launch(
                                Manifest.permission.CAMERA
                            )
                        }
                    )
                }

                else -> {
                    CameraPreviewCard(
                        previewView = previewView,
                        onPreviewCreated = {
                            previewView = it
                        },
                        cameraError = cameraError
                    )

                    Spacer(
                        modifier = Modifier.height(Spacing.lg)
                    )

                    LeksinPillButton(
                        text = when {
                            isProcessing -> "Memproses..."
                            imageCapture == null -> "Menyiapkan Kamera..."
                            else -> "📸 Pindai Huruf"
                        },
                        enabled = !isProcessing &&
                                imageCapture != null &&
                                !hasCompleted,
                        modifier = Modifier.fillMaxWidth(),
                        onClick = ::captureAndRecognize
                    )

                    if (isProcessing) {
                        Spacer(
                            modifier = Modifier.height(Spacing.md)
                        )

                        CircularProgressIndicator(
                            color = LeksinPrimary
                        )

                        Text(
                            text = "Sedang mengenali tulisan...",
                            style = MaterialTheme.typography.bodySmall,
                            color = LeksinPrimary
                        )
                    }

                    if (cameraError != null) {
                        Spacer(
                            modifier = Modifier.height(Spacing.md)
                        )

                        Text(
                            text = cameraError.orEmpty(),
                            color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
            }

            Spacer(
                modifier = Modifier.height(Spacing.lg)
            )

            if (recognitionError != null && !showResultDialog) {
                Text(
                    text = recognitionError.orEmpty(),
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }
    }

    if (showResultDialog) {
        RecognitionResultDialog(
            detectedLetter = detectedLetter,
            expectedLetter = normalizedExpectedLetter,
            errorMessage = recognitionError,
            isCorrect = isCorrect,
            onRetry = {
                showResultDialog = false
                detectedLetter = null
                recognitionError = null
            },
            onComplete = {
                if (isCorrect && !hasCompleted) {
                    hasCompleted = true
                    showResultDialog = false
                    onCorrect()
                    onBackClick()
                }
            }
        )
    }
}

@Composable
private fun Header(
    onBackClick: () -> Unit,
    expectedLetter: Char?
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .border(
                    width = 1.5.dp,
                    color = LeksinPrimary,
                    shape = CircleShape
                )
                .clickable(
                    interactionSource = remember {
                        MutableInteractionSource()
                    },
                    indication = null,
                    onClick = onBackClick
                ),
            contentAlignment = Alignment.Center
        ) {
            BackArrowIcon(
                tint = LeksinPrimary,
                modifier = Modifier.size(18.dp)
            )
        }

        Spacer(
            modifier = Modifier.size(Spacing.md)
        )

        Card(
            modifier = Modifier
                .weight(1f)
                .height(60.dp),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(
                containerColor = Color.White
            ),
            elevation = CardDefaults.cardElevation(
                defaultElevation = 2.dp
            )
        ) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = expectedLetter?.let {
                        "Menulis Huruf $it"
                    } ?: "Bantuan Belajar OCR",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold
                    ),
                    color = LeksinPrimary
                )
            }
        }
    }
}

@Composable
private fun TargetLetterCard(
    expectedLetter: Char
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color.White
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 2.dp
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(Spacing.lg),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "Huruf yang harus ditulis",
                style = MaterialTheme.typography.bodyMedium,
                color = Color.DarkGray
            )

            Spacer(
                modifier = Modifier.height(Spacing.sm)
            )

            Text(
                text = expectedLetter.toString(),
                style = MaterialTheme.typography.displayLarge.copy(
                    fontWeight = FontWeight.Bold
                ),
                color = LeksinPrimary
            )
        }
    }
}

@Composable
private fun CameraPreviewCard(
    previewView: PreviewView?,
    onPreviewCreated: (PreviewView) -> Unit,
    cameraError: String?
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(360.dp),
        shape = RoundedCornerShape(28.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color.Black
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 4.dp
        )
    ) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            AndroidView(
                factory = { context ->
                    PreviewView(context).apply {
                        scaleType = PreviewView.ScaleType.FILL_CENTER
                        implementationMode =
                            PreviewView.ImplementationMode.COMPATIBLE

                        onPreviewCreated(this)
                    }
                },
                modifier = Modifier.fillMaxSize(),
                update = { view ->
                    if (previewView !== view) {
                        onPreviewCreated(view)
                    }
                }
            )

            Box(
                modifier = Modifier
                    .size(220.dp)
                    .border(
                        width = 2.5.dp,
                        color = Color.Yellow,
                        shape = RoundedCornerShape(20.dp)
                    )
            )

            Text(
                text = if (cameraError == null) {
                    "Posisikan tulisan di dalam kotak"
                } else {
                    "Kamera tidak tersedia"
                },
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(Spacing.md),
                style = MaterialTheme.typography.bodySmall.copy(
                    fontWeight = FontWeight.Bold
                ),
                color = Color.White
            )
        }
    }
}

@Composable
private fun PermissionCard(
    permissionDenied: Boolean,
    onRequestPermission: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color.White
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 2.dp
        )
    ) {
        Column(
            modifier = Modifier.padding(Spacing.xxl),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = if (permissionDenied) {
                    "Izin kamera belum diberikan. Aktifkan izin kamera agar permainan menulis dapat digunakan."
                } else {
                    "Izin kamera diperlukan untuk memindai tulisan tangan."
                },
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface
            )

            Spacer(
                modifier = Modifier.height(Spacing.lg)
            )

            LeksinPillButton(
                text = "Berikan Izin Kamera",
                modifier = Modifier.fillMaxWidth(),
                onClick = onRequestPermission
            )
        }
    }
}

@Composable
private fun RecognitionResultDialog(
    detectedLetter: Char?,
    expectedLetter: Char?,
    errorMessage: String?,
    isCorrect: Boolean,
    onRetry: () -> Unit,
    onComplete: () -> Unit
) {
    val hasTarget = expectedLetter != null

    AlertDialog(
        onDismissRequest = onRetry,
        title = {
            Text(
                text = when {
                    detectedLetter == null -> "Belum Terbaca"
                    !hasTarget -> "Hasil Deteksi"
                    isCorrect -> "Hebat! Benar 🎉"
                    else -> "Coba Lagi"
                }
            )
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                if (detectedLetter != null) {
                    Text(
                        text = "Huruf terdeteksi",
                        style = MaterialTheme.typography.bodyMedium
                    )

                    Spacer(
                        modifier = Modifier.height(Spacing.xs)
                    )

                    Text(
                        text = detectedLetter.toString(),
                        style = MaterialTheme.typography.displayLarge.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 48.sp
                        ),
                        color = LeksinPrimary
                    )
                } else {
                    Text(
                        text = errorMessage
                            ?: "Tulisan belum dapat dikenali.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.error
                    )
                }

                if (hasTarget && detectedLetter != null) {
                    Spacer(
                        modifier = Modifier.height(Spacing.md)
                    )

                    Text(
                        text = if (isCorrect) {
                            "Kamu berhasil menulis huruf yang tepat!"
                        } else {
                            "Targetnya huruf $expectedLetter. Coba tulis kembali."
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = if (isCorrect) {
                            LeksinPrimary
                        } else {
                            MaterialTheme.colorScheme.error
                        }
                    )
                }
            }
        },
        confirmButton = {
            if (hasTarget && isCorrect) {
                TextButton(
                    onClick = onComplete
                ) {
                    Text("Selesai")
                }
            } else {
                TextButton(
                    onClick = onRetry
                ) {
                    Text("Pindai Lagi")
                }
            }
        },
        dismissButton = {
            if (hasTarget && isCorrect) {
                TextButton(
                    onClick = onRetry
                ) {
                    Text("Ulangi")
                }
            }
        }
    )
}

/**
 * Decode JPEG and apply its EXIF orientation.
 *
 * CameraX saves JPEG orientation in EXIF metadata.
 * BitmapFactory alone does not apply that orientation.
 */
private fun decodeCapturedImage(
    file: File
): Bitmap? {
    val bitmap = BitmapFactory.decodeFile(file.absolutePath)
        ?: return null

    return try {
        val exif = ExifInterface(file.absolutePath)

        val orientation = exif.getAttributeInt(
            ExifInterface.TAG_ORIENTATION,
            ExifInterface.ORIENTATION_NORMAL
        )

        val matrix = Matrix()

        when (orientation) {
            ExifInterface.ORIENTATION_FLIP_HORIZONTAL -> {
                matrix.setScale(-1f, 1f)
            }

            ExifInterface.ORIENTATION_ROTATE_180 -> {
                matrix.setRotate(180f)
            }

            ExifInterface.ORIENTATION_FLIP_VERTICAL -> {
                matrix.setScale(1f, -1f)
            }

            ExifInterface.ORIENTATION_TRANSPOSE -> {
                matrix.setRotate(90f)
                matrix.postScale(-1f, 1f)
            }

            ExifInterface.ORIENTATION_ROTATE_90 -> {
                matrix.setRotate(90f)
            }

            ExifInterface.ORIENTATION_TRANSVERSE -> {
                matrix.setRotate(-90f)
                matrix.postScale(-1f, 1f)
            }

            ExifInterface.ORIENTATION_ROTATE_270 -> {
                matrix.setRotate(-90f)
            }

            else -> return bitmap
        }

        Bitmap.createBitmap(
            bitmap,
            0,
            0,
            bitmap.width,
            bitmap.height,
            matrix,
            true
        ).also { rotatedBitmap ->
            if (rotatedBitmap !== bitmap) {
                bitmap.recycle()
            }
        }
    } catch (exception: Exception) {
        bitmap
    }
}

package com.leksin.app.ui.screens.child.game

import android.Manifest
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.os.SystemClock
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.camera.core.ImageProxy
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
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
import com.leksin.app.R
import com.leksin.app.domain.model.game.GameStageDefinition
import com.leksin.app.ui.components.BackArrowIcon
import com.leksin.app.ui.components.LeksinPillButton
import com.leksin.app.ui.screens.child.LetterRecognizer
import com.leksin.app.ui.screens.child.MlKitLetterRecognizer
import com.leksin.app.ui.theme.LeksinPrimary
import com.leksin.app.ui.theme.Spacing
import kotlinx.coroutines.launch

@Composable
fun ScanLetterScreen(
    stage: GameStageDefinition,
    onBackClick: () -> Unit,
    onSessionFinished: (
        level: Int,
        durationSeconds: Int,
        attempts: Int,
        starsEarned: Int,
        completed: Boolean,
    ) -> Unit,
    modifier: Modifier = Modifier,
    recognizer: LetterRecognizer = remember {
        MlKitLetterRecognizer()
    },
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val coroutineScope = rememberCoroutineScope()

    val targetLetter = stage.targetLetter
        ?.firstOrNull()
        ?.uppercaseChar()

    var hasCameraPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.CAMERA,
            ) == PackageManager.PERMISSION_GRANTED,
        )
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
    ) { granted ->
        hasCameraPermission = granted
    }

    LaunchedEffect(Unit) {
        if (!hasCameraPermission) {
            permissionLauncher.launch(Manifest.permission.CAMERA)
        }
    }

    var imageCapture by remember {
        mutableStateOf<ImageCapture?>(null)
    }

    var isProcessing by remember {
        mutableStateOf(false)
    }

    var detectedLetter by remember {
        mutableStateOf<Char?>(null)
    }

    var showResultDialog by remember {
        mutableStateOf(false)
    }

    var attempts by remember(stage.stageId) {
        mutableIntStateOf(0)
    }

    var startedAt by remember(stage.stageId) {
        mutableLongStateOf(SystemClock.elapsedRealtime())
    }

    var hasReported by remember(stage.stageId) {
        mutableStateOf(false)
    }

    val isCorrect = detectedLetter != null &&
            targetLetter != null &&
            detectedLetter!!.uppercaseChar() == targetLetter

    fun reportSession(completed: Boolean) {
        if (hasReported || attempts == 0) return

        hasReported = true

        val duration = (
                (SystemClock.elapsedRealtime() - startedAt) / 1_000L
                ).toInt()

        onSessionFinished(
            stage.level,
            duration,
            attempts,
            if (completed) 3 else 0,
            completed,
        )
    }

    fun leaveScreen() {
        reportSession(completed = false)
        onBackClick()
    }

    Box(
        modifier = modifier.fillMaxSize(),
    ) {
        Image(
            painter = painterResource(R.drawable.gradien),
            contentDescription = null,
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop,
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(Spacing.xl),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .border(1.5.dp, LeksinPrimary, CircleShape)
                        .clickable(
                            interactionSource = remember {
                                MutableInteractionSource()
                            },
                            indication = null,
                            onClick = ::leaveScreen,
                        ),
                    contentAlignment = Alignment.Center,
                ) {
                    BackArrowIcon(
                        tint = LeksinPrimary,
                        modifier = Modifier.size(18.dp),
                    )
                }

                Spacer(Modifier.padding(start = Spacing.md))

                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(60.dp),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = Color.White,
                    ),
                    elevation = CardDefaults.cardElevation(
                        defaultElevation = 2.dp,
                    ),
                ) {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = "Menulis Huruf ${targetLetter ?: ""}",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Bold,
                            ),
                            color = LeksinPrimary,
                        )
                    }
                }
            }

            Spacer(Modifier.height(Spacing.md))

            Text(
                text = "Tulislah huruf ${targetLetter ?: ""} pada kertas, lalu pindai.",
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
            )

            Spacer(Modifier.height(Spacing.xl))

            if (!hasCameraPermission) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = Color.White,
                    ),
                ) {
                    Column(
                        modifier = Modifier.padding(Spacing.xxl),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Text(
                            text = "Izin kamera diperlukan untuk memindai tulisan tangan.",
                            style = MaterialTheme.typography.bodyMedium,
                        )

                        Spacer(Modifier.height(Spacing.lg))

                        LeksinPillButton(
                            text = "Berikan Izin Kamera",
                            onClick = {
                                permissionLauncher.launch(
                                    Manifest.permission.CAMERA,
                                )
                            },
                        )
                    }
                }
            } else {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(380.dp),
                    shape = RoundedCornerShape(28.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = Color.Black,
                    ),
                    elevation = CardDefaults.cardElevation(
                        defaultElevation = 4.dp,
                    ),
                ) {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                    ) {
                        AndroidView(
                            factory = { viewContext ->
                                val previewView = PreviewView(viewContext)
                                val cameraProviderFuture =
                                    ProcessCameraProvider.getInstance(viewContext)

                                cameraProviderFuture.addListener(
                                    {
                                        val cameraProvider =
                                            cameraProviderFuture.get()

                                        val preview =
                                            Preview.Builder()
                                                .build()
                                                .also {
                                                    it.surfaceProvider = previewView.surfaceProvider
                                                }

                                        val capture = ImageCapture.Builder()
                                            .build()

                                        imageCapture = capture

                                        try {
                                            cameraProvider.unbindAll()

                                            cameraProvider.bindToLifecycle(
                                                lifecycleOwner,
                                                CameraSelector.DEFAULT_BACK_CAMERA,
                                                preview,
                                                capture,
                                            )
                                        } catch (_: Exception) {
                                            imageCapture = null
                                        }
                                    },
                                    ContextCompat.getMainExecutor(viewContext),
                                )

                                previewView
                            },
                            modifier = Modifier.fillMaxSize(),
                        )

                        Box(
                            modifier = Modifier
                                .size(220.dp)
                                .align(Alignment.Center)
                                .border(
                                    2.5.dp,
                                    Color.Yellow,
                                    RoundedCornerShape(20.dp),
                                ),
                        )

                        Text(
                            text = "Posisikan tulisan di dalam kotak kuning",
                            style = MaterialTheme.typography.bodySmall.copy(
                                fontWeight = FontWeight.Bold,
                            ),
                            color = Color.White,
                            modifier = Modifier
                                .align(Alignment.TopCenter)
                                .padding(top = Spacing.md),
                        )
                    }
                }

                Spacer(Modifier.height(Spacing.xl))

                LeksinPillButton(
                    text = if (isProcessing) {
                        "Memproses..."
                    } else {
                        "📸 Pindai Huruf"
                    },
                    enabled = !isProcessing && !hasReported &&
                            imageCapture != null,
                    modifier = Modifier.fillMaxWidth(),
                    onClick = {
                        val capture = imageCapture
                            ?: return@LeksinPillButton

                        isProcessing = true

                        capture.takePicture(
                            ContextCompat.getMainExecutor(context),
                            object : ImageCapture.OnImageCapturedCallback() {
                                override fun onCaptureSuccess(
                                    imageProxy: ImageProxy,
                                ) {
                                    val bitmap = imageProxyToBitmap(imageProxy)
                                    imageProxy.close()

                                    coroutineScope.launch {
                                        val letter = if (bitmap != null) {
                                            recognizer.recognize(bitmap)
                                        } else {
                                            null
                                        }

                                        attempts++
                                        detectedLetter = letter
                                        isProcessing = false

                                        val correct = letter != null &&
                                                targetLetter != null &&
                                                letter.uppercaseChar() == targetLetter

                                        if (correct) {
                                            reportSession(completed = true)
                                        }

                                        showResultDialog = true
                                    }
                                }

                                override fun onError(
                                    exception: ImageCaptureException,
                                ) {
                                    isProcessing = false
                                    detectedLetter = null
                                    showResultDialog = true
                                }
                            },
                        )
                    },
                )
            }
        }
    }

    if (showResultDialog) {
        AlertDialog(
            onDismissRequest = {
                if (!hasReported) {
                    showResultDialog = false
                }
            },
            title = {
                Text(
                    if (isCorrect) {
                        "Hore! Benar 🎉"
                    } else {
                        "Coba Lagi"
                    },
                )
            },
            text = {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text("Huruf target: ${targetLetter ?: '-'}")

                    Spacer(Modifier.height(Spacing.sm))

                    Text(
                        text = detectedLetter?.toString()
                            ?: "Tidak terdeteksi",
                        style = MaterialTheme.typography.headlineLarge.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 48.sp,
                        ),
                        color = LeksinPrimary,
                    )

                    if (!isCorrect) {
                        Text(
                            text = "Tulisan belum sesuai. Coba tulis kembali dengan lebih jelas.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.error,
                        )
                    }
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showResultDialog = false

                        if (hasReported) {
                            onBackClick()
                        }
                    },
                ) {
                    Text(
                        if (hasReported) "Kembali" else "Pindai Lagi",
                    )
                }
            },
        )
    }
}

private fun imageProxyToBitmap(image: ImageProxy): Bitmap? {
    val plane = image.planes.firstOrNull() ?: return null
    val buffer = plane.buffer
    val bytes = ByteArray(buffer.remaining())

    buffer.get(bytes)

    val bitmap = BitmapFactory.decodeByteArray(
        bytes,
        0,
        bytes.size,
    ) ?: return null

    val rotationDegrees = image.imageInfo.rotationDegrees

    if (rotationDegrees == 0) return bitmap

    val matrix = Matrix().apply {
        postRotate(rotationDegrees.toFloat())
    }

    return Bitmap.createBitmap(
        bitmap,
        0,
        0,
        bitmap.width,
        bitmap.height,
        matrix,
        true,
    )
}
package com.example.myapplication.ui

import android.Manifest
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.OptIn
import androidx.camera.core.Camera
import androidx.camera.core.CameraSelector
import androidx.camera.core.ExperimentalGetImage
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Cameraswitch
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.ContentPaste
import androidx.compose.material.icons.outlined.FlashlightOff
import androidx.compose.material.icons.outlined.FlashlightOn
import androidx.compose.material.icons.outlined.PhotoCamera
import androidx.compose.material.icons.outlined.QrCodeScanner
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.Button
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.myapplication.ui.theme.SquircleShape
import com.google.mlkit.vision.barcode.BarcodeScannerOptions
import com.google.mlkit.vision.barcode.BarcodeScanning
import com.google.mlkit.vision.barcode.common.Barcode
import com.google.mlkit.vision.common.InputImage
import java.util.concurrent.Executors
import java.util.concurrent.atomic.AtomicBoolean

internal data class ActiveCameraScanSession(
    val title: String,
    val subtitle: String,
    val onScanned: (CameraScanResult) -> Unit,
    val onInfo: (String) -> Unit,
)

/**
 * Full-screen in-app CameraX + ML Kit scanner supporting both 2D QR codes and 1D/2D barcodes
 * (including ISO-128B campus ID barcodes, Code 39, EAN/UPC, PDF417, Data Matrix, and QR).
 */
@Composable
internal fun KoCameraBarcodeScannerDialog(
    session: ActiveCameraScanSession,
    onDismiss: () -> Unit,
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val colors = MaterialTheme.colorScheme

    var hasCameraPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) ==
                PackageManager.PERMISSION_GRANTED,
        )
    }
    var permissionRequestedOnce by remember { mutableStateOf(false) }
    var useFrontCamera by remember { mutableStateOf(false) }
    var torchEnabled by remember { mutableStateOf(false) }
    var hasFlashUnit by remember { mutableStateOf(false) }
    var cameraError by remember { mutableStateOf<String?>(null) }
    var rebindKey by remember { mutableIntStateOf(0) }
    var boundCamera by remember { mutableStateOf<Camera?>(null) }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
    ) { granted ->
        hasCameraPermission = granted
        permissionRequestedOnce = true
        if (granted) {
            cameraError = null
            rebindKey++
        }
    }

    // Re-check permission whenever returning from Android App Settings.
    DisposableEffect(lifecycleOwner, context) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                val nowGranted = ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) ==
                    PackageManager.PERMISSION_GRANTED
                if (nowGranted && !hasCameraPermission) {
                    hasCameraPermission = true
                    cameraError = null
                    rebindKey++
                }
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    LaunchedEffect(Unit) {
        if (!hasCameraPermission && !permissionRequestedOnce) {
            permissionLauncher.launch(Manifest.permission.CAMERA)
        }
    }

    LaunchedEffect(torchEnabled, boundCamera) {
        runCatching {
            if (boundCamera?.cameraInfo?.hasFlashUnit() == true) {
                boundCamera?.cameraControl?.enableTorch(torchEnabled)
            }
        }
    }

    fun pasteFromClipboard() {
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
        val clipText = clipboard?.primaryClip?.getItemAt(0)?.coerceToText(context)?.toString()?.trim().orEmpty()
        if (clipText.isNotEmpty()) {
            onDismiss()
            session.onScanned(CameraScanResult(rawValue = clipText, formatLabel = "Clipboard"))
        } else {
            session.onInfo("Clipboard is empty. Point camera at a student QR code or barcode.")
        }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            decorFitsSystemWindows = false,
        ),
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black),
        ) {
            if (hasCameraPermission && cameraError == null) {
                CameraXBarcodePreview(
                    useFrontCamera = useFrontCamera,
                    rebindKey = rebindKey,
                    onCameraBound = { camera ->
                        boundCamera = camera
                        hasFlashUnit = camera.cameraInfo.hasFlashUnit()
                        if (!hasFlashUnit) torchEnabled = false
                    },
                    onBarcodeDetected = { result ->
                        onDismiss()
                        session.onScanned(result)
                    },
                    onError = { message ->
                        cameraError = message
                    },
                )

                ScannerReticleOverlay(
                    accentColor = colors.primary,
                    modifier = Modifier.fillMaxSize(),
                )
            } else {
                // Permission-needed or camera-unavailable state
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(colors.surface)
                        .padding(horizontal = 24.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(32.dp),
                        color = colors.surfaceContainerLow,
                    ) {
                        Column(
                            modifier = Modifier.padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            Surface(
                                shape = SquircleShape,
                                color = colors.primaryContainer,
                                modifier = Modifier.size(64.dp),
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Outlined.PhotoCamera,
                                        contentDescription = null,
                                        tint = colors.onPrimaryContainer,
                                        modifier = Modifier.size(30.dp),
                                    )
                                }
                            }
                            Text(
                                text = if (cameraError != null) "Camera unavailable" else "Allow camera to scan IDs",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                textAlign = TextAlign.Center,
                            )
                            Text(
                                text = cameraError
                                    ?: "KoAkademy needs camera access so admins can scan student QR codes and ID barcodes across campus transactions.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = colors.onSurfaceVariant,
                                textAlign = TextAlign.Center,
                            )
                            Spacer(Modifier.height(4.dp))
                            if (!hasCameraPermission) {
                                Button(
                                    onClick = { permissionLauncher.launch(Manifest.permission.CAMERA) },
                                    modifier = Modifier.fillMaxWidth().height(48.dp),
                                ) {
                                    Text("Allow Camera Access")
                                }
                                FilledTonalButton(
                                    onClick = {
                                        runCatching {
                                            context.startActivity(
                                                Intent(
                                                    Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                                                    Uri.parse("package:${context.packageName}"),
                                                ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
                                            )
                                        }
                                    },
                                    modifier = Modifier.fillMaxWidth().height(46.dp),
                                ) {
                                    Icon(Icons.Outlined.Settings, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(8.dp))
                                    Text("Open App Settings")
                                }
                            } else {
                                Button(
                                    onClick = {
                                        cameraError = null
                                        rebindKey++
                                    },
                                    modifier = Modifier.fillMaxWidth().height(48.dp),
                                ) {
                                    Text("Retry Camera")
                                }
                            }
                            OutlinedButton(
                                onClick = ::pasteFromClipboard,
                                modifier = Modifier.fillMaxWidth().height(46.dp),
                            ) {
                                Icon(Icons.Outlined.ContentPaste, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(8.dp))
                                Text("Paste ID from Clipboard")
                            }
                        }
                    }
                }
            }

            // Top Expressive Controls Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 14.dp)
                    .align(Alignment.TopCenter),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Surface(
                    shape = CircleShape,
                    color = Color.Black.copy(alpha = 0.54f),
                    contentColor = Color.White,
                    modifier = Modifier.size(44.dp),
                ) {
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Outlined.Close, contentDescription = "Close scanner")
                    }
                }

                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = Color.Black.copy(alpha = 0.58f),
                    contentColor = Color.White,
                    modifier = Modifier.weight(1f).padding(horizontal = 10.dp),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.QrCodeScanner,
                            contentDescription = null,
                            tint = colors.primaryContainer,
                            modifier = Modifier.size(16.dp),
                        )
                        Spacer(Modifier.width(7.dp))
                        Text(
                            text = session.title,
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (hasCameraPermission && cameraError == null && hasFlashUnit && !useFrontCamera) {
                        Surface(
                            shape = CircleShape,
                            color = if (torchEnabled) colors.primaryContainer else Color.Black.copy(alpha = 0.54f),
                            contentColor = if (torchEnabled) colors.onPrimaryContainer else Color.White,
                            modifier = Modifier.size(44.dp),
                        ) {
                            IconButton(onClick = { torchEnabled = !torchEnabled }) {
                                Icon(
                                    imageVector = if (torchEnabled) Icons.Outlined.FlashlightOn else Icons.Outlined.FlashlightOff,
                                    contentDescription = if (torchEnabled) "Turn off flashlight" else "Turn on flashlight",
                                )
                            }
                        }
                    }
                    if (hasCameraPermission && cameraError == null) {
                        Surface(
                            shape = CircleShape,
                            color = Color.Black.copy(alpha = 0.54f),
                            contentColor = Color.White,
                            modifier = Modifier.size(44.dp),
                        ) {
                            IconButton(
                                onClick = {
                                    torchEnabled = false
                                    useFrontCamera = !useFrontCamera
                                },
                            ) {
                                Icon(Icons.Outlined.Cameraswitch, contentDescription = "Switch camera")
                            }
                        }
                    }
                }
            }

            // Bottom Guidance + Quick Clipboard Fallback
            if (hasCameraPermission && cameraError == null) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(horizontal = 20.dp, vertical = 20.dp)
                        .align(Alignment.BottomCenter),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Surface(
                        shape = RoundedCornerShape(24.dp),
                        color = Color.Black.copy(alpha = 0.64f),
                        contentColor = Color.White,
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 18.dp, vertical = 12.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(3.dp),
                        ) {
                            Text(
                                text = session.subtitle,
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.SemiBold,
                                textAlign = TextAlign.Center,
                            )
                            Text(
                                text = "Supports QR codes & 1D/2D student ID barcodes (Code 128, Code 39, EAN)",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White.copy(alpha = 0.78f),
                                textAlign = TextAlign.Center,
                            )
                        }
                    }

                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = Color.White.copy(alpha = 0.16f),
                        contentColor = Color.White,
                        modifier = Modifier
                            .clip(RoundedCornerShape(999.dp))
                            .clickable(onClick = ::pasteFromClipboard),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 9.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Icon(Icons.Outlined.ContentPaste, contentDescription = null, modifier = Modifier.size(16.dp))
                            Text(
                                text = "Paste from Clipboard",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.SemiBold,
                            )
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalGetImage::class)
@Composable
private fun CameraXBarcodePreview(
    useFrontCamera: Boolean,
    rebindKey: Int,
    onCameraBound: (Camera) -> Unit,
    onBarcodeDetected: (CameraScanResult) -> Unit,
    onError: (String) -> Unit,
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val mainExecutor = remember(context) { ContextCompat.getMainExecutor(context) }
    val analysisExecutor = remember { Executors.newSingleThreadExecutor() }
    val detectedOnce = remember { AtomicBoolean(false) }

    val barcodeScanner = remember {
        val options = BarcodeScannerOptions.Builder()
            .setBarcodeFormats(Barcode.FORMAT_ALL_FORMATS)
            .build()
        BarcodeScanning.getClient(options)
    }

    val previewView = remember(context) {
        PreviewView(context).apply {
            implementationMode = PreviewView.ImplementationMode.COMPATIBLE
            scaleType = PreviewView.ScaleType.FILL_CENTER
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            runCatching { barcodeScanner.close() }
            runCatching { analysisExecutor.shutdown() }
        }
    }

    DisposableEffect(useFrontCamera, rebindKey, lifecycleOwner) {
        val providerFuture = ProcessCameraProvider.getInstance(context)
        var activeProvider: ProcessCameraProvider? = null
        val listener = Runnable {
            runCatching {
                val cameraProvider = providerFuture.get()
                activeProvider = cameraProvider
                val preview = Preview.Builder().build().also {
                    it.surfaceProvider = previewView.surfaceProvider
                }
                val imageAnalysis = ImageAnalysis.Builder()
                    .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                    .build()

                imageAnalysis.setAnalyzer(analysisExecutor) { imageProxy ->
                    val mediaImage = imageProxy.image
                    if (mediaImage == null || detectedOnce.get()) {
                        imageProxy.close()
                        return@setAnalyzer
                    }
                    val inputImage = InputImage.fromMediaImage(
                        mediaImage,
                        imageProxy.imageInfo.rotationDegrees,
                    )
                    barcodeScanner.process(inputImage)
                        .addOnSuccessListener { barcodes ->
                            val hit = barcodes.firstOrNull { !it.rawValue.isNullOrBlank() }
                            val raw = hit?.rawValue?.trim()
                            if (hit != null && !raw.isNullOrEmpty() && detectedOnce.compareAndSet(false, true)) {
                                val formatLabel = barcodeFormatLabel(hit.format)
                                mainExecutor.execute {
                                    onBarcodeDetected(
                                        CameraScanResult(
                                            rawValue = raw,
                                            formatLabel = formatLabel,
                                        ),
                                    )
                                }
                            }
                        }
                        .addOnCompleteListener {
                            imageProxy.close()
                        }
                }

                val preferredSelector = if (useFrontCamera) {
                    CameraSelector.DEFAULT_FRONT_CAMERA
                } else {
                    CameraSelector.DEFAULT_BACK_CAMERA
                }
                val selector = when {
                    cameraProvider.hasCamera(preferredSelector) -> preferredSelector
                    cameraProvider.hasCamera(CameraSelector.DEFAULT_BACK_CAMERA) -> CameraSelector.DEFAULT_BACK_CAMERA
                    cameraProvider.hasCamera(CameraSelector.DEFAULT_FRONT_CAMERA) -> CameraSelector.DEFAULT_FRONT_CAMERA
                    else -> {
                        onError("No usable camera lens was found on this device.")
                        return@runCatching
                    }
                }

                cameraProvider.unbindAll()
                val camera = cameraProvider.bindToLifecycle(
                    lifecycleOwner,
                    selector,
                    preview,
                    imageAnalysis,
                )
                onCameraBound(camera)
            }.onFailure { err ->
                onError("Unable to start camera preview: ${err.localizedMessage ?: "hardware busy"}")
            }
        }
        providerFuture.addListener(listener, mainExecutor)

        onDispose {
            runCatching { activeProvider?.unbindAll() }
        }
    }

    AndroidView(
        factory = { previewView },
        modifier = Modifier.fillMaxSize(),
    )
}

@Composable
private fun ScannerReticleOverlay(
    accentColor: Color,
    modifier: Modifier = Modifier,
) {
    val infiniteTransition = rememberInfiniteTransition(label = "scanLine")
    val laserFraction by infiniteTransition.animateFloat(
        initialValue = 0.08f,
        targetValue = 0.92f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1900, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "laserSweep",
    )

    Canvas(
        modifier = modifier.graphicsLayer {
            compositingStrategy = CompositingStrategy.Offscreen
        },
    ) {
        val frameWidth = (size.width * 0.78f).coerceAtMost(320.dp.toPx())
        val frameHeight = (frameWidth * 0.86f).coerceAtMost(size.height * 0.44f)
        val left = (size.width - frameWidth) / 2f
        val top = (size.height - frameHeight) / 2f - 20.dp.toPx()
        val rect = Rect(left, top, left + frameWidth, top + frameHeight)
        val corner = 26.dp.toPx()

        // Dimmed backdrop with punched-out transparent scan window
        drawRect(color = Color.Black.copy(alpha = 0.56f))
        drawRoundRect(
            color = Color.Transparent,
            topLeft = rect.topLeft,
            size = Size(rect.width, rect.height),
            cornerRadius = CornerRadius(corner, corner),
            blendMode = BlendMode.Clear,
        )

        // Subtle outer border
        drawRoundRect(
            color = Color.White.copy(alpha = 0.28f),
            topLeft = rect.topLeft,
            size = Size(rect.width, rect.height),
            cornerRadius = CornerRadius(corner, corner),
            style = Stroke(width = 1.5.dp.toPx()),
        )

        // Bold Material 3 Expressive corner brackets
        val stroke = 4.dp.toPx()
        val arm = 30.dp.toPx()
        val bracketColor = Color.White
        // Top-left
        drawLine(bracketColor, Offset(rect.left, rect.top + corner), Offset(rect.left, rect.top + corner + arm), stroke, StrokeCap.Round)
        drawLine(bracketColor, Offset(rect.left + corner, rect.top), Offset(rect.left + corner + arm, rect.top), stroke, StrokeCap.Round)
        // Top-right
        drawLine(bracketColor, Offset(rect.right, rect.top + corner), Offset(rect.right, rect.top + corner + arm), stroke, StrokeCap.Round)
        drawLine(bracketColor, Offset(rect.right - corner, rect.top), Offset(rect.right - corner - arm, rect.top), stroke, StrokeCap.Round)
        // Bottom-left
        drawLine(bracketColor, Offset(rect.left, rect.bottom - corner), Offset(rect.left, rect.bottom - corner - arm), stroke, StrokeCap.Round)
        drawLine(bracketColor, Offset(rect.left + corner, rect.bottom), Offset(rect.left + corner + arm, rect.bottom), stroke, StrokeCap.Round)
        // Bottom-right
        drawLine(bracketColor, Offset(rect.right, rect.bottom - corner), Offset(rect.right, rect.bottom - corner - arm), stroke, StrokeCap.Round)
        drawLine(bracketColor, Offset(rect.right - corner, rect.bottom), Offset(rect.right - corner - arm, rect.bottom), stroke, StrokeCap.Round)

        // Animated sweeping scan beam
        val beamY = rect.top + rect.height * laserFraction
        val beamInset = 18.dp.toPx()
        drawLine(
            color = accentColor.copy(alpha = 0.28f),
            start = Offset(rect.left + beamInset, beamY),
            end = Offset(rect.right - beamInset, beamY),
            strokeWidth = 7.dp.toPx(),
            cap = StrokeCap.Round,
        )
        drawLine(
            color = Color.White,
            start = Offset(rect.left + beamInset, beamY),
            end = Offset(rect.right - beamInset, beamY),
            strokeWidth = 2.dp.toPx(),
            cap = StrokeCap.Round,
        )
    }
}

internal fun barcodeFormatLabel(format: Int): String = when (format) {
    Barcode.FORMAT_QR_CODE -> "QR Code"
    Barcode.FORMAT_CODE_128 -> "Code 128"
    Barcode.FORMAT_CODE_39 -> "Code 39"
    Barcode.FORMAT_CODE_93 -> "Code 93"
    Barcode.FORMAT_CODABAR -> "Codabar"
    Barcode.FORMAT_EAN_13 -> "EAN-13"
    Barcode.FORMAT_EAN_8 -> "EAN-8"
    Barcode.FORMAT_UPC_A -> "UPC-A"
    Barcode.FORMAT_UPC_E -> "UPC-E"
    Barcode.FORMAT_ITF -> "ITF"
    Barcode.FORMAT_DATA_MATRIX -> "Data Matrix"
    Barcode.FORMAT_PDF417 -> "PDF417"
    Barcode.FORMAT_AZTEC -> "Aztec"
    else -> "Barcode"
}

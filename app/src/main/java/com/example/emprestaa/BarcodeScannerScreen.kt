package com.example.emprestaa

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.provider.Settings
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.Camera
import androidx.camera.core.CameraSelector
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
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.FlashOff
import androidx.compose.material.icons.filled.FlashOn
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.emprestaa.ui.theme.BrandNavy
import com.example.emprestaa.ui.theme.BrandYellow
import com.example.emprestaa.ui.theme.DarkBackground
import com.example.emprestaa.ui.theme.DarkSurface
import com.example.emprestaa.ui.theme.EmprestaButtonShape
import com.example.emprestaa.ui.theme.EmprestaSystemBars
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import com.google.mlkit.vision.barcode.common.Barcode
import com.google.mlkit.vision.barcode.BarcodeScanner
import com.google.mlkit.vision.barcode.BarcodeScanning
import com.google.mlkit.vision.barcode.BarcodeScannerOptions
import com.google.mlkit.vision.common.InputImage
import java.util.concurrent.Executors
import java.util.concurrent.atomic.AtomicBoolean

@Composable
internal fun BarcodeScannerScreen(onClose: () -> Unit, onCodeRead: (String) -> Unit) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val latestOnCodeRead by rememberUpdatedState(onCodeRead)
    var permissionGranted by remember {
        mutableStateOf(ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED)
    }
    var permissionDenied by remember { mutableStateOf(false) }
    var cameraError by remember { mutableStateOf<String?>(null) }
    var torchOn by remember { mutableStateOf(false) }
    var boundCamera by remember { mutableStateOf<Camera?>(null) }
    var cameraProvider by remember { mutableStateOf<ProcessCameraProvider?>(null) }
    val screenDisposed = remember { AtomicBoolean(false) }
    val analyzerExecutor = remember { Executors.newSingleThreadExecutor() }
    val scanner = remember {
        val options = BarcodeScannerOptions.Builder()
            .setBarcodeFormats(
                Barcode.FORMAT_QR_CODE,
                Barcode.FORMAT_CODE_128,
                Barcode.FORMAT_CODE_39,
                Barcode.FORMAT_EAN_13,
                Barcode.FORMAT_EAN_8,
                Barcode.FORMAT_UPC_A,
                Barcode.FORMAT_UPC_E
            )
            .build()
        BarcodeScanning.getClient(options)
    }
    val permissionRequest = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        permissionGranted = granted
        permissionDenied = !granted
    }

    DisposableEffect(scanner, analyzerExecutor, screenDisposed) {
        onDispose {
            screenDisposed.set(true)
            cameraProvider?.unbindAll()
            scanner.close()
            analyzerExecutor.shutdown()
        }
    }

    DisposableEffect(lifecycleOwner, context) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                permissionGranted = ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    BackHandler(onBack = onClose)
    EmprestaSystemBars(iconesClarosNaStatusBar = true, iconesClarosNaNavegacao = true)

    Surface(Modifier.fillMaxSize(), color = DarkBackground) {
        Column(Modifier.fillMaxSize()) {
            // Barra superior segura contra sobreposição com a status bar
            Row(
                Modifier
                    .fillMaxWidth()
                    .background(DarkBackground)
                    .statusBarsPadding()
                    .padding(horizontal = 20.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Surface(
                    color = BrandYellow.copy(alpha = 0.16f),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.size(44.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            Icons.Default.QrCodeScanner,
                            contentDescription = null,
                            tint = BrandYellow,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        "Escanear equipamento",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    Text(
                        "QR Code ou código de barras",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.White.copy(alpha = 0.72f)
                    )
                }
                Surface(
                    color = Color.White.copy(alpha = 0.12f),
                    shape = CircleShape
                ) {
                    IconButton(onClick = onClose, modifier = Modifier.size(44.dp)) {
                        Icon(Icons.Default.Close, contentDescription = "Fechar leitor", tint = Color.White)
                    }
                }
            }

            if (permissionGranted) {
                Box(
                    Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .background(Color.Black),
                    contentAlignment = Alignment.Center
                ) {
                    AndroidView(
                        modifier = Modifier.fillMaxSize(),
                        factory = { viewContext ->
                            PreviewView(viewContext).apply {
                                scaleType = PreviewView.ScaleType.FILL_CENTER
                                implementationMode = PreviewView.ImplementationMode.COMPATIBLE
                                val previewView = this
                                val providerFuture = ProcessCameraProvider.getInstance(viewContext)
                                providerFuture.addListener({
                                    try {
                                        val provider = providerFuture.get()
                                        if (!screenDisposed.get()) {
                                            cameraProvider = provider
                                            val preview = Preview.Builder().build().also { it.surfaceProvider = previewView.surfaceProvider }
                                            val processing = AtomicBoolean(false)
                                            val delivered = AtomicBoolean(false)
                                            val analysis = ImageAnalysis.Builder()
                                                .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                                                .build()
                                            analysis.setAnalyzer(analyzerExecutor) { proxy ->
                                                val image = proxy.image
                                                if (image == null || delivered.get() || !processing.compareAndSet(false, true)) {
                                                    proxy.close()
                                                } else {
                                                    scanner.process(InputImage.fromMediaImage(image, proxy.imageInfo.rotationDegrees))
                                                        .addOnSuccessListener { barcodes ->
                                                            val raw = barcodes.firstNotNullOfOrNull { it.rawValue?.trim()?.takeIf(String::isNotEmpty) }
                                                            if (raw != null && delivered.compareAndSet(false, true)) latestOnCodeRead(raw)
                                                        }
                                                        .addOnFailureListener { cameraError = "Não foi possível ler este código. Tente novamente." }
                                                        .addOnCompleteListener {
                                                            proxy.close()
                                                            processing.set(false)
                                                        }
                                                }
                                            }
                                            provider.unbindAll()
                                            boundCamera = provider.bindToLifecycle(lifecycleOwner, CameraSelector.DEFAULT_BACK_CAMERA, preview, analysis)
                                        }
                                    } catch (_: Exception) {
                                        if (!screenDisposed.get()) cameraError = "Não foi possível iniciar a câmera. Verifique se ela está disponível e tente novamente."
                                    }
                                }, ContextCompat.getMainExecutor(viewContext))
                            }
                        }
                    )

                    val transition = rememberInfiniteTransition(label = "scan-line")
                    val linePosition by transition.animateFloat(
                        initialValue = 0f,
                        targetValue = 1f,
                        animationSpec = infiniteRepeatable(tween(1800, easing = LinearEasing), RepeatMode.Reverse),
                        label = "scan-line-position"
                    )

                    // Máscara escura ao redor da área de leitura + cantoneiras douradas + feixe animado
                    Canvas(
                        modifier = Modifier
                            .fillMaxSize()
                            .graphicsLayer(compositingStrategy = CompositingStrategy.Offscreen)
                    ) {
                        val frameSize = (size.minDimension * 0.72f).coerceIn(210.dp.toPx(), 290.dp.toPx())
                        val left = (size.width - frameSize) / 2f
                        val top = (size.height - frameSize) / 2f
                        val cornerRadius = 24.dp.toPx()

                        drawRect(color = Color(0x9E051120))
                        drawRoundRect(
                            color = Color.Transparent,
                            topLeft = Offset(left, top),
                            size = Size(frameSize, frameSize),
                            cornerRadius = CornerRadius(cornerRadius, cornerRadius),
                            blendMode = BlendMode.Clear
                        )

                        // Borda sutil interna
                        drawRoundRect(
                            color = Color.White.copy(alpha = 0.28f),
                            topLeft = Offset(left, top),
                            size = Size(frameSize, frameSize),
                            cornerRadius = CornerRadius(cornerRadius, cornerRadius),
                            style = Stroke(width = 1.dp.toPx())
                        )

                        // Linha de leitura animada com brilho suave
                        val scanPadding = 16.dp.toPx()
                        val lineY = top + scanPadding + linePosition * (frameSize - scanPadding * 2f)
                        val glowHeight = 28.dp.toPx()
                        drawRect(
                            brush = Brush.verticalGradient(
                                colors = listOf(Color.Transparent, BrandYellow.copy(alpha = 0.28f), Color.Transparent),
                                startY = lineY - glowHeight / 2f,
                                endY = lineY + glowHeight / 2f
                            ),
                            topLeft = Offset(left + scanPadding, lineY - glowHeight / 2f),
                            size = Size(frameSize - scanPadding * 2f, glowHeight)
                        )
                        drawLine(
                            color = BrandYellow,
                            start = Offset(left + scanPadding, lineY),
                            end = Offset(left + frameSize - scanPadding, lineY),
                            strokeWidth = 2.5.dp.toPx(),
                            cap = StrokeCap.Round
                        )

                        // Cantoneiras em L na cor oficial (BrandYellow)
                        val arm = 30.dp.toPx()
                        val r = cornerRadius
                        val stroke = Stroke(width = 4.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
                        val right = left + frameSize
                        val bottom = top + frameSize

                        val corners = Path().apply {
                            // Superior esquerdo
                            moveTo(left, top + arm)
                            lineTo(left, top + r)
                            quadraticTo(left, top, left + r, top)
                            lineTo(left + arm, top)
                            // Superior direito
                            moveTo(right - arm, top)
                            lineTo(right - r, top)
                            quadraticTo(right, top, right, top + r)
                            lineTo(right, top + arm)
                            // Inferior direito
                            moveTo(right, bottom - arm)
                            lineTo(right, bottom - r)
                            quadraticTo(right, bottom, right - r, bottom)
                            lineTo(right - arm, bottom)
                            // Inferior esquerdo
                            moveTo(left + arm, bottom)
                            lineTo(left + r, bottom)
                            quadraticTo(left, bottom, left, bottom - r)
                            lineTo(left, bottom - arm)
                        }
                        drawPath(corners, color = BrandYellow, style = stroke)
                    }

                    if (cameraError != null) {
                        Surface(
                            color = Color(0xFF5C1515).copy(alpha = 0.94f),
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, Color(0xFFFFB4AB).copy(alpha = 0.5f)),
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .padding(horizontal = 20.dp, vertical = 16.dp)
                        ) {
                            Text(
                                cameraError!!,
                                color = Color(0xFFFFDAD6),
                                style = MaterialTheme.typography.bodySmall,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                            )
                        }
                    }
                }

                // Painel inferior simétrico e protegido da barra de navegação do sistema
                Column(
                    Modifier
                        .fillMaxWidth()
                        .background(DarkBackground)
                        .navigationBarsPadding()
                        .padding(horizontal = 24.dp, vertical = 20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            "Posicione o código dentro da área de leitura",
                            color = Color.White,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold,
                            textAlign = TextAlign.Center
                        )
                        Text(
                            "Mantenha o celular firme e aproxime o código",
                            color = Color.White.copy(alpha = 0.72f),
                            style = MaterialTheme.typography.bodySmall,
                            textAlign = TextAlign.Center
                        )
                    }

                    val hasFlash = boundCamera?.cameraInfo?.hasFlashUnit() == true
                    Button(
                        onClick = {
                            val next = !torchOn
                            boundCamera?.cameraControl?.enableTorch(next)
                            torchOn = next
                        },
                        enabled = hasFlash,
                        shape = RoundedCornerShape(16.dp),
                        contentPadding = PaddingValues(horizontal = 24.dp, vertical = 12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (torchOn) BrandYellow else Color(0xFF153152),
                            contentColor = if (torchOn) BrandNavy else Color.White,
                            disabledContainerColor = Color(0xFF102640),
                            disabledContentColor = Color.White.copy(alpha = 0.42f)
                        ),
                        border = if (torchOn) null else BorderStroke(1.dp, Color.White.copy(alpha = if (hasFlash) 0.25f else 0.1f)),
                        modifier = Modifier.heightIn(min = 50.dp)
                    ) {
                        Icon(
                            if (torchOn) Icons.Default.FlashOff else Icons.Default.FlashOn,
                            contentDescription = null,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(Modifier.width(10.dp))
                        Text(
                            if (torchOn) "Desligar lanterna" else "Ligar lanterna",
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            } else {
                Box(
                    Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .navigationBarsPadding()
                        .padding(horizontal = 24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Surface(
                        color = DarkSurface,
                        shape = RoundedCornerShape(24.dp),
                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.12f))
                    ) {
                        Column(
                            Modifier
                                .fillMaxWidth()
                                .padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            Surface(
                                color = BrandYellow.copy(alpha = 0.16f),
                                shape = CircleShape,
                                modifier = Modifier.size(64.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        Icons.Default.QrCodeScanner,
                                        contentDescription = null,
                                        tint = BrandYellow,
                                        modifier = Modifier.size(32.dp)
                                    )
                                }
                            }
                            Text(
                                if (permissionDenied) "A câmera é necessária para escanear" else "Permita o acesso à câmera",
                                color = Color.White,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                textAlign = TextAlign.Center
                            )
                            Text(
                                "Você também pode fechar esta tela e pesquisar o código manualmente no catálogo.",
                                color = Color.White.copy(alpha = 0.75f),
                                style = MaterialTheme.typography.bodyMedium,
                                textAlign = TextAlign.Center
                            )
                            Button(
                                onClick = { permissionRequest.launch(Manifest.permission.CAMERA) },
                                shape = EmprestaButtonShape,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = BrandYellow,
                                    contentColor = BrandNavy
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 50.dp)
                            ) {
                                Text("Permitir câmera", fontWeight = FontWeight.Bold)
                            }
                            if (permissionDenied) {
                                TextButton(onClick = {
                                    val settingsIntent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                                        data = Uri.fromParts("package", context.packageName, null)
                                    }
                                    context.startActivity(settingsIntent)
                                }) {
                                    Text("Abrir configurações do aplicativo", color = BrandYellow)
                                }
                            }
                            OutlinedButton(
                                onClick = onClose,
                                shape = EmprestaButtonShape,
                                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.28f)),
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 50.dp)
                            ) {
                                Text("Voltar")
                            }
                        }
                    }
                }
            }
        }
    }
}

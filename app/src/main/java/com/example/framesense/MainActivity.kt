package com.example.framesense

import androidx.activity.compose.BackHandler
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import android.content.ContentValues
import android.content.Context
import android.os.Build
import android.provider.MediaStore
import android.widget.Toast
import androidx.camera.core.ImageCaptureException
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import com.example.framesense.pose.matching.PoseMatcher
import com.example.framesense.library.PoseRepository
import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageProxy
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import com.example.framesense.library.LibraryScreen
import com.example.framesense.library.Pose
import com.example.framesense.library.PoseDetailScreen
import com.example.framesense.library.PoseFitter
import com.example.framesense.library.PoseRecorder
import com.example.framesense.library.PoseSmoother
import com.example.framesense.pose.detection.MediaPipePoseDetector
import com.example.framesense.pose.detection.toPose
import com.example.framesense.pose.overlay.PoseOutline
import com.example.framesense.ui.theme.FrameSenseTheme
import java.util.concurrent.Executors

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            FrameSenseTheme {
                CameraScreen()
            }
        }
    }
}

@Composable
fun CameraScreen() {
    val context = LocalContext.current
    var hasPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) ==
                    PackageManager.PERMISSION_GRANTED
        )
    }
    val launcher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted -> hasPermission = granted }

    LaunchedEffect(Unit) {
        if (!hasPermission) launcher.launch(Manifest.permission.CAMERA)
    }

    var livePose by remember { mutableStateOf<Pose?>(null) }
    var frameAspect by remember { mutableStateOf(0.75f) }
    var photoUri by remember { mutableStateOf<Uri?>(null) }
    var showLibrary by remember { mutableStateOf(true) }
    var showHome by remember { mutableStateOf(true) }
    var detailIndex by remember { mutableStateOf<Int?>(null) }




    if (hasPermission) {
        val imageCapture = remember { ImageCapture.Builder().build() }
        val smoother = remember { PoseSmoother() }
        val detector = remember {
            MediaPipePoseDetector(context) { result ->
                livePose = smoother.smooth(result.people.firstOrNull()?.toPose())
                frameAspect = result.imageWidth.toFloat() / result.imageHeight
            }
        }


        DisposableEffect(Unit) { onDispose { detector.close() } }
        val poses = remember { PoseRepository(context).loadAll() }
        var poseIndex by remember { mutableStateOf(0) }
        val target = poses.getOrNull(poseIndex)
        val config = LocalConfiguration.current
        val screenAspect = config.screenWidthDp.toFloat() / config.screenHeightDp
        val live = livePose
        val match = if (target != null && live != null) {
            PoseMatcher.match(target, screenAspect, live, frameAspect)
        } else null
        val isMatched = match?.matched == true
        var held by remember { mutableStateOf(false) }
        var countdown by remember { mutableStateOf<Int?>(null) }
        val haptic = LocalHapticFeedback.current

        // Back from the photo result -> try again
        BackHandler(enabled = photoUri != null) {
            photoUri = null
            held = false
        }
        // Back from pose detail -> library
        BackHandler(enabled = detailIndex != null) {
            detailIndex = null
        }
        // Back from library -> start screen
        BackHandler(enabled = !showHome && showLibrary && detailIndex == null && photoUri == null) {
            showHome = true
        }
        // Back from camera -> library
        BackHandler(enabled = !showHome && !showLibrary && photoUri == null) {
            showLibrary = true
        }


// 1) when matched, wait 1 second, then mark as held
        LaunchedEffect(isMatched) {
            if (isMatched) {
                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                delay(1000)
                held = true
            } else {
                held = false
            }
        }

// 2) when held, count 3-2-1 and take the photo
        LaunchedEffect(held) {
            if (held) {
                for (n in 3 downTo 1) {
                    countdown = n
                    delay(1000)
                }
                countdown = 0
                takePhoto(context, imageCapture) { uri ->
                    if (uri != null) {
                        photoUri = uri
                    } else {
                        Toast.makeText(context, "Photo failed", Toast.LENGTH_SHORT).show()
                    }
                }
            } else {
                countdown = null
            }
        }

        Box(modifier = Modifier.fillMaxSize()) {
            CameraPreview(
                modifier = Modifier.fillMaxSize(),
                imageCapture = imageCapture ,
                onFrame = detector::detect

            )
            target?.let { pose ->
                PoseOutline(pose = PoseFitter.fit(pose, livePose, frameAspect, screenAspect), modifier = Modifier.fillMaxSize())
            }
            livePose?.let { pose ->
                PoseOutline(
                    pose = pose,
                    modifier = Modifier.fillMaxSize(),
                    frameAspect = frameAspect,
                    matched = match?.matched == true)
                }
            countdown?.let { n ->
                Text(
                    text = if (n > 0) "$n" else "Click!",
                    fontSize = 96.sp,
                    color = Color.White,
                    modifier = Modifier.align(Alignment.Center)
                )
            }


            Text(
                text = when {
                    held -> "Held! Great"
                    isMatched -> "Hold it..."
                    match == null -> "Step into the frame"
                    match.worstJoint == null -> "Step back so your whole body is in the frame"
                    else -> "Adjust: ${match.worstJoint} (${match.worstDiff.toInt()}° off)"
                },
                color = Color.White,
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = 72.dp)
                    .background(Color.Black.copy(alpha = 0.5f), RoundedCornerShape(20.dp))
                    .padding(horizontal = 16.dp, vertical = 8.dp)
            )
            Button(
                onClick = {
                    val p = livePose
                    if (p != null) {
                        val screenPose = PoseRecorder.toScreenSpace(p, frameAspect, screenAspect)
                        val json = PoseRecorder.toJson(
                            screenPose,
                            "new-pose-${System.currentTimeMillis()}",
                            "New pose"
                        )
                        Log.d("RECORD", json)
                        Toast.makeText(context, "Pose recorded", Toast.LENGTH_SHORT).show()
                    }
                },
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(16.dp)
            ) {
                Text("Rec")
            }

            photoUri?.let { uri ->
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black.copy(alpha = 0.85f))
                ) {
                    Column(
                        modifier = Modifier.align(Alignment.Center),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text("Photo saved!", color = Color.White, fontSize = 28.sp)
                        Spacer(Modifier.height(24.dp))
                        Button(onClick = {
                            val intent = Intent(Intent.ACTION_VIEW).apply {
                                setDataAndType(uri, "image/jpeg")
                                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                            }
                            context.startActivity(intent)
                        }) { Text("View Photo") }
                        Spacer(Modifier.height(12.dp))
                        Button(onClick = {
                            photoUri = null
                            held = false
                        }) { Text("Try Again") }
                    }

                }
            }
            Button(
                onClick = { showLibrary = true },
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(16.dp)
            ) {
                Text("Library")
            }
            if (showLibrary) {
                LibraryScreen(poses = poses) { index ->
                    detailIndex = index
                }
            }

            detailIndex?.let { i ->
                poses.getOrNull(i)?.let { pose ->
                    PoseDetailScreen(
                        pose = pose,
                        onUse = {
                            poseIndex = i
                            detailIndex = null
                            showLibrary = false
                        },
                        onBack = { detailIndex = null }
                    )
                }
            }
            if (showHome) {
                HomeScreen { showHome = false }
            }
        }
    } else {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("FrameSense needs the camera to guide your pose.")
                Button(onClick = { launcher.launch(Manifest.permission.CAMERA) }) {
                    Text("Allow camera")
                }
            }
        }
    }
}

@Composable
fun CameraPreview(
    modifier: Modifier = Modifier,
    imageCapture: ImageCapture,
    onFrame: (ImageProxy) -> Unit
) {
    val context = LocalContext.current
    val lifecycleOwner = context as ComponentActivity

    AndroidView(
        modifier = modifier,
        factory = { ctx ->
            val previewView = PreviewView(ctx)
            val providerFuture = ProcessCameraProvider.getInstance(ctx)
            providerFuture.addListener({
                val provider = providerFuture.get()

                val preview = Preview.Builder().build().also {
                    it.setSurfaceProvider(previewView.surfaceProvider)
                }

                val analysis = ImageAnalysis.Builder()
                    .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                    .setOutputImageFormat(ImageAnalysis.OUTPUT_IMAGE_FORMAT_RGBA_8888)
                    .build()
                    .also { a ->
                        a.setAnalyzer(Executors.newSingleThreadExecutor()) { imageProxy ->
                            onFrame(imageProxy)
                        }
                    }

                try {
                    provider.unbindAll()
                    provider.bindToLifecycle(
                        lifecycleOwner,
                        CameraSelector.DEFAULT_FRONT_CAMERA,
                        preview,
                        analysis,
                        imageCapture
                    )
                } catch (e: Exception) {
                    e.printStackTrace()
                }
            }, ContextCompat.getMainExecutor(ctx))
            previewView
        }
    )
}
fun takePhoto(context: Context, imageCapture: ImageCapture, onDone: (Uri?) -> Unit) {
    val values = ContentValues().apply {
        put(MediaStore.MediaColumns.DISPLAY_NAME, "FrameSense_${System.currentTimeMillis()}.jpg")
        put(MediaStore.MediaColumns.MIME_TYPE, "image/jpeg")
        if (Build.VERSION.SDK_INT >= 29) {
            put(MediaStore.MediaColumns.RELATIVE_PATH, "Pictures/FrameSense")
        }
    }

    val options = ImageCapture.OutputFileOptions.Builder(
        context.contentResolver,
        MediaStore.Images.Media.EXTERNAL_CONTENT_URI,
        values
    ).build()

    imageCapture.takePicture(
        options,
        ContextCompat.getMainExecutor(context),
        object : ImageCapture.OnImageSavedCallback {
            override fun onImageSaved(output: ImageCapture.OutputFileResults) {
                onDone(output.savedUri)
            }

            override fun onError(exception: ImageCaptureException) {
                onDone(null)
            }
        }
    )
}
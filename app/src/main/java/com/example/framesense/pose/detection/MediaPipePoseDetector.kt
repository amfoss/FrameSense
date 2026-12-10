package com.example.framesense.pose.detection


import android.content.Context
import android.graphics.Bitmap
import android.graphics.Matrix
import android.os.SystemClock
import android.util.Log
import androidx.camera.core.ImageProxy
import com.google.mediapipe.framework.image.BitmapImageBuilder
import com.google.mediapipe.tasks.core.BaseOptions
import com.google.mediapipe.tasks.vision.core.RunningMode
import com.google.mediapipe.tasks.vision.poselandmarker.PoseLandmarker
import com.google.mediapipe.tasks.vision.poselandmarker.PoseLandmarkerResult

class MediaPipePoseDetector(
    context: Context,
    private val onResult: (PoseResult) -> Unit
) : PoseDetector {

    private val landmarker: PoseLandmarker

    init {
        val baseOptions = BaseOptions.builder()
            .setModelAssetPath("pose_landmarker_lite.task")
            .build()

        val options = PoseLandmarker.PoseLandmarkerOptions.builder()
            .setBaseOptions(baseOptions)
            .setRunningMode(RunningMode.LIVE_STREAM)
            .setNumPoses(1)
            .setResultListener { result, input -> handleResult(result, input.width, input.height) }
            .setErrorListener { e -> Log.e("PoseDetector", "MediaPipe error", e) }
            .build()

        landmarker = PoseLandmarker.createFromOptions(context, options)
    }

    override fun detect(imageProxy: ImageProxy) {
        val frameTime = SystemClock.uptimeMillis()
        val rotation = imageProxy.imageInfo.rotationDegrees.toFloat()

        val bitmap = Bitmap.createBitmap(
            imageProxy.width, imageProxy.height, Bitmap.Config.ARGB_8888
        )
        imageProxy.use { bitmap.copyPixelsFromBuffer(it.planes[0].buffer) }

        // Turn the frame upright and mirror it, like the front-camera preview
        val matrix = Matrix().apply {
            postRotate(rotation)
            postScale(-1f, 1f)
        }
        val upright = Bitmap.createBitmap(
            bitmap, 0, 0, bitmap.width, bitmap.height, matrix, true
        )

        landmarker.detectAsync(BitmapImageBuilder(upright).build(), frameTime)
    }

    private fun handleResult(result: PoseLandmarkerResult, width: Int, height: Int) {
        val people = result.landmarks().map { person ->
            person.map { lm -> Landmark(lm.x(), lm.y(), lm.visibility().orElse(0f)) }
        }
        onResult(PoseResult(people, result.timestampMs(), width, height))
    }

    override fun close() {
        landmarker.close()
    }
}
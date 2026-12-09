package com.example.framesense.pose.detection


import androidx.camera.core.ImageProxy

interface PoseDetector{
    fun detect(imageProxy: ImageProxy)
    fun close()
}
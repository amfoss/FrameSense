package com.example.framesense.pose.detection


data class Landmark(val x: Float, val y: Float, val visibility: Float)

data class PoseResult(
    val people: List<List<Landmark>>,
    val timestampMs: Long,
    val imageWidth: Int,
    val imageHeight: Int
)
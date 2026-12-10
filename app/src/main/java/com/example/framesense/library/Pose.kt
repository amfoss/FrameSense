package com.example.framesense.library


data class PosePoint(val x: Float, val y: Float)

data class Pose(
    val id: String,
    val name: String,
    val points: Map<String, PosePoint>,
    val tip: String = "",
    val people: String = "solo",
    val style: String = "",
    val places: List<String> = emptyList()
)

// "left" and "right" mean the side of the screen for now.
val casualStand = Pose(
    id = "standing-casual-01",
    name = "Casual stand",
    points = mapOf(
        "nose" to PosePoint(0.50f, 0.20f),
        "leftShoulder" to PosePoint(0.40f, 0.32f),
        "rightShoulder" to PosePoint(0.60f, 0.32f),
        "leftElbow" to PosePoint(0.32f, 0.45f),
        "rightElbow" to PosePoint(0.72f, 0.46f),
        "leftWrist" to PosePoint(0.30f, 0.58f),
        "rightWrist" to PosePoint(0.60f, 0.57f),
        "leftHip" to PosePoint(0.44f, 0.58f),
        "rightHip" to PosePoint(0.56f, 0.58f),
        "leftKnee" to PosePoint(0.43f, 0.76f),
        "rightKnee" to PosePoint(0.57f, 0.76f),
        "leftAnkle" to PosePoint(0.42f, 0.93f),
        "rightAnkle" to PosePoint(0.58f, 0.93f)
    )
)
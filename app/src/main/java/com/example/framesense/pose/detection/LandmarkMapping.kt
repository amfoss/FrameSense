package com.example.framesense.pose.detection


import com.example.framesense.library.Pose
import com.example.framesense.library.PosePoint

fun List<Landmark>.toPose(): Pose? {
    if (size < 33) return null
    fun p(i: Int) = PosePoint(this[i].x, this[i].y)

    return Pose(
        id = "live",
        name = "Live",
        points = mapOf(
            "nose" to p(0),
            "leftShoulder" to p(11),
            "rightShoulder" to p(12),
            "leftElbow" to p(13),
            "rightElbow" to p(14),
            "leftWrist" to p(15),
            "rightWrist" to p(16),
            "leftHip" to p(23),
            "rightHip" to p(24),
            "leftKnee" to p(25),
            "rightKnee" to p(26),
            "leftAnkle" to p(27),
            "rightAnkle" to p(28)
        )
    )
}
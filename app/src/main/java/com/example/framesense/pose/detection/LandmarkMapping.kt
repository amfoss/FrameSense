package com.example.framesense.pose.detection

import com.example.framesense.library.Pose
import com.example.framesense.library.PosePoint

// Joint name -> landmark number in MediaPipe's list of 33 points
private val jointIndexes = mapOf(
    "nose" to 0,
    "leftShoulder" to 11,
    "rightShoulder" to 12,
    "leftElbow" to 13,
    "rightElbow" to 14,
    "leftWrist" to 15,
    "rightWrist" to 16,
    "leftHip" to 23,
    "rightHip" to 24,
    "leftKnee" to 25,
    "rightKnee" to 26,
    "leftAnkle" to 27,
    "rightAnkle" to 28
)

fun List<Landmark>.toPose(): Pose? {
    if (size < 33) return null

    // Keep only joints that are inside the camera picture.
    // A joint at the edge is probably cut off, so we don't trust it.
    val visible = HashMap<String, PosePoint>()
    for ((name, index) in jointIndexes) {
        val l = this[index]
        val inside = l.x in 0.02f..0.98f && l.y in 0.02f..0.98f
        if (inside) visible[name] = PosePoint(l.x, l.y)
    }
    return Pose(id = "live", name = "Live", points = visible)
}
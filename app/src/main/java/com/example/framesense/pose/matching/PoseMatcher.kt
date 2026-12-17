package com.example.framesense.pose.matching

import com.example.framesense.library.Pose
import kotlin.math.abs
import kotlin.math.atan2

// Each joint: the point before it, the joint itself, the point after it
private val joints = mapOf(
    "leftElbow" to Triple("leftShoulder", "leftElbow", "leftWrist"),
    "rightElbow" to Triple("rightShoulder", "rightElbow", "rightWrist"),
    "leftShoulder" to Triple("leftElbow", "leftShoulder", "leftHip"),
    "rightShoulder" to Triple("rightElbow", "rightShoulder", "rightHip"),
    "leftHip" to Triple("leftShoulder", "leftHip", "leftKnee"),
    "rightHip" to Triple("rightShoulder", "rightHip", "rightKnee"),
    "leftKnee" to Triple("leftHip", "leftKnee", "leftAnkle"),
    "rightKnee" to Triple("rightHip", "rightKnee", "rightAnkle")
)

data class MatchResult(
    val matched: Boolean,
    val worstJoint: String?,
    val worstDiff: Float
)

object PoseMatcher {

    fun match(
        target: Pose,
        targetAspect: Float,
        live: Pose,
        liveAspect: Float,
        tolerance: Float = 25f
    ): MatchResult {
        var worstJoint: String? = null
        var worst = 0f
        var compared = 0

        for ((name, parts) in joints) {
            // Skip joints we can't see on you or on the pose
            if (!hasAll(target, parts) || !hasAll(live, parts)) continue
            compared++
            val diff = abs(angle(target, parts, targetAspect) - angle(live, parts, liveAspect))
            if (diff > worst) {
                worst = diff
                worstJoint = name
            }
        }
        // Too little of you is visible to judge the pose
        if (compared < 6) return MatchResult(false, null, 0f)
        return MatchResult(worst <= tolerance, worstJoint, worst)
    }

    private fun hasAll(pose: Pose, parts: Triple<String, String, String>): Boolean {
        return pose.points.containsKey(parts.first) &&
                pose.points.containsKey(parts.second) &&
                pose.points.containsKey(parts.third)
    }

    // The angle at the middle point, in degrees. The aspect fixes the
    // stretching caused by x and y being measured in different units.
    private fun angle(pose: Pose, parts: Triple<String, String, String>, aspect: Float): Float {
        val a = pose.points.getValue(parts.first)
        val b = pose.points.getValue(parts.second)
        val c = pose.points.getValue(parts.third)

        val v1x = (a.x - b.x) * aspect
        val v1y = a.y - b.y
        val v2x = (c.x - b.x) * aspect
        val v2y = c.y - b.y

        var degrees = abs(
            Math.toDegrees((atan2(v2y, v2x) - atan2(v1y, v1x)).toDouble())
        )
        if (degrees > 180.0) degrees = 360.0 - degrees
        return degrees.toFloat()
    }
}
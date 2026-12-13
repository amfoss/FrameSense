package com.example.framesense.suggestion

import com.example.framesense.library.Pose

data class SceneContext(
    val place: String? = null,    // "beach", "cafe", "park" ...
    val people: String = "solo",  // "solo", "couple", "group"
    val style: String? = null     // "fun", "casual" ...
)

object SuggestionEngine {

    fun rank(poses: List<Pose>, context: SceneContext): List<Pose> =
        poses
            .map { pose -> pose to score(pose, context) }
            .sortedByDescending { it.second }
            .map { it.first }

    private fun score(pose: Pose, context: SceneContext): Int {
        var score = 0
        if (pose.people.equals(context.people, ignoreCase = true)) score += 4
        if (context.place != null) {
            if (context.place in pose.places) score += 3
            else if ("any" in pose.places) score += 1
        }
        if (context.style != null && pose.style.equals(context.style, ignoreCase = true)) score += 2
        return score
    }
}
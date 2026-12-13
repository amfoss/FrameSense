package com.example.framesense.library

import org.json.JSONArray
import org.json.JSONObject

object PoseRecorder {

    // Live points are in camera-picture space. Library poses are in screen space.
    // This converts one into the other (same crop maths as the outline).
    fun toScreenSpace(live: Pose, frameAspect: Float, screenAspect: Float): Pose {
        val newPoints = live.points.mapValues { (_, p) ->
            if (frameAspect > screenAspect) {
                val visible = screenAspect / frameAspect
                val offset = (1f - visible) / 2f
                PosePoint((p.x - offset) / visible, p.y)
            } else {
                val visible = frameAspect / screenAspect
                val offset = (1f - visible) / 2f
                PosePoint(p.x, (p.y - offset) / visible)
            }
        }
        return live.copy(points = newPoints)
    }

    fun toJson(pose: Pose, id: String, name: String): String {
        val points = JSONObject()
        pose.points.forEach { (joint, p) ->
            points.put(joint, JSONObject().put("x", p.x.toDouble()).put("y", p.y.toDouble()))
        }
        val tags = JSONObject()
            .put("people", "solo")
            .put("style", "casual")
            .put("place", JSONArray().put("any"))

        return JSONObject()
            .put("id", id)
            .put("name", name)
            .put("tip", "")
            .put("tags", tags)
            .put("points", points)
            .toString()
    }
}
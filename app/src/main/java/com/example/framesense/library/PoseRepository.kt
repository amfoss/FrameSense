package com.example.framesense.library

import android.content.Context
import org.json.JSONObject

class PoseRepository(private val context: Context) {

    fun loadAll(): List<Pose> {
        val files = context.assets.list("poses") ?: return emptyList()
        return files
            .filter { it.endsWith(".json") }
            .map { name -> parse(readAsset("poses/$name")) }
    }

    private fun readAsset(path: String): String =
        context.assets.open(path).bufferedReader().use { it.readText() }

    private fun parse(text: String): Pose {
        val json = JSONObject(text)

        val pointsJson = json.getJSONObject("points")
        val points = mutableMapOf<String, PosePoint>()
        for (key in pointsJson.keys()) {
            val p = pointsJson.getJSONObject(key)
            points[key] = PosePoint(p.getDouble("x").toFloat(), p.getDouble("y").toFloat())
        }

        val tags = json.optJSONObject("tags")
        val places = mutableListOf<String>()
        tags?.optJSONArray("place")?.let { arr ->
            for (i in 0 until arr.length()) places.add(arr.getString(i))
        }

        return Pose(
            id = json.getString("id"),
            name = json.getString("name"),
            points = points,
            tip = json.optString("tip", ""),
            people = tags?.optString("people", "solo") ?: "solo",
            style = tags?.optString("style", "") ?: "",
            places = places
        )
    }
}
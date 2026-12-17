package com.example.framesense.library


// Makes the live pose steadier by mixing each new frame with the previous one.
class PoseSmoother(private val alpha: Float = 0.5f) {

    private var previous: Pose? = null

    fun smooth(newPose: Pose?): Pose? {
        // Nobody in the frame -> forget the old pose
        if (newPose == null) {
            previous = null
            return null
        }
        val old = previous
        if (old == null) {
            previous = newPose
            return newPose
        }
        val blended = newPose.points.mapValues { (name, p) ->
            val o = old.points[name]
            if (o == null) p
            else PosePoint(
                x = o.x + (p.x - o.x) * alpha,
                y = o.y + (p.y - o.y) * alpha
            )
        }
        val result = newPose.copy(points = blended)
        previous = result
        return result
    }
}
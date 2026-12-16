package com.example.framesense.library

object PoseFitter {

    // Resizes and moves the target pose so it fits the person's body.
    // If we can't see the person properly, it returns the pose unchanged.
    fun fit(
        target: Pose,
        live: Pose?,
        frameAspect: Float,
        screenAspect: Float
    ): Pose {
        if (live == null) return target

        // Put the live pose into the same space as the target pose
        val me = PoseRecorder.toScreenSpace(live, frameAspect, screenAspect)

        val targetNose = target.points["nose"] ?: return target
        val targetLHip = target.points["leftHip"] ?: return target
        val targetRHip = target.points["rightHip"] ?: return target
        val meNose = me.points["nose"] ?: return target
        val meLHip = me.points["leftHip"] ?: return target
        val meRHip = me.points["rightHip"] ?: return target

        // Body size = distance from nose down to the middle of the hips
        val targetHipY = (targetLHip.y + targetRHip.y) / 2f
        val meHipY = (meLHip.y + meRHip.y) / 2f
        val targetSize = targetHipY - targetNose.y
        val meSize = meHipY - meNose.y
        if (targetSize <= 0.01f || meSize <= 0.01f) return target

        // How much bigger or smaller to make the outline (kept in a safe range)
        val scale = (meSize / targetSize).coerceIn(0.5f, 1.5f)

        // Anchor: the nose of the target lands on your nose
        val moved = target.points.mapValues { (_, p) ->
            PosePoint(
                x = meNose.x + (p.x - targetNose.x) * scale,
                y = meNose.y + (p.y - targetNose.y) * scale
            )
        }
        return target.copy(points = moved)
    }
}


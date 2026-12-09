package com.example.framesense.pose.overlay


import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp
import com.example.framesense.library.Pose

private val limbBones = listOf(
    "leftShoulder" to "leftElbow",
    "leftElbow" to "leftWrist",
    "rightShoulder" to "rightElbow",
    "rightElbow" to "rightWrist",
    "leftHip" to "leftKnee",
    "leftKnee" to "leftAnkle",
    "rightHip" to "rightKnee",
    "rightKnee" to "rightAnkle"
)

private val White = Color.White.copy(alpha = 0.9f)
private val Green = Color(0xFF4ADE80)

@Composable
fun PoseOutline(
    pose: Pose,
    modifier: Modifier = Modifier,
    matched: Boolean = false
) {
    val color = if (matched) Green else White

    Canvas(
        modifier = modifier.graphicsLayer(
            compositingStrategy = CompositingStrategy.Offscreen
        )
    ) {
        val limb = size.width * 0.07f
        val head = limb * 0.9f
        val ring = 3.dp.toPx()

        if (matched) {
            drawBody(pose, color.copy(alpha = 0.25f), limb + 16.dp.toPx(), head + 8.dp.toPx())
        }
        drawBody(pose, color, limb, head)
        drawBody(pose, Color.Black, limb - 2 * ring, head - ring, BlendMode.Clear)
    }
}

private fun DrawScope.drawBody(
    pose: Pose,
    color: Color,
    limb: Float,
    headRadius: Float,
    blendMode: BlendMode = BlendMode.SrcOver
) {
    fun at(name: String): Offset {
        val p = pose.points.getValue(name)
        return Offset(p.x * size.width, p.y * size.height)
    }

    for ((a, b) in limbBones) {
        drawLine(
            color = color,
            start = at(a),
            end = at(b),
            strokeWidth = limb,
            cap = StrokeCap.Round,
            blendMode = blendMode
        )
    }

    val torso = Path().apply {
        moveTo(at("leftShoulder").x, at("leftShoulder").y)
        lineTo(at("rightShoulder").x, at("rightShoulder").y)
        lineTo(at("rightHip").x, at("rightHip").y)
        lineTo(at("leftHip").x, at("leftHip").y)
        close()
    }
    drawPath(torso, color, blendMode = blendMode)
    drawPath(
        torso, color,
        style = Stroke(width = limb, join = StrokeJoin.Round),
        blendMode = blendMode
    )

    drawCircle(color, radius = headRadius, center = at("nose"), blendMode = blendMode)
}
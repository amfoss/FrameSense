package com.example.framesense.pose.overlay

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.geometry.lerp
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp
import com.example.framesense.library.Pose

private val White = Color.White.copy(alpha = 0.9f)
private val Green = Color(0xFF4ADE80)

@Composable
fun PoseOutline(
    pose: Pose,
    modifier: Modifier = Modifier,
    matched: Boolean = false,
    frameAspect: Float? = null
) {
    val color = if (matched) Green else White
    // If some joints are not visible, don't draw a broken body
    if (pose.points.size < 13) return

    Canvas(
        modifier = modifier.graphicsLayer(
            compositingStrategy = CompositingStrategy.Offscreen
        )
    ) {
        val ring = 3.dp.toPx()

        // 1) soft glow when matched
        if (matched) {
            drawBody(pose, color.copy(alpha = 0.25f), 8.dp.toPx(), frameAspect)
        }
        // 2) solid mannequin shape
        drawBody(pose, color, 0f, frameAspect)
        // 3) cut out the inside, leaving a hollow outline
        drawBody(pose, Color.Black, -ring, frameAspect, BlendMode.Clear)
    }
}

private fun DrawScope.drawBody(
    pose: Pose,
    color: Color,
    grow: Float,
    frameAspect: Float?,
    blendMode: BlendMode = BlendMode.SrcOver
) {
    fun at(name: String): Offset {
        val p = pose.points.getValue(name)
        if (frameAspect == null) {
            return Offset(p.x * size.width, p.y * size.height)
        }
        // The camera picture fills the screen and is cropped in the middle.
        val scale = maxOf(size.width / frameAspect, size.height)
        val shownW = frameAspect * scale
        val shownH = scale
        val offX = (size.width - shownW) / 2f
        val offY = (size.height - shownH) / 2f
        return Offset(p.x * shownW + offX, p.y * shownH + offY)
    }

    val nose = at("nose")
    val ls = at("leftShoulder")
    val rs = at("rightShoulder")
    val le = at("leftElbow")
    val re = at("rightElbow")
    val lw = at("leftWrist")
    val rw = at("rightWrist")
    val lh = at("leftHip")
    val rh = at("rightHip")
    val lk = at("leftKnee")
    val rk = at("rightKnee")
    val la = at("leftAnkle")
    val ra = at("rightAnkle")

    // All sizes come from the figure's height, so it scales with the pose.
    val ankleY = (la.y + ra.y) / 2f
    val u = (ankleY - nose.y).coerceAtLeast(1f) * 0.045f

    // A limb that is thicker at one end: a four-sided shape plus a round cap on each end.
    fun limb(a: Offset, ar: Float, b: Offset, br: Float) {
        val r1 = (ar * u + grow).coerceAtLeast(1f)
        val r2 = (br * u + grow).coerceAtLeast(1f)
        val d = b - a
        val len = d.getDistance()
        if (len > 0.5f) {
            val nx = -d.y / len
            val ny = d.x / len
            val path = Path().apply {
                moveTo(a.x + nx * r1, a.y + ny * r1)
                lineTo(b.x + nx * r2, b.y + ny * r2)
                lineTo(b.x - nx * r2, b.y - ny * r2)
                lineTo(a.x - nx * r1, a.y - ny * r1)
                close()
            }
            drawPath(path, color, blendMode = blendMode)
        }
        drawCircle(color, r1, a, blendMode = blendMode)
        drawCircle(color, r2, b, blendMode = blendMode)
    }

    // A point a little further along the direction from a to b (for hands and feet).
    fun beyond(a: Offset, b: Offset, dist: Float): Offset {
        val d = b - a
        val len = d.getDistance()
        return if (len < 0.5f) b else b + d * (dist / len)
    }

    // Torso with a waist
    val shoulderMid = lerp(ls, rs, 0.5f)
    val hipMid = lerp(lh, rh, 0.5f)
    val waistCenter = lerp(shoulderMid, hipMid, 0.55f)
    val waistL = lerp(lerp(ls, lh, 0.55f), waistCenter, 0.15f)
    val waistR = lerp(lerp(rs, rh, 0.55f), waistCenter, 0.15f)
    val torso = Path().apply {
        moveTo(ls.x, ls.y)
        lineTo(rs.x, rs.y)
        lineTo(waistR.x, waistR.y)
        lineTo(rh.x, rh.y)
        lineTo(lh.x, lh.y)
        lineTo(waistL.x, waistL.y)
        close()
    }
    drawPath(torso, color, blendMode = blendMode)
    drawPath(
        torso, color,
        style = Stroke(width = (1.4f * u + 2 * grow).coerceAtLeast(2f), join = StrokeJoin.Round),
        blendMode = blendMode
    )

    // Head and neck
    val headCenter = Offset(nose.x, nose.y - 0.4f * u)
    val headRx = 1.5f * u + grow
    val headRy = 1.9f * u + grow
    drawOval(
        color = color,
        topLeft = Offset(headCenter.x - headRx, headCenter.y - headRy),
        size = Size(2 * headRx, 2 * headRy),
        blendMode = blendMode
    )
    limb(shoulderMid, 0.6f, Offset(headCenter.x, headCenter.y + 1.2f * u), 0.55f)

    // Arms and hands
    limb(ls, 0.95f, le, 0.75f)
    limb(le, 0.75f, lw, 0.55f)
    limb(lw, 0.5f, beyond(le, lw, 1.0f * u), 0.45f)
    limb(rs, 0.95f, re, 0.75f)
    limb(re, 0.75f, rw, 0.55f)
    limb(rw, 0.5f, beyond(re, rw, 1.0f * u), 0.45f)

    // Legs and feet
    limb(lh, 1.25f, lk, 0.95f)
    limb(lk, 0.95f, la, 0.65f)
    limb(la, 0.65f, beyond(lk, la, 1.0f * u), 0.6f)
    limb(rh, 1.25f, rk, 0.95f)
    limb(rk, 0.95f, ra, 0.65f)
    limb(ra, 0.65f, beyond(rk, ra, 1.0f * u), 0.6f)
}
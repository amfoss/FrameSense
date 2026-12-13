package com.example.framesense


import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun HomeScreen(onStart: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF1A1426))
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        // placeholder logo, drawn in code
        Canvas(modifier = Modifier.size(140.dp)) {
            val w = size.width
            val h = size.height
            val line = 7.dp.toPx()
            val purple = Color(0xFF7C4DFF)

            // camera body
            drawRoundRect(
                color = purple,
                topLeft = Offset(w * 0.10f, h * 0.28f),
                size = Size(w * 0.80f, h * 0.52f),
                cornerRadius = CornerRadius(w * 0.10f),
                style = Stroke(width = line)
            )
            // top bump
            drawRoundRect(
                color = purple,
                topLeft = Offset(w * 0.36f, h * 0.16f),
                size = Size(w * 0.28f, h * 0.12f),
                cornerRadius = CornerRadius(w * 0.04f),
                style = Stroke(width = line)
            )
            // lens
            drawCircle(
                color = purple,
                radius = w * 0.16f,
                center = Offset(w / 2, h * 0.54f),
                style = Stroke(width = line)
            )
        }

        Spacer(Modifier.height(24.dp))
        Text("FrameSense", color = Color.White, fontSize = 36.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(8.dp))
        Text("Pose. Match. Capture.", color = Color(0xFFCCC2E0), fontSize = 16.sp)
        Spacer(Modifier.height(40.dp))
        Button(onClick = onStart) {
            Text("Start", fontSize = 18.sp)
        }
    }
}
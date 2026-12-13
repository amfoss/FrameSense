package com.example.framesense.library


import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.framesense.pose.overlay.PoseOutline

@Composable
fun PoseDetailScreen(pose: Pose, onUse: () -> Unit, onBack: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF1A1426))
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        TextButton(onClick = onBack, modifier = Modifier.align(Alignment.Start)) {
            Text("Back", color = Color.White)
        }

        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentAlignment = Alignment.Center
        ) {
            PoseOutline(
                pose = pose,
                modifier = Modifier
                    .fillMaxHeight()
                    .aspectRatio(0.46f)
            )
        }

        Text(
            text = pose.name,
            color = Color.White,
            fontSize = 24.sp,
            modifier = Modifier.padding(top = 12.dp)
        )
        if (pose.tip.isNotEmpty()) {
            Text(
                text = "Tip: " + pose.tip,
                color = Color(0xFFCCC2E0),
                modifier = Modifier.padding(top = 4.dp)
            )
        }
        Button(
            onClick = onUse,
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 16.dp)
        ) {
            Text("Use This Pose")
        }
    }
}
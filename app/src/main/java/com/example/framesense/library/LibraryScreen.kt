package com.example.framesense.library

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.framesense.pose.overlay.PoseOutline
import com.example.framesense.suggestion.SceneContext
import com.example.framesense.suggestion.SuggestionEngine

@Composable
fun LibraryScreen(poses: List<Pose>, onPick: (Int) -> Unit) {
    val places = listOf("Any", "Beach", "Park", "Cafe", "Street", "Home")
    val peopleOptions = listOf("Solo", "Couple", "Group")
    var place by remember { mutableStateOf("Any") }
    var people by remember { mutableStateOf("Solo") }

    val context = SceneContext(
        place = if (place == "Any") null else place.lowercase(),
        people = people.lowercase()
    )
    val suggested = SuggestionEngine.rank(poses, context).take(4)

    LazyVerticalGrid(
        columns = GridCells.Fixed(2),
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF1A1426))
            .statusBarsPadding()
            .padding(12.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item(span = { GridItemSpan(maxLineSpan) }) {
            Text("Where are you?", color = Color.White, fontSize = 18.sp)
        }
        item(span = { GridItemSpan(maxLineSpan) }) {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(places) { p ->
                    Chip(p, p == place) { place = p }
                }
            }
        }
        item(span = { GridItemSpan(maxLineSpan) }) {
            Text("Who is in the photo?", color = Color.White, fontSize = 18.sp)
        }
        item(span = { GridItemSpan(maxLineSpan) }) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                peopleOptions.forEach { p ->
                    Chip(p, p == people) { people = p }
                }
            }
        }

        item(span = { GridItemSpan(maxLineSpan) }) {
            Text("Suggested for you", color = Color.White, fontSize = 20.sp)
        }
        items(suggested) { pose ->
            PoseTile(pose) { onPick(poses.indexOf(pose)) }
        }

        item(span = { GridItemSpan(maxLineSpan) }) {
            Text("All poses", color = Color.White, fontSize = 20.sp)
        }
        items(poses) { pose ->
            PoseTile(pose) { onPick(poses.indexOf(pose)) }
        }
    }
}

@Composable
private fun Chip(label: String, selected: Boolean, onClick: () -> Unit) {
    Text(
        text = label,
        color = Color.White,
        modifier = Modifier
            .background(
                if (selected) Color(0xFF7C4DFF) else Color(0xFF2A2140),
                RoundedCornerShape(20.dp)
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 8.dp)
    )
}

@Composable
private fun PoseTile(pose: Pose, onClick: () -> Unit) {
    Column(
        modifier = Modifier
            .background(Color(0xFF2A2140), RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .padding(8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        PoseOutline(
            pose = pose,
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(0.46f)
        )
        Text(
            text = pose.name,
            color = Color.White,
            modifier = Modifier.padding(top = 8.dp)
        )
    }
}
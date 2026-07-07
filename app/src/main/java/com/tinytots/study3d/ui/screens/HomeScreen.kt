package com.tinytots.study3d.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tinytots.study3d.gl.MascotScene3D
import com.tinytots.study3d.navigation.Routes
import com.tinytots.study3d.speech.rememberTtsManager
import com.tinytots.study3d.ui.components.BigTile
import com.tinytots.study3d.ui.theme.BerryPink
import com.tinytots.study3d.ui.theme.CreamBackground
import com.tinytots.study3d.ui.theme.DeepBlue
import com.tinytots.study3d.ui.theme.LeafGreen
import com.tinytots.study3d.ui.theme.SkyBlue
import com.tinytots.study3d.ui.theme.SunYellow
import com.tinytots.study3d.ui.theme.TangerineOrange

private data class HomeTile(val emoji: String, val label: String, val color: androidx.compose.ui.graphics.Color, val route: String)

@Composable
fun HomeScreen(onNavigate: (String) -> Unit, onOpenParentGate: () -> Unit) {
    val tts = rememberTtsManager()
    val tiles = listOf(
        HomeTile("🧊", "Shapes", SkyBlue, Routes.SHAPES),
        HomeTile("🔢", "Numbers", TangerineOrange, Routes.NUMBERS),
        HomeTile("🔤", "Alphabet", LeafGreen, Routes.ALPHABET),
        HomeTile("🎨", "Colors", BerryPink, Routes.COLORS),
        HomeTile("🐾", "Animals", SunYellow, Routes.ANIMALS),
        HomeTile("🏆", "My Stars", DeepBlue, Routes.PROGRESS)
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(CreamBackground)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                MascotScene3D(modifier = Modifier.size(90.dp))
                Column(modifier = Modifier.padding(start = 8.dp)) {
                    Text(
                        text = "TinyTots 3D",
                        style = MaterialTheme.typography.headlineMedium,
                        color = DeepBlue,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Text(text = "Pick something fun to learn!", color = DeepBlue, fontSize = 16.sp)
                }
            }
            Text(
                text = "⚙️",
                fontSize = 28.sp,
                modifier = Modifier
                    .padding(4.dp)
                    .size(44.dp)
                    .clickable(onClick = onOpenParentGate)
            )
        }

        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            contentPadding = PaddingValues(16.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            items(tiles) { tile ->
                BigTile(
                    emoji = tile.emoji,
                    label = tile.label,
                    color = tile.color,
                    onClick = {
                        tts.speak(tile.label)
                        onNavigate(tile.route)
                    }
                )
            }
        }
    }
}

package com.tinytots.study3d.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.tinytots.study3d.audio.rememberFeedbackSounds
import com.tinytots.study3d.data.LessonModule
import com.tinytots.study3d.data.ProgressStore
import com.tinytots.study3d.data.colorItems
import com.tinytots.study3d.speech.rememberTtsManager
import com.tinytots.study3d.ui.components.LessonScaffold
import com.tinytots.study3d.ui.components.StarBurst
import com.tinytots.study3d.ui.theme.BerryPink
import kotlinx.coroutines.launch

/** Colors get a bespoke screen (rather than the generic emoji grid) so kids see real color swatches. */
@Composable
fun ColorsScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    val progressStore = remember { ProgressStore(context) }
    val tts = rememberTtsManager()
    val sounds = rememberFeedbackSounds()
    val stars by progressStore.starsFor(LessonModule.COLORS).collectAsStateWithLifecycle(initialValue = 0)
    val scope = rememberCoroutineScope()

    var visited by remember { mutableStateOf(setOf<Int>()) }
    var showStar by remember { mutableStateOf(false) }

    LessonScaffold(title = "Colors", accentColor = BerryPink, stars = stars, onBack = onBack) {
        Box(modifier = Modifier.fillMaxSize()) {
            LazyVerticalGrid(
                columns = GridCells.Adaptive(minSize = 120.dp),
                contentPadding = PaddingValues(16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                itemsIndexed(colorItems) { index, item ->
                    val swatch = Color(item.hex)
                    val isVisited = visited.contains(index)
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .aspectRatio(1f)
                            .clip(RoundedCornerShape(24.dp))
                            .background(swatch)
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null,
                                onClick = {
                                    tts.speak(item.name)
                                    sounds.playTap()
                                    val next = visited + index
                                    visited = next
                                    if (next.size == colorItems.size) {
                                        showStar = true
                                        scope.launch { progressStore.addStar(LessonModule.COLORS) }
                                    }
                                }
                            )
                            .padding(8.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Text(text = item.emoji, fontSize = 34.sp)
                        Text(
                            text = if (isVisited) "${item.name} ✓" else item.name,
                            color = Color.White,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 18.sp
                        )
                    }
                }
            }
            StarBurst(visible = showStar, onFinished = {
                showStar = false
                visited = emptySet()
            })
        }
    }
}

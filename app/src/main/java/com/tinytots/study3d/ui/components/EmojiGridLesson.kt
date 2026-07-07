package com.tinytots.study3d.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import com.tinytots.study3d.speech.rememberTtsManager
import kotlinx.coroutines.launch

/**
 * Shared lesson layout for a grid of tappable emoji tiles (used by Numbers, Alphabet,
 * Colors and Animals). Tapping speaks the item aloud; visiting every item in the
 * lesson once awards a star and the grid resets so kids can repeat it and earn more.
 */
@Composable
fun <T> EmojiGridLesson(
    items: List<T>,
    emojiOf: (T) -> String,
    labelOf: (T) -> String,
    speechOf: (T) -> String,
    accentColor: Color,
    module: LessonModule,
    title: String,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val progressStore = remember { ProgressStore(context) }
    val tts = rememberTtsManager()
    val sounds = rememberFeedbackSounds()
    val stars by progressStore.starsFor(module).collectAsStateWithLifecycle(initialValue = 0)
    val scope = rememberCoroutineScope()

    var visited by remember(module) { mutableStateOf(setOf<Int>()) }
    var showStar by remember(module) { mutableStateOf(false) }

    LessonScaffold(title = title, accentColor = accentColor, stars = stars, onBack = onBack) {
        Box(modifier = Modifier.fillMaxSize()) {
            LazyVerticalGrid(
                columns = GridCells.Adaptive(minSize = 120.dp),
                contentPadding = androidx.compose.foundation.layout.PaddingValues(16.dp),
                horizontalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(12.dp),
                verticalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                itemsIndexed(items) { index, item ->
                    val isVisited = visited.contains(index)
                    LessonItemTile(
                        emoji = emojiOf(item),
                        label = labelOf(item),
                        accentColor = accentColor,
                        highlighted = isVisited,
                        onClick = {
                            tts.speak(speechOf(item))
                            sounds.playTap()
                            val next = visited + index
                            visited = next
                            if (next.size == items.size) {
                                showStar = true
                                scope.launch { progressStore.addStar(module) }
                            }
                        }
                    )
                }
            }
            StarBurst(visible = showStar, onFinished = {
                showStar = false
                visited = emptySet()
            })
        }
    }
}

@Composable
private fun LessonItemTile(
    emoji: String,
    label: String,
    accentColor: Color,
    highlighted: Boolean,
    onClick: () -> Unit
) {
    val background = if (highlighted) accentColor else Color.White
    val textColor = if (highlighted) Color.White else accentColor
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .aspectRatio(1f)
            .clip(RoundedCornerShape(24.dp))
            .background(background)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onClick
            )
            .padding(8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = androidx.compose.foundation.layout.Arrangement.Center
    ) {
        Text(text = emoji, fontSize = 44.sp)
        Text(text = label, color = textColor, fontWeight = FontWeight.Bold, fontSize = 16.sp)
    }
}

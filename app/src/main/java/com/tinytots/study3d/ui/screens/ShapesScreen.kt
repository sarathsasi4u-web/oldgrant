package com.tinytots.study3d.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.weight
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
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
import com.tinytots.study3d.gl.KID_COLOR_NAMES
import com.tinytots.study3d.gl.ShapeKind
import com.tinytots.study3d.gl.ShapeScene3D
import com.tinytots.study3d.gl.ShapeSceneState
import com.tinytots.study3d.speech.rememberTtsManager
import com.tinytots.study3d.ui.components.LessonScaffold
import com.tinytots.study3d.ui.components.StarBurst
import com.tinytots.study3d.ui.theme.DeepBlue
import com.tinytots.study3d.ui.theme.SkyBlue
import kotlinx.coroutines.launch

/**
 * Real 3D shapes, rendered with our own cel-shaded OpenGL engine. Tap the shape
 * to cycle its color, tap the row below to switch shapes and hear their name.
 */
@Composable
fun ShapesScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    val progressStore = remember { ProgressStore(context) }
    val tts = rememberTtsManager()
    val sounds = rememberFeedbackSounds()
    val stars by progressStore.starsFor(LessonModule.SHAPES).collectAsStateWithLifecycle(initialValue = 0)
    val scope = rememberCoroutineScope()

    val shapes = remember { ShapeKind.values().toList() }
    var shapeIndex by remember { mutableIntStateOf(0) }
    val currentShape = shapes[shapeIndex]
    val sceneState = remember(currentShape) { ShapeSceneState(currentShape) }

    var visited by remember { mutableStateOf(setOf<Int>()) }
    var showStar by remember { mutableStateOf(false) }

    fun selectShape(index: Int) {
        shapeIndex = index
        tts.speak(shapes[index].displayName)
        val next = visited + index
        visited = next
        if (next.size == shapes.size) {
            showStar = true
            scope.launch { progressStore.addStar(LessonModule.SHAPES) }
        }
    }

    LessonScaffold(title = "Shapes", accentColor = SkyBlue, stars = stars, onBack = onBack) {
        Column(modifier = Modifier.weight(1f).fillMaxWidth()) {
            Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                ShapeScene3D(
                    state = sceneState,
                    modifier = Modifier.fillMaxWidth(),
                    onTap = {
                        val colorIndex = sceneState.cycleColor()
                        sounds.playTap()
                        tts.speak(KID_COLOR_NAMES[colorIndex])
                    }
                )
                StarBurst(visible = showStar, onFinished = {
                    showStar = false
                    visited = emptySet()
                })
            }
            Text(
                text = currentShape.displayName,
                style = MaterialTheme.typography.headlineMedium,
                color = DeepBlue,
                fontWeight = FontWeight.ExtraBold,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                textAlign = androidx.compose.ui.text.style.TextAlign.Center
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                shapes.forEachIndexed { index, shape ->
                    val selected = index == shapeIndex
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .size(76.dp)
                            .clip(CircleShape)
                            .background(if (selected) SkyBlue else Color.White)
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null,
                                onClick = { selectShape(index) }
                            )
                    ) {
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.Center
                        ) {
                            Text(
                                text = shape.emoji,
                                fontSize = 30.sp,
                                modifier = Modifier.padding(top = 8.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

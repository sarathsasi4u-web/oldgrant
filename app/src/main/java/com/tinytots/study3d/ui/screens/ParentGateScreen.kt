package com.tinytots.study3d.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tinytots.study3d.ui.theme.CreamBackground
import com.tinytots.study3d.ui.theme.DeepBlue
import com.tinytots.study3d.ui.theme.SkyBlue
import kotlin.random.Random

private data class GateQuestion(val a: Int, val b: Int) {
    val answer get() = a + b
}

private fun newQuestion() = GateQuestion(Random.nextInt(3, 9), Random.nextInt(3, 9))

private fun newOptions(question: GateQuestion): List<Int> {
    val correct = question.answer
    val distractors = generateSequence { correct + Random.nextInt(-4, 5) }
        .filter { it != correct && it > 0 }
        .distinct()
        .take(2)
        .toList()
    return (distractors + correct).shuffled()
}

/** A simple arithmetic gate so a young child can't stumble into app settings by accident. */
@Composable
fun ParentGateScreen(onPassed: () -> Unit, onCancel: () -> Unit) {
    var question by remember { mutableStateOf(newQuestion()) }
    var options by remember { mutableStateOf(newOptions(question)) }
    var wrongMessage by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(CreamBackground),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(20.dp),
            modifier = Modifier.padding(24.dp)
        ) {
            Text(
                text = "Parents: quick check",
                style = MaterialTheme.typography.titleLarge,
                color = DeepBlue,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "What is ${question.a} + ${question.b}?",
                fontSize = 28.sp,
                color = DeepBlue,
                fontWeight = FontWeight.Bold
            )
            Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                options.forEach { option ->
                    Box(
                        modifier = Modifier
                            .size(72.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(SkyBlue)
                            .clickable {
                                if (option == question.answer) {
                                    onPassed()
                                } else {
                                    wrongMessage = true
                                    question = newQuestion()
                                    options = newOptions(question)
                                }
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(text = option.toString(), color = Color.White, fontSize = 26.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
            if (wrongMessage) {
                Text(text = "Not quite, try the new question.", color = Color.Red)
            }
            Text(
                text = "Cancel",
                color = DeepBlue,
                fontSize = 18.sp,
                modifier = Modifier
                    .padding(top = 8.dp)
                    .clickable(onClick = onCancel)
            )
        }
    }
}

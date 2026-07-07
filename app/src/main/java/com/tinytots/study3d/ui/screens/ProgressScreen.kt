package com.tinytots.study3d.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.tinytots.study3d.data.LessonModule
import com.tinytots.study3d.data.ProgressStore
import com.tinytots.study3d.ui.components.LessonScaffold
import com.tinytots.study3d.ui.theme.DeepBlue

@Composable
fun ProgressScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    val progressStore = androidx.compose.runtime.remember { ProgressStore(context) }
    val total by progressStore.totalStars().collectAsStateWithLifecycle(initialValue = 0)

    LessonScaffold(title = "My Stars", accentColor = DeepBlue, stars = total, onBack = onBack) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            LessonModule.values().forEach { module ->
                val stars by progressStore.starsFor(module).collectAsStateWithLifecycle(initialValue = 0)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(20.dp))
                        .background(Color.White)
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(text = module.displayName, fontWeight = FontWeight.Bold, fontSize = 22.sp, color = DeepBlue)
                    Text(text = "⭐ $stars", fontSize = 22.sp, color = DeepBlue, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

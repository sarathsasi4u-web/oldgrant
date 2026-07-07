package com.tinytots.study3d.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.tinytots.study3d.data.ProgressStore
import com.tinytots.study3d.ui.components.LessonScaffold
import com.tinytots.study3d.ui.theme.DeepBlue
import kotlinx.coroutines.launch

@Composable
fun SettingsScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    val progressStore = remember { ProgressStore(context) }
    val total by progressStore.totalStars().collectAsStateWithLifecycle(initialValue = 0)
    val scope = rememberCoroutineScope()
    var resetConfirmed by remember { mutableStateOf(false) }

    LessonScaffold(title = "Settings", accentColor = DeepBlue, stars = total, onBack = onBack) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = "About TinyTots 3D",
                fontWeight = FontWeight.Bold,
                fontSize = 22.sp,
                color = DeepBlue
            )
            Text(
                text = "Made for children ages 1-6. No ads, no accounts, no internet access, " +
                    "and no data ever leaves this device - all progress stars are stored locally.",
                fontSize = 16.sp,
                color = DeepBlue
            )
            Text(
                text = if (resetConfirmed) "Progress reset! ⭐ back to zero." else "Reset all stars",
                color = Color.White,
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp,
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(DeepBlue)
                    .clickable {
                        scope.launch {
                            progressStore.resetAll()
                            resetConfirmed = true
                        }
                    }
                    .padding(16.dp)
            )
        }
    }
}

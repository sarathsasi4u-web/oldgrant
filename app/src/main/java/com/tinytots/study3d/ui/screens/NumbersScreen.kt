package com.tinytots.study3d.ui.screens

import androidx.compose.runtime.Composable
import com.tinytots.study3d.data.LessonModule
import com.tinytots.study3d.data.numberItems
import com.tinytots.study3d.ui.components.EmojiGridLesson
import com.tinytots.study3d.ui.theme.TangerineOrange

private val DOT_FACES = listOf(
    "1️⃣", "2️⃣", "3️⃣", "4️⃣", "5️⃣", "6️⃣", "7️⃣", "8️⃣", "9️⃣", "🔟"
)

@Composable
fun NumbersScreen(onBack: () -> Unit) {
    EmojiGridLesson(
        items = numberItems,
        emojiOf = { DOT_FACES[it.value - 1] },
        labelOf = { it.word },
        speechOf = { "${it.value}, ${it.word}" },
        accentColor = TangerineOrange,
        module = LessonModule.NUMBERS,
        title = "Numbers",
        onBack = onBack
    )
}

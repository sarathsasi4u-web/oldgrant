package com.tinytots.study3d.ui.screens

import androidx.compose.runtime.Composable
import com.tinytots.study3d.data.LessonModule
import com.tinytots.study3d.data.animalItems
import com.tinytots.study3d.ui.components.EmojiGridLesson
import com.tinytots.study3d.ui.theme.SunYellow

@Composable
fun AnimalsScreen(onBack: () -> Unit) {
    EmojiGridLesson(
        items = animalItems,
        emojiOf = { it.emoji },
        labelOf = { it.name },
        speechOf = { "${it.name} says ${it.sound}" },
        accentColor = SunYellow,
        module = LessonModule.ANIMALS,
        title = "Animals",
        onBack = onBack
    )
}

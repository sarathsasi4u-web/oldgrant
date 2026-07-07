package com.tinytots.study3d.ui.screens

import androidx.compose.runtime.Composable
import com.tinytots.study3d.data.LessonModule
import com.tinytots.study3d.data.alphabetItems
import com.tinytots.study3d.ui.components.EmojiGridLesson
import com.tinytots.study3d.ui.theme.LeafGreen

@Composable
fun AlphabetScreen(onBack: () -> Unit) {
    EmojiGridLesson(
        items = alphabetItems,
        emojiOf = { it.emoji },
        labelOf = { it.letter.toString() },
        speechOf = { "${it.letter}. ${it.letter} is for ${it.word}" },
        accentColor = LeafGreen,
        module = LessonModule.ALPHABET,
        title = "Alphabet",
        onBack = onBack
    )
}

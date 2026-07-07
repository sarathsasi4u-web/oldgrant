package com.tinytots.study3d.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val TinyTotsColorScheme = lightColorScheme(
    primary = SkyBlue,
    onPrimary = CardWhite,
    secondary = TangerineOrange,
    onSecondary = CardWhite,
    tertiary = LeafGreen,
    background = CreamBackground,
    onBackground = DeepBlue,
    surface = CardWhite,
    onSurface = DeepBlue
)

@Composable
fun TinyTots3DTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = TinyTotsColorScheme,
        typography = TinyTotsTypography,
        content = content
    )
}

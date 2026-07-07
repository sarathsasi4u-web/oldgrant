package com.tinytots.study3d.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

val TinyTotsTypography = Typography(
    headlineLarge = TextStyle(fontWeight = FontWeight.ExtraBold, fontSize = 40.sp),
    headlineMedium = TextStyle(fontWeight = FontWeight.Bold, fontSize = 30.sp),
    titleLarge = TextStyle(fontWeight = FontWeight.Bold, fontSize = 24.sp),
    bodyLarge = TextStyle(fontWeight = FontWeight.Medium, fontSize = 20.sp),
    labelLarge = TextStyle(fontWeight = FontWeight.Bold, fontSize = 18.sp)
)

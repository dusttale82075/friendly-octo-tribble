package com.example.glassbase

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color

@Immutable
data class GlassParams(
    val cornerRadius: Float = 48f,
    val blurRadius: Float = 24f,
    val refractionStrength: Float = 0.035f,
    val dispersionStrength: Float = 0.012f,
    val fresnelStrength: Float = 0.25f,
    val touchGlowRadius: Float = 140f,
    val touchGlowStrength: Float = 0.18f,
    val tintColor: Color = Color(0x33FFFFFF),
    val borderColor: Color = Color(0x66FFFFFF)
)
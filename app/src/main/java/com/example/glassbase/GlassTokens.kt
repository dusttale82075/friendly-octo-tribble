package com.example.glassbase

import androidx.compose.runtime.Immutable

@Immutable
data class GlassParams(
    val cornerRadiusDp: Float = 68f,
    val blurRadiusDp: Float = 20f,
    val refractionStrength: Float = 0.085f,
    val dispersionStrength: Float = 0.024f,
    val fresnelStrength: Float = 0.78f,
    val touchGlowRadiusDp: Float = 150f,
    val touchGlowStrength: Float = 0.35f,
    val glassWidthDp: Float = 312f,
    val glassHeightDp: Float = 360f
)

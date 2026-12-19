package com.example.glassbase

import androidx.compose.runtime.Immutable

@Immutable
data class GlassParams(
    val cardRadiusDp: Float = 46f,
    val blurRadiusDp: Float = 11f,
    val refractionStrength: Float = 0.065f,
    val dispersionStrength: Float = 0.020f,
    val fresnelStrength: Float = 0.85f,
    val touchGlowRadiusDp: Float = 120f,
    val touchGlowStrength: Float = 0.20f
)

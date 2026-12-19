package com.example.glassbase

import androidx.compose.runtime.Immutable

@Immutable
data class GlassParams(
    val cardRadiusDp: Float = 44f,
    val blurRadiusDp: Float = 12f,
    val refractionStrength: Float = 0.075f,
    val dispersionStrength: Float = 0.018f,
    val fresnelStrength: Float = 0.85f,
    val touchGlowRadiusDp: Float = 130f,
    val touchGlowStrength: Float = 0.22f
)

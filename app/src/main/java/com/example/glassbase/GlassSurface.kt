package com.example.glassbase

import android.graphics.RenderEffect
import android.graphics.RuntimeShader
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.asComposeRenderEffect
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

private const val AGSL_LIQUID_GLASS = """
uniform shader content;
uniform float2 uSize;
uniform float2 uTouch;
uniform float uRadius;
uniform float uFresnel;
uniform float uTouchRadius;
uniform float uTouchStrength;
uniform float uTouchActive;

half4 main(float2 fragCoord) {
    half4 base = content.eval(fragCoord);

    float2 center = uSize * 0.5;
    float2 p = fragCoord - center;
    float dist = length(p);

    float edge = smoothstep(uRadius - 28.0, uRadius, dist);

    float2 touchDelta = fragCoord - uTouch;
    float touchDist = length(touchDelta);
    float touchGlow = exp(-(touchDist * touchDist) / (uTouchRadius * uTouchRadius));
    touchGlow *= uTouchActive * uTouchStrength;

    float fresnel = edge * uFresnel;

    half3 add = half3(0.72, 0.86, 1.0) * half(touchGlow + fresnel * 0.35);
    return half4(base.rgb + add, base.a);
}
"""

@Composable
fun LiquidGlassBox(
    modifier: Modifier = Modifier,
    size: Dp = 280.dp,
    params: GlassParams = GlassParams(),
    content: @Composable BoxScope.() -> Unit
) {
    var touch by remember { mutableStateOf(Offset.Zero) }
    var active by remember { mutableStateOf(false) }
    val shader = remember { RuntimeShader(AGSL_LIQUID_GLASS) }

    Box(
        modifier = modifier
            .size(size)
            .clip(RoundedCornerShape(params.cornerRadius.dp))
            .pointerInput(Unit) {
                awaitEachGesture {
                    val down = awaitFirstDown(requireUnconsumed = false)
                    touch = down.position
                    active = true
                    down.consume()

                    while (true) {
                        val event = awaitPointerEvent()
                        val change = event.changes.firstOrNull() ?: break
                        if (!change.pressed) {
                            active = false
                            break
                        }
                        touch = change.position
                        change.consume()
                    }
                }
            }
            .graphicsLayer {
                val w = this.size.width.coerceAtLeast(1f)
                val h = this.size.height.coerceAtLeast(1f)

                shader.setFloatUniform("uSize", w, h)
                shader.setFloatUniform("uTouch", touch.x, touch.y)
                shader.setFloatUniform("uRadius", minOf(w, h) * 0.5f)
                shader.setFloatUniform("uFresnel", params.fresnelStrength)
                shader.setFloatUniform("uTouchRadius", params.touchGlowRadius)
                shader.setFloatUniform("uTouchStrength", params.touchGlowStrength)
                shader.setFloatUniform("uTouchActive", if (active) 1f else 0f)

                renderEffect = RenderEffect
                    .createRuntimeShaderEffect(shader, "content")
                    .asComposeRenderEffect()
            }
            .background(params.tintColor)
            .border(1.5.dp, params.borderColor, RoundedCornerShape(params.cornerRadius.dp))
    ) {
        content()
    }
}
package com.example.glassbase

import android.graphics.RenderEffect
import android.graphics.RuntimeShader
import android.graphics.Shader
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.asComposeRenderEffect
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.dp

private const val AGSL_LIQUID_GLASS = """
uniform shader content;
uniform float2 uSize;
uniform float2 uGlassCenter;
uniform float2 uGlassHalfSize;
uniform float2 uTouch;
uniform float uRadius;
uniform float uRefraction;
uniform float uDispersion;
uniform float uFresnel;
uniform float uTouchRadius;
uniform float uTouchStrength;
uniform float uTouchActive;

float sdRoundRect(float2 p, float2 b, float r) {
    float2 q = abs(p) - b + float2(r, r);
    return min(max(q.x, q.y), 0.0) + length(max(q, float2(0.0, 0.0))) - r;
}

float2 calcNormal(float2 p, float2 b, float r) {
    float eps = 1.5;
    float dx = sdRoundRect(p + float2(eps, 0.0), b, r) - sdRoundRect(p - float2(eps, 0.0), b, r);
    float dy = sdRoundRect(p + float2(0.0, eps), b, r) - sdRoundRect(p - float2(0.0, eps), b, r);
    float2 g = float2(dx, dy);
    float l = length(g);
    return l > 0.0001 ? g / l : float2(0.0, 0.0);
}

half4 main(float2 fragCoord) {
    float2 p = fragCoord - uGlassCenter;
    float d = sdRoundRect(p, uGlassHalfSize, uRadius);

    if (d > 2.0) {
        return half4(0.0, 0.0, 0.0, 0.0);
    }

    float alpha = smoothstep(2.0, -1.0, d);
    float2 n = calcNormal(p, uGlassHalfSize, uRadius);

    float edgeBand = clamp(min(uGlassHalfSize.x, uGlassHalfSize.y) * 0.22, 28.0, 95.0);
    float distInside = clamp(-d, 0.0, edgeBand);
    float rim = 1.0 - smoothstep(0.0, edgeBand, distInside);
    float rim2 = rim * rim;

    float2 refractCoord = fragCoord - n * rim2 * uRefraction * 190.0;
    float dispPx = rim2 * uDispersion * 150.0;

    half4 cr = content.eval(refractCoord + n * dispPx);
    half4 cg = content.eval(refractCoord);
    half4 cb = content.eval(refractCoord - n * dispPx);
    float3 glassRgb = float3(cr.r, cg.g, cb.b);

    float luma = dot(glassRgb, float3(0.299, 0.587, 0.114));
    glassRgb = mix(float3(luma, luma, luma), glassRgb, 1.18);
    glassRgb *= 1.08;
    glassRgb = mix(glassRgb, float3(0.90, 0.96, 1.0), 0.10 + rim * 0.10);

    float2 light1 = normalize(float2(-0.5, -0.866));
    float2 light2 = normalize(float2(0.55, 0.835));
    float specTop = pow(max(rim, 0.0), 1.7) * max(dot(n, light1), 0.0) * uFresnel;
    float specBottom = pow(max(rim, 0.0), 2.3) * max(dot(n, light2), 0.0) * uFresnel * 0.65;
    float innerGlow = smoothstep(-26.0, 0.0, d) * 0.22;

    float2 td = fragCoord - uTouch;
    float touchGlow = exp(-dot(td, td) / max(uTouchRadius * uTouchRadius, 1.0)) * uTouchActive * uTouchStrength;

    float3 highlight = float3(1.0, 0.99, 0.96) * (specTop + specBottom + innerGlow + touchGlow);
    float3 finalRgb = glassRgb + highlight;

    float contour = smoothstep(-5.0, 0.0, d) * smoothstep(2.0, 0.0, d) * 0.20;
    finalRgb = mix(finalRgb, float3(1.0, 1.0, 1.0), contour);

    return half4(half3(finalRgb), half(alpha));
}
"""

@Composable
fun LiquidGlassOverlay(
    modifier: Modifier = Modifier,
    params: GlassParams = GlassParams(),
    backgroundContent: @Composable () -> Unit
) {
    var touch by remember { mutableStateOf(Offset.Zero) }
    var active by remember { mutableStateOf(false) }
    val shader = remember { RuntimeShader(AGSL_LIQUID_GLASS) }

    Box(
        modifier = modifier
            .fillMaxSize()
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
                val w = size.width.coerceAtLeast(1f)
                val h = size.height.coerceAtLeast(1f)

                val cx = w * 0.5f
                val cy = h * 0.44f
                val hw = params.glassWidthDp.dp.toPx() * 0.5f
                val hh = params.glassHeightDp.dp.toPx() * 0.5f
                val radiusPx = params.cornerRadiusDp.dp.toPx().coerceAtMost(minOf(hw, hh))

                shader.setFloatUniform("uSize", w, h)
                shader.setFloatUniform("uGlassCenter", cx, cy)
                shader.setFloatUniform("uGlassHalfSize", hw, hh)
                shader.setFloatUniform("uTouch", touch.x, touch.y)
                shader.setFloatUniform("uRadius", radiusPx)
                shader.setFloatUniform("uRefraction", params.refractionStrength)
                shader.setFloatUniform("uDispersion", params.dispersionStrength)
                shader.setFloatUniform("uFresnel", params.fresnelStrength)
                shader.setFloatUniform("uTouchRadius", params.touchGlowRadiusDp.dp.toPx())
                shader.setFloatUniform("uTouchStrength", params.touchGlowStrength)
                shader.setFloatUniform("uTouchActive", if (active) 1f else 0f)

                val blurPx = params.blurRadiusDp.dp.toPx()
                val blur = RenderEffect.createBlurEffect(
                    blurPx,
                    blurPx,
                    Shader.TileMode.CLAMP
                )
                val runtime = RenderEffect.createRuntimeShaderEffect(shader, "content")
                renderEffect = RenderEffect
                    .createChainEffect(runtime, blur)
                    .asComposeRenderEffect()
            }
    ) {
        backgroundContent()
    }
}

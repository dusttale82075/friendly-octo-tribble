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
uniform float2 uCardCenter;
uniform float2 uCardHalf;
uniform float uCardRadius;
uniform float2 uBarCenter;
uniform float2 uBarHalf;
uniform float uBarRadius;
uniform float2 uTouch;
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
    float e = 1.0;
    float dx = sdRoundRect(p + float2(e, 0.0), b, r) - sdRoundRect(p - float2(e, 0.0), b, r);
    float dy = sdRoundRect(p + float2(0.0, e), b, r) - sdRoundRect(p - float2(0.0, e), b, r);
    float2 g = float2(dx, dy);
    float l = length(g);
    return l > 0.0001 ? g / l : float2(0.0, 0.0);
}

half4 shadeGlass(float2 fragCoord, float2 center, float2 halfSize, float radius) {
    float2 p = fragCoord - center;
    float d = sdRoundRect(p, halfSize, radius);
    if (d > 2.0) {
        return half4(0.0, 0.0, 0.0, 0.0);
    }

    float alpha = 1.0 - smoothstep(-0.5, 1.8, d);
    float fromEdge = max(-d, 0.0);
    float2 n = calcNormal(p, halfSize, radius);

    float band = min(radius * 0.68, min(halfSize.x, halfSize.y) * 0.48);
    band = max(band, 14.0);
    float u = clamp(fromEdge / band, 0.0, 1.0);

    float fold = (1.0 - u);
    float foldMask = smoothstep(0.0, 0.12, u) * smoothstep(1.0, 0.68, u);
    float2 refrCoord = fragCoord - n * fold * foldMask * uRefraction * 280.0;
    float2 lo = float2(1.0, 1.0);
    float2 hi = uSize - float2(1.0, 1.0);
    refrCoord = clamp(refrCoord, lo, hi);

    float dispBand = 1.0 - smoothstep(0.0, 0.20, u);
    float dispPx = dispBand * uDispersion * 160.0;
    float2 cR = clamp(refrCoord + n * dispPx, lo, hi);
    float2 cG = refrCoord;
    float2 cB = clamp(refrCoord - n * dispPx, lo, hi);

    half4 cr = content.eval(cR);
    half4 cg = content.eval(cG);
    half4 cb = content.eval(cB);
    float3 rgb = float3(cr.r, cg.g, cb.b);

    float luma = dot(rgb, float3(0.299, 0.587, 0.114));
    rgb = mix(float3(luma, luma, luma), rgb, 1.16);
    rgb *= 0.96;
    rgb = mix(rgb, rgb * float3(0.94, 0.98, 1.05), 0.18);

    float innerShadow = (1.0 - smoothstep(0.0, 0.16, u)) * (1.0 - max(n.y, 0.0) * 0.5);
    rgb *= 1.0 - innerShadow * 0.12;

    float topSpec = (1.0 - smoothstep(0.0, 0.045, u)) * max(-n.y, 0.0);
    float bottomSpec = (1.0 - smoothstep(0.0, 0.065, u)) * max(n.y, 0.0);
    float sideSpec = (1.0 - smoothstep(0.0, 0.04, u)) * (1.0 - abs(n.y));

    rgb += float3(1.0, 0.99, 0.97) * topSpec * (0.95 * uFresnel);
    rgb += float3(0.88, 0.95, 1.0) * bottomSpec * (0.35 * uFresnel);
    rgb += float3(0.98, 0.99, 1.0) * sideSpec * (0.30 * uFresnel);

    float hairline = 1.0 - smoothstep(0.0, 1.8, abs(d));
    rgb = mix(rgb, float3(1.0, 1.0, 1.0), hairline * 0.24);

    float2 td = fragCoord - uTouch;
    float touch = exp(-dot(td, td) / max(uTouchRadius * uTouchRadius, 1.0)) * uTouchActive * uTouchStrength;
    rgb += float3(0.90, 0.97, 1.0) * touch * 0.38;

    return half4(half3(rgb), half(alpha));
}

half4 main(float2 fragCoord) {
    half4 card = shadeGlass(fragCoord, uCardCenter, uCardHalf, uCardRadius);
    if (card.a > 0.001) {
        return card;
    }
    return shadeGlass(fragCoord, uBarCenter, uBarHalf, uBarRadius);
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

                val cardCy = h * 0.38f
                val cardHw = 150.dp.toPx()
                val cardHh = 155.dp.toPx()
                val cardR = params.cardRadiusDp.dp.toPx()

                val barHh = 31.dp.toPx()
                val barHw = minOf(w * 0.5f - 16.dp.toPx(), 190.dp.toPx()).coerceAtLeast(80.dp.toPx())
                val barCy = h - 24.dp.toPx() - barHh

                shader.setFloatUniform("uSize", w, h)
                shader.setFloatUniform("uCardCenter", w * 0.5f, cardCy)
                shader.setFloatUniform("uCardHalf", cardHw, cardHh)
                shader.setFloatUniform("uCardRadius", cardR)
                shader.setFloatUniform("uBarCenter", w * 0.5f, barCy)
                shader.setFloatUniform("uBarHalf", barHw, barHh)
                shader.setFloatUniform("uBarRadius", barHh)
                shader.setFloatUniform("uTouch", touch.x, touch.y)
                shader.setFloatUniform("uRefraction", params.refractionStrength)
                shader.setFloatUniform("uDispersion", params.dispersionStrength)
                shader.setFloatUniform("uFresnel", params.fresnelStrength)
                shader.setFloatUniform("uTouchRadius", params.touchGlowRadiusDp.dp.toPx())
                shader.setFloatUniform("uTouchStrength", params.touchGlowStrength)
                shader.setFloatUniform("uTouchActive", if (active) 1f else 0f)

                val blurPx = params.blurRadiusDp.dp.toPx()
                val blur = RenderEffect.createBlurEffect(blurPx, blurPx, Shader.TileMode.CLAMP)
                val runtime = RenderEffect.createRuntimeShaderEffect(shader, "content")
                renderEffect = RenderEffect.createChainEffect(blur, runtime).asComposeRenderEffect()
            }
    ) {
        backgroundContent()
    }
}

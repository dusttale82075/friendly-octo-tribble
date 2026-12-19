package com.example.glassbase

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                GlassDemoScreen()
            }
        }
    }
}

@Composable
fun BackgroundScene() {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.linearGradient(
                    colors = listOf(
                        Color(0xFF060913),
                        Color(0xFF101B3D),
                        Color(0xFF1A2D5C),
                        Color(0xFF080D1A)
                    ),
                    start = Offset(0f, 0f),
                    end = Offset(1300f, 2400f)
                )
            )
    ) {
        Box(
            modifier = Modifier
                .align(Alignment.TopStart)
                .offset(24.dp, 96.dp)
                .size(235.dp)
                .background(Color(0xFF00E5FF).copy(alpha = 0.68f), RoundedCornerShape(64.dp))
        )
        Box(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .offset((-16).dp, 210.dp)
                .size(150.dp)
                .background(Color(0xFF0A84FF).copy(alpha = 0.72f), CircleShape)
        )
        Box(
            modifier = Modifier
                .align(Alignment.CenterStart)
                .offset(34.dp, 40.dp)
                .size(width = 170.dp, height = 34.dp)
                .background(Color(0xFF64D2FF).copy(alpha = 0.78f), RoundedCornerShape(18.dp))
        )
        Box(
            modifier = Modifier
                .align(Alignment.Center)
                .offset((-10).dp, (-230).dp)
                .size(width = 210.dp, height = 26.dp)
                .background(Color.White.copy(alpha = 0.55f), RoundedCornerShape(16.dp))
        )
        Box(
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .offset((-8).dp, (-60).dp)
                .size(175.dp)
                .background(Color(0xFFFF9F0A).copy(alpha = 0.66f), CircleShape)
        )
        Box(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .offset((-26).dp, (-180).dp)
                .size(255.dp)
                .background(Color(0xFFFF2D78).copy(alpha = 0.68f), RoundedCornerShape(74.dp))
        )
        Box(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .offset(18.dp, (-86).dp)
                .size(195.dp)
                .background(Color(0xFF5E5CE6).copy(alpha = 0.66f), RoundedCornerShape(58.dp))
        )
    }
}

@Composable
fun GlassDemoScreen() {
    val params = GlassParams()

    Box(modifier = Modifier.fillMaxSize()) {
        BackgroundScene()

        LiquidGlassOverlay(
            params = params,
            backgroundContent = { BackgroundScene() }
        )

        Column(
            modifier = Modifier
                .align(Alignment.Center)
                .offset(y = (-66).dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "Glass 2.3",
                color = Color.White,
                fontSize = 28.sp,
                fontWeight = FontWeight.SemiBold
            )
            Text(
                text = "Fruity Liquid Glass",
                color = Color.White.copy(alpha = 0.90f),
                fontSize = 15.sp
            )
            Text(
                text = "Hardware Blur 路 SDF Refraction 路 RGB Dispersion",
                color = Color.White.copy(alpha = 0.76f),
                fontSize = 12.sp,
                modifier = Modifier.padding(top = 8.dp)
            )
        }

        Text(
            text = "blur=${params.blurRadiusDp} ref=${params.refractionStrength} disp=${params.dispersionStrength}",
            color = Color.White.copy(alpha = 0.75f),
            fontSize = 13.sp,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 42.dp)
        )
    }
}

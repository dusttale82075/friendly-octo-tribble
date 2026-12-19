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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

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
fun GlassDemoScreen() {
    val params = GlassParams()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.linearGradient(
                    colors = listOf(
                        Color(0xFF0B1020),
                        Color(0xFF1B2A4A),
                        Color(0xFF243B6B),
                        Color(0xFF0E1628)
                    ),
                    start = Offset(0f, 0f),
                    end = Offset(1200f, 2400f)
                )
            )
    ) {
        Box(
            modifier = Modifier
                .align(Alignment.TopStart)
                .offset(24.dp, 120.dp)
                .size(220.dp)
                .background(Color(0xFF00E5FF).copy(alpha = 0.35f), RoundedCornerShape(48.dp))
        )

        Box(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .offset((-24).dp, (-160).dp)
                .size(240.dp)
                .background(Color(0xFFFF4081).copy(alpha = 0.35f), RoundedCornerShape(48.dp))
        )

        LiquidGlassBox(
            modifier = Modifier.align(Alignment.Center),
            size = 300.dp,
            params = params
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text("GlassBase 1.0", color = Color.White)
                Text("AGSL pipeline ready", color = Color.White.copy(alpha = 0.8f))
            }
        }

        Text(
            text = "blur=${params.blurRadius} refraction=${params.refractionStrength} disp=${params.dispersionStrength}",
            color = Color.White.copy(alpha = 0.7f),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 40.dp)
        )
    }
}
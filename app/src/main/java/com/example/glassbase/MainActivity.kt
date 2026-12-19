package com.example.glassbase

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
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
                        Color(0xFF0D1630),
                        Color(0xFF16254A),
                        Color(0xFF070B16)
                    ),
                    start = Offset(0f, 0f),
                    end = Offset(1300f, 2400f)
                )
            )
    ) {
        Box(
            modifier = Modifier
                .align(Alignment.TopStart)
                .offset(20.dp, 80.dp)
                .size(220.dp)
                .background(Color(0xFF00C8FF).copy(alpha = 0.78f), RoundedCornerShape(58.dp))
        )
        Box(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .offset((-18).dp, 220.dp)
                .size(160.dp)
                .background(Color(0xFF0A6CFF).copy(alpha = 0.82f), CircleShape)
        )
        Box(
            modifier = Modifier
                .align(Alignment.CenterStart)
                .offset(26.dp, 30.dp)
                .size(width = 150.dp, height = 30.dp)
                .background(Color(0xFF64D2FF).copy(alpha = 0.84f), RoundedCornerShape(16.dp))
        )
        Box(
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .offset((-10).dp, (-20).dp)
                .size(170.dp)
                .background(Color(0xFFFF9F0A).copy(alpha = 0.78f), CircleShape)
        )
        Box(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .offset((-20).dp, (-150).dp)
                .size(230.dp)
                .background(Color(0xFFFF2D78).copy(alpha = 0.78f), RoundedCornerShape(70.dp))
        )
        Box(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .offset(22.dp, (-80).dp)
                .size(180.dp)
                .background(Color(0xFF5E5CE6).copy(alpha = 0.78f), RoundedCornerShape(52.dp))
        )
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .offset(0.dp, (-150).dp)
                .size(width = 210.dp, height = 26.dp)
                .background(Color.White.copy(alpha = 0.55f), RoundedCornerShape(14.dp))
        )
    }
}

@Composable
fun GlassDemoScreen() {
    val params = GlassParams()

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val cardCenterY = maxHeight * 0.38f

        BackgroundScene()

        LiquidGlassOverlay(
            params = params,
            backgroundContent = { BackgroundScene() }
        )

        Box(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .offset(y = cardCenterY - 155.dp)
                .size(width = 300.dp, height = 310.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = "Glass 3.1",
                    color = Color.White,
                    fontSize = 28.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = "Liquid Refractive Glass",
                    color = Color.White.copy(alpha = 0.90f),
                    fontSize = 15.sp
                )
                Text(
                    text = "Inward Fold | Thin Chromatic Rim | Clear Lens",
                    color = Color.White.copy(alpha = 0.72f),
                    fontSize = 12.sp,
                    modifier = Modifier.padding(top = 8.dp)
                )
            }
        }

        Row(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(start = 16.dp, end = 16.dp, bottom = 24.dp)
                .widthIn(max = 380.dp)
                .fillMaxWidth()
                .height(62.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Box(
                    modifier = Modifier
                        .size(width = 44.dp, height = 22.dp)
                        .background(Color(0xFF00E5D0).copy(alpha = 0.35f), RoundedCornerShape(11.dp))
                )
                Text("Home", color = Color.White, fontSize = 11.sp)
            }
            Text("Tech", color = Color.White.copy(alpha = 0.8f), fontSize = 13.sp)
            Box(
                modifier = Modifier
                    .size(width = 54.dp, height = 46.dp)
                    .background(
                        Brush.verticalGradient(listOf(Color(0xFF1DE9D6), Color(0xFF00B8A9))),
                        RoundedCornerShape(23.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text("+", color = Color(0xFF06221F), fontSize = 26.sp, fontWeight = FontWeight.Bold)
            }
            Text("Find", color = Color.White.copy(alpha = 0.8f), fontSize = 13.sp)
            Text("Me", color = Color.White.copy(alpha = 0.8f), fontSize = 13.sp)
        }

        Text(
            text = "blur=${params.blurRadiusDp} ref=${params.refractionStrength} disp=${params.dispersionStrength}",
            color = Color.White.copy(alpha = 0.65f),
            fontSize = 12.sp,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 8.dp)
        )
    }
}

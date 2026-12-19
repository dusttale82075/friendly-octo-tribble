package com.example.glassbase

import android.content.Context
import android.graphics.BitmapFactory
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.cos
import kotlin.math.sin
import kotlinx.coroutines.delay

val DEFAULT_STORY_SCRIPT = """
NODE start
旁白：周五晚，游戏社活动室。项目卡在最终文本，唐德被留下改稿，陈某还在敲代码。
A：前辈，你还不走？
B：我习惯。
A：那我陪你。
B：随你。
OPT 1：递咖啡
EFFECT：好感+1
NEXT：s1_coffee
OPT 2：安静收拾桌面
EFFECT：无
NEXT：s1_quiet

NODE s1_coffee
旁白：唐德把热咖啡放到陈某手边。陈某停了一下。
B：谢。
B：糖多了。
A：前辈明明喝了。
B：闭嘴。
旁白：陈某耳尖微红，继续敲代码。
NEXT：s2_rain

NODE s1_quiet
旁白：唐德安静收拾桌面。陈某瞥了他一眼。
B：明天别迟到。
A：嗯。
旁白：活动室只剩键盘声。
NEXT：s2_rain

NODE s2_rain
旁白：雨夜，校门口。只有陈某带了一把伞。
B：你带伞没？
A：没。
B：麻烦。
OPT 1：靠近共伞
EFFECT：好感+1；flag_伞=1
NEXT：s3_umbrella
OPT 2：冲进雨里
EFFECT：好感-1
NEXT：s3_run

NODE s3_umbrella
旁白：伞很小，两人肩膀碰在一起。陈某往旁边让了让。
B：靠太近。
A：伞小。
B：那就走快点。
旁白：陈某没再让开。
NEXT：s4_roof

NODE s3_run
旁白：唐德冲进雨里。陈某追出来，把伞塞给他。
B：笨蛋。
A：前辈？
B：明天感冒别找我请假。
旁白：陈某转身跑回雨里。
NEXT：s4_roof

NODE s4_roof
旁白：周一天台，项目提交成功。风很大。
B：唐德，你最近总跟着我。
A：因为
OPT 1：因为喜欢你
EFFECT：好感+1；flag_天台=1
NEXT：end_check
OPT 2：因为想学东西
EFFECT：无
NEXT：end_check
OPT 3：沉默
EFFECT：好感-1
NEXT：end_check

NODE end_check
COND：好感>=2 && flag_天台==1
TRUE：END HE
FALSE：END BE

END HE《半边伞》
旁白：天台风大。陈某看着远处，沉默几秒。
B：我也是。
B：伞下次还我，人别还。
A：好。
旁白：两只手在栏杆边碰了一下，没再分开。
结局：HE《半边伞》

END BE《未读消息》
B：是吗。那好好学习。
旁白：陈某转身下楼。唐德手机震动，未读消息：其实我也
旁白：他追出去时，天台门已经关上。
结局：BE《未读消息》
"""

private fun loadAssetImage(context: Context, basePath: String): ImageBitmap? {
    val exts = listOf(".png", ".jpg", ".jpeg", ".webp")
    for (ext in exts) {
        try {
            context.assets.open(basePath + ext).use { input ->
                val bmp = BitmapFactory.decodeStream(input)
                if (bmp != null) return bmp.asImageBitmap()
            }
        } catch (_: Exception) {
        }
    }
    return null
}

@Composable
fun VisualNovelApp() {
    val context = LocalContext.current
    val scriptText = remember {
        try {
            context.assets.open("story.txt").bufferedReader().use { it.readText() }
        } catch (_: Exception) {
            DEFAULT_STORY_SCRIPT
        }
    }
    val engine = remember { VisualNovelEngine(scriptText) }

    val bgBitmaps = remember {
        mapOf(
            VnScene.CLUB to loadAssetImage(context, "novel/bg_club"),
            VnScene.RAIN to loadAssetImage(context, "novel/bg_rain"),
            VnScene.ROOF to loadAssetImage(context, "novel/bg_roof"),
            VnScene.HE to loadAssetImage(context, "novel/bg_he"),
            VnScene.BE to loadAssetImage(context, "novel/bg_be")
        )
    }
    val charTang = remember { loadAssetImage(context, "novel/char_tang") }
    val charChen = remember { loadAssetImage(context, "novel/char_chen") }

    var timeSec by remember { mutableStateOf(0f) }
    LaunchedEffect(Unit) {
        var last = 0L
        while (true) {
            val now = withFrameNanos { it }
            if (last == 0L) last = now
            timeSec += ((now - last) / 1000000000f).coerceIn(0f, 0.05f)
            last = now
        }
    }

    val curLine = engine.currentLine()
    var visibleChars by remember(engine.currentNodeId, engine.lineIndex, engine.phase) { mutableStateOf(0) }

    LaunchedEffect(engine.currentNodeId, engine.lineIndex, engine.phase) {
        val line = engine.currentLine()
        if (engine.phase == VnPhase.DIALOGUE && line != null) {
            visibleChars = 0
            val total = line.text.length
            var i = 0
            while (i < total) {
                delay(28L)
                i++
                visibleChars = i
            }
        } else {
            visibleChars = line?.text?.length ?: 0
        }
    }

    var showHistory by remember { mutableStateOf(false) }
    var bannerText by remember { mutableStateOf("") }
    LaunchedEffect(engine.effectBannerTick) {
        if (engine.effectBanner.isNotEmpty()) {
            bannerText = engine.effectBanner
            delay(1800L)
            bannerText = ""
        }
    }

    fun advance() {
        if (engine.phase == VnPhase.DIALOGUE) {
            val full = curLine?.text?.length ?: 0
            if (visibleChars < full) {
                visibleChars = full
            } else {
                engine.nextLine()
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF070B14))
            .pointerInput(engine.currentNodeId, engine.lineIndex, engine.phase, visibleChars) {
                detectTapGestures { advance() }
            }
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val bg = bgBitmaps[engine.activeScene]
            if (bg != null) {
                drawImage(
                    image = bg,
                    dstOffset = IntOffset(0, 0),
                    dstSize = IntSize(size.width.toInt().coerceAtLeast(1), size.height.toInt().coerceAtLeast(1))
                )
            } else {
                when (engine.activeScene) {
                    VnScene.CLUB -> drawClubScene(timeSec)
                    VnScene.RAIN -> drawRainScene(timeSec)
                    VnScene.ROOF -> drawRoofScene(timeSec)
                    VnScene.HE -> drawHeScene(timeSec)
                    VnScene.BE -> drawBeScene(timeSec)
                }
            }

            val speaker = curLine?.speaker ?: ""
            val lineText = curLine?.text ?: ""
            val showChars = engine.activeScene != VnScene.HE && engine.activeScene != VnScene.BE
            if (showChars) {
                val bBlush = speaker == "陈某" && (lineText.contains("糖") || lineText.contains("耳") || lineText.contains("我也是"))
                val aBlush = speaker == "唐德" && (lineText.contains("喜欢") || lineText.contains("陪你") || lineText.contains("明明"))
                if (charTang != null) {
                    val dw = size.width * 0.46f
                    val dh = dw * 1.35f
                    drawImage(
                        image = charTang,
                        dstOffset = IntOffset((-size.width * 0.08f).toInt(), (size.height * 0.22f).toInt()),
                        dstSize = IntSize(dw.toInt(), dh.toInt())
                    )
                } else {
                    drawCharTang(
                        cx = size.width * 0.26f,
                        cy = size.height * 0.52f + if (speaker == "唐德") sin(timeSec * 4f) * 4f else 0f,
                        scale = size.width / 420f,
                        active = speaker == "唐德",
                        blush = aBlush,
                        timeSec = timeSec
                    )
                }
                if (charChen != null) {
                    val dw = size.width * 0.48f
                    val dh = dw * 1.38f
                    drawImage(
                        image = charChen,
                        dstOffset = IntOffset((size.width * 0.58f).toInt(), (size.height * 0.18f).toInt()),
                        dstSize = IntSize(dw.toInt(), dh.toInt())
                    )
                } else {
                    drawCharChen(
                        cx = size.width * 0.74f,
                        cy = size.height * 0.48f + if (speaker == "陈某") sin(timeSec * 4f) * 4f else 0f,
                        scale = size.width / 410f,
                        active = speaker == "陈某",
                        blush = bBlush,
                        timeSec = timeSec
                    )
                }
            }
        }

        Column(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 12.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .background(Color(0xB80B1222))
                    .border(1.dp, Color(0x44FFFFFF), RoundedCornerShape(18.dp))
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text("半边伞  互动小说", color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.width(10.dp))
                Text("好感 ${engine.vars["好感"] ?: 0}", color = Color(0xFFFF6B9A), fontSize = 12.sp)
                Spacer(Modifier.width(8.dp))
                Text("☂ ${engine.vars["flag_伞"] ?: 0}", color = Color(0xFF64D2FF), fontSize = 12.sp)
                Spacer(Modifier.width(8.dp))
                Text("天台 ${engine.vars["flag_天台"] ?: 0}", color = Color(0xFFFFD60A), fontSize = 12.sp)
                Spacer(Modifier.weight(1f))
                Text(
                    text = "日志",
                    color = Color.White.copy(alpha = 0.85f),
                    fontSize = 12.sp,
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(Color(0x33FFFFFF))
                        .clickable { showHistory = true }
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                )
                Spacer(Modifier.width(6.dp))
                Text(
                    text = "重开",
                    color = Color.White.copy(alpha = 0.85f),
                    fontSize = 12.sp,
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(Color(0x33FFFFFF))
                        .clickable { engine.restart() }
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                )
            }
            if (bannerText.isNotEmpty()) {
                Spacer(Modifier.height(8.dp))
                Box(
                    modifier = Modifier
                        .align(Alignment.CenterHorizontally)
                        .clip(RoundedCornerShape(14.dp))
                        .background(Color(0xCC00B8A9))
                        .padding(horizontal = 14.dp, vertical = 6.dp)
                ) {
                    Text(bannerText, color = Color(0xFF031B19), fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
            }
        }

        if (engine.phase == VnPhase.OPTIONS) {
            val node = engine.currentNode()
            Column(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .padding(start = 16.dp, end = 16.dp, bottom = 236.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                node?.options?.forEach { opt ->
                    val effText = if (opt.effects.isEmpty()) "无变化" else opt.effects.joinToString("  ")
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(18.dp))
                            .background(Color(0xDD121B30))
                            .border(1.2.dp, Color(0x8878D8FF), RoundedCornerShape(18.dp))
                            .clickable { engine.selectOption(opt) }
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(Color(0xFF30D158))
                                .padding(horizontal = 8.dp, vertical = 3.dp)
                        ) {
                            Text("${opt.index}", color = Color(0xFF041A0A), fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                        Spacer(Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(opt.text, color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                            Text(effText, color = Color(0xFF78D8FF), fontSize = 11.sp)
                        }
                    }
                }
            }
        }

        if (engine.phase != VnPhase.ENDING) {
            val speaker = curLine?.speaker ?: "旁白"
            val fullText = curLine?.text ?: ""
            val shown = fullText.take(visibleChars.coerceIn(0, fullText.length))
            val badgeColor = when (speaker) {
                "唐德" -> Color(0xFF30D158)
                "陈某" -> Color(0xFFFF4D8D)
                "结局" -> Color(0xFFFFD60A)
                else -> Color(0xFFB8C4D9)
            }
            Column(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .padding(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .padding(start = 14.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(badgeColor)
                        .padding(horizontal = 12.dp, vertical = 4.dp)
                ) {
                    Text(speaker, color = Color(0xFF071018), fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
                Spacer(Modifier.height((-2).dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(24.dp))
                        .background(Color(0xDD0C1528))
                        .border(1.2.dp, Color(0x55FFFFFF), RoundedCornerShape(24.dp))
                        .padding(horizontal = 18.dp, vertical = 18.dp)
                ) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Text(
                            text = shown,
                            color = Color(0xFFF2F6FF),
                            fontSize = 16.sp,
                            lineHeight = 25.sp,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = if (visibleChars >= fullText.length) "点击继续 " else "点击显示全文",
                            color = Color(0x99FFFFFF),
                            fontSize = 11.sp,
                            modifier = Modifier.align(Alignment.End)
                        )
                    }
                }
            }
        }

        if (engine.phase == VnPhase.ENDING) {
            val isHe = engine.currentEndCode == "HE"
            val accent = if (isHe) Color(0xFFFFD60A) else Color(0xFF64D2FF)
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0xAA03060D))
                    .padding(22.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(26.dp))
                        .background(Color(0xEE0F182C))
                        .border(1.5.dp, accent.copy(alpha = 0.75f), RoundedCornerShape(26.dp))
                        .padding(22.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = if (isHe) "HE 结局" else "BE 结局",
                        color = accent,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = engine.currentEndTitle,
                        color = Color.White,
                        fontSize = 30.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(Modifier.height(14.dp))
                    Text(
                        text = "最终好感：${engine.vars["好感"] ?: 0}",
                        color = Color(0xFFFF8FB3),
                        fontSize = 14.sp
                    )
                    Text(
                        text = "共伞：${engine.vars["flag_伞"] ?: 0}   天台告白：${engine.vars["flag_天台"] ?: 0}",
                        color = Color(0xFF78D8FF),
                        fontSize = 13.sp
                    )
                    Spacer(Modifier.height(18.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(Color(0xFF00B8A9))
                            .clickable { engine.restart() }
                            .padding(vertical = 14.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("重新开始", color = Color(0xFF031B19), fontSize = 16.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        if (showHistory) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0xCC000000))
                    .clickable { showHistory = false }
                    .padding(20.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(22.dp))
                        .background(Color(0xEE101A2E))
                        .border(1.dp, Color(0x55FFFFFF), RoundedCornerShape(22.dp))
                        .padding(16.dp)
                ) {
                    Text("剧情回顾", color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(10.dp))
                    Column(
                        modifier = Modifier
                            .height(360.dp)
                            .verticalScroll(rememberScrollState())
                    ) {
                        engine.history.forEach { item ->
                            Text(
                                text = "${item.speaker}：${item.text}",
                                color = Color(0xFFDCE6F5),
                                fontSize = 13.sp,
                                lineHeight = 20.sp,
                                modifier = Modifier.padding(vertical = 4.dp)
                            )
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(Color(0x33FFFFFF))
                            .clickable { showHistory = false }
                            .padding(vertical = 10.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("关闭", color = Color.White, fontSize = 14.sp)
                    }
                }
            }
        }
    }
}

private fun DrawScope.drawClubScene(t: Float) {
    drawRect(Brush.verticalGradient(listOf(Color(0xFF12172B), Color(0xFF1C2238), Color(0xFF111526))))
    drawRoundRect(
        color = Color(0x33FFB86B),
        topLeft = Offset(size.width * 0.56f, size.height * 0.08f),
        size = Size(size.width * 0.38f, size.height * 0.34f),
        cornerRadius = CornerRadius(18f, 18f)
    )
    drawRect(
        color = Color(0xFF2A3350),
        topLeft = Offset(size.width * 0.06f, size.height * 0.14f),
        size = Size(size.width * 0.28f, size.height * 0.2f)
    )
    drawRect(
        color = Color(0xFF3B4668),
        topLeft = Offset(size.width * 0.06f, size.height * 0.74f),
        size = Size(size.width * 0.88f, size.height * 0.04f)
    )
    drawRoundRect(
        color = Color(0xFF0A0E1A),
        topLeft = Offset(size.width * 0.56f, size.height * 0.46f),
        size = Size(size.width * 0.3f, size.height * 0.2f),
        cornerRadius = CornerRadius(12f, 12f)
    )
    drawRoundRect(
        color = Color(0xFF1B2340),
        topLeft = Offset(size.width * 0.58f, size.height * 0.48f),
        size = Size(size.width * 0.26f, size.height * 0.16f),
        cornerRadius = CornerRadius(8f, 8f)
    )
    val glow = 0.5f + 0.5f * sin(t * 2f)
    drawLine(Color(0xFF64D2FF), Offset(size.width * 0.6f, size.height * 0.52f), Offset(size.width * 0.78f, size.height * 0.52f), strokeWidth = 3f + glow * 2f)
    drawLine(Color(0xFF30D158), Offset(size.width * 0.6f, size.height * 0.56f), Offset(size.width * 0.72f, size.height * 0.56f), strokeWidth = 3f)
    drawCircle(Color(0x55FFD60A), 70f + glow * 12f, Offset(size.width * 0.24f, size.height * 0.5f))
    val steamY = (t * 20f) % 40f
    drawLine(Color(0x66FFFFFF), Offset(size.width * 0.24f, size.height * 0.58f - steamY), Offset(size.width * 0.25f, size.height * 0.53f - steamY), strokeWidth = 3f, cap = StrokeCap.Round)
}

private fun DrawScope.drawRainScene(t: Float) {
    drawRect(Brush.verticalGradient(listOf(Color(0xFF050915), Color(0xFF0E1B34), Color(0xFF060A14))))
    drawCircle(Color(0x55FFD60A), 180f, Offset(size.width * 0.22f, size.height * 0.28f))
    drawCircle(Color(0xFFFFE08A), 22f, Offset(size.width * 0.22f, size.height * 0.28f))
    drawRect(Color(0xFF15213C), Offset(size.width * 0.08f, size.height * 0.36f), Size(36f, size.height * 0.36f))
    drawRect(Color(0xFF15213C), Offset(size.width * 0.72f, size.height * 0.36f), Size(36f, size.height * 0.36f))
    drawRect(Color(0xFF1B2B4D), Offset(size.width * 0.08f, size.height * 0.34f), Size(size.width * 0.66f, 28f))
    for (i in 0 until 70) {
        val speed = 760f + (i % 7) * 130f
        val y = ((i * 173.1f + t * speed) % (size.height + 200f)) - 100f
        val x = ((i * 97.3f) % size.width) - y * 0.16f
        drawLine(
            color = Color(0x5564D2FF),
            start = Offset(x, y),
            end = Offset(x - 16f, y + 68f),
            strokeWidth = 2.4f,
            cap = StrokeCap.Round
        )
    }
    drawOval(
        color = Color(0x33FFD60A),
        topLeft = Offset(size.width * 0.12f, size.height * 0.78f),
        size = Size(size.width * 0.3f, 60f)
    )
    val ux = size.width * 0.68f
    val uy = size.height * 0.52f
    drawArc(
        color = Color(0xFF78D8FF),
        startAngle = 180f,
        sweepAngle = 180f,
        useCenter = true,
        topLeft = Offset(ux - 95f, uy - 90f),
        size = Size(190f, 160f)
    )
    drawLine(Color(0xFFB8E6FF), Offset(ux, uy - 90f), Offset(ux, uy + 90f), strokeWidth = 4f)
}

private fun DrawScope.drawRoofScene(t: Float) {
    drawRect(Brush.verticalGradient(listOf(Color(0xFF3B82D6), Color(0xFF8CC8F5), Color(0xFFFFE2B8))))
    drawCircle(Color(0x66FFF3C4), 160f, Offset(size.width * 0.8f, size.height * 0.18f))
    drawCircle(Color(0xFFFFF8DC), 46f, Offset(size.width * 0.8f, size.height * 0.18f))
    val cx = (size.width * 0.25f + sin(t * 0.4f) * 40f)
    drawOval(Color(0x55FFFFFF), Offset(cx, size.height * 0.22f), Size(180f, 48f))
    val cx2 = (size.width * 0.62f - sin(t * 0.3f) * 30f)
    drawOval(Color(0x44FFFFFF), Offset(cx2, size.height * 0.28f), Size(220f, 54f))
    drawRect(Color(0x66243B66), Offset(0f, size.height * 0.56f), Size(size.width, size.height * 0.18f))
    drawRect(Color(0xFF2A4370), Offset(0f, size.height * 0.68f), Size(size.width, 14f))
    for (i in 0 until 9) {
        val x = size.width * i / 8f
        drawLine(Color(0xFF1E3256), Offset(x, size.height * 0.68f), Offset(x, size.height), strokeWidth = 8f)
    }
    for (i in 0 until 18) {
        val px = (i * 113.7f + t * 50f) % size.width
        val py = (i * 71.3f + sin(t * 2f + i) * 20f) % (size.height * 0.62f)
        drawCircle(Color(0x88FFFFFF), 3.5f, Offset(px, py))
    }
}

private fun DrawScope.drawHeScene(t: Float) {
    drawRect(Brush.verticalGradient(listOf(Color(0xFFFFB86B), Color(0xFFFF7E9D), Color(0xFF6A5ACD))))
    drawCircle(Color(0x66FFF8DC), 210f, Offset(size.width * 0.5f, size.height * 0.34f))
    drawRect(Color(0x552B214A), Offset(0f, size.height * 0.7f), Size(size.width, size.height * 0.3f))
    drawLine(Color(0xCCFFFFFF), Offset(0f, size.height * 0.7f), Offset(size.width, size.height * 0.7f), strokeWidth = 6f)
    val s1x = size.width * 0.42f
    val s2x = size.width * 0.58f
    val sy = size.height * 0.56f
    drawCircle(Color(0xFF1E2238), 42f, Offset(s1x, sy - 64f))
    drawRoundRect(Color(0xFF243B6B), Offset(s1x - 46f, sy - 18f), Size(92f, 150f), CornerRadius(36f, 36f))
    drawCircle(Color(0xFF2A1E3A), 42f, Offset(s2x, sy - 74f))
    drawRoundRect(Color(0xFF1B1F2E), Offset(s2x - 46f, sy - 28f), Size(92f, 160f), CornerRadius(36f, 36f))
    drawLine(Color(0xFFFFE4A8), Offset(s1x + 28f, sy + 34f), Offset(s2x - 28f, sy + 34f), strokeWidth = 10f, cap = StrokeCap.Round)
    for (i in 0 until 20) {
        val px = (i * 83.1f + sin(t + i) * 30f) % size.width
        val py = (i * 61.7f - t * 35f) % size.height
        if (py > 0f) drawCircle(Color(0x99FFF6D6), 4f, Offset(px, py))
    }
}

private fun DrawScope.drawBeScene(t: Float) {
    drawRect(Brush.verticalGradient(listOf(Color(0xFF080C17), Color(0xFF141E33), Color(0xFF060912))))
    drawRect(Color(0xFF0E1526), Offset(size.width * 0.56f, size.height * 0.2f), Size(size.width * 0.34f, size.height * 0.48f))
    drawLine(Color(0xFF2B3E66), Offset(size.width * 0.56f, size.height * 0.2f), Offset(size.width * 0.56f, size.height * 0.68f), strokeWidth = 6f)
    for (i in 0 until 45) {
        val speed = 650f + (i % 5) * 110f
        val y = ((i * 167.3f + t * speed) % (size.height + 120f)) - 60f
        val x = ((i * 89.7f) % size.width) - y * 0.14f
        drawLine(Color(0x4464D2FF), Offset(x, y), Offset(x - 14f, y + 54f), strokeWidth = 2f)
    }
    val px = size.width * 0.32f
    val py = size.height * 0.62f
    drawCircle(Color(0xFF1A2138), 38f, Offset(px, py - 52f))
    drawRoundRect(Color(0xFF1F2A44), Offset(px - 40f, py - 10f), Size(80f, 130f), CornerRadius(28f, 28f))
    drawRoundRect(Color(0xAA64D2FF), Offset(px + 34f, py + 18f), Size(34f, 58f), CornerRadius(8f, 8f))
    drawRoundRect(Color(0xCC0A101C), Offset(px + 38f, py + 22f), Size(26f, 50f), CornerRadius(5f, 5f))
    drawCircle(Color(0xFF64D2FF), 9f, Offset(px + 51f, py + 50f))
}

private fun DrawScope.drawCharTang(cx: Float, cy: Float, scale: Float, active: Boolean, blush: Boolean, timeSec: Float) {
    val alpha = if (active) 1f else 0.76f
    val s = scale
    if (active) {
        drawCircle(Color(0x3330D158), 190f * s, Offset(cx, cy + 20f * s))
    }
    drawRoundRect(
        color = Color(0xFF274B75).copy(alpha = alpha),
        topLeft = Offset(cx - 112f * s, cy + 40f * s),
        size = Size(224f * s, 260f * s),
        cornerRadius = CornerRadius(86f * s, 86f * s)
    )
    drawRoundRect(
        color = Color(0xFF39A7D6).copy(alpha = alpha),
        topLeft = Offset(cx - 78f * s, cy + 48f * s),
        size = Size(156f * s, 210f * s),
        cornerRadius = CornerRadius(56f * s, 56f * s)
    )
    drawCircle(Color(0xFFF7D8C0).copy(alpha = alpha), 74f * s, Offset(cx, cy - 20f * s))
    drawArc(
        color = Color(0xFF5B3A29).copy(alpha = alpha),
        startAngle = 185f,
        sweepAngle = 175f,
        useCenter = true,
        topLeft = Offset(cx - 82f * s, cy - 104f * s),
        size = Size(164f * s, 140f * s)
    )
    drawOval(Color(0xFF231816).copy(alpha = alpha), Offset(cx - 44f * s, cy - 24f * s), Size(20f * s, 24f * s))
    drawOval(Color(0xFF231816).copy(alpha = alpha), Offset(cx + 24f * s, cy - 24f * s), Size(20f * s, 24f * s))
    drawCircle(Color.White.copy(alpha = alpha), 4f * s, Offset(cx - 34f * s, cy - 18f * s))
    drawCircle(Color.White.copy(alpha = alpha), 4f * s, Offset(cx + 34f * s, cy - 18f * s))
    if (blush) {
        drawOval(Color(0x77FF6B8B), Offset(cx - 56f * s, cy - 2f * s), Size(26f * s, 14f * s))
        drawOval(Color(0x77FF6B8B), Offset(cx + 30f * s, cy - 2f * s), Size(26f * s, 14f * s))
    }
    drawArc(
        color = Color(0xFF9B4A45).copy(alpha = alpha),
        startAngle = 20f,
        sweepAngle = 140f,
        useCenter = false,
        topLeft = Offset(cx - 14f * s, cy + 8f * s),
        size = Size(28f * s, 18f * s),
        style = Stroke(3f * s)
    )
}

private fun DrawScope.drawCharChen(cx: Float, cy: Float, scale: Float, active: Boolean, blush: Boolean, timeSec: Float) {
    val alpha = if (active) 1f else 0.76f
    val s = scale
    if (active) {
        drawCircle(Color(0x33FF4D8D), 195f * s, Offset(cx, cy + 16f * s))
    }
    drawRoundRect(
        color = Color(0xFF181C2C).copy(alpha = alpha),
        topLeft = Offset(cx - 118f * s, cy + 32f * s),
        size = Size(236f * s, 270f * s),
        cornerRadius = CornerRadius(84f * s, 84f * s)
    )
    drawRoundRect(
        color = Color(0xFF7E5BEF).copy(alpha = alpha),
        topLeft = Offset(cx - 56f * s, cy + 36f * s),
        size = Size(112f * s, 90f * s),
        cornerRadius = CornerRadius(32f * s, 32f * s)
    )
    drawCircle(Color(0xFFF4DEC8).copy(alpha = alpha), 76f * s, Offset(cx, cy - 26f * s))
    drawArc(
        color = Color(0xFF161A28).copy(alpha = alpha),
        startAngle = 175f,
        sweepAngle = 195f,
        useCenter = true,
        topLeft = Offset(cx - 86f * s, cy - 114f * s),
        size = Size(172f * s, 148f * s)
    )
    drawRoundRect(
        color = Color(0xFF161A28).copy(alpha = alpha),
        topLeft = Offset(cx - 78f * s, cy - 66f * s),
        size = Size(54f * s, 26f * s),
        cornerRadius = CornerRadius(12f * s, 12f * s)
    )
    drawLine(Color(0xFF232842).copy(alpha = alpha), Offset(cx - 46f * s, cy - 28f * s), Offset(cx - 14f * s, cy - 24f * s), strokeWidth = 5f * s, cap = StrokeCap.Round)
    drawLine(Color(0xFF232842).copy(alpha = alpha), Offset(cx + 16f * s, cy - 24f * s), Offset(cx + 48f * s, cy - 28f * s), strokeWidth = 5f * s, cap = StrokeCap.Round)
    drawLine(Color(0xFF222838).copy(alpha = alpha), Offset(cx - 14f * s, cy + 12f * s), Offset(cx + 14f * s, cy + 10f * s), strokeWidth = 3.5f * s, cap = StrokeCap.Round)
    if (blush) {
        drawOval(Color(0x88FF5C8A), Offset(cx - 58f * s, cy - 4f * s), Size(26f * s, 14f * s))
        drawOval(Color(0x88FF5C8A), Offset(cx + 32f * s, cy - 4f * s), Size(26f * s, 14f * s))
        drawCircle(Color(0x99FF5C8A), 10f * s, Offset(cx - 82f * s, cy - 12f * s))
    }
}

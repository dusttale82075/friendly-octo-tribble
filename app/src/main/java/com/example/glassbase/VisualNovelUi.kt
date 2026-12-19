package com.example.glassbase

import android.app.Activity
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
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
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlinx.coroutines.delay
import kotlin.math.cos
import kotlin.math.sin

val DEFAULT_STORY_SCRIPT = """
NODE start
旁白：周五社团活动后，中学游戏社活动室。项目卡在最终文本，唐德被留下改稿，陈某还在敲代码。
旁白：张某茹抱着一摞资料进来，放到桌上，笑着看了一眼两人。
C[smile]：唐德，你又陪社长留到最后啊？
A：张同学，你也没走。
C：我送完资料就走。你们继续。
旁白：张某茹关门离开。活动室只剩键盘声。
A：前辈，你还不走？
B：我习惯。
A：那我陪你。
B[tsundere]：随你。
OPT 1：递咖啡
EFFECT：好感+1
NEXT：s1_coffee
OPT 2：安静收拾桌面
EFFECT：无
NEXT：s1_quiet

NODE s1_coffee
旁白：唐德把热咖啡放到陈某手边。陈某停了一下。
B：谢。
B[blush]：糖多了。
A：前辈明明喝了。
B[tsundere]：闭嘴。
旁白：陈某耳尖微红，继续敲代码。
NEXT：s2_rain

NODE s1_quiet
旁白：唐德安静收拾桌面。陈某瞥了他一眼。
B：明天别迟到。
A：嗯。
旁白：活动室只剩键盘声。
NEXT：s2_rain

NODE s2_rain
旁白：雨夜，中学校门口。只有陈某带了一把伞。
B：你带伞没？
A：没。
B[annoyed]：麻烦。
旁白：张某茹从后面跑来，手里多拿了一把折叠伞。
C[smile]：唐德，我多带一把，你用。
旁白：陈某看了张某茹一眼，又看向唐德。
OPT 1：接张某茹的伞
EFFECT：flag_张=1
NEXT：s3_zhang
OPT 2：靠近陈某共伞
EFFECT：好感+1；flag_伞=1
NEXT：s3_umbrella
OPT 3：冲进雨里
EFFECT：好感-1
NEXT：s3_run

NODE s3_zhang
旁白：唐德接过伞。张某茹压低声音，半开玩笑。
C[smile]：唐德，你是不是喜欢社长？
A[blush]：
OPT 1：坦白
EFFECT：好感+1；flag_张=1
NEXT：s4_roof
OPT 2：否认
EFFECT：好感-1；flag_张=0
NEXT：s4_roof

NODE s3_umbrella
旁白：伞很小，两人肩膀碰在一起。陈某往旁边让了让。
B[annoyed]：靠太近。
A：伞小。
B：那就走快点。
旁白：陈某没再让开。
NEXT：s4_roof

NODE s3_run
旁白：唐德冲进雨里。陈某追出来，把伞塞给他。
B[angry]：笨蛋。
A：前辈？
B：明天感冒别找我请假。
旁白：陈某转身跑回雨里。
NEXT：s4_roof

NODE s4_roof
旁白：周一天台，项目提交成功。风很大。
旁白：张某茹上楼叫唐德，看见两人站在栏杆边，停住脚步。
C[smile]：老师那边我帮你们拖五分钟。唐德，有话快说。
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
COND：好感>=2 && flag_天台==1 && (flag_张==1 || flag_伞==1)
TRUE：END HE
FALSE：END BE

END HE《半边伞》
旁白：天台风大。陈某看着远处，沉默几秒。
B[blush]：我也是。
B：伞下次还我，人别还。
A[happy]：好。
旁白：张某茹在楼梯口小声鼓掌，又赶紧装作看风景。
旁白：两只手在栏杆边碰了一下，没再分开。
结局：HE《半边伞》

END BE《未读消息》
B：是吗。那好好学习。
旁白：陈某转身下楼。张某茹想拦，没拦住。
旁白：唐德手机震动，未读消息：其实我也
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

private fun loadCharImage(context: Context, nameKey: String, expr: String): ImageBitmap? {
    if (expr.isNotEmpty() && expr != "normal") {
        val specific = loadAssetImage(context, "novel/${nameKey}_${expr}")
        if (specific != null) return specific
    }
    return loadAssetImage(context, "novel/$nameKey")
}

@Composable
fun VisualNovelApp() {
    val context = LocalContext.current
    val prefs = remember { context.getSharedPreferences("vn_saves", Context.MODE_PRIVATE) }
    val sfx = remember { SfxManager(context) }
    DisposableEffect(Unit) { onDispose { sfx.release() } }

    val scriptText = remember {
        try {
            context.assets.open("story.txt").bufferedReader(Charsets.UTF_8).use { it.readText() }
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
    val bgTitle = remember { loadAssetImage(context, "novel/bg_title") }
    val charTangCache = remember { mutableMapOf<String, ImageBitmap?>() }
    val charChenCache = remember { mutableMapOf<String, ImageBitmap?>() }
    val charZhangCache = remember { mutableMapOf<String, ImageBitmap?>() }

    var textSpeedMs by remember { mutableStateOf(prefs.getInt("text_speed", 28)) }
    var volumePct by remember { mutableStateOf(prefs.getInt("volume", 80)) }
    var autoDelayMs by remember { mutableStateOf(prefs.getInt("auto_delay", 1300)) }

    LaunchedEffect(volumePct) {
        sfx.volume = volumePct / 100f
        prefs.edit().putInt("volume", volumePct).apply()
    }
    LaunchedEffect(textSpeedMs) {
        prefs.edit().putInt("text_speed", textSpeedMs).apply()
    }
    LaunchedEffect(autoDelayMs) {
        prefs.edit().putInt("auto_delay", autoDelayMs).apply()
    }

    var screen by remember { mutableStateOf("title") }
    var soundOn by remember { mutableStateOf(true) }
    var timeSec by remember { mutableStateOf(0f) }
    var shakeAmp by remember { mutableStateOf(0f) }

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

    LaunchedEffect(engine.currentNodeId, engine.lineIndex, engine.phase, textSpeedMs) {
        val line = engine.currentLine()
        if (line != null && line.speaker == "FX") {
            shakeAmp = 16f
            delay(60L)
            engine.nextLine()
            visibleChars = 0
            return@LaunchedEffect
        }
        if (engine.phase == VnPhase.DIALOGUE && line != null) {
            visibleChars = 0
            val total = line.text.length
            var i = 0
            while (i < total) {
                delay(textSpeedMs.toLong().coerceAtLeast(8L))
                i++
                visibleChars = i
                if (!fastSkip && i % 3 == 1) sfx.playTick()
            }
        } else {
            visibleChars = line?.text?.length ?: 0
        }
    }

    LaunchedEffect(shakeAmp) {
        if (shakeAmp > 0f) {
            delay(120L)
            shakeAmp = 0f
        }
    }

    var showHistory by remember { mutableStateOf(false) }
    var showMenu by remember { mutableStateOf(false) }
    var showSavePanel by remember { mutableStateOf(false) }
    var showLoadPanel by remember { mutableStateOf(false) }
    var showStatusPanel by remember { mutableStateOf(false) }
    var showSettingsPanel by remember { mutableStateOf(false) }
    var hideHud by remember { mutableStateOf(false) }
    var autoMode by remember { mutableStateOf(false) }
    var fastSkip by remember { mutableStateOf(false) }
    var bannerText by remember { mutableStateOf("") }

    LaunchedEffect(soundOn) {
        sfx.enabled = soundOn
    }

    LaunchedEffect(screen, engine.activeScene, soundOn, volumePct) {
        val key = if (screen == "title") null else when (engine.activeScene) {
            VnScene.CLUB -> "club"
            VnScene.RAIN -> "rain"
            VnScene.ROOF -> "roof"
            VnScene.HE -> "he"
            VnScene.BE -> "be"
        }
        sfx.updateBgm(key)
    }

    var lastScene by remember { mutableStateOf(engine.activeScene) }
    LaunchedEffect(screen, engine.activeScene) {
        if (screen == "game" && engine.activeScene != lastScene) {
            sfx.playTransition()
            lastScene = engine.activeScene
        }
    }

    LaunchedEffect(engine.phase, engine.currentEndCode) {
        if (engine.phase == VnPhase.ENDING) {
            sfx.playEnding(engine.currentEndCode == "HE")
            val set = prefs.getStringSet("endings", emptySet())?.toMutableSet() ?: mutableSetOf()
            set.add(engine.currentEndCode)
            prefs.edit().putStringSet("endings", set).apply()
            prefs.edit().putString("auto", engine.saveToJson()).apply()
        }
    }

    LaunchedEffect(engine.currentNodeId, engine.lineIndex, engine.phase) {
        if (screen == "game" && engine.phase != VnPhase.ENDING) {
            prefs.edit().putString("auto", engine.saveToJson()).apply()
        }
    }

    LaunchedEffect(engine.effectBannerTick) {
        if (engine.effectBanner.isNotEmpty()) {
            bannerText = engine.effectBanner
            delay(1400L)
            bannerText = ""
        }
    }

    LaunchedEffect(autoMode, engine.phase, engine.currentNodeId, engine.lineIndex, autoDelayMs) {
        if (autoMode && engine.phase == VnPhase.DIALOGUE) {
            delay(autoDelayMs.toLong().coerceAtLeast(300L))
            engine.nextLine()
        }
    }

    LaunchedEffect(fastSkip, engine.phase, engine.currentNodeId, engine.lineIndex) {
        if (fastSkip && engine.phase == VnPhase.DIALOGUE) {
            while (fastSkip && engine.phase == VnPhase.DIALOGUE) {
                engine.nextLine()
                delay(70L)
            }
        }
    }

    fun advance() {
        if (engine.phase == VnPhase.DIALOGUE) {
            val full = curLine?.text?.length ?: 0
            if (visibleChars < full) visibleChars = full else engine.nextLine()
        }
    }

    fun saveToSlot(slot: String) {
        prefs.edit().putString("slot_$slot", engine.saveToJson()).apply()
    }

    fun loadFromSlot(slot: String): Boolean {
        val json = prefs.getString("slot_$slot", null) ?: return false
        return engine.loadFromJson(json)
    }

    fun slotSummary(slot: String): String {
        val json = prefs.getString("slot_$slot", null) ?: return "空存档"
        val nodeId = Regex("\"nodeId\"\\s*:\\s*\"(.*?)\"").find(json)?.groupValues?.get(1) ?: "未知"
        val ts = Regex("\"timestamp\"\\s*:\\s*(\\d+)").find(json)?.groupValues?.get(1)?.toLongOrNull() ?: 0L
        val fmt = SimpleDateFormat("MM-dd HH:mm", Locale.getDefault())
        return "$nodeId  ${fmt.format(Date(ts))}"
    }

    if (screen == "title") {
        val endings = prefs.getStringSet("endings", emptySet()) ?: emptySet()
        Box(modifier = Modifier.fillMaxSize().background(Color(0xFF070B14))) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                if (bgTitle != null) {
                    drawImage(
                        image = bgTitle,
                        dstOffset = IntOffset(0, 0),
                        dstSize = IntSize(size.width.toInt().coerceAtLeast(1), size.height.toInt().coerceAtLeast(1))
                    )
                } else {
                    drawTitleScene(timeSec)
                }
            }
            Column(
                modifier = Modifier.align(Alignment.CenterStart).padding(start = 80.dp),
                horizontalAlignment = Alignment.Start
            ) {
                Text("半边伞", color = Color.White, fontSize = 58.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(8.dp))
                Text("Half Umbrella  中学游戏社视觉小说", color = Color(0xFFB8E6FF), fontSize = 18.sp)
                Spacer(Modifier.height(6.dp))
                Text("结局收集 ${endings.size}/2    HE:${if (endings.contains("HE")) "✓" else ""}  BE:${if (endings.contains("BE")) "✓" else ""}", color = Color(0xFFFFD60A), fontSize = 13.sp)
                Spacer(Modifier.height(28.dp))
                TitleButton("开始游戏") {
                    sfx.playSelect()
                    engine.restart()
                    screen = "game"
                }
                Spacer(Modifier.height(12.dp))
                TitleButton("读取存档") {
                    sfx.playClick()
                    showLoadPanel = true
                }
                Spacer(Modifier.height(12.dp))
                TitleButton(if (soundOn) "音效：开" else "音效：关") {
                    soundOn = !soundOn
                    sfx.enabled = soundOn
                    sfx.playClick()
                }
                Spacer(Modifier.height(12.dp))
                TitleButton("退出游戏") {
                    sfx.playClick()
                    (context as? Activity)?.finish()
                }
            }
        }
    } else {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFF070B14))
                .pointerInput(engine.currentNodeId, engine.lineIndex, engine.phase, visibleChars, showMenu, showHistory, showSavePanel, showLoadPanel, showStatusPanel, showSettingsPanel) {
                    detectTapGestures {
                        if (!showMenu && !showHistory && !showSavePanel && !showLoadPanel && !showStatusPanel && !showSettingsPanel) {
                            sfx.playClick()
                            advance()
                        }
                    }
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

                val sx = if (shakeAmp > 0f) sin(timeSec * 90f) * shakeAmp else 0f
                val sy = if (shakeAmp > 0f) cos(timeSec * 110f) * shakeAmp else 0f
                translate(sx, sy) {
                    if (!hideHud && engine.activeScene != VnScene.HE && engine.activeScene != VnScene.BE) {
                        val line = curLine
                        val ordered = listOf("唐德", "张某茹", "陈某").filter { it in engine.visibleSpeakers }
                        val slots = when (ordered.size) {
                            1 -> listOf(0.5f)
                            2 -> listOf(0.32f, 0.68f)
                            3 -> listOf(0.2f, 0.5f, 0.8f)
                            else -> emptyList()
                        }
                        val scaleFactor = when (ordered.size) {
                            1 -> 1.2f
                            2 -> 1.0f
                            else -> 0.85f
                        }
                        val sw = size.width
                        val sh = size.height
                        for (idx in ordered.indices) {
                            val name = ordered[idx]
                            val slot = slots.getOrElse(idx) { 0.5f }
                            val isSpeaker = line == null || line.speakers.isEmpty() || line.speakers.contains(name)
                            val bob = if (isSpeaker) sin(timeSec * 4f) * 4f else 0f
                            val expr = if (line != null && line.speakers.contains(name)) engine.currentExpr else "normal"
                            val key = when (name) { "唐德" -> "char_tang"; "陈某" -> "char_chen"; else -> "char_zhang" }
                            val cache = when (name) { "唐德" -> charTangCache; "陈某" -> charChenCache; else -> charZhangCache }
                            val img = cache.getOrPut(expr) { loadCharImage(context, key, expr) }
                            if (img != null) {
                                val baseW = minOf(sw * 0.26f, sh * 0.62f / 1.35f) * scaleFactor
                                val dw = baseW
                                val dh = dw * 1.35f
                                val x = sw * slot - dw / 2f
                                val y = (sh * 0.66f - dh).coerceAtLeast(sh * 0.02f)
                                drawImage(
                                    image = img,
                                    dstOffset = IntOffset(x.toInt(), (y + bob).toInt()),
                                    dstSize = IntSize(dw.toInt(), dh.toInt())
                                )
                            } else {
                                val scale = minOf(sw / 1050f, sh / 460f) * scaleFactor
                                val cy = sh * 0.56f + bob
                                val blush = expr == "blush" || expr == "happy" || (line != null && line.text.contains("喜欢"))
                                val smile = expr == "smile" || expr == "happy"
                                val angry = expr == "angry" || expr == "annoyed" || expr == "tsundere"
                                when (name) {
                                    "唐德" -> drawCharTang(sw * slot, cy, scale, isSpeaker, blush, smile, angry, timeSec)
                                    "陈某" -> drawCharChen(sw * slot, cy, scale, isSpeaker, blush, smile, angry, timeSec)
                                    else -> drawCharZhang(sw * slot, cy, scale, isSpeaker, blush, smile, angry, timeSec)
                                }
                            }
                        }
                    }
                }
            }

            if (!hideHud) {
                Row(
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 10.dp)
                        .clip(RoundedCornerShape(18.dp))
                        .background(Color(0xB80B1222))
                        .border(1.dp, Color(0x44FFFFFF), RoundedCornerShape(18.dp))
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("半边伞", color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.width(12.dp))
                    Text("文字速度 ${textSpeedMs}ms  音量 ${volumePct}%", color = Color.White.copy(alpha = 0.6f), fontSize = 11.sp)
                    Spacer(Modifier.weight(1f))
                    if (engine.canRollback) {
                        Text(
                            "回退",
                            color = Color.White.copy(alpha = 0.9f),
                            fontSize = 12.sp,
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .background(Color(0x33FFFFFF))
                                .clickable { if (engine.rollback()) sfx.playClick() }
                                .padding(horizontal = 10.dp, vertical = 5.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                    }
                    Text(
                        "菜单",
                        color = Color.White.copy(alpha = 0.9f),
                        fontSize = 12.sp,
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .background(Color(0x33FFFFFF))
                            .clickable { showMenu = true }
                            .padding(horizontal = 10.dp, vertical = 5.dp)
                    )
                }
            }

            if (bannerText.isNotEmpty()) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .padding(top = 64.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(Color(0xCC00B8A9))
                        .padding(horizontal = 14.dp, vertical = 6.dp)
                ) {
                    Text(bannerText, color = Color(0xFF031B19), fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
            }

            if (engine.phase == VnPhase.OPTIONS) {
                val opts = engine.availableOptions()
                Column(
                    modifier = Modifier
                        .align(Alignment.Center)
                        .fillMaxWidth(0.52f)
                        .padding(bottom = 40.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    opts.forEach { opt ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(18.dp))
                                .background(Color(0xDD121B30))
                                .border(1.2.dp, Color(0x8878D8FF), RoundedCornerShape(18.dp))
                                .clickable {
                                    sfx.playSelect()
                                    engine.selectOption(opt)
                                }
                                .padding(horizontal = 16.dp, vertical = 13.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("▶", color = Color(0xFF30D158), fontSize = 14.sp, fontWeight = FontWeight.Bold)
                            Spacer(Modifier.width(10.dp))
                            Text(opt.text, color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            }

            if (engine.phase != VnPhase.ENDING && !hideHud) {
                val speaker = curLine?.speaker ?: "旁白"
                val fullText = curLine?.text ?: ""
                val shown = fullText.take(visibleChars.coerceIn(0, fullText.length))
                val badgeColor = when {
                    speaker.contains("唐德") && speaker.contains("陈某") -> Color(0xFF64D2FF)
                    speaker.contains("唐德") -> Color(0xFF30D158)
                    speaker.contains("陈某") -> Color(0xFFFF4D8D)
                    speaker.contains("张某茹") -> Color(0xFFB388FF)
                    speaker == "结局" -> Color(0xFFFFD60A)
                    else -> Color(0xFFB8C4D9)
                }
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 10.dp)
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
                            .clip(RoundedCornerShape(22.dp))
                            .background(Color(0xDD0C1528))
                            .border(1.2.dp, Color(0x55FFFFFF), RoundedCornerShape(22.dp))
                            .padding(horizontal = 18.dp, vertical = 14.dp)
                    ) {
                        Column(modifier = Modifier.fillMaxWidth()) {
                            Text(
                                text = shown,
                                color = Color(0xFFF2F6FF),
                                fontSize = 16.sp,
                                lineHeight = 23.sp,
                                modifier = Modifier.fillMaxWidth()
                            )
                            Spacer(Modifier.height(4.dp))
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
                            .fillMaxWidth(0.55f)
                            .clip(RoundedCornerShape(26.dp))
                            .background(Color(0xEE0F182C))
                            .border(1.5.dp, accent.copy(alpha = 0.75f), RoundedCornerShape(26.dp))
                            .padding(22.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(if (isHe) "HE 结局" else "BE 结局", color = accent, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.height(8.dp))
                        Text(engine.currentEndTitle, color = Color.White, fontSize = 28.sp, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.height(12.dp))
                        Text("最终好感：${engine.vars["好感"] ?: 0}", color = Color(0xFFFF8FB3), fontSize = 14.sp)
                        Text("共伞：${engine.vars["flag_伞"] ?: 0}  天台：${engine.vars["flag_天台"] ?: 0}  张：${engine.vars["flag_张"] ?: 0}", color = Color(0xFF78D8FF), fontSize = 13.sp)
                        Spacer(Modifier.height(16.dp))
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(16.dp))
                                .background(Color(0xFF00B8A9))
                                .clickable {
                                    sfx.playSelect()
                                    engine.restart()
                                    screen = "title"
                                }
                                .padding(vertical = 13.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("返回标题", color = Color(0xFF031B19), fontSize = 16.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            if (showMenu) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color(0xAA000000))
                        .clickable { showMenu = false }
                        .padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth(0.42f)
                            .clip(RoundedCornerShape(22.dp))
                            .background(Color(0xEE101A2E))
                            .border(1.dp, Color(0x55FFFFFF), RoundedCornerShape(22.dp))
                            .padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text("系统菜单", color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                        MenuButton("存档") { showMenu = false; showSavePanel = true }
                        MenuButton("读档") { showMenu = false; showLoadPanel = true }
                        MenuButton("设置") { showMenu = false; showSettingsPanel = true }
                        MenuButton("状态查看") { showMenu = false; showStatusPanel = true }
                        MenuButton("历史记录") { showMenu = false; showHistory = true }
                        MenuButton("回退一步") { showMenu = false; if (engine.rollback()) sfx.playClick() }
                        MenuButton(if (autoMode) "关闭自动播放" else "自动播放") { autoMode = !autoMode; fastSkip = false; showMenu = false }
                        MenuButton(if (fastSkip) "停止快进" else "快进") { fastSkip = !fastSkip; autoMode = false; showMenu = false }
                        MenuButton(if (hideHud) "显示界面" else "隐藏界面") { hideHud = !hideHud; showMenu = false }
                        MenuButton(if (soundOn) "音效：开" else "音效：关") { soundOn = !soundOn; sfx.enabled = soundOn; showMenu = false }
                        MenuButton("返回标题") { showMenu = false; screen = "title" }
                        MenuButton("重新开始") { showMenu = false; engine.restart() }
                    }
                }
            }

            if (showSettingsPanel) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color(0xCC000000))
                        .clickable { showSettingsPanel = false }
                        .padding(20.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth(0.46f)
                            .clip(RoundedCornerShape(22.dp))
                            .background(Color(0xEE101A2E))
                            .border(1.dp, Color(0x55FFFFFF), RoundedCornerShape(22.dp))
                            .padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text("设置", color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("文字速度", color = Color.White.copy(alpha = 0.85f), fontSize = 14.sp)
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                MiniChoice("慢", selected = textSpeedMs >= 44) { textSpeedMs = 48; sfx.playClick() }
                                MiniChoice("中", selected = textSpeedMs in 20..43) { textSpeedMs = 28; sfx.playClick() }
                                MiniChoice("快", selected = textSpeedMs < 20) { textSpeedMs = 12; sfx.playClick() }
                            }
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("主音量", color = Color.White.copy(alpha = 0.85f), fontSize = 14.sp)
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                MiniChoice("低", selected = volumePct <= 40) { volumePct = 30; sfx.playClick() }
                                MiniChoice("中", selected = volumePct in 41..75) { volumePct = 60; sfx.playClick() }
                                MiniChoice("高", selected = volumePct > 75) { volumePct = 90; sfx.playClick() }
                            }
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("自动延迟", color = Color.White.copy(alpha = 0.85f), fontSize = 14.sp)
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                MiniChoice("短", selected = autoDelayMs <= 800) { autoDelayMs = 700; sfx.playClick() }
                                MiniChoice("中", selected = autoDelayMs in 801..1600) { autoDelayMs = 1300; sfx.playClick() }
                                MiniChoice("长", selected = autoDelayMs > 1600) { autoDelayMs = 2200; sfx.playClick() }
                            }
                        }
                        MenuButton("关闭") { showSettingsPanel = false }
                    }
                }
            }

            if (showStatusPanel) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color(0xCC000000))
                        .clickable { showStatusPanel = false }
                        .padding(20.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth(0.42f)
                            .clip(RoundedCornerShape(22.dp))
                            .background(Color(0xEE101A2E))
                            .border(1.dp, Color(0x55FFFFFF), RoundedCornerShape(22.dp))
                            .padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text("当前状态", color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                        Text("好感：${engine.vars["好感"] ?: 0}", color = Color(0xFFFF8FB3), fontSize = 14.sp)
                        Text("共伞 flag：${engine.vars["flag_伞"] ?: 0}", color = Color(0xFF78D8FF), fontSize = 14.sp)
                        Text("天台 flag：${engine.vars["flag_天台"] ?: 0}", color = Color(0xFFFFD60A), fontSize = 14.sp)
                        Text("张某茹 flag：${engine.vars["flag_张"] ?: 0}", color = Color(0xFFB388FF), fontSize = 14.sp)
                        MenuButton("关闭") { showStatusPanel = false }
                    }
                }
            }

            if (showSavePanel) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color(0xCC000000))
                        .clickable { showSavePanel = false }
                        .padding(20.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth(0.48f)
                            .clip(RoundedCornerShape(22.dp))
                            .background(Color(0xEE101A2E))
                            .border(1.dp, Color(0x55FFFFFF), RoundedCornerShape(22.dp))
                            .padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text("保存进度", color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                        for (slot in listOf("1", "2", "3")) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(Color(0x33FFFFFF))
                                    .clickable { saveToSlot(slot); sfx.playSelect(); showSavePanel = false }
                                    .padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("槽位 $slot", color = Color(0xFF78D8FF), fontSize = 14.sp, fontWeight = FontWeight.Bold)
                                Spacer(Modifier.width(10.dp))
                                Text(slotSummary(slot), color = Color.White.copy(alpha = 0.8f), fontSize = 12.sp)
                            }
                        }
                        MenuButton("关闭") { showSavePanel = false }
                    }
                }
            }

            if (showLoadPanel) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color(0xCC000000))
                        .clickable { showLoadPanel = false }
                        .padding(20.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth(0.48f)
                            .clip(RoundedCornerShape(22.dp))
                            .background(Color(0xEE101A2E))
                            .border(1.dp, Color(0x55FFFFFF), RoundedCornerShape(22.dp))
                            .padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text("读取进度", color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                        for (slot in listOf("auto", "1", "2", "3")) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(Color(0x33FFFFFF))
                                    .clickable {
                                        if (loadFromSlot(slot)) {
                                            sfx.playSelect()
                                            showLoadPanel = false
                                            screen = "game"
                                        }
                                    }
                                    .padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(if (slot == "auto") "自动存档" else "槽位 $slot", color = Color(0xFFFFD60A), fontSize = 14.sp, fontWeight = FontWeight.Bold)
                                Spacer(Modifier.width(10.dp))
                                Text(slotSummary(slot), color = Color.White.copy(alpha = 0.8f), fontSize = 12.sp)
                            }
                        }
                        MenuButton("关闭") { showLoadPanel = false }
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
                            .fillMaxWidth(0.52f)
                            .clip(RoundedCornerShape(22.dp))
                            .background(Color(0xEE101A2E))
                            .border(1.dp, Color(0x55FFFFFF), RoundedCornerShape(22.dp))
                            .padding(16.dp)
                    ) {
                        Text("剧情回顾", color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.height(10.dp))
                        Column(
                            modifier = Modifier
                                .height(280.dp)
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
                        MenuButton("关闭") { showHistory = false }
                    }
                }
            }
        }
    }

    if (showLoadPanel && screen == "title") {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xCC000000))
                .clickable { showLoadPanel = false }
                .padding(20.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth(0.48f)
                    .clip(RoundedCornerShape(22.dp))
                    .background(Color(0xEE101A2E))
                    .border(1.dp, Color(0x55FFFFFF), RoundedCornerShape(22.dp))
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text("读取进度", color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                for (slot in listOf("auto", "1", "2", "3")) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color(0x33FFFFFF))
                            .clickable {
                                if (loadFromSlot(slot)) {
                                    sfx.playSelect()
                                    showLoadPanel = false
                                    screen = "game"
                                }
                            }
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(if (slot == "auto") "自动存档" else "槽位 $slot", color = Color(0xFFFFD60A), fontSize = 14.sp, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.width(10.dp))
                        Text(slotSummary(slot), color = Color.White.copy(alpha = 0.8f), fontSize = 12.sp)
                    }
                }
                MenuButton("关闭") { showLoadPanel = false }
            }
        }
    }
}

@Composable
private fun TitleButton(text: String, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .width(240.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(Color(0x990C1528))
            .border(1.dp, Color(0x8878D8FF), RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 13.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(text, color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
private fun MenuButton(text: String, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(Color(0x33FFFFFF))
            .clickable(onClick = onClick)
            .padding(vertical = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(text, color = Color.White, fontSize = 14.sp)
    }
}

@Composable
private fun MiniChoice(text: String, selected: Boolean, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(10.dp))
            .background(if (selected) Color(0xFF00B8A9) else Color(0x33FFFFFF))
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 6.dp)
    ) {
        Text(text, color = if (selected) Color(0xFF031B19) else Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
    }
}

private fun DrawScope.drawTitleScene(t: Float) {
    drawRect(Brush.verticalGradient(listOf(Color(0xFF050915), Color(0xFF10203F), Color(0xFF070B16))))
    drawCircle(Color(0x33FFD60A), 240f, Offset(size.width * 0.78f, size.height * 0.28f))
    drawCircle(Color(0x55FFE08A), 55f, Offset(size.width * 0.78f, size.height * 0.28f))
    for (i in 0 until 80) {
        val speed = 700f + (i % 7) * 120f
        val y = ((i * 173.1f + t * speed) % (size.height + 200f)) - 100f
        val x = ((i * 97.3f) % size.width) - y * 0.16f
        drawLine(Color(0x4464D2FF), Offset(x, y), Offset(x - 16f, y + 68f), strokeWidth = 2.2f, cap = StrokeCap.Round)
    }
    val ux = size.width * 0.82f
    val uy = size.height * 0.64f
    drawArc(Color(0x9978D8FF), 180f, 180f, true, Offset(ux - 150f, uy - 140f), Size(300f, 250f))
    drawLine(Color(0xFFB8E6FF), Offset(ux, uy - 140f), Offset(ux, uy + 120f), strokeWidth = 5f)
}

private fun DrawScope.drawClubScene(t: Float) {
    drawRect(Brush.verticalGradient(listOf(Color(0xFF12172B), Color(0xFF1C2238), Color(0xFF111526))))
    drawRoundRect(color = Color(0x33FFB86B), topLeft = Offset(size.width * 0.56f, size.height * 0.08f), size = Size(size.width * 0.38f, size.height * 0.34f), cornerRadius = CornerRadius(18f, 18f))
    drawRect(color = Color(0xFF2A3350), topLeft = Offset(size.width * 0.06f, size.height * 0.14f), size = Size(size.width * 0.28f, size.height * 0.2f))
    drawRect(color = Color(0xFF3B4668), topLeft = Offset(size.width * 0.06f, size.height * 0.74f), size = Size(size.width * 0.88f, size.height * 0.04f))
    drawRoundRect(color = Color(0xFF0A0E1A), topLeft = Offset(size.width * 0.56f, size.height * 0.46f), size = Size(size.width * 0.3f, size.height * 0.2f), cornerRadius = CornerRadius(12f, 12f))
    val glow = 0.5f + 0.5f * sin(t * 2f)
    drawLine(Color(0xFF64D2FF), Offset(size.width * 0.6f, size.height * 0.52f), Offset(size.width * 0.78f, size.height * 0.52f), strokeWidth = 3f + glow * 2f)
    drawLine(Color(0xFF30D158), Offset(size.width * 0.6f, size.height * 0.56f), Offset(size.width * 0.72f, size.height * 0.56f), strokeWidth = 3f)
}

private fun DrawScope.drawRainScene(t: Float) {
    drawRect(Brush.verticalGradient(listOf(Color(0xFF050915), Color(0xFF0E1B34), Color(0xFF060A14))))
    drawCircle(Color(0x55FFD60A), 140f, Offset(size.width * 0.22f, size.height * 0.28f))
    drawCircle(Color(0xFFFFE08A), 18f, Offset(size.width * 0.22f, size.height * 0.28f))
    for (i in 0 until 60) {
        val speed = 700f + (i % 7) * 120f
        val y = ((i * 173.1f + t * speed) % (size.height + 200f)) - 100f
        val x = ((i * 97.3f) % size.width) - y * 0.16f
        drawLine(Color(0x5564D2FF), Offset(x, y), Offset(x - 16f, y + 68f), strokeWidth = 2.4f, cap = StrokeCap.Round)
    }
}

private fun DrawScope.drawRoofScene(t: Float) {
    drawRect(Brush.verticalGradient(listOf(Color(0xFF3B82D6), Color(0xFF8CC8F5), Color(0xFFFFE2B8))))
    drawCircle(Color(0x66FFF3C4), 120f, Offset(size.width * 0.8f, size.height * 0.18f))
    drawCircle(Color(0xFFFFF8DC), 36f, Offset(size.width * 0.8f, size.height * 0.18f))
    drawRect(Color(0x66243B66), Offset(0f, size.height * 0.56f), Size(size.width, size.height * 0.18f))
    drawRect(Color(0xFF2A4370), Offset(0f, size.height * 0.68f), Size(size.width, 12f))
    for (i in 0 until 9) {
        val x = size.width * i / 8f
        drawLine(Color(0xFF1E3256), Offset(x, size.height * 0.68f), Offset(x, size.height), strokeWidth = 7f)
    }
}

private fun DrawScope.drawHeScene(t: Float) {
    drawRect(Brush.verticalGradient(listOf(Color(0xFFFFB86B), Color(0xFFFF7E9D), Color(0xFF6A5ACD))))
    drawCircle(Color(0x66FFF8DC), 150f, Offset(size.width * 0.5f, size.height * 0.34f))
    drawRect(Color(0x552B214A), Offset(0f, size.height * 0.7f), Size(size.width, size.height * 0.3f))
    drawLine(Color(0xCCFFFFFF), Offset(0f, size.height * 0.7f), Offset(size.width, size.height * 0.7f), strokeWidth = 6f)
    val sy = size.height * 0.56f
    val s1x = size.width * 0.42f
    val s2x = size.width * 0.58f
    drawCircle(Color(0xFF1E2238), 34f, Offset(s1x, sy - 54f))
    drawRoundRect(Color(0xFF243B6B), Offset(s1x - 38f, sy - 16f), Size(76f, 120f), CornerRadius(30f, 30f))
    drawCircle(Color(0xFF2A1E3A), 34f, Offset(s2x, sy - 62f))
    drawRoundRect(Color(0xFF1B1F2E), Offset(s2x - 38f, sy - 24f), Size(76f, 128f), CornerRadius(30f, 30f))
    drawLine(Color(0xFFFFE4A8), Offset(s1x + 24f, sy + 28f), Offset(s2x - 24f, sy + 28f), strokeWidth = 8f, cap = StrokeCap.Round)
}

private fun DrawScope.drawBeScene(t: Float) {
    drawRect(Brush.verticalGradient(listOf(Color(0xFF080C17), Color(0xFF141E33), Color(0xFF060912))))
    drawRect(Color(0xFF0E1526), Offset(size.width * 0.56f, size.height * 0.2f), Size(size.width * 0.34f, size.height * 0.48f))
    drawLine(Color(0xFF2B3E66), Offset(size.width * 0.56f, size.height * 0.2f), Offset(size.width * 0.56f, size.height * 0.68f), strokeWidth = 6f)
    val px = size.width * 0.32f
    val py = size.height * 0.62f
    drawCircle(Color(0xFF1A2138), 30f, Offset(px, py - 44f))
    drawRoundRect(Color(0xFF1F2A44), Offset(px - 34f, py - 10f), Size(68f, 110f), CornerRadius(24f, 24f))
    drawRoundRect(Color(0xCC0A101C), Offset(px + 30f, py + 16f), Size(26f, 48f), CornerRadius(5f, 5f))
    drawCircle(Color(0xFF64D2FF), 8f, Offset(px + 43f, py + 40f))
}

private fun DrawScope.drawCharTang(cx: Float, cy: Float, scale: Float, active: Boolean, blush: Boolean, smile: Boolean, angry: Boolean, timeSec: Float) {
    val alpha = if (active) 1f else 0.72f
    val s = scale
    if (active) drawCircle(Color(0x3330D158), 190f * s, Offset(cx, cy + 20f * s))
    drawRoundRect(Color(0xFF274B75).copy(alpha = alpha), Offset(cx - 112f * s, cy + 40f * s), Size(224f * s, 260f * s), CornerRadius(86f * s, 86f * s))
    drawRoundRect(Color(0xFF39A7D6).copy(alpha = alpha), Offset(cx - 78f * s, cy + 48f * s), Size(156f * s, 210f * s), CornerRadius(56f * s, 56f * s))
    drawCircle(Color(0xFFF7D8C0).copy(alpha = alpha), 74f * s, Offset(cx, cy - 20f * s))
    drawArc(Color(0xFF5B3A29).copy(alpha = alpha), 185f, 175f, true, Offset(cx - 82f * s, cy - 104f * s), Size(164f * s, 140f * s))
    drawOval(Color(0xFF231816).copy(alpha = alpha), Offset(cx - 44f * s, cy - 24f * s), Size(20f * s, 24f * s))
    drawOval(Color(0xFF231816).copy(alpha = alpha), Offset(cx + 24f * s, cy - 24f * s), Size(20f * s, 24f * s))
    if (blush) {
        drawOval(Color(0x77FF6B8B), Offset(cx - 56f * s, cy - 2f * s), Size(26f * s, 14f * s))
        drawOval(Color(0x77FF6B8B), Offset(cx + 30f * s, cy - 2f * s), Size(26f * s, 14f * s))
    }
    if (angry) {
        drawLine(Color(0xFF9B4A45), Offset(cx - 16f * s, cy + 16f * s), Offset(cx + 16f * s, cy + 16f * s), strokeWidth = 4f * s, cap = StrokeCap.Round)
    } else if (smile) {
        drawArc(Color(0xFF9B4A45).copy(alpha = alpha), 20f, 140f, false, Offset(cx - 16f * s, cy + 6f * s), Size(32f * s, 20f * s), style = Stroke(3f * s))
    } else {
        drawArc(Color(0xFF9B4A45).copy(alpha = alpha), 20f, 140f, false, Offset(cx - 14f * s, cy + 8f * s), Size(28f * s, 18f * s), style = Stroke(3f * s))
    }
}

private fun DrawScope.drawCharChen(cx: Float, cy: Float, scale: Float, active: Boolean, blush: Boolean, smile: Boolean, angry: Boolean, timeSec: Float) {
    val alpha = if (active) 1f else 0.72f
    val s = scale
    if (active) drawCircle(Color(0x33FF4D8D), 195f * s, Offset(cx, cy + 16f * s))
    drawRoundRect(Color(0xFF181C2C).copy(alpha = alpha), Offset(cx - 118f * s, cy + 32f * s), Size(236f * s, 270f * s), CornerRadius(84f * s, 84f * s))
    drawRoundRect(Color(0xFF7E5BEF).copy(alpha = alpha), Offset(cx - 56f * s, cy + 36f * s), Size(112f * s, 90f * s), CornerRadius(32f * s, 32f * s))
    drawCircle(Color(0xFFF4DEC8).copy(alpha = alpha), 76f * s, Offset(cx, cy - 26f * s))
    drawArc(Color(0xFF161A28).copy(alpha = alpha), 175f, 195f, true, Offset(cx - 86f * s, cy - 114f * s), Size(172f * s, 148f * s))
    drawLine(Color(0xFF232842).copy(alpha = alpha), Offset(cx - 46f * s, cy - 28f * s), Offset(cx - 14f * s, cy - 24f * s), strokeWidth = 5f * s, cap = StrokeCap.Round)
    drawLine(Color(0xFF232842).copy(alpha = alpha), Offset(cx + 16f * s, cy - 24f * s), Offset(cx + 48f * s, cy - 28f * s), strokeWidth = 5f * s, cap = StrokeCap.Round)
    if (blush) {
        drawOval(Color(0x88FF5C8A), Offset(cx - 58f * s, cy - 4f * s), Size(26f * s, 14f * s))
        drawOval(Color(0x88FF5C8A), Offset(cx + 32f * s, cy - 4f * s), Size(26f * s, 14f * s))
    }
    if (angry) {
        drawLine(Color(0xFF222838), Offset(cx - 16f * s, cy + 14f * s), Offset(cx + 16f * s, cy + 14f * s), strokeWidth = 4f * s, cap = StrokeCap.Round)
    } else if (smile) {
        drawArc(Color(0xFF222838), 20f, 140f, false, Offset(cx - 16f * s, cy + 4f * s), Size(32f * s, 18f * s), style = Stroke(3.5f * s, cap = StrokeCap.Round))
    } else {
        drawLine(Color(0xFF222838).copy(alpha = alpha), Offset(cx - 14f * s, cy + 12f * s), Offset(cx + 14f * s, cy + 10f * s), strokeWidth = 3.5f * s, cap = StrokeCap.Round)
    }
}

private fun DrawScope.drawCharZhang(cx: Float, cy: Float, scale: Float, active: Boolean, blush: Boolean, smile: Boolean, angry: Boolean, timeSec: Float) {
    val alpha = if (active) 1f else 0.72f
    val s = scale
    if (active) drawCircle(Color(0x33B388FF), 185f * s, Offset(cx, cy + 18f * s))
    drawRoundRect(Color(0xFF3B2D5C).copy(alpha = alpha), Offset(cx - 104f * s, cy + 36f * s), Size(208f * s, 250f * s), CornerRadius(80f * s, 80f * s))
    drawRoundRect(Color(0xFFF3E8FF).copy(alpha = alpha), Offset(cx - 64f * s, cy + 42f * s), Size(128f * s, 196f * s), CornerRadius(48f * s, 48f * s))
    drawCircle(Color(0xFFFFE1CC).copy(alpha = alpha), 70f * s, Offset(cx, cy - 18f * s))
    drawArc(Color(0xFF6B4E8E).copy(alpha = alpha), 190f, 170f, true, Offset(cx - 82f * s, cy - 98f * s), Size(164f * s, 138f * s))
    drawCircle(Color(0xFF6B4E8E).copy(alpha = alpha), 26f * s, Offset(cx - 74f * s, cy - 18f * s))
    drawCircle(Color(0xFF6B4E8E).copy(alpha = alpha), 26f * s, Offset(cx + 74f * s, cy - 18f * s))
    drawArc(Color(0xFF2A2038).copy(alpha = alpha), 20f, 140f, false, Offset(cx - 40f * s, cy - 26f * s), Size(28f * s, 18f * s), style = Stroke(4f * s, cap = StrokeCap.Round))
    drawArc(Color(0xFF2A2038).copy(alpha = alpha), 20f, 140f, false, Offset(cx + 12f * s, cy - 26f * s), Size(28f * s, 18f * s), style = Stroke(4f * s, cap = StrokeCap.Round))
    if (blush) {
        drawOval(Color(0x77FF7EB6), Offset(cx - 54f * s, cy - 2f * s), Size(24f * s, 13f * s))
        drawOval(Color(0x77FF7EB6), Offset(cx + 30f * s, cy - 2f * s), Size(24f * s, 13f * s))
    }
    if (angry) {
        drawLine(Color(0xFFC96B84), Offset(cx - 14f * s, cy + 12f * s), Offset(cx + 14f * s, cy + 12f * s), strokeWidth = 3.5f * s, cap = StrokeCap.Round)
    } else if (smile) {
        drawArc(Color(0xFFC96B84), 20f, 140f, false, Offset(cx - 14f * s, cy + 6f * s), Size(28f * s, 18f * s), style = Stroke(3f * s, cap = StrokeCap.Round))
    } else {
        drawArc(Color(0xFFC96B84).copy(alpha = alpha), 20f, 140f, false, Offset(cx - 14f * s, cy + 8f * s), Size(28f * s, 18f * s), style = Stroke(3f * s, cap = StrokeCap.Round))
    }
}

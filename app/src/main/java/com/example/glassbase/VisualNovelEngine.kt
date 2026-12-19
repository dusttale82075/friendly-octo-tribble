package com.example.glassbase

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

enum class VnPhase { DIALOGUE, OPTIONS, ENDING }

enum class VnScene { CLUB, RAIN, ROOF, HE, BE }

data class VnLine(
    val speaker: String,
    val text: String
)

data class VnOption(
    val index: Int,
    val text: String,
    val effects: MutableList<String> = mutableListOf(),
    var next: String = ""
)

data class VnNode(
    val id: String,
    val lines: MutableList<VnLine> = mutableListOf(),
    val options: MutableList<VnOption> = mutableListOf(),
    var next: String? = null,
    var cond: String? = null,
    var trueTarget: String? = null,
    var falseTarget: String? = null,
    val isEnd: Boolean = false,
    val endCode: String = "",
    val endTitle: String = ""
)

data class HistoryEntry(val speaker: String, val text: String)

object VnScriptParser {
    fun parse(raw: String): LinkedHashMap<String, VnNode> {
        val nodes = LinkedHashMap<String, VnNode>()
        var curNode: VnNode? = null
        var curOpt: VnOption? = null

        for (rawLine in raw.lines()) {
            val line = rawLine.trim()
            if (line.isEmpty()) continue
            when {
                line.startsWith("NODE ") -> {
                    val id = line.removePrefix("NODE ").trim()
                    val node = VnNode(id = id)
                    nodes[id] = node
                    curNode = node
                    curOpt = null
                }
                line.startsWith("END ") -> {
                    val rest = line.removePrefix("END ").trim()
                    val tIdx = rest.indexOf("《")
                    val code: String
                    val title: String
                    if (tIdx >= 0) {
                        code = rest.substring(0, tIdx).trim()
                        title = rest.substring(tIdx).trim()
                    } else {
                        code = rest
                        title = rest
                    }
                    val nodeId = "END $code"
                    val node = VnNode(
                        id = nodeId,
                        isEnd = true,
                        endCode = code,
                        endTitle = title
                    )
                    nodes[nodeId] = node
                    curNode = node
                    curOpt = null
                }
                line.startsWith("OPT ") -> {
                    val rest = line.removePrefix("OPT ").trim()
                    val sep = findSepIndex(rest)
                    val idx = if (sep > 0) rest.substring(0, sep).trim().toIntOrNull() ?: 1 else 1
                    val optText = if (sep > 0) rest.substring(sep + 1).trim() else rest
                    val opt = VnOption(index = idx, text = optText)
                    curNode?.options?.add(opt)
                    curOpt = opt
                }
                line.startsWith("EFFECT") -> {
                    val body = cutAfterColon(line)
                    if (body != null && curOpt != null) {
                        for (part in body.split("；", ";")) {
                            val p = part.trim()
                            if (p.isNotEmpty() && p != "无") {
                                curOpt.effects.add(p)
                            }
                        }
                    }
                }
                line.startsWith("NEXT") -> {
                    val body = cutAfterColon(line) ?: ""
                    if (curOpt != null) {
                        curOpt.next = body
                    } else if (curNode != null) {
                        curNode.next = body
                    }
                }
                line.startsWith("COND") -> {
                    val body = cutAfterColon(line) ?: ""
                    curNode?.cond = body
                }
                line.startsWith("TRUE") -> {
                    val body = cutAfterColon(line) ?: ""
                    curNode?.trueTarget = body
                }
                line.startsWith("FALSE") -> {
                    val body = cutAfterColon(line) ?: ""
                    curNode?.falseTarget = body
                }
                else -> {
                    val sep = findSepIndex(line)
                    if (sep > 0 && curNode != null) {
                        val sp = line.substring(0, sep).trim()
                        val tx = line.substring(sep + 1).trim()
                        val mapped = when (sp) {
                            "A" -> "唐德"
                            "B" -> "陈某"
                            else -> sp
                        }
                        curNode.lines.add(VnLine(mapped, tx))
                    }
                }
            }
        }
        return nodes
    }

    private fun findSepIndex(s: String): Int {
        val i1 = s.indexOf("：")
        val i2 = s.indexOf(":")
        return when {
            i1 >= 0 && i2 >= 0 -> minOf(i1, i2)
            i1 >= 0 -> i1
            else -> i2
        }
    }

    private fun cutAfterColon(s: String): String? {
        val idx = findSepIndex(s)
        return if (idx >= 0) s.substring(idx + 1).trim() else null
    }
}

class VisualNovelEngine(rawScript: String) {
    val nodes: LinkedHashMap<String, VnNode> = VnScriptParser.parse(rawScript)

    var currentNodeId by mutableStateOf("start")
    var lineIndex by mutableStateOf(0)
    var phase by mutableStateOf(VnPhase.DIALOGUE)
    var activeScene by mutableStateOf(VnScene.CLUB)
    var currentEndCode by mutableStateOf("")
    var currentEndTitle by mutableStateOf("")

    val vars = mutableStateMapOf(
        "好感" to 0,
        "flag_伞" to 0,
        "flag_天台" to 0
    )
    val history = mutableStateListOf<HistoryEntry>()
    var effectBanner by mutableStateOf("")
    var effectBannerTick by mutableStateOf(0)

    private var lastRecordedKey = ""

    init {
        gotoNode("start")
    }

    fun currentNode(): VnNode? = nodes[currentNodeId]

    fun currentLine(): VnLine? = currentNode()?.lines?.getOrNull(lineIndex)

    fun restart() {
        vars["好感"] = 0
        vars["flag_伞"] = 0
        vars["flag_天台"] = 0
        history.clear()
        lastRecordedKey = ""
        effectBanner = ""
        gotoNode("start")
    }

    fun gotoNode(id: String) {
        val node = nodes[id]
        if (node == null) {
            phase = VnPhase.ENDING
            return
        }
        currentNodeId = id
        lineIndex = 0
        activeScene = resolveScene(id)
        if (node.isEnd) {
            currentEndCode = node.endCode
            currentEndTitle = node.endTitle
        }
        if (node.lines.isEmpty()) {
            resolveNodeEnd()
        } else {
            phase = VnPhase.DIALOGUE
            recordCurrentLine()
        }
    }

    fun nextLine() {
        val node = currentNode() ?: return
        if (phase != VnPhase.DIALOGUE) return
        if (lineIndex + 1 < node.lines.size) {
            lineIndex++
            recordCurrentLine()
        } else {
            resolveNodeEnd()
        }
    }

    private fun resolveNodeEnd() {
        val node = currentNode()
        if (node == null) {
            phase = VnPhase.ENDING
            return
        }
        when {
            node.options.isNotEmpty() -> {
                phase = VnPhase.OPTIONS
            }
            node.cond != null -> {
                val ok = evalCondition(node.cond!!, vars)
                val target = if (ok) node.trueTarget else node.falseTarget
                if (target != null) {
                    gotoNode(target)
                } else {
                    phase = VnPhase.ENDING
                }
            }
            node.next != null -> {
                gotoNode(node.next!!)
            }
            node.isEnd -> {
                phase = VnPhase.ENDING
            }
            else -> {
                phase = VnPhase.ENDING
            }
        }
    }

    fun selectOption(opt: VnOption) {
        val logs = applyEffects(opt.effects, vars)
        if (logs.isNotEmpty()) {
            effectBanner = logs.joinToString("  ")
            effectBannerTick++
        }
        history.add(HistoryEntry("选择", "▶ ${opt.text}"))
        gotoNode(opt.next)
    }

    private fun recordCurrentLine() {
        val line = currentLine() ?: return
        val key = "${currentNodeId}#${lineIndex}"
        if (key != lastRecordedKey) {
            lastRecordedKey = key
            history.add(HistoryEntry(line.speaker, line.text))
        }
    }

    private fun resolveScene(nodeId: String): VnScene {
        return when {
            nodeId.startsWith("END HE") -> VnScene.HE
            nodeId.startsWith("END BE") -> VnScene.BE
            nodeId.contains("roof") || nodeId.contains("end_check") -> VnScene.ROOF
            nodeId.contains("rain") || nodeId.contains("umbrella") || nodeId.contains("run") -> VnScene.RAIN
            else -> VnScene.CLUB
        }
    }

    private fun applyEffects(effects: List<String>, map: MutableMap<String, Int>): List<String> {
        val out = ArrayList<String>()
        for (raw in effects) {
            val e = raw.trim()
            if (e.isEmpty() || e == "无") continue
            when {
                e.contains("+=") -> {
                    val parts = e.split("+=", limit = 2)
                    if (parts.size == 2) {
                        val k = parts[0].trim()
                        val v = parts[1].trim().toIntOrNull() ?: 0
                        map[k] = (map[k] ?: 0) + v
                        out.add("$k +$v")
                    }
                }
                e.contains("-=") -> {
                    val parts = e.split("-=", limit = 2)
                    if (parts.size == 2) {
                        val k = parts[0].trim()
                        val v = parts[1].trim().toIntOrNull() ?: 0
                        map[k] = (map[k] ?: 0) - v
                        out.add("$k -$v")
                    }
                }
                e.contains("=") -> {
                    val parts = e.split("=", limit = 2)
                    if (parts.size == 2) {
                        val k = parts[0].trim()
                        val v = parts[1].trim().toIntOrNull() ?: 0
                        map[k] = v
                        out.add("$k = $v")
                    }
                }
                e.contains("+") -> {
                    val parts = e.split("+", limit = 2)
                    if (parts.size == 2) {
                        val k = parts[0].trim()
                        val v = parts[1].trim().toIntOrNull() ?: 1
                        map[k] = (map[k] ?: 0) + v
                        out.add("$k +$v")
                    }
                }
                e.contains("-") -> {
                    val parts = e.split("-", limit = 2)
                    if (parts.size == 2) {
                        val k = parts[0].trim()
                        val v = parts[1].trim().toIntOrNull() ?: 1
                        map[k] = (map[k] ?: 0) - v
                        out.add("$k -$v")
                    }
                }
            }
        }
        return out
    }

    private fun evalCondition(cond: String, map: Map<String, Int>): Boolean {
        val ors = cond.split("||")
        for (orPart in ors) {
            val ands = orPart.split("&&")
            var allOk = true
            for (raw in ands) {
                val expr = raw.trim()
                if (expr.isEmpty()) continue
                if (!evalAtom(expr, map)) {
                    allOk = false
                    break
                }
            }
            if (allOk) return true
        }
        return false
    }

    private fun evalAtom(expr: String, map: Map<String, Int>): Boolean {
        val ops = listOf(">=", "<=", "==", "!=", ">", "<")
        for (op in ops) {
            val idx = expr.indexOf(op)
            if (idx >= 0) {
                val left = expr.substring(0, idx).trim()
                val right = expr.substring(idx + op.length).trim().toIntOrNull() ?: 0
                val lv = map[left] ?: 0
                return when (op) {
                    ">=" -> lv >= right
                    "<=" -> lv <= right
                    "==" -> lv == right
                    "!=" -> lv != right
                    ">" -> lv > right
                    "<" -> lv < right
                    else -> false
                }
            }
        }
        return (map[expr] ?: 0) != 0
    }
}

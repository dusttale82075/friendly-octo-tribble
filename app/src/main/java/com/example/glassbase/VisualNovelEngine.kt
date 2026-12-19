package com.example.glassbase

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

enum class VnPhase { DIALOGUE, OPTIONS, ENDING }
enum class VnScene { CLUB, RAIN, ROOF, HE, BE }

data class VnLine(val speaker: String, val text: String)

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
                    curNode?.cond = cutAfterColon(line) ?: ""
                }
                line.startsWith("TRUE") -> {
                    curNode?.trueTarget = cutAfterColon(line) ?: ""
                }
                line.startsWith("FALSE") -> {
                    curNode?.falseTarget = cutAfterColon(line) ?: ""
                }
                else -> {
                    val sep = findSepIndex(line)
                    if (sep > 0 && curNode != null) {
                        val sp = line.substring(0, sep).trim()
                        val tx = line.substring(sep + 1).trim()
                        val mapped = when (sp) {
                            "A" -> "唐德"
                            "B" -> "陈某"
                            "C" -> "张某茹"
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
        "flag_天台" to 0,
        "flag_张" to 0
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
        vars["flag_张"] = 0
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
            node.options.isNotEmpty() -> phase = VnPhase.OPTIONS
            node.cond != null -> {
                val ok = evalCondition(node.cond!!, vars)
                val target = if (ok) node.trueTarget else node.falseTarget
                if (target != null) gotoNode(target) else phase = VnPhase.ENDING
            }
            node.next != null -> gotoNode(node.next!!)
            node.isEnd -> phase = VnPhase.ENDING
            else -> phase = VnPhase.ENDING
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
            nodeId.contains("rain") || nodeId.contains("umbrella") || nodeId.contains("run") || nodeId.contains("zhang") -> VnScene.RAIN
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
        return evalOr(cond.replace(" ", ""), map)
    }

    private fun evalOr(expr: String, map: Map<String, Int>): Boolean {
        val parts = splitTopLevel(expr, "||")
        for (p in parts) if (evalAnd(p, map)) return true
        return false
    }

    private fun evalAnd(expr: String, map: Map<String, Int>): Boolean {
        val parts = splitTopLevel(expr, "&&")
        if (parts.isEmpty()) return false
        for (p in parts) if (!evalAtomGroup(p, map)) return false
        return true
    }

    private fun evalAtomGroup(expr: String, map: Map<String, Int>): Boolean {
        var s = expr.trim()
        while (s.startsWith("(") && s.endsWith(")")) {
            var depth = 0
            var wraps = true
            var i = 0
            while (i < s.length) {
                val tk = s.substring(i, i + 1)
                if (tk == "(") depth++
                else if (tk == ")") {
                    depth--
                    if (depth == 0 && i < s.length - 1) {
                        wraps = false
                        break
                    }
                }
                i++
            }
            if (!wraps) break
            s = s.substring(1, s.length - 1).trim()
        }
        if (s.contains("||") || s.contains("&&")) {
            return evalOr(s, map)
        }
        return evalAtom(s, map)
    }

    private fun splitTopLevel(expr: String, sep: String): List<String> {
        val out = ArrayList<String>()
        var depth = 0
        var start = 0
        var i = 0
        while (i <= expr.length - sep.length) {
            val tk = expr.substring(i, i + 1)
            if (tk == "(") depth++
            else if (tk == ")") depth = (depth - 1).coerceAtLeast(0)
            if (depth == 0 && expr.startsWith(sep, i)) {
                out.add(expr.substring(start, i).trim())
                i += sep.length
                start = i
                continue
            }
            i++
        }
        out.add(expr.substring(start).trim())
        return out.filter { it.isNotEmpty() }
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

    fun saveToJson(): String {
        val sb = StringBuilder()
        sb.append("{")
        sb.append("\"nodeId\":\"${escapeJson(currentNodeId)}\",")
        sb.append("\"lineIndex\":$lineIndex,")
        sb.append("\"vars\":{")
        val vkeys = vars.keys.toList()
        for (i in vkeys.indices) {
            val k = vkeys[i]
            sb.append("\"${escapeJson(k)}\":${vars[k] ?: 0}")
            if (i < vkeys.size - 1) sb.append(",")
        }
        sb.append("},")
        sb.append("\"history\":[")
        val hist = history.takeLast(80)
        for (i in hist.indices) {
            val h = hist[i]
            sb.append("{\"speaker\":\"${escapeJson(h.speaker)}\",\"text\":\"${escapeJson(h.text)}\"}")
            if (i < hist.size - 1) sb.append(",")
        }
        sb.append("],")
        sb.append("\"timestamp\":${System.currentTimeMillis()}")
        sb.append("}")
        return sb.toString()
    }

    fun loadFromJson(json: String): Boolean {
        return try {
            val nodeId = extractJsonString(json, "nodeId")
            val lineIdx = extractJsonInt(json, "lineIndex")
            val varsJson = extractBalanced(json, "vars", "{", "}")
            val histJson = extractBalanced(json, "history", "[", "]")
            if (nodeId.isNullOrEmpty() || !nodes.containsKey(nodeId)) return false
            vars.clear()
            parseVars(varsJson).forEach { (k, v) -> vars[k] = v }
            if (vars["好感"] == null) vars["好感"] = 0
            if (vars["flag_伞"] == null) vars["flag_伞"] = 0
            if (vars["flag_天台"] == null) vars["flag_天台"] = 0
            if (vars["flag_张"] == null) vars["flag_张"] = 0
            history.clear()
            parseHistory(histJson).forEach { history.add(it) }
            currentNodeId = nodeId
            lineIndex = lineIdx.coerceAtLeast(0)
            activeScene = resolveScene(nodeId)
            val node = currentNode()
            if (node != null) {
                if (node.isEnd) {
                    currentEndCode = node.endCode
                    currentEndTitle = node.endTitle
                    phase = VnPhase.ENDING
                } else if (node.lines.isEmpty() && node.options.isNotEmpty()) {
                    phase = VnPhase.OPTIONS
                } else {
                    phase = VnPhase.DIALOGUE
                }
            }
            lastRecordedKey = "${currentNodeId}#${lineIndex}"
            true
        } catch (e: Exception) {
            false
        }
    }

    private fun parseVars(obj: String?): Map<String, Int> {
        val result = mutableMapOf<String, Int>()
        if (obj == null) return result
        val regex = Regex("\"([^\"]+)\"\\s*:\\s*(-?\\d+)")
        regex.findAll(obj).forEach {
            result[it.groupValues[1]] = it.groupValues[2].toIntOrNull() ?: 0
        }
        return result
    }

    private fun parseHistory(arr: String?): List<HistoryEntry> {
        val list = mutableListOf<HistoryEntry>()
        if (arr == null) return list
        val regex = Regex("\\{\"speaker\":\"(.*?)\",\"text\":\"(.*?)\"\\}")
        regex.findAll(arr).forEach {
            list.add(HistoryEntry(unescapeJson(it.groupValues[1]), unescapeJson(it.groupValues[2])))
        }
        return list
    }

    private fun extractJsonString(json: String, key: String): String? {
        val regex = Regex("\"$key\"\\s*:\\s*\"(.*?)\"")
        return regex.find(json)?.groupValues?.get(1)?.let { unescapeJson(it) }
    }

    private fun extractJsonInt(json: String, key: String): Int {
        val regex = Regex("\"$key\"\\s*:\\s*(-?\\d+)")
        return regex.find(json)?.groupValues?.get(1)?.toIntOrNull() ?: 0
    }

    private fun extractBalanced(json: String, key: String, open: String, close: String): String? {
        val idx = json.indexOf("\"$key\"")
        if (idx < 0) return null
        val start = json.indexOf(open, idx)
        if (start < 0) return null
        var depth = 0
        var inStr = false
        var i = start
        while (i < json.length) {
            val tk = json.substring(i, i + 1)
            val prev = if (i > 0) json.substring(i - 1, i) else ""
            if (tk == "\"" && prev != "\\") inStr = !inStr
            if (!inStr) {
                if (tk == open) depth++
                else if (tk == close) {
                    depth--
                    if (depth == 0) return json.substring(start, i + 1)
                }
            }
            i++
        }
        return null
    }

    private fun escapeJson(s: String): String {
        return s.replace("\\", "\\\\").replace("\"", "\\\"").replace("\n", "\\n").replace("\r", "\\r")
    }

    private fun unescapeJson(s: String): String {
        return s.replace("\\n", "\n").replace("\\r", "\r").replace("\\\"", "\"").replace("\\\\", "\\")
    }
}

package com.example.myapplication.portal

/** Supported offline-first write operations queued when campus connectivity drops. */
enum class OfflineMutationKind(val label: String) {
    GateScan("Gate Scan"),
    FieldIncident("Field Report"),
    ApprovalDecision("Approval"),
    TuitionApprove("Tuition Approve"),
    TuitionReject("Tuition Return"),
    FacultyAttendance("Attendance"),
    FacultyGrade("Faculty Grade"),
    FacultySubmissionGrade("Submission Grade"),
}

/**
 * Builds the canonical payload for [OfflineMutationKind.FacultyGrade].
 */
fun facultyGradeMutationPayload(
    classId: Long,
    enrollmentId: Long,
    componentsJson: String? = null,
    average: Double? = null,
    gradeSymbol: String? = null,
    remarks: String? = null,
): Map<String, String> = buildMap {
    put("class_id", classId.toString())
    put("enrollment_id", enrollmentId.toString())
    componentsJson?.takeIf { it.isNotBlank() }?.let { put("components_json", it) }
    average?.let { put("average", it.toString()) }
    gradeSymbol?.takeIf { it.isNotBlank() }?.let { put("grade_symbol", it) }
    remarks?.takeIf { it.isNotBlank() }?.let { put("remarks", it) }
}

/**
 * Builds the canonical payload for [OfflineMutationKind.FacultySubmissionGrade].
 */
fun facultySubmissionGradeMutationPayload(
    classId: Long,
    postId: Long,
    submissionId: Long? = null,
    studentId: Long? = null,
    points: Double? = null,
    feedback: String? = null,
    isExcused: Boolean = false,
    rubricScoresJson: String? = null,
): Map<String, String> = buildMap {
    put("class_id", classId.toString())
    put("post_id", postId.toString())
    submissionId?.let { put("submission_id", it.toString()) }
    studentId?.let { put("student_id", it.toString()) }
    points?.let { put("points", it.toString()) }
    feedback?.takeIf { it.isNotBlank() }?.let { put("feedback", it) }
    put("is_excused", if (isExcused) "true" else "false")
    rubricScoresJson?.takeIf { it.isNotBlank() }?.let { put("rubric_scores_json", it) }
}

/**
 * Persisted offline write operation stored in [com.example.myapplication.auth.AppPreferences.pendingMutationsJson]
 * and retried automatically once campus connectivity returns.
 */
data class OfflinePendingMutation(
    val id: String,
    val kind: OfflineMutationKind,
    val summary: String,
    val createdAtLabel: String,
    val payload: Map<String, String> = emptyMap(),
    val attempts: Int = 0,
    val lastError: String? = null,
)

private fun escapeJsonStr(raw: String): String = buildString(raw.length + 8) {
    for (ch in raw) {
        when (ch) {
            '\\' -> append("\\\\")
            '"' -> append("\\\"")
            '\n' -> append("\\n")
            '\r' -> append("\\r")
            '\t' -> append("\\t")
            else -> append(ch)
        }
    }
}

/** Compact JSON array serializer for [OfflinePendingMutation] lists (pure Kotlin, KMP-safe). */
fun serializePendingMutations(items: List<OfflinePendingMutation>): String {
    if (items.isEmpty()) return "[]"
    return buildString {
        append('[')
        items.forEachIndexed { idx, item ->
            if (idx > 0) append(',')
            append('{')
            append("\"id\":\"").append(escapeJsonStr(item.id)).append("\",")
            append("\"kind\":\"").append(item.kind.name).append("\",")
            append("\"summary\":\"").append(escapeJsonStr(item.summary)).append("\",")
            append("\"createdAtLabel\":\"").append(escapeJsonStr(item.createdAtLabel)).append("\",")
            append("\"attempts\":").append(item.attempts).append(',')
            if (item.lastError != null) {
                append("\"lastError\":\"").append(escapeJsonStr(item.lastError)).append("\",")
            }
            append("\"payload\":{")
            var first = true
            for ((k, v) in item.payload) {
                if (!first) append(',')
                first = false
                append('"').append(escapeJsonStr(k)).append("\":\"").append(escapeJsonStr(v)).append('"')
            }
            append("}}")
        }
        append(']')
    }
}

/** Lightweight parser matching [serializePendingMutations]. Never throws on corrupted input. */
fun parsePendingMutations(json: String?): List<OfflinePendingMutation> {
    val src = json?.trim().orEmpty()
    if (src.length < 2 || !src.startsWith('[') || !src.endsWith(']')) return emptyList()
    return runCatching {
        val parser = SimpleMutationJsonParser(src)
        parser.parseArray()
    }.getOrDefault(emptyList())
}

private class SimpleMutationJsonParser(private val s: String) {
    private var pos = 0

    private fun skipWs() {
        while (pos < s.length && s[pos].isWhitespace()) pos++
    }

    private fun consume(ch: Char): Boolean {
        skipWs()
        if (pos < s.length && s[pos] == ch) {
            pos++
            return true
        }
        return false
    }

    private fun parseString(): String {
        skipWs()
        if (pos >= s.length || s[pos] != '"') return ""
        pos++
        val sb = StringBuilder()
        while (pos < s.length) {
            val ch = s[pos++]
            if (ch == '"') break
            if (ch == '\\' && pos < s.length) {
                when (val esc = s[pos++]) {
                    '\\' -> sb.append('\\')
                    '"' -> sb.append('"')
                    'n' -> sb.append('\n')
                    'r' -> sb.append('\r')
                    't' -> sb.append('\t')
                    else -> sb.append(esc)
                }
            } else {
                sb.append(ch)
            }
        }
        return sb.toString()
    }

    private fun parseInt(): Int {
        skipWs()
        val start = pos
        while (pos < s.length && (s[pos].isDigit() || s[pos] == '-')) pos++
        return s.substring(start, pos).toIntOrNull() ?: 0
    }

    private fun parseStringMap(): Map<String, String> {
        val out = linkedMapOf<String, String>()
        if (!consume('{')) return out
        skipWs()
        if (consume('}')) return out
        while (pos < s.length) {
            val k = parseString()
            if (!consume(':')) break
            val v = parseString()
            out[k] = v
            skipWs()
            if (consume('}')) break
            if (!consume(',')) break
        }
        return out
    }

    private fun skipValue() {
        skipWs()
        if (pos >= s.length) return
        when (s[pos]) {
            '"' -> parseString()
            '{' -> {
                pos++
                var depth = 1
                while (pos < s.length && depth > 0) {
                    val ch = s[pos++]
                    if (ch == '"') {
                        pos--
                        parseString()
                    } else if (ch == '{') {
                        depth++
                    } else if (ch == '}') {
                        depth--
                    }
                }
            }
            '[' -> {
                pos++
                var depth = 1
                while (pos < s.length && depth > 0) {
                    val ch = s[pos++]
                    if (ch == '"') {
                        pos--
                        parseString()
                    } else if (ch == '[') {
                        depth++
                    } else if (ch == ']') {
                        depth--
                    }
                }
            }
            else -> {
                while (pos < s.length && s[pos] !in charArrayOf(',', '}', ']')) pos++
            }
        }
    }

    private fun parseObject(): OfflinePendingMutation? {
        if (!consume('{')) return null
        var id = ""
        var kindStr = ""
        var summary = ""
        var createdAt = "Queued offline"
        var attempts = 0
        var lastError: String? = null
        var payload: Map<String, String> = emptyMap()

        skipWs()
        if (!consume('}')) {
            while (pos < s.length) {
                val key = parseString()
                if (!consume(':')) break
                when (key) {
                    "id" -> id = parseString()
                    "kind" -> kindStr = parseString()
                    "summary" -> summary = parseString()
                    "createdAtLabel" -> createdAt = parseString()
                    "attempts" -> attempts = parseInt()
                    "lastError" -> lastError = parseString().takeIf { it.isNotEmpty() }
                    "payload" -> payload = parseStringMap()
                    else -> skipValue()
                }
                skipWs()
                if (consume('}')) break
                if (!consume(',')) break
            }
        }
        val kind = OfflineMutationKind.entries.firstOrNull { it.name == kindStr } ?: return null
        if (id.isBlank()) return null
        return OfflinePendingMutation(
            id = id,
            kind = kind,
            summary = summary,
            createdAtLabel = createdAt,
            payload = payload,
            attempts = attempts,
            lastError = lastError,
        )
    }

    fun parseArray(): List<OfflinePendingMutation> {
        val result = mutableListOf<OfflinePendingMutation>()
        if (!consume('[')) return result
        skipWs()
        if (consume(']')) return result
        while (pos < s.length) {
            parseObject()?.let(result::add)
            skipWs()
            if (consume(']')) break
            if (!consume(',')) break
        }
        return result
    }
}

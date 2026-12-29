package com.example.myapplication.ui

/** Lightweight KMP-safe JSON reader/writer so live API payloads and offline caches work cleanly in both Android and JVM host tests. */
internal sealed interface KoJson {
    data object Null : KoJson
    data class Bool(val value: Boolean) : KoJson
    data class Num(val raw: String) : KoJson {
        fun toIntOrNull(): Int? = raw.toIntOrNull() ?: raw.toDoubleOrNull()?.toInt()
        fun toLongOrNull(): Long? = raw.toLongOrNull() ?: raw.toDoubleOrNull()?.toLong()
        fun toDoubleOrNull(): Double? = raw.toDoubleOrNull()
    }
    data class Str(val value: String) : KoJson
    data class Arr(val items: List<KoJson>) : KoJson
    data class Obj(val fields: Map<String, KoJson>) : KoJson {
        operator fun get(key: String): KoJson? = fields[key]
        fun str(key: String): String? = when (val v = fields[key]) {
            is Str -> v.value
            is Num -> v.raw
            is Bool -> v.value.toString()
            else -> null
        }
        fun int(key: String, default: Int = 0): Int = when (val v = fields[key]) {
            is Num -> v.toIntOrNull() ?: default
            is Str -> v.value.trim().toIntOrNull() ?: default
            else -> default
        }
        fun long(key: String, default: Long = 0L): Long = when (val v = fields[key]) {
            is Num -> v.toLongOrNull() ?: default
            is Str -> v.value.trim().toLongOrNull() ?: default
            else -> default
        }
        fun double(key: String, default: Double = 0.0): Double = when (val v = fields[key]) {
            is Num -> v.toDoubleOrNull() ?: default
            is Str -> v.value.trim().toDoubleOrNull() ?: default
            else -> default
        }
        fun bool(key: String, default: Boolean = false): Boolean = when (val v = fields[key]) {
            is Bool -> v.value
            is Num -> (v.toIntOrNull() ?: 0) != 0
            else -> default
        }
        fun obj(key: String): Obj? = fields[key] as? Obj
        fun arr(key: String): List<KoJson> = (fields[key] as? Arr)?.items.orEmpty()
    }
}

internal fun parseKoJson(input: String): KoJson? = parseKoJsonWithError(input).first

internal fun parseKoJsonWithError(input: String): Pair<KoJson?, String?> = try {
    val parser = KoJsonParser(input)
    val value = parser.parseValue()
    parser.skipWs()
    if (!parser.isAtEnd) {
        null to "Trailing characters after JSON payload"
    } else {
        value to null
    }
} catch (e: Throwable) {
    null to (e.message ?: e::class.simpleName ?: "Invalid JSON")
}

internal fun encodeKoJsonString(value: String): String = buildString(value.length + 2) {
    append('"')
    for (ch in value) {
        when (ch) {
            '"' -> append("\\\"")
            '\\' -> append("\\\\")
            '\b' -> append("\\b")
            '\u000C' -> append("\\f")
            '\n' -> append("\\n")
            '\r' -> append("\\r")
            '\t' -> append("\\t")
            else -> if (ch.code < 0x20) {
                append("\\u")
                append(ch.code.toString(16).padStart(4, '0'))
            } else {
                append(ch)
            }
        }
    }
    append('"')
}

internal fun KoJson.toJsonText(): String = when (this) {
    KoJson.Null -> "null"
    is KoJson.Bool -> value.toString()
    is KoJson.Num -> raw
    is KoJson.Str -> encodeKoJsonString(value)
    is KoJson.Arr -> items.joinToString(prefix = "[", postfix = "]", separator = ",") { it.toJsonText() }
    is KoJson.Obj -> fields.entries.joinToString(prefix = "{", postfix = "}", separator = ",") { (k, v) ->
        "${encodeKoJsonString(k)}:${v.toJsonText()}"
    }
}

private class KoJsonParser(private val src: String) {
    private var pos = 0

    val isAtEnd: Boolean get() = pos >= src.length

    fun skipWs() {
        while (pos < src.length && src[pos].isWhitespace()) pos++
    }

    fun parseValue(): KoJson {
        skipWs()
        if (pos >= src.length) error("Unexpected EOF")
        return when (val c = src[pos]) {
            '{' -> parseObject()
            '[' -> parseArray()
            '"' -> KoJson.Str(parseString())
            't' -> expectLiteral("true", KoJson.Bool(true))
            'f' -> expectLiteral("false", KoJson.Bool(false))
            'n' -> expectLiteral("null", KoJson.Null)
            '-', in '0'..'9' -> parseNumber()
            else -> error("Unexpected char $c at $pos")
        }
    }

    private fun parseObject(): KoJson.Obj {
        pos++ // '{'
        skipWs()
        val map = linkedMapOf<String, KoJson>()
        if (pos < src.length && src[pos] == '}') {
            pos++
            return KoJson.Obj(map)
        }
        while (pos < src.length) {
            skipWs()
            if (src[pos] != '"') error("Expected string key at $pos")
            val key = parseString()
            skipWs()
            if (pos >= src.length || src[pos] != ':') error("Expected ':' at $pos")
            pos++
            map[key] = parseValue()
            skipWs()
            if (pos >= src.length) error("Unterminated object")
            when (src[pos]) {
                ',' -> pos++
                '}' -> {
                    pos++
                    return KoJson.Obj(map)
                }
                else -> error("Expected ',' or '}' at $pos")
            }
        }
        error("Unterminated object")
    }

    private fun parseArray(): KoJson.Arr {
        pos++ // '['
        skipWs()
        val list = mutableListOf<KoJson>()
        if (pos < src.length && src[pos] == ']') {
            pos++
            return KoJson.Arr(list)
        }
        while (pos < src.length) {
            list.add(parseValue())
            skipWs()
            if (pos >= src.length) error("Unterminated array")
            when (src[pos]) {
                ',' -> pos++
                ']' -> {
                    pos++
                    return KoJson.Arr(list)
                }
                else -> error("Expected ',' or ']' at $pos")
            }
        }
        error("Unterminated array")
    }

    private fun parseString(): String {
        pos++ // '"'
        val out = StringBuilder()
        while (pos < src.length) {
            val c = src[pos++]
            when (c) {
                '"' -> return out.toString()
                '\\' -> {
                    if (pos >= src.length) error("Unterminated escape")
                    when (val esc = src[pos++]) {
                        '"', '\\', '/' -> out.append(esc)
                        'b' -> out.append('\b')
                        'f' -> out.append('\u000C')
                        'n' -> out.append('\n')
                        'r' -> out.append('\r')
                        't' -> out.append('\t')
                        'u' -> {
                            if (pos + 4 > src.length) error("Invalid unicode escape")
                            val code = src.substring(pos, pos + 4).toInt(16)
                            out.append(code.toChar())
                            pos += 4
                        }
                        else -> out.append(esc)
                    }
                }
                else -> out.append(c)
            }
        }
        error("Unterminated string")
    }

    private fun parseNumber(): KoJson.Num {
        val start = pos
        if (src[pos] == '-') pos++
        while (pos < src.length && src[pos] in '0'..'9') pos++
        if (pos < src.length && src[pos] == '.') {
            pos++
            while (pos < src.length && src[pos] in '0'..'9') pos++
        }
        if (pos < src.length && (src[pos] == 'e' || src[pos] == 'E')) {
            pos++
            if (pos < src.length && (src[pos] == '+' || src[pos] == '-')) pos++
            while (pos < src.length && src[pos] in '0'..'9') pos++
        }
        return KoJson.Num(src.substring(start, pos))
    }

    private fun <T : KoJson> expectLiteral(lit: String, result: T): T {
        if (!src.startsWith(lit, pos)) error("Expected $lit at $pos")
        pos += lit.length
        return result
    }
}

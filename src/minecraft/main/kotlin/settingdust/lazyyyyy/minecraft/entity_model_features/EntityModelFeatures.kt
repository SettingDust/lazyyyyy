package settingdust.lazyyyyy.minecraft.entity_model_features

import java.util.regex.Pattern

object EntityModelFeatures {
    @JvmField val MODEL: Pattern = Pattern.compile("(var|varb)\\.\\w+")
    @JvmField val PART: Pattern = Pattern.compile("[a-zA-Z0-9_]+\\.([trs][xyz]$|visible$|visible_boxes$)")

    @JvmStatic
    fun arguments(input: String): List<String> {
        val result = ArrayList<String>()
        var start = 0
        var depth = 0
        var i = 0
        while (i < input.length) {
            when (input[i]) {
                '\\' -> i++ // Preserve escaped characters without parsing them.
                '(' -> depth++
                ')' -> depth--
                ',' -> if (depth == 0) {
                    result.add(input.argument(start, i))
                    start = i + 1
                }
            }
            i++
        }
        if (start < input.length) result.add(input.argument(start, input.length))
        return result
    }

    // Java String.trim only removes characters through U+0020.
    private fun String.argument(start: Int, end: Int) = substring(start, end).trim { it <= ' ' }

    @JvmStatic
    fun removeWhitespace(input: String): String {
        var out: StringBuilder? = null
        var start = 0
        for (i in input.indices) {
            val c = input[i]
            if (c != ' ' && c !in '\t'..'\r') continue
            if (out == null) out = StringBuilder(input.length)
            out.append(input, start, i)
            start = i + 1
        }
        return out?.append(input, start, input.length)?.toString() ?: input
    }
}

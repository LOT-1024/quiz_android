package com.example.quiztest.util

import java.util.regex.Pattern

object HtmlDecoder {
    private val NAMED_ENTITIES = mapOf(
        "&quot;" to "\"",
        "&apos;" to "'",
        "&#039;" to "'",
        "&#39;" to "'",
        "&amp;" to "&",
        "&lt;" to "<",
        "&gt;" to ">",
        "&nbsp;" to " ",
        "&eacute;" to "é",
        "&Eacute;" to "É",
        "&deg;" to "°",
        "&copy;" to "©",
        "&reg;" to "®",
        "&hellip;" to "…",
        "&ldquo;" to "“",
        "&rdquo;" to "”",
        "&lsquo;" to "‘",
        "&rsquo;" to "’",
        "&ndash;" to "–",
        "&mdash;" to "—"
    )

    private val NUMERIC_ENTITY_REGEX = Pattern.compile("&#(x?[0-9a-fA-F]+);")

    fun decode(html: String): String {
        var text = html
        for ((entity, replacement) in NAMED_ENTITIES) {
            text = text.replace(entity, replacement)
        }
        val matcher = NUMERIC_ENTITY_REGEX.matcher(text)
        val sb = StringBuffer()
        while (matcher.find()) {
            val codeStr = matcher.group(1) ?: ""
            val code = try {
                if (codeStr.startsWith("x", ignoreCase = true)) {
                    codeStr.substring(1).toInt(16)
                } else {
                    codeStr.toInt(10)
                }
            } catch (_: Exception) {
                -1
            }
            if (code in 0..0x10FFFF) {
                matcher.appendReplacement(sb, MatcherUtils.escapeReplacement(String(Character.toChars(code))))
            } else {
                matcher.appendReplacement(sb, MatcherUtils.escapeReplacement(matcher.group(0) ?: ""))
            }
        }
        matcher.appendTail(sb)
        return sb.toString().trim()
    }
}

private object MatcherUtils {
    fun escapeReplacement(s: String): String {
        return java.util.regex.Matcher.quoteReplacement(s)
    }
}

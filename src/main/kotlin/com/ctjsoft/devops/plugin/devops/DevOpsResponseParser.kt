package com.ctjsoft.devops.plugin.devops

import com.google.gson.Gson
import com.google.gson.JsonElement
import com.google.gson.JsonObject
import java.util.regex.Pattern

object DevOpsResponseParser {
    private val gson = Gson()

    fun parseUserId(responseBody: String): String? {
        // Try simple regex first as it might be a JS expression
        val pattern = Pattern.compile("\"userId\"\\s*:\\s*\"([^\"]+)\"")
        val matcher = pattern.matcher(responseBody)
        if (matcher.find()) {
            return matcher.group(1)
        }
        return null
    }

    fun cleanNumberString(input: String?): String {
        if (input == null) return "0"
        return input.replace("%", "").trim()
    }

    // Helper to extract data from the (function(){ return rs; })() pattern
    fun extractJsonFromJsExpression(expression: String): String {
        val start = expression.indexOf("{")
        val end = expression.lastIndexOf("}")
        if (start != -1 && end != -1 && end > start) {
            return expression.substring(start, end + 1)
        }
        return expression
    }
}

package com.example.data

import com.example.model.AppItem
import com.example.model.SearchInstantResult
import java.text.DecimalFormat
import kotlin.math.pow
import kotlin.math.sqrt

object SearchEngine {

    private val numberFormat = DecimalFormat("#,##0.######")

    fun evaluateInstant(rawQuery: String): SearchInstantResult? {
        val trimmed = rawQuery.trim()
        if (trimmed.isEmpty()) return null

        tryUnitConversion(trimmed)?.let { return it }
        tryMathEvaluation(trimmed)?.let { return it }

        return null
    }

    fun filterAndRankApps(apps: List<AppItem>, query: String): List<AppItem> {
        val q = query.trim().lowercase()
        if (q.isEmpty()) return apps

        return apps
            .mapNotNull { app ->
                val score = scoreAppMatch(app, q)
                if (score > 0) app to score else null
            }
            .sortedWith(
                compareByDescending<Pair<AppItem, Int>> { it.second }
                    .thenByDescending { it.first.launchCount }
                    .thenBy { it.first.displayLabel.lowercase() }
            )
            .map { it.first }
    }

    private fun scoreAppMatch(app: AppItem, q: String): Int {
        val label = app.displayLabel.lowercase()
        val original = app.originalLabel.lowercase()
        val pkg = app.packageName.lowercase()
        val tags = app.tags.map { it.lowercase() }

        return when {
            label == q || original == q -> 1000
            label.startsWith(q) -> 800
            original.startsWith(q) -> 750
            tags.any { it == q || it == q.removePrefix("#") } -> 700
            label.split(" ", "-", "_").any { it.startsWith(q) } -> 600
            matchesInitials(app.displayLabel, q) -> 550
            label.contains(q) -> 450
            original.contains(q) -> 400
            tags.any { it.contains(q.removePrefix("#")) } -> 350
            pkg.contains(q) -> 200
            else -> 0
        }
    }

    private fun matchesInitials(label: String, query: String): Boolean {
        if (query.length < 2) return false
        val words = label.split(" ", "-", "_", ".").filter { it.isNotBlank() }
        if (words.size < 2) return false
        val initials = words.map { it.first().lowercaseChar() }.joinToString("")
        return initials.startsWith(query)
    }

    private fun tryUnitConversion(input: String): SearchInstantResult.UnitConversion? {
        val regex = Regex("""^([-+]?\d+(?:\.\d+)?)\s*([a-zA-Z°]*)\s+(?:to|in)\s+([a-zA-Z°]+)$""", RegexOption.IGNORE_CASE)
        val match = regex.matchEntire(input) ?: return null
        val value = match.groupValues[1].toDoubleOrNull() ?: return null
        val from = match.groupValues[2].lowercase().removePrefix("°")
        val to = match.groupValues[3].lowercase().removePrefix("°")

        if (from.isEmpty()) {
            if (value == value.toLong().toDouble() && value >= 0) {
                val intVal = value.toLong()
                return when (to) {
                    "hex" -> SearchInstantResult.UnitConversion(input, "0x${intVal.toString(16).uppercase()}")
                    "bin" -> SearchInstantResult.UnitConversion(input, "0b${intVal.toString(2)}")
                    "oct" -> SearchInstantResult.UnitConversion(input, "0o${intVal.toString(8)}")
                    else -> null
                }
            }
            return null
        }

        val converted: Pair<Double, String>? = when {
            // Length
            from in listOf("km", "kilometer", "kilometers") && to in listOf("mi", "mile", "miles") ->
                value * 0.621371 to "mi"
            from in listOf("mi", "mile", "miles") && to in listOf("km", "kilometer", "kilometers") ->
                value / 0.621371 to "km"
            from in listOf("m", "meter", "meters") && to in listOf("ft", "foot", "feet") ->
                value * 3.28084 to "ft"
            from in listOf("ft", "foot", "feet") && to in listOf("m", "meter", "meters") ->
                value / 3.28084 to "m"
            from in listOf("cm") && to in listOf("in", "inch", "inches") ->
                value / 2.54 to "in"
            from in listOf("in", "inch", "inches") && to in listOf("cm") ->
                value * 2.54 to "cm"

            // Weight
            from in listOf("kg", "kilogram", "kilograms") && to in listOf("lb", "lbs", "pound", "pounds") ->
                value * 2.20462 to "lb"
            from in listOf("lb", "lbs", "pound", "pounds") && to in listOf("kg", "kilogram", "kilograms") ->
                value / 2.20462 to "kg"
            from in listOf("g") && to in listOf("oz") ->
                value * 0.035274 to "oz"
            from in listOf("oz") && to in listOf("g") ->
                value / 0.035274 to "g"

            // Temperature
            from in listOf("c", "celsius") && to in listOf("f", "fahrenheit") ->
                (value * 9.0 / 5.0 + 32.0) to "°F"
            from in listOf("f", "fahrenheit") && to in listOf("c", "celsius") ->
                ((value - 32.0) * 5.0 / 9.0) to "°C"
            from in listOf("c", "celsius") && to in listOf("k", "kelvin") ->
                (value + 273.15) to "K"

            // Data
            from in listOf("gb") && to in listOf("mb") -> (value * 1024.0) to "MB"
            from in listOf("mb") && to in listOf("gb") -> (value / 1024.0) to "GB"
            from in listOf("tb") && to in listOf("gb") -> (value * 1024.0) to "GB"
            from in listOf("gb") && to in listOf("tb") -> (value / 1024.0) to "TB"

            // Speed
            from in listOf("kmh", "kph") && to in listOf("mph") -> (value * 0.621371) to "mph"
            from in listOf("mph") && to in listOf("kmh", "kph") -> (value / 0.621371) to "km/h"

            else -> null
        }

        if (converted != null) {
            return SearchInstantResult.UnitConversion(
                query = input,
                converted = "${numberFormat.format(converted.first)} ${converted.second}"
            )
        }

        // Base conversion: e.g., "255 to hex" or "42 to bin"
        if (value == value.toLong().toDouble() && value >= 0) {
            val intVal = value.toLong()
            return when (to) {
                "hex" -> SearchInstantResult.UnitConversion(input, "0x${intVal.toString(16).uppercase()}")
                "bin" -> SearchInstantResult.UnitConversion(input, "0b${intVal.toString(2)}")
                "oct" -> SearchInstantResult.UnitConversion(input, "0o${intVal.toString(8)}")
                else -> null
            }
        }
        return null
    }

    private fun tryMathEvaluation(input: String): SearchInstantResult.Calculator? {
        val normalized = input.replace("×", "*").replace("÷", "/").replace(",", "")
        // Only evaluate if it looks like an arithmetic expression (contains an operator or sqrt)
        val hasOperator = normalized.any { it in listOf('+', '-', '*', '/', '^', '%') } ||
            normalized.startsWith("sqrt(", ignoreCase = true)
        if (!hasOperator) return null
        if (!normalized.any { it.isDigit() }) return null

        return try {
            val value = MathParser(normalized).parse()
            if (value.isNaN() || value.isInfinite()) null
            else SearchInstantResult.Calculator(
                expression = input,
                result = numberFormat.format(value)
            )
        } catch (_: Exception) {
            null
        }
    }

    private class MathParser(private val str: String) {
        private var pos = -1
        private var ch = 0

        private fun nextChar() {
            ch = if (++pos < str.length) str[pos].code else -1
        }

        private fun eat(charToEat: Int): Boolean {
            while (ch == ' '.code) nextChar()
            if (ch == charToEat) {
                nextChar()
                return true
            }
            return false
        }

        fun parse(): Double {
            nextChar()
            val x = parseExpression()
            while (ch == ' '.code) nextChar()
            if (pos < str.length) throw IllegalArgumentException("Unexpected char")
            return x
        }

        private fun parseExpression(): Double {
            var x = parseTerm()
            while (true) {
                x = when {
                    eat('+'.code) -> x + parseTerm()
                    eat('-'.code) -> x - parseTerm()
                    else -> return x
                }
            }
        }

        private fun parseTerm(): Double {
            var x = parseFactor()
            while (true) {
                x = when {
                    eat('*'.code) -> x * parseFactor()
                    eat('/'.code) -> {
                        val denom = parseFactor()
                        if (denom == 0.0) throw ArithmeticException("Divide by zero")
                        x / denom
                    }
                    eat('%'.code) -> {
                        val mod = parseFactor()
                        if (mod == 0.0) throw ArithmeticException("Mod by zero")
                        x % mod
                    }
                    else -> return x
                }
            }
        }

        private fun parseFactor(): Double {
            if (eat('+'.code)) return parseFactor()
            if (eat('-'.code)) return -parseFactor()

            var x: Double
            val startPos = pos
            if (eat('('.code)) {
                x = parseExpression()
                if (!eat(')'.code)) throw IllegalArgumentException("Missing ')'")
            } else if ((ch in '0'.code..'9'.code) || ch == '.'.code) {
                while ((ch in '0'.code..'9'.code) || ch == '.'.code) nextChar()
                x = str.substring(startPos, pos).toDouble()
            } else if (ch in 'a'.code..'z'.code || ch in 'A'.code..'Z'.code) {
                while (ch in 'a'.code..'z'.code || ch in 'A'.code..'Z'.code) nextChar()
                val func = str.substring(startPos, pos).lowercase()
                if (func == "sqrt" && eat('('.code)) {
                    x = sqrt(parseExpression())
                    if (!eat(')'.code)) throw IllegalArgumentException("Missing ')'")
                } else {
                    throw IllegalArgumentException("Unknown function: $func")
                }
            } else {
                throw IllegalArgumentException("Unexpected character")
            }

            if (eat('^'.code)) x = x.pow(parseFactor())
            return x
        }
    }
}

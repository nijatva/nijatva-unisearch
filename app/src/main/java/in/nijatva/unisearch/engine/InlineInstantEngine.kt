package `in`.nijatva.unisearch.engine

import `in`.nijatva.unisearch.data.model.InlineInstantResult
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit
import java.util.Locale
import kotlin.math.abs
import kotlin.math.acos
import kotlin.math.asin
import kotlin.math.atan
import kotlin.math.cos
import kotlin.math.ln
import kotlin.math.log10
import kotlin.math.roundToLong
import kotlin.math.sin
import kotlin.math.sqrt
import kotlin.math.tan

/**
 * Answers a query without leaving the device: arithmetic, unit conversion, and dates.
 *
 * Arithmetic goes through a shunting-yard pass (infix to postfix, then evaluate), which is
 * what lets it handle precedence, parentheses, `^`, factorial and the trigonometric
 * functions without a grammar for each. Everything else is a table lookup.
 */
object InlineInstantEngine {

    fun evaluate(rawQuery: String): InlineInstantResult? {
        val query = rawQuery.trim()
        if (query.length < 2) return null
        return evalDate(query) ?: evalUnit(query) ?: evalMath(query)
    }

    // ------------------------------------------------------------------ dates

    private val RELATIVE = Regex(
        """^(?:in\s+)?(\d+)\s*(min(?:ute)?s?|hours?|days?|weeks?|months?|years?)\s*(?:from now)?$""",
        RegexOption.IGNORE_CASE,
    )
    private val AGO = Regex(
        """^(\d+)\s*(min(?:ute)?s?|hours?|days?|weeks?|months?|years?)\s+ago$""",
        RegexOption.IGNORE_CASE,
    )
    private val UNTIL = Regex(
        """^(?:days?\s+until|how many days until)\s+(.+)$""",
        RegexOption.IGNORE_CASE,
    )

    private fun evalDate(query: String): InlineInstantResult? {
        val now = LocalDateTime.now()
        val lowered = query.lowercase(Locale.ROOT).removePrefix("+").trim()

        when (lowered) {
            "now", "time", "date", "today", "what time is it" -> {
                return InlineInstantResult(
                    type = "date",
                    expression = "Now",
                    result = now.format(DateTimeFormatter.ofPattern("EEE, d MMM yyyy • h:mm a")),
                )
            }
            "tomorrow" -> return dayResult("Tomorrow", LocalDate.now().plusDays(1))
            "yesterday" -> return dayResult("Yesterday", LocalDate.now().minusDays(1))
        }

        RELATIVE.matchEntire(lowered)?.let { match ->
            val amount = match.groupValues[1].toLongOrNull() ?: return null
            val unit = match.groupValues[2]
            val target = shift(now, amount, unit)
            return InlineInstantResult(
                type = "date",
                expression = "In $amount $unit",
                result = target.format(DateTimeFormatter.ofPattern("EEE, d MMM yyyy • h:mm a")),
            )
        }

        AGO.matchEntire(lowered)?.let { match ->
            val amount = match.groupValues[1].toLongOrNull() ?: return null
            val unit = match.groupValues[2]
            val target = shift(now, -amount, unit)
            return InlineInstantResult(
                type = "date",
                expression = "$amount $unit ago",
                result = target.format(DateTimeFormatter.ofPattern("EEE, d MMM yyyy • h:mm a")),
            )
        }

        UNTIL.matchEntire(lowered)?.let { match ->
            val target = parseLooseDate(match.groupValues[1]) ?: return null
            val days = ChronoUnit.DAYS.between(LocalDate.now(), target)
            return InlineInstantResult(
                type = "date",
                expression = "Days until ${target.format(DateTimeFormatter.ofPattern("d MMM yyyy"))}",
                result = if (days >= 0) "$days days" else "${-days} days ago",
            )
        }

        return null
    }

    private fun shift(from: LocalDateTime, amount: Long, unit: String): LocalDateTime =
        when {
            unit.startsWith("min") -> from.plusMinutes(amount)
            unit.startsWith("hour") -> from.plusHours(amount)
            unit.startsWith("day") -> from.plusDays(amount)
            unit.startsWith("week") -> from.plusWeeks(amount)
            unit.startsWith("month") -> from.plusMonths(amount)
            else -> from.plusYears(amount)
        }

    private fun dayResult(label: String, date: LocalDate) = InlineInstantResult(
        type = "date",
        expression = label,
        result = date.format(DateTimeFormatter.ofPattern("EEE, d MMM yyyy")),
    )

    /** "25 dec", "dec 25", "25/12" — the shapes people actually type. */
    private fun parseLooseDate(text: String): LocalDate? {
        // Month names arrive lowercased; the formatter wants them capitalised.
        val cleaned = text.trim().replace(",", "")
            .split(" ")
            .joinToString(" ") { word -> word.replaceFirstChar { it.uppercase() } }
        val formats = listOf(
            "d MMM", "d MMMM", "MMM d", "MMMM d", "d/M", "d/M/yyyy", "d-M-yyyy", "yyyy-M-d",
        )
        for (pattern in formats) {
            val withYear = if (pattern.contains("y")) pattern else "$pattern yyyy"
            runCatching {
                val formatter = DateTimeFormatter.ofPattern(withYear, Locale.ENGLISH)
                val parsed = LocalDate.parse(
                    if (pattern.contains("y")) cleaned else "$cleaned ${LocalDate.now().year}",
                    formatter,
                )
                return parsed
            }
        }
        return null
    }

    // ------------------------------------------------------------------ units

    private data class UnitDef(val family: String, val factor: Double)

    private val units: Map<String, UnitDef> = buildMap {
        // length, metres
        put("mm", UnitDef("length", 0.001)); put("cm", UnitDef("length", 0.01))
        put("m", UnitDef("length", 1.0)); put("km", UnitDef("length", 1000.0))
        put("in", UnitDef("length", 0.0254)); put("ft", UnitDef("length", 0.3048))
        put("yd", UnitDef("length", 0.9144)); put("mi", UnitDef("length", 1609.344))
        put("nmi", UnitDef("length", 1852.0))
        // mass, kilograms
        put("mg", UnitDef("mass", 0.000001)); put("g", UnitDef("mass", 0.001))
        put("kg", UnitDef("mass", 1.0)); put("lb", UnitDef("mass", 0.45359237))
        put("oz", UnitDef("mass", 0.028349523125)); put("ton", UnitDef("mass", 1000.0))
        // volume, litres
        put("ml", UnitDef("volume", 0.001)); put("l", UnitDef("volume", 1.0))
        put("gal", UnitDef("volume", 3.785411784)); put("cup", UnitDef("volume", 0.2365882365))
        put("floz", UnitDef("volume", 0.0295735295625)); put("tbsp", UnitDef("volume", 0.01478676478125))
        // data, bytes
        put("byte", UnitDef("data", 1.0)); put("kb", UnitDef("data", 1024.0))
        put("mb", UnitDef("data", 1048576.0)); put("gb", UnitDef("data", 1073741824.0))
        put("tb", UnitDef("data", 1099511627776.0))
        // time, seconds
        put("s", UnitDef("time", 1.0)); put("min", UnitDef("time", 60.0))
        put("h", UnitDef("time", 3600.0)); put("day", UnitDef("time", 86400.0))
        put("week", UnitDef("time", 604800.0))
        // area, square metres
        put("sqm", UnitDef("area", 1.0)); put("sqft", UnitDef("area", 0.09290304))
        put("acre", UnitDef("area", 4046.8564224)); put("ha", UnitDef("area", 10000.0))
        // pressure, pascals
        put("pa", UnitDef("pressure", 1.0)); put("kpa", UnitDef("pressure", 1000.0))
        put("bar", UnitDef("pressure", 100000.0)); put("atm", UnitDef("pressure", 101325.0))
        put("psi", UnitDef("pressure", 6894.757))
        // speed, metres per second
        put("ms", UnitDef("speed", 1.0)); put("kmh", UnitDef("speed", 0.2777778))
        put("mph", UnitDef("speed", 0.44704))
    }

    private val words = mapOf(
        "kilometres" to "km", "kilometers" to "km", "metres" to "m", "meters" to "m",
        "miles" to "mi", "mile" to "mi", "feet" to "ft", "foot" to "ft",
        "inches" to "in", "inch" to "in", "kilograms" to "kg", "pounds" to "lb",
        "pound" to "lb", "grams" to "g", "litres" to "l", "liters" to "l",
        "hours" to "h", "hour" to "h", "minutes" to "min", "minute" to "min",
        "seconds" to "s", "second" to "s", "days" to "day", "weeks" to "week",
        "kilobytes" to "kb", "megabytes" to "mb", "gigabytes" to "gb",
        "bytes" to "byte", "acres" to "acre", "hectares" to "ha",
        "celsius" to "c", "fahrenheit" to "f", "kelvin" to "k",
    )

    private val temperatures = setOf("c", "f", "k")
    private val conversion = Regex("""^(-?\d+(?:\.\d+)?)\s*([a-z°]+)\s*(?:to|in)\s*([a-z°]+)$""")

    private fun evalUnit(query: String): InlineInstantResult? {
        val match = conversion.matchEntire(query.lowercase(Locale.ROOT).trim()) ?: return null
        val value = match.groupValues[1].toDoubleOrNull() ?: return null
        val from = canonical(match.groupValues[2]) ?: return null
        val to = canonical(match.groupValues[3]) ?: return null

        val result = when {
            from in temperatures && to in temperatures -> temperature(value, from, to)
            units[from] != null && units[to] != null && units[from]!!.family == units[to]!!.family ->
                value * units[from]!!.factor / units[to]!!.factor
            else -> return null
        }
        return InlineInstantResult(
            type = "unit",
            expression = "${format(value)} $from = ${format(result)} $to",
            result = "${format(result)} $to",
        )
    }

    private fun canonical(word: String): String? {
        val cleaned = word.trim().removeSuffix("°")
        if (cleaned in units || cleaned in temperatures) return cleaned
        return words[cleaned]
    }

    private fun temperature(value: Double, from: String, to: String): Double {
        val celsius = when (from) {
            "c" -> value
            "f" -> (value - 32) * 5 / 9
            else -> value - 273.15
        }
        return when (to) {
            "c" -> celsius
            "f" -> celsius * 9 / 5 + 32
            else -> celsius + 273.15
        }
    }

    // ------------------------------------------------------------------ maths

    private val PERCENT_OF = Regex("""^(\d*\.?\d+)\s*%\s*of\s*(\d*\.?\d+)$""")

    /** True when the text looks like something to calculate rather than something to search. */
    fun looksLikeMath(query: String): Boolean {
        val text = query.trim()
        if (text.isEmpty()) return false
        if (PERCENT_OF.matches(text)) return true
        val hasDigit = text.any { it.isDigit() } || text.contains('π')
        val hasOperator = text.any { it in "+-*/^%!√()" } ||
            listOf("sqrt", "log", "ln", "sin", "cos", "tan").any { text.contains(it) }
        return hasDigit && hasOperator
    }

    private fun evalMath(query: String): InlineInstantResult? {
        val text = query.lowercase(Locale.ROOT).trim()

        PERCENT_OF.matchEntire(text)?.let { match ->
            val percent = match.groupValues[1].toDoubleOrNull() ?: return null
            val of = match.groupValues[2].toDoubleOrNull() ?: return null
            val value = percent / 100.0 * of
            return InlineInstantResult(
                type = "math",
                expression = "$percent% of $of",
                result = format(value),
            )
        }

        if (!looksLikeMath(text)) return null

        val normalised = text
            .replace("×", "*")
            .replace("÷", "/")
            .replace("π", "pi")
            .replace("√", "sqrt")
            .replace(",", "")

        return try {
            val postfix = toPostfix(normalised)
            val value = evaluatePostfix(postfix)
            if (value.isNaN() || value.isInfinite()) return null
            InlineInstantResult(type = "math", expression = query.trim(), result = format(value))
        } catch (bad: Exception) {
            null
        }
    }

    private fun toPostfix(input: String): List<String> {
        val output = ArrayList<String>()
        val stack = ArrayDeque<String>()
        var index = 0

        while (index < input.length) {
            val ch = input[index]
            when {
                ch.isWhitespace() -> index++

                ch.isDigit() || ch == '.' -> {
                    val start = index
                    while (index < input.length && (input[index].isDigit() || input[index] == '.')) index++
                    output.add(input.substring(start, index))
                }

                ch.isLetter() -> {
                    val start = index
                    while (index < input.length && input[index].isLetter()) index++
                    val word = input.substring(start, index)
                    when (word) {
                        "pi" -> output.add(Math.PI.toString())
                        "e" -> output.add(Math.E.toString())
                        in FUNCTIONS -> stack.addLast(word)
                        else -> throw IllegalArgumentException("unknown word: $word")
                    }
                }

                ch == '(' -> { stack.addLast("("); index++ }
                ch == ')' -> {
                    while (stack.isNotEmpty() && stack.last() != "(") output.add(stack.removeLast())
                    if (stack.isEmpty()) throw IllegalArgumentException("unbalanced")
                    stack.removeLast()
                    // a function waiting behind the parenthesis belongs to this group
                    if (stack.isNotEmpty() && stack.last() in FUNCTIONS) output.add(stack.removeLast())
                    index++
                }
                ch == '!' -> { output.add("!"); index++ }
                ch in "+-*/^%" -> {
                    // unary minus: at the start, or after another operator
                    val unary = (ch == '-') && (
                        output.isEmpty() && stack.isEmpty() ||
                            (stack.isNotEmpty() && stack.last() in "+-*/^(") ||
                            (output.isEmpty() && stack.isNotEmpty())
                        )
                    if (unary) {
                        output.add("-1")
                        stack.addLast("*")
                        index++
                    } else {
                        while (stack.isNotEmpty() && stack.last() !in "(" &&
                            precedence(stack.last()[0]) >= precedence(ch)
                        ) {
                            output.add(stack.removeLast())
                        }
                        stack.addLast(ch.toString())
                        index++
                    }
                }
                else -> throw IllegalArgumentException("bad char: $ch")
            }
        }
        while (stack.isNotEmpty()) {
            val top = stack.removeLast()
            if (top == "(") throw IllegalArgumentException("unbalanced")
            output.add(top)
        }
        return output
    }

    private fun precedence(operator: Char): Int = when (operator) {
        '+', '-' -> 1
        '*', '/' -> 2
        '^' -> 3
        else -> 0
    }

    private fun evaluatePostfix(postfix: List<String>): Double {
        val stack = ArrayDeque<Double>()
        for (token in postfix) {
            when {
                token == "!" -> {
                    val value = stack.removeLast()
                    stack.addLast(factorial(value))
                }
                token in FUNCTIONS -> {
                    val value = stack.removeLast()
                    stack.addLast(applyFunction(token, value))
                }
                token.length == 1 && token[0] in "+-*/^%" -> {
                    val b = stack.removeLast()
                    val a = stack.removeLast()
                    stack.addLast(
                        when (token[0]) {
                            '+' -> a + b
                            '-' -> a - b
                            '*' -> a * b
                            '/' -> if (b == 0.0) throw ArithmeticException("divide by zero") else a / b
                            '^' -> Math.pow(a, b)
                            else -> a % b
                        },
                    )
                }
                else -> stack.addLast(token.toDouble())
            }
        }
        if (stack.size != 1) throw IllegalArgumentException("bad expression")
        return stack.removeLast()
    }

    private val FUNCTIONS = setOf("sqrt", "log", "ln", "sin", "cos", "tan", "asin", "acos", "atan", "abs")

    private fun applyFunction(name: String, value: Double): Double = when (name) {
        "sqrt" -> sqrt(value)
        "log" -> log10(value)
        "ln" -> ln(value)
        "sin" -> sin(Math.toRadians(value))
        "cos" -> cos(Math.toRadians(value))
        "tan" -> tan(Math.toRadians(value))
        "asin" -> Math.toDegrees(asin(value))
        "acos" -> Math.toDegrees(acos(value))
        "atan" -> Math.toDegrees(atan(value))
        else -> abs(value)
    }

    private fun factorial(value: Double): Double {
        if (value < 0 || value > 170 || value != value.toLong().toDouble()) {
            throw IllegalArgumentException("factorial")
        }
        var result = 1.0
        for (i in 2..value.toLong()) result *= i
        return result
    }

    fun format(value: Double): String {
        if (value.isNaN() || value.isInfinite()) return "—"
        if (abs(value) >= 1e12) return value.toLong().toString()
        val rounded = (value * 1_000_000.0).roundToLong() / 1_000_000.0
        return if (rounded == rounded.toLong().toDouble()) {
            rounded.toLong().toString()
        } else {
            rounded.toString()
        }
    }
}

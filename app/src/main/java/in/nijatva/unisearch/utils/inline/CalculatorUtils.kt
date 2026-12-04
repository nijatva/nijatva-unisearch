package `in`.nijatva.unisearch.utils.inline

/**
 * Arithmetic and unit conversion, answered on the device.
 *
 * A recursive-descent parser rather than an eval: the input is a string from a text field,
 * and the only thing it may ever produce is a number.
 */
object CalculatorUtils {

    fun evaluate(raw: String): String? {
        val query = raw.trim()
        if (query.isEmpty()) return null
        return CalculateUnitUtils.convert(query) ?: arithmetic(query.lowercase())
    }

    private fun arithmetic(query: String): String? {
        if (query.any { it !in "0123456789.+-*/() " }) return null
        if (query.none { it.isDigit() }) return null
        if (query.none { it in "+-*/" }) return null
        return try {
            val parser = Parser(query.replace(" ", ""))
            val value = parser.expression()
            if (!parser.done()) null else CalculateUnitUtils.format(value)
        } catch (bad: Exception) {
            null
        }
    }

    private class Parser(private val text: String) {
        private var at = 0

        fun done(): Boolean = at >= text.length

        fun expression(): Double {
            var value = term()
            while (!done()) {
                when (text[at]) {
                    '+' -> { at++; value += term() }
                    '-' -> { at++; value -= term() }
                    else -> return value
                }
            }
            return value
        }

        private fun term(): Double {
            var value = factor()
            while (!done()) {
                when (text[at]) {
                    '*' -> { at++; value *= factor() }
                    '/' -> {
                        at++
                        val divisor = factor()
                        if (divisor == 0.0) throw ArithmeticException("divide by zero")
                        value /= divisor
                    }
                    else -> return value
                }
            }
            return value
        }

        private fun factor(): Double {
            if (done()) throw IllegalArgumentException("end")
            if (text[at] == '(') {
                at++
                val value = expression()
                if (done() || text[at] != ')') throw IllegalArgumentException("paren")
                at++
                return value
            }
            if (text[at] == '-') { at++; return -factor() }
            if (text[at] == '+') { at++; return factor() }
            val start = at
            while (!done() && (text[at].isDigit() || text[at] == '.')) at++
            if (start == at) throw IllegalArgumentException("number")
            return text.substring(start, at).toDouble()
        }
    }
}

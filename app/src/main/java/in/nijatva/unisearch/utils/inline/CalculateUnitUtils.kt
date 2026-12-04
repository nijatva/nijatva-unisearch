package `in`.nijatva.unisearch.utils.inline

import kotlin.math.abs
import kotlin.math.roundToLong

/** Length, mass, volume, data, time and temperature. */
object CalculateUnitUtils {

    private data class UnitDef(val family: String, val factor: Double)

    private val units = mapOf(
        "mm" to UnitDef("length", 0.001), "cm" to UnitDef("length", 0.01),
        "m" to UnitDef("length", 1.0), "km" to UnitDef("length", 1000.0),
        "in" to UnitDef("length", 0.0254), "ft" to UnitDef("length", 0.3048),
        "yd" to UnitDef("length", 0.9144), "mi" to UnitDef("length", 1609.344),
        "mg" to UnitDef("mass", 0.000001), "g" to UnitDef("mass", 0.001),
        "kg" to UnitDef("mass", 1.0), "lb" to UnitDef("mass", 0.45359237),
        "oz" to UnitDef("mass", 0.028349523125),
        "ml" to UnitDef("volume", 0.001), "l" to UnitDef("volume", 1.0),
        "gal" to UnitDef("volume", 3.785411784),
        "kb" to UnitDef("data", 1024.0), "mb" to UnitDef("data", 1048576.0),
        "gb" to UnitDef("data", 1073741824.0),
        "s" to UnitDef("time", 1.0), "min" to UnitDef("time", 60.0),
        "h" to UnitDef("time", 3600.0), "day" to UnitDef("time", 86400.0),
    )

    private val words = mapOf(
        "kilometres" to "km", "kilometers" to "km", "metres" to "m", "meters" to "m",
        "miles" to "mi", "mile" to "mi", "feet" to "ft", "foot" to "ft",
        "inches" to "in", "inch" to "in", "kilograms" to "kg", "pounds" to "lb",
        "pound" to "lb", "grams" to "g", "litres" to "l", "liters" to "l",
        "hours" to "h", "hour" to "h", "minutes" to "min", "minute" to "min",
        "seconds" to "s", "second" to "s", "days" to "day",
    )

    private val temperatures = setOf("c", "f", "k")
    private val pattern = Regex("""^(-?\d+(?:\.\d+)?)\s*([a-z°]+)\s*(?:to|in)\s*([a-z°]+)$""")

    fun convert(query: String): String? {
        val found = pattern.matchEntire(query.trim().lowercase()) ?: return null
        val value = found.groupValues[1].toDoubleOrNull() ?: return null
        val from = canonical(found.groupValues[2]) ?: return null
        val to = canonical(found.groupValues[3]) ?: return null

        val result = when {
            from in temperatures && to in temperatures -> temperature(value, from, to)
            units[from] != null && units[to] != null && units[from]!!.family == units[to]!!.family ->
                value * units[from]!!.factor / units[to]!!.factor
            else -> return null
        }
        return format(value) + " " + from + " = " + format(result) + " " + to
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

    fun format(value: Double): String {
        if (value.isNaN() || value.isInfinite()) return "—"
        val rounded = (value * 1_000_000.0).roundToLong() / 1_000_000.0
        return if (rounded == rounded.toLong().toDouble()) {
            rounded.toLong().toString()
        } else {
            rounded.toString()
        }
    }

    /** Kept for the caller that only wants a sanity check on the magnitude. */
    fun isLarge(value: Double): Boolean = abs(value) >= 1e12
}

package `in`.nijatva.unisearch.utils

/**
 * The ranking.
 *
 * Exact name, then prefix, then substring, then a fuzzy match — and a usage boost so the
 * app you open every morning comes first even when its name is longer.
 */
object SearchUtils {

    fun score(query: String, target: String, fuzzy: Boolean, launchCount: Int = 0): Int {
        if (query.isEmpty()) return 0
        val haystack = target.lowercase()
        val direct = haystack.indexOf(query)
        val base = when {
            direct < 0 -> if (fuzzy) fuzzyScore(query, haystack) else 0
            haystack == query -> 1000
            direct == 0 -> 900 - haystack.length
            else -> 600 - direct - haystack.length
        }
        if (base <= 0) return 0
        return base + launchCount.coerceAtMost(20) * 5
    }

    private fun fuzzyScore(query: String, target: String): Int {
        var targetIndex = 0
        var matched = 0
        var run = 0
        var bonus = 0
        for (character in query) {
            var found = -1
            var index = targetIndex
            while (index < target.length) {
                if (target[index] == character) { found = index; break }
                index++
            }
            if (found < 0) return 0
            if (found == targetIndex && matched > 0) {
                run++
                bonus += run * 3
            } else {
                run = 0
                bonus -= (found - targetIndex).coerceAtMost(3)
            }
            matched++
            targetIndex = found + 1
        }
        return 300 + bonus + matched * 2
    }
}

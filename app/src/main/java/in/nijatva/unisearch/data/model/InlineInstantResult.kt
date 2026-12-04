package `in`.nijatva.unisearch.data.model

/**
 * One inline answer: arithmetic, a unit conversion, or a date difference.
 *
 * `type` says which of the three it is, so the row can label itself without guessing from
 * the text.
 */
data class InlineInstantResult(
    val type: String,
    val expression: String,
    val result: String,
)

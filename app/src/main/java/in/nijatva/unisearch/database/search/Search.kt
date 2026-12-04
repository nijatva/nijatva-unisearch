package `in`.nijatva.unisearch.database.search

/** One remembered query. */
data class Search(
    val id: Long = 0,
    val query: String,
    val createdAt: Long = System.currentTimeMillis(),
)

package `in`.nijatva.unisearch.helper

import android.os.Handler
import android.os.Looper
import java.util.concurrent.Executors

/**
 * A tiny background runner.
 *
 * Two threads, a main-looper callback, and nothing else — the app never does more than one
 * index at a time, and a coroutine runtime would be a dependency for four lines of work.
 */
object TaskRunner {

    private val executor = Executors.newFixedThreadPool(2)
    private val main = Handler(Looper.getMainLooper())

    fun <T> run(work: () -> T, onDone: (T) -> Unit = {}) {
        executor.execute {
            val result = runCatching(work)
            result.getOrNull()?.let { value -> main.post { onDone(value) } }
        }
    }

    fun run(work: () -> Unit) {
        executor.execute { runCatching(work) }
    }
}

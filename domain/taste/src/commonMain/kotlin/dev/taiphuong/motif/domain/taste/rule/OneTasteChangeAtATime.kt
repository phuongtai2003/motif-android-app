package dev.taiphuong.motif.domain.taste.rule

import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

class OneTasteChangeAtATime {
    private val mutex = Mutex()

    suspend fun <T> run(work: suspend () -> T): T = withContext(NonCancellable) { mutex.withLock { work() } }
}

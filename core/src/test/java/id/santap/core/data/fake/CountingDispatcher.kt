package id.santap.core.data.fake

import kotlin.coroutines.CoroutineContext
import kotlinx.coroutines.CoroutineDispatcher

/** Runs every block at once on the calling thread and counts how often it was asked to dispatch. */
class CountingDispatcher : CoroutineDispatcher() {

    var dispatchCount = 0
        private set

    override fun dispatch(context: CoroutineContext, block: Runnable) {
        dispatchCount++
        block.run()
    }
}

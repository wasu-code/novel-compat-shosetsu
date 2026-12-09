package kuchihige.utils

import android.os.Handler
import android.os.Looper
import kotlinx.coroutines.CoroutineExceptionHandler
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

val mainHandler by lazy { Handler(Looper.getMainLooper()) }

private val ioScope = CoroutineScope(
    SupervisorJob() + Dispatchers.IO +
        CoroutineExceptionHandler { _, e -> android.util.Log.e("WSU", "Unhandled error in launchIO", e) },
)

fun launchIO(block: suspend () -> Unit): Job = ioScope.launch {
    block()
}

fun runOnMain(block: () -> Unit) {
    mainHandler.post(block)
}

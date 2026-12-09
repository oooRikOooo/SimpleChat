package com.andriipedosenko.simplechat.common

import kotlin.coroutines.cancellation.CancellationException

/**
 * Like [runCatching], but a cancelled coroutine is not turned into a failed [Result]: the cancellation is rethrown
 * so structured concurrency keeps working.
 */
inline fun <T> runSuspendCatching(block: () -> T): Result<T> =
    runCatching(block).onFailure { if (it is CancellationException) throw it }

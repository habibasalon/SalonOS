package com.habiba.salonos.sync.domain

import java.time.Duration
import java.time.LocalDateTime
import kotlin.math.min

class SyncRetryPolicy(
    val maxAttempts: Int = DEFAULT_MAX_ATTEMPTS,
    private val firstDelay: Duration = Duration.ofSeconds(15),
    private val maxDelay: Duration = Duration.ofHours(6)
) {
    fun nextAttemptAt(now: LocalDateTime, attemptCount: Int): LocalDateTime {
        val exponent = min(attemptCount.coerceAtLeast(1) - 1, 10)
        val multiplier = 1L shl exponent
        val delaySeconds = min(firstDelay.seconds * multiplier, maxDelay.seconds)
        return now.plusSeconds(delaySeconds)
    }

    fun shouldBecomePermanent(attemptCount: Int, maxAttempts: Int = this.maxAttempts): Boolean {
        return attemptCount >= maxAttempts
    }

    companion object {
        const val DEFAULT_MAX_ATTEMPTS = 6
    }
}

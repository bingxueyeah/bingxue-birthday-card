package com.bingxue.birthdaycard.domain.model

/** Ephemeral card state. A new activation replaces the current celebration. */
data class Celebration(
    val generation: Int = 0,
    val elapsedMs: Double = 0.0,
    val running: Boolean = false,
    val hasCelebrated: Boolean = false,
) {
    fun restart() = Celebration(generation + 1, 0.0, true, true)
    fun advance(deltaMs: Double): Celebration {
        if (!running) return this
        val elapsed = (elapsedMs + deltaMs).coerceAtMost(3000.0)
        return copy(elapsedMs = elapsed, running = elapsed < 3000.0)
    }
    val feedback: String get() = when {
        running -> "A little joy for you!"
        hasCelebrated -> "Celebrate again"
        else -> "Tap to send a little joy"
    }
}

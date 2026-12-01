package com.bingxue.birthdaycard

import com.bingxue.birthdaycard.domain.model.Celebration
import org.junit.Assert.*
import org.junit.Test

class CelebrationTest {
    @Test fun newActivationRestartsAnActiveSequenceWithoutQueueing() {
        val active = Celebration().restart().advance(2100.0)
        val restarted = active.restart()
        assertEquals(2, restarted.generation)
        assertEquals(0.0, restarted.elapsedMs, 0.0)
        assertTrue(restarted.running)
        assertTrue(restarted.advance(2999.0).running)
        assertFalse(restarted.advance(3000.0).running)
    }

    @Test fun completionLeavesTheCardReadyForAnotherCelebration() {
        val completed = Celebration().restart().advance(5000.0)
        assertEquals("Celebrate again", completed.feedback)
        assertEquals(3000.0, completed.elapsedMs, 0.0)
        assertTrue(completed.restart().running)
        assertEquals("Tap to send a little joy", Celebration().feedback)
    }
}

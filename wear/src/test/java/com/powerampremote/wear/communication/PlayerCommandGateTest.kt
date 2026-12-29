package com.powerampremote.wear.communication

import org.junit.Assert.*
import org.junit.Test

class PlayerCommandGateTest {
    private val play = PlayerProtocol.Command.PLAY
    private val pause = PlayerProtocol.Command.PAUSE
    private val next = PlayerProtocol.Command.NEXT

    @Test fun repeatedNextIsAcceptedUpToTheLimit() {
        for (size in 0 until PlayerCommandGate.MAX_IN_FLIGHT)
            assertTrue(PlayerCommandGate.accepts(List(size) { next }, next))
        assertFalse(PlayerCommandGate.accepts(List(PlayerCommandGate.MAX_IN_FLIGHT) { next }, next))
    }

    @Test fun duplicatePlayIsRejected() {
        assertFalse(PlayerCommandGate.accepts(listOf(play), play))
        assertFalse(PlayerCommandGate.accepts(listOf(next, play), play))
    }

    @Test fun playAfterPauseIsAccepted() {
        assertTrue(PlayerCommandGate.accepts(listOf(pause), play))
    }

    @Test fun commandAfterSkipWaitsForTheTrackToSettle() {
        assertEquals(1_000L, PlayerCommandGate.settleDelay(next, 0))
        assertEquals(400L, PlayerCommandGate.settleDelay(next, 600))
        assertEquals(0L, PlayerCommandGate.settleDelay(PlayerProtocol.Command.PREVIOUS, 5_000))
        assertEquals(0L, PlayerCommandGate.settleDelay(pause, 0))
    }
}

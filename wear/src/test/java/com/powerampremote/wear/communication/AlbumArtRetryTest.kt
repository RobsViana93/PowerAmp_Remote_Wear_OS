package com.powerampremote.wear.communication

import org.junit.Assert.*
import org.junit.Test

class AlbumArtRetryTest {
    @Test fun confirmedMissingCoverWaitsTenMinutes() {
        val retry = AlbumArtRetry()
        retry.missing(1, 0)
        assertFalse(retry.canTry(1, 599_999))
        assertTrue(retry.canTry(1, 600_000))
        assertNull(retry.nextRetryDelay(listOf(1), 0))
    }

    @Test fun transientFailuresBackOffFiveFifteenSixtySeconds() {
        val retry = AlbumArtRetry()
        retry.failed(1, 0)
        assertFalse(retry.canTry(1, 4_999))
        assertTrue(retry.canTry(1, 5_000))
        retry.failed(1, 5_000)
        assertFalse(retry.canTry(1, 19_999))
        assertTrue(retry.canTry(1, 20_000))
        retry.failed(1, 20_000)
        assertFalse(retry.canTry(1, 79_999))
        assertTrue(retry.canTry(1, 80_000))
        retry.failed(1, 80_000)
        assertTrue(retry.canTry(1, 140_000))
    }

    @Test fun successOrClearResetsTheBackoff() {
        val retry = AlbumArtRetry()
        retry.failed(1, 0)
        retry.succeeded(1)
        assertTrue(retry.canTry(1, 0))
        retry.failed(2, 0)
        retry.clear()
        assertTrue(retry.canTry(2, 0))
        assertNull(retry.nextRetryDelay(listOf(2), 0))
    }

    @Test fun nextRetryDelayPicksTheSmallestWait() {
        val retry = AlbumArtRetry()
        retry.failed(1, 0)
        retry.failed(2, 0)
        retry.failed(2, 5_000)
        retry.missing(3, 0)
        assertEquals(4_000L, retry.nextRetryDelay(listOf(2, 1, 3), 1_000))
        assertEquals(19_000L, retry.nextRetryDelay(listOf(2), 1_000))
        assertNull(retry.nextRetryDelay(listOf(3), 1_000))
    }

    @Test fun oldestEntryIsEvictedAfterTheLimit() {
        val retry = AlbumArtRetry()
        retry.failed(0, 0)
        for (id in 1L..AlbumArtRetry.MAX_ENTRIES.toLong()) retry.missing(id, 0)
        assertTrue(retry.canTry(0, 0))
    }
}

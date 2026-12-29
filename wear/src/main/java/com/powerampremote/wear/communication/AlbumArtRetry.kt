package com.powerampremote.wear.communication

/** Controla quando uma capa pode ser pedida de novo; falhas transitórias voltam logo, ausência confirmada espera. */
internal class AlbumArtRetry {
    private class Entry(val retryAt: Long, val attempts: Int)
    private val entries = LinkedHashMap<Long, Entry>()

    fun missing(id: Long, now: Long) = put(id, Entry(now + MISSING_DELAY_MS, 0))

    fun failed(id: Long, now: Long) {
        val attempts = (entries[id]?.attempts ?: 0) + 1
        put(id, Entry(now + delayFor(attempts), attempts))
    }

    fun succeeded(id: Long) { entries.remove(id) }

    fun clear() = entries.clear()

    fun canTry(id: Long, now: Long): Boolean = entries[id]?.let { now >= it.retryAt } != false

    /** Menor espera até uma falha transitória ficar elegível; null se nenhuma espera. */
    fun nextRetryDelay(ids: List<Long>, now: Long): Long? =
        ids.mapNotNull { id -> entries[id]?.takeIf { it.attempts > 0 && now < it.retryAt }?.let { it.retryAt - now } }
            .minOrNull()

    private fun put(id: Long, entry: Entry) {
        entries.remove(id)
        entries[id] = entry
        while (entries.size > MAX_ENTRIES) entries.remove(entries.keys.first())
    }

    companion object {
        const val MAX_ENTRIES = 48
        const val MISSING_DELAY_MS = 10 * 60_000L

        fun delayFor(attempts: Int): Long = when (attempts) {
            1 -> 5_000L
            2 -> 15_000L
            else -> 60_000L
        }
    }
}

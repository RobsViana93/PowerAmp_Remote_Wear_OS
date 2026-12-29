package com.powerampremote.wear.communication

/** Limita comandos de reprodução pendentes; PLAY/PAUSE repetido não é reenviado. */
internal object PlayerCommandGate {
    const val MAX_IN_FLIGHT = 4

    /** O Poweramp ignora comandos recebidos logo após a troca de faixa. */
    const val SKIP_SETTLE_MS = 1_000L

    fun settleDelay(previous: PlayerProtocol.Command, elapsedMs: Long): Long =
        if (previous == PlayerProtocol.Command.NEXT || previous == PlayerProtocol.Command.PREVIOUS)
            (SKIP_SETTLE_MS - elapsedMs).coerceIn(0, SKIP_SETTLE_MS) else 0

    fun accepts(inFlight: List<PlayerProtocol.Command>, command: PlayerProtocol.Command): Boolean {
        if (inFlight.size >= MAX_IN_FLIGHT) return false
        if ((command == PlayerProtocol.Command.PLAY || command == PlayerProtocol.Command.PAUSE) &&
            inFlight.lastOrNull() == command) return false
        return true
    }
}

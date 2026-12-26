package com.ghostmode.app.system

import android.util.Log
import java.io.IOException

/** What is known about the SIM in one slot. [carrier] is `null` if the SIM has no name, or there is no SIM. */
data class SimCard(val carrier: String?, val isEmpty: Boolean)

/**
 * The SIMs in the phone, so the SIM choice can say "Vodafone" instead of "SIM 2" and leave out a slot with no SIM.
 *
 * Read from two system properties that list every slot separated by commas: `gsm.sim.operator.alpha` (the carrier,
 * nothing for a SIM without a name) and `gsm.sim.state` (`ABSENT` for an empty slot). Unlike the SubscriptionManager
 * API they need no permission. A slot counts as empty only when its state says `ABSENT`: a SIM without a carrier name
 * is still a SIM, and treating it as empty would stop you blocking it.
 */
object SimCarriers {

    private const val TAG = "GhostSimCarriers"
    private const val PROPERTY_CARRIER = "gsm.sim.operator.alpha"
    private const val PROPERTY_STATE = "gsm.sim.state"
    private const val STATE_ABSENT = "ABSENT"

    /** Blocks while `getprop` runs, so call it off the main thread. Empty if the properties can't be read. */
    fun read(): List<SimCard> = parse(getprop(PROPERTY_CARRIER), getprop(PROPERTY_STATE))

    /** One entry per slot, in slot order. Empty if neither property gave anything, which means unknown. */
    fun parse(carriers: String?, states: String?): List<SimCard> {
        val names = split(carriers)
        val slotStates = split(states)
        return List(maxOf(names.size, slotStates.size)) { slot ->
            val empty = slotStates.getOrNull(slot).equals(STATE_ABSENT, ignoreCase = true)
            SimCard(carrier = if (empty) null else names.getOrNull(slot)?.ifEmpty { null }, isEmpty = empty)
        }
    }

    /**
     * `true` if [slot] has no SIM, or the phone has no such slot. `false` while that is unknown, which is when
     * [cards] is empty: nothing is greyed out because of a read that failed.
     */
    fun isSlotEmpty(slot: Int, cards: List<SimCard>): Boolean =
        cards.isNotEmpty() && (cards.getOrNull(slot)?.isEmpty ?: true)

    /** How many SIMs are inserted, or `null` while that is unknown. */
    fun insertedCount(cards: List<SimCard>): Int? = if (cards.isEmpty()) null else cards.count { !it.isEmpty }

    private fun split(value: String?): List<String> =
        if (value.isNullOrBlank()) emptyList() else value.trim().split(",").map { it.trim() }

    private fun getprop(name: String): String? = try {
        ProcessBuilder("getprop", name).redirectErrorStream(true).start()
            .inputStream.bufferedReader().use { it.readText() }
    } catch (error: IOException) {
        Log.w(TAG, "Could not read $name", error)
        null
    }
}

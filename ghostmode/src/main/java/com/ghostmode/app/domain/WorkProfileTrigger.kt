package com.ghostmode.app.domain

/**
 * Decides what the work profile (#23) means for the mode. The mode is turned on while the profile
 * is paused and turned off again when it resumes, but only if the trigger turned it on: a mode
 * the user turned on themselves stays on.
 */
object WorkProfileTrigger {

    enum class Action { TURN_ON, TURN_OFF, NONE }

    fun action(profilePaused: Boolean, isOn: Boolean, ownsMode: Boolean): Action = when {
        profilePaused && !isOn -> Action.TURN_ON
        !profilePaused && isOn && ownsMode -> Action.TURN_OFF
        else -> Action.NONE
    }
}

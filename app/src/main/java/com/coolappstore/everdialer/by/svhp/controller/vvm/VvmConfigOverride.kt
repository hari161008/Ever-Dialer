package com.coolappstore.everdialer.by.svhp.controller.vvm

import android.content.Context

object VvmConfigOverride {

    data class Settings(val destinationNumber: String, val portNumber: Int)

    fun load(context: Context, subscriptionId: Int): Settings? {
        val prefs = prefs(context)
        val number = prefs.getString(key(subscriptionId, KEY_NUMBER), null)
            ?.takeIf { it.isNotBlank() }
            ?: return null
        return Settings(number, prefs.getInt(key(subscriptionId, KEY_PORT), 0))
    }

    fun save(context: Context, subscriptionId: Int, destinationNumber: String, portNumber: Int) {
        prefs(context).edit()
            .putString(key(subscriptionId, KEY_NUMBER), destinationNumber.trim())
            .putInt(key(subscriptionId, KEY_PORT), portNumber)
            .apply()
    }

    fun clear(context: Context, subscriptionId: Int) {
        prefs(context).edit()
            .remove(key(subscriptionId, KEY_NUMBER))
            .remove(key(subscriptionId, KEY_PORT))
            .apply()
    }

    private fun prefs(context: Context) =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    private fun key(subscriptionId: Int, suffix: String) = "$subscriptionId.$suffix"

    private const val PREFS_NAME = "vvm_config_override"
    private const val KEY_NUMBER = "destination"
    private const val KEY_PORT = "port"
}

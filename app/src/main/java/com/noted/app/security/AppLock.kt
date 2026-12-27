package com.noted.app.security

import android.content.Context
import android.content.SharedPreferences
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

/** How long Noted may sit in the background before it asks for the PIN again. */
enum class LockDelay(val label: String, val millis: Long) {
    Immediate("Immediately", 0L),
    Half("After 30 seconds", 30_000L),
    Minute("After 1 minute", 60_000L),
    Five("After 5 minutes", 5 * 60_000L)
}

/**
 * The lock is stored outside the notebook on purpose: a JSON backup should
 * never carry someone's PIN, and restoring a backup should never turn a lock
 * on or off. Everything here is local, like the notes themselves.
 */
class AppLock private constructor(private val prefs: SharedPreferences) {

    var enabled by mutableStateOf(prefs.contains(KEY_HASH))
        private set

    var delay by mutableStateOf(
        LockDelay.entries.firstOrNull { it.millis == prefs.getLong(KEY_DELAY, 0L) } ?: LockDelay.Immediate
    )
        private set

    /** Whether reminder notifications may show the note's text while locked. */
    var titlesInNotifications by mutableStateOf(prefs.getBoolean(KEY_TITLES, false))
        private set

    fun setPin(pin: String) {
        if (!PinHash.isWellFormed(pin)) return
        val salt = PinHash.newSalt()
        prefs.edit()
            .putString(KEY_SALT, salt)
            .putString(KEY_HASH, PinHash.hash(pin, salt))
            .putInt(KEY_ITERATIONS, PinHash.ITERATIONS)
            .apply()
        enabled = true
    }

    fun check(pin: String): Boolean {
        val salt = prefs.getString(KEY_SALT, null) ?: return false
        val hash = prefs.getString(KEY_HASH, null) ?: return false
        val iterations = prefs.getInt(KEY_ITERATIONS, PinHash.ITERATIONS)
        return PinHash.verify(pin, salt, hash, iterations)
    }

    fun removePin() {
        prefs.edit().remove(KEY_SALT).remove(KEY_HASH).remove(KEY_ITERATIONS).remove(KEY_TITLES).apply()
        enabled = false
        titlesInNotifications = false
    }

    fun setLockDelay(value: LockDelay) {
        prefs.edit().putLong(KEY_DELAY, value.millis).apply()
        delay = value
    }

    fun setNotificationTitles(value: Boolean) {
        prefs.edit().putBoolean(KEY_TITLES, value).apply()
        titlesInNotifications = value
    }

    companion object {
        private const val PREFS = "noted-lock"
        private const val KEY_SALT = "salt"
        private const val KEY_HASH = "hash"
        private const val KEY_ITERATIONS = "iterations"
        private const val KEY_DELAY = "delay"
        private const val KEY_TITLES = "titles"

        @Volatile
        private var instance: AppLock? = null

        fun get(context: Context): AppLock = instance ?: synchronized(this) {
            instance ?: AppLock(
                context.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            ).also { instance = it }
        }

        /** Used by the reminder receiver, which may run without the UI. */
        fun titlesVisible(context: Context): Boolean = !get(context).enabled || get(context).titlesInNotifications
    }
}

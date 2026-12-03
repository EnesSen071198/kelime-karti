package com.enes.kelimekarti.data

import android.content.Context
import android.content.SharedPreferences
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow

class Settings(context: Context) {
    private val prefs: SharedPreferences =
        context.applicationContext.getSharedPreferences("settings", Context.MODE_PRIVATE)

    var widgetDeck: Deck
        get() = Deck.parse(prefs.getString(KEY_DECK, null))
        set(value) = prefs.edit().putString(KEY_DECK, value.key).apply()

    /** Widget'ın kendiliğinden kelime değiştirme aralığı (dakika). Android en az 15 dk izin verir. */
    var intervalMinutes: Int
        get() = prefs.getInt(KEY_INTERVAL, 15)
        set(value) = prefs.edit().putInt(KEY_INTERVAL, value.coerceAtLeast(15)).apply()

    var dailyGoal: Int
        get() = prefs.getInt(KEY_GOAL, 10)
        set(value) = prefs.edit().putInt(KEY_GOAL, value).apply()

    fun changes(): Flow<Unit> = callbackFlow {
        val l = SharedPreferences.OnSharedPreferenceChangeListener { _, _ -> trySend(Unit) }
        prefs.registerOnSharedPreferenceChangeListener(l)
        trySend(Unit)
        awaitClose { prefs.unregisterOnSharedPreferenceChangeListener(l) }
    }

    companion object {
        private const val KEY_DECK = "widget_deck"
        private const val KEY_INTERVAL = "interval_min"
        private const val KEY_GOAL = "daily_goal"
    }
}

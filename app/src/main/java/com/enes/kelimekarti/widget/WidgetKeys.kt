package com.enes.kelimekarti.widget

import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey

/** Her widget örneğinin kendi durumu (Glance state). */
object WidgetKeys {
    val CARD_ID = longPreferencesKey("card_id")
    val WORD = stringPreferencesKey("word")
    val MEANING = stringPreferencesKey("meaning")
    val EXAMPLE = stringPreferencesKey("example")
    val LEVEL = stringPreferencesKey("level")
    val POS = stringPreferencesKey("pos")
    val IS_NEW = booleanPreferencesKey("is_new")
    val REVEALED = booleanPreferencesKey("revealed")
    val STREAK = intPreferencesKey("streak")
    val ACTIVE_TODAY = booleanPreferencesKey("active_today")
    val DECK = stringPreferencesKey("deck")
    val EMPTY = booleanPreferencesKey("empty")
}

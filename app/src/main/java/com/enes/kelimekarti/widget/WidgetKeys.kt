package com.enes.kelimekarti.widget

import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey

/** Her widget örneğinin kendi durumu (Glance state, DataStore Preferences). */
object WidgetKeys {
    val CARD_ID = longPreferencesKey("card_id")
    val WORD = stringPreferencesKey("word")
    val MEANING = stringPreferencesKey("meaning")
    val EXAMPLE = stringPreferencesKey("example")
    val REVEALED = booleanPreferencesKey("revealed")
}

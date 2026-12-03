package com.enes.kelimekarti.widget

import android.content.Context
import androidx.glance.GlanceId
import androidx.glance.appwidget.GlanceAppWidgetManager
import androidx.glance.appwidget.state.getAppWidgetState
import androidx.glance.appwidget.state.updateAppWidgetState
import androidx.glance.state.PreferencesGlanceStateDefinition
import com.enes.kelimekarti.data.CardRepository

object WidgetUpdater {

    /** Widget durumuna sıradaki kartı yazar. [refreshUi] false ise ekranı yeniden çizmez. */
    suspend fun showNext(context: Context, glanceId: GlanceId, excludeId: Long?, refreshUi: Boolean = true) {
        val card = CardRepository.get(context).nextCard(excludeId)
        updateAppWidgetState(context, glanceId) { prefs ->
            prefs.clear()
            if (card != null) {
                prefs[WidgetKeys.CARD_ID] = card.id
                prefs[WidgetKeys.WORD] = card.word
                prefs[WidgetKeys.MEANING] = card.meaning
                card.example?.let { prefs[WidgetKeys.EXAMPLE] = it }
                prefs[WidgetKeys.REVEALED] = false
            }
        }
        if (refreshUi) WordWidget().update(context, glanceId)
    }

    /** Saatlik değişim: tüm widget'larda mevcut kelimeyi bir sonrakiyle değiştirir. */
    suspend fun rotateAll(context: Context) {
        val ids = GlanceAppWidgetManager(context).getGlanceIds(WordWidget::class.java)
        for (id in ids) {
            val current = getAppWidgetState(context, PreferencesGlanceStateDefinition, id)[WidgetKeys.CARD_ID]
            showNext(context, id, excludeId = current)
        }
    }
}

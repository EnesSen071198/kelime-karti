package com.enes.kelimekarti.widget

import android.content.Context
import androidx.glance.GlanceId
import androidx.glance.appwidget.GlanceAppWidgetManager
import androidx.glance.appwidget.state.getAppWidgetState
import androidx.glance.appwidget.state.updateAppWidgetState
import androidx.glance.state.PreferencesGlanceStateDefinition
import com.enes.kelimekarti.data.CardRepository
import com.enes.kelimekarti.data.CardStatus
import com.enes.kelimekarti.data.Settings

object WidgetUpdater {

    suspend fun showNext(context: Context, glanceId: GlanceId, excludeId: Long?, refreshUi: Boolean = true) {
        val repo = CardRepository.get(context)
        val deck = Settings(context).widgetDeck
        val card = repo.nextCard(deck, excludeId)
        val streak = repo.streak()
        updateAppWidgetState(context, glanceId) { p ->
            p.clear()
            p[WidgetKeys.STREAK] = streak.current
            p[WidgetKeys.ACTIVE_TODAY] = streak.activeToday
            p[WidgetKeys.DECK] = deck.shortLabel
            if (card == null) {
                p[WidgetKeys.EMPTY] = true
            } else {
                p[WidgetKeys.CARD_ID] = card.id
                p[WidgetKeys.WORD] = card.word
                p[WidgetKeys.MEANING] = card.meaning
                card.example?.let { p[WidgetKeys.EXAMPLE] = it }
                card.level?.let { p[WidgetKeys.LEVEL] = it }
                card.pos?.let { p[WidgetKeys.POS] = it }
                p[WidgetKeys.IS_NEW] = card.status == CardStatus.NEW
                p[WidgetKeys.REVEALED] = false
            }
        }
        if (refreshUi) WordWidget().update(context, glanceId)
    }

    /** Tüm widget'larda kelimeyi değiştirir (zamanlayıcı, deste değişimi, içe aktarma). */
    suspend fun rotateAll(context: Context) {
        val ids = GlanceAppWidgetManager(context).getGlanceIds(WordWidget::class.java)
        for (id in ids) {
            val current = getAppWidgetState(context, PreferencesGlanceStateDefinition, id)[WidgetKeys.CARD_ID]
            showNext(context, id, excludeId = current)
        }
    }
}

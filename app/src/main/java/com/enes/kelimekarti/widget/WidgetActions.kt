package com.enes.kelimekarti.widget

import android.content.Context
import androidx.glance.GlanceId
import androidx.glance.action.ActionParameters
import androidx.glance.appwidget.action.ActionCallback
import androidx.glance.appwidget.state.getAppWidgetState
import androidx.glance.appwidget.state.updateAppWidgetState
import androidx.glance.state.PreferencesGlanceStateDefinition
import com.enes.kelimekarti.core.Answer
import com.enes.kelimekarti.data.CardRepository
import com.enes.kelimekarti.data.Decision

/** Kelimeye dokununca anlamı açar / kapatır. */
class RevealAction : ActionCallback {
    override suspend fun onAction(context: Context, glanceId: GlanceId, parameters: ActionParameters) {
        updateAppWidgetState(context, glanceId) { p -> p[WidgetKeys.REVEALED] = !(p[WidgetKeys.REVEALED] ?: false) }
        WordWidget().update(context, glanceId)
    }
}

/** Sıradaki kelimeye geç (karar vermeden). */
class SkipAction : ActionCallback {
    override suspend fun onAction(context: Context, glanceId: GlanceId, parameters: ActionParameters) {
        val id = getAppWidgetState(context, PreferencesGlanceStateDefinition, glanceId)[WidgetKeys.CARD_ID]
        WidgetUpdater.showNext(context, glanceId, excludeId = id)
    }
}

/**
 * Yeni kelimede: Biliyorum / Öğreneceğim.
 * Tekrardaki kelimede: Bildim (SM-2 GOOD) / Bilemedim (SM-2 UNKNOWN).
 */
class CardAction : ActionCallback {
    override suspend fun onAction(context: Context, glanceId: GlanceId, parameters: ActionParameters) {
        val action = parameters[KEY] ?: return
        val cardId = getAppWidgetState(context, PreferencesGlanceStateDefinition, glanceId)[WidgetKeys.CARD_ID] ?: return
        val repo = CardRepository.get(context)
        when (action) {
            KNOW -> repo.decide(cardId, Decision.KNOW)
            LEARN -> repo.decide(cardId, Decision.LEARN)
            GOOD -> repo.review(cardId, Answer.GOOD)
            AGAIN -> repo.review(cardId, Answer.UNKNOWN)
        }
        WidgetUpdater.showNext(context, glanceId, excludeId = cardId)
    }

    companion object {
        val KEY = ActionParameters.Key<String>("card_action")
        const val KNOW = "know"
        const val LEARN = "learn"
        const val GOOD = "good"
        const val AGAIN = "again"
    }
}

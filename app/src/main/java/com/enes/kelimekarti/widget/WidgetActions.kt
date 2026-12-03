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

/** Kelimeye dokununca anlamı açar / kapatır. */
class RevealAction : ActionCallback {
    override suspend fun onAction(context: Context, glanceId: GlanceId, parameters: ActionParameters) {
        updateAppWidgetState(context, glanceId) { prefs ->
            prefs[WidgetKeys.REVEALED] = !(prefs[WidgetKeys.REVEALED] ?: false)
        }
        WordWidget().update(context, glanceId)
    }
}

/** Bilmiyorum / Zor / Kolay → SM-2 güncellenir, hemen sıradaki kart gelir. */
class AnswerAction : ActionCallback {
    override suspend fun onAction(context: Context, glanceId: GlanceId, parameters: ActionParameters) {
        val answer = parameters[ANSWER_KEY]?.let { Answer.valueOf(it) } ?: return
        val cardId = getAppWidgetState(context, PreferencesGlanceStateDefinition, glanceId)[WidgetKeys.CARD_ID] ?: return
        CardRepository.get(context).answer(cardId, answer)
        WidgetUpdater.showNext(context, glanceId, excludeId = cardId)
    }

    companion object {
        val ANSWER_KEY = ActionParameters.Key<String>("answer")
    }
}

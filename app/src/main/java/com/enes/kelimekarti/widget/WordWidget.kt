package com.enes.kelimekarti.widget

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.datastore.preferences.core.Preferences
import androidx.glance.Button
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.GlanceTheme
import androidx.glance.action.actionParametersOf
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.action.actionRunCallback
import androidx.glance.appwidget.action.actionStartActivity
import androidx.glance.appwidget.cornerRadius
import androidx.glance.appwidget.provideContent
import androidx.glance.appwidget.state.getAppWidgetState
import androidx.glance.background
import androidx.glance.currentState
import androidx.glance.layout.Column
import androidx.glance.layout.Row
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.layout.width
import androidx.glance.state.GlanceStateDefinition
import androidx.glance.state.PreferencesGlanceStateDefinition
import androidx.glance.text.FontStyle
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import com.enes.kelimekarti.core.Answer
import com.enes.kelimekarti.ui.MainActivity

class WordWidget : GlanceAppWidget() {

    override val stateDefinition: GlanceStateDefinition<*> = PreferencesGlanceStateDefinition

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        // Yeni eklenen widget boşsa ilk kartı hemen yükle.
        val state = getAppWidgetState(context, PreferencesGlanceStateDefinition, id)
        if (state[WidgetKeys.WORD] == null) {
            WidgetUpdater.showNext(context, id, excludeId = null, refreshUi = false)
        }
        provideContent {
            GlanceTheme { Content() }
        }
    }

    @Composable
    private fun Content() {
        val prefs = currentState<Preferences>()
        val word = prefs[WidgetKeys.WORD]
        val revealed = prefs[WidgetKeys.REVEALED] ?: false

        Column(
            modifier = GlanceModifier
                .fillMaxSize()
                .background(GlanceTheme.colors.widgetBackground)
                .cornerRadius(16.dp)
                .padding(12.dp)
        ) {
            if (word == null) {
                Text(
                    text = "Henüz kelime yok.\nUygulamayı açıp listeni içe aktar.",
                    style = TextStyle(color = GlanceTheme.colors.onSurface, fontSize = 14.sp),
                    modifier = GlanceModifier.fillMaxWidth().clickable(actionStartActivity<MainActivity>()),
                )
                return@Column
            }

            Column(
                modifier = GlanceModifier
                    .fillMaxWidth()
                    .defaultWeight()
                    .clickable(actionRunCallback<RevealAction>())
            ) {
                Text(
                    text = word,
                    style = TextStyle(
                        color = GlanceTheme.colors.primary,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold,
                    ),
                    maxLines = 1,
                )
                Spacer(GlanceModifier.height(4.dp))
                if (revealed) {
                    Text(
                        text = prefs[WidgetKeys.MEANING].orEmpty(),
                        style = TextStyle(color = GlanceTheme.colors.onSurface, fontSize = 16.sp),
                        maxLines = 2,
                    )
                    prefs[WidgetKeys.EXAMPLE]?.let {
                        Text(
                            text = it,
                            style = TextStyle(
                                color = GlanceTheme.colors.onSurfaceVariant,
                                fontSize = 12.sp,
                                fontStyle = FontStyle.Italic,
                            ),
                            maxLines = 2,
                        )
                    }
                } else {
                    Text(
                        text = "Anlamı için dokun",
                        style = TextStyle(color = GlanceTheme.colors.onSurfaceVariant, fontSize = 12.sp),
                    )
                }
            }

            if (revealed) {
                Row(modifier = GlanceModifier.fillMaxWidth()) {
                    AnswerButton("Bilmiyorum", Answer.UNKNOWN, GlanceModifier.defaultWeight())
                    Spacer(GlanceModifier.width(4.dp))
                    AnswerButton("Zor", Answer.HARD, GlanceModifier.defaultWeight())
                    Spacer(GlanceModifier.width(4.dp))
                    AnswerButton("Kolay", Answer.EASY, GlanceModifier.defaultWeight())
                }
            }
        }
    }

    @Composable
    private fun AnswerButton(label: String, answer: Answer, modifier: GlanceModifier) {
        Button(
            text = label,
            onClick = actionRunCallback<AnswerAction>(
                actionParametersOf(AnswerAction.ANSWER_KEY to answer.name)
            ),
            modifier = modifier,
            maxLines = 1,
        )
    }
}

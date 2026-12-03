package com.enes.kelimekarti.widget

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.datastore.preferences.core.Preferences
import androidx.glance.Button
import androidx.glance.ButtonDefaults
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.GlanceTheme
import androidx.glance.action.actionParametersOf
import androidx.glance.action.actionStartActivity
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.action.actionRunCallback
import androidx.glance.appwidget.cornerRadius
import androidx.glance.appwidget.provideContent
import androidx.glance.appwidget.state.getAppWidgetState
import androidx.glance.background
import androidx.glance.currentState
import androidx.glance.layout.Alignment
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
import androidx.glance.unit.ColorProvider
import com.enes.kelimekarti.ui.MainActivity

private val Indigo = Color(0xFF4F46E5)
private val Flame = Color(0xFFF97316)
private val Muted = Color(0xFF9CA3AF)

class WordWidget : GlanceAppWidget() {

    override val stateDefinition: GlanceStateDefinition<*> = PreferencesGlanceStateDefinition

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val state = getAppWidgetState(context, PreferencesGlanceStateDefinition, id)
        if (state[WidgetKeys.WORD] == null && state[WidgetKeys.EMPTY] != true) {
            WidgetUpdater.showNext(context, id, excludeId = null, refreshUi = false)
        }
        provideContent { GlanceTheme { Content() } }
    }

    @Composable
    private fun Content() {
        val p = currentState<Preferences>()
        Column(
            modifier = GlanceModifier
                .fillMaxSize()
                .background(GlanceTheme.colors.widgetBackground)
                .cornerRadius(20.dp)
                .padding(horizontal = 14.dp, vertical = 10.dp),
        ) {
            Header(p)
            Spacer(GlanceModifier.height(4.dp))
            if (p[WidgetKeys.EMPTY] == true || p[WidgetKeys.WORD] == null) EmptyState() else CardBody(p)
        }
    }

    @Composable
    private fun Header(p: Preferences) {
        val streak = p[WidgetKeys.STREAK] ?: 0
        val active = p[WidgetKeys.ACTIVE_TODAY] ?: false
        Row(modifier = GlanceModifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = "🔥 $streak",
                style = TextStyle(
                    fontWeight = FontWeight.Bold, fontSize = 13.sp,
                    color = ColorProvider(if (active) Flame else Muted),
                ),
            )
            Spacer(GlanceModifier.defaultWeight())
            Text(
                text = p[WidgetKeys.DECK] ?: "",
                style = TextStyle(fontSize = 11.sp, color = GlanceTheme.colors.onSurfaceVariant),
                maxLines = 1,
                modifier = GlanceModifier.clickable(actionStartActivity<MainActivity>()),
            )
            Spacer(GlanceModifier.width(10.dp))
            Text(
                text = "⟳",
                style = TextStyle(fontSize = 18.sp, fontWeight = FontWeight.Bold, color = GlanceTheme.colors.primary),
                modifier = GlanceModifier.clickable(actionRunCallback<SkipAction>()),
            )
        }
    }

    @Composable
    private fun CardBody(p: Preferences) {
        val revealed = p[WidgetKeys.REVEALED] ?: false
        val isNew = p[WidgetKeys.IS_NEW] ?: true
        Column(modifier = GlanceModifier.fillMaxWidth()) {
            Column(
                modifier = GlanceModifier.fillMaxWidth().defaultWeight().clickable(actionRunCallback<RevealAction>()),
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = p[WidgetKeys.WORD].orEmpty(),
                        style = TextStyle(fontSize = 24.sp, fontWeight = FontWeight.Bold, color = GlanceTheme.colors.primary),
                        maxLines = 1,
                    )
                    Spacer(GlanceModifier.width(8.dp))
                    val tag = listOfNotNull(p[WidgetKeys.LEVEL], p[WidgetKeys.POS]).joinToString(" · ")
                    if (tag.isNotEmpty()) {
                        Text(tag, style = TextStyle(fontSize = 11.sp, color = GlanceTheme.colors.onSurfaceVariant))
                    }
                }
                if (revealed) {
                    Text(
                        text = p[WidgetKeys.MEANING].orEmpty(),
                        style = TextStyle(fontSize = 16.sp, color = GlanceTheme.colors.onSurface),
                        maxLines = 2,
                    )
                    p[WidgetKeys.EXAMPLE]?.let {
                        Text(
                            text = it,
                            style = TextStyle(fontSize = 12.sp, fontStyle = FontStyle.Italic, color = GlanceTheme.colors.onSurfaceVariant),
                            maxLines = 2,
                        )
                    }
                } else {
                    Text(
                        text = if (isNew) "Anlamı için dokun" else "Tekrar: hatırla, sonra dokun",
                        style = TextStyle(fontSize = 12.sp, color = GlanceTheme.colors.onSurfaceVariant),
                    )
                }
            }
            when {
                isNew -> ButtonRow("Biliyorum", CardAction.KNOW, "Öğreneceğim", CardAction.LEARN)
                revealed -> ButtonRow("Bilemedim", CardAction.AGAIN, "Bildim", CardAction.GOOD)
            }
        }
    }

    @Composable
    private fun ButtonRow(leftLabel: String, leftAction: String, rightLabel: String, rightAction: String) {
        Row(modifier = GlanceModifier.fillMaxWidth()) {
            Button(
                text = leftLabel,
                onClick = actionRunCallback<CardAction>(actionParametersOf(CardAction.KEY to leftAction)),
                modifier = GlanceModifier.defaultWeight(),
                colors = ButtonDefaults.buttonColors(
                    backgroundColor = GlanceTheme.colors.secondaryContainer,
                    contentColor = GlanceTheme.colors.onSecondaryContainer,
                ),
                maxLines = 1,
            )
            Spacer(GlanceModifier.width(8.dp))
            Button(
                text = rightLabel,
                onClick = actionRunCallback<CardAction>(actionParametersOf(CardAction.KEY to rightAction)),
                modifier = GlanceModifier.defaultWeight(),
                colors = ButtonDefaults.buttonColors(
                    backgroundColor = ColorProvider(Indigo),
                    contentColor = ColorProvider(Color.White),
                ),
                maxLines = 1,
            )
        }
    }

    @Composable
    private fun EmptyState() {
        Text(
            text = "Bu destede gösterilecek kelime kalmadı 🎉\nUygulamadan başka bir deste seç.",
            style = TextStyle(fontSize = 14.sp, color = GlanceTheme.colors.onSurface),
            modifier = GlanceModifier.fillMaxWidth().clickable(actionStartActivity<MainActivity>()),
        )
    }
}

package com.enes.kelimekarti.widget

import android.content.Context
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetReceiver

class WordWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = WordWidget()

    override fun onEnabled(context: Context) {
        super.onEnabled(context)
        WidgetScheduler.scheduleHourly(context)
    }
}

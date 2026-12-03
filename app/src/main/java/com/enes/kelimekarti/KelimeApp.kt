package com.enes.kelimekarti

import android.app.Application
import com.enes.kelimekarti.widget.WidgetScheduler

class KelimeApp : Application() {
    override fun onCreate() {
        super.onCreate()
        // Saatlik kelime değişimi: uygulama her açıldığında KEEP ile güvenceye alınır.
        WidgetScheduler.scheduleHourly(this)
    }
}

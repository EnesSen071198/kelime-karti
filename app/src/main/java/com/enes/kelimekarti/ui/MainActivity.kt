package com.enes.kelimekarti.ui

import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.content.Context
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import com.enes.kelimekarti.core.Streak
import com.enes.kelimekarti.data.CardRepository
import com.enes.kelimekarti.data.Deck
import com.enes.kelimekarti.data.ImportReport
import com.enes.kelimekarti.data.Settings
import com.enes.kelimekarti.widget.WidgetScheduler
import com.enes.kelimekarti.widget.WordWidgetReceiver
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.time.LocalDate

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge() // targetSdk 36'da zorunlu
        super.onCreate(savedInstanceState)
        val repo = CardRepository.get(this)
        val settings = Settings(this)
        // Mağaza ekran görüntüleri için (CI emülatöründe): --es shot home|topics|study|studyback|detail --ez demo true
        val shot = intent.getStringExtra("shot")
        val demo = intent.getBooleanExtra("demo", false)
        setContent { KelimeTheme { App(repo, settings, shot, demo) } }
    }

    override fun onStop() {
        super.onStop()
        // Uygulamada yapılan cevaplar (seri, sıradaki kart) widget'a yansısın.
        WidgetScheduler.refreshNow(this)
    }
}

@Composable
private fun App(repo: CardRepository, settings: Settings, shot: String? = null, demo: Boolean = false) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    LaunchedEffect(Unit) {
        withContext(Dispatchers.IO) {
            repo.ensureSeeded()
            if (demo) repo.seedDemoProgress()
        }
    }

    val cards by remember { repo.observeAll() }.collectAsState(initial = emptyList())
    val activity by remember { repo.observeActivity() }.collectAsState(initial = emptyList())
    val today = LocalDate.now().toEpochDay()
    val streak = remember(activity, today) { Streak.compute(activity.map { it.epochDay }.toSet(), today) }
    val todayAnswers = activity.firstOrNull { it.epochDay == today }?.answers ?: 0

    var widgetDeck by remember { mutableStateOf(settings.widgetDeck) }
    var interval by remember { mutableIntStateOf(settings.intervalMinutes) }
    var goal by remember { mutableIntStateOf(settings.dailyGoal) }

    var tab by remember { mutableIntStateOf(if (shot == "topics") 2 else 0) }
    var studyDeck by remember { mutableStateOf<Deck?>(if (shot == "study" || shot == "studyback") Deck.Freq(2000) else null) }
    var detailDeck by remember { mutableStateOf<Deck?>(if (shot == "detail") Deck.Level("B2") else null) }

    val picker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) scope.launch {
            val report = withContext(Dispatchers.IO) {
                val text = context.contentResolver.openInputStream(uri)!!.bufferedReader(Charsets.UTF_8).use { it.readText() }
                repo.importText(text)
            }
            toast(context, report.toMessage())
        }
    }
    val importList = { picker.launch(arrayOf("text/*")) }

    fun setWidgetDeck(deck: Deck) {
        settings.widgetDeck = deck
        widgetDeck = deck
        WidgetScheduler.refreshNow(context)
        toast(context, "Widget artık: ${deck.label}")
    }

    BackHandler(enabled = studyDeck != null || detailDeck != null) {
        if (studyDeck != null) studyDeck = null else detailDeck = null
    }

    Scaffold(
        bottomBar = {
            if (studyDeck == null) NavigationBar {
                listOf(
                    Triple("Bugün", Icons.Filled.Home, 0),
                    Triple("Çalış", Icons.Filled.PlayArrow, 1),
                    Triple("Kategoriler", Icons.Filled.List, 2),
                    Triple("Ayarlar", Icons.Filled.Settings, 3),
                ).forEach { (label, icon, i) ->
                    NavigationBarItem(
                        selected = tab == i && detailDeck == null,
                        onClick = {
                            detailDeck = null
                            if (i == 1) studyDeck = widgetDeck else tab = i
                        },
                        icon = { Icon(icon, contentDescription = label) },
                        label = { Text(label) },
                    )
                }
            }
        },
    ) { padding ->
        Box(Modifier.fillMaxSize().padding(padding)) {
            val study = studyDeck
            val detail = detailDeck
            when {
                study != null -> StudyScreen(study, repo, initialFlipped = shot == "studyback") { studyDeck = null }
                detail != null -> DeckDetailScreen(
                    deck = detail,
                    cards = cards,
                    isWidgetDeck = detail == widgetDeck,
                    onBack = { detailDeck = null },
                    onStudy = { studyDeck = detail },
                    onSetWidget = { setWidgetDeck(detail) },
                    onReset = { c -> scope.launch { repo.reset(c.id) } },
                )
                tab == 0 -> HomeScreen(
                    cards = cards,
                    streak = streak,
                    todayAnswers = todayAnswers,
                    dailyGoal = goal,
                    widgetDeck = widgetDeck,
                    onStudy = { studyDeck = it },
                    onChangeDeck = { tab = 2 },
                    onPinWidget = { pinWidget(context) },
                )
                tab == 2 -> CategoriesScreen(cards, widgetDeck, onOpen = { detailDeck = it }, onImport = importList, initialTab = if (shot == "topics") 1 else 0)
                else -> SettingsScreen(
                    intervalMinutes = interval,
                    onInterval = { settings.intervalMinutes = it; interval = it; WidgetScheduler.reschedule(context) },
                    dailyGoal = goal,
                    onGoal = { settings.dailyGoal = it; goal = it },
                    onImport = importList,
                    onPinWidget = { pinWidget(context) },
                )
            }
        }
    }
}

private fun ImportReport.toMessage(): String = buildString {
    append("$added kelime eklendi")
    if (duplicates > 0) append(", $duplicates zaten vardı")
    if (skippedLines.isNotEmpty()) append(", ${skippedLines.size} satır okunamadı")
}

private fun pinWidget(context: Context) {
    val awm = AppWidgetManager.getInstance(context)
    if (awm.isRequestPinAppWidgetSupported) {
        awm.requestPinAppWidget(ComponentName(context, WordWidgetReceiver::class.java), null, null)
    } else {
        toast(context, "Ana ekrana uzun bas → Widget'lar → Kartiko")
    }
}

private fun toast(context: Context, msg: String) = Toast.makeText(context, msg, Toast.LENGTH_LONG).show()

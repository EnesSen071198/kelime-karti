package com.enes.kelimekarti.ui

import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.content.Context
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.enes.kelimekarti.data.CardEntity
import com.enes.kelimekarti.data.CardRepository
import com.enes.kelimekarti.data.ImportReport
import com.enes.kelimekarti.widget.WidgetScheduler
import com.enes.kelimekarti.widget.WordWidgetReceiver
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge() // targetSdk 36'da zorunlu
        super.onCreate(savedInstanceState)
        val repo = CardRepository.get(this)
        setContent {
            MaterialTheme(colorScheme = if (isSystemInDarkTheme()) darkColorScheme() else lightColorScheme()) {
                Surface(Modifier.fillMaxSize()) { HomeScreen(repo) }
            }
        }
    }
}

@Composable
private fun HomeScreen(repo: CardRepository) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val cards by remember { repo.observeAll() }.collectAsState(initial = emptyList())

    fun runImport(read: suspend () -> String) = scope.launch {
        val report = withContext(Dispatchers.IO) { repo.importText(read()) }
        WidgetScheduler.refreshNow(context)
        toast(context, report.toMessage())
    }

    val picker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) runImport {
            context.contentResolver.openInputStream(uri)!!.bufferedReader(Charsets.UTF_8).use { it.readText() }
        }
    }

    Column(Modifier.fillMaxSize().windowInsetsPadding(WindowInsets.safeDrawing).padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("Kelime Kartı", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
        Stats(cards)

        Button(onClick = { picker.launch(arrayOf("text/*")) }, modifier = Modifier.fillMaxWidth()) {
            Text("CSV / Quizlet listesi içe aktar")
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(onClick = {
                runImport { context.assets.open("eyds_ornek.tsv").bufferedReader().use { it.readText() } }
            }, modifier = Modifier.weight(1f)) { Text("Örnek e-YDS listesi") }
            OutlinedButton(onClick = { pinWidget(context) }, modifier = Modifier.weight(1f)) {
                Text("Widget ekle")
            }
        }

        HorizontalDivider()
        LazyColumn(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            items(cards, key = { it.id }) { CardRow(it) }
        }
    }
}

@Composable
private fun Stats(cards: List<CardEntity>) {
    val now = System.currentTimeMillis()
    val newCount = cards.count { it.lastReviewedAt == null }
    val due = cards.count { it.lastReviewedAt != null && it.dueAt <= now }
    val mature = cards.count { it.intervalDays >= 21 }
    Card(Modifier.fillMaxWidth()) {
        Row(Modifier.fillMaxWidth().padding(12.dp), horizontalArrangement = Arrangement.SpaceBetween) {
            Stat("Toplam", cards.size)
            Stat("Yeni", newCount)
            Stat("Tekrar", due)
            Stat("Kalıcı", mature)
        }
    }
}

@Composable
private fun Stat(label: String, value: Int) {
    Column {
        Text("$value", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
        Text(label, style = MaterialTheme.typography.labelMedium)
    }
}

private val dateFmt = SimpleDateFormat("d MMM", Locale("tr"))

@Composable
private fun CardRow(card: CardEntity) {
    Column(Modifier.fillMaxWidth()) {
        Text(card.word, fontWeight = FontWeight.SemiBold)
        val next = if (card.lastReviewedAt == null) "yeni" else "sonraki: ${dateFmt.format(Date(card.dueAt))} · EF ${"%.2f".format(card.easeFactor)}"
        Text("${card.meaning}  —  $next", style = MaterialTheme.typography.bodySmall)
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
        toast(context, "Ana ekrana uzun bas → Widget'lar → Kelime Kartı")
    }
}

private fun toast(context: Context, msg: String) = Toast.makeText(context, msg, Toast.LENGTH_LONG).show()

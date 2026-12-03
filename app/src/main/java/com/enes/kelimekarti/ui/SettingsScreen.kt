package com.enes.kelimekarti.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

@Composable
fun SettingsScreen(
    intervalMinutes: Int,
    onInterval: (Int) -> Unit,
    dailyGoal: Int,
    onGoal: (Int) -> Unit,
    onImport: () -> Unit,
    onPinWidget: () -> Unit,
) {
    Column(Modifier.verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Text("Ayarlar", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.ExtraBold)

        Section("Widget kelime değiştirme sıklığı") {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(15 to "15 dk", 30 to "30 dk", 60 to "1 saat", 120 to "2 saat").forEach { (m, l) ->
                    FilterChip(selected = intervalMinutes == m, onClick = { onInterval(m) }, label = { Text(l) })
                }
            }
            Hint("Android, arka plan işlerini en sık 15 dakikada bir çalıştırır. İstediğin an widget'taki ⟳ ile sıradaki kelimeye geçebilirsin.")
        }

        Section("Günlük hedef") {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(5, 10, 20, 30).forEach { g ->
                    FilterChip(selected = dailyGoal == g, onClick = { onGoal(g) }, label = { Text("$g") })
                }
            }
            Hint("Seri: Bir gün içinde en az 1 kelimeye (widget veya uygulamadan) cevap verirsen o gün seriye sayılır.")
        }

        Section("Kelime listesi") {
            Button(onClick = onImport, modifier = Modifier.fillMaxWidth()) { Text("CSV / Quizlet listesi içe aktar") }
            OutlinedButton(onClick = onPinWidget, modifier = Modifier.fillMaxWidth()) { Text("Widget'ı ana ekrana ekle") }
        }

        Section("Hakkında ve kaynaklar") {
            Hint(
                "Seviyeler: The CEFR-J Wordlist Version 1.5, Yukio Tono, Tokyo University of Foreign Studies (cefr-j.org). " +
                    "C1/C2: Octanove Vocabulary Profile C1/C2 v1.0, Octanove Labs, CC BY-SA 4.0. " +
                    "Sıklık sıralaması: wordfreq (Robyn Speer), CC BY-SA 4.0. " +
                    "Türkçe anlamlar ve konu etiketleri uygulama için hazırlanmıştır; hata görürsen bildir. " +
                    "Kelime verisi (words.tsv) CC BY-SA 4.0 lisanslıdır."
            )
            Hint("Uygulama internet izni kullanmaz; tüm verilerin yalnızca telefonunda kalır.")
        }
    }
}

@Composable
private fun Section(title: String, content: @Composable () -> Unit) {
    Card(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(title, fontWeight = FontWeight.Bold)
            content()
        }
    }
}

@Composable
private fun Hint(text: String) {
    Text(text, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
}

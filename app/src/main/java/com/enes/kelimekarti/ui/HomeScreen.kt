package com.enes.kelimekarti.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.enes.kelimekarti.core.StreakInfo
import com.enes.kelimekarti.data.CardEntity
import com.enes.kelimekarti.data.Deck
import java.time.LocalDate

private val dayLetters = listOf("Pt", "Sa", "Ça", "Pe", "Cu", "Ct", "Pz")

@Composable
fun HomeScreen(
    cards: List<CardEntity>,
    streak: StreakInfo,
    todayAnswers: Int,
    dailyGoal: Int,
    widgetDeck: Deck,
    onStudy: (Deck) -> Unit,
    onChangeDeck: () -> Unit,
    onPinWidget: () -> Unit,
) {
    val all = cards.stats()
    val deckCards = cards.filter { widgetDeck.matches(it) }
    val deckStats = deckCards.stats()

    Column(
        Modifier.verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Text("Kelime Kartı", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.ExtraBold)

        StreakCard(streak)

        Card(Modifier.fillMaxWidth()) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Günlük hedef", fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                    Text("$todayAnswers / $dailyGoal kelime", color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                ProgressLine((todayAnswers.toFloat() / dailyGoal).coerceIn(0f, 1f), Mint, Modifier.fillMaxWidth().height(10.dp))
                if (todayAnswers >= dailyGoal) Text("Bugünkü hedef tamam ✅", color = Mint, fontWeight = FontWeight.SemiBold)
            }
        }

        Card(Modifier.fillMaxWidth()) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Aktif deste", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(widgetDeck.label, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                    TextButton(onClick = onChangeDeck) { Text("Değiştir") }
                }
                ProgressLine(deckStats.progress, modifier = Modifier.fillMaxWidth().height(8.dp))
                Text(
                    "${deckStats.learned} / ${deckStats.total} öğrenildi · ${deckStats.due} tekrar bekliyor · ${deckStats.newCount} yeni",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Button(onClick = { onStudy(widgetDeck) }, modifier = Modifier.fillMaxWidth().height(52.dp)) {
                    Text("Kartlarla çalış", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                }
                OutlinedButton(onClick = onPinWidget, modifier = Modifier.fillMaxWidth()) { Text("Widget'ı ana ekrana ekle") }
            }
        }

        Card(Modifier.fillMaxWidth()) {
            Row(Modifier.fillMaxWidth().padding(16.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                BigNumber("${all.learned}", "Öğrenildi", Mint)
                BigNumber("${all.learning}", "Öğreniliyor", Amber)
                BigNumber("${all.due}", "Tekrar", Flame)
                BigNumber("${all.total}", "Toplam")
            }
        }
    }
}

@Composable
private fun StreakCard(streak: StreakInfo) {
    val today = LocalDate.now()
    Box(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(Brush.linearGradient(listOf(Indigo, Violet)))
            .padding(20.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("🔥", fontSize = 40.sp)
                Spacer(Modifier.size(12.dp))
                Column(Modifier.weight(1f)) {
                    Text("${streak.current} günlük seri", color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.ExtraBold)
                    Text(
                        when {
                            streak.activeToday -> "Bugün tamam. Yarın devam!"
                            streak.current > 0 -> "Seriyi korumak için bugün 1 kelime yeter"
                            else -> "Bugün bir kelime çalış, seri başlasın"
                        },
                        color = Color.White.copy(alpha = 0.85f),
                        fontSize = 13.sp,
                    )
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text("${streak.best}", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                    Text("en iyi", color = Color.White.copy(alpha = 0.8f), fontSize = 11.sp)
                }
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                streak.last7.forEachIndexed { i, active ->
                    val day = today.minusDays((6 - i).toLong())
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Box(
                            Modifier
                                .size(30.dp)
                                .clip(CircleShape)
                                .background(if (active) Flame else Color.White.copy(alpha = 0.2f)),
                            contentAlignment = Alignment.Center,
                        ) { if (active) Text("✓", color = Color.White, fontWeight = FontWeight.Bold) }
                        Spacer(Modifier.height(4.dp))
                        Text(
                            dayLetters[day.dayOfWeek.value - 1],
                            color = Color.White.copy(alpha = if (i == 6) 1f else 0.75f),
                            fontSize = 11.sp,
                            fontWeight = if (i == 6) FontWeight.Bold else FontWeight.Normal,
                        )
                    }
                }
            }
        }
    }
}

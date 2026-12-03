package com.enes.kelimekarti.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.enes.kelimekarti.data.CardEntity
import com.enes.kelimekarti.data.CardStatus
import com.enes.kelimekarti.data.Deck

@Composable
fun DeckDetailScreen(
    deck: Deck,
    cards: List<CardEntity>,
    isWidgetDeck: Boolean,
    onBack: () -> Unit,
    onStudy: () -> Unit,
    onSetWidget: () -> Unit,
    onReset: (CardEntity) -> Unit,
) {
    val deckCards = remember(cards, deck) {
        cards.filter { deck.matches(it) }.sortedWith(compareBy<CardEntity> { it.freqRank ?: Int.MAX_VALUE }.thenBy { it.word })
    }
    val st = deckCards.stats()
    var query by remember { mutableStateOf("") }
    var filter by remember { mutableIntStateOf(0) } // 0 tümü, 1 yeni, 2 öğreniliyor, 3 biliyorum
    var expanded by remember { mutableStateOf<Long?>(null) }
    val shown = deckCards.filter {
        (query.isBlank() || it.word.contains(query, true) || it.meaning.contains(query, true)) &&
            when (filter) {
                1 -> it.status == CardStatus.NEW
                2 -> it.status == CardStatus.LEARNING && !it.isLearned
                3 -> it.isLearned
                else -> true
            }
    }

    LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack) { Icon(Icons.Filled.ArrowBack, contentDescription = "Geri") }
                Text(deck.label, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            }
        }
        item {
            Card(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        BigNumber("${st.newCount}", "Yeni", MaterialTheme.colorScheme.primary)
                        BigNumber("${st.learning}", "Öğreniliyor", Amber)
                        BigNumber("${st.learned}", "Öğrenildi", Mint)
                        BigNumber("${st.due}", "Tekrar", Flame)
                    }
                    ProgressLine(st.progress, modifier = Modifier.fillMaxWidth().height(8.dp))
                    Button(onClick = onStudy, modifier = Modifier.fillMaxWidth().height(50.dp)) { Text("Bu desteyle çalış", fontWeight = FontWeight.Bold) }
                    OutlinedButton(onClick = onSetWidget, enabled = !isWidgetDeck, modifier = Modifier.fillMaxWidth()) {
                        Text(if (isWidgetDeck) "Widget bu desteyi gösteriyor ✓" else "Widget'ta bu desteyi göster")
                    }
                }
            }
        }
        item {
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                label = { Text("Kelime ara") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
            )
        }
        item {
            Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                listOf("Tümü", "Yeni", "Öğreniliyor", "Öğrenildi").forEachIndexed { i, l ->
                    FilterChip(selected = filter == i, onClick = { filter = i }, label = { Text(l) })
                }
            }
        }
        items(shown, key = { it.id }) { card ->
            Card(Modifier.fillMaxWidth().clickable { expanded = if (expanded == card.id) null else card.id }) {
                Column(Modifier.padding(horizontal = 14.dp, vertical = 10.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(card.word, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
                        card.level?.let { Pill(it, levelColor(it)) }
                        androidx.compose.foundation.layout.Spacer(Modifier.padding(3.dp))
                        StatusPill(card)
                    }
                    Text(card.meaning, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    if (expanded == card.id) {
                        card.example?.let { Text(it, style = MaterialTheme.typography.bodySmall) }
                        if (card.status != CardStatus.NEW) {
                            TextButton(onClick = { onReset(card) }) { Text("Sıfırla (yeniden öğren)") }
                        }
                    }
                }
            }
        }
    }
}

package com.enes.kelimekarti.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.enes.kelimekarti.data.CardEntity
import com.enes.kelimekarti.data.Deck
import com.enes.kelimekarti.data.Topics

@Composable
fun CategoriesScreen(cards: List<CardEntity>, widgetDeck: Deck, onOpen: (Deck) -> Unit, onImport: () -> Unit, initialTab: Int = 0) {
    var tab by rememberSaveable { mutableIntStateOf(initialTab) }
    val tabs = listOf("Sıklık", "Konu", "Seviye", "Listem")
    Column(Modifier.fillMaxSize()) {
        Text(
            "Kategoriler",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.ExtraBold,
            modifier = Modifier.padding(16.dp),
        )
        TabRow(selectedTabIndex = tab) {
            tabs.forEachIndexed { i, t -> Tab(selected = tab == i, onClick = { tab = i }, text = { Text(t) }) }
        }
        when (tab) {
            0 -> LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                items(Deck.FREQS) { n ->
                    val deck = Deck.Freq(n)
                    DeckRow("🏆", deck.label, "İngilizcede en çok kullanılan $n kelime", cards.filter { deck.matches(it) }, deck == widgetDeck) { onOpen(deck) }
                }
                item {
                    DeckRow("📚", Deck.All.label, "Uygulamadaki bütün kelimeler", cards, Deck.All == widgetDeck) { onOpen(Deck.All) }
                }
            }
            1 -> LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                contentPadding = PaddingValues(16.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                items(Topics.all) { t ->
                    val deck = Deck.Topic(t.code)
                    val st = cards.filter { deck.matches(it) }.stats()
                    if (st.total > 0) {
                        Card(Modifier.fillMaxWidth().clickable { onOpen(deck) }) {
                            Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(t.emoji, fontSize = 28.sp)
                                    Spacer(Modifier.weight(1f))
                                    if (deck == widgetDeck) Pill("Widget", MaterialTheme.colorScheme.primary)
                                }
                                Text(t.name, fontWeight = FontWeight.Bold, maxLines = 2, overflow = TextOverflow.Ellipsis, modifier = Modifier.height(40.dp))
                                ProgressLine(st.progress, modifier = Modifier.fillMaxWidth().height(6.dp))
                                Text("${st.learned}/${st.total}", style = MaterialTheme.typography.bodySmall)
                            }
                        }
                    }
                }
            }
            2 -> LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                items(Deck.LEVELS) { lv ->
                    val deck = Deck.Level(lv)
                    LevelRow(lv, cards.filter { deck.matches(it) }, deck == widgetDeck) { onOpen(deck) }
                }
                item {
                    Text(
                        "Seviyeler CEFR-J ve Octanove listelerinden alınmıştır. e-YDS için B2–C1 ağırlıklı çalış.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            else -> LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                item {
                    DeckRow("✍️", Deck.Mine.label, "Quizlet / CSV ile içe aktardıkların", cards.filter { Deck.Mine.matches(it) }, Deck.Mine == widgetDeck) { onOpen(Deck.Mine) }
                }
                item {
                    Button(onClick = onImport, modifier = Modifier.fillMaxWidth()) { Text("CSV / Quizlet listesi içe aktar") }
                }
                item {
                    Text(
                        "Biçim: her satırda kelime<TAB>anlam (Quizlet dışa aktarma) veya kelime,anlam,örnek cümle.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
    }
}

@Composable
private fun DeckRow(emoji: String, title: String, subtitle: String, cards: List<CardEntity>, isWidget: Boolean, onClick: () -> Unit) {
    val st = cards.stats()
    Card(Modifier.fillMaxWidth().clickable(onClick = onClick)) {
        Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Text(emoji, fontSize = 30.sp)
            Spacer(Modifier.size(14.dp))
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(title, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                    if (isWidget) Pill("Widget", MaterialTheme.colorScheme.primary)
                }
                Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                ProgressLine(st.progress, modifier = Modifier.fillMaxWidth().height(6.dp))
                Text("${st.learned}/${st.total} öğrenildi · ${st.due} tekrar", style = MaterialTheme.typography.bodySmall)
            }
        }
    }
}

@Composable
private fun LevelRow(level: String, cards: List<CardEntity>, isWidget: Boolean, onClick: () -> Unit) {
    val st = cards.stats()
    val c = levelColor(level)
    Card(Modifier.fillMaxWidth().clickable(onClick = onClick)) {
        Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Text(level, fontSize = 26.sp, fontWeight = FontWeight.ExtraBold, color = c)
            Spacer(Modifier.size(16.dp))
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(levelDescription(level), fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                    if (isWidget) Pill("Widget", MaterialTheme.colorScheme.primary)
                }
                ProgressLine(st.progress, c, Modifier.fillMaxWidth().height(6.dp))
                Text("${st.learned}/${st.total} öğrenildi", style = MaterialTheme.typography.bodySmall)
            }
        }
    }
}

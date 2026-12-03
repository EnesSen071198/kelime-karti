package com.enes.kelimekarti.ui

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.enes.kelimekarti.core.Answer
import com.enes.kelimekarti.core.Sm2
import com.enes.kelimekarti.data.CardEntity
import com.enes.kelimekarti.data.CardRepository
import com.enes.kelimekarti.data.CardStatus
import com.enes.kelimekarti.data.Deck
import com.enes.kelimekarti.data.Decision
import com.enes.kelimekarti.data.Topics
import kotlinx.coroutines.launch

@Composable
fun StudyScreen(deck: Deck, repo: CardRepository, initialFlipped: Boolean = false, onClose: () -> Unit) {
    val scope = rememberCoroutineScope()
    var queue by remember { mutableStateOf<List<CardEntity>?>(null) }
    var index by remember { mutableIntStateOf(0) }
    var flipped by remember { mutableStateOf(false) }
    var reload by remember { mutableIntStateOf(0) }

    LaunchedEffect(deck, reload) {
        queue = repo.studyQueue(deck, limit = 20)
        index = 0
        flipped = initialFlipped && reload == 0
    }

    fun next(action: suspend (CardEntity) -> Unit) {
        val card = queue?.getOrNull(index) ?: return
        scope.launch {
            action(card)
            flipped = false
            index++
        }
    }

    Column(Modifier.fillMaxSize().padding(16.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onClose) { Icon(Icons.Filled.ArrowBack, contentDescription = "Geri") }
            Column(Modifier.weight(1f)) {
                Text(deck.label, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
                queue?.let { if (it.isNotEmpty()) Text("${(index + 1).coerceAtMost(it.size)} / ${it.size}", style = MaterialTheme.typography.bodySmall) }
            }
        }
        queue?.let { if (it.isNotEmpty()) ProgressLine(index.toFloat() / it.size, modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp)) }

        val q = queue
        when {
            q == null -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
            index >= q.size -> Finished(
                empty = q.isEmpty(),
                onMore = { reload++ },
                onClose = onClose,
            )
            else -> {
                val card = q[index]
                Spacer(Modifier.height(8.dp))
                FlipCard(card, flipped, Modifier.weight(1f).fillMaxWidth()) { flipped = !flipped }
                Spacer(Modifier.height(16.dp))
                if (card.status == CardStatus.NEW) {
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        OutlinedButton(onClick = { next { repo.decide(it.id, Decision.KNOW) } }, modifier = Modifier.weight(1f).height(56.dp)) {
                            Text("Biliyorum", fontWeight = FontWeight.Bold)
                        }
                        Button(onClick = { next { repo.decide(it.id, Decision.LEARN) } }, modifier = Modifier.weight(1f).height(56.dp)) {
                            Text("Öğreneceğim", fontWeight = FontWeight.Bold)
                        }
                    }
                } else if (!flipped) {
                    Button(onClick = { flipped = true }, modifier = Modifier.fillMaxWidth().height(56.dp)) { Text("Cevabı göster") }
                } else {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        RateButton("Bilemedim", Answer.UNKNOWN, card, Rose, Modifier.weight(1f)) { a -> next { repo.review(it.id, a) } }
                        RateButton("Zor", Answer.HARD, card, Amber, Modifier.weight(1f)) { a -> next { repo.review(it.id, a) } }
                        RateButton("İyi", Answer.GOOD, card, Indigo, Modifier.weight(1f)) { a -> next { repo.review(it.id, a) } }
                        RateButton("Kolay", Answer.EASY, card, Mint, Modifier.weight(1f)) { a -> next { repo.review(it.id, a) } }
                    }
                }
            }
        }
    }
}

@Composable
private fun RateButton(label: String, answer: Answer, card: CardEntity, color: Color, modifier: Modifier, onClick: (Answer) -> Unit) {
    val days = Sm2.review(card.sm2, answer).intervalDays
    Button(
        onClick = { onClick(answer) },
        modifier = modifier.height(64.dp),
        colors = ButtonDefaults.buttonColors(containerColor = color),
        contentPadding = androidx.compose.foundation.layout.PaddingValues(4.dp),
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(label, fontWeight = FontWeight.Bold, fontSize = 13.sp, maxLines = 1)
            Text("${days}g", fontSize = 11.sp)
        }
    }
}

@Composable
private fun FlipCard(card: CardEntity, flipped: Boolean, modifier: Modifier, onFlip: () -> Unit) {
    val rotation by animateFloatAsState(if (flipped) 180f else 0f, tween(450), label = "flip")
    Box(
        modifier
            .graphicsLayer { rotationY = rotation; cameraDistance = 14f * density }
            .shadow(12.dp, RoundedCornerShape(28.dp))
            .clip(RoundedCornerShape(28.dp))
            .clickable(onClick = onFlip)
    ) {
        if (rotation <= 90f) {
            Box(
                Modifier.fillMaxSize().background(Brush.linearGradient(listOf(Indigo, Violet))).padding(24.dp),
            ) {
                Row(Modifier.align(Alignment.TopStart), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    card.level?.let { Pill(it, Color.White) }
                    card.pos?.let { Pill(it, Color.White) }
                }
                Text(
                    card.word,
                    color = Color.White,
                    fontSize = 40.sp,
                    fontWeight = FontWeight.ExtraBold,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.align(Alignment.Center),
                )
                Text(
                    "Çevirmek için dokun",
                    color = Color.White.copy(alpha = 0.7f),
                    fontSize = 13.sp,
                    modifier = Modifier.align(Alignment.BottomCenter),
                )
            }
        } else {
            Box(
                Modifier
                    .fillMaxSize()
                    .graphicsLayer { rotationY = 180f }
                    .background(MaterialTheme.colorScheme.surface)
                    .padding(24.dp),
            ) {
                Topics.of(card.topic)?.let {
                    Text("${it.emoji} ${it.name}", style = MaterialTheme.typography.labelLarge, modifier = Modifier.align(Alignment.TopStart))
                }
                Column(Modifier.align(Alignment.Center), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(card.word, color = MaterialTheme.colorScheme.primary, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(8.dp))
                    Text(card.meaning, fontSize = 28.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
                    card.example?.let {
                        Spacer(Modifier.height(12.dp))
                        Text(it, fontStyle = FontStyle.Italic, textAlign = TextAlign.Center, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }
    }
}

@Composable
private fun Finished(empty: Boolean, onMore: () -> Unit, onClose: () -> Unit) {
    Column(
        Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(if (empty) "🎉" else "💪", fontSize = 64.sp)
        Spacer(Modifier.height(12.dp))
        Text(
            if (empty) "Bu destede şu an çalışılacak kart yok" else "Oturum tamamlandı!",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center,
        )
        Text(
            if (empty) "Tekrarlar vakti gelince burada olacak. Başka bir deste de seçebilirsin." else "Serin güncellendi. İstersen devam et.",
            textAlign = TextAlign.Center,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(16.dp),
        )
        if (!empty) Button(onClick = onMore, modifier = Modifier.fillMaxWidth()) { Text("20 kart daha") }
        OutlinedButton(onClick = onClose, modifier = Modifier.fillMaxWidth()) { Text("Kapat") }
    }
}

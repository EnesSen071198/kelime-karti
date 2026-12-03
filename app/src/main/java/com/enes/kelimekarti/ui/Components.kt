package com.enes.kelimekarti.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.enes.kelimekarti.data.CardEntity
import com.enes.kelimekarti.data.CardStatus

data class DeckStats(val total: Int, val newCount: Int, val learning: Int, val learned: Int, val due: Int) {
    val progress: Float get() = if (total == 0) 0f else learned.toFloat() / total
}

fun List<CardEntity>.stats(now: Long = System.currentTimeMillis()) = DeckStats(
    total = size,
    newCount = count { it.status == CardStatus.NEW },
    learning = count { it.status == CardStatus.LEARNING && !it.isLearned },
    learned = count { it.isLearned },
    due = count { it.isDue(now) },
)

@Composable
fun Pill(text: String, color: Color, modifier: Modifier = Modifier) {
    Box(
        modifier
            .clip(RoundedCornerShape(50))
            .background(color.copy(alpha = 0.15f))
            .padding(horizontal = 8.dp, vertical = 2.dp)
    ) {
        Text(text, color = color, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
fun ProgressLine(progress: Float, color: Color = MaterialTheme.colorScheme.primary, modifier: Modifier = Modifier) {
    LinearProgressIndicator(
        progress = { progress },
        modifier = modifier.clip(RoundedCornerShape(50)),
        color = color,
        trackColor = color.copy(alpha = 0.15f),
    )
}

@Composable
fun StatusPill(card: CardEntity) {
    when {
        card.status == CardStatus.KNOWN -> Pill("Biliyorum", Mint)
        card.isLearned -> Pill("Öğrenildi", Mint)
        card.status == CardStatus.LEARNING -> Pill("Öğreniliyor", Amber)
        else -> Pill("Yeni", MaterialTheme.colorScheme.primary)
    }
}

@Composable
fun BigNumber(value: String, label: String, color: Color = MaterialTheme.colorScheme.onSurface) {
    Column {
        Text(value, fontSize = 24.sp, fontWeight = FontWeight.ExtraBold, color = color)
        Text(label, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

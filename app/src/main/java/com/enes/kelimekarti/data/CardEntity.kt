package com.enes.kelimekarti.data

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import com.enes.kelimekarti.core.Sm2State

object CardStatus {
    const val NEW = 0       // henüz karar verilmedi
    const val LEARNING = 1  // "Öğreneceğim" → SM-2 tekrarında
    const val KNOWN = 2     // "Biliyorum" → tekrar gösterilmez
}

@Entity(
    tableName = "cards",
    indices = [Index(value = ["word"], unique = true), Index("status"), Index("topic"), Index("level")],
)
data class CardEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val word: String,
    val meaning: String,
    val example: String? = null,
    val pos: String? = null,
    /** CEFR seviyesi: A1…C2 */
    val level: String? = null,
    /** Konu kodu, bkz. [Topics] */
    val topic: String? = null,
    /** Sıklık sırası (1 = en sık). Listede yoksa null. */
    val freqRank: Int? = null,
    /** true: uygulamayla gelen kelime, false: kullanıcının içe aktardığı */
    val builtin: Boolean = false,
    val status: Int = CardStatus.NEW,
    val repetitions: Int = 0,
    val intervalDays: Int = 0,
    val easeFactor: Double = 2.5,
    val dueAt: Long = 0,
    val lastReviewedAt: Long? = null,
    val createdAt: Long = System.currentTimeMillis(),
) {
    val sm2: Sm2State get() = Sm2State(repetitions, intervalDays, easeFactor)

    /** Öğrenilmiş sayılır: "Biliyorum" denmiş ya da tekrar aralığı 21 günü geçmiş. */
    val isLearned: Boolean get() = status == CardStatus.KNOWN || (status == CardStatus.LEARNING && intervalDays >= 21)

    fun isDue(now: Long) = status == CardStatus.LEARNING && dueAt <= now
}

/** Günlük etkinlik: seri (streak) ve günlük hedef için. */
@Entity(tableName = "activity")
data class ActivityEntity(
    @PrimaryKey val epochDay: Long,
    val answers: Int,
)

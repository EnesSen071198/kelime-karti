package com.enes.kelimekarti.data

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import com.enes.kelimekarti.core.Sm2State

@Entity(tableName = "cards", indices = [Index(value = ["word"], unique = true)])
data class CardEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val word: String,
    val meaning: String,
    val example: String? = null,
    val repetitions: Int = 0,
    val intervalDays: Int = 0,
    val easeFactor: Double = 2.5,
    /** Bir sonraki tekrar zamanı (epoch ms). Yeni kartta 0. */
    val dueAt: Long = 0,
    /** Hiç cevaplanmadıysa null → "yeni kart". */
    val lastReviewedAt: Long? = null,
    val createdAt: Long = System.currentTimeMillis(),
) {
    val sm2: Sm2State get() = Sm2State(repetitions, intervalDays, easeFactor)
}

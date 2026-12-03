package com.enes.kelimekarti.core

import kotlin.math.ceil
import kotlin.math.max

/** Bir kartın aralıklı tekrar (spaced repetition) durumu. */
data class Sm2State(
    val repetitions: Int = 0,
    val intervalDays: Int = 0,
    val easeFactor: Double = 2.5,
)

/** Cevap butonları ve SM-2 kalite (quality, 0–5) karşılıkları. */
enum class Answer(val quality: Int) {
    UNKNOWN(1), // Bilemedim
    HARD(3),    // Zor hatırladım
    GOOD(4),    // Bildim
    EASY(5),    // Çok kolay
}

/**
 * Klasik SM-2 (SuperMemo-2, P. Wozniak 1987).
 *
 * - q < 3: tekrar sayısı sıfırlanır, aralık 1 gün. Klasik SM-2'den farklı olarak (Anki'deki gibi)
 *   EF 0.20 düşürülür; yoksa sadece "Bildim/Bilemedim" ile çalışan widget'ta EF hiç değişmezdi.
 * - q >= 3: aralık 1 → 6 → önceki aralık × EF (yukarı yuvarlanır), ardından EF güncellenir.
 * - EF en az 1.3 olur.
 */
object Sm2 {
    const val MIN_EASE = 1.3
    const val LAPSE_PENALTY = 0.2
    const val DAY_MILLIS = 24L * 60 * 60 * 1000

    fun review(state: Sm2State, quality: Int): Sm2State {
        require(quality in 0..5) { "quality 0..5 olmalı: $quality" }

        if (quality < 3) {
            return Sm2State(0, 1, max(MIN_EASE, state.easeFactor - LAPSE_PENALTY))
        }

        val repetitions = state.repetitions + 1
        val interval = when (repetitions) {
            1 -> 1
            2 -> 6
            else -> ceil(state.intervalDays * state.easeFactor).toInt()
        }
        val q = 5 - quality
        val newEase = max(MIN_EASE, state.easeFactor + (0.1 - q * (0.08 + q * 0.02)))
        return Sm2State(repetitions, interval, newEase)
    }

    fun review(state: Sm2State, answer: Answer): Sm2State = review(state, answer.quality)

    /** Bir sonraki tekrar zamanı (epoch ms). */
    fun dueAt(nowMillis: Long, state: Sm2State): Long = nowMillis + state.intervalDays * DAY_MILLIS
}

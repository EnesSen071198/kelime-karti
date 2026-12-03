package com.enes.kelimekarti.core

import org.junit.Assert.assertEquals
import org.junit.Test

class Sm2Test {
    private val eps = 1e-9

    @Test fun firstThreeEasyReviews_give1_6_then_interval_times_ease() {
        var s = Sm2State()
        s = Sm2.review(s, Answer.EASY); assertEquals(1, s.intervalDays); assertEquals(2.6, s.easeFactor, eps)
        s = Sm2.review(s, Answer.EASY); assertEquals(6, s.intervalDays); assertEquals(2.7, s.easeFactor, eps)
        s = Sm2.review(s, Answer.EASY); assertEquals(17, s.intervalDays) // ceil(6 * 2.7) = 17
        assertEquals(3, s.repetitions)
    }

    @Test fun hardLowersEase() {
        val s = Sm2.review(Sm2State(), Answer.HARD)
        assertEquals(1, s.intervalDays)
        assertEquals(2.36, s.easeFactor, eps)
    }

    @Test fun unknownResetsRepetitionsAndAppliesLapsePenalty() {
        val learned = Sm2State(repetitions = 4, intervalDays = 40, easeFactor = 2.2)
        val s = Sm2.review(learned, Answer.UNKNOWN)
        assertEquals(0, s.repetitions)
        assertEquals(1, s.intervalDays)
        assertEquals(2.0, s.easeFactor, eps)
    }

    @Test fun goodKeepsEaseAndGrowsInterval() {
        var s = Sm2State()
        repeat(3) { s = Sm2.review(s, Answer.GOOD) }
        assertEquals(2.5, s.easeFactor, eps)
        assertEquals(15, s.intervalDays) // 1 → 6 → ceil(6 × 2.5)
    }

    @Test fun easeNeverDropsBelowMinimum() {
        var s = Sm2State()
        repeat(20) { s = Sm2.review(s, Answer.HARD) }
        assertEquals(Sm2.MIN_EASE, s.easeFactor, eps)
    }

    @Test(expected = IllegalArgumentException::class)
    fun invalidQualityRejected() { Sm2.review(Sm2State(), 6) }

    @Test fun dueAtAddsDays() {
        assertEquals(1000 + 6 * Sm2.DAY_MILLIS, Sm2.dueAt(1000, Sm2State(2, 6, 2.5)))
    }
}

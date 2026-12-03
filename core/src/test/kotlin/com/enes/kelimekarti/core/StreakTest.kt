package com.enes.kelimekarti.core

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class StreakTest {
    @Test fun emptyIsZero() {
        val s = Streak.compute(emptySet(), 100)
        assertEquals(0, s.current); assertEquals(0, s.best); assertFalse(s.activeToday)
    }

    @Test fun countsUpToToday() {
        val s = Streak.compute(setOf(96, 97, 98, 99, 100), 100)
        assertEquals(5, s.current); assertTrue(s.activeToday)
        assertEquals(listOf(false, false, true, true, true, true, true), s.last7)
    }

    @Test fun yesterdayKeepsStreakAlive() {
        val s = Streak.compute(setOf(97, 98, 99), 100)
        assertEquals(3, s.current); assertFalse(s.activeToday)
    }

    @Test fun gapBreaksStreakButBestRemembers() {
        val s = Streak.compute(setOf(80, 81, 82, 83, 84, 85, 86, 98), 100)
        assertEquals(0, s.current)
        assertEquals(7, s.best)
    }
}

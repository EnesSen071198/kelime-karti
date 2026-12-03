package com.enes.kelimekarti.core

/**
 * Günlük seri (streak). Gün = epochDay (1970-01-01'den beri gün sayısı, yerel saat).
 * Bir gün, o gün en az bir kelime cevaplandıysa "aktif" sayılır.
 */
data class StreakInfo(
    /** Bugün veya dün biten kesintisiz aktif gün sayısı. Bugün henüz çalışılmadıysa seri dünden devam eder. */
    val current: Int,
    val best: Int,
    val activeToday: Boolean,
    /** Son 7 gün (6 gün önce … bugün) aktif mi? */
    val last7: List<Boolean>,
)

object Streak {
    fun compute(activeDays: Set<Long>, today: Long): StreakInfo {
        val activeToday = today in activeDays
        var cursor = if (activeToday) today else today - 1
        var current = 0
        while (cursor in activeDays) { current++; cursor-- }

        var best = 0
        var run = 0
        var prev: Long? = null
        for (d in activeDays.sorted()) {
            run = if (prev != null && d == prev + 1) run + 1 else 1
            if (run > best) best = run
            prev = d
        }
        val last7 = (6 downTo 0).map { (today - it) in activeDays }
        return StreakInfo(current, maxOf(best, current), activeToday, last7)
    }
}

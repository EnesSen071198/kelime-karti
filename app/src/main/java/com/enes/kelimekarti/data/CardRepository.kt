package com.enes.kelimekarti.data

import android.content.Context
import com.enes.kelimekarti.core.Answer
import com.enes.kelimekarti.core.Sm2
import com.enes.kelimekarti.core.Streak
import com.enes.kelimekarti.core.StreakInfo
import com.enes.kelimekarti.core.WordListParser
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import java.time.LocalDate

data class ImportReport(val added: Int, val duplicates: Int, val skippedLines: List<Int>)

/** Kullanıcının bir karta verdiği karar. */
enum class Decision { KNOW, LEARN }

class CardRepository private constructor(private val context: Context, private val dao: CardDao) {

    fun observeAll() = dao.observeAll()
    fun observeActivity() = dao.observeActivity()

    /** İlk açılışta hazır kelime listesini (assets/words.tsv) veritabanına yükler. */
    suspend fun ensureSeeded() = seedLock.withLock {
        if (dao.builtinCount() > 0) return@withLock
        val cards = context.assets.open("words.tsv").bufferedReader(Charsets.UTF_8).useLines { lines ->
            lines.filter { it.isNotBlank() && !it.startsWith("#") }.map { line ->
                val f = line.split('\t')
                CardEntity(
                    word = f[0],
                    meaning = f[1],
                    pos = f.getOrNull(2)?.ifBlank { null },
                    level = f.getOrNull(3)?.ifBlank { null },
                    topic = f.getOrNull(4)?.ifBlank { null },
                    freqRank = f.getOrNull(5)?.toIntOrNull(),
                    example = f.getOrNull(6)?.ifBlank { null },
                    builtin = true,
                )
            }.toList()
        }
        dao.insertAll(cards)
    }

    suspend fun importText(text: String): ImportReport {
        val parsed = WordListParser.parse(text)
        val ids = dao.insertAll(parsed.cards.map { CardEntity(word = it.word, meaning = it.meaning, example = it.example) })
        val added = ids.count { it != -1L }
        return ImportReport(added, ids.size - added, parsed.skippedLines)
    }

    /** Widget için sıradaki kart: vakti gelen tekrar → yeni kelime → en yakın tekrar. */
    suspend fun nextCard(deck: Deck, excludeId: Long?, now: Long = System.currentTimeMillis()): CardEntity? {
        ensureSeeded()
        val ex = excludeId ?: -1L
        val t = deck.topicParam; val l = deck.levelParam; val r = deck.maxRankParam; val m = deck.mineOnlyParam
        return dao.nextDue(now, ex, t, l, r, m)
            ?: dao.nextNew(ex, t, l, r, m)
            ?: dao.soonest(ex, t, l, r, m)
            ?: excludeId?.let { dao.byId(it) }?.takeIf { it.status != CardStatus.KNOWN && deck.matches(it) }
    }

    suspend fun studyQueue(deck: Deck, limit: Int = 50): List<CardEntity> {
        ensureSeeded()
        return dao.studyQueue(System.currentTimeMillis(), limit, deck.topicParam, deck.levelParam, deck.maxRankParam, deck.mineOnlyParam)
    }

    /** Yeni kart için karar: Biliyorum → bir daha gösterme; Öğreneceğim → tekrar listesine al. */
    suspend fun decide(cardId: Long, decision: Decision, now: Long = System.currentTimeMillis()) {
        val card = dao.byId(cardId) ?: return
        val updated = when (decision) {
            Decision.KNOW -> card.copy(status = CardStatus.KNOWN, lastReviewedAt = now)
            // İlk tekrar 10 dk sonra: widget'ta kısa süre içinde tekrar karşına çıkar.
            Decision.LEARN -> card.copy(status = CardStatus.LEARNING, dueAt = now + 10 * 60_000L, lastReviewedAt = now)
        }
        dao.update(updated)
        recordActivity()
    }

    /** Öğrenilen kart için SM-2 tekrarı. */
    suspend fun review(cardId: Long, answer: Answer, now: Long = System.currentTimeMillis()) {
        val card = dao.byId(cardId) ?: return
        val s = Sm2.review(card.sm2, answer)
        dao.update(
            card.copy(
                status = CardStatus.LEARNING,
                repetitions = s.repetitions,
                intervalDays = s.intervalDays,
                easeFactor = s.easeFactor,
                dueAt = Sm2.dueAt(now, s),
                lastReviewedAt = now,
            )
        )
        recordActivity()
    }

    /** Kartı "bilinmiyor" listesine geri al (yanlışlıkla Biliyorum dendiyse). */
    suspend fun reset(cardId: Long) {
        val card = dao.byId(cardId) ?: return
        dao.update(card.copy(status = CardStatus.NEW, repetitions = 0, intervalDays = 0, easeFactor = 2.5, dueAt = 0, lastReviewedAt = null))
    }

    /** Yalnızca mağaza ekran görüntüleri için örnek ilerleme (CI'da --ez demo true). Bir kez çalışır. */
    suspend fun seedDemoProgress() {
        if (dao.activeDays().isNotEmpty()) return
        val now = System.currentTimeMillis()
        val day = 24 * 60 * 60 * 1000L
        dao.topFrequent(160).forEachIndexed { i, c ->
            val updated = when {
                i % 3 == 0 -> c.copy(status = CardStatus.KNOWN, lastReviewedAt = now)
                i % 3 == 1 && i < 100 -> c.copy(status = CardStatus.LEARNING, repetitions = 3, intervalDays = 25, dueAt = now + 20 * day, lastReviewedAt = now)
                i % 5 == 2 -> c.copy(status = CardStatus.LEARNING, repetitions = 1, intervalDays = 1, dueAt = now - 60_000, lastReviewedAt = now - day)
                else -> null
            }
            if (updated != null) dao.update(updated)
        }
        val today = LocalDate.now().toEpochDay()
        listOf(14, 9, 12, 20, 11, 15, 7).forEachIndexed { i, n -> dao.setDay(today - 6 + i, n) }
    }

    private suspend fun recordActivity() {
        val today = LocalDate.now().toEpochDay()
        dao.ensureDay(today)
        dao.incrementDay(today)
    }

    suspend fun streak(): StreakInfo = Streak.compute(dao.activeDays().toSet(), LocalDate.now().toEpochDay())

    companion object {
        private val seedLock = Mutex()
        @Volatile private var instance: CardRepository? = null
        fun get(context: Context): CardRepository = instance ?: synchronized(this) {
            instance ?: CardRepository(context.applicationContext, AppDatabase.get(context).cardDao()).also { instance = it }
        }
    }
}

package com.enes.kelimekarti.data

import android.content.Context
import com.enes.kelimekarti.core.Answer
import com.enes.kelimekarti.core.Sm2
import com.enes.kelimekarti.core.WordListParser

data class ImportReport(val added: Int, val duplicates: Int, val skippedLines: List<Int>)

class CardRepository(private val dao: CardDao) {

    fun observeAll() = dao.observeAll()

    suspend fun importText(text: String): ImportReport {
        val parsed = WordListParser.parse(text)
        val ids = dao.insertAll(parsed.cards.map { CardEntity(word = it.word, meaning = it.meaning, example = it.example) })
        val added = ids.count { it != -1L }
        return ImportReport(added, ids.size - added, parsed.skippedLines)
    }

    /** Widget'ta gösterilecek sıradaki kart: vakti gelen tekrar → yeni kart → en yakın tekrar. */
    suspend fun nextCard(excludeId: Long?, now: Long = System.currentTimeMillis()): CardEntity? {
        val ex = excludeId ?: -1L
        return dao.nextDue(now, ex) ?: dao.nextNew(ex) ?: dao.soonest(ex) ?: dao.any()
    }

    suspend fun answer(cardId: Long, answer: Answer, now: Long = System.currentTimeMillis()) {
        val card = dao.byId(cardId) ?: return
        val s = Sm2.review(card.sm2, answer)
        dao.update(
            card.copy(
                repetitions = s.repetitions,
                intervalDays = s.intervalDays,
                easeFactor = s.easeFactor,
                dueAt = Sm2.dueAt(now, s),
                lastReviewedAt = now,
            )
        )
    }

    companion object {
        fun get(context: Context) = CardRepository(AppDatabase.get(context).cardDao())
    }
}

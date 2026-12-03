package com.enes.kelimekarti.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

private const val FILTER =
    "(:topic IS NULL OR topic = :topic) AND (:level IS NULL OR level = :level) " +
        "AND (:maxRank IS NULL OR (freqRank IS NOT NULL AND freqRank <= :maxRank)) " +
        "AND (:mineOnly = 0 OR builtin = 0)"

@Dao
interface CardDao {
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAll(cards: List<CardEntity>): List<Long>

    @Update
    suspend fun update(card: CardEntity)

    @Query("SELECT * FROM cards WHERE id = :id")
    suspend fun byId(id: Long): CardEntity?

    @Query("SELECT COUNT(*) FROM cards WHERE builtin = 1")
    suspend fun builtinCount(): Int

    @Query("SELECT * FROM cards")
    fun observeAll(): Flow<List<CardEntity>>

    /** 1) Vakti gelmiş tekrar */
    @Query("SELECT * FROM cards WHERE status = 1 AND dueAt <= :now AND id != :excludeId AND $FILTER ORDER BY dueAt LIMIT 1")
    suspend fun nextDue(now: Long, excludeId: Long, topic: String?, level: String?, maxRank: Int?, mineOnly: Boolean): CardEntity?

    /** 2) Yeni kelime: sıklık sırasıyla (en sık önce) */
    @Query(
        "SELECT * FROM cards WHERE status = 0 AND id != :excludeId AND $FILTER " +
            "ORDER BY CASE WHEN freqRank IS NULL THEN 1 ELSE 0 END, freqRank, id LIMIT 1"
    )
    suspend fun nextNew(excludeId: Long, topic: String?, level: String?, maxRank: Int?, mineOnly: Boolean): CardEntity?

    /** 3) Yeni ve vakti gelen yoksa: tekrarı en yakın olan */
    @Query("SELECT * FROM cards WHERE status = 1 AND id != :excludeId AND $FILTER ORDER BY dueAt LIMIT 1")
    suspend fun soonest(excludeId: Long, topic: String?, level: String?, maxRank: Int?, mineOnly: Boolean): CardEntity?

    /** Çalışma ekranı kuyruğu: önce vakti gelen tekrarlar, sonra yeniler. */
    @Query(
        "SELECT * FROM cards WHERE ((status = 1 AND dueAt <= :now) OR status = 0) AND $FILTER " +
            "ORDER BY status DESC, dueAt, CASE WHEN freqRank IS NULL THEN 1 ELSE 0 END, freqRank, id LIMIT :limit"
    )
    suspend fun studyQueue(now: Long, limit: Int, topic: String?, level: String?, maxRank: Int?, mineOnly: Boolean): List<CardEntity>

    // --- Günlük etkinlik ---
    @Query("INSERT OR IGNORE INTO activity(epochDay, answers) VALUES(:day, 0)")
    suspend fun ensureDay(day: Long)

    @Query("UPDATE activity SET answers = answers + 1 WHERE epochDay = :day")
    suspend fun incrementDay(day: Long)

    @Query("INSERT OR REPLACE INTO activity(epochDay, answers) VALUES(:day, :answers)")
    suspend fun setDay(day: Long, answers: Int)

    @Query("SELECT * FROM cards WHERE builtin = 1 AND freqRank IS NOT NULL ORDER BY freqRank LIMIT :limit")
    suspend fun topFrequent(limit: Int): List<CardEntity>

    @Query("SELECT * FROM activity WHERE answers > 0")
    fun observeActivity(): Flow<List<ActivityEntity>>

    @Query("SELECT epochDay FROM activity WHERE answers > 0")
    suspend fun activeDays(): List<Long>
}

package com.enes.kelimekarti.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface CardDao {
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAll(cards: List<CardEntity>): List<Long>

    @Update
    suspend fun update(card: CardEntity)

    @Query("SELECT * FROM cards WHERE id = :id")
    suspend fun byId(id: Long): CardEntity?

    @Query("SELECT * FROM cards ORDER BY dueAt ASC, id ASC")
    fun observeAll(): Flow<List<CardEntity>>

    /** 1) Vakti gelmiş tekrarlar, en gecikmiş önce. */
    @Query(
        "SELECT * FROM cards WHERE lastReviewedAt IS NOT NULL AND dueAt <= :now AND id != :excludeId " +
            "ORDER BY dueAt ASC LIMIT 1"
    )
    suspend fun nextDue(now: Long, excludeId: Long): CardEntity?

    /** 2) Hiç görülmemiş yeni kartlar, içe aktarma sırasıyla. */
    @Query("SELECT * FROM cards WHERE lastReviewedAt IS NULL AND id != :excludeId ORDER BY id ASC LIMIT 1")
    suspend fun nextNew(excludeId: Long): CardEntity?

    /** 3) Hepsi öğrenildiyse: tekrarı en yakın olan. */
    @Query("SELECT * FROM cards WHERE id != :excludeId ORDER BY dueAt ASC LIMIT 1")
    suspend fun soonest(excludeId: Long): CardEntity?

    @Query("SELECT * FROM cards LIMIT 1")
    suspend fun any(): CardEntity?
}

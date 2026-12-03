package com.enes.kelimekarti.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(entities = [CardEntity::class, ActivityEntity::class], version = 2, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {
    abstract fun cardDao(): CardDao

    companion object {
        @Volatile private var instance: AppDatabase? = null

        fun get(context: Context): AppDatabase = instance ?: synchronized(this) {
            instance ?: Room.databaseBuilder(context.applicationContext, AppDatabase::class.java, "kelime.db")
                // Yayın öncesi sürüm: şema değişince eski test verisi silinir.
                // ⚠️ Play'de yayınlandıktan sonra bunun yerine Migration yazılmalı.
                .fallbackToDestructiveMigration()
                .build().also { instance = it }
        }
    }
}

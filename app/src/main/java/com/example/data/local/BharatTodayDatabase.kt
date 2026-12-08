package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        ArticleEntity::class,
        RssSourceEntity::class,
        SyncLogEntity::class,
    ],
    version = 1,
    exportSchema = false,
)
abstract class BharatTodayDatabase : RoomDatabase() {
    abstract fun newsDao(): NewsDao

    companion object {
        @Volatile
        private var INSTANCE: BharatTodayDatabase? = null

        fun getInstance(context: Context): BharatTodayDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    BharatTodayDatabase::class.java,
                    "bharat_today_news.db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}

package com.example.aksharadeepatutor.model

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase


@Database(
    entities = [ChapterEntity::class],
    version = 1
)

abstract class AppDatabase : RoomDatabase() {

    abstract fun chapterDao(): ChapterDao

    companion object {

        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {

            return INSTANCE ?: synchronized(this) {

                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "akshara_deepa_database"
                ).build()

                INSTANCE = instance

                instance
            }
        }
    }
}
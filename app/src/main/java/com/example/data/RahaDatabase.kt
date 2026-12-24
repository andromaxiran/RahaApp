package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        CheckInEntity::class,
        ExerciseLogEntity::class,
        SavedMessageEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class RahaDatabase : RoomDatabase() {
    abstract fun rahaDao(): RahaDao

    companion object {
        @Volatile
        private var INSTANCE: RahaDatabase? = null

        fun getInstance(context: Context): RahaDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    RahaDatabase::class.java,
                    "raha_local_db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}

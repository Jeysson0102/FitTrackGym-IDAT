package com.jeyssonperez.fittrackgym.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.jeyssonperez.fittrackgym.data.local.dao.EjercicioCacheDao
import com.jeyssonperez.fittrackgym.data.local.dao.EntrenamientoDao
import com.jeyssonperez.fittrackgym.data.local.entity.EjercicioCacheEntity
import com.jeyssonperez.fittrackgym.data.local.entity.EntrenamientoEntity

@Database(
    entities = [EntrenamientoEntity::class, EjercicioCacheEntity::class],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun entrenamientoDao(): EntrenamientoDao
    abstract fun ejercicioCacheDao(): EjercicioCacheDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "fittrack_gym_db"
                ).fallbackToDestructiveMigration()
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}

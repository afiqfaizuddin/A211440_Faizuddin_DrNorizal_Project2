package com.example.a211440_faizuddin_drnorizal_project2

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [UserData::class, RecycleLog::class, IssueReport::class, RecyclingCentre::class, CentreVisit::class],
    version = 3,
    exportSchema = false
)
abstract class EcoFindDatabase : RoomDatabase() {

    abstract fun ecoFindDao(): EcoFindDao

    companion object {
        @Volatile
        private var INSTANCE: EcoFindDatabase? = null

        fun getDatabase(context: Context): EcoFindDatabase =
            INSTANCE ?: synchronized(this) {
                Room.databaseBuilder(
                    context.applicationContext,
                    EcoFindDatabase::class.java,
                    "ecofind_database"
                )
                    .fallbackToDestructiveMigration(dropAllTables = true)
                    .build()
                    .also { INSTANCE = it }
            }
    }
}

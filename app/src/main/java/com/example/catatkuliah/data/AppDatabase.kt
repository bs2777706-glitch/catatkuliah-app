package com.example.catatkuliah.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.catatkuliah.data.dao.MataKuliahDao
import com.example.catatkuliah.data.dao.TugasKuliahDao
import com.example.catatkuliah.data.entity.MataKuliah
import com.example.catatkuliah.data.entity.TugasKuliah

@Database(
    entities = [MataKuliah::class, TugasKuliah::class],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun mataKuliahDao(): MataKuliahDao
    abstract fun tugasKuliahDao(): TugasKuliahDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "catat_kuliah_db"
                ).fallbackToDestructiveMigration().build()
                INSTANCE = instance
                instance
            }
        }
    }
}

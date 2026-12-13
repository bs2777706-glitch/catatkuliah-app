package com.example.catatkuliah.data.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import com.example.catatkuliah.data.entity.TugasKuliah
import com.example.catatkuliah.data.relation.TugasWithMataKuliah
import kotlinx.coroutines.flow.Flow

@Dao
interface TugasKuliahDao {
    @Transaction
    @Query("SELECT * FROM tugas_kuliah ORDER BY isSelesai ASC, id DESC")
    fun getAllTugasWithMataKuliah(): Flow<List<TugasWithMataKuliah>>

    @Query("SELECT * FROM tugas_kuliah WHERE id = :id")
    suspend fun getTugasById(id: Int): TugasKuliah?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTugas(tugas: TugasKuliah): Long

    @Update
    suspend fun updateTugas(tugas: TugasKuliah)

    @Delete
    suspend fun deleteTugas(tugas: TugasKuliah)
}

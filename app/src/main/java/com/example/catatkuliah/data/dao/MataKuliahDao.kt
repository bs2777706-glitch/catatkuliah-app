package com.example.catatkuliah.data.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.catatkuliah.data.entity.MataKuliah
import kotlinx.coroutines.flow.Flow

@Dao
interface MataKuliahDao {
    @Query("SELECT * FROM mata_kuliah ORDER BY id DESC")
    fun getAllMataKuliah(): Flow<List<MataKuliah>>

    @Query("SELECT * FROM mata_kuliah WHERE id = :id")
    suspend fun getMataKuliahById(id: Int): MataKuliah?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMataKuliah(mataKuliah: MataKuliah): Long

    @Update
    suspend fun updateMataKuliah(mataKuliah: MataKuliah)

    @Delete
    suspend fun deleteMataKuliah(mataKuliah: MataKuliah)
}

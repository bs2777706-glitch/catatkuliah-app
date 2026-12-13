package com.example.catatkuliah.repository

import com.example.catatkuliah.data.dao.MataKuliahDao
import com.example.catatkuliah.data.dao.TugasKuliahDao
import com.example.catatkuliah.data.entity.MataKuliah
import com.example.catatkuliah.data.entity.TugasKuliah
import com.example.catatkuliah.data.relation.TugasWithMataKuliah
import kotlinx.coroutines.flow.Flow

class CatatKuliahRepository(
    private val mataKuliahDao: MataKuliahDao,
    private val tugasKuliahDao: TugasKuliahDao
) {
    val allMataKuliah: Flow<List<MataKuliah>> = mataKuliahDao.getAllMataKuliah()
    val allTugasWithMataKuliah: Flow<List<TugasWithMataKuliah>> = tugasKuliahDao.getAllTugasWithMataKuliah()

    suspend fun insertMataKuliah(mataKuliah: MataKuliah) {
        mataKuliahDao.insertMataKuliah(mataKuliah)
    }

    suspend fun updateMataKuliah(mataKuliah: MataKuliah) {
        mataKuliahDao.updateMataKuliah(mataKuliah)
    }

    suspend fun deleteMataKuliah(mataKuliah: MataKuliah) {
        mataKuliahDao.deleteMataKuliah(mataKuliah)
    }

    suspend fun insertTugas(tugas: TugasKuliah) {
        tugasKuliahDao.insertTugas(tugas)
    }

    suspend fun updateTugas(tugas: TugasKuliah) {
        tugasKuliahDao.updateTugas(tugas)
    }

    suspend fun deleteTugas(tugas: TugasKuliah) {
        tugasKuliahDao.deleteTugas(tugas)
    }
}

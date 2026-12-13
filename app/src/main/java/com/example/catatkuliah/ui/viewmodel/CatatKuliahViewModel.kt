package com.example.catatkuliah.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.catatkuliah.data.entity.MataKuliah
import com.example.catatkuliah.data.entity.TugasKuliah
import com.example.catatkuliah.data.relation.TugasWithMataKuliah
import com.example.catatkuliah.repository.CatatKuliahRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class CatatKuliahViewModel(
    private val repository: CatatKuliahRepository
) : ViewModel() {

    val mataKuliahList: StateFlow<List<MataKuliah>> = repository.allMataKuliah
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val tugasList: StateFlow<List<TugasWithMataKuliah>> = repository.allTugasWithMataKuliah
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    // Mata Kuliah CRUD
    fun insertMataKuliah(nama: String, dosen: String, sks: Int) {
        viewModelScope.launch {
            val mk = MataKuliah(nama = nama, dosen = dosen, sks = sks)
            repository.insertMataKuliah(mk)
        }
    }

    fun updateMataKuliah(id: Int, nama: String, dosen: String, sks: Int) {
        viewModelScope.launch {
            val mk = MataKuliah(id = id, nama = nama, dosen = dosen, sks = sks)
            repository.updateMataKuliah(mk)
        }
    }

    fun deleteMataKuliah(mataKuliah: MataKuliah) {
        viewModelScope.launch {
            repository.deleteMataKuliah(mataKuliah)
        }
    }

    // Tugas CRUD
    fun insertTugas(mataKuliahId: Int, judul: String, deskripsi: String, deadline: String) {
        viewModelScope.launch {
            val tugas = TugasKuliah(
                mataKuliahId = mataKuliahId,
                judul = judul,
                deskripsi = deskripsi,
                deadline = deadline,
                isSelesai = false
            )
            repository.insertTugas(tugas)
        }
    }

    fun updateTugas(id: Int, mataKuliahId: Int, judul: String, deskripsi: String, deadline: String, isSelesai: Boolean) {
        viewModelScope.launch {
            val tugas = TugasKuliah(
                id = id,
                mataKuliahId = mataKuliahId,
                judul = judul,
                deskripsi = deskripsi,
                deadline = deadline,
                isSelesai = isSelesai
            )
            repository.updateTugas(tugas)
        }
    }

    fun toggleStatusTugas(tugasWithMK: TugasWithMataKuliah) {
        viewModelScope.launch {
            val updatedTugas = tugasWithMK.tugas.copy(isSelesai = !tugasWithMK.tugas.isSelesai)
            repository.updateTugas(updatedTugas)
        }
    }

    fun deleteTugas(tugas: TugasKuliah) {
        viewModelScope.launch {
            repository.deleteTugas(tugas)
        }
    }
}

class CatatKuliahViewModelFactory(
    private val repository: CatatKuliahRepository
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(CatatKuliahViewModel::class.java)) {
            return CatatKuliahViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}

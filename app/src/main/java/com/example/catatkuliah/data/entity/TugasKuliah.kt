package com.example.catatkuliah.data.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "tugas_kuliah",
    foreignKeys = [
        ForeignKey(
            entity = MataKuliah::class,
            parentColumns = ["id"],
            childColumns = ["mataKuliahId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["mataKuliahId"])]
)
data class TugasKuliah(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val mataKuliahId: Int,
    val judul: String,
    val deskripsi: String,
    val deadline: String,
    val isSelesai: Boolean = false
)

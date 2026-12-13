package com.example.catatkuliah.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "mata_kuliah")
data class MataKuliah(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val nama: String,
    val dosen: String,
    val sks: Int
)

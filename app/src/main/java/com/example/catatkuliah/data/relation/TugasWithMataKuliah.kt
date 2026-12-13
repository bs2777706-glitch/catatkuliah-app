package com.example.catatkuliah.data.relation

import androidx.room.Embedded
import androidx.room.Relation
import com.example.catatkuliah.data.entity.MataKuliah
import com.example.catatkuliah.data.entity.TugasKuliah

data class TugasWithMataKuliah(
    @Embedded val tugas: TugasKuliah,
    @Relation(
        parentColumn = "mataKuliahId",
        entityColumn = "id"
    )
    val mataKuliah: MataKuliah?
)

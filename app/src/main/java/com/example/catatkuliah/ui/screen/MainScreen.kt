package com.example.catatkuliah.ui.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Book
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.ListAlt
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import com.example.catatkuliah.data.entity.MataKuliah
import com.example.catatkuliah.data.entity.TugasKuliah
import com.example.catatkuliah.data.relation.TugasWithMataKuliah
import com.example.catatkuliah.ui.viewmodel.CatatKuliahViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen(viewModel: CatatKuliahViewModel) {
    val mataKuliahList by viewModel.mataKuliahList.collectAsState()
    val tugasList by viewModel.tugasList.collectAsState()

    var selectedTab by remember { mutableIntStateOf(0) } // 0: MataKuliah, 1: Tugas

    // Dialog state for MataKuliah
    var showMataKuliahDialog by remember { mutableStateOf(false) }
    var editingMataKuliah by remember { mutableStateOf<MataKuliah?>(null) }

    // Dialog state for Tugas
    var showTugasDialog by remember { mutableStateOf(false) }
    var editingTugasWithMK by remember { mutableStateOf<TugasWithMataKuliah?>(null) }

    // Delete confirmation dialog
    var itemToDelete by remember { mutableStateOf<Any?>(null) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = if (selectedTab == 0) "Daftar Mata Kuliah" else "Daftar Tugas Kuliah",
                        fontWeight = FontWeight.Bold
                    )
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
            )
        },
        bottomBar = {
            NavigationBar {
                NavigationBarItem(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    icon = { Icon(Icons.Default.Book, contentDescription = "Mata Kuliah") },
                    label = { Text("Mata Kuliah") }
                )
                NavigationBarItem(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    icon = { Icon(Icons.Default.ListAlt, contentDescription = "Tugas Kuliah") },
                    label = { Text("Tugas") }
                )
            }
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    if (selectedTab == 0) {
                        editingMataKuliah = null
                        showMataKuliahDialog = true
                    } else {
                        editingTugasWithMK = null
                        showTugasDialog = true
                    }
                },
                containerColor = MaterialTheme.colorScheme.primary
            ) {
                Icon(Icons.Default.Add, contentDescription = "Tambah")
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            if (selectedTab == 0) {
                MataKuliahContent(
                    mataKuliahList = mataKuliahList,
                    onEdit = {
                        editingMataKuliah = it
                        showMataKuliahDialog = true
                    },
                    onDelete = { itemToDelete = it }
                )
            } else {
                TugasKuliahContent(
                    tugasList = tugasList,
                    onToggleStatus = { viewModel.toggleStatusTugas(it) },
                    onEdit = {
                        editingTugasWithMK = it
                        showTugasDialog = true
                    },
                    onDelete = { itemToDelete = it }
                )
            }
        }
    }

    // Dialog Tambah/Edit Mata Kuliah
    if (showMataKuliahDialog) {
        MataKuliahFormDialog(
            mataKuliah = editingMataKuliah,
            onDismiss = { showMataKuliahDialog = false },
            onSave = { nama, dosen, sks ->
                if (editingMataKuliah == null) {
                    viewModel.insertMataKuliah(nama, dosen, sks)
                } else {
                    viewModel.updateMataKuliah(editingMataKuliah!!.id, nama, dosen, sks)
                }
                showMataKuliahDialog = false
            }
        )
    }

    // Dialog Tambah/Edit Tugas
    if (showTugasDialog) {
        TugasFormDialog(
            tugasWithMK = editingTugasWithMK,
            mataKuliahList = mataKuliahList,
            onDismiss = { showTugasDialog = false },
            onSave = { mkId, judul, deskripsi, deadline ->
                if (editingTugasWithMK == null) {
                    viewModel.insertTugas(mkId, judul, deskripsi, deadline)
                } else {
                    val isSelesai = editingTugasWithMK!!.tugas.isSelesai
                    viewModel.updateTugas(editingTugasWithMK!!.tugas.id, mkId, judul, deskripsi, deadline, isSelesai)
                }
                showTugasDialog = false
            }
        )
    }

    // Dialog Konfirmasi Hapus
    if (itemToDelete != null) {
        val title: String
        val message: String
        when (val item = itemToDelete) {
            is MataKuliah -> {
                title = "Hapus Mata Kuliah"
                message = "Apakah Anda yakin ingin menghapus '${item.nama}'? Semua tugas yang terkait juga akan terhapus."
            }
            is TugasWithMataKuliah -> {
                title = "Hapus Tugas"
                message = "Apakah Anda yakin ingin menghapus tugas '${item.tugas.judul}'?"
            }
            else -> {
                title = "Hapus"
                message = "Apakah Anda yakin?"
            }
        }

        AlertDialog(
            onDismissRequest = { itemToDelete = null },
            title = { Text(title) },
            text = { Text(message) },
            confirmButton = {
                TextButton(
                    onClick = {
                        when (val item = itemToDelete) {
                            is MataKuliah -> viewModel.deleteMataKuliah(item)
                            is TugasWithMataKuliah -> viewModel.deleteTugas(item.tugas)
                        }
                        itemToDelete = null
                    }
                ) {
                    Text("Hapus", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { itemToDelete = null }) {
                    Text("Batal")
                }
            }
        )
    }
}

@Composable
fun MataKuliahContent(
    mataKuliahList: List<MataKuliah>,
    onEdit: (MataKuliah) -> Unit,
    onDelete: (MataKuliah) -> Unit
) {
    if (mataKuliahList.isEmpty()) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text(
                text = "Belum ada Mata Kuliah.\nTekan tombol + untuk menambahkan.",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    } else {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(mataKuliahList, key = { it.id }) { mk ->
                MataKuliahCard(
                    mataKuliah = mk,
                    onEdit = { onEdit(mk) },
                    onDelete = { onDelete(mk) }
                )
            }
        }
    }
}

@Composable
fun MataKuliahCard(
    mataKuliah: MataKuliah,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = mataKuliah.nama,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Dosen: ${mataKuliah.dosen}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(6.dp))
                AssistChip(
                    onClick = { },
                    label = { Text("${mataKuliah.sks} SKS") }
                )
            }

            IconButton(onClick = onEdit) {
                Icon(Icons.Default.Edit, contentDescription = "Ubah Matkul", tint = MaterialTheme.colorScheme.primary)
            }
            IconButton(onClick = onDelete) {
                Icon(Icons.Default.Delete, contentDescription = "Hapus Matkul", tint = MaterialTheme.colorScheme.error)
            }
        }
    }
}

@Composable
fun TugasKuliahContent(
    tugasList: List<TugasWithMataKuliah>,
    onToggleStatus: (TugasWithMataKuliah) -> Unit,
    onEdit: (TugasWithMataKuliah) -> Unit,
    onDelete: (TugasWithMataKuliah) -> Unit
) {
    if (tugasList.isEmpty()) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text(
                text = "Belum ada Tugas Kuliah.\nTekan tombol + untuk menambahkan.",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    } else {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(tugasList, key = { it.tugas.id }) { item ->
                TugasCard(
                    tugasWithMK = item,
                    onToggleStatus = { onToggleStatus(item) },
                    onEdit = { onEdit(item) },
                    onDelete = { onDelete(item) }
                )
            }
        }
    }
}

@Composable
fun TugasCard(
    tugasWithMK: TugasWithMataKuliah,
    onToggleStatus: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    val isSelesai = tugasWithMK.tugas.isSelesai
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isSelesai)
                MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)
            else
                MaterialTheme.colorScheme.surface
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.Top
        ) {
            IconButton(
                onClick = onToggleStatus,
                modifier = Modifier.padding(top = 2.dp)
            ) {
                Icon(
                    imageVector = if (isSelesai) Icons.Default.CheckCircle else Icons.Default.RadioButtonUnchecked,
                    contentDescription = if (isSelesai) "Status: Selesai" else "Status: Belum Selesai",
                    tint = if (isSelesai) MaterialTheme.colorScheme.primary else Color.Gray
                )
            }

            Spacer(modifier = Modifier.width(8.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = tugasWithMK.tugas.judul,
                    style = MaterialTheme.typography.titleMedium.copy(
                        textDecoration = if (isSelesai) TextDecoration.LineThrough else TextDecoration.None
                    ),
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(4.dp))

                val namaMatkul = tugasWithMK.mataKuliah?.nama ?: "Tanpa Mata Kuliah"
                AssistChip(
                    onClick = { },
                    label = { Text(namaMatkul) }
                )

                if (tugasWithMK.tugas.deskripsi.isNotBlank()) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = tugasWithMK.tugas.deskripsi,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Deadline: ${tugasWithMK.tugas.deadline}",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary
                )
            }

            Column {
                IconButton(onClick = onEdit) {
                    Icon(Icons.Default.Edit, contentDescription = "Ubah Tugas", tint = MaterialTheme.colorScheme.primary)
                }
                IconButton(onClick = onDelete) {
                    Icon(Icons.Default.Delete, contentDescription = "Hapus Tugas", tint = MaterialTheme.colorScheme.error)
                }
            }
        }
    }
}

@Composable
fun MataKuliahFormDialog(
    mataKuliah: MataKuliah?,
    onDismiss: () -> Unit,
    onSave: (nama: String, dosen: String, sks: Int) -> Unit
) {
    var nama by remember { mutableStateOf(mataKuliah?.nama ?: "") }
    var dosen by remember { mutableStateOf(mataKuliah?.dosen ?: "") }
    var sksText by remember { mutableStateOf(mataKuliah?.sks?.toString() ?: "3") }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (mataKuliah == null) "Tambah Mata Kuliah" else "Edit Mata Kuliah") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = nama,
                    onValueChange = { nama = it },
                    label = { Text("Nama Mata Kuliah") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
                OutlinedTextField(
                    value = dosen,
                    onValueChange = { dosen = it },
                    label = { Text("Nama Dosen") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
                OutlinedTextField(
                    value = sksText,
                    onValueChange = { sksText = it },
                    label = { Text("SKS") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
                if (errorMsg != null) {
                    Text(
                        text = errorMsg!!,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    val sks = sksText.toIntOrNull()
                    if (nama.isBlank() || dosen.isBlank() || sks == null || sks <= 0) {
                        errorMsg = "Mohon isi semua data dengan benar!"
                    } else {
                        onSave(nama.trim(), dosen.trim(), sks)
                    }
                }
            ) {
                Text("Simpan")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Batal")
            }
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TugasFormDialog(
    tugasWithMK: TugasWithMataKuliah?,
    mataKuliahList: List<MataKuliah>,
    onDismiss: () -> Unit,
    onSave: (mkId: Int, judul: String, deskripsi: String, deadline: String) -> Unit
) {
    if (mataKuliahList.isEmpty()) {
        AlertDialog(
            onDismissRequest = onDismiss,
            title = { Text("Peringatan") },
            text = { Text("Belum ada Mata Kuliah. Silakan tambahkan Mata Kuliah terlebih dahulu.") },
            confirmButton = {
                TextButton(onClick = onDismiss) {
                    Text("OK")
                }
            }
        )
        return
    }

    var selectedMK by remember {
        mutableStateOf(
            tugasWithMK?.mataKuliah ?: mataKuliahList.firstOrNull()
        )
    }
    var judul by remember { mutableStateOf(tugasWithMK?.tugas?.judul ?: "") }
    var deskripsi by remember { mutableStateOf(tugasWithMK?.tugas?.deskripsi ?: "") }
    var deadline by remember { mutableStateOf(tugasWithMK?.tugas?.deadline ?: "") }
    var expanded by remember { mutableStateOf(false) }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (tugasWithMK == null) "Tambah Tugas Kuliah" else "Edit Tugas Kuliah") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                ExposedDropdownMenuBox(
                    expanded = expanded,
                    onExpandedChange = { expanded = !expanded }
                ) {
                    OutlinedTextField(
                        value = selectedMK?.nama ?: "Pilih Mata Kuliah",
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Mata Kuliah") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                    )
                    ExposedDropdownMenu(
                        expanded = expanded,
                        onDismissRequest = { expanded = false }
                    ) {
                        mataKuliahList.forEach { mk ->
                            DropdownMenuItem(
                                text = { Text("${mk.nama} (${mk.sks} SKS)") },
                                onClick = {
                                    selectedMK = mk
                                    expanded = false
                                }
                            )
                        }
                    }
                }

                OutlinedTextField(
                    value = judul,
                    onValueChange = { judul = it },
                    label = { Text("Judul Tugas") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                OutlinedTextField(
                    value = deskripsi,
                    onValueChange = { deskripsi = it },
                    label = { Text("Deskripsi (Opsional)") },
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = deadline,
                    onValueChange = { deadline = it },
                    label = { Text("Deadline (contoh: 25 Okt 2025)") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                if (errorMsg != null) {
                    Text(
                        text = errorMsg!!,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    if (selectedMK == null || judul.isBlank() || deadline.isBlank()) {
                        errorMsg = "Mohon isi Judul dan Deadline!"
                    } else {
                        onSave(selectedMK!!.id, judul.trim(), deskripsi.trim(), deadline.trim())
                    }
                }
            ) {
                Text("Simpan")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Batal")
            }
        }
    )
}

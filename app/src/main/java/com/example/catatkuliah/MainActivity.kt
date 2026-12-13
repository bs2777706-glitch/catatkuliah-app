package com.example.catatkuliah

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.catatkuliah.data.AppDatabase
import com.example.catatkuliah.repository.CatatKuliahRepository
import com.example.catatkuliah.ui.screen.MainScreen
import com.example.catatkuliah.ui.theme.CatatkuliahTheme
import com.example.catatkuliah.ui.viewmodel.CatatKuliahViewModel

/**
 * Activity utama aplikasi CatatKuliah yang menghubungkan Room Database,
 * Repository, ViewModel, dan antarmuka Jetpack Compose (MainScreen).
 */
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // Inisialisasi Room Database dan Repository secara aman
        val database = try {
            AppDatabase.getDatabase(applicationContext)
        } catch (e: Exception) {
            throw IllegalStateException("Gagal menginisialisasi AppDatabase", e)
        }

        val repository = CatatKuliahRepository(
            mataKuliahDao = database.mataKuliahDao(),
            tugasKuliahDao = database.tugasKuliahDao()
        )

        setContent {
            CatatkuliahTheme {
                // Factory untuk menyuntikkan CatatKuliahRepository ke CatatKuliahViewModel
                val viewModel: CatatKuliahViewModel = viewModel(
                    factory = object : ViewModelProvider.Factory {
                        @Suppress("UNCHECKED_CAST")
                        override fun <T : ViewModel> create(modelClass: Class<T>): T {
                            if (modelClass.isAssignableFrom(CatatKuliahViewModel::class.java)) {
                                return CatatKuliahViewModel(repository) as T
                            }
                            throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
                        }
                    }
                )

                // Menampilkan layar utama aplikasi
                MainScreen(viewModel = viewModel)
            }
        }
    }
}
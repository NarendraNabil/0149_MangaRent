package com.example.mangarent

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.mangarent.navigation.AppNavigation
import com.example.mangarent.network.ApiConfig
import com.example.mangarent.ui.theme._0149_MangaRentTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Inisialisasi penyimpanan token JWT sebelum UI dijalankan
        ApiConfig.init(applicationContext)
        enableEdgeToEdge()
        setContent {
            _0149_MangaRentTheme {
                AppNavigation()
            }
        }
    }
}

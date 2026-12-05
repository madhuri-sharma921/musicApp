package com.example.musicapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.SystemBarStyle
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.musicapp.data.MusicRepositoryImpl
import com.example.musicapp.presentation.MusicViewModel
import com.example.musicapp.ui.MusicApp
import com.example.musicapp.ui.theme.MusicAppTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color(0xFF10131B).toArgb()),
            navigationBarStyle = SystemBarStyle.dark(Color(0xFF10131B).toArgb())
        )
        setContent {
            MusicAppTheme(darkTheme = true, dynamicColor = false) {
                val musicViewModel: MusicViewModel = viewModel(
                    factory = MusicViewModel.Factory(MusicRepositoryImpl())
                )
                MusicApp(musicViewModel)
            }
        }
    }
}

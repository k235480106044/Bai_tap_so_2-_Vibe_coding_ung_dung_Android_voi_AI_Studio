package com.example

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.AppDatabase
import com.example.data.AssignmentRepository
import com.example.data.ThemeMode
import com.example.data.ThemePreferenceStore
import com.example.ui.AssignmentViewModel
import com.example.ui.NhacHanScreen
import com.example.ui.theme.NhacHanTheme

class MainActivity : ComponentActivity() {

    private val viewModel: AssignmentViewModel by viewModels {
        val database = AppDatabase.getInstance(applicationContext)
        val repository = AssignmentRepository(database.assignmentDao())
        val themePreferenceStore = ThemePreferenceStore(applicationContext)
        AssignmentViewModel.Factory(repository, themePreferenceStore)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val uiState by viewModel.uiState.collectAsStateWithLifecycle()
            val darkTheme = when (uiState.themeMode) {
                ThemeMode.SYSTEM -> isSystemInDarkTheme()
                ThemeMode.LIGHT -> false
                ThemeMode.DARK -> true
            }

            LaunchedEffect(darkTheme) {
                val style = if (darkTheme) {
                    SystemBarStyle.dark(Color.TRANSPARENT)
                } else {
                    SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT)
                }
                enableEdgeToEdge(statusBarStyle = style, navigationBarStyle = style)
            }

            NhacHanTheme(darkTheme = darkTheme) {
                NhacHanScreen(viewModel = viewModel)
            }
        }
    }
}

package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.ui.Modifier
import com.example.ui.screens.ReelsWorkspaceScreen
import com.example.ui.theme.MyApplicationTheme
import com.example.viewmodel.QuranReelsViewModel

class MainActivity : ComponentActivity() {
    private val viewModel: QuranReelsViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // Edge-to-edge support for full-bleed content, notch padding, and guest pills
        enableEdgeToEdge()
        
        setContent {
            MyApplicationTheme {
                ReelsWorkspaceScreen(
                    viewModel = viewModel,
                    modifier = Modifier.fillMaxSize()
                )
            }
        }
    }
}

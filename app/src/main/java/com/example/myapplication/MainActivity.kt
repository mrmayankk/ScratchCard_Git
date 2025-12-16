package com.example.myapplication

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import com.example.myapplication.ui.theme.MyApplicationTheme
import com.example.myapplication.ScratchCardScreen // Add this line
// Add this line


class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            // FIX: Use the theme imported above
            MyApplicationTheme {
                Surface(color = MaterialTheme.colorScheme.background) {
                    // Note: You might also get an error here next if
                    // ScratchCardScreen() is not defined or imported.
                    ScratchCardScreen()
                }
            }
        }
    }
}

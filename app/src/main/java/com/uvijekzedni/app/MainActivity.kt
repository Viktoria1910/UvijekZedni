package com.uvijekzedni.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.core.view.WindowCompat
import com.uvijekzedni.app.ui.navigation.AppNavigation
import com.uvijekzedni.app.ui.theme.UvijekZedniTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        WindowCompat.setDecorFitsSystemWindows(window, false)
        setContent {
            UvijekZedniTheme {
                AppNavigation()
            }
        }
    }
}

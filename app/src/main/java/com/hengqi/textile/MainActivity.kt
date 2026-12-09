package com.hengqi.textile

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.hengqi.textile.ui.TextileApp
import com.hengqi.textile.ui.theme.TextileTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            TextileTheme {
                TextileApp()
            }
        }
    }
}

package com.example.muslimcilik

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import com.example.muslimcilik.ui.theme.MuslimCilikTheme

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            MuslimCilikTheme {
                MuslimCilikApp()
            }
        }
    }
}

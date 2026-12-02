package com.example.marlonbros

import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import com.example.marlonbros.navegacion.AppNavegacion
import com.example.marlonbros.ui.theme.MarlonBrosTheme

class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MarlonBrosTheme {
                AppNavegacion()
            }
        }
    }
}

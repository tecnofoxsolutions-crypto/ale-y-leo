package com.aleyleo.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.aleyleo.app.navigation.AppNavHost
import com.aleyleo.app.repository.AuthRepository
import com.aleyleo.app.ui.theme.AleYLeoTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Prepara DataStore, donde se guarda el token de la sesión (AP-13).
        AuthRepository.inicializar(applicationContext)
        enableEdgeToEdge()
        setContent {
            AleYLeoTheme {
                AppNavHost()
            }
        }
    }
}

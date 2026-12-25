package org.example.projects.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

/** Follows the system until the person chooses. The choice lasts while the app is open. */
object Apariencia {
    private var elegido by mutableStateOf<Boolean?>(null)

    val oscuro: Boolean @Composable get() = elegido ?: isSystemInDarkTheme()

    fun elegir(oscuro: Boolean) {
        elegido = oscuro
    }
}

package org.example.projects.Screens.CommonParts

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription

private const val MAX_ESTRELLAS = 5

@Composable
fun Estrellas(puntuacion: Int, modifier: Modifier = Modifier) {
    val llenas = puntuacion.coerceIn(0, MAX_ESTRELLAS)
    Text(
        text = "★".repeat(llenas) + "☆".repeat(MAX_ESTRELLAS - llenas),
        style = MaterialTheme.typography.titleMedium,
        color = MaterialTheme.colorScheme.tertiary,
        modifier = modifier.clearAndSetSemantics { contentDescription = "$llenas de $MAX_ESTRELLAS estrellas" }
    )
}

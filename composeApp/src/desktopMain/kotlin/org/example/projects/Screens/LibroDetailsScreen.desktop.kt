package org.example.projects.Screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import io.kamel.core.Resource
import io.kamel.image.asyncPainterResource

@Composable
actual fun ImagenLibroDetails(url: String?, contentDescription: String?, modifier: Modifier) {
    // The box keeps its size while loading, so the page does not jump
    Box(modifier.background(MaterialTheme.colorScheme.outlineVariant), contentAlignment = Alignment.Center) {
        when (val imagen = asyncPainterResource(url ?: "")) {
            is Resource.Loading -> Unit
            is Resource.Success -> Image(
                painter = imagen.value,
                contentDescription = contentDescription,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            )
            is Resource.Failure -> Text("Sin portada", style = MaterialTheme.typography.labelSmall)
        }
    }
}

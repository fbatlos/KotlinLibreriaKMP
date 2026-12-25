package org.example.projects.Screens.CommonParts

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay
import org.example.projects.theme.Espacio

private const val ESPERA_NORMAL_MS = 4_000L

/** Short fade for content that has just arrived. */
@Composable
fun Modifier.aparecer(): Modifier {
    val opacidad = remember { Animatable(0f) }
    LaunchedEffect(Unit) { opacidad.animateTo(1f, tween(220)) }
    return graphicsLayer { alpha = opacidad.value }
}

/** Shape with a soft pulse that holds the place of something still loading. */
@Composable
fun Silueta(modifier: Modifier) {
    val pulso = rememberInfiniteTransition()
    val opacidad by pulso.animateFloat(0.5f, 1f, infiniteRepeatable(tween(900), RepeatMode.Reverse))
    Box(
        modifier.graphicsLayer { alpha = opacidad }
            .clip(MaterialTheme.shapes.small)
            .background(MaterialTheme.colorScheme.outlineVariant)
    )
}

@Composable
private fun Linea(ancho: Float, alto: Dp = 14.dp) = Silueta(Modifier.fillMaxWidth(ancho).height(alto))

private fun Modifier.anunciarCarga() = clearAndSetSemantics { contentDescription = "Cargando" }

/** Same measures as TarjetaLibro, so nothing moves when the books arrive. */
@Composable
fun SiluetaLibro(modifier: Modifier = Modifier) {
    Column(modifier.padding(Espacio.s).anunciarCarga(), Arrangement.spacedBy(Espacio.s)) {
        Silueta(Modifier.fillMaxWidth().aspectRatio(2f / 3f))
        Linea(0.9f)
        Linea(0.6f)
        Linea(0.4f)
    }
}

@Composable
fun SiluetaSeccion() {
    Column(verticalArrangement = Arrangement.spacedBy(Espacio.s)) {
        Silueta(Modifier.padding(horizontal = Espacio.l).width(200.dp).height(24.dp))
        LazyRow(
            contentPadding = PaddingValues(horizontal = Espacio.m),
            horizontalArrangement = Arrangement.spacedBy(Espacio.s),
            userScrollEnabled = false
        ) {
            items(8) { SiluetaLibro(Modifier.width(168.dp)) }
        }
    }
}

/** Placeholder for an order or a review. */
@Composable
fun SiluetaTarjeta() {
    Tarjeta(Modifier.anunciarCarga()) {
        Row(horizontalArrangement = Arrangement.spacedBy(Espacio.m)) {
            Silueta(Modifier.width(56.dp).aspectRatio(2f / 3f))
            Column(verticalArrangement = Arrangement.spacedBy(Espacio.s)) {
                Linea(0.5f, 20.dp)
                Linea(0.3f)
                Linea(0.8f)
            }
        }
    }
}

/** Explains a long wait: the free server sleeps and needs about two minutes to start. */
@Composable
fun AvisoServidor(cargando: Boolean, modifier: Modifier = Modifier) {
    var esperaLarga by remember { mutableStateOf(false) }
    LaunchedEffect(cargando) {
        esperaLarga = false
        if (cargando) {
            delay(ESPERA_NORMAL_MS)
            esperaLarga = true
        }
    }
    AnimatedVisibility(esperaLarga, modifier) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = MaterialTheme.shapes.medium,
            color = MaterialTheme.colorScheme.primaryContainer,
            contentColor = MaterialTheme.colorScheme.onPrimaryContainer
        ) {
            Row(
                modifier = Modifier.padding(Espacio.m),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(Espacio.m)
            ) {
                CircularProgressIndicator(
                    modifier = Modifier.size(20.dp),
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                    strokeWidth = 2.dp
                )
                Text(
                    "El servidor se está despertando. La primera vez puede tardar un par de minutos.",
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }
    }
}

@Composable
fun ErrorDeCarga(onReintentar: () -> Unit) {
    PantallaMensaje(
        titulo = "No hemos podido conectar",
        texto = "Puede ser tu conexión o el servidor. Vuelve a intentarlo en un momento.",
        boton = "Reintentar",
        onClick = onReintentar
    )
}

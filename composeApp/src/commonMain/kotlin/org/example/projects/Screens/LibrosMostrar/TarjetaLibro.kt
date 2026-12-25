package org.example.projects.Screens.LibrosMostrar

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import org.example.projects.BaseDeDatos.model.Libro
import org.example.projects.BaseDeDatos.model.TipoStock
import org.example.projects.NavController.AppRoutes
import org.example.projects.NavController.Navegator
import org.example.projects.Screens.ImagenLibroDetails
import org.example.projects.ViewModel.LibrosViewModel
import org.example.projects.theme.Espacio
import org.example.projects.theme.formatPrecio
import org.example.projects.theme.formatValoracion
import org.example.projects.theme.textoStock

//Muestra la imagen desde la url
@Composable
expect fun ImagenDesdeUrl(libro: Libro, modifier: Modifier = Modifier)

private const val PROPORCION_PORTADA = 2f / 3f

/** Cover of a book, always with the same shape so that lists stay aligned. */
@Composable
fun PortadaLibro(libro: Libro, modifier: Modifier = Modifier) {
    ImagenLibroDetails(
        url = libro.imagen,
        contentDescription = "Portada de ${libro.titulo.orEmpty()}",
        modifier = modifier.aspectRatio(PROPORCION_PORTADA).clip(MaterialTheme.shapes.small)
    )
}

/** Book card used in every list. Without [onFavorito] the heart is not shown. */
@Composable
fun TarjetaLibro(
    libro: Libro,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    esFavorito: Boolean = false,
    onFavorito: ((Boolean) -> Unit)? = null
) {
    Column(
        modifier = modifier.clip(MaterialTheme.shapes.medium).clickable(onClick = onClick).padding(Espacio.s),
        verticalArrangement = Arrangement.spacedBy(Espacio.xs)
    ) {
        Box {
            PortadaLibro(libro, Modifier.fillMaxWidth())
            if (onFavorito != null) {
                BotonFavorito(esFavorito, onFavorito, Modifier.align(Alignment.TopEnd).padding(Espacio.s))
            }
        }
        Text(
            text = libro.titulo ?: "Sin título",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
            minLines = 2,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(top = Espacio.xs)
        )
        Text(
            text = libro.autores.joinToString(", "),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(
                text = formatPrecio(libro.precio, libro.moneda),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            formatValoracion(libro.valoracionMedia)?.let {
                Text(it, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.tertiary)
            }
        }
        EstadoStock(libro)
    }
}

@Composable
fun EstadoStock(libro: Libro, modifier: Modifier = Modifier) {
    Text(
        text = textoStock(libro.stock),
        style = MaterialTheme.typography.labelMedium,
        color = when (libro.stock.tipo) {
            TipoStock.DISPONIBLE -> MaterialTheme.colorScheme.primary
            TipoStock.AGOTADO -> MaterialTheme.colorScheme.error
            TipoStock.PREVENTA -> MaterialTheme.colorScheme.tertiary
        },
        modifier = modifier
    )
}

@Composable
fun BotonFavorito(esFavorito: Boolean, onCambio: (Boolean) -> Unit, modifier: Modifier = Modifier) {
    val colores = MaterialTheme.colorScheme
    val color by animateColorAsState(if (esFavorito) colores.tertiary else colores.onSurfaceVariant)
    val escala by animateFloatAsState(if (esFavorito) 1.15f else 1f, spring(Spring.DampingRatioMediumBouncy))
    Surface(modifier = modifier.size(40.dp), shape = CircleShape, color = MaterialTheme.colorScheme.surface) {
        IconButton(onClick = { onCambio(!esFavorito) }, modifier = Modifier.fillMaxSize()) {
            Icon(
                imageVector = if (esFavorito) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                contentDescription = if (esFavorito) "Quitar de favoritos" else "Añadir a favoritos",
                tint = color,
                modifier = Modifier.scale(escala)
            )
        }
    }
}

fun abrirLibro(libro: Libro, librosViewModel: LibrosViewModel, navController: Navegator) {
    librosViewModel.putLibroSelected(libro)
    navController.navigateTo(AppRoutes.LibroDetalles)
}

fun cambiarFavorito(add: Boolean, viewModel: LibrosViewModel, idLibro: String) {
    if (add) viewModel.addLibroFavorito(idLibro) else viewModel.removeLibroFavorito(idLibro)
    viewModel.updateFavoritos(add, idLibro)
}

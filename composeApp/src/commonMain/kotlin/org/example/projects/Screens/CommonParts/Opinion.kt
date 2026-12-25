package org.example.projects.Screens.CommonParts

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.unit.dp
import org.example.projects.BaseDeDatos.model.Valoracion
import org.example.projects.Screens.LARGO_COMENTARIO
import org.example.projects.Screens.NOTAS
import org.example.projects.Screens.ResumenOpiniones
import org.example.projects.Utils.Utils
import org.example.projects.theme.Espacio
import org.example.projects.theme.formatValoracion

private fun esValida(nota: Int, comentario: String) = nota in NOTAS && comentario.trim().length in LARGO_COMENTARIO

fun textoTotal(total: Int) = if (total == 1) "1 opinión" else "$total opiniones"

fun fechaOpinion(opinion: Valoracion) =
    Utils.formatearFecha(opinion.fecha) + if (opinion.editada) " · Editada" else ""

@Composable
private fun CamposOpinion(nota: Int, onNota: (Int) -> Unit, comentario: String, onComentario: (String) -> Unit) {
    Row {
        for (i in NOTAS.reversed()) {
            IconButton(onClick = { onNota(i) }) {
                Icon(
                    imageVector = Icons.Default.Star,
                    contentDescription = "Dar $i de 5 estrellas",
                    tint = if (i <= nota) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.outline,
                    modifier = Modifier.size(32.dp)
                )
            }
        }
    }
    OutlinedTextField(
        value = comentario,
        onValueChange = { if (it.length <= LARGO_COMENTARIO.last) onComentario(it) },
        label = { Text("Tu opinión") },
        supportingText = { Text("${comentario.length} de ${LARGO_COMENTARIO.last}") },
        shape = MaterialTheme.shapes.medium,
        modifier = Modifier.fillMaxWidth().height(144.dp)
    )
}

@Composable
fun FormularioOpinion(cargando: Boolean, onEnviar: (Int, String) -> Unit) {
    var nota by remember { mutableStateOf(0) }
    var comentario by remember { mutableStateOf("") }

    Tarjeta {
        Text("¿Qué te ha parecido?", style = MaterialTheme.typography.titleMedium)
        CamposOpinion(nota, { nota = it }, comentario, { comentario = it })
        BotonPrincipal(
            texto = "Publicar opinión",
            onClick = { onEnviar(nota, comentario.trim()) },
            enabled = esValida(nota, comentario),
            cargando = cargando
        )
    }
}

@Composable
fun EditarOpinion(opinion: Valoracion, cargando: Boolean, onCerrar: () -> Unit, onGuardar: (Int, String) -> Unit) {
    var nota by remember(opinion._id) { mutableStateOf(opinion.valoracion) }
    var comentario by remember(opinion._id) { mutableStateOf(opinion.comentario) }
    val haCambiado = nota != opinion.valoracion || comentario.trim() != opinion.comentario

    AlertDialog(
        onDismissRequest = onCerrar,
        containerColor = MaterialTheme.colorScheme.surface,
        title = { Text("Editar tu opinión") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(Espacio.s)) {
                CamposOpinion(nota, { nota = it }, comentario, { comentario = it })
            }
        },
        confirmButton = {
            TextButton(
                onClick = { onGuardar(nota, comentario.trim()) },
                enabled = !cargando && haCambiado && esValida(nota, comentario)
            ) { Text(if (cargando) "Guardando…" else "Guardar") }
        },
        dismissButton = { TextButton(onClick = onCerrar) { Text("Cancelar") } }
    )
}

@Composable
fun EliminarOpinion(onCerrar: () -> Unit, onEliminar: () -> Unit) {
    AlertDialog(
        onDismissRequest = onCerrar,
        containerColor = MaterialTheme.colorScheme.surface,
        title = { Text("¿Eliminar esta reseña?") },
        text = { Text("No podrás recuperarla.") },
        confirmButton = {
            TextButton(onClick = onEliminar) { Text("Eliminar", color = MaterialTheme.colorScheme.error) }
        },
        dismissButton = { TextButton(onClick = onCerrar) { Text("Cancelar") } }
    )
}

/** Average, number of reviews and how many gave each score. */
@Composable
fun ResumenEstrellas(resumen: ResumenOpiniones) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(Espacio.l)
    ) {
        Column {
            Text(
                text = formatValoracion(resumen.media).orEmpty(),
                style = MaterialTheme.typography.headlineLarge,
                color = MaterialTheme.colorScheme.tertiary
            )
            Text(
                text = textoTotal(resumen.total),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Column(Modifier.weight(1f, fill = false).widthIn(max = 320.dp), verticalArrangement = Arrangement.spacedBy(Espacio.xs)) {
            resumen.porEstrellas.forEach { (nota, cantidad) -> BarraEstrellas(nota, cantidad, resumen.total) }
        }
    }
}

@Composable
private fun BarraEstrellas(nota: Int, cantidad: Int, total: Int) {
    val gris = MaterialTheme.colorScheme.onSurfaceVariant
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(Espacio.s),
        modifier = Modifier.clearAndSetSemantics { contentDescription = "$nota estrellas: ${textoTotal(cantidad)}" }
    ) {
        Text("$nota ★", Modifier.width(32.dp), style = MaterialTheme.typography.bodySmall, color = gris)
        Box(
            Modifier.weight(1f).height(8.dp).clip(CircleShape).background(MaterialTheme.colorScheme.surfaceVariant)
        ) {
            Box(
                Modifier.fillMaxHeight().fillMaxWidth(cantidad.toFloat() / total)
                    .background(MaterialTheme.colorScheme.tertiary)
            )
        }
        Text("$cantidad", Modifier.width(24.dp), style = MaterialTheme.typography.bodySmall, color = gris)
    }
}

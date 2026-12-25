package org.example.projects.Screens.DireccionFormulario

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import org.example.projects.BaseDeDatos.model.Direccion
import org.example.projects.Screens.CommonParts.BotonPrincipal
import org.example.projects.ViewModel.AuthViewModel
import org.example.projects.theme.Espacio

private const val MAX_DIRECCIONES = 3

fun Direccion.enUnaLinea() = "$calle $num, $municipio, $provincia"

/** List of addresses and, from it, the form to add a new one. */
@Composable
fun DialogosDireccion(authViewModel: AuthViewModel, onCerrar: () -> Unit) {
    var anadiendo by remember { mutableStateOf(false) }
    if (anadiendo) {
        DialogoNuevaDireccion(
            onGuardar = {
                authViewModel.addDireccion(it)
                anadiendo = false
            },
            onCancelar = { anadiendo = false }
        )
    } else {
        DialogoDirecciones(authViewModel, onCerrar, onNueva = { anadiendo = true })
    }
}

@Composable
private fun DialogoNuevaDireccion(onGuardar: (Direccion) -> Unit, onCancelar: () -> Unit) {
    var calle by remember { mutableStateOf("") }
    var num by remember { mutableStateOf("") }
    var municipio by remember { mutableStateOf("") }
    var provincia by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onCancelar,
        containerColor = MaterialTheme.colorScheme.surface,
        title = { Text("Nueva dirección") },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState()), Arrangement.spacedBy(Espacio.s)) {
                Campo("Calle", calle) { calle = it }
                Campo("Número", num, KeyboardType.Number) { if (it.length <= 3 && it.all(Char::isDigit)) num = it }
                Campo("Municipio", municipio) { municipio = it }
                Campo("Provincia", provincia) { provincia = it }
            }
        },
        confirmButton = {
            BotonPrincipal(
                texto = "Guardar",
                onClick = { onGuardar(Direccion(calle, num, municipio, provincia)) },
                enabled = listOf(calle, num, municipio, provincia).all { it.isNotBlank() }
            )
        },
        dismissButton = { TextButton(onClick = onCancelar) { Text("Cancelar") } }
    )
}

@Composable
private fun Campo(
    etiqueta: String,
    valor: String,
    teclado: KeyboardType = KeyboardType.Text,
    onCambio: (String) -> Unit
) {
    OutlinedTextField(
        value = valor,
        onValueChange = onCambio,
        label = { Text(etiqueta) },
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = teclado),
        shape = MaterialTheme.shapes.medium,
        modifier = Modifier.fillMaxWidth()
    )
}

@Composable
private fun DialogoDirecciones(authViewModel: AuthViewModel, onCerrar: () -> Unit, onNueva: () -> Unit) {
    val direcciones by authViewModel.direcciones.collectAsState()
    val seleccionada by authViewModel.direccionSeleccionada.collectAsState()

    AlertDialog(
        onDismissRequest = onCerrar,
        containerColor = MaterialTheme.colorScheme.surface,
        title = { Text("Direcciones de envío") },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState()), Arrangement.spacedBy(Espacio.s)) {
                if (direcciones.isEmpty()) Text("Añade una dirección para recibir tus pedidos.")
                direcciones.forEach { direccion ->
                    FilaDireccion(
                        direccion = direccion,
                        seleccionada = direccion == seleccionada,
                        onSeleccionar = { authViewModel.seleccionarDireccion(direccion) },
                        onEliminar = { authViewModel.deleteDireccion(direccion) }
                    )
                }
                if (direcciones.size < MAX_DIRECCIONES) {
                    OutlinedButton(onNueva, Modifier.fillMaxWidth(), shape = MaterialTheme.shapes.medium) {
                        Text("Añadir dirección")
                    }
                } else {
                    Text("Puedes guardar hasta $MAX_DIRECCIONES direcciones.", style = MaterialTheme.typography.bodySmall)
                }
            }
        },
        confirmButton = { TextButton(onClick = onCerrar) { Text("Listo") } }
    )
}

@Composable
private fun FilaDireccion(
    direccion: Direccion,
    seleccionada: Boolean,
    onSeleccionar: () -> Unit,
    onEliminar: () -> Unit
) {
    val colores = MaterialTheme.colorScheme
    Surface(
        onClick = onSeleccionar,
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.medium,
        color = if (seleccionada) colores.primaryContainer else colores.surfaceVariant,
        contentColor = if (seleccionada) colores.onPrimaryContainer else colores.onSurface
    ) {
        Row(Modifier.padding(Espacio.s), verticalAlignment = Alignment.CenterVertically) {
            RadioButton(selected = seleccionada, onClick = onSeleccionar)
            Column(Modifier.weight(1f)) {
                Text("${direccion.calle} ${direccion.num}", fontWeight = FontWeight.SemiBold)
                Text("${direccion.municipio}, ${direccion.provincia}", style = MaterialTheme.typography.bodyMedium)
            }
            IconButton(onClick = onEliminar) { Icon(Icons.Default.Delete, contentDescription = "Eliminar dirección") }
        }
    }
}

package com.example.actapp.componentes_login

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable

//Dialog de error genérico
@Composable
fun ErrorDialog(textError: String, onDismiss: (Boolean) -> Unit) {
    AlertDialog(
        onDismissRequest = { onDismiss(false) },
        containerColor = MaterialTheme.colorScheme.surface,
        title = { Text("Aviso") },
        text = { Text(textError, style = MaterialTheme.typography.bodyLarge) },
        confirmButton = { TextButton(onClick = { onDismiss(false) }) { Text("Aceptar") } }
    )
}

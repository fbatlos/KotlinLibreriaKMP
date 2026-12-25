package org.example.projects.Screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import org.example.projects.NavController.AppRoutes
import org.example.projects.NavController.Navegator
import org.example.projects.Screens.CommonParts.BotonPrincipal
import org.example.projects.Screens.CommonParts.ListaConTitulo
import org.example.projects.Screens.CommonParts.PantallaConMenu
import org.example.projects.Screens.CommonParts.Tarjeta
import org.example.projects.ViewModel.*
import org.example.projects.theme.Espacio

private val preguntas = listOf(
    "¿Dónde veo mis compras?" to "En Mis pedidos, con la fecha, los libros y el total pagado.",
    "¿Cómo cambio mi dirección o mi avatar?" to "En Mi perfil. Puedes guardar hasta tres direcciones.",
    "¿Cómo opino sobre un libro?" to "Abre su ficha con la sesión iniciada y baja hasta Opiniones."
)

@Composable
fun AyudaScreen(
    navController: Navegator,
    uiViewModel: UiStateViewModel,
    authViewModel: AuthViewModel,
    librosViewModel: LibrosViewModel,
    carritoViewModel: CarritoViewModel,
    sharedViewModel: SharedViewModel,
    ticketViewModel: TicketViewModel
) {
    val titulo by ticketViewModel.tituloTicket.collectAsState()
    val cuerpo by ticketViewModel.cuerpo.collectAsState()
    val puedeEscribir by ticketViewModel.showTicket.collectAsState()
    val token by sharedViewModel.token.collectAsState()

    PantallaConMenu(navController, authViewModel, carritoViewModel, uiViewModel, sharedViewModel) {
        ListaConTitulo("Ayuda") {
            item {
                Tarjeta {
                    preguntas.forEach { (pregunta, respuesta) ->
                        Column(verticalArrangement = Arrangement.spacedBy(Espacio.xs)) {
                            Text(pregunta, style = MaterialTheme.typography.titleMedium)
                            Text(respuesta, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }
            item {
                Tarjeta {
                    Text("Escríbenos", style = MaterialTheme.typography.titleLarge)
                    when {
                        !puedeEscribir -> Text("Hemos recibido tu consulta. Te responderemos por correo.")
                        token.isNullOrEmpty() -> {
                            Text("Inicia sesión para enviarnos una consulta.")
                            BotonPrincipal("Iniciar sesión", { navController.navigateTo(AppRoutes.Login) })
                        }
                        else -> {
                            OutlinedTextField(
                                value = titulo,
                                onValueChange = { ticketViewModel.onChangeTickt(it, cuerpo) },
                                label = { Text("Asunto") },
                                singleLine = true,
                                shape = MaterialTheme.shapes.medium,
                                modifier = Modifier.fillMaxWidth()
                            )
                            OutlinedTextField(
                                value = cuerpo,
                                onValueChange = { ticketViewModel.onChangeTickt(titulo, it) },
                                label = { Text("¿Qué ha pasado?") },
                                shape = MaterialTheme.shapes.medium,
                                modifier = Modifier.fillMaxWidth().height(150.dp)
                            )
                            BotonPrincipal(
                                texto = "Enviar consulta",
                                onClick = { ticketViewModel.addTicketDuda() },
                                enabled = titulo.isNotBlank() && cuerpo.isNotBlank()
                            )
                        }
                    }
                }
            }
            item {
                Tarjeta {
                    Text("Contacto", style = MaterialTheme.typography.titleLarge)
                    Text("Lunes a viernes, de 9:00 a 18:00")
                    Text("soporte@leafread.com\n+34 646 321 177")
                }
            }
        }
    }
}

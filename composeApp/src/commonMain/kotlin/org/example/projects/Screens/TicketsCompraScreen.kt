package org.example.projects.Screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import org.example.projects.BaseDeDatos.model.Compra
import org.example.projects.BaseDeDatos.model.Libro
import org.example.projects.NavController.AppRoutes
import org.example.projects.NavController.Navegator
import org.example.projects.Screens.CommonParts.AvisoServidor
import org.example.projects.Screens.CommonParts.ErrorDeCarga
import org.example.projects.Screens.CommonParts.ListaConTitulo
import org.example.projects.Screens.CommonParts.PantallaConMenu
import org.example.projects.Screens.CommonParts.PantallaMensaje
import org.example.projects.Screens.CommonParts.SiluetaTarjeta
import org.example.projects.Screens.CommonParts.Tarjeta
import org.example.projects.Screens.DireccionFormulario.enUnaLinea
import org.example.projects.Screens.LibrosMostrar.PortadaLibro
import org.example.projects.Utils.Utils
import org.example.projects.ViewModel.*
import org.example.projects.ViewModel.EstadoCarga
import org.example.projects.theme.Espacio
import org.example.projects.theme.formatPrecio

//Pantalla para mostrar todos los tickets del usuario
@Composable
fun TicketCompraScreen(
    navController: Navegator,
    carritoViewModel: CarritoViewModel,
    authViewModel: AuthViewModel,
    uiViewModel: UiStateViewModel,
    sharedViewModel: SharedViewModel,
    librosViewModel: LibrosViewModel
) {
    val pedidos by carritoViewModel.tickets.collectAsState()
    val carga by carritoViewModel.cargaPedidos.estado.collectAsState()
    val libros by librosViewModel.libros.collectAsState()

    LaunchedEffect(Unit) { carritoViewModel.getTicketsCompra() }

    PantallaConMenu(navController, authViewModel, carritoViewModel, uiViewModel, sharedViewModel) {
        val lista = pedidos
        when {
            lista == null && carga == EstadoCarga.ERROR -> ErrorDeCarga(onReintentar = { carritoViewModel.getTicketsCompra() })
            lista == null -> ListaConTitulo("Mis pedidos") {
                item { AvisoServidor(cargando = true) }
                items(3) { SiluetaTarjeta() }
            }
            lista.isEmpty() -> PantallaMensaje(
                titulo = "Todavía no tienes pedidos",
                texto = "Cuando compres un libro, lo verás aquí.",
                boton = "Ver el catálogo",
                onClick = { navController.navigateTo(AppRoutes.LibroLista) }
            )
            else -> ListaConTitulo("Mis pedidos") {
                items(lista) { TarjetaPedido(it, libros) }
            }
        }
    }
}

@Composable
private fun TarjetaPedido(pedido: Compra, libros: List<Libro>) {
    val gris = MaterialTheme.colorScheme.onSurfaceVariant
    Tarjeta {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Column {
                Text(Utils.formatearFecha(pedido.fechaCompra), style = MaterialTheme.typography.titleMedium)
                Text("Pagado", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(formatPrecio(totalPagado(pedido)), style = MaterialTheme.typography.titleLarge)
                Text("Envío incluido", style = MaterialTheme.typography.bodySmall, color = gris)
            }
        }
        pedido.items.forEach { (libro, cantidad) ->
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(Espacio.m)
            ) {
                libros.find { it._id == libro._id }?.let { PortadaLibro(it, Modifier.width(44.dp)) }
                Text(libro.titulo.orEmpty(), Modifier.weight(1f), fontWeight = FontWeight.SemiBold)
                Text(if (cantidad == 1) "1 unidad" else "$cantidad unidades", color = gris)
            }
        }
        Text("Dirección de envío: ${pedido.direccion.enUnaLinea()}", style = MaterialTheme.typography.bodySmall, color = gris)
    }
}

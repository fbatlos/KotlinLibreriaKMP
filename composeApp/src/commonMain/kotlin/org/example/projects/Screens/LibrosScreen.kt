package org.example.projects.Screens

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.actapp.componentes_login.ErrorDialog
import kotlinx.coroutines.launch
import org.example.projects.BaseDeDatos.model.TipoStock
import org.example.projects.NavController.Navegator
import org.example.projects.Screens.CommonParts.AvisoServidor
import org.example.projects.Screens.CommonParts.ErrorDeCarga
import org.example.projects.Screens.CommonParts.HeaderConHamburguesa
import org.example.projects.Screens.CommonParts.LayoutPrincipal
import org.example.projects.Screens.CommonParts.MenuBurger
import org.example.projects.Screens.CommonParts.PantallaMensaje
import org.example.projects.Screens.CommonParts.SiluetaLibro
import org.example.projects.Screens.CommonParts.aparecer
import org.example.projects.Screens.LibrosMostrar.FiltroCatalogo
import org.example.projects.Screens.LibrosMostrar.TarjetaLibro
import org.example.projects.Screens.LibrosMostrar.abrirLibro
import org.example.projects.Screens.LibrosMostrar.cambiarFavorito
import org.example.projects.ViewModel.*
import org.example.projects.ViewModel.EstadoCarga
import org.example.projects.theme.Espacio

//Pantalla de todos los libros con filtros
@Composable
fun LibrosScreen(
    navController: Navegator,
    uiStateViewModel: UiStateViewModel,
    authViewModel: AuthViewModel,
    librosViewModel: LibrosViewModel,
    carritoViewModel: CarritoViewModel,
    sharedViewModel: SharedViewModel
) {
    val textError by uiStateViewModel.textError.collectAsState()
    val showDialog by uiStateViewModel.showDialog.collectAsState()
    val libros by librosViewModel.libros.collectAsState()
    val carga by librosViewModel.cargaLibros.estado.collectAsState()
    val favoritos by librosViewModel.librosFavoritos.collectAsState()
    val query by librosViewModel.query.collectAsState()
    val token by sharedViewModel.token.collectAsState()

    var filtro by remember { mutableStateOf(FiltroCatalogo()) }
    val categorias = remember(libros) { libros.flatMap { it.categorias }.distinct().sorted() }
    val visibles = remember(libros, filtro, query) { filtro.copy(texto = query.trim()).aplicar(libros) }

    LaunchedEffect(Unit) {
        librosViewModel.filtrarLibros("")
        if (libros.isEmpty()) librosViewModel.fetchLibros()
        if (favoritos.isEmpty()) librosViewModel.loadFavoritos()
    }

    LayoutPrincipal(
        headerContent = { drawerState, scope ->
            HeaderConHamburguesa(
                onMenuClick = { scope.launch { drawerState.open() } },
                onSearch = { librosViewModel.filtrarLibros(it) },
                navController = navController,
                authViewModel = authViewModel,
                carritoViewModel = carritoViewModel
            )
        },
        drawerContent = { drawerState ->
            MenuBurger(drawerState, navController, uiStateViewModel, authViewModel, sharedViewModel)
        }
    ) { paddingValues ->
        Box(Modifier.fillMaxSize().padding(paddingValues).testTag("libroListaScreen")) {
            if (libros.isEmpty() && carga == EstadoCarga.CARGANDO) {
                CatalogoCargando()
            } else if (libros.isEmpty() && carga == EstadoCarga.ERROR) {
                ErrorDeCarga(onReintentar = { librosViewModel.fetchLibros() })
            } else if (libros.isEmpty()) {
                PantallaMensaje("El catálogo está vacío", "Todavía no hay libros a la venta. Vuelve pronto.")
            } else {
                LazyVerticalGrid(
                    modifier = Modifier.aparecer(),
                    columns = GridCells.Adaptive(minSize = 156.dp),
                    contentPadding = PaddingValues(Espacio.m),
                    horizontalArrangement = Arrangement.spacedBy(Espacio.s),
                    verticalArrangement = Arrangement.spacedBy(Espacio.m)
                ) {
                    item(span = { GridItemSpan(maxLineSpan) }) {
                        FiltrosCatalogo(filtro, categorias, visibles.size) { filtro = it }
                    }
                    if (visibles.isEmpty()) {
                        item(span = { GridItemSpan(maxLineSpan) }) {
                            PantallaMensaje("Sin resultados", "Prueba con otro título, autor o categoría.")
                        }
                    }
                    items(visibles, key = { it._id ?: it.hashCode() }) { libro ->
                        val id = libro._id
                        TarjetaLibro(
                            libro = libro,
                            modifier = Modifier.animateItem(),
                            onClick = { abrirLibro(libro, librosViewModel, navController) },
                            esFavorito = id in favoritos,
                            onFavorito = if (token == null || id == null) null
                            else { add -> cambiarFavorito(add, librosViewModel, id) }
                        )
                    }
                }
            }
            if (showDialog) {
                ErrorDialog(textError = textError) { uiStateViewModel.setShowDialog(it) }
            }
        }
    }
}

@Composable
private fun CatalogoCargando() {
    LazyVerticalGrid(
        columns = GridCells.Adaptive(minSize = 156.dp),
        modifier = Modifier.testTag("loadingIndicator"),
        contentPadding = PaddingValues(Espacio.m),
        horizontalArrangement = Arrangement.spacedBy(Espacio.s),
        verticalArrangement = Arrangement.spacedBy(Espacio.m),
        userScrollEnabled = false
    ) {
        item(span = { GridItemSpan(maxLineSpan) }) {
            Column(Modifier.padding(horizontal = Espacio.s), Arrangement.spacedBy(Espacio.m)) {
                Text("Catálogo", style = MaterialTheme.typography.headlineMedium)
                AvisoServidor(cargando = true)
            }
        }
        items(12) { SiluetaLibro() }
    }
}

private val nombresStock = listOf(
    TipoStock.DISPONIBLE to "En stock",
    TipoStock.PREVENTA to "Preventa",
    TipoStock.AGOTADO to "Agotado"
)

@Composable
private fun FiltrosCatalogo(
    filtro: FiltroCatalogo,
    categorias: List<String>,
    resultados: Int,
    onCambio: (FiltroCatalogo) -> Unit
) {
    // Changing it empties the price fields when the filters are cleared
    var limpiezas by remember { mutableStateOf(0) }

    Column(Modifier.padding(horizontal = Espacio.s), verticalArrangement = Arrangement.spacedBy(Espacio.s)) {
        Text("Catálogo", style = MaterialTheme.typography.headlineMedium)
        FilaDeslizable {
            FilterChip(
                selected = filtro.categoria == null,
                onClick = { onCambio(filtro.copy(categoria = null)) },
                label = { Text("Todas") }
            )
            categorias.forEach { categoria ->
                FilterChip(
                    selected = filtro.categoria == categoria,
                    onClick = { onCambio(filtro.copy(categoria = categoria.takeIf { it != filtro.categoria })) },
                    label = { Text(categoria) }
                )
            }
        }
        FilaDeslizable {
            nombresStock.forEach { (tipo, nombre) ->
                FilterChip(
                    selected = filtro.stock == tipo,
                    onClick = { onCambio(filtro.copy(stock = tipo.takeIf { it != filtro.stock })) },
                    label = { Text(nombre) }
                )
            }
            CampoPrecio("Desde €", limpiezas) { onCambio(filtro.copy(precioMin = it)) }
            CampoPrecio("Hasta €", limpiezas) { onCambio(filtro.copy(precioMax = it)) }
        }
        if (filtro.precioMin != null && filtro.precioMax != null && filtro.precioMin > filtro.precioMax) {
            Text("El precio mínimo no puede ser mayor que el máximo", color = MaterialTheme.colorScheme.error)
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = when (resultados) {
                    1 -> "1 libro"
                    else -> "$resultados libros"
                },
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            if (filtro != FiltroCatalogo()) {
                TextButton(onClick = {
                    limpiezas++
                    onCambio(FiltroCatalogo())
                }) { Text("Quitar filtros") }
            }
        }
    }
}

@Composable
private fun FilaDeslizable(content: @Composable () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(Espacio.s),
        verticalAlignment = Alignment.CenterVertically
    ) { content() }
}

private val formatoPrecio = Regex("^\\d*[.,]?\\d{0,2}$")

@Composable
private fun CampoPrecio(etiqueta: String, limpiezas: Int, onPrecio: (Double?) -> Unit) {
    var texto by remember(limpiezas) { mutableStateOf("") }
    OutlinedTextField(
        value = texto,
        onValueChange = {
            if (it.matches(formatoPrecio)) {
                texto = it
                onPrecio(it.replace(',', '.').toDoubleOrNull())
            }
        },
        label = { Text(etiqueta) },
        modifier = Modifier.width(112.dp),
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
        singleLine = true,
        shape = MaterialTheme.shapes.medium
    )
}

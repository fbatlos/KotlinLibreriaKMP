package org.example.projects.Screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.actapp.componentes_login.ErrorDialog
import kotlinx.coroutines.launch
import org.example.projects.BaseDeDatos.model.Libro
import org.example.projects.NavController.AppRoutes
import org.example.projects.NavController.Navegator
import org.example.projects.Screens.CommonParts.BotonPrincipal
import org.example.projects.Screens.CommonParts.HeaderConHamburguesa
import org.example.projects.Screens.CommonParts.LayoutPrincipal
import org.example.projects.Screens.CommonParts.MenuBurger
import org.example.projects.Screens.LibrosMostrar.PortadaLibro
import org.example.projects.Screens.LibrosMostrar.TarjetaLibro
import org.example.projects.Screens.LibrosMostrar.abrirLibro
import org.example.projects.ViewModel.*
import org.example.projects.theme.Espacio

//Pantalla de inicio, aparecen libros sugeridos por categorias aleatorias, una selecionada y valoraciones altas.
@Composable
fun InicioScreen(
    librosViewModel: LibrosViewModel,
    navController: Navegator,
    authViewModel: AuthViewModel,
    carritoViewModel: CarritoViewModel,
    uiViewModel: UiStateViewModel,
    sharedViewModel: SharedViewModel,
    inicioViewModel: InicioViewModel
) {
    val libros by librosViewModel.libros.collectAsState()
    val librosFavoritos by librosViewModel.librosFavoritos.collectAsState()
    val token by sharedViewModel.token.collectAsState()
    val usuarioLogueado = token != null

    val showDialog by uiViewModel.showDialog.collectAsState()
    val textError by uiViewModel.textError.collectAsState()

    val recomendaciones by inicioViewModel.recomendaciones.collectAsState()
    val librosCategoria by inicioViewModel.librosCategoria.collectAsState()
    val categoria by inicioViewModel.categoriaSeleccionada.collectAsState()
    val mejorValorados by inicioViewModel.librosMejorValorados.collectAsState()

    LaunchedEffect(Unit) {
        librosViewModel.loadFavoritos()
        librosViewModel.fetchLibros()
    }

    LaunchedEffect(libros) {
        if (libros.isNotEmpty()) {
            inicioViewModel.getRecomendaciones(libros, librosFavoritos, usuarioLogueado)
            inicioViewModel.getLibrosCategorias(libros)
            inicioViewModel.getLibrosMejorValorados(libros)
        }
    }

    LayoutPrincipal(
        headerContent = { drawerState, scope ->
            HeaderConHamburguesa(
                onMenuClick = { scope.launch { drawerState.open() } },
                onSearch = {},
                authViewModel = authViewModel,
                navController = navController,
                carritoViewModel = carritoViewModel
            )
        },
        drawerContent = { drawerState ->
            MenuBurger(drawerState, navController, uiViewModel, authViewModel, sharedViewModel)
        }
    ) { paddingValues ->
        val abrir = { libro: Libro -> abrirLibro(libro, librosViewModel, navController) }
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(paddingValues),
            contentPadding = PaddingValues(vertical = Espacio.l),
            verticalArrangement = Arrangement.spacedBy(Espacio.l)
        ) {
            item {
                Bienvenida(
                    portadas = recomendaciones.orEmpty().take(3),
                    usuarioLogueado = usuarioLogueado,
                    onCatalogo = { navController.navigateTo(AppRoutes.LibroLista) },
                    onIniciarSesion = { navController.navigateTo(AppRoutes.Login) }
                )
            }
            if (libros.isEmpty()) {
                item {
                    Box(Modifier.fillMaxWidth().padding(Espacio.xl), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator()
                    }
                }
            } else {
                item {
                    SeccionLibros(
                        if (usuarioLogueado) "Recomendaciones para ti" else "Nuestra selección", recomendaciones, abrir
                    )
                }
                item { SeccionLibros("Destacados de ${categoria.orEmpty()}", librosCategoria, abrir) }
                item { SeccionLibros("Los mejor valorados", mejorValorados, abrir) }
            }
        }
        if (showDialog) {
            ErrorDialog(textError = textError) { uiViewModel.setShowDialog(it) }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun Bienvenida(
    portadas: List<Libro>,
    usuarioLogueado: Boolean,
    onCatalogo: () -> Unit,
    onIniciarSesion: () -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth().padding(horizontal = Espacio.l),
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surfaceVariant,
        contentColor = MaterialTheme.colorScheme.onSurface
    ) {
        BoxWithConstraints {
            val conPortadas = maxWidth >= 640.dp
            Row(
                modifier = Modifier.padding(if (conPortadas) Espacio.xl else Espacio.l),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(Espacio.l)
            ) {
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(Espacio.m)) {
                    Text("Encuentra tu próxima lectura", style = MaterialTheme.typography.headlineMedium)
                    Text(
                        text = if (usuarioLogueado) "Clásicos escogidos según lo que te gusta."
                        else "Clásicos para descubrir o releer. Inicia sesión para guardar favoritos.",
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(Espacio.s)) {
                        BotonPrincipal("Ver el catálogo", onClick = onCatalogo)
                        if (!usuarioLogueado) {
                            OutlinedButton(
                                onClick = onIniciarSesion,
                                modifier = Modifier.testTag("botonScreenInicio"),
                                shape = MaterialTheme.shapes.medium,
                                contentPadding = PaddingValues(horizontal = Espacio.l, vertical = 14.dp)
                            ) {
                                Text("Iniciar sesión")
                            }
                        }
                    }
                }
                if (conPortadas) {
                    Row(horizontalArrangement = Arrangement.spacedBy(Espacio.m)) {
                        portadas.forEach { PortadaLibro(it, Modifier.width(104.dp)) }
                    }
                }
            }
        }
    }
}

/** Row of books with a title. It hides itself when there is nothing to show. */
@Composable
fun SeccionLibros(titulo: String, libros: List<Libro>?, onLibro: (Libro) -> Unit) {
    if (libros.isNullOrEmpty()) return
    Column(verticalArrangement = Arrangement.spacedBy(Espacio.s)) {
        Text(
            text = titulo,
            style = MaterialTheme.typography.titleLarge,
            modifier = Modifier.padding(horizontal = Espacio.l)
        )
        LazyRow(
            contentPadding = PaddingValues(horizontal = Espacio.m),
            horizontalArrangement = Arrangement.spacedBy(Espacio.s)
        ) {
            items(libros) { libro ->
                TarjetaLibro(libro, onClick = { onLibro(libro) }, modifier = Modifier.width(168.dp))
            }
        }
    }
}

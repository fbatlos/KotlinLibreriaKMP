package org.example.projects.Screens.CommonParts

import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.DrawerState
import androidx.compose.material.DrawerValue
import androidx.compose.material.ModalDrawer
import androidx.compose.material.Scaffold
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.rememberDrawerState
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import org.example.projects.NavController.AppRoutes
import org.example.projects.NavController.Navegator
import org.example.projects.ViewModel.AuthViewModel
import org.example.projects.ViewModel.CarritoViewModel
import org.example.projects.ViewModel.SharedViewModel
import org.example.projects.ViewModel.UiStateViewModel
import org.example.projects.theme.Apariencia
import org.example.projects.theme.Espacio

private val ANCHO_MENU = 248.dp
private val ANCHO_CON_MENU_FIJO = 900.dp

/** True when the window is wide enough to keep the menu always visible. */
val LocalMenuFijo = compositionLocalOf { false }

//Funcion para llamar en todas las pantallas
@Composable
fun LayoutPrincipal(
    headerContent: @Composable (DrawerState, CoroutineScope) -> Unit,
    drawerContent: @Composable (DrawerState) -> Unit,
    content: @Composable (PaddingValues) -> Unit
) {
    val drawerState = rememberDrawerState(DrawerValue.Closed)
    val scope = rememberCoroutineScope()

    Surface(color = MaterialTheme.colorScheme.background, modifier = Modifier.fillMaxSize()) {
        BoxWithConstraints {
            val menuFijo = maxWidth >= ANCHO_CON_MENU_FIJO
            CompositionLocalProvider(LocalMenuFijo provides menuFijo) {
                if (menuFijo) {
                    Row {
                        Box(Modifier.width(ANCHO_MENU)) { drawerContent(drawerState) }
                        VerticalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                        Scaffold(
                            modifier = Modifier.weight(1f),
                            topBar = { headerContent(drawerState, scope) },
                            content = content
                        )
                    }
                } else {
                    ModalDrawer(drawerState = drawerState, drawerContent = { drawerContent(drawerState) }) {
                        Scaffold(topBar = { headerContent(drawerState, scope) }, content = content)
                    }
                }
            }
        }
    }
}

//Todos los componentes que requiere el Header
@Composable
fun HeaderConHamburguesa(
    onMenuClick: () -> Unit = {},
    //Añadido para mejoras futuras
    onSearchClick: () -> Unit = {},
    onSearch: (String) -> Unit,
    navController: Navegator,
    authViewModel: AuthViewModel,
    carritoViewModel: CarritoViewModel,
    mostrarCarrito: Boolean = true
) {
    val ruta = remember { navController.getCurrentRoute() }
    val conBuscador = ruta is AppRoutes.LibroLista || ruta is AppRoutes.LibrosAdmin
    val cestaSize by carritoViewModel.cestaSize.collectAsState()
    val menuFijo = LocalMenuFijo.current

    Surface(color = MaterialTheme.colorScheme.background) {
        Column {
            Row(
                modifier = Modifier.fillMaxWidth().height(72.dp).padding(horizontal = Espacio.s),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(Espacio.s)
            ) {
                if (!menuFijo) {
                    IconButton(onClick = onMenuClick) { Icon(Icons.Default.Menu, contentDescription = "Menú") }
                }
                when {
                    conBuscador -> Buscador(onSearch, Modifier.weight(1f, fill = false))
                    menuFijo -> IrAlBuscador(
                        onClick = { navController.navigateTo(AppRoutes.LibroLista) },
                        modifier = Modifier.weight(1f, fill = false).padding(start = Espacio.s)
                    )
                    else -> Text("LeafRead", style = MaterialTheme.typography.titleLarge)
                }
                Spacer(Modifier.weight(if (conBuscador && !menuFijo) 0.01f else 1f))
                if (!conBuscador && !menuFijo) {
                    IconButton(onClick = { navController.navigateTo(AppRoutes.LibroLista) }) {
                        Icon(Icons.Default.Search, contentDescription = "Buscar libros")
                    }
                }
                if (mostrarCarrito) {
                    IconButton(onClick = { navController.navigateTo(AppRoutes.Carrito) }) {
                        BadgedBox(
                            badge = {
                                if (cestaSize > 0) Badge { Text(if (cestaSize > 9) "9+" else "$cestaSize") }
                            }
                        ) {
                            Icon(Icons.Default.ShoppingCart, contentDescription = "Carrito")
                        }
                    }
                }
            }
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
        }
    }
}

@Composable
private fun Buscador(onSearch: (String) -> Unit, modifier: Modifier) {
    var texto by remember { mutableStateOf("") }
    OutlinedTextField(
        value = texto,
        onValueChange = {
            texto = it
            onSearch(it)
        },
        modifier = modifier.widthIn(max = 520.dp).fillMaxWidth(),
        placeholder = { Text("Título, autor o categoría", maxLines = 1, overflow = TextOverflow.Ellipsis) },
        leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Buscar") },
        singleLine = true,
        shape = CircleShape
    )
}

/** Looks like the search field and opens the catalog, where the real one is. */
@Composable
private fun IrAlBuscador(onClick: () -> Unit, modifier: Modifier) {
    Surface(
        onClick = onClick,
        modifier = modifier.widthIn(max = 520.dp).fillMaxWidth().height(48.dp),
        shape = CircleShape,
        color = MaterialTheme.colorScheme.surfaceVariant
    ) {
        Row(
            modifier = Modifier.padding(horizontal = Espacio.m),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(Espacio.s)
        ) {
            Icon(Icons.Default.Search, contentDescription = null)
            Text("Buscar por título, autor o categoría")
        }
    }
}

/** [avisoSinSesion] is shown, and the login opened, when the option needs a session. */
private data class OpcionMenu(
    val texto: String,
    val icono: ImageVector,
    val ruta: AppRoutes,
    val avisoSinSesion: String? = null
)

private val opcionesMenu = listOf(
    OpcionMenu("Inicio", Icons.Default.Home, AppRoutes.Inicio),
    OpcionMenu("Catálogo", Icons.AutoMirrored.Filled.List, AppRoutes.LibroLista),
    OpcionMenu("Mi perfil", Icons.Default.Person, AppRoutes.MiPerfil, "Debes iniciar sesión para ver tu perfil."),
    OpcionMenu("Mis reseñas", Icons.Default.Star, AppRoutes.MisValoraciones, "Debes iniciar sesión para ver tus reseñas."),
    OpcionMenu("Mis pedidos", Icons.Default.DateRange, AppRoutes.HistorialCompra, "Debes iniciar sesión para ver tus compras."),
    OpcionMenu("Ayuda", Icons.Default.Info, AppRoutes.Ayuda)
)

private val opcionesAdmin = listOf(
    OpcionMenu("Gestionar libros", Icons.Default.Edit, AppRoutes.LibrosAdmin),
    OpcionMenu("Gestionar compras", Icons.Default.ShoppingCart, AppRoutes.CompraAdmin),
    OpcionMenu("Soporte", Icons.Default.Build, AppRoutes.TicketDudaAdmin)
)

//Lógica del menú Burger
@Composable
fun MenuBurger(
    drawerState: DrawerState,
    navController: Navegator,
    uiViewModel: UiStateViewModel,
    authViewModel: AuthViewModel,
    sharedViewModel: SharedViewModel
) {
    val scope = rememberCoroutineScope()
    val menuFijo = LocalMenuFijo.current
    val rutaActual = navController.getCurrentRoute()
    val token by sharedViewModel.token.collectAsState()
    val esAdmin by sharedViewModel.isAdmin.collectAsState()

    fun abrir(ruta: AppRoutes) {
        if (!menuFijo) scope.launch { drawerState.close() }
        navController.navigateTo(ruta)
    }

    Surface(color = MaterialTheme.colorScheme.background, modifier = Modifier.fillMaxSize()) {
        Column(Modifier.fillMaxHeight().padding(Espacio.m)) {
            Text(
                text = "LeafRead",
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(start = Espacio.s, top = Espacio.s, bottom = Espacio.l)
            )
            Column(Modifier.weight(1f).verticalScroll(rememberScrollState())) {
                opcionesMenu.forEach { opcion ->
                    FilaMenu(opcion, seleccionada = opcion.ruta == rutaActual) {
                        if (opcion.avisoSinSesion != null && token.isNullOrEmpty()) {
                            uiViewModel.setTextError(opcion.avisoSinSesion)
                            uiViewModel.setShowDialog(true)
                            abrir(AppRoutes.Login)
                        } else {
                            abrir(opcion.ruta)
                        }
                    }
                }
                if (esAdmin) {
                    Text(
                        text = "Administración",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(start = Espacio.m, top = Espacio.l, bottom = Espacio.s)
                    )
                    opcionesAdmin.forEach { opcion ->
                        FilaMenu(opcion, seleccionada = opcion.ruta == rutaActual) { abrir(opcion.ruta) }
                    }
                }
            }
            SelectorModoOscuro()
            if (token.isNullOrEmpty()) {
                OutlinedButton(
                    onClick = { abrir(AppRoutes.Login) },
                    modifier = Modifier.fillMaxWidth(),
                    shape = MaterialTheme.shapes.medium
                ) {
                    Text("Iniciar sesión")
                }
            } else {
                UsuarioMenu(authViewModel) { abrir(AppRoutes.MiPerfil) }
            }
            Text(
                text = "Francisco José Batista de los Santos",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(start = Espacio.s, top = Espacio.m)
            )
        }
    }
}

@Composable
private fun FilaMenu(opcion: OpcionMenu, seleccionada: Boolean, onClick: () -> Unit) {
    val colores = MaterialTheme.colorScheme
    Surface(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp),
        shape = MaterialTheme.shapes.medium,
        color = if (seleccionada) colores.primaryContainer else colores.background,
        contentColor = if (seleccionada) colores.onPrimaryContainer else colores.onBackground
    ) {
        Row(
            modifier = Modifier.padding(horizontal = Espacio.m, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(Espacio.m)
        ) {
            Icon(opcion.icono, contentDescription = null, modifier = Modifier.size(20.dp))
            Text(
                text = opcion.texto,
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = if (seleccionada) FontWeight.SemiBold else null
            )
        }
    }
}

@Composable
private fun SelectorModoOscuro() {
    val oscuro = Apariencia.oscuro
    Row(
        modifier = Modifier.fillMaxWidth().clip(MaterialTheme.shapes.medium)
            .toggleable(value = oscuro, role = Role.Switch, onValueChange = Apariencia::elegir)
            .padding(horizontal = Espacio.m, vertical = Espacio.s),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text("Modo oscuro", Modifier.weight(1f))
        Switch(checked = oscuro, onCheckedChange = null)
    }
}

@Composable
private fun UsuarioMenu(authViewModel: AuthViewModel, onClick: () -> Unit) {
    val nombre by authViewModel.username.collectAsState()
    val imagen by authViewModel.imagenUsuario.collectAsState()
    Row(
        modifier = Modifier.fillMaxWidth().clip(MaterialTheme.shapes.medium).clickable(onClick = onClick).padding(Espacio.s),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(Espacio.m)
    ) {
        Surface(Modifier.size(40.dp), shape = CircleShape, color = MaterialTheme.colorScheme.primaryContainer) {
            Box(contentAlignment = Alignment.Center) {
                imagen?.let { Image(bitmap = it, contentDescription = "Tu avatar", modifier = Modifier.fillMaxSize()) }
                    ?: Icon(Icons.Default.Person, contentDescription = "Tu perfil")
            }
        }
        Text(nombre, style = MaterialTheme.typography.titleMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}

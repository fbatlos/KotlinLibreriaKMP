package org.example.projects

import android.app.Activity
import android.content.Intent
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Bundle
import android.widget.ImageView
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.material.Scaffold
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.toArgb
import androidx.core.view.WindowCompat
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import org.example.projects.NavController.AppRoutes
import org.example.projects.NavController.NavigationHandleDeepLink
import org.example.projects.NavController.Navigator
import org.example.projects.Screens.AdminScreens.CompraAdminScreen
import org.example.projects.Screens.AdminScreens.LibrosAdminScreen
import org.example.projects.Screens.AdminScreens.TicketsDudaAdminScreen
import org.example.projects.Screens.AyudaScreen
import org.example.projects.Screens.CarritoScreen
import org.example.projects.Screens.InicioScreen
import org.example.projects.Screens.LibroDetailScreen
import org.example.projects.Screens.LibrosScreen
import org.example.projects.Screens.LoginScreen
import org.example.projects.Screens.MiPerfilScreen
import org.example.projects.Screens.MisValoracionesScreen
import org.example.projects.Screens.RegisterScreen
import org.example.projects.Screens.TicketCompraScreen
import org.example.projects.ViewModel.AdminViewModel.LibrosAdminViewModel
import org.example.projects.ViewModel.AdminViewModel.TicketCompraAdminViewModel
import org.example.projects.ViewModel.AdminViewModel.TicketDudaAdminViewModel
import org.example.projects.ViewModel.AppContextProvider
import org.example.projects.ViewModel.AuthViewModel
import org.example.projects.ViewModel.CarritoViewModel
import org.example.projects.ViewModel.InicioViewModel
import org.example.projects.ViewModel.LibrosViewModel
import org.example.projects.ViewModel.SharedViewModel
import org.example.projects.ViewModel.TicketViewModel
import org.example.projects.ViewModel.UiStateViewModel
import org.example.projects.theme.LeafReadTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        AppContextProvider.context = applicationContext

        setContent {
            LeafReadTheme {
                val fondo = MaterialTheme.colorScheme.background
                SideEffect {
                    WindowCompat.getInsetsController(window, window.decorView).apply {
                        isAppearanceLightStatusBars = fondo.luminance() > 0.5f
                        isAppearanceLightNavigationBars = fondo.luminance() > 0.5f
                    }
                    window.decorView.setBackgroundColor(fondo.toArgb())
                }
                val navController = rememberNavController()
                val navigator = remember { Navigator(navController) }
                NavigationHandleDeepLink.navigator = navigator

                val uiStateViewModel = remember { UiStateViewModel() }
                val sharedViewModel = remember { SharedViewModel() }
                val authViewModel = remember { AuthViewModel(uiStateViewModel, sharedViewModel) }
                val libroViewModel = remember { LibrosViewModel(uiStateViewModel, sharedViewModel) }
                val carritoViewModel = remember { CarritoViewModel(uiStateViewModel, sharedViewModel = sharedViewModel, authViewModel = authViewModel) }
                val inicioViewModel = remember { InicioViewModel() }
                val ticketViewModel = remember { TicketViewModel(uiStateViewModel,authViewModel,sharedViewModel) }
                val librosAdminViewModel = remember { LibrosAdminViewModel(uiStateViewModel, sharedViewModel, libroViewModel) }
                val ticketCompraAdminViewModel = remember { TicketCompraAdminViewModel(uiStateViewModel,sharedViewModel) }
                val ticketDudaAdminViewModel = remember { TicketDudaAdminViewModel(uiStateViewModel,sharedViewModel) }


                NavigationHandleDeepLink.carritoViewModel = carritoViewModel

                Scaffold(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(fondo)
                        .systemBarsPadding(),
                    content = { innerPadding ->
                        NavHost(
                            navController = navController,
                            startDestination = AppRoutes.Inicio.route,
                            enterTransition = { fadeIn(tween(180)) },
                            exitTransition = { fadeOut(tween(180)) },
                            modifier = Modifier.padding(innerPadding)
                        ) {
                            // Pantalla de Login
                            composable(AppRoutes.Login.route) {
                                LoginScreen(
                                    modifier = Modifier,
                                    navController = navigator,
                                    authViewModel = authViewModel,
                                    uiStateViewModel = uiStateViewModel,
                                    carritoViewModel = carritoViewModel,
                                    sharedViewModel = sharedViewModel
                                )
                            }

                            // Pantalla de Lista de Libros
                            composable(AppRoutes.LibroLista.route) {
                                LibrosScreen(
                                    navController = navigator,
                                    uiStateViewModel = uiStateViewModel,
                                    authViewModel = authViewModel,
                                    librosViewModel = libroViewModel,
                                    carritoViewModel = carritoViewModel,
                                    sharedViewModel = sharedViewModel
                                )
                            }

                            // Pantalla de Detalle de Libro (No se si ahora furula)
                            composable(
                                route = AppRoutes.LibroDetalles.route,
                            ) {
                                LibroDetailScreen(
                                    navController = navigator,
                                    authViewModel = authViewModel,
                                    librosViewModel = libroViewModel,
                                    carritoViewModel = carritoViewModel,
                                    sharedViewModel = sharedViewModel,
                                    uiViewModel = uiStateViewModel
                                )
                            }

                            composable(AppRoutes.Carrito.route){
                                CarritoScreen(
                                    navController = navigator,
                                    uiViewModel = uiStateViewModel,
                                    authViewModel = authViewModel,
                                    sharedViewModel = sharedViewModel,
                                    librosViewModel = libroViewModel,
                                    carritoViewModel = carritoViewModel
                                )
                            }

                            composable(
                                route = AppRoutes.HistorialCompra.route
                            ){
                                TicketCompraScreen(
                                    navController = navigator,
                                    carritoViewModel = carritoViewModel,
                                    authViewModel = authViewModel,
                                    uiViewModel = uiStateViewModel,
                                    sharedViewModel = sharedViewModel,
                                    librosViewModel = libroViewModel
                                )
                            }

                            composable(
                                route = AppRoutes.Registro.route
                            ){
                                RegisterScreen(
                                    modifier = Modifier,
                                    navController = navigator,
                                    authViewModel = authViewModel,
                                    uiViewModel = uiStateViewModel,
                                    carritoViewModel = carritoViewModel,
                                    sharedViewModel = sharedViewModel
                                )
                            }

                            composable(
                                route = AppRoutes.Inicio.route
                            ){
                                InicioScreen(
                                    librosViewModel = libroViewModel,
                                    sharedViewModel = sharedViewModel,
                                    navController = navigator,
                                    authViewModel = authViewModel,
                                    uiViewModel = uiStateViewModel,
                                    carritoViewModel = carritoViewModel,
                                    inicioViewModel = inicioViewModel
                                )
                            }

                            composable(route = AppRoutes.MiPerfil.route){
                                MiPerfilScreen(
                                    librosViewModel = libroViewModel,
                                    sharedViewModel = sharedViewModel,
                                    navController = navigator,
                                    authViewModel = authViewModel,
                                    uiViewModel = uiStateViewModel,
                                    carritoViewModel = carritoViewModel
                                )
                            }

                            composable(route= AppRoutes.MisValoraciones.route){
                                MisValoracionesScreen(
                                    librosViewModel = libroViewModel,
                                    sharedViewModel = sharedViewModel,
                                    navController = navigator,
                                    authViewModel = authViewModel,
                                    uiViewModel = uiStateViewModel,
                                    carritoViewModel = carritoViewModel
                                )
                            }

                            composable(route = AppRoutes.Ayuda.route){
                                AyudaScreen(
                                    librosViewModel = libroViewModel,
                                    sharedViewModel = sharedViewModel,
                                    navController = navigator,
                                    authViewModel = authViewModel,
                                    carritoViewModel = carritoViewModel,
                                    uiViewModel = uiStateViewModel,
                                    ticketViewModel = ticketViewModel
                                )
                            }

                            composable(route = AppRoutes.LibrosAdmin.route){
                                LibrosAdminScreen(
                                    librosViewModel = libroViewModel,
                                    sharedViewModel = sharedViewModel,
                                    navController = navigator,
                                    authViewModel = authViewModel,
                                    carritoViewModel = carritoViewModel,
                                    uiViewModel = uiStateViewModel,
                                    librosAdminViewModel = librosAdminViewModel
                                )
                            }

                            composable(route = AppRoutes.CompraAdmin.route){
                                CompraAdminScreen(
                                    navController = navigator,
                                    carritoViewModel = carritoViewModel,
                                    authViewModel = authViewModel,
                                    uiViewModel = uiStateViewModel,
                                    sharedViewModel = sharedViewModel,
                                    librosViewModel = libroViewModel,
                                    ticketCompraAdminViewModel = ticketCompraAdminViewModel
                                )
                            }

                            composable(route = AppRoutes.TicketDudaAdmin.route){
                                TicketsDudaAdminScreen(
                                    navController = navigator,
                                    carritoViewModel = carritoViewModel,
                                    authViewModel = authViewModel,
                                    uiViewModel = uiStateViewModel,
                                    sharedViewModel = sharedViewModel,
                                    ticketDudaAdminViewModel = ticketDudaAdminViewModel
                                )
                            }

                        }
                    }
                )
            }
        }
    }

    override fun onNewIntent(intent:Intent) {
        super.onNewIntent(intent)
        AppContextProvider.handleDeepLink(intent)
    }

    private val PICK_IMAGE_REQUEST = 1
    private lateinit var imageView: ImageView


    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)

        if (requestCode == PICK_IMAGE_REQUEST && resultCode == Activity.RESULT_OK) {
            val imageUri: Uri? = data?.data
            val inputStream = contentResolver.openInputStream(imageUri!!)
            val bitmap = BitmapFactory.decodeStream(inputStream)
            inputStream?.close()
            println(bitmap)
        }
    }


}
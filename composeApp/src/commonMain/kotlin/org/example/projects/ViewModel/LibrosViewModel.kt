package org.example.projects.ViewModel

import dev.icerock.moko.mvvm.viewmodel.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import org.example.projects.BaseDeDatos.API
import org.example.projects.BaseDeDatos.APIService
import org.example.projects.BaseDeDatos.DTO.ValoracionInsertDTO
import org.example.projects.BaseDeDatos.model.Libro
import org.example.projects.BaseDeDatos.model.Valoracion

class LibrosViewModel (
    private val uiStateViewModel: UiStateViewModel,
    private val sharedViewModel: SharedViewModel,
    private val api: APIService = API.apiService
) : ViewModel() {
    private val _libros = MutableStateFlow<List<Libro>>(emptyList())
    val libros: StateFlow<List<Libro>> = _libros

    private val _librosFavoritos = MutableStateFlow<List<String>>(emptyList())
    val librosFavoritos: StateFlow<List<String>> = _librosFavoritos

    private val _query = MutableStateFlow<String>("")
    val query: StateFlow<String> = _query

    private val _librosSugeridosCategorias = MutableStateFlow<List<Libro>>(emptyList())
    val librosSugeridosCategorias: StateFlow<List<Libro>> = _librosSugeridosCategorias

    private val _librosSelected = MutableStateFlow<Libro?>(null)
    val libroSelected: StateFlow<Libro?> = _librosSelected

    private val _misValoraciones = MutableStateFlow<List<Valoracion>?>(null)
    val misValoraciones = _misValoraciones

    private val _valoraciones = MutableStateFlow<List<Valoracion>?>(null)
    val valoraciones: StateFlow<List<Valoracion>?> = _valoraciones

    val cargaLibros = Carga(viewModelScope)
    val cargaMisValoraciones = Carga(viewModelScope)
    val cargaValoraciones = Carga(viewModelScope)

    fun fetchLibros() {
        cargaLibros.lanzar(alFallar = { avisarSiHayDatos(_libros.value, it) }) {
            val nuevos = api.listarLibros(null, null)
            _libros.value = nuevos
            // The open book must show its new average too
            _librosSelected.value?.let { abierto ->
                nuevos.find { it._id == abierto._id }?.let { _librosSelected.value = it }
            }
        }
    }

    /** With an empty screen the list shows the error itself, so the dialog is only for refreshes. */
    private fun avisarSiHayDatos(datos: List<Any>?, error: Exception) {
        if (datos.isNullOrEmpty()) return
        uiStateViewModel.setTextError("No hemos podido actualizar los datos: ${error.message}")
        uiStateViewModel.setShowDialog(true)
    }

    fun filtrarLibros(query: String) {
        _query.value = query
    }

    fun loadFavoritos() {
        if (sharedViewModel.token.value != null) {
            viewModelScope.launch {
                try {
                    val favoritos = api.getLibrosfavoritos(sharedViewModel.token.value!!)
                    _librosFavoritos.value = favoritos
                } catch (e: Exception) {
                    uiStateViewModel.setTextError("Error al cargar libros: ${e.message}")
                    uiStateViewModel.setShowDialog(true)
                }
            }
        }
    }

    fun updateFavoritos(add: Boolean, libroId: String) {
        _librosFavoritos.value = if (add) {
            _librosFavoritos.value + libroId
        } else {
            _librosFavoritos.value.filter { it != libroId }
        }
    }

     fun addLibroFavorito(idLibro: String) {
         if (sharedViewModel.token.value != null) {
             viewModelScope.launch {
                 try {
                     api.addLibroFavorito(sharedViewModel.token.value!!, idLibro)
                 } catch (e: Exception) {
                     uiStateViewModel.setTextError("Error al añadir libros favoritos: ${e.message}")
                     uiStateViewModel.setShowDialog(true)
                 }
             }
         }
    }

    fun removeLibroFavorito(idLibro: String) {
        if (sharedViewModel.token.value != null) {
            viewModelScope.launch {
                try {

                    api.removeLibroFavorito(sharedViewModel.token.value!!, idLibro)
                } catch (e: Exception) {
                    uiStateViewModel.setTextError("Error al eliminar libros favoritos: ${e.message}")
                    uiStateViewModel.setShowDialog(true)
                }
            }
        }
    }

    fun getLibrosByCategorias(categoria: String) {
        viewModelScope.launch { // Usa el viewModelScope de Moko-MVVM
            uiStateViewModel.setLoading(true)
            try {
                val result = api.listarLibros(categoria = categoria, null)
                _librosSugeridosCategorias.value = result
            } catch (e: Exception) {
                uiStateViewModel.setTextError("Error al cargar libros: ${e.message}")
                uiStateViewModel.setShowDialog(true)
            } finally {
                uiStateViewModel.setLoading(false)
            }
        }
    }


    fun putLibroSelected(libro: Libro) {
        _librosSelected.value = libro
    }


     fun fetchValoraciones(idLibro: String) {
        if (_valoraciones.value?.any { it.libroid != idLibro } == true) _valoraciones.value = null
        cargaValoraciones.lanzar(alFallar = { avisarSiHayDatos(_valoraciones.value, it) }) {
            _valoraciones.value = api.getValoraciones(idLibro)
        }
    }

    fun addValoracion(valoracion: Valoracion) =
        cambiarResena("publicar") { token -> api.addValoracion(valoracion, token) }

    /** [alGuardar] is only called when the server accepts the change, so the text is not lost on error. */
    fun editValoracion(id: String, nota: Int, comentario: String, alGuardar: () -> Unit) =
        cambiarResena("editar", alGuardar) { token -> api.editValoracion(id, ValoracionInsertDTO(nota, comentario), token) }

    fun deleteMiValoracion(idValoracion: String) =
        cambiarResena("eliminar") { token -> api.removeValoracion(idValoracion, token) }

    /** Reloads only after the change: the server recalculates the average of the book with it. */
    private fun cambiarResena(accion: String, alTerminar: () -> Unit = {}, cambio: suspend (String) -> Unit) {
        val token = sharedViewModel.token.value ?: return
        uiStateViewModel.setLoading(true)
        viewModelScope.launch {
            try {
                cambio(token)
                alTerminar()
                _librosSelected.value?._id?.let { fetchValoraciones(it) }
                fetchLibros()
                getMisValoraciones()
            } catch (e: Exception) {
                uiStateViewModel.setTextError("No hemos podido $accion la reseña: ${e.message}")
                uiStateViewModel.setShowDialog(true)
            } finally {
                uiStateViewModel.setLoading(false)
            }
        }
    }


    fun getMisValoraciones(){
        val token = sharedViewModel.token.value ?: return
        cargaMisValoraciones.lanzar(alFallar = { avisarSiHayDatos(_misValoraciones.value, it) }) {
            _misValoraciones.value = api.getMisValoraciones(token)
        }
    }

    fun limpiar(){
        _librosFavoritos.value = emptyList()
        _misValoraciones.value = null
        _query.value = ""
    }
}
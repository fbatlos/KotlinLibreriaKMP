package org.example.projects.ViewModel

import dev.icerock.moko.mvvm.viewmodel.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import org.example.projects.BaseDeDatos.API
import org.example.projects.BaseDeDatos.APIService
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
            _libros.value = api.listarLibros(null, null)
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

    fun addValoracion(valoracion: Valoracion) {
        uiStateViewModel.setLoading(true)
        viewModelScope.launch {
            try {
                api.addValoracion(valoracion, sharedViewModel.token.value!!)

                _librosSelected.value?._id?.let {
                    fetchValoraciones(it)
                }

                fetchLibros()

                getMisValoraciones()

            } catch (e: Exception) {
                uiStateViewModel.setTextError("Error al añadir valoración: ${e.message}")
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

    fun deleteMiValoracion(idValoracion: String){
        uiStateViewModel.setLoading(true)
        viewModelScope.launch {
            try {
                api.removeValoracion(idValoracion,token = sharedViewModel.token.value!!)
                getMisValoraciones()
            } catch (e: Exception) {
                uiStateViewModel.setTextError("Error al añadir valoración: ${e.message}")
                uiStateViewModel.setShowDialog(true)
            }
        }
        uiStateViewModel.setLoading(false)
    }

    fun limpiar(){
        _librosFavoritos.value = emptyList()
        _misValoraciones.value = null
        _query.value = ""
    }
}
package org.example.projects.ViewModel

import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

enum class EstadoCarga { CARGANDO, LISTO, ERROR }

/** Remembers how the last request of a list went. A new request replaces the one in progress. */
class Carga(private val scope: CoroutineScope) {
    private val _estado = MutableStateFlow(EstadoCarga.CARGANDO)
    val estado: StateFlow<EstadoCarga> = _estado
    private var trabajo: Job? = null

    fun lanzar(alFallar: (Exception) -> Unit = {}, peticion: suspend () -> Unit) {
        trabajo?.cancel()
        _estado.value = EstadoCarga.CARGANDO
        trabajo = scope.launch {
            try {
                peticion()
                _estado.value = EstadoCarga.LISTO
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                alFallar(e)
                _estado.value = EstadoCarga.ERROR
            }
        }
    }
}

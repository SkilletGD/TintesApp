package com.skillet.tintes.feature.sin_surtir.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.skillet.tintes.core.util.ErrorHandler
import com.skillet.tintes.feature.sin_surtir.domain.model.SinSurtirItem
import com.skillet.tintes.feature.sin_surtir.domain.usecase.ObtenerProductosSinSurtirUseCase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class SinSurtirViewModel(
    private val obtenerProductosSinSurtirUseCase: ObtenerProductosSinSurtirUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow<SinSurtirUiState>(SinSurtirUiState.Loading)
    val uiState: StateFlow<SinSurtirUiState> = _uiState.asStateFlow()

    private var todosLosProductos: List<SinSurtirItem> = emptyList()
    private var marcaFiltroActual: String = "TODAS"
    private var queryActual: String = ""

    fun cargarSinSurtir(sucursalId: String) {
        _uiState.value = SinSurtirUiState.Loading
        viewModelScope.launch {
            obtenerProductosSinSurtirUseCase(sucursalId)
                .onSuccess { lista ->
                    if (lista.isEmpty()) {
                        _uiState.value = SinSurtirUiState.Empty
                    } else {
                        todosLosProductos = lista
                        marcaFiltroActual = "TODAS"
                        queryActual = ""
                        aplicarFiltrosYActualizarState()
                    }
                }
                .onFailure { error ->
                    _uiState.value = SinSurtirUiState.Error(
                        ErrorHandler.parseUserFriendlyMessage(error)
                    )
                }
        }
    }

    /**
     * Búsqueda ultra-rápida en hilo secundario (Dispatchers.Default) para no bloquear el hilo de UI.
     */
    fun onSearchQueryChanged(query: String) {
        queryActual = query
        viewModelScope.launch {
            aplicarFiltrosYActualizarState()
        }
    }

    fun onMarcaFilterSelected(marca: String) {
        marcaFiltroActual = marca
        viewModelScope.launch {
            aplicarFiltrosYActualizarState()
        }
    }

    private suspend fun aplicarFiltrosYActualizarState() {
        withContext(Dispatchers.Default) {
            val q = queryActual.trim().lowercase()
            val marcasUnicas = listOf("TODAS") + todosLosProductos.map { it.marca.uppercase() }.distinct().sorted()

            val filtrados = todosLosProductos.filter { item ->
                val coincideMarca = marcaFiltroActual == "TODAS" || item.marca.equals(marcaFiltroActual, ignoreCase = true)
                val coincideQuery = q.isEmpty() ||
                        item.tono.lowercase().contains(q) ||
                        item.marca.lowercase().contains(q) ||
                        item.codigoBarras.lowercase().contains(q)

                coincideMarca && coincideQuery
            }

            val totalFaltantes = filtrados.sumOf { it.faltante }

            _uiState.value = SinSurtirUiState.Success(
                itemsTotales = todosLosProductos,
                itemsFiltrados = filtrados,
                queryBusqueda = queryActual,
                marcaFiltroSeleccionada = marcaFiltroActual,
                listaMarcasDisponibles = marcasUnicas,
                totalPiezasFaltantes = totalFaltantes
            )
        }
    }
}

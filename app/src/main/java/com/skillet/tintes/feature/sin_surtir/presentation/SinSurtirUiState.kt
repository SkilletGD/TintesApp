package com.skillet.tintes.feature.sin_surtir.presentation

import com.skillet.tintes.feature.sin_surtir.domain.model.SinSurtirItem

sealed interface SinSurtirUiState {
    data object Loading : SinSurtirUiState
    data class Success(
        val itemsTotales: List<SinSurtirItem>,
        val itemsFiltrados: List<SinSurtirItem>,
        val queryBusqueda: String = "",
        val marcaFiltroSeleccionada: String = "TODAS",
        val listaMarcasDisponibles: List<String> = emptyList(),
        val totalPiezasFaltantes: Int = 0
    ) : SinSurtirUiState
    data object Empty : SinSurtirUiState
    data class Error(val mensaje: String) : SinSurtirUiState
}

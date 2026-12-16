package com.skillet.tintes.feature.sin_surtir.domain.usecase

import com.skillet.tintes.feature.sin_surtir.domain.model.SinSurtirItem
import com.skillet.tintes.feature.sin_surtir.domain.repository.SinSurtirRepository

class ObtenerProductosSinSurtirUseCase(
    private val repository: SinSurtirRepository
) {
    suspend operator fun invoke(sucursalId: String): Result<List<SinSurtirItem>> {
        return repository.obtenerProductosSinSurtir(sucursalId)
    }
}

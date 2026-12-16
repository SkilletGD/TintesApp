package com.skillet.tintes.feature.sin_surtir.domain.repository

import com.skillet.tintes.feature.sin_surtir.domain.model.SinSurtirItem

interface SinSurtirRepository {
    suspend fun obtenerProductosSinSurtir(sucursalId: String): Result<List<SinSurtirItem>>
}

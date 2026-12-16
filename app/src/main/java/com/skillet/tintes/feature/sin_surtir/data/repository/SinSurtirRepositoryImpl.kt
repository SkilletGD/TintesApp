package com.skillet.tintes.feature.sin_surtir.data.repository

import com.skillet.tintes.feature.sin_surtir.data.dto.SinSurtirDto
import com.skillet.tintes.feature.sin_surtir.domain.model.SinSurtirItem
import com.skillet.tintes.feature.sin_surtir.domain.repository.SinSurtirRepository
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.postgrest.postgrest

class SinSurtirRepositoryImpl(
    private val client: SupabaseClient
) : SinSurtirRepository {

    override suspend fun obtenerProductosSinSurtir(sucursalId: String): Result<List<SinSurtirItem>> = runCatching {
        val dtoList = client.postgrest["vw_reporte_resurtido"]
            .select {
                filter { eq("sucursal_id", sucursalId) }
            }.decodeList<SinSurtirDto>()

        dtoList.map { dto ->
            val faltanteCalculado = (dto.stockMinimo - dto.stockActual).coerceAtLeast(1)
            SinSurtirItem(
                codigoBarras = dto.codigoBarras,
                marca = dto.marca,
                tono = dto.tono,
                stockActual = dto.stockActual,
                stockMinimo = dto.stockMinimo,
                faltante = if (dto.cantidadSugerida > 0) dto.cantidadSugerida else faltanteCalculado
            )
        }
    }
}

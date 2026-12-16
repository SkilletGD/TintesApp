package com.skillet.tintes.feature.sin_surtir.domain.model

data class SinSurtirItem(
    val codigoBarras: String,
    val marca: String,
    val tono: String,
    val stockActual: Int,
    val stockMinimo: Int,
    val faltante: Int
)

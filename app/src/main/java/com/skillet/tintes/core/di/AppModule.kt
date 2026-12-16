package com.skillet.tintes.core.di

import com.skillet.tintes.feature.resurtido.di.resurtidoModule
import com.skillet.tintes.feature.scanner.di.scannerModule
import com.skillet.tintes.feature.sin_surtir.di.sinSurtirModule

val appModules = listOf(
    coreModule,
    scannerModule,
    resurtidoModule,
    sinSurtirModule
)
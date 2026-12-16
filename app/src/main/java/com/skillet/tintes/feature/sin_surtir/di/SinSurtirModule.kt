package com.skillet.tintes.feature.sin_surtir.di

import com.skillet.tintes.feature.sin_surtir.data.repository.SinSurtirRepositoryImpl
import com.skillet.tintes.feature.sin_surtir.domain.repository.SinSurtirRepository
import com.skillet.tintes.feature.sin_surtir.domain.usecase.ObtenerProductosSinSurtirUseCase
import com.skillet.tintes.feature.sin_surtir.presentation.SinSurtirViewModel
import org.koin.androidx.viewmodel.dsl.viewModel
import org.koin.dsl.module

val sinSurtirModule = module {
    single<SinSurtirRepository> { SinSurtirRepositoryImpl(get()) }
    factory { ObtenerProductosSinSurtirUseCase(get()) }
    viewModel { SinSurtirViewModel(get()) }
}

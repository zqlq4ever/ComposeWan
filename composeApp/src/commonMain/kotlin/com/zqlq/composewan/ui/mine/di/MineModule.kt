package com.zqlq.composewan.ui.mine.di

import com.zqlq.composewan.ui.mine.usecase.MineUseCase
import com.zqlq.composewan.ui.mine.viewmodel.MineViewModel
import org.koin.core.module.Module
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

/** 「我的」页 Koin Module。 */
val mineModule: Module =
    module {
        single { MineUseCase(repository = get()) }
        viewModel { MineViewModel(useCase = get()) }
    }

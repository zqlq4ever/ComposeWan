package com.zqlq.composewan.ui.account.di

import com.zqlq.composewan.ui.account.model.AccountSource
import com.zqlq.composewan.ui.account.usecase.AccountUseCase
import com.zqlq.composewan.ui.account.viewmodel.AccountViewModel
import org.koin.core.module.Module
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

/** 积分中心 / 消息中心 Koin Module。 */
val accountModule: Module =
    module {
        single { AccountUseCase(repository = get()) }
        viewModel { params ->
            AccountViewModel(
                source = params.get<AccountSource>(),
                useCase = get(),
            )
        }
    }

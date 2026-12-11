package com.zqlq.composewan.ui.publish.di

import com.zqlq.composewan.ui.publish.model.SharePageArgs
import com.zqlq.composewan.ui.publish.usecase.PublishUseCase
import com.zqlq.composewan.ui.publish.viewmodel.PublishViewModel
import org.koin.core.module.Module
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

/** 内容产出（我的分享 / 分享人主页）Koin Module。 */
val publishModule: Module =
    module {
        single { PublishUseCase(repository = get()) }
        viewModel { params ->
            PublishViewModel(
                args = params.get<SharePageArgs>(),
                useCase = get(),
            )
        }
    }

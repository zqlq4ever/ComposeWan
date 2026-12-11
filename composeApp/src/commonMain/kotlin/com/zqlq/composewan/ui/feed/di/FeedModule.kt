package com.zqlq.composewan.ui.feed.di

import com.zqlq.composewan.ui.feed.model.FeedSource
import com.zqlq.composewan.ui.feed.usecase.FeedUseCase
import com.zqlq.composewan.ui.feed.viewmodel.FeedViewModel
import org.koin.core.module.Module
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

/** 通用文章流 Koin Module。 */
val feedModule: Module =
    module {
        single { FeedUseCase(repository = get()) }
        viewModel { params ->
            FeedViewModel(
                source = params.get<FeedSource>(),
                useCase = get(),
            )
        }
    }

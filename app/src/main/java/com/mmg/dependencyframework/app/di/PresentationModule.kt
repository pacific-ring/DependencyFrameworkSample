package com.mmg.dependencyframework.app.di

import com.mmg.dependencyframework.presentation.viewmodel.PostInfoViewModel
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

val presentationModule = module {
    viewModel{ PostInfoViewModel(get()) }
}
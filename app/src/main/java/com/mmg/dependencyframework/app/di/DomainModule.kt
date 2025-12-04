package com.mmg.dependencyframework.app.di

import com.mmg.dependencyframework.domain.usecase.GetPostUseCase
import org.koin.dsl.module

val domainModule = module {
    factory { GetPostUseCase(get()) }
}
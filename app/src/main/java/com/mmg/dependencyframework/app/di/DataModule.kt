package com.mmg.dependencyframework.app.di

import com.mmg.dependencyframework.data.datasource.remote.PostDataSourceProvider
import com.mmg.dependencyframework.data.datasource.remote.PostDataSourceProviderImpl
import com.mmg.dependencyframework.data.repository.PostServiceRepositoryImpl
import com.mmg.dependencyframework.domain.repository.PostServiceRepository
import org.koin.dsl.module

val dataModule = module {
    single<PostDataSourceProvider> { PostDataSourceProviderImpl(get()) }
    single<PostServiceRepository> { PostServiceRepositoryImpl(get()) }
}
package com.mmg.dependencyframework.app

import android.app.Application
import com.mmg.dependencyframework.app.di.dataModule
import com.mmg.dependencyframework.app.di.domainModule
import com.mmg.dependencyframework.app.di.networkModule
import com.mmg.dependencyframework.app.di.presentationModule
import org.koin.android.ext.koin.androidContext
import org.koin.android.ext.koin.androidLogger
import org.koin.core.context.GlobalContext.startKoin

class DataFrameworkApplication : Application() {

    override fun onCreate() {
        super.onCreate()

        startKoin {
            androidLogger()
            androidContext(this@DataFrameworkApplication)
            modules(
                listOf(
                    networkModule,
                    domainModule,
                    dataModule,
                    presentationModule,
                )
            )
        }
    }
}
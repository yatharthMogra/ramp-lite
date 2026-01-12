package com.ramppay.lite

import android.app.Application
import androidx.work.Configuration
import com.ramppay.lite.di.AppContainer
import com.ramppay.lite.worker.SyncWorkerFactory

class App : Application(), Configuration.Provider {
    lateinit var appContainer: AppContainer

    override fun onCreate() {
        super.onCreate()
        appContainer = AppContainer(this)
    }

    override val workManagerConfiguration: Configuration
        get() = Configuration.Builder()
            .setWorkerFactory(SyncWorkerFactory(appContainer.budgetRepository))
            .build()
}

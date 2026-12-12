package com.jeyssonperez.fittrackgym

import android.app.Application
import com.jeyssonperez.fittrackgym.di.AppContainer
import com.jeyssonperez.fittrackgym.di.ViewModelFactory

class FitTrackApp : Application() {
    lateinit var container: AppContainer
        private set

    lateinit var viewModelFactory: ViewModelFactory
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
        viewModelFactory = ViewModelFactory(container)
        container.syncScheduler.programarSincronizacionPeriodica()
    }
}

package com.ghostorchestrator

import android.app.Application
import timber.log.Timber

class GhostApp : Application() {
    override fun onCreate() {
        super.onCreate()
        Timber.plant(Timber.DebugTree())
    }
}

package com.humnan.clonebox

import android.app.Application
import android.content.Context
import com.humnan.clonebox.virtual.BlackBoxEngineImpl
import com.humnan.clonebox.virtual.VirtualEngine
import dagger.hilt.android.HiltAndroidApp
import javax.inject.Inject

@HiltAndroidApp
class CloneBoxApp : Application() {

    @Inject
    lateinit var virtualEngine: VirtualEngine

    override fun attachBaseContext(base: Context) {
        super.attachBaseContext(base)
        BlackBoxEngineImpl(base).attachBaseContext(base)
    }

    override fun onCreate() {
        super.onCreate()
        virtualEngine.initialize(this)
    }
}

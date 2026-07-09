package com.felipeacaceres.mplicitaciones

import android.app.Application
import com.felipeacaceres.mplicitaciones.ui.common.AppContainer

class MPApplication : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }
}

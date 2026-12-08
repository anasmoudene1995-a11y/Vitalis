package com.vitalis

import android.app.Application
import com.vitalis.di.AppContainer

class VitalisApp : Application() {

    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }
}

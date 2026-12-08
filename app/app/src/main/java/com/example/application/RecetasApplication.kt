package com.example.application

import android.app.Application
import com.example.application.di.AppContainer

class RecetasApplication : Application() {

    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }
}

package com.surya.nutrisport.android

import android.app.Application
import com.nutrisport.di.androidModule
import com.nutrisport.di.initializeKoin
import org.koin.android.ext.koin.androidContext

class NutrisportApplication : Application() {
    override fun onCreate() {
        initializeKoin {
            androidContext(androidContext = this@NutrisportApplication)
            modules(modules = androidModule)
        }
        super.onCreate()
    }
}
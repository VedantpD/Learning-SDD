package com.example.myexpense

import android.app.Application
import com.example.myexpense.di.appModules
import org.koin.android.ext.koin.androidContext
import org.koin.core.context.startKoin

class MyExpenseApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        startKoin {
            androidContext(this@MyExpenseApplication)
            modules(appModules)
        }
    }
}
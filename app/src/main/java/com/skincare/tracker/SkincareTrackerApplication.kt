package com.skincare.tracker

import android.app.Application
import com.skincare.tracker.data.AppContainer

class SkincareTrackerApplication : Application() {
    lateinit var container: AppContainer

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }
}

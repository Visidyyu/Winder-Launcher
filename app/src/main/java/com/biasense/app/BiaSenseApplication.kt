package com.biasense.app

import android.app.Application
import com.biasense.app.service.OptimizationService

class BiaSenseApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        OptimizationService.createNotificationChannel(this)
    }
}

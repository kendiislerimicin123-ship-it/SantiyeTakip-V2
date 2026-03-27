package com.santiye.takip

import android.app.Application
import com.santiye.takip.presentation.NotificationHelper
import dagger.hilt.android.HiltAndroidApp

@HiltAndroidApp
class SantiyeApp : Application() {
    override fun onCreate() {
        super.onCreate()
        NotificationHelper.createNotificationChannel(this)
    }
}
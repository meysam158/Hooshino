package com.aibuddy.app

import android.app.Application
import android.app.NotificationChannel
import android.app.NotificationManager
import android.os.Build
import com.aibuddy.app.data.local.AiBuddyDatabase
import com.aibuddy.app.data.local.UserPreferencesRepository
import com.aibuddy.app.data.repository.AiLabRepository
import com.aibuddy.app.data.repository.GamificationRepository

class AiBuddyApplication : Application() {
    val database by lazy { AiBuddyDatabase.getInstance(this) }
    val prefsRepository by lazy { UserPreferencesRepository(this) }
    val gamificationRepository by lazy {
        GamificationRepository(database.lessonProgressDao(), prefsRepository)
    }
    val aiLabRepository by lazy { AiLabRepository() }

    override fun onCreate() {
        super.onCreate()
        createNotificationChannel()
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                getString(R.string.notification_channel_id),
                getString(R.string.notification_channel_name),
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = getString(R.string.notification_channel_desc)
            }
            val manager = getSystemService(NotificationManager::class.java)
            manager?.createNotificationChannel(channel)
        }
    }
}

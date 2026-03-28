package com.sports.premium.bet

import android.app.Application
import android.app.NotificationManager
import android.content.Context
import com.onesignal.OneSignal
import me.leolin.shortcutbadger.ShortcutBadger

class WinlineApp : Application() {
    override fun onCreate() {
        super.onCreate()
        OneSignal.initWithContext(this, "816e7e12-9407-40ca-9346-89dad6eb8a74")
        clearAllNotifications()
    }

    private fun clearAllNotifications() {
        try {
            val notificationManager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            notificationManager.cancelAll()
            ShortcutBadger.removeCount(this)
        } catch (_: Exception) { }
    }
}

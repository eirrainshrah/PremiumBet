package com.sports.premium.bet.util

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.appcompat.app.AlertDialog
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat

object NotificationPermissionManager {

    private const val REQUEST_CODE = 1001

    fun showPrePermissionDialog(activity: Activity) {
        val dialog = AlertDialog.Builder(activity)
            .setTitle("Включите уведомления 🔔")
            .setMessage(
                "Получайте важные обновления и события.\n\n" +
                "Также включите \"Показывать значки уведомлений\", " +
                "чтобы видеть количество новых уведомлений на иконке приложения."
            )
            .setPositiveButton("Включить") { _, _ ->
                handlePermissionFlow(activity)
            }
            .setNegativeButton("Не сейчас", null)
            .create()

        dialog.setCancelable(false)
        dialog.setCanceledOnTouchOutside(false)
        dialog.show()
    }

    private fun handlePermissionFlow(activity: Activity) {
        when {
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU -> {
                if (ContextCompat.checkSelfPermission(
                        activity,
                        Manifest.permission.POST_NOTIFICATIONS
                    ) == PackageManager.PERMISSION_GRANTED
                ) {
                    openNotificationSettings(activity)
                } else {
                    ActivityCompat.requestPermissions(
                        activity,
                        arrayOf(Manifest.permission.POST_NOTIFICATIONS),
                        REQUEST_CODE
                    )
                }
            }
            else -> {
                openNotificationSettings(activity)
            }
        }
    }

    fun onRequestPermissionsResult(
        activity: Activity,
        requestCode: Int,
        grantResults: IntArray
    ) {
        if (requestCode == REQUEST_CODE) {
            openNotificationSettings(activity)
        }
    }

    private fun openNotificationSettings(activity: Activity) {
        try {
            val intent = Intent().apply {
                when {
                    Build.VERSION.SDK_INT >= Build.VERSION_CODES.O -> {
                        action = Settings.ACTION_APP_NOTIFICATION_SETTINGS
                        putExtra(Settings.EXTRA_APP_PACKAGE, activity.packageName)
                    }
                    else -> {
                        action = Settings.ACTION_APPLICATION_DETAILS_SETTINGS
                        data = Uri.parse("package:${activity.packageName}")
                    }
                }
            }
            activity.startActivity(intent)
        } catch (e: Exception) {
            val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                data = Uri.parse("package:${activity.packageName}")
            }
            activity.startActivity(intent)
        }
    }
}

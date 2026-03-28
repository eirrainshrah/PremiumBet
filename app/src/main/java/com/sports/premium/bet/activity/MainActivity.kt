package com.sports.premium.bet.activity

import android.app.NotificationManager
import android.content.Context
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import androidx.activity.OnBackPressedCallback
import androidx.appcompat.app.AppCompatActivity
import androidx.navigation.fragment.NavHostFragment
import com.sports.premium.bet.R
import com.sports.premium.bet.databinding.ActivityMainBinding
import com.sports.premium.bet.util.DataVault
import com.sports.premium.bet.util.NotificationPermissionManager

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private val handler = Handler(Looper.getMainLooper())
    private val vault by lazy { DataVault(this) }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        clearAllNotifications()

        val navHostFragment =
            supportFragmentManager.findFragmentById(R.id.navHostFragment) as NavHostFragment
        val navController = navHostFragment.navController

        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                if (navController.currentDestination?.id == R.id.homeFragment) {
                    return
                }
                navController.navigateUp()
            }
        })

        scheduleNotificationDialog()
    }

    private fun clearAllNotifications() {
        try {
            val notificationManager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            notificationManager.cancelAll()
            me.leolin.shortcutbadger.ShortcutBadger.removeCount(this)
        } catch (_: Exception) { }
    }

    override fun onResume() {
        super.onResume()
        clearAllNotifications()
    }

    private fun scheduleNotificationDialog() {
        if (vault.isNotificationDialogShown()) return

        val pushTime = intent.getLongExtra(LoaderActivity.EXTRA_PUSH_TIME, 20L)
        val delayMillis = if (pushTime > 0) pushTime * 1000 else 20000L

        handler.postDelayed({
            if (!isFinishing && !isDestroyed) {
                vault.setNotificationDialogShown()
                NotificationPermissionManager.showPrePermissionDialog(this)
            }
        }, delayMillis)
    }

    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        NotificationPermissionManager.onRequestPermissionsResult(this, requestCode, grantResults)
    }

    override fun onDestroy() {
        handler.removeCallbacksAndMessages(null)
        super.onDestroy()
    }
}

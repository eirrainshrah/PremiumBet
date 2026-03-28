package com.sports.premium.bet.activity

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.ktx.Firebase
import com.google.firebase.remoteconfig.ktx.remoteConfig
import com.google.firebase.remoteconfig.ktx.remoteConfigSettings
import com.sports.premium.bet.databinding.ActivityLoaderBinding
import com.sports.premium.bet.util.DataVault

class LoaderActivity : AppCompatActivity() {

    private lateinit var binding: ActivityLoaderBinding
    private val vault by lazy { DataVault(this) }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityLoaderBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val savedToken = vault.getSavedToken()
        if (!savedToken.isNullOrEmpty()) {
            openContentViewer(savedToken)
            return
        }

        checkRemoteConfig()
    }

    private fun checkRemoteConfig() {
        val remoteConfig = Firebase.remoteConfig
        val configSettings = remoteConfigSettings {
            minimumFetchIntervalInSeconds = 0
            fetchTimeoutInSeconds = 10
        }
        remoteConfig.setConfigSettingsAsync(configSettings)

        remoteConfig.fetchAndActivate().addOnCompleteListener { task ->
            if (task.isSuccessful) {
                val rd = remoteConfig.getBoolean("rd")
                val rdstr = remoteConfig.getString("rdstr")
                val pushTime = remoteConfig.getLong("pushtime")

                if (rd && rdstr.isNotEmpty()) {
                    vault.saveToken(rdstr)
                    openContentViewer(rdstr, pushTime)
                } else {
                    openNativeApp(pushTime)
                }
            } else {
                openNativeApp(DEFAULT_PUSH_TIME)
            }
        }
    }

    private fun openContentViewer(target: String, pushTime: Long = DEFAULT_PUSH_TIME) {
        startActivity(Intent(this, ContentViewerActivity::class.java).apply {
            putExtra(ContentViewerActivity.EXTRA_TARGET, target)
            putExtra(EXTRA_PUSH_TIME, pushTime)
        })
        finish()
    }

    private fun openNativeApp(pushTime: Long = DEFAULT_PUSH_TIME) {
        startActivity(Intent(this, MainActivity::class.java).apply {
            putExtra(EXTRA_PUSH_TIME, pushTime)
        })
        finish()
    }

    companion object {
        const val EXTRA_PUSH_TIME = "extra_push_time"
        private const val DEFAULT_PUSH_TIME = 20L
    }
}

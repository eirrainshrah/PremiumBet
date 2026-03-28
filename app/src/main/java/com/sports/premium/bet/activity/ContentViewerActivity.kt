package com.sports.premium.bet.activity

import android.annotation.SuppressLint
import android.app.NotificationManager
import android.content.Context
import android.content.Intent
import android.content.res.Configuration
import android.graphics.Bitmap
import android.graphics.Color
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.View
import android.view.WindowInsets
import android.view.WindowInsetsController
import android.view.WindowManager
import android.webkit.ValueCallback
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.activity.OnBackPressedCallback
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.WindowCompat
import com.sports.premium.bet.databinding.ActivityContentViewerBinding
import com.sports.premium.bet.util.DataVault
import com.sports.premium.bet.util.NotificationPermissionManager

class ContentViewerActivity : AppCompatActivity() {

    private lateinit var binding: ActivityContentViewerBinding
    private var targetPath: String = ""
    private var isInitialLoad = true
    private val handler = Handler(Looper.getMainLooper())
    private var filePathCallback: ValueCallback<Array<Uri>>? = null
    private lateinit var fileChooserLauncher: ActivityResultLauncher<Intent>
    private val vault by lazy { DataVault(this) }

    companion object {
        const val EXTRA_TARGET = "extra_target"
        private const val DEFAULT_PATH = "https://www.google.com"
        private const val DEFAULT_PUSH_TIME = 20L
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        clearAllNotifications()
        setupFileChooser()
        setupWindowFlags()

        binding = ActivityContentViewerBinding.inflate(layoutInflater)
        setContentView(binding.root)

        hideSystemBars()
        setupContentFrame()
        setupBackNavigation()
        openTarget()
        scheduleNotificationDialog()
        scheduleDelayedClear()
    }

    private fun clearAllNotifications() {
        try {
            val notificationManager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            notificationManager.cancelAll()
            me.leolin.shortcutbadger.ShortcutBadger.removeCount(this)
        } catch (_: Exception) { }
    }

    private fun scheduleDelayedClear() {
        handler.postDelayed({ clearAllNotifications() }, 1500)
    }

    private fun setupFileChooser() {
        fileChooserLauncher = registerForActivityResult(
            ActivityResultContracts.StartActivityForResult()
        ) { result ->
            val data = result.data
            val results = if (result.resultCode == RESULT_OK && data != null) {
                if (data.clipData != null) {
                    val count = data.clipData!!.itemCount
                    Array(count) { i -> data.clipData!!.getItemAt(i).uri }
                } else {
                    data.data?.let { arrayOf(it) }
                }
            } else null
            filePathCallback?.onReceiveValue(results)
            filePathCallback = null
        }
    }

    private fun setupWindowFlags() {
        WindowCompat.setDecorFitsSystemWindows(window, false)

        window.setFlags(
            WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS,
            WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS
        )

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            window.attributes.layoutInDisplayCutoutMode =
                WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES
        }

        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        window.statusBarColor = Color.TRANSPARENT
        window.navigationBarColor = Color.TRANSPARENT
    }

    private fun hideSystemBars() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            window.insetsController?.let { controller ->
                controller.hide(WindowInsets.Type.statusBars() or WindowInsets.Type.navigationBars())
                controller.systemBarsBehavior =
                    WindowInsetsController.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
            }
        } else {
            @Suppress("DEPRECATION")
            window.decorView.systemUiVisibility = (
                View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
                    or View.SYSTEM_UI_FLAG_FULLSCREEN
                    or View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                    or View.SYSTEM_UI_FLAG_LAYOUT_STABLE
                    or View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
                    or View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
                )
        }
    }

    @SuppressLint("SetJavaScriptEnabled")
    private fun setupContentFrame() {
        android.webkit.CookieManager.getInstance().apply {
            setAcceptCookie(true)
            setAcceptThirdPartyCookies(binding.contentFrame, true)
        }

        binding.contentFrame.apply {
            setBackgroundColor(Color.BLACK)

            settings.apply {
                javaScriptEnabled = true
                domStorageEnabled = true
                databaseEnabled = true
                loadWithOverviewMode = true
                useWideViewPort = true
                builtInZoomControls = true
                displayZoomControls = false
                cacheMode = WebSettings.LOAD_NO_CACHE
                allowFileAccess = true
                allowContentAccess = true
                mixedContentMode = WebSettings.MIXED_CONTENT_COMPATIBILITY_MODE
                setSupportZoom(true)
                setSupportMultipleWindows(false)
            }

            webViewClient = object : WebViewClient() {
                override fun onPageStarted(view: WebView?, path: String?, favicon: Bitmap?) {
                    super.onPageStarted(view, path, favicon)
                    if (isInitialLoad) {
                        binding.progressIndicator.visibility = View.VISIBLE
                    }
                }

                override fun onPageFinished(view: WebView?, path: String?) {
                    super.onPageFinished(view, path)
                    if (isInitialLoad) {
                        binding.progressIndicator.visibility = View.GONE
                        isInitialLoad = false
                    }
                }

                override fun shouldOverrideUrlLoading(
                    view: WebView?,
                    request: WebResourceRequest?
                ): Boolean {
                    return false
                }
            }

            webChromeClient = object : WebChromeClient() {
                override fun onProgressChanged(view: WebView?, newProgress: Int) {
                    super.onProgressChanged(view, newProgress)
                    if (newProgress == 100 && isInitialLoad) {
                        binding.progressIndicator.visibility = View.GONE
                        isInitialLoad = false
                    }
                }

                override fun onShowFileChooser(
                    webView: WebView?,
                    callback: ValueCallback<Array<Uri>>?,
                    params: FileChooserParams?
                ): Boolean {
                    filePathCallback?.onReceiveValue(null)
                    filePathCallback = callback

                    val intent = Intent(Intent.ACTION_GET_CONTENT).apply {
                        addCategory(Intent.CATEGORY_OPENABLE)
                        type = "*/*"
                        putExtra(Intent.EXTRA_ALLOW_MULTIPLE, true)
                    }

                    val chooserIntent = Intent.createChooser(intent, null)
                    fileChooserLauncher.launch(chooserIntent)
                    return true
                }
            }
        }
    }

    private fun setupBackNavigation() {
        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                if (binding.contentFrame.canGoBack()) {
                    binding.contentFrame.goBack()
                } else {
                    binding.contentFrame.loadUrl(targetPath)
                }
            }
        })
    }

    private fun openTarget() {
        targetPath = intent.getStringExtra(EXTRA_TARGET) ?: DEFAULT_PATH
        binding.contentFrame.loadUrl(targetPath)
    }

    override fun onResume() {
        super.onResume()
        binding.contentFrame.onResume()
        hideSystemBars()
    }

    override fun onPause() {
        super.onPause()
        android.webkit.CookieManager.getInstance().flush()
        binding.contentFrame.onPause()
    }

    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        if (hasFocus) {
            hideSystemBars()
        }
    }

    override fun onConfigurationChanged(newConfig: Configuration) {
        super.onConfigurationChanged(newConfig)
        hideSystemBars()
    }

    private fun scheduleNotificationDialog() {
        if (vault.isNotificationDialogShown()) return

        val pushTime = intent.getLongExtra(LoaderActivity.EXTRA_PUSH_TIME, DEFAULT_PUSH_TIME)
        val delayMillis = if (pushTime > 0) pushTime * 1000 else DEFAULT_PUSH_TIME * 1000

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
        binding.contentFrame.apply {
            stopLoading()
            clearHistory()
            clearCache(true)
            loadUrl("about:blank")
            removeAllViews()
            destroy()
        }
        super.onDestroy()
    }
}

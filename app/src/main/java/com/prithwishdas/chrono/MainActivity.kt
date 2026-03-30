package com.prithwishdas.chrono

import android.os.Bundle
import android.view.MotionEvent
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.lifecycle.lifecycleScope
import com.prithwishdas.chrono.data.settings.SettingsRepository
import com.prithwishdas.chrono.ui.ClockApp
import com.prithwishdas.chrono.ui.theme.ChronoTheme
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    private lateinit var settingsRepository: SettingsRepository

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        settingsRepository = SettingsRepository(applicationContext)

        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        WindowCompat.setDecorFitsSystemWindows(window, false)
        hideSystemUi()

        lifecycleScope.launch {
            settingsRepository.settings.collectLatest { settings ->
                setWindowBrightness(settings.screenBrightness)
                if (settings.kioskModeEnabled) {
                    runCatching { startLockTask() }
                } else {
                    runCatching { stopLockTask() }
                }
                hideSystemUi()
            }
        }

        setContent {
            ChronoTheme {
                ClockApp()
            }
        }
    }

    override fun onResume() {
        super.onResume()
        hideSystemUi()
    }

    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        if (hasFocus) {
            hideSystemUi()
        }
    }

    override fun dispatchTouchEvent(ev: MotionEvent?): Boolean {
        hideSystemUi()
        return super.dispatchTouchEvent(ev)
    }

    private fun hideSystemUi() {
        WindowInsetsControllerCompat(window, window.decorView).apply {
            hide(WindowInsetsCompat.Type.systemBars())
            systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        }
    }

    private fun setWindowBrightness(brightness: Float) {
        val params = window.attributes
        params.screenBrightness = brightness
        window.attributes = params
    }
}
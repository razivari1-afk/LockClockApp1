package com.example.lockclock

import android.app.KeyguardManager
import android.os.Build
import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.lifecycle.lifecycleScope
import com.example.lockclock.time.ScreenTimeController
import com.example.lockclock.ui.ClockScreen

class MainActivity : ComponentActivity() {

    private lateinit var timeController: ScreenTimeController
    private var showSecondsState = mutableStateOf(false)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        configureLockScreenFlags()
        timeController = ScreenTimeController(applicationContext, lifecycleScope)

        setContent {
            val uiState by timeController.state.collectAsState()
            var seconds by remember { showSecondsState }

            ClockScreen(
                state = uiState,
                onToggleSeconds = {
                    seconds = !seconds
                    timeController.start(showSeconds = seconds)
                }
            )
        }
    }

    override fun onStart() {
        super.onStart()
        timeController.start(showSeconds = showSecondsState.value)
    }

    override fun onStop() {
        timeController.stop()
        super.onStop()
    }

    private fun configureLockScreenFlags() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O_MR1) {
            setShowWhenLocked(true)
        } else {
            @Suppress("DEPRECATION")
            window.addFlags(WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED)
        }
    }

    fun requestDismissKeyguard() {
        val km = getSystemService(KeyguardManager::class.java)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            km?.requestDismissKeyguard(this, null)
        }
    }
}

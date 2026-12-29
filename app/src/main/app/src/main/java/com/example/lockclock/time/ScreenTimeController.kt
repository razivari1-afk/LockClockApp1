package com.example.lockclock.time

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import androidx.core.content.ContextCompat
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class ClockUiState(
    val formattedTime: String = "",
    val formattedDate: String = "",
    val isSecondsEnabled: Boolean = false
)

class ScreenTimeController(
    private val context: Context,
    private val scope: CoroutineScope
) {
    private val _state = MutableStateFlow(ClockUiState())
    val state: StateFlow<ClockUiState> = _state

    private var secondsJob: Job? = null
    private var isRegistered = false
    private var showSeconds = false

    private val receiver = object : BroadcastReceiver() {
        override fun onReceive(ctx: Context?, intent: Intent?) {
            when (intent?.action) {
                Intent.ACTION_TIME_TICK,
                Intent.ACTION_TIME_CHANGED,
                Intent.ACTION_DATE_CHANGED -> refreshTime()

                Intent.ACTION_SCREEN_OFF -> stopSecondsTicker()
                Intent.ACTION_USER_PRESENT -> if (showSeconds) startSecondsTicker()
            }
        }
    }

    fun start(showSeconds: Boolean = false) {
        this.showSeconds = showSeconds
        refreshTime()
        registerReceiverIfNeeded()
        if (showSeconds) startSecondsTicker() else stopSecondsTicker()
    }

    fun stop() {
        stopSecondsTicker()
        unregisterReceiverIfNeeded()
    }

    private fun refreshTime() {
        val now = Date()
        val pattern = if (showSeconds) "HH:mm:ss" else "HH:mm"
        val timeFmt = SimpleDateFormat(pattern, Locale.getDefault())
        val dateFmt = SimpleDateFormat("EEE, d MMM", Locale.getDefault())
        _state.value = ClockUiState(
            formattedTime = timeFmt.format(now),
            formattedDate = dateFmt.format(now),
            isSecondsEnabled = showSeconds
        )
    }

    private fun startSecondsTicker() {
        if (secondsJob?.isActive == true) return
        secondsJob = scope.launch {
            while (isActive) {
                refreshTime()
                delay(1_000L)
            }
        }
    }

    private fun stopSecondsTicker() {
        secondsJob?.cancel()
        secondsJob = null
    }

    private fun registerReceiverIfNeeded() {
        if (isRegistered) return
        val filter = IntentFilter().apply {
            addAction(Intent.ACTION_TIME_TICK)
            addAction(Intent.ACTION_TIME_CHANGED)
            addAction(Intent.ACTION_DATE_CHANGED)
            addAction(Intent.ACTION_SCREEN_OFF)
            addAction(Intent.ACTION_USER_PRESENT)
        }
        ContextCompat.registerReceiver(
            context,
            receiver,
            filter,
            ContextCompat.RECEIVER_NOT_EXPORTED
        )
        isRegistered = true
    }

    private fun unregisterReceiverIfNeeded() {
        if (!isRegistered) return
        context.unregisterReceiver(receiver)
        isRegistered = false
    }
}

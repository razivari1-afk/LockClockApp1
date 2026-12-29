package com.example.lockclock.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.lockclock.time.ClockUiState

@Composable
fun ClockScreen(
    state: ClockUiState,
    onToggleSeconds: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = state.formattedTime,
            color = Color.White,
            fontSize = 64.sp,
            fontWeight = FontWeight.Light
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = state.formattedDate,
            color = Color(0xFFB0B0B0),
            fontSize = 18.sp
        )
        Spacer(modifier = Modifier.height(32.dp))
        Button(onClick = onToggleSeconds) {
            Text(if (state.isSecondsEnabled) "إخفاء الثواني" else "إظهار الثواني")
        }
    }
}

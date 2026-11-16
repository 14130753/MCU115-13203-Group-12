package com.example.hw7

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.example.hw7.ui.theme.Hw7Theme
import java.util.Locale

/**
 * 主畫面 (MainActivity)
 * 提供專注計時介面，並透過動態註冊 BroadcastReceiver 監聽 TimerService 發送的計時更新廣播。
 */
class MainActivity : ComponentActivity() {

    private var remainingSeconds by mutableIntStateOf(0)
    private var isRunning by mutableStateOf(false)

    // 動態廣播接收器 (Dynamic BroadcastReceiver)
    private val timerReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            if (intent?.action == TimerService.ACTION_TIMER_UPDATE) {
                remainingSeconds = intent.getIntExtra(TimerService.EXTRA_REMAINING_SECONDS, 0)
                isRunning = intent.getBooleanExtra(TimerService.EXTRA_IS_RUNNING, false)
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            Hw7Theme {
                PomodoroScreen(
                    remainingSeconds = remainingSeconds,
                    isRunning = isRunning,
                    onStartFocus = { startFocusTimer() },
                    onStopFocus = { stopFocusTimer() }
                )
            }
        }
    }

    override fun onStart() {
        super.onStart()
        // 動態註冊廣播接收器 (Dynamic BroadcastReceiver)
        val filter = IntentFilter(TimerService.ACTION_TIMER_UPDATE)
        ContextCompat.registerReceiver(
            this,
            timerReceiver,
            filter,
            ContextCompat.RECEIVER_EXPORTED
        )
    }

    override fun onStop() {
        super.onStop()
        try {
            unregisterReceiver(timerReceiver)
        } catch (e: Exception) {
            // Receiver already unregistered
        }
    }

    private fun startFocusTimer() {
        val serviceIntent = Intent(this, TimerService::class.java).apply {
            putExtra(TimerService.EXTRA_DURATION, 25 * 60) // 25 分鐘
        }
        startService(serviceIntent)
        isRunning = true
    }

    private fun stopFocusTimer() {
        val serviceIntent = Intent(this, TimerService::class.java).apply {
            action = TimerService.ACTION_STOP
        }
        startService(serviceIntent)
        isRunning = false
        remainingSeconds = 0
    }
}

@Composable
fun PomodoroScreen(
    remainingSeconds: Int,
    isRunning: Boolean,
    onStartFocus: () -> Unit,
    onStopFocus: () -> Unit
) {
    val formattedTime = if (remainingSeconds > 0) {
        val mins = remainingSeconds / 60
        val secs = remainingSeconds % 60
        String.format(Locale.getDefault(), "%02d:%02d", mins, secs)
    } else {
        "00:00"
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = Color.White
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 24.dp, vertical = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // 頂部標題與狀態資訊
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.padding(top = 16.dp)
            ) {
                Text(
                    text = "Smart Pomodoro Focus Timer",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF212121)
                )

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = if (isRunning) "Focusing..." else "Ready to Focus",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = if (isRunning) Color(0xFFE53935) else Color(0xFF4CAF50)
                )
            }

            // 中間倒數計時卡片
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(200.dp),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                border = BorderStroke(1.5.dp, Color(0xFFFF8A80)),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = formattedTime,
                            fontSize = 54.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFFE53935)
                        )

                        Spacer(modifier = Modifier.height(4.dp))

                        Text(
                            text = "Remaining Time",
                            fontSize = 13.sp,
                            color = Color(0xFF757575)
                        )
                    }
                }
            }

            // 底部控制按鈕區
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 24.dp),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Button(
                    onClick = onStartFocus,
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFE53935))
                ) {
                    Text(
                        text = "Start Focus",
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp
                    )
                }

                OutlinedButton(
                    onClick = onStopFocus,
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, Color(0xFFCCCCCC)),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFF616161))
                ) {
                    Text(
                        text = "STOP",
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp
                    )
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun PomodoroScreenReadyPreview() {
    Hw7Theme {
        PomodoroScreen(
            remainingSeconds = 0,
            isRunning = false,
            onStartFocus = {},
            onStopFocus = {}
        )
    }
}

@Preview(showBackground = true)
@Composable
fun PomodoroScreenRunningPreview() {
    Hw7Theme {
        PomodoroScreen(
            remainingSeconds = 1495, // 24:55
            isRunning = true,
            onStartFocus = {},
            onStopFocus = {}
        )
    }
}

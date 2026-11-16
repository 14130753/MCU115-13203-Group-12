package com.example.hw7

import android.app.Service
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.IBinder
import android.widget.Toast
import androidx.core.content.ContextCompat

/**
 * 計時服務 (TimerService)
 * 在背景執行倒數計時，即使 MainActivity 關閉也能持續運行。
 * 使用 START_NOT_STICKY 並在背景 Thread 進行倒數。
 */
class TimerService : Service() {

    companion object {
        const val ACTION_STOP = "com.example.hw7.ACTION_STOP"
        const val ACTION_TIMER_UPDATE = "com.example.hw7.TIMER_UPDATE"
        const val EXTRA_REMAINING_SECONDS = "REMAINING_SECONDS"
        const val EXTRA_IS_RUNNING = "IS_RUNNING"
        const val EXTRA_DURATION = "DURATION"
        
        // 預設 25 分鐘 (1500 秒)
        const val DEFAULT_DURATION_SECONDS = 25 * 60
    }

    @Volatile
    private var isRunning = false
    @Volatile
    private var remainingSeconds = DEFAULT_DURATION_SECONDS
    private var timerThread: Thread? = null

    // 系統廣播接收器 (動態註冊)：監聽螢幕開啟與耳機拔插
    private val systemReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            when (intent?.action) {
                Intent.ACTION_SCREEN_ON -> {
                    if (isRunning) {
                        val minsRemaining = (remainingSeconds + 59) / 60
                        Toast.makeText(
                            context,
                            "Focus Reminder: $minsRemaining mins remaining!",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                }
                Intent.ACTION_HEADSET_PLUG -> {
                    val state = intent.getIntExtra("state", -1)
                    if (state == 0) {
                        // 耳機拔出
                        Toast.makeText(context, "耳機已拔除，暫停音效提醒", Toast.LENGTH_SHORT).show()
                    } else if (state == 1) {
                        // 耳機插入
                        Toast.makeText(context, "耳機已插入，恢復專注音效", Toast.LENGTH_SHORT).show()
                    }
                }
            }
        }
    }

    override fun onCreate() {
        super.onCreate()
        // 動態註冊系統廣播接收器
        val filter = IntentFilter().apply {
            addAction(Intent.ACTION_SCREEN_ON)
            addAction(Intent.ACTION_HEADSET_PLUG)
        }
        ContextCompat.registerReceiver(
            this,
            systemReceiver,
            filter,
            ContextCompat.RECEIVER_EXPORTED
        )
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        val action = intent?.action
        if (action == ACTION_STOP) {
            stopTimer()
            stopSelf()
            return START_NOT_STICKY
        }

        val duration = intent?.getIntExtra(EXTRA_DURATION, DEFAULT_DURATION_SECONDS) ?: DEFAULT_DURATION_SECONDS
        startTimer(duration)

        return START_NOT_STICKY
    }

    private fun startTimer(durationSeconds: Int) {
        stopTimer()

        remainingSeconds = durationSeconds
        isRunning = true

        // 發送初次狀態廣播
        sendTimerBroadcast()

        // 啟動背景倒數執行緒 (Thread)
        timerThread = Thread {
            try {
                while (isRunning && remainingSeconds > 0) {
                    Thread.sleep(1000)
                    if (!isRunning) break

                    remainingSeconds--
                    sendTimerBroadcast()

                    if (remainingSeconds <= 0) {
                        isRunning = false
                        // 計時歸零，啟動 FinishActivity 並停止 Service
                        val finishIntent = Intent(this, FinishActivity::class.java).apply {
                            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
                        }
                        startActivity(finishIntent)
                        stopSelf()
                        break
                    }
                }
            } catch (e: InterruptedException) {
                // Thread interrupted
            }
        }.also { it.start() }
    }

    private fun stopTimer() {
        isRunning = false
        timerThread?.interrupt()
        timerThread = null
        sendTimerBroadcast()
    }

    private fun sendTimerBroadcast() {
        val broadcastIntent = Intent(ACTION_TIMER_UPDATE).apply {
            putExtra(EXTRA_REMAINING_SECONDS, remainingSeconds)
            putExtra(EXTRA_IS_RUNNING, isRunning)
        }
        sendBroadcast(broadcastIntent)
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onDestroy() {
        stopTimer()
        try {
            unregisterReceiver(systemReceiver)
        } catch (e: Exception) {
            // Receiver already unregistered
        }
        super.onDestroy()
    }
}

package com.example.hw7

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.widget.Toast

/**
 * 靜態廣播接收器 (Static BroadcastReceiver)
 * 在 AndroidManifest.xml 中登記 BOOT_COMPLETED
 * 裝置開機重啟時會觸發此廣播
 */
class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context?, intent: Intent?) {
        if (intent?.action == Intent.ACTION_BOOT_COMPLETED) {
            Toast.makeText(
                context,
                "裝置已重啟！智慧番茄鐘提醒您開始每日學習課程。",
                Toast.LENGTH_LONG
            ).show()
        }
    }
}

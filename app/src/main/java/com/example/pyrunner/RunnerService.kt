package com.example.pyrunner

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Intent
import android.content.pm.ServiceInfo
import android.os.Build
import android.os.IBinder
import com.chaquo.python.Python
import com.chaquo.python.android.AndroidPlatform

class RunnerService : Service() {

    companion object {
        @Volatile var running = false
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        val url = intent?.getStringExtra("url") ?: return START_NOT_STICKY
        val script = intent.getStringExtra("script") ?: "main.py"
        startAsForeground()
        if (running) {
            Bridge.write("[already running]\n")
            return START_NOT_STICKY
        }
        running = true
        Thread {
            try {
                if (!Python.isStarted()) Python.start(AndroidPlatform(applicationContext))
                val runner = Python.getInstance().getModule("runner")
                runner.callAttr("run", url, script, filesDir.absolutePath)
            } catch (e: Throwable) {
                Bridge.write("[ERROR] ${e.message}\n")
            } finally {
                running = false
                stopForeground(STOP_FOREGROUND_REMOVE)
                stopSelf()
            }
        }.start()
        return START_NOT_STICKY
    }

    private fun startAsForeground() {
        val nm = getSystemService(NotificationManager::class.java)
        if (Build.VERSION.SDK_INT >= 26) {
            nm.createNotificationChannel(
                NotificationChannel("runner", "Runner", NotificationManager.IMPORTANCE_LOW)
            )
        }
        val n = Notification.Builder(this, "runner")
            .setContentTitle("PyRunner")
            .setContentText("Script cholche...")
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setOngoing(true)
            .build()
        if (Build.VERSION.SDK_INT >= 29) {
            startForeground(1, n, ServiceInfo.FOREGROUND_SERVICE_TYPE_DATA_SYNC)
        } else {
            startForeground(1, n)
        }
    }
}

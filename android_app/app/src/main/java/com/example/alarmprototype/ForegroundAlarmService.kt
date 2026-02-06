package com.example.alarmprototype

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.media.MediaPlayer
import android.os.Build
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import androidx.core.app.NotificationCompat

class ForegroundAlarmService : Service() {
    private var fatherNumber: String = ""
    private var dismissed = false
    private var player: MediaPlayer? = null
    private val handler = Handler(Looper.getMainLooper())

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onCreate() {
        super.onCreate()
        createNotificationChannel()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        // handle dismiss action from AlarmActivity
        if (intent?.action == "ACTION_DISMISS") {
            dismiss()
            return START_NOT_STICKY
        }
        fatherNumber = intent?.getStringExtra("fatherNumber") ?: ""
        val notifIntent = Intent(this, MainActivity::class.java)
        val p = PendingIntent.getActivity(this, 0, notifIntent, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
        val n = NotificationCompat.Builder(this, "alarm_channel")
            .setContentTitle("Alarm")
            .setContentText("Ringing...")
            .setSmallIcon(android.R.drawable.ic_lock_idle_alarm)
            .setContentIntent(p)
            .build()
        startForeground(1, n)

        // Launch full-screen alarm UI
        val alarmActivity = Intent(this, AlarmActivity::class.java).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        startActivity(alarmActivity)

        // Play ring1 -> pause -> ring2
        playRingSequence()

        // After rings, wait up to 30s for dismiss; if not dismissed, place call
        handler.postDelayed({
            if (!dismissed) {
                // initiate call
                CallHelper.placeCall(this, fatherNumber)
            }
        }, 30_000)

        return START_NOT_STICKY
    }

    private fun playRingSequence() {
        // placeholder: play built-in alarm sound twice
        player = MediaPlayer.create(this, android.provider.Settings.System.DEFAULT_ALARM_ALERT_URI)
        player?.isLooping = false
        player?.start()
        // After first ring duration (10s approx), play second ring
        handler.postDelayed({
            player?.stop()
            player?.release()
            player = MediaPlayer.create(this, android.provider.Settings.System.DEFAULT_ALARM_ALERT_URI)
            player?.start()
        }, 10_000)
    }

    fun dismiss() {
        dismissed = true
        player?.stop()
        player?.release()
        stopSelf()
    }

    override fun onDestroy() {
        super.onDestroy()
        player?.release()
        handler.removeCallbacksAndMessages(null)
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val ch = NotificationChannel("alarm_channel", "Alarm", NotificationManager.IMPORTANCE_HIGH)
            val nm = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            nm.createNotificationChannel(ch)
        }
    }
}

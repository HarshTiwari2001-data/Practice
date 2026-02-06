package com.example.alarmprototype

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.ServiceConnection
import android.os.Bundle
import android.os.IBinder
import android.widget.Button
import androidx.appcompat.app.AppCompatActivity

class AlarmActivity : AppCompatActivity() {
    private var service: ForegroundAlarmService? = null
    private var bound = false
    private lateinit var btnDismiss: Button

    private val conn = object : ServiceConnection {
        override fun onServiceConnected(name: ComponentName?, binder: IBinder?) {
            // not using binder; we'll send a broadcast or intent instead for simplicity
            bound = true
        }
        override fun onServiceDisconnected(name: ComponentName?) { bound = false }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_alarm)
        btnDismiss = findViewById(R.id.buttonDismiss)
        btnDismiss.setOnClickListener {
            // Send local broadcast / intent to service to dismiss
            val i = Intent(this, ForegroundAlarmService::class.java)
            i.action = "ACTION_DISMISS"
            startService(i)
            finish()
        }
    }
}

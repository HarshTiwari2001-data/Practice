package com.example.alarmprototype

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

class AlarmReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val fatherNumber = intent.getStringExtra("fatherNumber") ?: ""
        val svc = Intent(context, ForegroundAlarmService::class.java)
        svc.putExtra("fatherNumber", fatherNumber)
        context.startForegroundService(svc)
    }
}

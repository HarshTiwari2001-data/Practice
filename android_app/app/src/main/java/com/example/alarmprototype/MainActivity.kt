package com.example.alarmprototype

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import android.content.pm.PackageManager
import android.Manifest
import java.util.*

class MainActivity : AppCompatActivity() {
    private lateinit var numberInput: EditText
    private lateinit var setButton: Button
    private val PERM_REQUEST = 1234

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        numberInput = findViewById(R.id.editNumber)
        setButton = findViewById(R.id.buttonSet)

        setButton.setOnClickListener {
            val number = numberInput.text.toString().trim()
            // Ensure runtime permissions first
            if (!ensurePermissions()) {
                Toast.makeText(this, "Requesting permissions — please tap Set again after granting.", Toast.LENGTH_LONG).show()
                return@setOnClickListener
            }

            // For quick test schedule alarm 1 minute from now
            val calendar = Calendar.getInstance()
            calendar.add(Calendar.MINUTE, 1)
            scheduleAlarm(calendar.timeInMillis, number)
        }
    }

    private fun ensurePermissions(): Boolean {
        val perms = arrayOf(Manifest.permission.CALL_PHONE, Manifest.permission.READ_PHONE_STATE)
        val missing = perms.any { ActivityCompat.checkSelfPermission(this, it) != PackageManager.PERMISSION_GRANTED }
        if (missing) {
            ActivityCompat.requestPermissions(this, perms, PERM_REQUEST)
            return false
        }
        return true
    }

    override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<out String>, grantResults: IntArray) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == PERM_REQUEST) {
            val allGranted = grantResults.isNotEmpty() && grantResults.all { it == PackageManager.PERMISSION_GRANTED }
            if (allGranted) {
                Toast.makeText(this, "Permissions granted. Tap Set again to schedule alarm.", Toast.LENGTH_SHORT).show()
            } else {
                Toast.makeText(this, "Permissions required for auto-call. Please grant them.", Toast.LENGTH_LONG).show()
            }
        }
    }

    private fun scheduleAlarm(timeMillis: Long, fatherNumber: String) {
        val am = getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val intent = Intent(this, AlarmReceiver::class.java).apply {
            putExtra("fatherNumber", fatherNumber)
        }
        val pending = PendingIntent.getBroadcast(this, 0, intent, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
        am.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, timeMillis, pending)
    }
}

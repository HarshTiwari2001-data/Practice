package com.example.alarmprototype

import android.Manifest
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.media.AudioAttributes
import android.media.AudioManager
import android.media.MediaPlayer
import android.os.Build
import android.telephony.PhoneStateListener
import android.telephony.TelephonyManager
import android.widget.Toast
import androidx.core.app.ActivityCompat

object CallHelper {
    fun placeCall(context: Context, number: String) {
        if (number.isBlank()) return
        if (ActivityCompat.checkSelfPermission(context, Manifest.permission.CALL_PHONE) != PackageManager.PERMISSION_GRANTED) {
            Toast.makeText(context, "CALL_PHONE permission required", Toast.LENGTH_LONG).show()
            return
        }
        val uri = android.net.Uri.parse("tel:" + number)
        val intent = Intent(Intent.ACTION_CALL, uri)
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        context.startActivity(intent)

        // Start monitoring call state to play audio when connected
        val tm = context.getSystemService(Context.TELEPHONY_SERVICE) as TelephonyManager
        tm.listen(object : PhoneStateListener() {
            override fun onCallStateChanged(state: Int, phoneNumber: String?) {
                super.onCallStateChanged(state, phoneNumber)
                if (state == TelephonyManager.CALL_STATE_OFFHOOK) {
                    // call active - play local audio through speaker
                    playMessage(context)
                    tm.listen(this, PhoneStateListener.LISTEN_NONE)
                }
            }
        }, PhoneStateListener.LISTEN_CALL_STATE)
    }

    private fun playMessage(context: Context) {
        try {
            val am = context.getSystemService(Context.AUDIO_SERVICE) as AudioManager
            am.mode = AudioManager.MODE_IN_COMMUNICATION
            am.isSpeakerphoneOn = true

            val audio = MediaPlayer.create(context, R.raw.wake_up)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
                audio.setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_VOICE_COMMUNICATION)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                        .build()
                )
            } else {
                audio.setAudioStreamType(AudioManager.STREAM_VOICE_CALL)
            }
            audio.start()
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
}

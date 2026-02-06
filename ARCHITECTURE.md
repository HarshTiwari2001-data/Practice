Android Offline Alarm → Auto-Call Architecture

Overview
- Target: Android-only, fully on-device, offline, free.
- Behavior: Alarm rings twice; if user doesn't dismiss within 30s, app places an outgoing SIM call to father's number and plays prerecorded message "Wake up your son" via speaker while call is active.

Components
- Alarm Scheduler: uses AlarmManager.setExactAndAllowWhileIdle for precise wake.
- Foreground Alarm Service: starts at alarm time, shows full-screen AlarmActivity and plays rings.
- AlarmActivity (UI): Dismiss/Snooze buttons; shows countdown (30s) and ring count.
- Response Detector: monitors Dismiss action or other configured triggers.
- Call Initiator: places outgoing call using Intent.ACTION_CALL (requires CALL_PHONE permission).
- PhoneState Monitor: TelephonyManager + PhoneStateListener to detect OFFHOOK/CONNECTED state.
- In-Call Audio Player: on call connect, sets AudioManager mode and speakerphone and plays local audio (MediaPlayer).
- Permissions Manager: runtime permission handling for CALL_PHONE, WAKE_LOCK, READ_PHONE_STATE (optional for some monitoring), and RECORD_AUDIO only if future features added.

Sequence Flow (detailed)
1. User schedules an alarm in app settings (time, father number, message).
2. At alarm time, AlarmManager fires -> app starts ForegroundAlarmService and launches full-screen AlarmActivity (acquires WakeLock).
3. ForegroundAlarmService plays ring #1 (8–12s), pauses (3–5s), then plays ring #2.
4. AlarmActivity displays a 30s countdown and provides Dismiss button. Response Detector listens for Dismiss.
5. If user presses Dismiss within 30s -> cancel alarm, release WakeLock, stop service.
6. If no response within 30s -> CallInitiator composes Intent.ACTION_CALL with father's number and starts the call from foreground context.
7. PhoneStateListener detects OFFHOOK/CONNECTED -> app sets AudioManager to MODE_IN_COMMUNICATION and setSpeakerphoneOn(true), then starts MediaPlayer to play prerecorded message through speaker.
8. After playback finishes, app may optionally hang up (not recommended) or stop playback and leave call active for user to end.

Key Android APIs and Permissions
- AlarmManager (setExactAndAllowWhileIdle)
- Foreground Service (startForeground with Notification)
- Intent.ACTION_CALL -> requires android.permission.CALL_PHONE
- TelephonyManager + PhoneStateListener -> monitor call state
- AudioManager -> setMode(AudioManager.MODE_IN_COMMUNICATION); setSpeakerphoneOn(true)
- MediaPlayer -> play local audio resource
- PowerManager.WakeLock -> keep CPU awake during alarm
- Request runtime permissions: CALL_PHONE, WAKE_LOCK is normal but may ask user to allow ignoring battery optimizations.

Implementation Notes & Best Practices
- Use a foreground service to ensure alarm flow isn't interrupted by Doze/Background limits.
- Ask user to grant runtime `CALL_PHONE` permission when first using the call feature.
- For Android 10+ restrictions, initiating a call from background is limited; keep call initiation inside a foreground service or activity triggered by a user-visible notification.
- Playing audio "into" a call via direct injection is not supported; the robust workaround is speakerphone playback while call is active — test on multiple devices.
- Keep the audio message short and recorded at clear volume; consider using an embedded short WAV/MP3.
- Do not attempt to auto-hangup using TelecomManager unless the device is a system/privileged app; it's not permitted for normal apps.

Limitations
- No guaranteed audio injection into call stream; speaker playback may be affected by microphone/noise suppression.
- Some OEMs/carriers may alter audio routing behavior during calls.
- Automatic dialing from background may be blocked on some Android versions; user interaction or foreground service mitigates this but testing required.

Security & Privacy
- App will request `CALL_PHONE` permission; father should have been informed about automated calls.

Testing Checklist
- Grant permissions and test: schedule alarm, confirm two rings and Dismiss behavior.
- Test no-response flow: confirm outgoing call is placed, playback starts when call connects, message audible on recipient side.
- Test under Doze (screen off) and with battery optimizations enabled/disabled.
- Test on multiple OEMs (Samsung, Pixel, Xiaomi) for audio routing differences.

Next Steps
- If you confirm, I'll scaffold a Kotlin Android project prototype implementing: ForegroundAlarmService, AlarmActivity, call initiation, and in-call playback testing hooks.
- Alternatively, I can produce PNG/SVG diagrams of the component and sequence flows (I can also add them to the repo).

Contact
- Files added: `ARCHITECTURE.md`.

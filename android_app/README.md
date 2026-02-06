AlarmPrototype (Kotlin) - Quickstart

What I scaffolded
- basic Android Studio project layout in `android_app/`
- `MainActivity` to set a test alarm (schedules +1 minute)
- `AlarmReceiver` to start `ForegroundAlarmService` when alarm fires
- `ForegroundAlarmService` that shows notification, launches `AlarmActivity`, plays two rings and after 30s triggers `CallHelper`
- `AlarmActivity` shows a Dismiss button
- `CallHelper` places an `ACTION_CALL` to the father's number and listens for call connect to play the audio file through speaker

Important notes before running
- Add a real audio file at `app/src/main/res/raw/wake_up.mp3` (or .wav) and update resource name accordingly if needed.
- You must grant `CALL_PHONE` permission to the app at runtime; the app shows a toast if permission is missing.
- Testing requires a physical Android device (emulator cannot place SIM calls).
- Some devices may block background call initiation; run tests with screen on and app in foreground or allow background activity.

Runtime permissions
- The app now requests `CALL_PHONE` and `READ_PHONE_STATE` at runtime when you first use the call feature. Grant both permissions for automatic dialing and call-state monitoring.

How to open and run
1. Open `android_app` with Android Studio
2. Let Gradle sync
3. Build and run on a physical Android device (minSdk 23+)
4. In the app enter your father's phone number and tap "Set alarm"
5. Wait ~1 minute; alarm UI will appear; if you DO NOT tap Dismiss within 30s, the app will place a call and attempt to play the `wake_up` audio.

Next steps I can take
- Implement runtime permission dialogs and better error handling
- Replace placeholder audio resource with an embedded TTS generator (offline)
- Improve audio routing robustness and call-state handling
- Add settings UI (ring durations, retries, custom message)


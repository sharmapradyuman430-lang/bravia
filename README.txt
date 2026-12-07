BUILD THE APK
1. Install Android Studio (free). File > Open > select this BraviaRemote folder. Wait for Gradle sync.
2. Build > Build Bundle(s)/APK(s) > Build APK(s). Click "locate" when done.
   File: app/build/outputs/apk/debug/app-debug.apk
3. Copy it to your tablet, tap it, allow "Install unknown apps".

TV SETTINGS (Sony Bravia)
Settings > Network > Home network setup > IP control:
  Authentication = Normal and Pre-Shared Key, set Pre-Shared Key (e.g. 1234)
  Simple IP control = On
Tablet and TV must be on the same Wi-Fi. Enter TV IP + key in the app, tap Save.

EDIT CHANNELS: top of MainActivity.kt. Handles are from memory; fix any that don't open.

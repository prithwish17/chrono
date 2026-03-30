# Chrono

Chrono is a native Android clock app built with Kotlin and Jetpack Compose. It is designed for desk or bedside use: when the app is open it keeps the screen awake, renders a full-screen clock, shows the current date, and displays weather only when internet is available.

## What is included

- Full-screen Compose UI
- `FLAG_KEEP_SCREEN_ON` while the activity is visible
- Live clock updates every second
- Optional burn-in protection with small periodic clock shifts
- Network-aware weather fetching
- Device-location weather lookup using Open-Meteo
- Persistent settings for 12h/24h time, brightness, kiosk mode, burn-in protection, boot auto-start, and manual weather location
- App pinning support for kiosk-style use
- Battery optimization exemption shortcut for better overnight reliability
- Optional auto-start on device boot
- Simple MVVM structure for easy extension

## Open the project

1. Open this folder in Android Studio.
2. Let Android Studio install the Android SDK if prompted.
3. Sync the Gradle project.
4. Run on a device or emulator with location services enabled.

## Notes

- Weather requires location permission and an active internet connection.
- Boot auto-start depends on device and OEM background-launch policies; some devices may still require manual allow-listing.
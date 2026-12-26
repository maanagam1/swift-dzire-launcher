# Swift Dzire Luxury Car Launcher (`v1.4.0`)

Native **Kotlin + Jetpack Compose** car Android launcher built for **Maruti Suzuki Swift Dzire** head units (`Android 7.0+ / API 24–34`, HD scaling enabled with `anyDensity` & hardware acceleration).

## What's New in `v1.4.0`
- **Cinematic Startup Intro (`StartupIntroOverlay.kt`):** ~3.1s luxury showroom intro synced right with the ignition SFX & welcome voice — sweeping ruby dotted arc → Swift Dzire sedan fade-in → **golden headlight flash ON** → Champagne Gold emblem reveal! Tap anywhere to skip, or tap **Preview** in Voice Pack settings.
- **Minimal Night Standby Mode (`NightStandbyOverlay.kt`):** 1-tap **Moon button** on top bar launches pure OLED black screensaver with large dim Clock + live `km/h` speedometer arc for glare-free night highway drives. Tap anywhere to wake!
- **Live Wi-Fi & Bluetooth Connected Status Dots (`SystemStatusMonitor.kt`):** Real-time top-bar dots show Wi-Fi/Hotspot and Bluetooth phone connection status instantly.
- **Dedicated Voice Pack Volume Slider (`0%–100%`):** Independent loudness control for welcome voice, event alerts, and UI chimes.
- **Luxury UI Click SFX (`SoundFxManager.kt`):** Zero-latency `SoundPool` soft cabin click ticks + crystal BT & overspeed chimes.
- **Smart Event-Based Studio Male Voice Alerts (`res/raw/`):**
  - **Time-Based Greetings:** `welcome_morning.mp3`, `welcome_afternoon.mp3`, `welcome_evening.mp3`, `welcome_night.mp3` (auto-picked by hour!)
  - **Bluetooth Connected:** `alert_bt_connected.mp3` (*"Bluetooth connected. Ready for music."*)
  - **Overspeed Warning:** `alert_overspeed.mp3` (*"Please slow down. You have exceeded the speed limit."*, 35s debounce)
  - **Daily Expiry Reminders:** `alert_insurance_due.mp3` & `alert_puc_due.mp3` (plays once per day if ≤ 10 days left!)

## Download APK
`releases/SwiftDzireLauncher.apk` (`versionCode=5`, `versionName=1.4.0`)

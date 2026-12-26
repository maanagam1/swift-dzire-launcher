# Swift Dzire Luxury Car Launcher (`DriveDeck`)

Aapke reference design ke exact **warm obsidian + champagne gold + ruby dotted arc** luxury bento style me bana native **Kotlin + Jetpack Compose** Android car launcher — with **3 pre-mastered studio male voice + cinematic SFX packs** offline inside the APK!

## What's Inside

1. **Luxury 3-Column Bento Cockpit** ([HomeScreen.kt](app/src/main/java/com/drivedeck/launcher/ui/screens/HomeScreen.kt))
   - **Left Hero Card (`CarGaugeHeroCard`)**: 5-ring concentric **ruby-red dotted circular gauge (`E` … `F`)** wrapping a custom transparent **Suzuki Swift Dzire** sedan cutout (`res/drawable-nodpi/swift_dzire_car.png`), bold `387 km` / `of fuel left`, and 3-column stats (`18.4 km per litre` | `₹4,250 this month` | `2400 km to service`).
     - Tap the gauge anytime to toggle **Fuel Range ↔ Live GPS Speedometer** (`km/h` / `mph`).
     - Tap bottom stats to edit mileage, fuel spend, service due km, insurance status, and Work/Home destinations.
     - Tap the top-right voice icon to replay the **Swift Dzire Welcome Voice Pack** anytime!
   - **Center Column**:
     - **`Map` Card** (`Open Google Maps` + Champagne Gold arrow) with **`Work` | `Home`** quick navigation buttons.
     - **`AQI` + `Weather` Split Card** (lime green accent strip `62 AQI moderate` | gold sun icon `21° Clear`).
     - **`Log fuel` Card** (opens in-app Fuel Log & History dialog with ₹ cost, litres, odometer).
     - **`Insurance` Card** (`Expires in 12 days`, editable).
   - **Right Column**:
     - **`Music` Player Card** (Champagne Gold `|◀` `❚❚` `▶|` controls + live Spotify/YT/BT song info).
     - **Full-Width `Mute` Strip** (real Android `STREAM_MUSIC` mute/unmute toggle).
     - **6-Tile Quick Actions Grid** (`Videos`, `Music`, `Fuel log`, `Bluetooth`, `Light`/`Night`, `All apps`).

2. **Studio Male Voice Packs + Cinematic SFX** (NO robotic TTS by default!)
   Line spoken: *"Welcome to Swift Dzire. Please fasten your seat belt and drive safely. Have a wonderful journey!"*
   Mastered at **192 kbps / 44.1 kHz stereo / -14 LUFS** with warm cabin sub-bass ignition swell, gauge-sweep whoosh, rising crystalline Dmaj9 welcome chime, studio baritone EQ + gentle cabin reverb, seatbelt double-ping chime, and shimmering outro flourish:
   - `welcome_swift_dzire_executive.mp3` (10.24s) — **Default**: Warm Executive Male + SFX
   - `welcome_swift_dzire_indian.mp3` (13.14s) — Deep Indian English Male (natural "Swift Dzire" accent) + SFX
   - `welcome_swift_dzire_deep.mp3` (11.89s) — Deep Cinema Baritone + SFX

   **All apps › Voice & Settings › Voice Pack** me jaakar teeno audition & select kar sakte hain, delay (`0–10 sec`), audio ducking, ya custom MP3/WAV bhi choose kar sakte hain.

## Installable APK

`app/build/outputs/apk/debug/app-debug.apk`

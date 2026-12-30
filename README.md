# Smart Battery

Offline-first universal Android battery optimizer, battery health doctor, fast charging monitor, and customizable full-screen charging animation system.

## Key Features
- **100% Offline-First**: No login, no cloud database, no `INTERNET` permission. All data is stored locally in **Room Database** and **DataStore Preferences**.
- **Real Hardware Telemetry**: Reads live battery level, temperature, voltage, current (where exposed), calculated charging power (watts), charging source, health flag, charge counter, design capacity (where exposed), cycle count (Android 14+), and ETA via `BatteryManager` and `ACTION_BATTERY_CHANGED`.
- **Offline Battery Doctor**: Deterministic local rules engine classifying Normal, Needs Attention, High Temperature, Possible Battery Degradation, or Insufficient Diagnostic Data without fabricating battery wear or claiming hardware repair.
- **Smart Optimization**: Honest local recommendations and direct links to native Android Battery Saver, Display, Usage Access, and per-app battery restrictions.
- **8 AMOLED Charging Animations**: Neon Circle, Lightning Energy, Liquid Battery, 3D Holographic, Digital Clock, Blue Energy, Minimal White, and Particle Energy — with full customization and interactive preview (Sample vs. Live Data).
- **Battery Icon Studio**: 5 indicator styles backed by a real Home-Screen AppWidget (`BatteryStatusWidget`) and optional low-priority Notification Indicator.
- **Multi-Language + RTL**: English, Urdu (RTL), Hindi, French, and Arabic (RTL).
- **Battery Efficiency**: Uses event-driven `BroadcastReceiver` monitoring and periodic **WorkManager** sampling (15-minute minimum interval) with automatic retention cleanup. No permanent foreground service.

## Architecture
- `data/model`: Domain models & enums
- `data/local`: Room entities, DAO, database singleton, DataStore `PreferencesRepository`
- `data/monitor`: `BatteryMonitorEngine`, `BatteryDoctorEngine`, `SmartOptimizationEngine`, `UsageStatsRepository`
- `data/repository`: `BatteryRepository` (sampling, charging session lifecycle, daily/weekly reports, CSV export)
- `ui/theme`: AMOLED dark Material 3 palette + local bundled Space Grotesk & JetBrains Mono fonts
- `ui/animations`: Canvas-based charging animation renderer (8 styles)
- `ui/screens`: All 17 screens + adaptive NavigationBar/NavigationRail shell
- `charging`: `ChargingAnimationActivity` (lock-screen compliant overlay triggered by charger connect)
- `receivers`: `PowerConnectionReceiver`
- `workers`: `BatteryMonitorWorker`
- `widget`: `BatteryStatusWidget`

## Manufacturer Notes & Limitations
- **Native Status Bar Icon**: Android does not permit third-party apps to replace the OS status bar battery icon; Battery Icon Studio provides a live home-screen widget and optional notification indicator instead.
- **Force-Stopping Apps & Charging Current**: Third-party apps cannot silently force-stop all other apps, control charging amperage, boost hardware wattage, or physically cool the battery.
- **Background Activity Launch & Lock Screen**: Some OEM skins (MIUI/HyperOS, ColorOS, FunTouch, XOS/HiOS) aggressively restrict background activity launches on `ACTION_POWER_CONNECTED`. Users can enable unrestricted battery / auto-start in device settings if desired.
- **Missing Sensors**: Cycle count (API 34+), design capacity, and live current (mA) are not exposed by every manufacturer; unavailable readings are displayed honestly as `N/A`.

## Build Instructions
- **Debug APK**: `./gradlew :app:assembleDebug`
- **Release APK**: Configure signing credentials via environment variables (`KEYSTORE_PATH`, `STORE_PASSWORD`, `KEY_PASSWORD`) and run `./gradlew :app:assembleRelease`
- **Unit Tests**: `./gradlew :app:testDebugUnitTest`

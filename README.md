# xPing

A dark-themed Android network diagnostics app built with **Kotlin** and **Jetpack Compose** for real-time ICMP ping monitoring, route-path tracing, and DNS lookups — without root access, ads, or telemetry.

## Features

- **Real-Time ICMP Ping & Live Telemetry**
  - Continuous or count-limited ICMP probing via Android's native `/system/bin/ping` with socket reachability fallback.
  - Live **RTT**, **Min / Avg / Max latency**, **Packet Loss %**, **Jitter**, and **RX/TX** packet counters.
  - Real-time latency chart and scrollable terminal log feed.
  - Automatically stops active pings and traces when switching away from the Dashboard tab.
- **Recent History (Quick Access)**
  - Persists up to 20 recently pinged or traced hosts/domains locally using AndroidX DataStore.
  - One-tap chips on the Dashboard to immediately re-ping previous targets, with individual removal or one-tap clear.
- **Route Path (Traceroute)**
  - Traces the hop-by-hop network path to any domain name or IP address using TTL probing (`1..30` hops) — no root required.
  - Shows target DNS resolution (`domain -> IP`), reverse DNS server hostnames for each hop, `LOCAL` / `DESTINATION` tags, and per-hop latency.
  - Accessible directly on the Dashboard or from DNS lookup results.
- **Favorites & Presets**
  - Includes common DNS/network presets (Cloudflare `1.1.1.1`, Google `8.8.8.8`, Quad9 `9.9.9.9`, OpenDNS, Local Gateway, GitHub) and custom saved targets.
- **DNS Diagnostics**
  - Resolves IPv4 (`A`), IPv6 (`AAAA`), canonical names (`CNAME`), and lookup latency, with one-tap handoff to trace the domain's route path.
- **Configurable Ping Parameters**
  - Customize interval, timeout, packet size, TTL, and packet count from the **Settings** tab.

## Requirements

- **Android**: API 26+ (Android 8.0 Oreo or higher)
- **JDK**: Java 17–25 (tested with OpenJDK 25 / Android Studio JBR)
- **Android SDK**: Platform 35 (`compileSdk = 35`, `targetSdk = 35`)
- **Build Toolchain**: Gradle 9.8.1, Android Gradle Plugin 9.4.1, Kotlin 2.4.21

## Building & Installing

### Windows (PowerShell)

Run the included build script from the repository root to assemble the Release APK, install it onto a connected ADB device (preserving existing app data), and launch it:

```powershell
.\.build.ps1
```

If no Android device is connected over ADB, the script still builds and verifies the Release APK at:

```text
app\build\outputs\apk\release\app-release.apk
```

### Gradle CLI

```powershell
.\gradlew.bat :app:assembleRelease --no-build-cache --no-watch-fs
```

> **Note:** Local Release builds fall back to the local Android debug keystore so the generated `app-release.apk` is immediately installable for personal testing. Configure your own signing keystore in `app/build.gradle.kts` (via gitignored properties/environment variables) for distribution builds.

## Project Structure

```text
xPing/
├── .build.ps1                              # Release build + ADB install & launch script
├── app/src/main/java/com/xping/app/
│   ├── data/
│   │   ├── repository/PingRepository.kt    # Presets, favorites, and DataStore recent history
│   │   └── service/
│   │       ├── PingEngine.kt               # ICMP ping engine with reachability fallback
│   │       ├── TracerouteEngine.kt         # Non-root TTL traceroute + reverse DNS
│   │       └── DnsResolverService.kt       # IPv4/IPv6/CNAME lookup service
│   ├── domain/model/                       # PingConfig, PingResult, PingStats, PingTarget, TraceHop, DnsInfo
│   └── ui/
│       ├── MainScreen.kt                   # Top bar, bottom navigation, tab lifecycle
│       ├── components/                     # HeroStatusCard, RoutePathCard, LiveLatencyChart, MetricCard, TerminalLogView
│       ├── screens/                        # Dashboard, Favorites, DNS Tools, Settings
│       └── theme/                          # Dark theme palette & typography
└── gradle/libs.versions.toml               # Dependency & plugin version catalog
```

## Permissions & Privacy

- `INTERNET` — Execute ICMP pings, traceroute probes, and DNS lookups.
- `ACCESS_NETWORK_STATE` — Inspect network connectivity state.
- `VIBRATE` — Optional haptic feedback.

All history and settings are stored strictly on-device. xPing contains no analytics, tracking, or external telemetry.

## License

Licensed under the **GNU General Public License v3.0 (GPL-3.0)**. See [LICENSE](LICENSE) for details.

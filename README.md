# xPing

**xPing is a fast, dark-themed Android network diagnostics app for real-time ICMP ping monitoring, non-root route-path tracing, and DNS lookups — with zero ads, zero telemetry, and no root required.**

Built natively with Kotlin and Jetpack Compose, xPing puts live latency charts, jitter and packet-loss metrics, hop-by-hop traceroute, and IPv4/IPv6/CNAME DNS inspection into a clean, battery-conscious mobile toolkit.

---

## Why xPing?

- **Most mobile ping apps are cluttered with ads and trackers** — turning a quick connectivity check into a sluggish, noisy experience.
- **Traceroute on Android often breaks or demands root** — leaving you guessing which hop is dropping packets or adding latency.
- **Switching between separate ping, trace, and DNS apps wastes time** — especially when troubleshooting Wi-Fi, VPNs, or mobile data on the go.
- **xPing unifies clean diagnostics in one place** — giving you instant real-time graphs, non-root TTL route tracing, and DNS tools with strict on-device privacy.

---

## Key Features

- **Real-Time ICMP Ping & Live Telemetry** — Runs continuous or count-limited probes via Android's native `/system/bin/ping` (with socket reachability fallback), displaying live RTT, Min/Avg/Max latency, Packet Loss %, Jitter, RX/TX counters, a live latency chart, and a scrollable terminal log.
- **Non-Root Route Path (Traceroute)** — Traces the hop-by-hop network path to any domain or IP using TTL probing (`1..30` hops) with target DNS resolution (`domain -> IP`), reverse DNS hop hostnames, `LOCAL` / `DESTINATION` tags, and per-hop latency.
- **DNS Diagnostics with One-Tap Trace** — Resolves IPv4 (`A`), IPv6 (`AAAA`), canonical names (`CNAME`), and lookup latency, then hands any resolved domain directly to the Route Path tracer in a single tap.
- **Recent History & Saved Presets** — Persists up to 20 recent targets locally via AndroidX DataStore as one-tap quick-access chips, alongside built-in DNS/network presets (Cloudflare `1.1.1.1`, Google `8.8.8.8`, Quad9 `9.9.9.9`, OpenDNS, Local Gateway, GitHub) and custom favorites.
- **Configurable Probe Parameters** — Tune ping interval, timeout, packet size, TTL, and packet count directly from Settings, with automatic probe stop when switching away from the Dashboard tab.

---

## How It Works

1. **Enter or Tap a Target** — Type any domain or IP address, or tap a recent history chip or saved preset on the Dashboard.
2. **Monitor Live Latency** — Watch real-time RTT, jitter, packet loss, a live chart, and terminal output update on every probe.
3. **Trace Every Hop** — Switch to Route Path (or hand off from DNS Tools) to inspect every router hop, reverse DNS name, and per-hop latency without root access.
4. **Inspect DNS Records** — Query `A`, `AAAA`, and `CNAME` records in the DNS Tools tab to verify resolution and measure lookup time.

---

## Privacy & Security

- **Zero Ads & Zero Telemetry** — Contains no analytics SDKs, ad networks, or background data collection.
- **Strictly On-Device Storage** — Recent host history, favorites, and ping settings stay locally on your phone in AndroidX DataStore.
- **Minimal Permissions** — Requests only `INTERNET` (for probes and DNS), `ACCESS_NETWORK_STATE` (for connectivity state), and `VIBRATE` (for optional haptic feedback).
- **Open Source (GPL-3.0)** — Transparent, auditable Kotlin codebase with no proprietary cloud backend.

---

## How It Compares

| Capability | Typical Android Ping Apps | xPing |
|---|---|---|
| **Ads & Tracking** | Banner ads, paywalls, analytics | 100% free, zero ads, zero telemetry |
| **Traceroute** | Often broken or requires root | Non-root TTL probing with reverse DNS & hop tags |
| **Live Visualization** | Raw text only | Live latency chart + jitter/loss metrics + terminal feed |
| **Workflow Speed** | Retype hosts across tabs | One-tap history chips, presets & DNS-to-trace handoff |

---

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

If no Android device is connected over ADB, the script still builds and verifies the Release APK at `app\build\outputs\apk\release\app-release.apk`.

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

## License

Licensed under the **GNU General Public License v3.0 (GPL-3.0)**. See [LICENSE](LICENSE) for details.

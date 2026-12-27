## **Archived**: As I Forked It Thinking I Could Exclude Apps With Root Mode But Thats Not Possible

<p align="center">
  <img src="assets/banner.webp" alt="HostShield X" width="100%">
</p>

<p align="center">
  <a href="https://github.com/BlazeFTL/HostShield-X/releases/latest"><img src="https://img.shields.io/github/v/release/BlazeFTL/HostShield-X?style=for-the-badge&label=Download&color=6D3BE0" alt="Download latest release"></a>
  <img src="https://img.shields.io/badge/Android-8.0%2B-EE4466?style=for-the-badge" alt="Android 8.0+">
  <a href="LICENSE"><img src="https://img.shields.io/badge/License-GPL--3.0-FF9E6D?style=for-the-badge" alt="GPL-3.0"></a>
</p>

<p align="center">
  A DNS-based blocker with a per-app firewall. Root is optional. Filtering happens on your device.<br>
  Fork of <a href="https://github.com/SysAdminDoc/HostShield">HostShield</a> with a reworked UI.
</p>

## Features

<img src="assets/icons/shield.svg" width="18" align="center" alt=""> **Blocking** with hosts, wildcard and regex rules, CNAME cloaking detection and Safe Search.

<img src="assets/icons/lock.svg" width="18" align="center" alt=""> **Encrypted DNS** over HTTPS or TLS with certificate pinning.

<img src="assets/icons/lists.svg" width="18" align="center" alt=""> **46 curated lists** in 7 categories, plus your own sources and allowlists.

<img src="assets/icons/firewall.svg" width="18" align="center" alt=""> **Per-app firewall** for Wi-Fi, mobile data and VPN (root).

<img src="assets/icons/stats.svg" width="18" align="center" alt=""> **Live logs and stats**, per-app activity and tracker scanning.

<img src="assets/icons/rules.svg" width="18" align="center" alt=""> **Profiles and schedules**, content filters and PIN-locked parental controls.

<img src="assets/icons/automation.svg" width="18" align="center" alt=""> **Automation** through Tasker, MacroDroid or `adb`, plus widgets and a Quick Settings tile.

<img src="assets/icons/backup.svg" width="18" align="center" alt=""> **Backup and import** from HostShield, AdAway, Blokada, NextDNS, Pi-hole and hosts files.

## Screenshots

<p align="center">
  <img src="assets/screenshots/dashboard.webp" width="24%" alt="Dashboard">
  <img src="assets/screenshots/modules.webp" width="24%" alt="Protection modules and live DNS">
  <img src="assets/screenshots/sources.webp" width="24%" alt="Sources">
  <img src="assets/screenshots/gallery.webp" width="24%" alt="Blocklist gallery">
</p>
<p align="center">
  <img src="assets/screenshots/rules.webp" width="24%" alt="Rules">
  <img src="assets/screenshots/stats.webp" width="24%" alt="Statistics">
  <img src="assets/screenshots/settings.webp" width="24%" alt="DNS settings">
</p>

## Install

1. Get the APK from [Releases](https://github.com/BlazeFTL/HostShield-X/releases/latest).
2. Open it and follow the setup wizard.
3. Pick a mode and turn protection on.

| Mode | Root | How it blocks |
|---|---|---|
| VPN | No | Local VPN that filters DNS. No remote server. |
| Hosts | Yes | Edits the system hosts file. |
| DNS proxy | No | Resolver on `127.0.0.1:5353`. Filters only what you point at it. |

Magisk, KernelSU and APatch are supported. On KernelSU and APatch, hosts editing needs a systemless hosts module such as bindhosts.

Obtainium users can add `https://github.com/BlazeFTL/HostShield-X`.

Coming from HostShield? HostShield X installs as a separate app. Export a backup in the old app, import it here, then remove the old one.

## Troubleshooting

- **Ads still load:** turn off Android's Private DNS.
- **Stops in the background:** disable battery optimization for the app.
- **Another VPN is active:** Android allows one VPN. Use Hosts mode (root).
- **Work profile or Private Space not covered:** use root mode, or always-on VPN with lockdown.

## Privacy

There is no account and no analytics. The app connects out for blocklists and list updates, your chosen encrypted DNS provider, update checks on GitHub, and optional lookups such as GeoIP (ipapi.co), domain age and leak tests.

<details>
<summary><b>Automation commands</b></summary>

Run from a root shell (in Tasker, a Run Shell action with root). Other apps need the app's signature permission.

```bash
am broadcast -a com.hostshield.ACTION_ENABLE -n com.blazeftl.hostshieldx/com.hostshield.service.AutomationReceiver
```

| Action (`com.hostshield.` + name) | Extra |
|---|---|
| `ACTION_ENABLE`, `ACTION_DISABLE`, `ACTION_TOGGLE` | |
| `ACTION_STATUS`, `ACTION_REFRESH_BLOCKLIST` | |
| `ACTION_APPLY_FIREWALL`, `ACTION_CLEAR_FIREWALL` | |
| `ACTION_PAUSE` | `--ei duration_minutes 5` (0 resumes) |
| `ACTION_SET_PROFILE` | `--es profile_name Work` |
| `ACTION_SET_DNS` | `--es dns_servers "9.9.9.9,149.112.112.112"` |

</details>

<details>
<summary><b>Build</b></summary>

**GitHub Actions:** Actions > Build APK > Run workflow. Tick what you need: release, version bump, size reduction.

**Local:** JDK 17+ and Android SDK 37.

```bash
cd app
./gradlew :app:assembleFullDebug
```

</details>

## Credits

Original app by [SysAdminDoc](https://github.com/SysAdminDoc/HostShield). Blocklists belong to their maintainers, including StevenBlack, AdAway, OISD, HaGeZi and Peter Lowe.

## License

[GPL-3.0](LICENSE)

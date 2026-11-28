# CloneBox (`com.humnan.clonebox`)

Native Android app cloner built with **Kotlin**, **Jetpack Compose (Material 3)**, **MVVM**, **Room**, **Hilt**, **DataStore**, and **NewBlackbox (`:Bcore`)**.

---

## Features
- **Installed Apps Discovery:** Lists user-installed launchable apps with search and refresh.
- **Multiple Isolated Clones:** Create multiple clones of the same app (`Clone 1`, `Clone 2`, ...) with separate virtual storage (`User #0`, `User #1`, ...).
- **Clone Management:** Launch, rename, delete (wipes isolated data), and pin home-screen shortcuts.
- **Settings & Safety:** System/Light/Dark mode, Clear All Clone Data, About dialog, and first-launch usage/banking disclaimer.

---

## License & Commercial Use
- The `:Bcore` virtualization engine (derived from `NewBlackbox` / `BlackBox`) is licensed under the **Apache License 2.0** (see [LICENSE](LICENSE)).
- Commercial use, modification, and distribution are permitted under Apache 2.0 provided you retain the original copyright/license notices and document any modifications. The software is provided *"as is"* without warranty.

---

## Known Limitations
1. **Banking, Payment & Anti-Clone Apps:**
   - Financial/MFS/banking/UPI apps (e.g., bKash, Nagad, mobile banking), DRM streaming apps, and anti-cheat games use **Play Integrity / SafetyNet**, signature verification, and hooking detection. They will close immediately or refuse to run inside a virtual container. **Do not use CloneBox for banking or payment apps.**
2. **GMS / Google Play Services & Network Verification:**
   - Apps that require Google Play Services tokens, Firebase App Check, or strict server-side signature validation may fail to authenticate or connect inside the container.
3. **Android 11–14+ (API 30–34) OS Restrictions:**
   - **Android 11+:** Requires `QUERY_ALL_PACKAGES` to enumerate user-installed apps.
   - **Android 12+:** Stricter `android:exported`, `PendingIntent` mutability, and background launch rules.
   - **Android 13+:** `POST_NOTIFICATIONS` runtime permission required for virtual daemon/keep-alive notifications.
   - **Android 14+:** `FOREGROUND_SERVICE_SPECIAL_USE`, read-only DEX enforcement, and tighter non-SDK hidden API restrictions that can cause instability on some OEM ROMs (e.g., ColorOS, MIUI, HyperOS).
4. **Home-Screen Shortcuts (API 24–25 vs 26+):**
   - `ShortcutManagerCompat.requestPinShortcut()` is natively supported on Android 8.0+ (API 26+); API 24–25 depends on third-party launcher support.
5. **Google Play Store & Play Protect Risk:**
   - Even though `:Bcore` is Apache 2.0, `QUERY_ALL_PACKAGES`, `libblackbox.so`, and dynamic code loading trigger **Google Play Protect** warnings when sideloaded (`More details -> Install anyway`) and carry high **Google Play Store** rejection/suspension risk.

---

## Build & Real Device Testing

### Prerequisites
- JDK 17 or 21
- Android SDK (`compileSdk 35`, `targetSdk 34`, `minSdk 24`)
- Android NDK (`27.1.12297006` configured in `Bcore/build.gradle`) and CMake

### Commands
```bash
# Build debug APK
gradle assembleDebug --no-daemon

# Install on a USB-connected device
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

---

## Contributing & Pull Requests

Contributions from the community are welcome! To propose a fix, improvement, or Android compatibility update:

1. **Fork** this repository on GitHub and clone your fork:
   ```bash
   git clone https://github.com/<your-username>/clonebox.git
   cd clonebox
   ```
2. **Create a feature/fix branch:**
   ```bash
   git checkout -b fix/your-change-name
   ```
3. **Make your changes** and verify the build succeeds cleanly:
   ```bash
   gradle assembleDebug --no-daemon
   ```
4. **Commit & push** to your fork:
   ```bash
   git add -A
   git commit -m "Describe your change clearly"
   git push origin fix/your-change-name
   ```
5. **Open a Pull Request** against `main` with:
   - A clear description of what changed and why.
   - Device model & Android version tested on (if applicable).

### Contribution Guidelines
- Keep Apache-2.0 copyright and license notices intact in `:Bcore` and modified files.
- Do **not** submit PRs that attempt to bypass Google Play Protect, Play Integrity, or banking/payment anti-tampering protections.
- Helpful PR areas: Android 15+ `:Bcore` compatibility fixes, UI/UX polish, unit/Compose tests, and localization.

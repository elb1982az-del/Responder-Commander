# Responder NG — Deception Console

A polished Android controller for **Responder-NG** running inside a **Kali NetHunter chroot** on a rooted device.

It is not a wrapper around a remote API: the app asks Magisk for root, enters your chroot, and runs
`python3 Responder.py` as a real foreground session. Output streams back to a live console.

> **Authorized testing only.** Responder poisons LLMNR / NBT-NS / mDNS and can disrupt a LAN,
> including the phone's own uplink. Use it only on networks you own or have explicit written
> authorization to test.

## What it does

- **Mission Control** — a live radar scope that changes with the session state
  (`STANDBY` → `ANALYZING` / `POISONING`), uptime, mode and interface.
- **Start / Stop / Restart** — the session is owned by an Android foreground service, so it
  survives the app being backgrounded and shows a persistent notification with a STOP action.
- **Interface picker** — reads `/sys/class/net` and marks the default-route interface as **UPLINK**.
- **Analyze / Poison** — passive analysis or active poisoning, with an explicit interlock when the
  selected interface is the uplink.
- **Live console** — ANSI-stripped, colour-coded, follow/pause, clear, copy and share.
- **Session artifacts** — lists Responder's `logs/` directory inside the chroot and opens any file
  (session log, hashes) in a selectable viewer with share.
- **System check** — root, chroot, `Responder.py` and interfaces, with one-tap recheck.
- **Zero cloud** — no internet permission, no telemetry. Everything stays on the device.

## How it works

```
Android app
  └─ su -c "chroot <root> /bin/bash -lc 'cd <Responder-NG> && python3 -u Responder.py ...'"
       └─ foreground service streams stdout/stderr into the UI
```

Paths are auto-detected (`/data/local/nhsystem/kali-arm64` and the common Responder locations) and
can be overridden in **Settings**.

## Build

Requirements: JDK 17/21, Android SDK 34, Gradle 8.9 (wrapper included).

```bash
cd android
JAVA_HOME=/usr/lib/jvm/java-21-openjdk-arm64 \
ANDROID_HOME=/opt/android-sdk \
./gradlew :app:assembleRelease \
  -Pandroid.aapt2FromMavenOverride=$ANDROID_HOME/build-tools/34.0.0/aapt2
```

The signed APK lands in `android/app/build/outputs/apk/release/`.

### Signing

`android/responder-release.jks` + `android/keystore.properties` are **gitignored**. Without them the
release build falls back to debug signing so it still installs for testing.

## CI

`.github/workflows/android.yml` builds on every push and publishes
`dist/Responder-Commander.apk`. On a `v*` tag it attaches the APK to the GitHub release.
Signing secrets: `ANDROID_KEYSTORE_BASE64`, `ANDROID_STORE_PASSWORD`, `ANDROID_KEY_ALIAS`,
`ANDROID_KEY_PASSWORD`.

## Install

1. Install the APK on the rooted device.
2. Open it, read the mission brief, tick the authorization box.
3. Grant Magisk root when prompted, and allow notifications.
4. Check **Settings → Runtime** shows ROOT / CHROOT / RESPONDER.PY green.
5. Pick the interface, choose **ANALYZE** first, press **START SESSION**.

## License

GPL-3.0-only. Responder-NG is by Laurent Gaffie and the Responder-NG contributors.

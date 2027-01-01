# SALARX RC Controller

Android companion app project for the user's 1:24 Y882x-family 2.4GHz RC drift car.

## Current status

**Prototype / bridge interface — not yet confirmed compatible with the car.**

The app provides a dark Android controller screen with steering, forward, reverse, stop, paired-device selection, and Bluetooth Classic Serial Port Profile (SPP) connection support.

### Important compatibility note

The car's 2.4GHz marking identifies only its radio band, not its manufacturer-specific protocol. This app currently sends simple single-character commands over Bluetooth SPP to a compatible external bridge:

| Control | Command |
|---|---|
| Left | `L` |
| Right | `R` |
| Forward | `F` |
| Reverse | `B` |
| Stop / release | `S` |

A bridge must translate these commands into the exact radio protocol used by the car. That protocol has not yet been identified or verified. Therefore, **this APK cannot currently be claimed to drive the car directly**. No car or original-remote modification is assumed by this project.

The app does not transmit 2.4GHz itself; Android Bluetooth is the phone-to-bridge link only.

## Build

The repository includes a GitHub Actions workflow at `.github/workflows/android-apk.yml`. It builds a debug APK on pushes to `main` and manual workflow runs.

After a successful workflow:
1. Open the repository's **Actions** tab.
2. Open the latest **Build SALARX RC APK** run.
3. Download the `SALARX-RC-debug` artifact.
4. Extract `app-debug.apk`.

Local build requirements: JDK 17, Android SDK Platform 35, and Gradle 8.9.

Run:

```bash
gradle assembleDebug
```

APK output:

```
app/build/outputs/apk/debug/app-debug.apk
```

## Pairing and use

1. Pair a compatible Bluetooth Classic SPP bridge in Android Bluetooth settings.
2. Open SALARX RC and grant the Bluetooth permission.
3. Select the paired bridge and connect.
4. Test the bridge protocol with the vehicle safely stationary and follow the bridge's own documentation.

The app sends `S` when a control is released and when the activity closes. Bluetooth SPP is not the same as BLE; a BLE-only device will not connect through this prototype.

## Project details

- App name: SALARX RC
- Application ID: `com.salarx.rc`
- Minimum Android: 6.0 (API 23)
- Target SDK: 35
- Version: 0.1.0 (prototype)

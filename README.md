# SALARX RC Controller

Android Bluetooth controller prototype for the 1:24 proportional 4WD RC drift car shown by the user. The car and packaging are marked **2.4GHz**.

## Important compatibility limitation

**2.4GHz is a frequency band, not a shared control protocol.** The car uses its own 2.4GHz RC receiver protocol. Android Bluetooth also operates in the 2.4GHz band, but Bluetooth packets are not automatically understood by the RC receiver.

This app can use the phone's built-in Bluetooth to communicate with a compatible external Bluetooth-to-RC transmitter/bridge. It cannot make the phone's Bluetooth chip transmit the car's unknown proprietary RC protocol by software alone. No direct-to-car Bluetooth compatibility has been established.

No ESP32 firmware or ESP32 requirement is included in this repository.

## Current app behavior

- Android app with steering and throttle controls.
- Bluetooth Classic SPP device selection and connection.
- Sends newline-terminated control messages in this format:

`C,<steering>,<throttle>`

- Steering range: -100 (left) to +100 (right), 0 center.
- Throttle range: -100 (reverse) to +100 (forward), 0 neutral.
- Periodic control heartbeat while connected.

The receiver on the other end must understand this message format and generate the correct radio protocol for the car. A normal Bluetooth speaker, headset, or generic serial adapter will not drive the car.

## Build APK

GitHub Actions workflow: `.github/workflows/android-apk.yml`.

1. Open the repository's **Actions** tab.
2. Open **Build SALARX RC APK**.
3. Wait for a successful run.
4. Download the `SALARX-RC-debug` artifact and extract `app-debug.apk`.

Local requirements: JDK 17, Android SDK Platform 35, Gradle 8.9.

```bash
gradle assembleDebug
```

Output: `app/build/outputs/apk/debug/app-debug.apk`.

## Pairing

1. Pair a compatible Bluetooth Classic SPP bridge in Android Bluetooth settings.
2. Open SALARX RC and grant Bluetooth permission.
3. Select the paired bridge and connect.
4. Only test with a compatible radio bridge and keep the car safely restrained during initial testing.

## Project details

- App: SALARX RC
- Application ID: `com.salarx.rc`
- Minimum Android: 6.0 (API 23)
- Target SDK: 35
- Version: 0.3.0 (Bluetooth prototype)

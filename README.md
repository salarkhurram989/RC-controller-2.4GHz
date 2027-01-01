# SALARX RC Controller

Android controller prototype targeting the user's 1:24 Y882x-family RC drift car.

## Current status

**Android Bluetooth bridge prototype — radio compatibility is not yet verified.**

The car is confirmed to be marked **2.4GHz**. This confirms its radio band, but it does not identify the radio protocol, modulation, packet format, binding procedure, or transmitter chipset. Many unrelated RC systems use 2.4GHz and are not interoperable.

The app currently provides steering, forward, reverse, stop, paired-device selection, and Bluetooth Classic Serial Port Profile (SPP) connection support.

## Signal path

```
Android app --Bluetooth SPP--> external bridge --compatible 2.4GHz radio--> car
```

The phone's Bluetooth radio does not itself transmit the car's 2.4GHz control protocol. An external bridge needs a radio module and firmware that specifically support the car's receiver protocol.

## Bridge command format

The app sends newline-terminated single-character commands over Bluetooth SPP:

| Control | Command |
|---|---|
| Left | `L` |
| Right | `R` |
| Forward | `F` |
| Reverse | `B` |
| Stop / release | `S` |

A bridge must parse these commands and translate them into valid car-specific radio packets. This translation is not implemented or verified yet.

## Frequency support

**2.4GHz is the target band.** The app does not offer arbitrary frequency toggles. Other bands such as 27MHz, 40MHz, 433MHz, 868MHz, or 5GHz are not software fallbacks: each requires suitable radio hardware and a receiver designed for that band and protocol. 5GHz Wi-Fi is not a substitute for a 2.4GHz RC control link.

Do not assume that a transmitter works just because its specification says 2.4GHz. Before claiming compatibility, identify the car's exact protocol and verify the bridge against it. This project does not claim that the current APK can drive the car directly.

The project is designed around leaving the car and its original remote unmodified. Whether a no-modification bridge can be made compatible remains unproven.

## Build APK

GitHub Actions workflow: `.github/workflows/android-apk.yml`.

It builds a debug APK on pushes to `main` and on manual workflow dispatch.

1. Open the repository's **Actions** tab.
2. Open **Build SALARX RC APK**.
3. Wait for a successful run.
4. Download the `SALARX-RC-debug` artifact and extract `app-debug.apk`.

Local requirements: JDK 17, Android SDK Platform 35, Gradle 8.9.

```bash
gradle assembleDebug
```

Output: `app/build/outputs/apk/debug/app-debug.apk`.

## Pairing and use

1. Pair a compatible Bluetooth Classic SPP bridge in Android Bluetooth settings.
2. Open SALARX RC and grant Bluetooth permission.
3. Select the paired bridge and connect.
4. Test only with the vehicle stationary and follow the bridge manufacturer's safety instructions.

The app sends `S` when a control is released and when the activity closes. A BLE-only device will not connect through this SPP prototype.

## Project details

- App: SALARX RC
- Application ID: `com.salarx.rc`
- Minimum Android: 6.0 (API 23)
- Target SDK: 35
- Version: 0.1.0 (prototype)

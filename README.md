# SALARX RC Controller

Android controller prototype for the user's 1:24 Y8825–Y8830-family proportional 4WD drift car.

## Workaround: operate the original 2.4GHz remote externally

The car and box confirm the **2.4GHz** band, but the exact radio protocol is not identified. Matching the frequency alone does not make a generic transmitter compatible.

To avoid reverse-engineering or replacing the car's receiver, this project now includes an alternative architecture:

```
Android app --Bluetooth Classic SPP--> ESP32 bridge
                                      |
                                      v
                         two external servo actuators
                                      |
                                      v
                         original remote's wheel/trigger
                                      |
                                      v
                      original remote transmits 2.4GHz
                                      |
                                      v
                                    car
```

The original remote remains the radio transmitter, so it continues using the protocol it was designed for. The ESP32 and servos would sit in an external fixture and physically move the remote's steering wheel and throttle trigger. This does not require opening or electrically modifying the car or remote.

**Important:** This is a design workaround, not a finished tested device. The mechanical cradle/linkages still need to be made and calibrated to the exact remote. Servo travel values in the firmware are placeholders. Do not attach the mechanism or power the servos against the remote until the fixture's movement has been checked safely with the car switched off and an adult helping with assembly. Never force the remote controls.

## Android app

The app has independent steering and throttle sliders and sends a combined command continuously while connected. It sends newline-terminated commands over Bluetooth Classic SPP:

`C,<steering>,<throttle>`

- Steering: -100 (left) to +100 (right); 0 is center.
- Throttle: -100 (reverse) to +100 (forward); 0 is neutral.
- The app sends a heartbeat every 150 ms.
- The bridge firmware returns both actuators to neutral if commands stop arriving or Bluetooth disconnects.

## ESP32 bridge firmware

Source: `bridge/esp32_remote_actuator/esp32_remote_actuator.ino`

Requirements:
- An original ESP32 board with Bluetooth Classic SPP support (not ESP32-C3, ESP32-S2, or ESP32-S3).
- Two small position servos and a suitable separate servo power supply.
- The Arduino ESP32 core and the ESP32Servo library.
- An external, stable fixture that can move the original remote's steering wheel and trigger without damaging or permanently changing it.

The sketch advertises as `SALARX-RC-BRIDGE` and receives the app's SPP commands. Servo pin and travel settings are example values and must be calibrated for the chosen board and mechanical fixture. Do not assume they fit the remote as-is. Ensure the fixture cannot press the remote's controls unexpectedly.

## What is and is not implemented

Implemented in source:
- Android Bluetooth Classic SPP connection to a paired bridge.
- Independent steering and throttle sliders.
- Combined command format and periodic heartbeat.
- ESP32 firmware to translate those commands into two servo positions.
- Neutral failsafe on lost commands or disconnected Bluetooth.

Not yet completed or verified:
- Physical actuator cradle/linkages for this exact transmitter.
- Servo calibration against the remote's wheel and trigger.
- Hardware power design and physical fit.
- End-to-end test proving the car responds.

This project does **not** claim the phone directly transmits the car's proprietary 2.4GHz packets. The workaround relies on the untouched original remote doing that transmission.

## Build Android APK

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

## Pairing and use

1. Pair the ESP32 bridge named `SALARX-RC-BRIDGE` in Android Bluetooth settings.
2. Open SALARX RC and grant Bluetooth permission.
3. Select the bridge and connect.
4. The app controls the external actuators; the original remote then controls the car.
5. Test with the car's drive wheels safely clear of the ground and follow safe RC operating practices.

## Project details

- App: SALARX RC
- Application ID: `com.salarx.rc`
- Minimum Android: 6.0 (API 23)
- Target SDK: 35
- Version: 0.2.0 (workaround prototype)

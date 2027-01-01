/*
 * SALARX RC - external original-remote actuator bridge
 *
 * This is a workaround architecture, NOT a direct RF transmitter.
 * An ESP32 receives Bluetooth commands from the Android app and drives
 * two small servos in an external fixture that physically operates the
 * stock transmitter's steering wheel and throttle trigger.
 *
 * The stock transmitter remains responsible for its own 2.4GHz protocol.
 * Do not connect this board to the car's internal electronics.
 *
 * Requires an original ESP32 board with Bluetooth Classic SPP and the
 * ESP32Servo Arduino library. ESP32-C3/S2/S3 boards do not provide the
 * same Bluetooth Classic SPP support.
 *
 * Servo positions and mechanical linkage MUST be calibrated for the
 * particular remote before fitting/operating. The defaults below are
 * placeholders, not known-safe positions for every transmitter.
 */

#include <Arduino.h>
#include "BluetoothSerial.h"
#include <ESP32Servo.h>

#if !defined(CONFIG_BT_ENABLED) || !defined(CONFIG_BLUEDROID_ENABLED)
#error "Bluetooth Classic is not enabled on this ESP32 target."
#endif

BluetoothSerial SerialBT;
Servo steeringServo;
Servo throttleServo;

static const int STEERING_PIN = 18;
static const int THROTTLE_PIN = 19;

// Calibrate these values for the external fixture with the car switched OFF.
// Keep servo movement small initially; never force the remote's controls.
static const int STEER_CENTER = 90;
static const int STEER_LEFT = 65;
static const int STEER_RIGHT = 115;
static const int THROTTLE_NEUTRAL = 90;
static const int THROTTLE_REVERSE = 75;
static const int THROTTLE_FORWARD = 105;

static const unsigned long FAILSAFE_MS = 700;
unsigned long lastCommandMs = 0;
int steeringValue = 0;  // -100 left, 0 center, +100 right
int throttleValue = 0;  // -100 reverse, 0 neutral, +100 forward
String inputLine;

int mapClamped(int value, int low, int high) {
  value = constrain(value, -100, 100);
  return map(value, -100, 100, low, high);
}

void applyControls() {
  steeringServo.write(mapClamped(steeringValue, STEER_LEFT, STEER_RIGHT));
  throttleServo.write(mapClamped(throttleValue, THROTTLE_REVERSE, THROTTLE_FORWARD));
}

void neutralControls() {
  steeringValue = 0;
  throttleValue = 0;
  steeringServo.write(STEER_CENTER);
  throttleServo.write(THROTTLE_NEUTRAL);
}

void parseCommand(String line) {
  line.trim();
  if (!line.startsWith("C,")) return;

  const int comma = line.indexOf(',', 2);
  if (comma < 0) return;

  steeringValue = constrain(line.substring(2, comma).toInt(), -100, 100);
  throttleValue = constrain(line.substring(comma + 1).toInt(), -100, 100);
  lastCommandMs = millis();
  applyControls();
}

void setup() {
  Serial.begin(115200);
  steeringServo.setPeriodHertz(50);
  throttleServo.setPeriodHertz(50);
  steeringServo.attach(STEERING_PIN, 500, 2500);
  throttleServo.attach(THROTTLE_PIN, 500, 2500);
  neutralControls();

  if (!SerialBT.begin("SALARX-RC-BRIDGE")) {
    Serial.println("Bluetooth SPP startup failed.");
  } else {
    Serial.println("Bluetooth SPP ready: SALARX-RC-BRIDGE");
  }
}

void loop() {
  while (SerialBT.available()) {
    const char c = (char)SerialBT.read();
    if (c == '\n') {
      parseCommand(inputLine);
      inputLine = "";
    } else if (c != '\r' && inputLine.length() < 48) {
      inputLine += c;
    } else if (inputLine.length() >= 48) {
      inputLine = "";
    }
  }

  // Stop the external actuator if the app stops sending its heartbeat.
  if (lastCommandMs != 0 && millis() - lastCommandMs > FAILSAFE_MS) {
    neutralControls();
    lastCommandMs = 0;
  }

  // Also neutralize when the phone disconnects.
  if (!SerialBT.hasClient()) {
    neutralControls();
    lastCommandMs = 0;
  }

  delay(5);
}

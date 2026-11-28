# Android Prototype

Kotlin + Jetpack Compose starter for the WiFi Joystick UI.

## Open and run

Open this directory in Android Studio, sync Gradle, and run the `app` configuration on an Android device or emulator.

## Current screens

- Controller: D-pad, A/B, Start/Select and L/R controls.
- Mapping: edit the keyboard key assigned to each control.
- Profiles: create and switch named profiles.
- Connect: simulated PC receiver connection flow.

## Interaction behaviour

Controller buttons are touch controls. Pressing one changes its visual state only; it does not navigate to Mapping. Mapping is a separate tab.

The current implementation keeps profile data in memory. It does not persist profiles, scan QR codes, open a WebSocket, or send keyboard events to a PC.

## Next steps

1. Split the starter into controller, mapping, profiles and connection packages.
2. Add profile persistence and migration-safe storage.
3. Add robust multi-touch press/release state and touch-cancellation handling.
4. Implement typed protocol models.
5. Add QR/manual pairing and authenticated WebSocket transport.
6. Add lifecycle-safe release-all behaviour.

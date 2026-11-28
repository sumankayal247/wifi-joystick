# WiFi Joystick

Turn an Android phone into a configurable wireless keyboard-mapped gamepad for a Windows or Linux PC.

The controller has a D-pad, A, B, Start, Select, L, and R. Each control can be mapped independently to a PC keyboard key. The phone and computer communicate directly over local Wi-Fi, including a phone hotspot. Internet access, cloud accounts, Bluetooth, and USB are not required.

> **Status: Early prototype scaffold.** The Android UI starter and receiver foundation are being prepared. This is not yet a working end-to-end controller. Keyboard injection, production pairing, and platform packaging are not implemented.

## Repository layout

- `android/`: Kotlin + Jetpack Compose Android prototype.
- `receiver/`: Python desktop receiver foundation for Windows/Linux.
- `protocol/`: Shared protocol examples and schema notes.
- `docs/`: Product, architecture, security, testing, setup, and compatibility decisions.

## First development run

### Android

1. Open the `android/` directory in Android Studio.
2. Allow Gradle sync and install the Android SDK requested by the project.
3. Run the `app` configuration on an Android device or emulator.

The current app is a local UI prototype. Controller buttons show pressed state; tapping them does not navigate to mapping. Mapping is a separate tab. Profiles and connection status are prototype state, not yet connected to the receiver.

### Desktop receiver

See [receiver/README.md](receiver/README.md). The Python project currently provides a protocol and authenticated WebSocket foundation only. It does not inject keyboard input yet.

## Core design

1. Start the receiver on the PC.
2. Connect the PC to the phone's hotspot (or the same trusted Wi-Fi network).
3. Pair the Android app with the receiver.
4. Press the virtual controls. The receiver will eventually translate authenticated events into OS keyboard input.

This is **keyboard emulation**, not a native Xbox/XInput/DirectInput/Linux virtual gamepad. Games that require a real gamepad device may not recognize it.

## Platform targets

- Android app: Android only for the first release.
- Desktop receiver: Windows and Linux.
- Samsung Tizen TV + RetroArch: exploratory compatibility target only. It is not part of the PC receiver MVP; see [platform compatibility](docs/PLATFORM_COMPATIBILITY.md).

## Documentation

- [Product and engineering plan](docs/PLAN.md)
- [Architecture](docs/ARCHITECTURE.md)
- [Protocol](docs/PROTOCOL.md)
- [Security](docs/SECURITY.md)
- [Testing](docs/TESTING.md)
- [Setup and troubleshooting](docs/SETUP.md)
- [Platform compatibility](docs/PLATFORM_COMPATIBILITY.md)
- [Android prototype](android/README.md)
- [Desktop receiver](receiver/README.md)

## Development status

| Area | Status |
|---|---|
| Product scope and engineering plan | Documented |
| Android Compose UI prototype | Starter implementation |
| Android profile persistence | Not implemented |
| WebSocket protocol foundation | In progress |
| Pairing and device authentication | Foundation only |
| Windows keyboard injection | Not implemented |
| Linux keyboard injection | Not implemented |
| Tizen/RetroArch compatibility | Research required |
| Automated tests | Initial protocol tests |

## Security principles

The receiver must authenticate a paired device before accepting input. It must never expose unauthenticated keyboard injection, arbitrary command execution, or cloud relay functionality. Do not expose the receiver port to untrusted networks.

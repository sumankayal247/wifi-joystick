# WiFi Joystick

Turn your Android phone into a configurable wireless gamepad for a Windows or Linux PC. Its D-pad, A, B, Start, Select, L, and R controls each map to a keyboard key on the computer.

The intended setup is simple: enable the phone's hotspot, connect the PC to it, pair the app with the desktop receiver, and control the PC without Bluetooth, USB, internet access, or a cloud account.

> **Project status: Planning.** No working app or receiver is available yet. See [the engineering plan](docs/PLAN.md) for scope, architecture, milestones, risks, and acceptance criteria.

## Planned features

- Android-only app with a fixed D-pad, A, B, Start, Select, L, and R controller layout.
- Independently configurable keyboard mapping for every on-screen control.
- Saved profiles for different games.
- Lightweight Windows/Linux desktop receiver.
- Local WebSocket communication over the phone hotspot or another shared Wi-Fi network.
- QR/manual pairing with authentication.
- Customizable controls and profiles for games, media, and desktop shortcuts.
- Multi-touch input and automatic release of held keys when the connection is interrupted.

## How it is expected to work

1. Start the receiver on the PC.
2. Enable the Android phone hotspot and connect the PC to it.
3. Pair the Android app with the receiver using its QR code or local address.
4. Use the on-screen gamepad; the receiver translates authenticated local-network messages into the configured OS keyboard events.

An internet connection is not required. Every on-screen control can be mapped to a keyboard key on the PC. This is keyboard emulation, not a native XInput/DirectInput/Linux virtual gamepad, so games that require a real gamepad device may not recognize it. Linux input injection differs between X11 and Wayland, so support will be documented per tested backend.

## Project documentation

- [Full product and engineering plan](docs/PLAN.md)

## Development status

| Area | Status |
|---|---|
| Product/architecture plan | In progress |
| Android application | Not started |
| Desktop receiver | Not started |
| Network protocol | Not started |
| Windows support | Not started |
| Linux support | Not started |
| Automated tests | Not started |

## Security

The receiver is intended to accept input only from explicitly paired devices. It must not expose unauthenticated keyboard injection, arbitrary command execution, or cloud relay functionality.

## License

No license has been selected yet. Until a license is added, normal copyright restrictions apply.

# Architecture

## System overview

```text
Android phone
  Compose UI → controller state/profile store → WebSocket + pairing
                    │
                    └──── Local Wi-Fi / phone hotspot ────┐
                                                         ▼
Desktop receiver (Windows/Linux)
  WebSocket → authentication → protocol validation → input dispatcher
                                                        │
                                      Windows SendInput / Linux uinput
                                                        ▼
                                                 PC game/app
```

The network protocol must not depend on Android UI classes or OS-specific input APIs. The receiver's platform adapter must not know about WebSocket details.

## Android application

- Kotlin and Jetpack Compose + Material 3.
- Main screens: Controller, Mapping, Profiles, Connect.
- Stable control IDs: `dpad_up`, `dpad_down`, `dpad_left`, `dpad_right`, `a`, `b`, `start`, `select`, `l`, `r`.
- Every control has an independently configurable keyboard mapping.
- Controller presses are touch interactions, not navigation actions. Mapping is accessed separately.
- Multi-touch must support simultaneous holds, such as a D-pad direction plus A.
- Switching profiles must release held keys before applying new mappings.
- Persist profiles and trusted receiver identities locally in a later implementation phase. Store pairing secrets using Android Keystore-backed encryption.

Suggested packages as the app grows:

- `controller/`: control IDs, press/release state, multi-touch lifecycle.
- `mapping/`: keyboard key model and mapping editor.
- `profiles/`: named profiles and persistence.
- `connection/`: WebSocket lifecycle, pairing, reconnect and diagnostics.
- `protocol/`: typed messages and serialization.
- `ui/`: Compose screens and reusable controller components.

The first `MainActivity.kt` is intentionally a compact UI starter. Split it into these packages as implementation grows.

## Desktop receiver

Python is the initial implementation language.

- `core/`: protocol validation, authentication, session lifecycle and dispatch.
- `input/`: platform-neutral input backend interface.
- `platform/`: Windows and Linux implementations.
- `server/`: WebSocket listener and connection lifecycle.
- `tests/`: protocol, authentication, input lifecycle and integration tests.

The current server requires an explicit development token and does not inject keyboard events.

### Platform input

- Windows: native `SendInput` keyboard events.
- Linux: investigate `uinput` first; it may require device permissions or a udev rule. An X11-specific fallback may be considered.
- Wayland: do not claim support until tested against real compositors and input policies. The developer's Ubuntu environment uses Wayland, so this is a required validation target.
- Input backend failures must fail closed.

## Transport

Use WebSocket over the local network. JSON is preferred initially. The phone hotspot is a convenient network, not a special transport. The implementation must also work on a normal trusted Wi-Fi LAN.

Do not assume a fixed hotspot subnet or PC IP address. Pairing QR data should contain the receiver's actual reachable address, port, protocol version, and a short-lived pairing challenge. Do not put a long-lived device secret in a QR code.

## Tizen/RetroArch

Samsung Tizen TV is exploratory, not another assumed PC receiver target. A Tizen app or supported RetroArch input interface may be needed. Do not assume the Python PC receiver can run on Tizen or that Tizen exposes system-wide keyboard injection. See [Platform compatibility](PLATFORM_COMPATIBILITY.md).

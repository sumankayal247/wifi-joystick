# Testing Strategy

## Android UI and touch

- Each of the ten controls responds to touch.
- Pressing a controller button never navigates to Mapping.
- Mapping is opened through a separate navigation action.
- Pressed visual state appears while the finger is down and clears on release.
- Multi-touch works for D-pad + face/shoulder buttons.
- Touch cancellation and app interruption release held controls.
- Switching profiles while controls are held safely releases the old mapping first.
- Every control can be mapped independently.
- Duplicate mappings are allowed but correctly reference-counted by the receiver.
- Profiles survive app restarts after persistence is implemented.

## Network and pairing

- Phone hotspot with PC connected.
- Normal Wi-Fi router.
- No internet access.
- Invalid address, expired pairing challenge and incorrect token.
- Unauthenticated input rejected.
- Firewall blocked and client-isolation scenarios.
- Wi-Fi toggled off/on and hotspot restarted.
- Reconnect and receiver restart.
- Oversized and malformed messages rejected.

## Input lifecycle

- Tap, long hold, rapid repeated press and simultaneous controls.
- Two controls mapped to one key.
- Releasing one of two same-key controls must not release the key prematurely.
- Disconnect while controls are held.
- Receiver shutdown, app backgrounding and process termination.
- Heartbeat timeout and release-all.
- Confirm no stuck keys remain after every failure scenario.

## Desktop platforms

- Windows 10 and Windows 11.
- Linux X11 and Wayland tested separately.
- Record distribution, kernel, desktop environment, compositor and input backend.
- Test keyboard layouts and modifier combinations.
- Do not mark a Linux session supported until input is verified in a text editor and a game.

## Tizen exploration

- Confirm RetroArch installation route and launch method.
- Confirm whether a companion Tizen app can be installed and run.
- Verify a supported input path into RetroArch before implementing a Tizen receiver.
- Do not assume a browser WebSocket can generate system-wide keyboard/gamepad events.

## Definition of done

A feature needs implementation, focused tests, documented platform requirements, safe disconnect behaviour, and no stuck keys. A one-time manual success is not sufficient.

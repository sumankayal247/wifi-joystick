# WiFi Joystick: Product and Engineering Plan

> Status: Planning
> Last updated: 2026-11-28

## 1. Product vision

WiFi Joystick turns an Android phone into a low-latency wireless keyboard, mouse, and game controller for a nearby Windows or Linux PC. The phone can create the Wi-Fi hotspot; the PC joins that hotspot; both devices communicate directly over the local network. No internet connection, cloud account, Bluetooth, or USB cable is required for normal operation.

**Core promise:** connect the PC to the phone's hotspot, pair once, and use the phone as a configurable input device.

This is a local-network input tool, not a screen-mirroring or general remote-desktop product.

## 2. Goals and non-goals

### Goals
- Android-first mobile controller with a touch-friendly, configurable layout.
- Windows and Linux desktop receiver.
- Fully offline operation after installation.
- Keyboard key-down/key-up events, mouse movement, clicks, scroll, and gamepad-style controls.
- Custom profiles for games, media, presentations, and desktop shortcuts.
- Low input latency and reliable release behaviour when the connection drops.
- Explicit, authenticated pairing. Never expose an unauthenticated input endpoint.
- Lightweight receiver that is straightforward to install.

### Non-goals for the first release
- Remote desktop, screen/audio streaming, or file transfer.
- iOS support in the MVP.
- Internet-based control, cloud relay, accounts, or telemetry.
- Kernel-level virtual gamepad drivers in the MVP.
- Arbitrary shell commands or remote execution.

## 3. User experience

### First-time setup
1. Install and open the receiver on the PC.
2. Start the Android phone's Wi-Fi hotspot.
3. Connect the PC to that hotspot.
4. Open the receiver. It shows the PC's local IP address, listening port, and a short-lived pairing QR code.
5. Scan the QR code in the Android app, or enter the address and pairing code manually.
6. Approve pairing on the PC.
7. The app opens the controller screen and remembers the trusted PC for future connections.

The app must explain that the phone and PC need to be on the same local network. Internet access is not required.

### Everyday use
- Open the app and select a paired PC.
- Connect and see a clear connected/disconnected state.
- Select a controller profile.
- Press and hold controls for continuous input; release them to send key-up events.
- Disconnect from the app or receiver at any time.

### Hotspot and network caveats
- The PC normally receives a private IP address from the phone hotspot. The receiver must display its actual reachable LAN address rather than assume a fixed subnet.
- Android hotspot implementations differ. Client isolation, firewall rules, VPNs, or OEM networking behaviour can prevent peer-to-peer traffic. Include connection diagnostics and troubleshooting.
- Do not depend on internet connectivity or public DNS.
- QR pairing is the reliable first-run path. Automatic discovery (mDNS/broadcast) is optional and must not be required for MVP.

## 4. Proposed architecture

Keep the mobile UI, transport protocol, receiver, and OS input injection separate.

### Android app
- Native Android app using Kotlin.
- Jetpack Compose for the controller UI.
- OkHttp WebSocket (or an equivalent maintained WebSocket client) for local communication.
- Local persistence for trusted PC pairings and controller profiles.
- QR scanner for pairing; manual IP/port entry remains available.
- Use a foreground connection service only when needed for a persistent active session.

Suggested modules:
- connection: pairing, WebSocket lifecycle, reconnect and diagnostics.
- protocol: typed messages and validation.
- controller: keyboard, mouse, joystick and profile state.
- profiles: built-in layouts and custom layout persistence.
- ui: pairing, connection, controller, settings and help screens.

### Desktop receiver
Build a small Python receiver for the MVP to keep development and packaging simple. Keep the network/protocol layer independent from platform-specific input injection.

- Async WebSocket server bound to the local network interface (0.0.0.0), with a configurable port.
- Pairing manager and per-device authentication token.
- Input dispatcher with strict message validation and rate limits.
- Windows: native Windows SendInput API for keyboard and mouse.
- Linux: investigate uinput for reliable system-wide input; use a clearly documented X11-compatible fallback if useful.
- Small local UI or tray interface showing status, address, pairing QR/code, connected device, and stop/disconnect control.
- Package as a Windows installer/executable and Linux AppImage or equivalent after the receiver is stable.

**Linux limitation:** input injection differs between X11 and Wayland. uinput may require device permissions or a udev rule and can be blocked by system policy. Do not claim universal Wayland support until it is tested on real desktop sessions. Detect the session/backend and explain required setup.

### Network and protocol
- WebSocket over the local network; JSON messages initially for easy inspection and debugging.
- Version every message envelope so app and receiver can reject incompatible protocol versions.
- Use explicit key_down and key_up events, not just repeated key presses.
- Use normalized coordinates for mouse movement and joystick axes in the range -1.0 to 1.0.
- Include sequence numbers or timestamps where useful for diagnosing stale/reordered input.
- Coalesce high-frequency pointer/axis updates; never queue an unbounded backlog.
- Send a heartbeat while connected.
- On disconnect, timeout, app backgrounding, receiver shutdown, or protocol error, release every held key/button and neutralize axes.
- Validate every key/button against an allowlist. No arbitrary command execution.

Illustrative message envelope (finalize in the protocol specification):

~~~json
{
  "version": 1,
  "type": "key_down",
  "sequence": 42,
  "payload": { "key": "W" }
}
~~~

## 5. Security and privacy

- Pairing requires a short-lived one-time code and explicit approval on the PC.
- Generate a random per-device token after pairing; store it securely on Android and in the receiver's local configuration.
- Never accept input events before authentication.
- Bind to LAN interfaces only; do not expose a public relay or cloud endpoint.
- Provide a visible connected-device indicator and immediate disconnect/stop control.
- Rate-limit messages and cap payload sizes.
- Reject unknown message types, invalid keys, malformed payloads, and unsupported protocol versions.
- Do not log keystroke contents. Diagnostic logs should contain connection and error metadata only.
- Document firewall prompts and safe network use. Pair only on networks the user controls.

## 6. Feature scope

### MVP (first usable release)
1. Pair Android app to the PC receiver using QR/manual connection and a one-time code.
2. Show connection status and a basic connection test.
3. Keyboard pad with configurable keys and correct press/release behaviour.
4. Basic mouse pad: pointer movement, left/right click, and scroll.
5. Built-in profiles: General Keyboard, Media, and WASD Gamepad.
6. Windows receiver support.
7. Linux receiver support for at least one explicitly documented backend, with honest X11/Wayland status.
8. Emergency release-all behaviour and disconnect button.
9. Offline operation and basic installation/troubleshooting documentation.

### Post-MVP
- Custom button layout editor and per-game profiles.
- Multi-touch virtual joystick with configurable dead zone and sensitivity.
- Mouse sensitivity/acceleration settings and drag support.
- Additional media and presentation profiles.
- Optional mDNS discovery, only as a convenience over QR/manual pairing.
- Linux backend improvements and broader Wayland testing.
- Signed installers, auto-start option, and update mechanism.
- Native virtual gamepad support (for games that require an actual XInput/DirectInput or Linux gamepad device), investigated as a separate milestone. Keyboard-emulated WASD is not equivalent to a real gamepad.

## 7. Delivery phases and acceptance criteria

### Phase 0: Technical validation
- Verify phone hotspot to PC local connectivity on the target Android device.
- Prove the PC receiver can accept a local WebSocket connection.
- Prove key down/up injection on Windows and the chosen Linux backend.
- Test firewall behaviour, reconnects, and disconnect cleanup.
- Record tested OS versions and limitations before committing to final implementation choices.

**Exit:** a tiny end-to-end prototype sends one key press and release from Android to the PC without internet access.

### Phase 1: Protocol and receiver foundation
- Write a protocol specification and message validation tests.
- Implement pairing, authentication, heartbeat, rate limiting, and release-all.
- Implement Windows input adapter and Linux adapter behind a shared interface.
- Add receiver status UI/CLI and diagnostic output.

**Exit:** authenticated test client can send keyboard and mouse events; unauthenticated clients cannot.

### Phase 2: Android MVP
- Build pairing and connection screens.
- Build keyboard, mouse, and basic WASD controller screens.
- Implement press/release lifecycle, touch cancellation, and app lifecycle handling.
- Save trusted PCs and built-in profile selection.

**Exit:** Android app controls a PC reliably over the phone hotspot in repeated manual tests.

### Phase 3: Reliability and packaging
- Test hotspot reconnect, Wi-Fi loss, app backgrounding, PC sleep/wake, and receiver shutdown.
- Verify no stuck keys/buttons after every failure scenario.
- Package Windows and Linux receiver builds.
- Add setup guides, troubleshooting, and security documentation.

**Exit:** a new user can install, pair, use, disconnect, and recover without developer tools.

### Phase 4: Customization and advanced input
- Profile editor and button mapping.
- Adjustable joystick dead zone, sensitivity, and repeat behaviour.
- Optional discovery and additional Linux input backends.
- Investigate true virtual gamepad support separately.

**Exit:** users can create and export reusable layouts without compromising connection safety.

## 8. Test strategy

### Network tests
- Phone hotspot with PC as the only client.
- Phone and PC on a normal Wi-Fi router.
- No internet access.
- Wrong IP, wrong pairing code, expired code, firewall blocked, and client isolation.
- Wi-Fi toggled off/on and hotspot restarted.

### Input tests
- Short tap, long hold, rapid repeated presses, simultaneous keys, multi-touch, and touch cancellation.
- Mouse movement, clicks, drag, and scroll.
- Disconnect while a key or mouse button is held.
- Receiver crash or Android app process termination.
- Verify release-all always runs and no stuck input remains.

### Platform tests
- Windows 10/11, including permission/firewall prompts.
- Linux X11 and Wayland tested separately; record desktop environment and input backend.
- Different keyboard layouts and modifier combinations.

### Security tests
- No input before successful pairing/authentication.
- Invalid and oversized messages rejected.
- Expired/replayed pairing codes rejected.
- Rate limits enforced.
- No keystroke contents in logs.

## 9. Repository structure (proposed)

~~~text
wifi-joystick/
├── README.md
├── docs/
│   ├── PLAN.md
│   ├── ARCHITECTURE.md
│   ├── PROTOCOL.md
│   ├── SECURITY.md
│   ├── TESTING.md
│   └── SETUP.md
├── android/                 # Kotlin Android application
├── receiver/                # Python desktop receiver
│   ├── core/
│   ├── input/
│   └── platform/
├── scripts/
└── .gitignore
~~~

The structure is a target, not a requirement to create every directory immediately. Add files only when their phase begins.

## 10. Key decisions and open questions

| Topic | Initial decision | Revisit when |
|---|---|---|
| Mobile platform | Android first, Kotlin | iOS is explicitly in scope |
| Mobile UI | Jetpack Compose | Prototype proves a concrete blocker |
| Transport | WebSocket on LAN | Measurements show it is insufficient |
| Pairing | QR + one-time approval | Discovery is added as optional convenience |
| Receiver | Python MVP with platform adapters | Packaging/performance justifies a rewrite |
| Windows input | Native SendInput | Testing identifies limitations |
| Linux input | uinput preferred; X11 fallback where appropriate | Phase 0 backend tests |
| Gamepad | Keyboard-emulated controls first | A game requires a real virtual gamepad |

### Decisions required before implementation
- Confirm Android-only for the first release.
- Confirm whether keyboard/mouse control is the first priority or whether actual gamepad emulation is required immediately.
- Choose the first Linux desktop session/backend to support based on Phase 0 tests.

## 11. Definition of done

A feature is not complete merely because it works once on the developer's machine. It must have:
- Implementation and focused tests.
- Documented platform requirements and limitations.
- Safe failure/disconnect behaviour.
- No stuck keys or buttons.
- No unauthenticated input path.
- Updated setup or protocol documentation where applicable.

## Recommended first milestone

Build only the Phase 0 vertical slice: Android sends one authenticated test command over the phone hotspot, and the PC receiver injects and releases one harmless key. Validate Windows and the intended Linux session before expanding the UI. This de-risks the network and OS-input pieces before investing in a polished controller.

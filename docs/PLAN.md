| Mobile platform | Android only, Kotlin | Revisit only if iOS is explicitly requested |
| Mobile UI | Jetpack Compose | Prototype proves a concrete blocker |
| Controller | Fixed D-pad, A/B, Start/Select, L/R layout | User research supports a different standard layout |
| Mapping | Every control maps to a configurable PC keyboard key | A distinct input mode is deliberately added |
| Transport | WebSocket on LAN | Measurements show it is insufficient |
| Pairing | QR + one-time approval | Discovery is added as optional convenience |
| Receiver | Python MVP with platform adapters | Packaging/performance justifies a rewrite |
| Windows input | Native SendInput | Testing identifies limitations |
| Linux input | uinput preferred; X11 fallback where appropriate | Phase 0 backend tests |
| Gamepad emulation | Not in MVP; send keyboard events only | A separate native gamepad requirement is validated |# WiFi Joystick: Product and Engineering Plan

> Status: Planning
> Last updated: 2026-11-28

## 1. Product vision

WiFi Joystick turns an Android phone into a configurable on-screen gamepad for a Windows or Linux laptop/PC. The controller has a D-pad, A, B, Start, Select, L, and R buttons. Each on-screen control can be mapped independently to a keyboard key on the computer. For example, D-pad Up could send W, A could send J, and Start could send Enter. These are user-configurable mappings, not hard-coded defaults.

The phone can create the Wi-Fi hotspot; the PC joins it; both devices communicate directly over the local network. No internet connection, cloud account, Bluetooth, or USB cable is required for normal operation.

**Core promise:** connect the PC to the phone's hotspot, pair once, configure the buttons, and use the phone as a wireless keyboard-mapped gamepad.

This is a focused input controller, not a remote desktop, mouse controller, or true virtual gamepad device. The MVP sends ordinary keyboard events, so games that require XInput, DirectInput, or a Linux gamepad device will not necessarily recognize it as a physical gamepad.

## 2. Goals and non-goals

### Goals
- Android-only mobile app for the first release, built around a fixed virtual gamepad layout.
- Required controls: D-pad Up/Down/Left/Right, A, B, Start, Select, L, and R.
- Every control independently remappable to a supported keyboard key on the connected PC.
- Windows and Linux desktop receiver.
- Fully offline operation after installation.
- Correct key-down/key-up handling, including simultaneous button presses and multi-touch.
- Save multiple named mapping profiles for different games.
- Low input latency and reliable release behaviour when the connection drops.
- Explicit, authenticated pairing. Never expose an unauthenticated input endpoint.
- Lightweight receiver that is straightforward to install.

### Non-goals for the first release
- iOS support.
- Mouse, trackpad, pointer, or scroll controls.
- Remote desktop, screen/audio streaming, or file transfer.
- Internet-based control, cloud relay, accounts, or telemetry.
- Native virtual gamepad/XInput/DirectInput/uinput gamepad emulation.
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
- Open the gamepad screen with D-pad, A, B, Start, Select, L, and R.
- Open button mapping settings to assign a PC keyboard key to each on-screen control.
- Select or switch a saved profile for the current game.
- Press and hold controls for continuous input; release them to send key-up events.
- Support simultaneous touches, such as holding a D-pad direction while pressing A.
- Disconnect from the app or receiver at any time.

### Button mapping experience
- Show each controller control with its current keyboard assignment.
- Tapping a control's mapping opens a key-capture screen. The user presses the desired key on the PC keyboard, or chooses it from an on-screen key picker if remote capture is unavailable.
- Make clear that mappings are keyboard keys, not physical gamepad button identities.
- Prevent ambiguous duplicate mappings by allowing them with a visible warning, rather than silently changing another control.
- Provide sensible starter profiles, but allow every mapping to be edited.
- Include a restore-defaults action per profile.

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
- controller: fixed gamepad controls, touch state, key mapping and simultaneous presses.
- profiles: built-in mappings and custom profile persistence.
- ui: pairing, connection, gamepad, mapping editor, profile selection, settings and help screens.

### Desktop receiver
Build a small Python receiver for the MVP to keep development and packaging simple. Keep the network/protocol layer independent from platform-specific keyboard input injection.

- Async WebSocket server bound to the local network interface (0.0.0.0), with a configurable port.
- Pairing manager and per-device authentication token.
- Input dispatcher with strict message validation and rate limits.
- Windows: native Windows SendInput API for keyboard events.
- Linux: investigate uinput for reliable system-wide keyboard input; use a clearly documented X11-compatible fallback if useful.
- Small local UI or tray interface showing status, address, pairing QR/code, connected device, and stop/disconnect control.
- Package as a Windows installer/executable and Linux AppImage or equivalent after the receiver is stable.

**Linux limitation:** input injection differs between X11 and Wayland. uinput may require device permissions or a udev rule and can be blocked by system policy. Do not claim universal Wayland support until it is tested on real desktop sessions. Detect the session/backend and explain required setup.

### Network and protocol
- WebSocket over the local network; JSON messages initially for easy inspection and debugging.
- Version every message envelope so app and receiver can reject incompatible protocol versions.
- Use explicit key_down and key_up events, not just repeated key presses.
- Identify controller controls by stable IDs (dpad_up, dpad_down, dpad_left, dpad_right, a, b, start, select, l, r); the Android app resolves each ID to the user's configured keyboard key.
- Include sequence numbers or timestamps where useful for diagnosing stale/reordered input.
- Support multiple simultaneously held controls without duplicate or premature key-up events. If two controls map to the same key, keep that key held until both controls are released.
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
3. Render the fixed controller: D-pad, A, B, Start, Select, L, and R.
4. Allow each controller control to be mapped independently to a PC keyboard key.
5. Include editable starter profiles, including a basic WASD game profile.
6. Handle press, hold, release, multi-touch, touch cancellation, and simultaneous mapped keys correctly.
7. Windows receiver support.
8. Linux receiver support for at least one explicitly documented backend, with honest X11/Wayland status.
9. Emergency release-all behaviour and disconnect button.
10. Offline operation and basic installation/troubleshooting documentation.

### Post-MVP
- More controller themes, button sizes, and optional repositioning/resizing while retaining the standard controls.
- Import/export and backup of profiles.
- Optional per-game profile selection or launch shortcuts, without arbitrary command execution.
- Optional mDNS discovery, only as a convenience over QR/manual pairing.
- Additional Linux backend improvements and broader Wayland testing.
- Signed installers, auto-start option, and update mechanism.
- Investigate native virtual gamepad support separately only if there is a demonstrated need. It is not part of the keyboard-mapping MVP.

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

**Exit:** authenticated test client can send mapped keyboard events; unauthenticated clients cannot.

### Phase 2: Android MVP
- Build pairing and connection screens.
- Build the fixed D-pad + A/B + Start/Select + L/R controller screen.
- Implement per-control keyboard mapping and profile persistence.
- Implement press/release lifecycle, multi-touch, touch cancellation, and app lifecycle handling.
- Save trusted PCs and built-in profile selection.

**Exit:** Android app controls a PC reliably over the phone hotspot, with user-configured key mappings, in repeated manual tests.

### Phase 3: Reliability and packaging
- Test hotspot reconnect, Wi-Fi loss, app backgrounding, PC sleep/wake, and receiver shutdown.
- Verify no stuck keys/buttons after every failure scenario.
- Package Windows and Linux receiver builds.
- Add setup guides, troubleshooting, and security documentation.

**Exit:** a new user can install, pair, use, disconnect, and recover without developer tools.

### Phase 4: Customization and advanced input
- Expand profile editing, import/export, and controller appearance options.
- Optional discovery and additional Linux input backends.
- Investigate true virtual gamepad support separately only if required.

**Exit:** users can create and export reusable keyboard-mapping profiles without compromising connection safety.

## 8. Test strategy

### Network tests
- Phone hotspot with PC as the only client.
- Phone and PC on a normal Wi-Fi router.
- No internet access.
- Wrong IP, wrong pairing code, expired code, firewall blocked, and client isolation.
- Wi-Fi toggled off/on and hotspot restarted.

### Input tests
- Short tap, long hold, rapid repeated presses, simultaneous controls, multi-touch, and touch cancellation.
- Verify every on-screen control sends its configured key and no control has a hard-coded PC key.
- Two or more controls mapped to the same key, ensuring the key is released only after all mapped controls are released.
- Change profiles while connected and ensure currently held keys are safely released before applying new mappings.
- Disconnect while one or more keys are held.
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
| Mobile platform | Android only, Kotlin | Revisit only if iOS is explicitly requested |
| Mobile UI | Jetpack Compose | Prototype proves a concrete blocker |
| Controller | Fixed D-pad, A/B, Start/Select, L/R layout | User research supports a different standard layout |
| Mapping | Every control maps to a configurable PC keyboard key | A distinct input mode is deliberately added |
| Transport | WebSocket on LAN | Measurements show it is insufficient |
| Pairing | QR + one-time approval | Discovery is added as optional convenience |
| Receiver | Python MVP with platform adapters | Packaging/performance justifies a rewrite |
| Windows input | Native SendInput keyboard events | Testing identifies limitations |
| Linux input | uinput preferred; X11 fallback where appropriate | Phase 0 backend tests |
| Gamepad emulation | Not in MVP; send keyboard events only | A separate native gamepad requirement is validated |

### Confirmed product decisions
- Mobile platform: Android only.
- Controller scope: fixed on-screen D-pad, A, B, Start, Select, L, and R.
- Mapping behaviour: every on-screen control is configurable to send a keyboard key to the laptop/PC.
- Input model: keyboard emulation, not native virtual gamepad emulation.
- Desktop targets: Windows and Linux; Linux backend support must be validated and documented.

### Still to decide
- Which Linux desktop session/backend is the first supported target, based on Phase 0 tests.
- Final visual design and whether users can resize/reposition controls in the first release.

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


## 12. Prototype repository preparation

The `prototype/foundation` branch adds the first Android Compose UI starter, a Python receiver protocol/authentication scaffold, developer setup notes, and focused protocol tests. These are foundations, not a completed end-to-end product. The Android app does not yet connect to the receiver, and the receiver deliberately rejects input injection until a tested platform backend is implemented.

Prototype interaction rule: pressing a controller control only displays its pressed state. Mapping is a separate destination and must never open merely because a gamepad button is touched. See [Prototype Scope](PROTOTYPE_SCOPE.md).

Samsung Tizen TV with RetroArch is tracked separately as an experimental compatibility target. It is not included in the Windows/Linux MVP until the installed RetroArch build and a supported network input path are verified. See [Platform Compatibility](PLATFORM_COMPATIBILITY.md).

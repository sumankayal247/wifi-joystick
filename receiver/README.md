# Desktop Receiver Foundation

Python foundation for the Windows/Linux receiver.

## Current status

This package provides a small authenticated WebSocket server and protocol validation boundary. It does **not** yet inject keyboard input, perform QR pairing, or provide a tray UI. It is not ready for everyday gameplay.

## Requirements

- Python 3.10+
- A long random token supplied through `WIFI_JOYSTICK_TOKEN`

## Install

```bash
python -m venv .venv
source .venv/bin/activate
python -m pip install -e ".[dev]"
```

## Run locally

```bash
WIFI_JOYSTICK_TOKEN="use-a-long-random-development-token" python -m wifi_joystick_receiver
```

The development server listens on `127.0.0.1:8765` by default. To accept connections from the phone, explicitly set `WIFI_JOYSTICK_HOST` to the PC's actual hotspot/LAN IP address. Keep it on a trusted local network and configure the host firewall deliberately.

This development token is a temporary shared-secret mechanism, not production device pairing. The server rejects input events with `input_backend_not_implemented` until a tested OS input backend exists.

## Planned work

1. Replace development-token bootstrap with short-lived QR/manual pairing and explicit approval.
2. Add per-device token storage and revocation.
3. Add input backend interface and release-all accounting.
4. Implement and test Windows SendInput.
5. Validate Linux uinput and X11/Wayland support separately.
6. Add packaging, tray/status UI, and diagnostics.

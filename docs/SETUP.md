# Developer Setup

## Android prototype

Requirements: Android Studio, a compatible Android SDK, and a JDK supported by the configured Android Gradle Plugin.

1. Clone the repository.
2. Open the `android/` directory in Android Studio.
3. Allow Gradle sync to complete.
4. Run the app on a device or emulator.

The prototype runs locally and does not require the desktop receiver. Its connection screen is simulated.

## Python receiver foundation

Requirements: Python 3.10 or newer and pip.

From the repository root:

```bash
cd receiver
python -m venv .venv
source .venv/bin/activate
python -m pip install -e ".[dev]"
```

On Windows PowerShell:

```powershell
.venv\Scripts\Activate.ps1
```

Run protocol tests:

```bash
python -m pytest
```

Start the development receiver on loopback (local machine only):

```bash
WIFI_JOYSTICK_TOKEN="replace-with-a-long-random-token" python -m wifi_joystick_receiver
```

To make it reachable from the phone, explicitly bind it to the PC's hotspot/LAN IPv4 address:

```bash
WIFI_JOYSTICK_TOKEN="replace-with-a-long-random-token" WIFI_JOYSTICK_HOST="192.168.XX.XX" python -m wifi_joystick_receiver
```

PowerShell:

```powershell
$env:WIFI_JOYSTICK_TOKEN = "replace-with-a-long-random-token"
$env:WIFI_JOYSTICK_HOST = "192.168.XX.XX"
python -m wifi_joystick_receiver
```

Replace the example address with the actual IP assigned to the PC by the phone hotspot. The server defaults to `127.0.0.1` so it is not exposed to the LAN accidentally. This is a development foundation, not production pairing. It does not inject keyboard input. Do not expose its port to an untrusted network.

## Hotspot troubleshooting

- Confirm the PC is connected to the phone hotspot.
- Confirm both devices have local IP addresses on a reachable network.
- Check host firewall rules.
- Disable VPN temporarily while diagnosing local connectivity.
- Some Android hotspot implementations isolate connected clients. If local traffic is blocked, test another trusted Wi-Fi network.
- Never expose the receiver to the public internet to work around local connectivity.

## Linux input

Input injection is not implemented yet. The future Linux backend must be tested independently on X11 and Wayland. `uinput` may require permissions and a udev rule. Do not run the receiver as root as a casual workaround.

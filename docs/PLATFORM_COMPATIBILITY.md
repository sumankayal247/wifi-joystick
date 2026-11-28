# Platform Compatibility

## Confirmed MVP targets

### Android phone
- Android-only client.
- Kotlin and Jetpack Compose.
- Local Wi-Fi connection to a paired receiver.

### Windows PC
- Planned keyboard injection backend: native Windows `SendInput`.
- Test Windows 10 and Windows 11.
- Document firewall setup and receiver packaging.

### Linux PC
- Planned first backend: investigate `uinput`.
- An X11-specific fallback may be evaluated.
- Wayland is not assumed to work universally. Validate the actual compositor and permissions.
- Record tested distributions and desktop sessions.

## Exploratory target: Samsung Tizen TV + RetroArch

A separate use case is controlling RetroArch on a Samsung Tizen TV using the Android phone, with RetroArch installed through Developer Mode/SDB. The exact installation route and available input interfaces still need verification.

Do not silently treat the TV as another Windows/Linux PC:

- Tizen does not necessarily support running the same Python receiver used on desktop.
- A Tizen web app or native companion may have different networking and input permissions.
- Browser JavaScript cannot be assumed to synthesize system-wide keyboard events.
- RetroArch may expose a supported remote input interface, but this must be verified for the installed build.
- A TV-specific receiver may be required, or the TV target may remain unsupported.

### Research checklist

1. Identify whether RetroArch is installed as a Tizen package, through TizenBrew, or another route.
2. Record the exact RetroArch build/version and TV model/year.
3. Determine whether the installed build exposes a supported remote input interface.
4. Determine whether a Tizen companion app can be installed and run alongside RetroArch.
5. Prove one harmless test input reaches RetroArch over the local network.
6. Decide whether the TV target needs its own receiver and protocol adapter.

Until these checks pass, Tizen is experimental and unsupported. Keep its implementation out of the Windows/Linux MVP.

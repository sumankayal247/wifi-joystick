# Prototype Scope

## Purpose

Provide a runnable starting point without pretending the complete controller transport is available.

## Android UI prototype

Four destinations:

1. **Controller**: fixed D-pad, A, B, Start, Select, L and R.
2. **Mapping**: select a control and edit its keyboard key.
3. **Profiles**: create and switch named profiles.
4. **Connect**: show the phone-hotspot/PC-receiver setup and a clearly labelled simulated connection state.

## Interaction rules

- Pressing a controller control only changes its pressed visual state.
- Pressing a controller control must never open Mapping.
- Mapping is reached through a separate tab/action.
- A control remains visually pressed for the duration of the touch.
- Multiple controls must be independently touchable at the same time.
- The current starter does not send network messages.
- Profile state in the first starter is in-memory unless persistence is explicitly implemented and tested.

## Receiver foundation

The Python receiver establishes protocol and authentication boundaries. It must not claim to inject keys until a tested Windows/Linux input backend exists.

## Out of scope

- Production pairing and QR scanning.
- Actual WebSocket connection from Android.
- Keyboard injection.
- Background service and auto-start.
- Installer packaging.
- Tizen receiver.

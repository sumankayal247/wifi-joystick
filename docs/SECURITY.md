# Security Model

The receiver can generate keyboard events on the host computer. Treat it as a sensitive input service even though it is intended for a local network.

## Required controls

- Pairing requires a short-lived one-time challenge and explicit PC approval.
- Generate a cryptographically random, high-entropy token for each paired phone.
- Require authentication before accepting input events.
- Store Android tokens using Android Keystore-backed encryption.
- Store receiver secrets with restrictive filesystem permissions.
- Allow individual paired devices to be revoked.
- Show connected-device status and an immediate disconnect/stop control.
- Bind to local network interfaces only. Never expose a public relay.
- Validate messages and keys against strict allowlists.
- Apply message-size limits, rate limits, heartbeat timeouts and connection limits.
- Release every held key on disconnect, timeout, crash recovery, or release-all.
- Do not log authentication tokens or keystroke values.

## Pairing QR

A QR may contain the receiver LAN address and port, protocol version, short-lived random pairing challenge, and expiry metadata. It must not contain a permanent device token. The PC must approve pairing before issuing a device token.

Manual address/code entry must provide the same security properties.

## Network safety

- Pair only on networks the user controls or trusts.
- Document operating-system firewall prompts.
- Do not recommend router port forwarding or public internet exposure.
- A phone hotspot does not guarantee peer-to-peer connectivity; OEM isolation and firewall behaviour must be tested.

## Fail-closed behaviour

If authentication, validation, or the platform input backend fails, reject input and release any keys already held by that session. Never fall back to unauthenticated input.

## Privacy

No cloud account, analytics, telemetry, screen capture, microphone, or remote desktop features are required. Diagnostic logs contain operational metadata only.

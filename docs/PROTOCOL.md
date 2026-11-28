# Local Controller Protocol

Status: Draft v1. All messages are JSON objects sent over an authenticated WebSocket.

## Envelope

Every message includes `version` (initially `1`), `type`, and a `payload` object. Client-originated input messages also include a monotonically increasing `sequence` number. Unknown versions and message types are rejected.

## Connection lifecycle

1. WebSocket connection is established.
2. Client sends an authentication message using its paired device token.
3. Receiver validates the token and responds with `authenticated`.
4. Client and receiver exchange heartbeat messages.
5. Client sends input down/up events.
6. On disconnect, timeout, authentication failure, or receiver shutdown, receiver releases every held key.

## Authentication

```json
{
  "version": 1,
  "type": "authenticate",
  "payload": { "device_token": "BASE64URL_RANDOM_TOKEN" }
}
```

The token is a high-entropy per-device secret created after one-time pairing approval. It must not be logged or included in ordinary diagnostics.

## Input events

```json
{
  "version": 1,
  "type": "key_down",
  "sequence": 42,
  "payload": { "control_id": "dpad_up", "key": "W" }
}
```

```json
{
  "version": 1,
  "type": "key_up",
  "sequence": 43,
  "payload": { "control_id": "dpad_up", "key": "W" }
}
```

The Android app resolves the active profile mapping and sends the resolved key. The receiver validates it against a strict allowlist.

Stable control IDs: `dpad_up`, `dpad_down`, `dpad_left`, `dpad_right`, `a`, `b`, `start`, `select`, `l`, `r`.

## Heartbeat and release-all

```json
{"version":1,"type":"ping","payload":{"client_time_ms":123456}}
```

```json
{"version":1,"type":"release_all","payload":{}}
```

The receiver must release all held keys when a socket closes or the heartbeat timeout expires. A client message is not the only release mechanism.

## Duplicate mappings and held-key accounting

The receiver tracks active controls as well as physical key state. If two controls map to the same key, releasing one control must not release the shared key while the other control remains held. A key-up is emitted only when the active-control reference count for that key reaches zero.

Repeated key-down events for an already-held control should be idempotent. Stale sequence numbers must not cause incorrect release.

## Validation

- Limit message size.
- Validate JSON types and required fields.
- Validate protocol version, message type, sequence, control ID and key name.
- Rate-limit input events.
- Reject input before authentication.
- Never accept shell commands, arbitrary paths, scripts, or executable payloads.
- Never log key values or authentication tokens.

## Open decisions

- Final key-name vocabulary and modifier representation.
- Pairing challenge format and expiration.
- Reconnect/session-resume semantics.
- Whether a future protocol needs explicit monotonic timestamps.

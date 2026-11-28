from __future__ import annotations

from dataclasses import dataclass
from typing import Any
import json

PROTOCOL_VERSION = 1
CLIENT_MESSAGE_TYPES = {"ping", "key_down", "key_up", "release_all"}

CONTROL_IDS = {
    "dpad_up", "dpad_down", "dpad_left", "dpad_right",
    "a", "b", "start", "select", "l", "r",
}

ALLOWED_KEYS = {
    *"ABCDEFGHIJKLMNOPQRSTUVWXYZ",
    *"0123456789",
    "SPACE", "ENTER", "ESCAPE", "TAB", "SHIFT", "CTRL", "ALT",
    "UP", "DOWN", "LEFT", "RIGHT",
}


class ProtocolError(ValueError):
    """Raised when an incoming protocol message is invalid."""


@dataclass(frozen=True)
class InputEvent:
    event_type: str
    control_id: str
    key: str


def parse_message(raw: str) -> dict[str, Any]:
    if not isinstance(raw, str):
        raise ProtocolError("Only text frames are supported")
    if len(raw.encode("utf-8")) > 4096:
        raise ProtocolError("Message too large")
    try:
        message = json.loads(raw)
    except json.JSONDecodeError as exc:
        raise ProtocolError("Invalid JSON") from exc
    if not isinstance(message, dict):
        raise ProtocolError("Message must be an object")
    version = message.get("version")
    if not isinstance(version, int) or isinstance(version, bool) or version != PROTOCOL_VERSION:
        raise ProtocolError("Unsupported protocol version")
    if not isinstance(message.get("type"), str):
        raise ProtocolError("Missing message type")
    if not isinstance(message.get("payload", {}), dict):
        raise ProtocolError("Payload must be an object")
    return message


def validate_input_message(message: dict[str, Any]) -> InputEvent:
    event_type = message["type"]
    if event_type not in {"key_down", "key_up"}:
        raise ProtocolError("Not an input event")

    sequence = message.get("sequence")
    if not isinstance(sequence, int) or isinstance(sequence, bool) or sequence < 0:
        raise ProtocolError("Invalid sequence number")

    payload = message["payload"]
    control_id = payload.get("control_id")
    key = payload.get("key")

    if not isinstance(control_id, str) or control_id not in CONTROL_IDS:
        raise ProtocolError("Unknown control ID")
    if not isinstance(key, str) or key.upper() not in ALLOWED_KEYS:
        raise ProtocolError("Unsupported key")

    return InputEvent(event_type, control_id, key.upper())

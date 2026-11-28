from __future__ import annotations

import asyncio
import hmac
import json
import logging
from typing import Any

from websockets.asyncio.server import ServerConnection, serve

from .protocol import CLIENT_MESSAGE_TYPES, ProtocolError, parse_message, validate_input_message

logging.basicConfig(level=logging.INFO, format="%(asctime)s %(levelname)s %(message)s")
logger = logging.getLogger("wifi_joystick_receiver")


class Session:
    def __init__(self, websocket: ServerConnection, token: str) -> None:
        self.websocket = websocket
        self.token = token
        self.authenticated = False
        self.last_sequence = -1
        self.held_controls: dict[str, str] = {}

    async def send(self, message_type: str, payload: dict[str, Any] | None = None) -> None:
        await self.websocket.send(json.dumps({
            "version": 1,
            "type": message_type,
            "payload": payload or {},
        }))

    async def release_all(self) -> None:
        # A real platform backend will emit key-up events here.
        # This scaffold clears session state but does not inject OS input.
        self.held_controls.clear()


async def handle_client(websocket: ServerConnection, token: str) -> None:
    session = Session(websocket, token)
    try:
        async for raw in websocket:
            try:
                message = parse_message(raw)
                message_type = message["type"]

                if not session.authenticated:
                    if message_type != "authenticate":
                        await session.send("error", {"code": "authentication_required"})
                        await websocket.close(code=4001, reason="Authentication required")
                        return

                    supplied = message["payload"].get("device_token")
                    if not isinstance(supplied, str) or not hmac.compare_digest(supplied, token):
                        await session.send("error", {"code": "authentication_failed"})
                        await websocket.close(code=4003, reason="Authentication failed")
                        return

                    session.authenticated = True
                    await session.send("authenticated")
                    logger.info("A client authenticated")
                    continue

                if message_type not in CLIENT_MESSAGE_TYPES:
                    raise ProtocolError("Unsupported message type")

                if message_type == "ping":
                    await session.send("pong")
                elif message_type == "release_all":
                    await session.release_all()
                    await session.send("released_all")
                else:
                    event = validate_input_message(message)
                    if message["sequence"] <= session.last_sequence:
                        raise ProtocolError("Stale sequence number")
                    session.last_sequence = message["sequence"]
                    # Fail closed until a tested OS input backend is installed.
                    await session.send("error", {"code": "input_backend_not_implemented"})
                    logger.debug("Validated input event type=%s", event.event_type)

            except ProtocolError as exc:
                await session.send("error", {"code": "invalid_message", "detail": str(exc)})
    finally:
        await session.release_all()
        logger.info("Client disconnected; session state cleared")


async def run_server(token: str, host: str = "127.0.0.1", port: int = 8765) -> None:
    logger.warning(
        "Development receiver only: no keyboard injection or production pairing is enabled."
    )
    async with serve(
        lambda websocket: handle_client(websocket, token),
        host,
        port,
        max_size=4096,
        ping_interval=20,
        ping_timeout=20,
    ):
        logger.info("Listening on %s:%s", host, port)
        await asyncio.Future()

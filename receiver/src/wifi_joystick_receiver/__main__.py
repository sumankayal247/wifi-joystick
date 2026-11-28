import asyncio
import os

from .server import run_server


def main() -> None:
    token = os.environ.get("WIFI_JOYSTICK_TOKEN", "").strip()
    if len(token) < 24:
        raise SystemExit(
            "Set WIFI_JOYSTICK_TOKEN to a random development token of at least 24 characters."
        )
    host = os.environ.get("WIFI_JOYSTICK_HOST", "127.0.0.1").strip()
    asyncio.run(run_server(token=token, host=host))


if __name__ == "__main__":
    main()

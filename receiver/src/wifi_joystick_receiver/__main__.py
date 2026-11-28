import asyncio
import os

from .server import run_server


def main() -> None:
    token = os.environ.get("WIFI_JOYSTICK_TOKEN", "").strip()
    if len(token) < 24:
        raise SystemExit(
            "Set WIFI_JOYSTICK_TOKEN to a random development token of at least 24 characters."
        )
    asyncio.run(run_server(token=token))


if __name__ == "__main__":
    main()

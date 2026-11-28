import json
import pytest

from wifi_joystick_receiver.protocol import ProtocolError, parse_message, validate_input_message


def test_parse_valid_envelope():
    message = parse_message(json.dumps({
        "version": 1,
        "type": "key_down",
        "sequence": 1,
        "payload": {"control_id": "a", "key": "J"},
    }))
    assert message["type"] == "key_down"


def test_reject_unknown_protocol_version():
    with pytest.raises(ProtocolError):
        parse_message('{"version":2,"type":"ping","payload":{}}')


def test_reject_oversized_message():
    with pytest.raises(ProtocolError):
        parse_message(" " * 4097)


def test_validate_input_event():
    event = validate_input_message({
        "version": 1,
        "type": "key_down",
        "sequence": 9,
        "payload": {"control_id": "dpad_up", "key": "w"},
    })
    assert event.key == "W"
    assert event.control_id == "dpad_up"


@pytest.mark.parametrize("control_id,key", [("unknown", "W"), ("a", "SHELL")])
def test_reject_invalid_control_or_key(control_id, key):
    with pytest.raises(ProtocolError):
        validate_input_message({
            "version": 1,
            "type": "key_down",
            "sequence": 1,
            "payload": {"control_id": control_id, "key": key},
        })

def test_reject_boolean_protocol_version():
    with pytest.raises(ProtocolError):
        parse_message('{"version":true,"type":"ping","payload":{}}')


def test_reject_unhashable_control_id():
    with pytest.raises(ProtocolError):
        validate_input_message({
            "version": 1,
            "type": "key_down",
            "sequence": 1,
            "payload": {"control_id": [], "key": "W"},
        })

"""Minimal NBT writer for Minecraft structure template files."""
import gzip
import struct


class TypedList:
    def __init__(self, inner, items):
        self.inner = inner
        self.items = items


def _kind(value):
    if isinstance(value, TypedList):
        return 9
    if isinstance(value, bool):
        return 1
    if isinstance(value, int):
        return 3
    if isinstance(value, float):
        return 6
    if isinstance(value, str):
        return 8
    if isinstance(value, dict):
        return 10
    if isinstance(value, list):
        return 9
    raise TypeError(f"unsupported NBT value {type(value)}")


def _inner_kind(value):
    if isinstance(value, TypedList):
        return value.inner
    if not value:
        return 10
    return _kind(value[0])


def _encode_payload(value, kind):
    if kind in (1, 2, 3, 4, 5, 6):
        return struct.pack({1: ">b", 2: ">h", 3: ">i", 4: ">q", 5: ">f", 6: ">d"}[kind], value)
    if kind == 8:
        raw = value.encode("utf-8")
        return struct.pack(">H", len(raw)) + raw
    if kind == 9:
        items = value.items if isinstance(value, TypedList) else value
        inner = _inner_kind(value)
        out = bytes([inner]) + struct.pack(">i", len(items))
        for item in items:
            out += _encode_payload(item, inner)
        return out
    if kind == 10:
        out = b""
        for key, val in value.items():
            if key == "__name__":
                continue
            vk = _kind(val)
            raw = key.encode("utf-8")
            out += bytes([vk]) + struct.pack(">H", len(raw)) + raw + _encode_payload(val, vk)
        return out + b"\x00"
    raise ValueError(f"unknown kind {kind}")


def write_file(path, root):
    name = root.get("__name__", "")
    raw = name.encode("utf-8")
    data = b"\x0a" + struct.pack(">H", len(raw)) + raw + _encode_payload(root, 10)
    with open(path, "wb") as raw_file:
        with gzip.GzipFile(fileobj=raw_file, mode="wb", mtime=0) as f:
            f.write(data)

"""Minimal NBT reader and writer for Minecraft structure template files."""
import gzip
import struct


class TypedList:
    def __init__(self, inner, items):
        self.inner = inner
        self.items = items


class Tag:
    def __init__(self, kind, value):
        self.kind = kind
        self.value = value


def Byte(v):
    return Tag(1, v)


def Short(v):
    return Tag(2, v)


def Long(v):
    return Tag(4, v)


def Float(v):
    return Tag(5, v)


def Double(v):
    return Tag(6, v)


def read_file(path):
    with gzip.open(path, "rb") as f:
        data = f.read()
    root, pos = _read_root(data, 0)
    if pos != len(data):
        raise ValueError(f"trailing data in {path}")
    return root


def _read_root(buf, pos):
    kind = buf[pos]
    pos += 1
    if kind != 10:
        raise ValueError("root is not a compound")
    nlen = struct.unpack_from(">H", buf, pos)[0]
    pos += 2
    name = buf[pos:pos + nlen].decode("utf-8")
    pos += nlen
    value, pos = _read_payload(buf, pos, 10)
    value["__name__"] = name
    return value, pos


def _read_string(buf, pos):
    n = struct.unpack_from(">H", buf, pos)[0]
    pos += 2
    return buf[pos:pos + n].decode("utf-8"), pos + n


def _read_payload(buf, pos, kind):
    fmt = {1: ">b", 2: ">h", 3: ">i", 4: ">q", 5: ">f", 6: ">d"}.get(kind)
    if fmt:
        return struct.unpack_from(fmt, buf, pos)[0], pos + struct.calcsize(fmt)
    if kind == 7:
        n = struct.unpack_from(">i", buf, pos)[0]
        pos += 4
        return list(buf[pos:pos + n]), pos + n
    if kind == 8:
        return _read_string(buf, pos)
    if kind == 9:
        inner = buf[pos]
        n = struct.unpack_from(">i", buf, pos + 1)[0]
        pos += 5
        out = []
        for _ in range(n):
            item, pos = _read_payload(buf, pos, inner)
            out.append(item)
        return out, pos
    if kind == 10:
        out = {}
        while True:
            sub = buf[pos]
            pos += 1
            if sub == 0:
                return out, pos
            name, pos = _read_string(buf, pos)
            out[name], pos = _read_payload(buf, pos, sub)
    if kind == 11:
        n = struct.unpack_from(">i", buf, pos)[0]
        pos += 4
        return list(struct.unpack_from(">" + "i" * n, buf, pos)), pos + 4 * n
    if kind == 12:
        n = struct.unpack_from(">i", buf, pos)[0]
        pos += 4
        return list(struct.unpack_from(">" + "q" * n, buf, pos)), pos + 8 * n
    raise ValueError(f"unknown tag {kind}")


def _kind(value):
    if isinstance(value, Tag):
        return value.kind
    if isinstance(value, TypedList):
        return 9
    if isinstance(value, bool):
        return 1
    if isinstance(value, int):
        return 3
    if isinstance(value, str):
        return 8
    if isinstance(value, dict):
        return 10
    if isinstance(value, list):
        if not value:
            return 9
        return 9
    raise TypeError(f"unsupported NBT value {type(value)}")


def _inner_kind(value):
    if isinstance(value, TypedList):
        return value.inner
    if not value:
        return 10
    return _kind(value[0])


def _encode_payload(value, kind):
    if isinstance(value, Tag):
        value = value.value
    if kind in (1, 2, 3, 4, 5, 6):
        return struct.pack({1: ">b", 2: ">h", 3: ">i", 4: ">q", 5: ">f", 6: ">d"}[kind], value)
    if kind == 7:
        return struct.pack(">i", len(value)) + bytes(value)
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
    if kind == 11:
        return struct.pack(">i", len(value)) + struct.pack(">" + "i" * len(value), *value)
    if kind == 12:
        return struct.pack(">i", len(value)) + struct.pack(">" + "q" * len(value), *value)
    raise ValueError(f"unknown kind {kind}")


def write_file(path, root):
    name = root.get("__name__", "")
    raw = name.encode("utf-8")
    data = b"\x0a" + struct.pack(">H", len(raw)) + raw + _encode_payload(root, 10)
    with gzip.open(path, "wb") as f:
        f.write(data)

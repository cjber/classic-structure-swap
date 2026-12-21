#!/usr/bin/env python3
"""Draw the mod icon: an isometric voxel classic village well on a plain meadow-green background.

Writes media/icon-400.png (store and README) and the 128x128 loader icon under assets.
"""

from __future__ import annotations

import math
import os

from PIL import Image, ImageDraw

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
BACKGROUND = (96, 138, 76)


def render_voxels(
    voxels: dict[tuple[int, int, int], tuple[int, int, int]],
    bg: tuple[int, int, int],
    size: int,
    yaw_deg: float = 35.0,
    pitch_deg: float = 26.0,
    margin: float = 0.09,
) -> Image.Image:
    xs = [p[0] for p in voxels]
    ys = [p[1] for p in voxels]
    zs = [p[2] for p in voxels]
    cx = (min(xs) + max(xs) + 1) / 2.0
    cy = (min(ys) + max(ys) + 1) / 2.0
    cz = (min(zs) + max(zs) + 1) / 2.0

    yaw = math.radians(yaw_deg)
    pitch = math.radians(pitch_deg)
    cam_dir = (
        math.sin(yaw) * math.cos(pitch),
        math.sin(pitch),
        math.cos(yaw) * math.cos(pitch),
    )
    ux, uy, uz = math.cos(yaw), 0.0, -math.sin(yaw)
    vx = cam_dir[1] * uz - cam_dir[2] * uy
    vy = cam_dir[2] * ux - cam_dir[0] * uz
    vz = cam_dir[0] * uy - cam_dir[1] * ux

    min_u = min_v = 1e9
    max_u = max_v = -1e9
    for x in (min(xs), max(xs) + 1):
        for y in (min(ys), max(ys) + 1):
            for z in (min(zs), max(zs) + 1):
                dx, dy, dz = x - cx, y - cy, z - cz
                pu = dx * ux + dy * uy + dz * uz
                pv = dx * vx + dy * vy + dz * vz
                min_u, max_u = min(min_u, pu), max(max_u, pu)
                min_v, max_v = min(min_v, pv), max(max_v, pv)

    span = max(max_u - min_u, max_v - min_v)
    mid_u = (min_u + max_u) / 2.0
    mid_v = (min_v + max_v) / 2.0
    scale = (size * (1.0 - 2 * margin)) / span

    shade = {
        (0, 1, 0): 1.04,
        (0, -1, 0): 0.52,
        (0, 0, 1): 0.90,
        (0, 0, -1): 0.68,
        (1, 0, 0): 0.72,
        (-1, 0, 0): 0.84,
    }
    faces = [
        ((0, 1, 0), [(0, 1, 0), (1, 1, 0), (1, 1, 1), (0, 1, 1)]),
        ((0, -1, 0), [(0, 0, 0), (0, 0, 1), (1, 0, 1), (1, 0, 0)]),
        ((0, 0, 1), [(0, 0, 1), (1, 0, 1), (1, 1, 1), (0, 1, 1)]),
        ((0, 0, -1), [(0, 0, 0), (0, 1, 0), (1, 1, 0), (1, 0, 0)]),
        ((1, 0, 0), [(1, 0, 0), (1, 1, 0), (1, 1, 1), (1, 0, 1)]),
        ((-1, 0, 0), [(0, 0, 0), (0, 0, 1), (0, 1, 1), (0, 1, 0)]),
    ]

    quads = []
    for (x, y, z), col in voxels.items():
        for (nx, ny, nz), verts in faces:
            if nx * cam_dir[0] + ny * cam_dir[1] + nz * cam_dir[2] <= 1e-6:
                continue
            if (x + nx, y + ny, z + nz) in voxels:
                continue
            pts = []
            depth_sum = 0.0
            for dx, dy, dz in verts:
                wx, wy, wz = (x + dx) - cx, (y + dy) - cy, (z + dz) - cz
                su = (wx * ux + wy * uy + wz * uz - mid_u) * scale + size / 2.0
                sv = -(wx * vx + wy * vy + wz * vz - mid_v) * scale + size / 2.0
                pts.append((su, sv))
                depth_sum += wx * cam_dir[0] + wy * cam_dir[1] + wz * cam_dir[2]
            mult = shade[(nx, ny, nz)]
            c = tuple(max(0, min(255, int(round(ch * mult)))) for ch in col)
            quads.append((depth_sum / 4.0, pts, c))

    quads.sort(key=lambda q: q[0])
    img = Image.new("RGB", (size, size), bg)
    draw = ImageDraw.Draw(img)
    for _, pts, c in quads:
        draw.polygon(pts, fill=c)
    return img


def build_well() -> dict[tuple[int, int, int], tuple[int, int, int]]:
    vox: dict[tuple[int, int, int], tuple[int, int, int]] = {}
    cobble_tones = [(118, 118, 118), (134, 134, 134), (150, 150, 150), (98, 98, 98)]
    moss = (98, 128, 76)
    oak_tones = [(146, 110, 66), (168, 128, 78), (124, 92, 54)]
    water_tones = [(52, 116, 224), (72, 142, 240), (96, 166, 250)]

    def cobble(x: int, y: int, z: int) -> tuple[int, int, int]:
        h = (x * 53 + y * 97 + z * 193) % 13
        if h == 0 and y <= 4:
            return moss
        return cobble_tones[h % len(cobble_tones)]

    def oak(x: int, y: int, z: int) -> tuple[int, int, int]:
        return oak_tones[(x + y * 3 + z) % len(oak_tones)]

    for x in range(12):
        for z in range(12):
            if x in (0, 11) and z in (0, 11):
                continue
            vox[(x, 0, z)] = cobble(x, 0, z)

    for y in range(1, 5):
        for x in range(1, 11):
            for z in range(1, 11):
                if 3 <= x <= 8 and 3 <= z <= 8:
                    if y <= 3:
                        vox[(x, y, z)] = water_tones[(x + z) % len(water_tones)]
                else:
                    vox[(x, y, z)] = cobble(x, y, z)

    for y in range(5, 10):
        for px, pz in [(2, 2), (2, 9), (9, 2), (9, 9)]:
            vox[(px, y, pz)] = oak(px, y, pz)

    for x in range(1, 11):
        for z in range(1, 11):
            vox[(x, 10, z)] = cobble(x, 10, z)
    for x in range(3, 9):
        for z in range(3, 9):
            vox[(x, 11, z)] = cobble(x, 11, z)

    return vox


def render(size: int) -> Image.Image:
    return render_voxels(build_well(), bg=BACKGROUND, size=size)


if __name__ == "__main__":
    render(400).save(os.path.join(ROOT, "media", "icon-400.png"), optimize=True)
    out = os.path.join(ROOT, "src", "main", "resources", "assets", "classicstructures", "icon.png")
    render(128).save(out, optimize=True)

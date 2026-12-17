#!/usr/bin/env python3
"""Draw the mod icon: a classic village well as a 16x16 pixel grid, scaled with nearest neighbour.

Writes media/icon-400.png (store and README) and the 128x128 loader icon under assets.
"""
import os
from PIL import Image

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))

PALETTE = {
    ".": (134, 176, 106),  # flat background
    "K": (46, 46, 46),     # outline
    "L": (157, 157, 157),  # cobblestone, light
    "M": (127, 127, 127),  # cobblestone, mid
    "D": (94, 94, 94),     # cobblestone, shadow
    "o": (194, 157, 98),   # oak, light
    "P": (111, 83, 48),    # oak, dark
    "i": (59, 50, 38),     # inside the well
    "r": (160, 124, 71),   # rope
    "w": (60, 111, 216),   # water
    "W": (107, 155, 242),  # water, highlight
}

GRID = [
    "................",
    "......KKKK......",
    "....KKLLLLKK....",
    "..KKLLLMLLLLKK..",
    ".KLLMMMMMMMMLLK.",
    "KLMMDDDDDDDDMMLK",
    "...oPiiirPiioP..",
    "...oPiiirPiioP..",
    "...oPiiirPiioP..",
    "...oPiiiiiiioP..",
    ".KLLLWWwwwwWLLK.",
    ".KLMMLMMMLMMMLK.",
    ".KMLMMMLMMMLMMK.",
    ".KMMMDMMMMDMMMK.",
    ".KDDDDDDDDDDDDK.",
    "..KKKKKKKKKKKK..",
]


def render(scale):
    for row in GRID:
        assert len(row) == 16, row
    assert len(GRID) == 16
    img = Image.new("RGB", (16, 16))
    for y, row in enumerate(GRID):
        for x, key in enumerate(row):
            img.putpixel((x, y), PALETTE[key])
    return img.resize((16 * scale, 16 * scale), Image.NEAREST)


if __name__ == "__main__":
    render(25).save(os.path.join(ROOT, "media", "icon-400.png"))
    out = os.path.join(ROOT, "src", "main", "resources", "assets", "classic-structure-swap",
                       "icon.png")
    render(8).save(out)

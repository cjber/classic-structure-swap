#!/usr/bin/env python3
"""Draw the 400x400 project icon (original pixel art)."""
import os
from PIL import Image, ImageDraw

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
OUT = os.path.join(ROOT, "media", "icon-400.png")
S = 20  # one pixel-art cell is 20x20 screen pixels

img = Image.new("RGB", (400, 400))
d = ImageDraw.Draw(img)

# sky bands
for y in range(400):
    t = y / 399
    r = int(92 + (186 - 92) * t)
    g = int(156 + (226 - 156) * t)
    b = int(232 + (246 - 232) * t)
    d.line([(0, y), (399, y)], fill=(r, g, b))

# sun
d.ellipse([270, 44, 350, 124], fill=(255, 224, 130))
d.ellipse([282, 56, 338, 112], fill=(255, 242, 176))

# ground
d.rectangle([0, 320, 400, 400], fill=(105, 170, 80))
d.rectangle([0, 320, 400, 336], fill=(128, 194, 96))
for x in range(0, 400, 40):
    d.rectangle([x, 340, x + 18, 352], fill=(96, 158, 74))
    d.rectangle([x + 20, 368, x + 38, 380], fill=(96, 158, 74))

# stepped pyramid (desert temple silhouette)
steps = [
    (100, 290, 300, (224, 202, 140)),
    (116, 270, 284, (232, 211, 150)),
    (132, 250, 268, (240, 220, 160)),
    (148, 230, 252, (232, 211, 150)),
    (168, 210, 232, (224, 202, 140)),
    (184, 190, 216, (240, 220, 160)),
]
for x1, ytop, x2, col in steps:
    d.rectangle([x1, ytop, x2, 320], fill=col)
    d.rectangle([x1, ytop, x2, ytop + 4], fill=(190, 160, 95))

# entrance
d.rectangle([186, 282, 214, 320], fill=(75, 55, 40))
d.rectangle([194, 292, 206, 320], fill=(40, 28, 20))

# orange and blue terracotta band
for x in range(100, 300, 40):
    d.rectangle([x, 252, x + 20, 262], fill=(214, 120, 43))
for x in range(120, 300, 80):
    d.rectangle([x, 252, x + 12, 262], fill=(58, 105, 170))

# corner towers
for tx in (92, 272):
    d.rectangle([tx, 190, tx + 36, 320], fill=(232, 211, 150))
    d.rectangle([tx, 190, tx + 36, 206], fill=(214, 120, 43))
    d.rectangle([tx - 6, 178, tx + 42, 190], fill=(190, 160, 95))
    d.rectangle([tx + 10, 216, tx + 26, 240], fill=(75, 55, 40))

# top cap
d.rectangle([190, 190, 210, 200], fill=(190, 160, 95))

# a few pixel-art clouds
for cx, cy in ((40, 80), (150, 54), (330, 150)):
    d.rectangle([cx, cy, cx + 72, cy + 20], fill=(246, 250, 255))
    d.rectangle([cx + 12, cy - 10, cx + 52, cy + 6], fill=(246, 250, 255))

os.makedirs(os.path.dirname(OUT), exist_ok=True)
img.save(OUT)
print("wrote", OUT)

#!/usr/bin/env python3
"""Original 64-pixel, wide-arm watch skins. Run with Pillow to rebuild the seven PNGs."""
from pathlib import Path

from PIL import Image

TARGET = Path(__file__).resolve().parents[1] / "src/main/resources/assets/powers/textures/entity/watch"
# Shadow, hair, boots, cloth shadow, cloth, face shadow, face, highlight, edging, pin, eyes.
PALETTES = {
    "red":    "250f1b 471524 651824 88202b be302c d54332 ee5a3f ff8463 e4aa68 ffde96 fff8e8",
    "orange": "321824 57202a 763325 98381e ce561c e77728 fc9439 ffb954 ffd181 fff0c6 fff9e0",
    "yellow": "331e2a 624022 83511c a86c16 d79821 ecb72a ffda43 fff27e fff1b4 fffdda fffdec",
    "green":  "0d2425 14392f 18503b 1e6943 358a46 51ac4e 7bce62 a7e77b e8c778 fbf3ae f4ffe9",
    "blue":   "101d35 152d50 124467 14628a 1a85ad 2aa6c5 58cde3 9de6ef 8dcfd4 e6fbef f1ffff",
    "indigo": "101328 1a2042 252f60 313d81 4450a8 5e6aca 858aec a0adff 9fbde2 d2e8ff f4fcff",
    "violet": "20142e 371d47 55265c 753477 994790 b55bb6 d97cda f6a7e9 ebb7d4 ffe2b7 fff6ff",
}
# Fringe, sideburn length, and the embroidery stitched on the back of each tunic.
PATTERNS = [
    ("32122332", 5, ("..7..", "7.9.7", "79797", ".888.", ".777.")),
    ("22332212", 4, (".8.8.", "8.9.8", "8...8", ".8.8.", "..9..")),
    ("32111123", 3, ("..8..", ".898.", "89998", ".898.", "..8..")),
    ("23211234", 5, ("..7..", ".787.", "78887", "..8..", ".8.8.")),
    ("32211223", 4, ("..9..", ".989.", "..8..", "7.8.7", ".787.")),
    ("43222123", 5, (".788.", "78..7", "8..9.", "78..7", ".788.")),
    ("32311234", 6, (".7.7.", "79.97", ".797.", "..8..", ".8.8.")),
]


def paint(number, palette):
    ink = [tuple(bytes.fromhex(code)) + (255,) for code in palette.split()]
    skin = Image.new("RGBA", (64, 64))

    def fill(x, y, w, h, tone):
        skin.paste(ink[tone], (x, y, x + w, y + h))

    def motif(x, y, rows):
        for j, row in enumerate(rows):
            for i, value in enumerate(row):
                if value != ".":
                    fill(x + i, y + j, 1, 1, int(value))

    fringe, sideburn, emblem = PATTERNS[number]
    fill(8, 0, 8, 8, 1)
    fill(16, 0, 8, 8, 5)
    fill(0, 8, 32, 8, 5)
    fill(8, 8, 8, 8, 6)
    fill(0, 8, 32, 3, 1)
    fill(24, 10, 8, 5, 1)
    fill(9, 10, 6, 1, 6)
    for x in range(8):
        h = int(fringe[x])
        fill(8+x, 8, 1, h, 2)
        fill(40+x, 8, 1, h, 1 if x in (0, 1, 4, 7) else 2)
        fill(40+x, 0, 1, 8, 1 if x in (0, 4, 6) else 2)
        fill(56+x, 8, 1, 6+x%2, 1 if x in (0, 4, 6) else 2)
    for u in (0, 16):
        for i in range(8):
            depth = 7-i if u == 0 else i
            h = 6 if depth > 3 else sideburn if depth < 2 else 4
            fill(u+i, 8, 1, h, 1)
            fill(32+u+i, 8, 1, h, 1 if depth in (1, 4, 6) else 2)
        fill(u+3, 12, 2, 2, 6)
    for x in (9, 13):
        fill(x, 12, 2, 1, 10)
        fill(10 if x == 9 else 13, 12, 1, 1, 0)
    fill(11, 13, 2, 1, 5)
    fill(11, 14, 2, 1, 4)
    fill(10, 15, 4, 1, 5)
    if number in (0, 1):
        motif(8, 13, ("2......2", ".23..32.", "..2222.."))
    if number in (2, 5, 6):
        motif(41, 8, ("......", "8....8", ".8998."))
    if number == 4:
        fill(33, 11, 3, 1, 8)
        fill(52, 11, 3, 1, 8)

    # Linen shirt underneath a short asymmetrical travelling mantle and a clasp.
    fill(20, 16, 8, 4, 3)
    fill(28, 16, 8, 4, 2)
    fill(16, 20, 24, 12, 3)
    fill(20, 20, 8, 11, 4)
    fill(32, 20, 8, 11, 4)
    motif(20, 20, ("33566533", "44355344", "34433443", "34444443", "34445443",
                   "34445443", "33444433", "34344343", "33433433"))
    fill(16, 29, 24, 1, 1)
    fill(16, 30, 24, 1, 2)
    fill(23, 29, 2, 1, 8)
    fill(20, 32, 8, 4, 2)
    fill(16, 36, 24, 2, 2)
    fill(32, 38, 8, 6, 3)
    fill(33, 44, 6, 1, 2)
    motif(33, 38, emblem)
    motif(20, 36, ("23....32", "123..321", "2198321.", "3.793...", "3..2...."))
    fill(21, 45, 1, 2, 8)
    fill(26, 45, 2, 2, 3)

    # Both UV layouts include the hidden sides so running and casting expose no holes.
    for u, v, du, dv, side in [(40, 16, 40, 32, 0), (32, 48, 48, 48, 1)]:
        fill(u+4, v, 4, 4, 4)
        fill(u+8, v, 4, 4, 5)
        fill(u, v+4, 16, 12, 5)
        fill(u+4, v+4, 4, 12, 6)
        fill(u, v+4, 16, 5, 4)
        fill(u, v+8, 16, 1, 3)
        fill(u, v+12, 16, 2, 2)
        fill(u+5, v+14, 2, 1, 5)
        fill(du+4, dv, 4, 4, 2)
        fill(du, dv+4, 16, 2+side, 2)
        fill(du, dv+6+side, 16, 1, 3)
        fill(du+5, dv+5+side, 2, 1, 8)
        fill(du, dv+12, 16, 1, 3)
        fill(du+5, dv+12, 2, 1, 8)
        if side == 0:
            fill(du+2, dv+6, 1, 2, 8)
    for u, v, du, dv in [(0, 16, 0, 32), (16, 48, 0, 48)]:
        fill(u+4, v, 4, 4, 2)
        fill(u+8, v, 4, 4, 0)
        fill(u, v+4, 16, 12, 2)
        fill(u+4, v+4, 4, 7, 3)
        fill(u+5, v+8, 3, 1, 2)
        fill(u, v+12, 16, 4, 1)
        fill(u, v+15, 16, 1, 0)
        fill(du, dv+11, 16, 1, 3)
        fill(du+4, dv+12, 4, 1, 2)
        fill(du+4, dv+14, 4, 1, 2)
        fill(du+5, dv+11, 2, 1, 8)
    return skin


if __name__ == "__main__":
    TARGET.mkdir(parents=True, exist_ok=True)
    for index, (name, colours) in enumerate(PALETTES.items()):
        paint(index, colours).save(TARGET / (name + ".png"))

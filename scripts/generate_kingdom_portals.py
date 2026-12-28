#!/usr/bin/env python3
"""Rebuild the original animated glass for the seven kingdom gates and the white road."""
from json import dumps
from math import cos, floor, sin, tau
from pathlib import Path

from PIL import Image

ROOT = Path(__file__).resolve().parents[1] / "src/main/resources/assets/powers"
SIZE, FRAMES = 16, 64
# The index is part of the portal's saved block state. Keep the white road last.
PALETTES = {
    "red":    "510d25 790b29 aa132c c51c30 df2b32 ed3936 fa5040 ff7555 ff9967 ffca82 fff1c2",
    "orange": "712629 942d1f b84019 d84f1a eb6319 fa761c ff902b ffa748 ffc765 ffd884 fff5bf",
    "yellow": "8e5317 b46613 cd8310 e7a519 f2b916 fbd12c ffde41 ffec62 fff586 fff8b2 ffffe1",
    "green":  "074732 00633b 00884a 01a752 16bc5e 27cd62 47dc67 68ec7c 98f78e c4faa2 e7ffd5",
    "blue":   "092f69 064585 095f9c 017ab8 0b94cf 0baadc 15bfeb 38dcf7 74eeff a0fcff dbffff",
    "indigo": "0b1449 151b70 222799 3338be 4447d9 5058ed 6975fa 7f92ff 9eafff c5d4ff e4efff",
    "violet": "461364 63197d 7b1a9c 9420b9 ac31d4 c341e4 d75aeb e878f7 f499ff fdbbff ffecff",
    "white":  "6e86a0 90a8bb aac4d3 c5d7e1 dbe3e9 e4eff2 edf5f7 f6fbf9 fffdf3 fffffb ffffff",
}
ALPHA = (179, 184, 188, 193, 199, 205, 212, 219, 227, 238, 248)


def vein(x, y, t, winding):
    """A looping current on a torus. Eddies vary per block, vanishing at every edge."""
    u, v = (x + .5) / SIZE, (y + .5) / SIZE
    dx, dy = u - .5, v - .5
    fade = max(0, 1 - (dx * dx + dy * dy) * 5.1)
    rotation = winding * fade ** 2 * (3.6 + .88 * sin(t))
    a = tau * (dx * cos(rotation) - dy * sin(rotation))
    b = tau * (dx * sin(rotation) + dy * cos(rotation))
    # Flex the interior independently in each tile. The two exterior rows and
    # columns follow the same phase, even when opposite eddies meet in a doorway.
    envelope = max(0, 1 - (dx / .42) ** 2) * max(0, 1 - (dy / .42) ** 2)
    a += .28 * winding * envelope * cos(t)
    b += .4 * winding * envelope * sin(t)
    t += 1.08 * envelope * winding
    a += 1.12 * sin(b + t) + .39 * cos(b - a + t)
    b += 1.01 * sin(a - t) + .51 * sin(a + b + t)
    ripple = .54 * sin(a + b + t) + .34 * sin(2 * b - a + 2 * t) + .12 * cos(3 * a + t)
    core = abs(.66 * sin(a - b + t) + .34 * cos(a + 2 * b + t))
    glint = max(0, 1 - 6 * core)
    return min(10, max(0, floor(4.55 + ripple * 3.6 + glint ** 2 * 3.7)))


def save(path, data):
    (ROOT / path).write_text(dumps(data, indent=2) + "\n", encoding="utf-8")


def build():
    # Match the stair-stepped masonry on diagonal gates. Culling hides shared faces,
    # while unshaded sides keep the two directions equally bright on a corner.
    save("models/block/kingdom_portal.json", {
        "ambientocclusion": False,
        "textures": {"field": "powers:block/kingdom_portal_white_ebb", "particle": "#field"},
        "elements": [{
            "from": [0, 0, 0], "to": [16, 16, 16], "shade": False,
            "faces": {face: {"texture": "#field", "cullface": face}
                      for face in ("north", "south", "west", "east", "up", "down")},
        }],
    })
    patterns = {name: [vein(x, y, tau * f / FRAMES, winding)
                       for f in range(FRAMES) for y in range(SIZE) for x in range(SIZE)]
                for name, winding in (("ebb", -1), ("flood", 1))}
    variants = {}
    for hue, (colour, stops) in enumerate(PALETTES.items()):
        palette = [(*bytes.fromhex(rgb), alpha) for rgb, alpha in zip(stops.split(), ALPHA, strict=True)]
        models = []
        for phase, levels in patterns.items():
            name = f"kingdom_portal_{colour}_{phase}"
            image = Image.new("RGBA", (SIZE, SIZE * FRAMES))
            image.putdata([palette[i] for i in levels])
            path = f"textures/block/{name}.png"
            image.save(ROOT / path, compress_level=9)
            save(path + ".mcmeta", {"animation": {"frametime": 1}})
            save(f"models/block/{name}.json", {
                "parent": "powers:block/kingdom_portal",
                "textures": {"field": f"powers:block/{name}"},
            })
            models.append(f"powers:block/{name}")
        variants[f"axis=x,hue={hue}"] = [{"model": m} for m in models]
        variants[f"axis=z,hue={hue}"] = [{"model": m, "y": 90} for m in models]
    save("blockstates/kingdom_portal.json", {"variants": variants})


if __name__ == "__main__":
    build()

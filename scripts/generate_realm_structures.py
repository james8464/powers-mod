#!/usr/bin/env python3
"""Generate the twelve bounded authored realm templates and their Java piece catalogue."""

from __future__ import annotations

import gzip
import math
import struct
from collections import OrderedDict
from dataclasses import dataclass
from pathlib import Path


ROOT = Path(__file__).resolve().parents[1]
STRUCTURES = ROOT / "src/main/resources/data/powers/structure/realm"
CATALOGUE = ROOT / "src/main/java/com/powers/realm/RealmLandmarkTemplates.java"
MAX_PIECE_BLOCKS = 128
MAX_SITE_BLOCKS = 2_048
SITES = ("archive", "labyrinth", "shrine", "settlement", "font", "herald_court")


@dataclass(frozen=True)
class Block:
    x: int
    y: int
    z: int
    name: str
    properties: tuple[tuple[str, str], ...] = ()
    nbt: dict[str, object] | None = None


def palette(alignment: str) -> dict[str, str]:
    if alignment == "light":
        return {"floor": "powers:pure_light", "wall": "minecraft:quartz_bricks",
                "accent": "minecraft:gold_block", "lamp": "minecraft:sea_lantern",
                "shelves": "minecraft:chiseled_bookshelf", "core": "minecraft:sea_lantern",
                "hazard": "minecraft:powder_snow"}
    return {"floor": "powers:darkness", "wall": "minecraft:polished_blackstone_bricks",
            "accent": "minecraft:crying_obsidian", "lamp": "minecraft:soul_lantern",
            "shelves": "minecraft:bookshelf", "core": "minecraft:crying_obsidian",
            "hazard": "minecraft:magma_block"}


def authored(alignment: str, site: str) -> list[Block]:
    """Create one deliberately authored layout; this runs only during asset generation."""
    p = palette(alignment)
    blocks: OrderedDict[tuple[int, int, int], Block] = OrderedDict()

    def put(x: int, y: int, z: int, name: str, properties: dict[str, str] | None = None,
            nbt: dict[str, object] | None = None) -> None:
        blocks[(x, y, z)] = Block(x, y, z, name,
                                   tuple(sorted((properties or {}).items())), nbt)

    dark = alignment == "dark"
    trim = "minecraft:polished_blackstone" if dark else "minecraft:quartz_pillar"
    tile = "minecraft:deepslate_tiles" if dark else "minecraft:smooth_quartz"
    glass = "minecraft:black_stained_glass" if dark else "minecraft:yellow_stained_glass"
    beacon = "minecraft:pearlescent_froglight" if dark else "minecraft:sea_lantern"
    vein = "minecraft:chiseled_polished_blackstone" if dark else "minecraft:chiseled_quartz_block"
    # Keep the existing memory cores. Use neutral black ridges and silver light around the dark core.
    inlay = "minecraft:polished_basalt" if dark else "minecraft:cut_sandstone"
    slab = "minecraft:polished_blackstone_slab" if dark else "minecraft:smooth_quartz_slab"

    def platform(radius: int, square: bool = False) -> None:
        for x in range(-radius, radius + 1):
            for z in range(-radius, radius + 1):
                d = max(abs(x), abs(z)) if square else round((x*x + z*z) ** .5)
                if d > radius:
                    continue
                material = p["wall"] if d == radius else inlay if d == radius - 1 else tile
                if x == 0 or z == 0:
                    material = p["floor"]
                if abs(x) == abs(z):
                    material = beacon if d % 4 == 0 else trim
                put(x, 0, z, material)

    def spire(x: int, z: int, height: int) -> None:
        for y in range(1, height + 1):
            put(x, y, z, vein if y in (1, height - 1) else beacon if y == height else trim)
        put(x, height + 1, z, glass if dark else slab)
        if dark:
            put(x, height + 2, z, "minecraft:polished_blackstone_wall")

    def arch(x: int, z: int, dx: int, dz: int, height: int) -> None:
        for side in (-1, 1):
            spire(x + dx * side * 2, z + dz * side * 2, height)
            put(x + dx * side, height - 1, z + dz * side, inlay)
            put(x + dx * side, height, z + dz * side, trim)
        put(x, height, z, beacon)
        put(x, height + 1, z, vein)

    # Rotate one elevation into all four quadrants, keeping the openings aligned.
    def radial(width: int, y: int, depth: int, material: str, center_z: int = 0) -> None:
        for x, z in ((width, depth), (-depth, width), (-width, -depth), (depth, -width)):
            put(x, y, z + center_z, material)

    def finial(x: int, y: int, z: int) -> None:
        put(x, y, z, vein)
        put(x, y + 1, z, beacon)
        put(x, y + 2, z, "minecraft:polished_blackstone_wall" if dark else slab)
        if dark:
            put(x, y + 3, z, "minecraft:polished_blackstone_wall")

    def crown(y: int, radius: int, edge: str, center_z: int = 0) -> None:
        # Octagonal ribs follow the glass even when the dome tapers.
        for side in range(-radius, radius + 1):
            depth = min(radius, radius + (radius + 1) // 2 - abs(side))
            if depth < radius:
                radial(side, y, depth + 1, inlay, center_z)
            radial(side, y, depth, edge if side == 0 or abs(side) == depth else glass, center_z)

    if site == "archive":
        platform(9)
        # A vaulted reading hall with paired aisles, a skylight and two entrances.
        for z in range(-6, 7):
            for x in range(-8, 9):
                if abs(z) <= 5 and abs(x) <= 7:
                    put(x, 0, z, inlay if abs(x) == 3 else tile)
                gable = 6 + (7 - abs(x)) // 3
                if abs(x) == 7 and abs(z) <= 5:
                    for y in range(1, 6):
                        put(x, y, z, trim if z % 3 == 0 else glass if y >= 3 else p["wall"])
                if abs(z) == 5 and abs(x) <= 7:
                    for y in range(1, gable):
                        if abs(x) > 1 or y > 3:
                            put(x, y, z, glass if abs(x) < 2 and y >= 5 else p["wall"])
                put(x, gable, z, trim if z % 3 == 0 else glass if abs(x) <= 4 else tile)
        for sign in (-1, 1):
            for x in (-6, -4, 4, 6):
                for z in (1, 2, 3, 4):
                    for y in (1, 2, 3):
                        put(x, y, sign*z, p["shelves"], {"facing": "east" if x < 0 else "west"}
                            if not dark else None)
            for z in (-4, 0, 4):
                spire(sign*3, z, 5)
                put(sign*2, 5, z, slab)
            arch(0, sign*6, 1, 0, 5)
        put(0, 1, 3, "minecraft:lectern", {"facing": "north", "has_book": "false"})
        # A ribbed observatory roof. Open the oculus down to the discovery rune.
        for x in range(-4, 5):
            for z in range(-4, 5):
                if abs(x) + abs(z) <= 6:
                    blocks.pop((x, 6 + (7 - abs(x)) // 3, z), None)
        radii = (5, 5, 5, 4, 4, 3, 3, 2, 2, 1) if dark else (5, 5, 5, 5, 4, 4, 3, 2, 1)
        for y, radius in enumerate(radii, start=7):
            crown(y, radius, beacon if y in (9, 14) else trim)
        for x in (-7, 7):
            for z in (-5, 5):
                spire(x, z, 13 if dark else 11)
                for k in range(1, 5):
                    for y in (7 + k, 8 + k):
                        put(x - k * (1 if x > 0 else -1), y, z, inlay)
                        put(x, y, z - k * (1 if z > 0 else -1), trim)
        for y, r in ((7, 5), (10, radii[3]), (13, 3), (16, 1)):
            radial(0, y, r, beacon)
    elif site == "labyrinth":
        platform(10, True)
        # Gates alternate sides, leaving two-block lanes and a continuous route to every lever.
        for radius, gate in ((10, "north"), (7, "east"), (4, "south")):
            for x in range(-radius, radius + 1):
                for z in range(-radius, radius + 1):
                    if max(abs(x), abs(z)) != radius:
                        continue
                    if (gate == "north" and z < 0 and abs(x) <= 1
                            or gate == "east" and x > 0 and abs(z) <= 1
                            or gate == "south" and z > 0 and abs(x) <= 1):
                        continue
                    corner = abs(x) == abs(z)
                    for y in (1, 2, 3):
                        put(x, y, z, beacon if corner and y == 2 else inlay if y == 3 else p["wall"])
                    if corner:
                        spire(x, z, 5 if radius == 10 else 4)
            if gate == "east":
                arch(radius, 0, 0, 1, 4)
            else:
                arch(0, -radius if gate == "north" else radius, 1, 0, 4)
        for x, z in ((-8, 8), (5, -5), (0, 2)):
            put(x, 0, z, beacon)
            put(x, 1, z, "minecraft:lever", {"face": "floor", "facing": "north", "powered": "false"})
        # Tall corner bastions frame the maze. Each luminous stair-step points
        # inward to the entrance, leaving the playable two-block lanes untouched.
        for y in range(4, 17):
            reach = 3 if y <= 8 else 2 if y <= 12 else 1 if y <= 14 else 0
            for k in range(reach + 1):
                material = beacon if y in (7, 12, 16) and k == 0 else trim if k == reach else glass
                radial(10-k, y, 10, material)
                radial(10, y, 10-k, material)
        for side in (-1, 1):
            for dx in range(2, 8):
                height = 14 - dx if dark else 8 + (8 - dx) // 2
                for y in range(4, height + 1):
                    put(side*dx, y, -10, trim if dx in (2, 7) else glass if y < height else inlay)
                if dx == 2:
                    finial(side*dx, height + 1, -10)
            for k in range(1, 4):
                put(side*k, 9-k, -10, beacon)
                put(side*k, 10-k, -10, trim)
        for y in range(5, 10):
            put(0, y, -10, beacon if y in (5, 8) else vein)
    elif site == "shrine":
        platform(8)
        # Four processional aisles converge on a suspended halo above the altar.
        for x in range(-6, 7):
            for z in range(-6, 7):
                d = max(abs(x), abs(z))
                if abs(x)+abs(z) > 9:
                    continue
                if d in (6, 5) and (x == 0 or z == 0):
                    put(x, 0, z, beacon)
                if 3 <= d <= 5 and min(abs(x), abs(z)) >= 2:
                    for y in range(1, 7-d):
                        put(x, y, z, inlay if y == 6-d else p["wall"])
                if abs(x) + abs(z) == 4:
                    put(x, 8, z, beacon if x == 0 or z == 0 else glass)
                    put(x, 9, z, slab)
                if abs(x) + abs(z) == 5:
                    put(x, 7, z, trim)
                    put(x, 8, z, inlay)
        for x in (-5, 5):
            for z in (-5, 5):
                spire(x, z, 9)
                for k in (1, 2, 3):
                    put(x - (k if x > 0 else -k), 7, z, trim)
                    put(x, 7, z - (k if z > 0 else -k), trim)
        for x, z in ((0, -5), (5, 0), (0, 5), (-5, 0)):
            put(x, 1, z, "minecraft:chiseled_copper")
        # Four open lancets carry a diamond lantern. In darkness the ribs
        # climb into split horns instead of closing into a single vault.
        for y in range(7, 19):
            span = min(5, 19-y)
            for side in (-1, 1):
                radial(side*span, y, 5, trim)
                radial(side*span, y, 6, inlay if y % 4 else beacon)
                if span >= 3:
                    radial(side*(span-1), y, 5, glass)
            if y <= 14 or dark:
                radial(5, y, 5, vein if y % 4 else beacon)
        for y, r in enumerate((2, 3, 4, 3, 2, 1), 11):
            for k in range(r):
                radial(k, y, r-k, glass if k else beacon)
                radial(k+1, y, r-k, inlay)
        radial(0, 18, 5, vein)
        radial(0, 19, 5, beacon)
        for x in (-5, 5):
            for z in (-5, 5):
                finial(x, 19 if dark else 15, z)
    elif site == "settlement":
        platform(10)
        for ox, oz in ((-6, -4), (6, -4), (0, 7)):
            front = 1 if oz < 0 else -1
            for x in range(-3, 4):
                for z in range(-3, 4):
                    put(ox+x, 0, oz+z, tile)
                    if abs(x) == 3 or abs(z) == 3:
                        for y in range(1, 5):
                            if z == front*3 and x == 0 and y <= 2:
                                continue
                            post = abs(x) == abs(z) or abs(x) == 1 and z == front*3
                            window = y in (2, 3) and ((abs(x) == 3 and abs(z) <= 1) or (z == -front*3 and abs(x) <= 1))
                            put(ox+x, y, oz+z, trim if post else glass if window else p["wall"])
                    height = 8 - abs(x)
                    put(ox+x, height, oz+z, inlay if x else vein)
                    if abs(z) == 3:
                        for y in range(5, height):
                            put(ox+x, y, oz+z, beacon if x == 0 and y == 6 else tile)
            for x in (-2, 2):
                put(ox+x, 1, oz-2*front, p["shelves"])
                put(ox+x, 2, oz-2*front, beacon)
                put(ox+x, 1, oz+front, slab)
            put(ox, 1, oz-2*front, "minecraft:crafting_table")
            put(ox, 3, oz+3*front, beacon)
        put(0, 1, -2, "minecraft:bell", {"attachment": "floor", "facing": "north", "powered": "false"})
        # A clock above the market street, with a face visible from every road.
        for y in range(1, 16):
            for side in range(-2, 3):
                material = trim if abs(side) == 2 else p["wall"] if y < 4 else glass
                if y in (4, 9, 15):
                    material = inlay
                if 10 <= y <= 14:
                    d = side*side + (12-y)**2
                    material = vein if d > 4 else inlay if d == 4 else beacon
                    if side == 0 and y >= 12 or side == 1 and y == 12:
                        material = trim if dark else "minecraft:cut_copper"
                radial(side, y, 2, material, -6)
        for side in range(-3, 4):
            radial(side, 15, 3, slab, -6)
        roof = (3, 2, 2, 1, 1, 1) if dark else (3, 3, 2, 2, 1)
        for y, radius in enumerate(roof, 16):
            crown(y, radius, trim, -6)
        finial(0, 16 + len(roof), -6)
        for x in (-6, 6):
            for z in (-7, -1):
                finial(x, 9, z)
            for y in range(5, 9):
                for side in (-1, 1):
                    put(x+side*(8-y), y, 0, trim)
                    put(x+side*(8-y), y, -8, trim)
    elif site == "font":
        platform(10)
        for x in range(-8, 9):
            for z in range(-8, 9):
                d = round((x*x + z*z) ** .5)
                if d <= 6 and min(abs(x), abs(z)) >= 2:
                    put(x, 0, z, p["hazard"] if abs(x) != abs(z) else beacon)
                if d == 7 and min(abs(x), abs(z)) >= 2:
                    put(x, 1, z, vein)
                    put(x, 2, z, slab)
                if d == 4:
                    put(x, 7, z, beacon if min(abs(x), abs(z)) == 0 else glass)
                if d == 5:
                    put(x, 8, z, trim)
                    if abs(x) + abs(z) == 7:
                        put(x, 7, z, glass)
                if d == 2:
                    put(x, 5, z, glass)
        for x, z in ((3, 0), (-3, 0), (0, 3), (0, -3)):
            put(x, 1, z, "minecraft:amethyst_block")
            put(x, 2, z, beacon)
            for y in (3, 4, 5, 6):
                put(x, y, z, glass)
        for x in (-6, 6):
            for z in (-6, 6):
                spire(x, z, 7)
        # Four twisting streams converge at the throat and flare into a chalice.
        for step in range(25):
            y = 8 + step // 2
            radius = 2 + abs(10-step) * .34
            angle = step * math.pi / 28 * (-1 if dark else 1)
            x, z = round(radius * math.cos(angle)), round(radius * math.sin(angle))
            radial(x, y, z, beacon if step % 4 == 0 else glass)
            radial(x, y + 1, z, glass)
            radial(round((radius+1)*math.cos(angle)), y, round((radius+1)*math.sin(angle)), trim)
        for y, radius in ((19, 6), (20, 7), (21, 7)):
            crown(y, radius, beacon if y == 20 else trim)
        for k in range(4):
            radial(0, 22+k, 7, beacon if k == 2 else vein)
            if dark:
                radial(5, 22+k, 5, trim)
                radial(5, 22+k, 6, glass)
            else:
                radial(5-k, 22+k, 5-k, glass if k < 3 else beacon)
                radial(4-k, 22+k, 5-k, inlay)
    else:
        platform(12)
        for x in range(-12, 13):
            for z in range(-12, 13):
                d = round((x*x + z*z) ** .5)
                if d in (4, 8):
                    put(x, 0, z, beacon if abs(x) == abs(z) else inlay)
                if 10 <= d <= 12 and min(abs(x), abs(z)) > 1:
                    for y in range(1, d-8):
                        put(x, y, z, p["wall"] if y < d-9 else slab)
                if d == 11:
                    put(x, 9, z, beacon if (x+z) % 5 == 0 else trim)
        for sign in (-1, 1):
            arch(sign*11, 0, 0, 1, 8)
            arch(0, sign*11, 1, 0, 8)
            for z in (-8, 8):
                spire(sign*8, z, 11)
        # A broken amphitheatre crown, kept open for the herald's ascent.
        for y in range(9, 22):
            for k in range(0, 6):
                height = 21 - k*2 if dark else 17 - k
                if y <= height:
                    for side in (-1, 1):
                        radial(side*k, y, 11, trim if k == 0 or y == height else glass)
                        if y == height:
                            radial(side*k, y, 12, beacon if k % 2 == 0 else inlay)
            if y <= 19:
                radial(8, y, 8, vein if y % 4 else beacon)
                radial(7, y, 8, trim)
                radial(8, y, 7, trim)
        for x in (-8, 8):
            for z in (-8, 8):
                finial(x, 20, z)
        put(0, 1, -6, "minecraft:heavy_core")

    put(0, 1, 0, p["core"])
    # Each site has a real, deterministic reward container and an authored interaction clue.
    put(2, 1, 2, "minecraft:chest", {"facing": "north", "type": "single", "waterlogged": "false"},
        {"id": "minecraft:chest", "LootTable": "powers:chests/realm_memory", "LootTableSeed": 31 + SITES.index(site)})
    put(-2, 1, 2, "minecraft:stone_button", {"face": "floor", "facing": "north", "powered": "false"})
    result = list(blocks.values())
    if not 1 <= len(result) <= MAX_SITE_BLOCKS:
        raise ValueError(f"{alignment}/{site} has {len(result)} blocks")
    return result


def write_name(stream, name: str) -> None:
    encoded = name.encode("utf-8"); stream.extend(struct.pack(">H", len(encoded))); stream.extend(encoded)


def tag_header(stream, tag: int, name: str) -> None:
    stream.append(tag); write_name(stream, name)


def write_string_payload(stream, value: str) -> None:
    write_name(stream, value)


def write_compound_payload(stream, values: dict[str, object]) -> None:
    for name, value in values.items():
        if isinstance(value, str):
            tag_header(stream, 8, name); write_string_payload(stream, value)
        elif isinstance(value, int):
            tag_header(stream, 4, name); stream.extend(struct.pack(">q", value))
        else:
            raise TypeError(value)
    stream.append(0)


def structure_nbt(blocks: list[Block]) -> bytes:
    min_x = min(block.x for block in blocks); min_y = min(block.y for block in blocks); min_z = min(block.z for block in blocks)
    normalized = [Block(b.x - min_x, b.y - min_y, b.z - min_z, b.name, b.properties, b.nbt) for b in blocks]
    size = (max(b.x for b in normalized) + 1, max(b.y for b in normalized) + 1, max(b.z for b in normalized) + 1)
    states: list[tuple[str, tuple[tuple[str, str], ...]]] = []
    for block in normalized:
        key = (block.name, block.properties)
        if key not in states: states.append(key)
    out = bytearray((10, 0, 0))
    # 26.4.1 reads size through CompoundTag.getListOrEmpty. An IntArrayTag
    # silently loads as a zero-volume structure and every placement fails.
    tag_header(out, 3, "DataVersion"); out.extend(struct.pack(">i", 5141))
    tag_header(out, 9, "size")
    out.append(3)
    out.extend(struct.pack(">iiii", 3, *size))
    tag_header(out, 9, "palette"); out.append(10); out.extend(struct.pack(">i", len(states)))
    for name, properties in states:
        tag_header(out, 8, "id"); write_string_payload(out, name)
        if properties:
            tag_header(out, 10, "properties")
            for key, value in properties:
                tag_header(out, 8, key); write_string_payload(out, value)
            out.append(0)
        out.append(0)
    tag_header(out, 9, "blocks"); out.append(10); out.extend(struct.pack(">i", len(normalized)))
    for block in normalized:
        tag_header(out, 9, "pos"); out.append(3); out.extend(struct.pack(">i", 3)); out.extend(struct.pack(">iii", block.x, block.y, block.z))
        tag_header(out, 3, "state"); out.extend(struct.pack(">i", states.index((block.name, block.properties))))
        if block.nbt:
            tag_header(out, 10, "nbt"); write_compound_payload(out, block.nbt)
        out.append(0)
    tag_header(out, 9, "entities"); out.append(10); out.extend(struct.pack(">i", 0)); out.append(0)
    return gzip.compress(bytes(out), mtime=0)


def main() -> None:
    STRUCTURES.mkdir(parents=True, exist_ok=True)
    java_rows: list[str] = []
    for alignment in ("light", "dark"):
        for site_index, site in enumerate(SITES, start=1):
            blocks = sorted(authored(alignment, site), key=lambda b: (b.y, b.x, b.z))
            pieces: list[str] = []
            for piece_index, start in enumerate(range(0, len(blocks), MAX_PIECE_BLOCKS)):
                piece = blocks[start:start + MAX_PIECE_BLOCKS]
                name = f"{alignment}/{site}/piece_{piece_index:02d}"
                target = STRUCTURES / f"{name}.nbt"
                target.parent.mkdir(parents=True, exist_ok=True)
                target.write_bytes(structure_nbt(piece))
                min_x = min(block.x for block in piece); min_y = min(block.y for block in piece); min_z = min(block.z for block in piece)
                pieces.append(f'new Piece(PowersMod.id("realm/{name}"), {len(piece)}, {min_x}, {min_y}, {min_z})')
            site_id = f"{alignment}_memory_{site_index}"
            java_rows.append(f'\t\tMap.entry("{site_id}", List.of(\n\t\t\t\t' + ",\n\t\t\t\t".join(pieces) + "))")

    source = """package com.powers.realm;

import com.powers.PowersMod;
import net.minecraft.resources.Identifier;

import java.util.List;
import java.util.Map;

/** Generated bounded piece catalogue for the twelve authored realm structures. */
public final class RealmLandmarkTemplates {
\tpublic static final int MAX_SITE_BLOCKS = 2_048;
\tpublic static final int MAX_PIECE_BLOCKS = 128;
\tprivate static final Map<String, List<Piece>> PIECES = Map.ofEntries(
""" + ",\n".join(java_rows) + """
\t);

\tprivate RealmLandmarkTemplates() {
\t}

\t/** Ordered pieces for one stable MemorySite identifier. */
\tpublic static List<Piece> pieces(String siteId) {
\t\treturn PIECES.getOrDefault(siteId, List.of());
\t}

\t/** One structure-template piece and its placement offset from site centre/floor. */
\tpublic record Piece(Identifier template, int blocks, int offsetX, int offsetY, int offsetZ) {
\t\tpublic Piece {
\t\t\tif (template == null || blocks < 1 || blocks > MAX_PIECE_BLOCKS) {
\t\t\t\tthrow new IllegalArgumentException("Invalid realm template piece");
\t\t\t}
\t\t}
\t}
}
"""
    CATALOGUE.write_text(source, encoding="utf-8")


if __name__ == "__main__":
    main()

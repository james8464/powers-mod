#!/usr/bin/env python3
"""Generate the twelve bounded authored realm templates and their Java piece catalogue."""

from __future__ import annotations

import gzip
import struct
from collections import OrderedDict
from dataclasses import dataclass
from pathlib import Path


if __name__ == "__main__":
    import realm_cathedral, realm_city, realm_thrones
else:
    from scripts import realm_cathedral, realm_city, realm_thrones

ROOT = Path(__file__).resolve().parents[1]
STRUCTURES = ROOT / "src/main/resources/data/powers/structure/realm"
CATALOGUE = ROOT / "src/main/java/com/powers/realm/RealmLandmarkTemplates.java"
MAX_PIECE_BLOCKS = 128
MAX_SITE_BLOCKS = 8_192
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
    if site == "labyrinth":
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

    if site in ("labyrinth", "settlement"):
        realm_city.detail(site, dark, blocks, put)
    elif site in ("archive", "shrine"):
        realm_cathedral.detail(site, dark, blocks, put)
    elif site in ("font", "herald_court"):
        realm_thrones.detail(site, dark, blocks, put)
    else:
        raise ValueError(site)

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
            for old in (STRUCTURES / alignment / site).glob("piece_*.nbt"):
                if int(old.stem.split("_")[-1]) >= len(pieces):
                    old.unlink()
            site_id = f"{alignment}_memory_{site_index}"
            pairs = [", ".join(pieces[i:i+2]) for i in range(0, len(pieces), 2)]
            java_rows.append(f'\t\tMap.entry("{site_id}", List.of(\n\t\t\t\t' + ",\n\t\t\t\t".join(pairs) + "))")

    source = """package com.powers.realm;

import com.powers.PowersMod;
import net.minecraft.resources.Identifier;

import java.util.List;
import java.util.Map;

/** Generated bounded piece catalogue for the twelve authored realm structures. */
public final class RealmLandmarkTemplates {
\tpublic static final int MAX_SITE_BLOCKS = 8_192;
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

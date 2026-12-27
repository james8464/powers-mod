#!/usr/bin/env python3

import gzip
import importlib.util
import struct
import sys
import unittest
from tempfile import TemporaryDirectory
from zipfile import ZipFile
from pathlib import Path


ROOT = Path(__file__).resolve().parents[2]
SPEC = importlib.util.spec_from_file_location(
    "generate_realm_structures", ROOT / "scripts/generate_realm_structures.py")
GENERATOR = importlib.util.module_from_spec(SPEC)
assert SPEC.loader is not None
sys.modules[SPEC.name] = GENERATOR
SPEC.loader.exec_module(GENERATOR)


class GenerateRealmStructuresTest(unittest.TestCase):
    def test_standalone_pack_has_twelve_complete_vanilla_templates(self):
        from scripts.export_monuments import export
        with TemporaryDirectory() as directory:
            pack = Path(directory) / "POWERS-Monuments.zip"
            export(pack)
            with ZipFile(pack) as archive:
                notes = archive.read("READ-ME.txt").decode()
                self.assertEqual(12, notes.count("/place template"))
                for alignment in ("light", "dark"):
                    for site in GENERATOR.SITES:
                        identifier = f"{alignment}/{site}"
                        self.assertIn("monuments:" + identifier, notes)
                        data = gzip.decompress(archive.read(f"data/monuments/structure/{identifier}.nbt"))
                        self.assertNotIn(b"powers:", data)
                        self.assertIn(b"minecraft:chest", data)
                        self.assertNotIn(b"LootTable", data)

    def test_packaged_pieces_match_the_generator_and_use_list_dimensions(self):
        expected = set()
        for alignment in ("light", "dark"):
            for site in GENERATOR.SITES:
                blocks = sorted(GENERATOR.authored(alignment, site), key=lambda b: (b.y, b.x, b.z))
                limit = GENERATOR.MAX_PIECE_BLOCKS
                for index, start in enumerate(range(0, len(blocks), limit)):
                    path = GENERATOR.STRUCTURES / alignment / site / f"piece_{index:02d}.nbt"
                    expected.add(path)
                    data = gzip.decompress(path.read_bytes())
                    piece = blocks[start:start + limit]
                    self.assertEqual(gzip.decompress(GENERATOR.structure_nbt(piece)), data, str(path))
                    dimensions = []
                    for axis in "xyz":
                        values = [getattr(block, axis) for block in piece]
                        dimensions.append(max(values) - min(values) + 1)
                    self.assertIn(bytes.fromhex("09 0004") + b"size" + struct.pack(">Biiii", 3, 3, *dimensions),
                                  data, str(path))
        self.assertEqual(expected, set(GENERATOR.STRUCTURES.rglob("*.nbt")))

    def test_landmarks_have_distinct_skylines_and_clear_discovery_shafts(self):
        neighbours = ((1, 0, 0), (-1, 0, 0), (0, 1, 0), (0, -1, 0), (0, 0, 1), (0, 0, -1))
        for site in GENERATOR.SITES:
            shapes = []
            for alignment in ("light", "dark"):
                layout = GENERATOR.authored(alignment, site)
                cells = {(b.x, b.y, b.z) for b in layout}
                shapes.append({(x, y, z) for x, y, z in cells if y >= 10})
                with self.subTest(site=site, alignment=alignment):
                    self.assertGreaterEqual(max(b.y for b in layout), 28)
                    self.assertGreaterEqual(len(layout), 4000)
                    self.assertGreaterEqual(len({b.name for b in layout}), 18)
                    self.assertFalse(any(x == z == 0 and y > 1 for x, y, z in cells))
                    self.assertTrue(all(max(abs(x), abs(z)) <= 12 for x, y, z in cells))
                    isolated = [(x, y, z) for x, y, z in cells if not any(
                        (x+dx, y+dy, z+dz) in cells for dx, dy, dz in neighbours)]
                    self.assertEqual([], isolated)
            self.assertNotEqual(*shapes, site)

    def test_usable_chests_clear_spawns_and_walkable_labyrinths(self):
        for alignment in ("light", "dark"):
            for site in GENERATOR.SITES:
                layout = GENERATOR.authored(alignment, site)
                self.assertLessEqual(len(layout), GENERATOR.MAX_SITE_BLOCKS)
                self.assertFalse(any('amethyst' in b.name for b in layout), (alignment, site))
                cells = {(b.x, b.y, b.z): b for b in layout}
                self.assertEqual(len(layout), len(cells))
                self.assertEqual("minecraft:chest", cells[2, 1, 2].name)
                self.assertNotIn((2, 2, 2), cells, site)
                self.assertIn((-2, 0, 2), cells, site)
                if site != "labyrinth":
                    continue
                # Flood from the entrance, treating levers and clue buttons as passable.
                reached = {(0, -10)}
                queue = list(reached)
                while queue:
                    x, z = queue.pop()
                    for a, b in ((x+1, z), (x-1, z), (x, z+1), (x, z-1)):
                        if (a, b) in reached or (a, 0, b) not in cells:
                            continue
                        floor = cells.get((a, 1, b))
                        if (a, 2, b) in cells or floor and floor.name not in ("minecraft:lever", "minecraft:stone_button"):
                            continue
                        reached.add((a, b))
                        queue.append((a, b))
                levers = {(b.x, b.z) for b in layout if b.name == "minecraft:lever"}
                self.assertEqual(3, len(levers))
                self.assertTrue(levers.issubset(reached))
                self.assertIn((1, 2), reached)

    def test_landmark_cores_use_vanilla_alignment_blocks(self):
        self.assertEqual("minecraft:sea_lantern", GENERATOR.palette("light")["core"])
        self.assertEqual("minecraft:crying_obsidian", GENERATOR.palette("dark")["core"])


if __name__ == "__main__":
    unittest.main()

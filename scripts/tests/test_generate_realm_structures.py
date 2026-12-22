#!/usr/bin/env python3

import gzip
import importlib.util
import struct
import sys
import unittest
from pathlib import Path


ROOT = Path(__file__).resolve().parents[2]
SPEC = importlib.util.spec_from_file_location(
    "generate_realm_structures", ROOT / "scripts/generate_realm_structures.py")
GENERATOR = importlib.util.module_from_spec(SPEC)
assert SPEC.loader is not None
sys.modules[SPEC.name] = GENERATOR
SPEC.loader.exec_module(GENERATOR)


class GenerateRealmStructuresTest(unittest.TestCase):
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

    def test_landmark_cores_use_vanilla_alignment_blocks(self):
        self.assertEqual("minecraft:sea_lantern", GENERATOR.palette("light")["core"])
        self.assertEqual("minecraft:crying_obsidian", GENERATOR.palette("dark")["core"])


if __name__ == "__main__":
    unittest.main()

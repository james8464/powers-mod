"""Validate shipped monument data without a game install or importer dependencies."""
import ast
import gzip
import json
from pathlib import Path
import struct
import unittest

ROOT = Path(__file__).resolve().parents[2]
ASSETS = ROOT / 'src/main/resources/monuments'


class RealmImportTest(unittest.TestCase):
    def test_districts(self):
        # Read only literal settings so this test also runs without NumPy and nbtlib.
        tree = ast.parse((ROOT / 'scripts/realm_import.py').read_text())
        sites = next(ast.literal_eval(node.value) for node in tree.body
                     if isinstance(node, ast.Assign) and node.targets[0].id == 'SITES')
        extents = json.loads((ASSETS / 'extents.json').read_text())
        credits = (ASSETS / 'CREDITS.md').read_text()
        self.assertEqual(set(extents), {f.stem for f in ASSETS.glob('*.bin')})
        self.assertEqual(set(extents), {Path(s[0]).name for s in sites})
        for path, _, bounds, _, gate, length in sites:
            site = Path(path).name
            with self.subTest(site=site), (ASSETS / (site + '.bin')).open('rb') as stream:
                self.assertIn('/' + path + '/map.xml', credits)
                self.assertIn(site + '.bin', credits)
                self.check_district(stream, extents[site], bounds, gate, length)

    def check_district(self, stream, metadata, bounds, gate, length):
        def number():
            return struct.unpack('>i', stream.read(4))[0]

        size = number()
        for _ in range(size):
            state = stream.read(struct.unpack('>H', stream.read(2))[0]).decode()
            self.assertRegex(state, r'^minecraft:[a-z_]+(?:\[[a-z_]+=[a-z0-9_]+(?:,[a-z_]+=[a-z0-9_]+)*\])?$')
            self.assertNotRegex(state, r'command_block|spawner|_portal|:(water|lava|tnt|fire|jigsaw|structure_block)\b')
        self.assertEqual(number(), metadata['chunks'])
        self.assertEqual(gate, metadata['gate'])
        xmin, xmax, zmin, zmax = bounds
        ymin, ymax = metadata['min'][1], metadata['max'][1]
        self.assertGreaterEqual(ymin, -115)
        self.assertLess(ymax, 256)
        seen = set()
        floor = set()
        count = 0
        for _ in range(metadata['chunks']):
            cx, cz, length_bytes = struct.unpack('>iii', stream.read(12))
            self.assertNotIn((cx, cz), seen)
            seen.add((cx, cz))
            payload = gzip.decompress(stream.read(length_bytes))
            count += len(payload) // 5
            previous = -1
            for xz, y, index in struct.iter_unpack('>BhH', payload):
                x, z = cx*16 + (xz >> 4), cz*16 + (xz & 15)
                # The encoder walks each chunk in X, Y, Z order.
                key = (xz >> 4)*8192 + (y+115)*16 + (xz & 15)
                if key <= previous or index >= size or not (xmin <= x <= xmax and
                        ymin <= y <= ymax and zmin <= z <= zmax):
                    self.fail(f'Bad record at {(x,y,z)} in chunk {(cx,cz)}')
                previous = key
                if 0 <= y <= 3:
                    if gate in ('north', 'south'):
                        depth, lateral = (z-zmin if gate == 'north' else zmax-z), x
                    else:
                        depth, lateral = (x-xmin if gate == 'west' else xmax-x), z
                    if depth <= length and 4 <= lateral <= 12:
                        if y == 0:
                            floor.add((depth, lateral))
                        elif 5 <= lateral <= 11:
                            self.fail(f'Obstructed gate at {(x,y,z)}')
        self.assertEqual(len(floor), 9*(length+1))
        self.assertEqual(count, metadata['blocks'])
        self.assertFalse(stream.read(1))

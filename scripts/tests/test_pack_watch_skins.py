import json
import struct
import subprocess
import sys
import tempfile
import unittest
import zlib
from pathlib import Path
from zipfile import ZipFile


SCRIPT = Path(__file__).resolve().parents[1] / "pack_watch_skins.py"


def png(index, height=64):
    def chunk(kind, data):
        return struct.pack(">I", len(data)) + kind + data + struct.pack(">I", zlib.crc32(kind + data))

    header = struct.pack(">IIBBBBB", 64, height, 8, 6, 0, 0, 0)
    row = b"\0" + bytes([index, 0, 0, 255]) * 64
    return (b"\x89PNG\r\n\x1a\n" + chunk(b"IHDR", header)
            + chunk(b"IDAT", zlib.compress(row * height)) + chunk(b"IEND", b""))


class WatchPackTest(unittest.TestCase):
    def setUp(self):
        folder = tempfile.TemporaryDirectory()
        self.addCleanup(folder.cleanup)
        self.source = Path(folder.name)
        self.output = self.source / "skins.zip"
        self.expected = {}
        for index, colour in enumerate("red orange yellow green blue indigo violet".split()):
            data = png(index)
            (self.source / f"{colour}.png").write_bytes(data)
            self.expected[f"assets/powers/textures/entity/watch/{colour}.png"] = data

    def build(self):
        return subprocess.run([sys.executable, SCRIPT, self.source, self.output],
                              capture_output=True, text=True)

    def test_mixed_names_keep_exact_bytes_and_exclude_other_files(self):
        (self.source / "indigo.png").rename(self.source / "Rainbow-quest-Indigo-steve-on-planetminecraft-com.PNG")
        (self.source / "blue.png").rename(self.source / "Final-V-of-blue-steve-on-planetminecraft-com.png")
        (self.source / "green-garden.png").write_bytes(b"unrelated")
        result = self.build()
        self.assertEqual(0, result.returncode, result.stderr)
        with ZipFile(self.output) as archive:
            self.assertCountEqual(["pack.mcmeta", *self.expected], archive.namelist())
            pack = json.loads(archive.read("pack.mcmeta"))["pack"]
            self.assertEqual([104, 0], pack["min_format"])
            self.assertEqual([104, 0], pack["max_format"])
            for name, data in self.expected.items():
                self.assertEqual(data, archive.read(name))

    def test_invalid_inputs_leave_no_partial_pack(self):
        red = self.source / "red.png"
        for name, data, message in [
            ("red.png", None, "Missing skins: red"),
            ("red.png", png(0, 32), "64×64"),
            ("red.png", b"invalid", "invalid PNG"),
            ("Red Steve.png", png(0), "Multiple red skins"),
            ("Red-or-Blue Steve.png", png(0), "Multiple colours"),
        ]:
            with self.subTest(message=message):
                path = self.source / name
                if data is None:
                    red.unlink()
                else:
                    path.write_bytes(data)
                result = self.build()
                self.assertNotEqual(0, result.returncode)
                self.assertIn(message, result.stderr)
                self.assertFalse(self.output.exists())
                if path != red:
                    path.unlink()
                red.write_bytes(png(0))

    def test_existing_archive_is_preserved(self):
        self.output.write_bytes(b"original")
        self.assertNotEqual(0, self.build().returncode)
        self.assertEqual(b"original", self.output.read_bytes())

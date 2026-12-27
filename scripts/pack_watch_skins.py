#!/usr/bin/env python3
"""Pack personal Classic 64×64 skins for the seven POWERS kingdom watches."""

import argparse
import json
import re
from pathlib import Path
from zipfile import ZipFile, ZipInfo

if __package__:
    from .audit_non_item_assets import inspect_png
else:
    from audit_non_item_assets import inspect_png


COLOURS = ("red", "orange", "yellow", "green", "blue", "indigo", "violet")


def pack(source: Path, output: Path) -> None:
    skins = {}
    for path in sorted(source.iterdir()):
        if path.suffix.lower() != ".png" or path.is_symlink() or not path.is_file():
            continue
        stem = path.stem.lower()
        words = re.split(r"[^a-z0-9]+", stem)
        if stem not in COLOURS and "steve" not in words:
            continue
        matches = set(words).intersection(COLOURS)
        if not matches:
            continue
        if len(matches) > 1:
            raise ValueError(f"Multiple colours in {path.name}")
        colour = matches.pop()
        if colour in skins:
            raise ValueError(f"Multiple {colour} skins: {skins[colour].name}, {path.name}")
        if inspect_png(path)[:2] != (64, 64):
            raise ValueError(f"{path.name} must be a 64×64 Classic skin")
        skins[colour] = path

    missing = [colour for colour in COLOURS if colour not in skins]
    if missing:
        raise ValueError(f"Missing skins: {', '.join(missing)}")
    metadata = dict(description="POWERS • Kingdom watch skins",
                    min_format=[104, 0], max_format=[104, 0])
    with ZipFile(output, "x") as archive:
        archive.writestr(ZipInfo("pack.mcmeta"), json.dumps(dict(pack=metadata)))
        for colour in COLOURS:
            name = f"assets/powers/textures/entity/watch/{colour}.png"
            archive.writestr(ZipInfo(name), skins[colour].read_bytes())


if __name__ == "__main__":
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("source_folder", type=Path, help="One PNG per colour, e.g. red.png or Red Steve.png")
    parser.add_argument("output", type=Path, help="New resource pack ZIP")
    args = parser.parse_args()
    try:
        pack(args.source_folder, args.output)
    except (OSError, ValueError) as error:
        parser.error(str(error))

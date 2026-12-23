#!/usr/bin/env python3
"""Export single-template, vanilla-only copies of all twelve realm builds for Java 26.4.1."""

import json
from dataclasses import replace
from pathlib import Path
from zipfile import ZIP_DEFLATED, ZipFile, ZipInfo

if __package__:
    from .generate_realm_structures import SITES, authored, structure_nbt
else:
    from generate_realm_structures import SITES, authored, structure_nbt


def export(target: Path):
    notes = [
        'POWERS   /   Twelve monuments   /   Java Edition 26.4.1', '',
        'Place this ZIP in a disposable world’s datapacks folder, then use /reload.',
        'Use a flat clear area. A structure replaces blocks inside its footprint.',
        'Stand on the surface at the intended centre and run the matching command.',
        'Full structures use vanilla blocks and empty chests. Quests, powers and staged placement require the mod.', '',
    ]
    replacements = {'powers:pure_light': 'minecraft:quartz_block', 'powers:darkness': 'minecraft:polished_blackstone'}
    pack = dict(description='POWERS • Twelve monuments, Java 26.4.1', min_format=129, max_format=129)
    with ZipFile(target, 'w') as archive:
        def write(name, data):
            archive.writestr(ZipInfo(name), data, compress_type=ZIP_DEFLATED)

        write('pack.mcmeta', json.dumps(dict(pack=pack)))
        for alignment in ('light', 'dark'):
            for site in SITES:
                cells = sorted(authored(alignment, site), key=lambda b: (b.y, b.x, b.z))
                vanilla = [replace(b, name=replacements.get(b.name, b.name), nbt=None) for b in cells]
                if any(not b.name.startswith('minecraft:') for b in vanilla):
                    raise ValueError(f'Non-vanilla block in {alignment}/{site}')
                x, z = (min(getattr(b, axis) for b in cells) for axis in 'xz')
                identifier = f'{alignment}/{site}'
                write(f'data/monuments/structure/{identifier}.nbt', structure_nbt(vanilla))
                notes.append(f'/place template monuments:{identifier} ~{x} ~-1 ~{z}')
        write('READ-ME.txt', '\n'.join(notes) + '\n')


if __name__ == '__main__':
    export(Path('POWERS-Monuments.zip'))

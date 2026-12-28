#!/usr/bin/env python3
"""Build the 1.0.9 source inventory and validate its links to the canonical pair matrix.

Run python3 scripts/release_coverage.py --check to detect drift. Add --ordered FILE
to export both cast orders as test cases. Neither command claims runtime coverage.
"""
import argparse
import csv
import io
import json
import re
from collections import Counter, defaultdict
from itertools import combinations_with_replacement, product
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
JAVA = Path("src/main/java/com/powers")
DATA = Path("src/main/resources/data/powers")
CLIENT = Path("src/client/java/com/powers/client")
VERIFY = Path("docs/verification")
MATRIX = Path("docs/interactions/interaction-matrix.csv")


def read(path):
    return (ROOT / path).read_text(encoding="utf-8")


def rows(path):
    return csv.DictReader(io.StringIO(read(path)))


def require_same(name, actual, expected):
    delta = set(actual) ^ set(expected)
    if delta:
        raise ValueError(f"{name} mismatch: {sorted(delta)}")


def inventory():
    features = {}

    def add(kind, key, path):
        if (kind, key) in features:
            raise ValueError(f"Duplicate {kind} {key}")
        features[kind, key] = path

    for kind, source, pattern in [
        ("innate", "power/PowerRegistry", r'register\("([\w]+)"'),
        ("spell", "spell/SpellRegistry", r'spell\("([\w]+)"'),
        ("entity", "PowersEntities", r'= register\(\s*"([\w]+)"'),
        ("item", "PowersItems", r'(?:ModItemIds.create|colorCrystal|spawnEgg)\(\s*"([\w]+)"'),
        ("item", "PowersWeapons", r'new WeaponDef\("([\w]+)"'),
    ]:
        path = JAVA / (source + ".java")
        ids = re.findall(pattern, read(path))
        if not ids:
            raise ValueError(f"No registrations in {path}")
        for key in ids:
            add(kind, key, path)

    # Only the local register helper creates a BlockItem. Portal surfaces and
    # mirror tiles register as blocks without corresponding inventory items.
    blocks = JAVA / "PowersBlocks.java"
    source = read(blocks)
    keys = dict(re.findall(r'ResourceKey<Block>\s+(\w+)\s*=\s*key\("([\w]+)"\)', source))
    paired = re.findall(r'=\s*register\(\s*(\w+_KEY)\s*,', source)
    standalone = re.findall(r'Registry\.register\(BuiltInRegistries\.BLOCK,\s*(\w+_KEY)\s*,', source)
    require_same("Block registrations", paired + standalone, keys)
    require_same("Blockstate definitions", keys.values(),
                 [path.stem for path in (ROOT / "src/main/resources/assets/powers/blockstates").glob("*.json")])
    for field in paired + standalone:
        add("block", keys[field], blocks)
    for field in paired:
        add("item", keys[field], blocks)

    for path in (ROOT / "src/main/resources/masonry").glob("*.schem"):
        add("schematic", path.stem, path.relative_to(ROOT))

    imported = JAVA / "ImportedPackItems.java"
    textures = read(imported).split('"""')[1]
    for texture in textures.strip().split(","):
        add("item", "imported_" + texture.strip().replace(".", "_"), imported)
    require_same("Item definitions", [key for kind, key in features if kind == "item"],
                 [path.stem for path in (ROOT / "src/main/resources/assets/powers/items").glob("*.json")])

    bindings = JAVA / "power/crystals/CrystalAbilityCatalog.java"
    bound = re.findall(r'bindings.put\("(\w+)", List.of\((.*?)\)\);', read(bindings), re.S)
    actions = set()
    for crystal, ids in bound:
        if ("item", crystal) not in features:
            raise ValueError(f"Missing crystal item {crystal}")
        for ability in re.findall(r'"(\w+)"', ids):
            add("binding", crystal + "/" + ability, bindings)
            actions.add(ability)
    implementations = JAVA / "power/crystals/CrystalPowerRegistry.java"
    require_same("Crystal actions", actions, re.findall(r'case "(\w+)" -> new ', read(implementations)))
    for key in actions:
        add("crystal", key, implementations)

    for path in (ROOT / CLIENT).rglob("*Screen.java"):
        add("screen", path.stem, path.relative_to(ROOT))
    for directory in ("dimension", "worldgen/biome", "structure", "ranks", "knowledge_entries",
                      "creation_blueprints", "advancement", "allegiance"):
        folder = ROOT / DATA / directory
        for path in folder.rglob("*.nbt" if directory == "structure" else "*.json"):
            name = path.relative_to(folder).with_suffix("").as_posix()
            if directory == "ranks":
                for node in json.loads(read(path)):
                    add("rank", name + "/" + node["id"], path.relative_to(ROOT))
            else:
                add(directory, name, path.relative_to(ROOT))
    return features


def validate_matrix(features):
    catalogue = JAVA / "magic/MagicActionCatalogue.java"
    actions = {}
    for key, origin in re.findall(r'add\(actions, "(\w+)", MagicOrigin.(\w+)', read(catalogue)):
        if key in actions:
            raise ValueError(f"Duplicate action {key}")
        actions[key] = origin.lower()
        if origin in ("ARTIFACT", "REALM", "AMETHYST"):
            features[origin.lower(), key] = catalogue
    # The innate saved as size_shift is distinct from Yellow Crystal's size_shift.
    aliases = {("innate", "size_shift"): "size_morph"}
    ids = {(kind, key): aliases.get((kind, key), key) for kind, key in features
           if kind in ("innate", "spell", "crystal", "artifact", "realm", "amethyst")}
    require_same("Collision IDs", [(kind, value) for (kind, _), value in ids.items()],
                 [(kind, key) for key, kind in actions.items()])
    matrix = {}
    for line, row in enumerate(rows(MATRIX), 2):
        pair = tuple(sorted((row["first"], row["second"])))
        if pair in matrix or not row["mechanics"] or not row["outcome"]:
            raise ValueError(f"Duplicate or incomplete pair at {MATRIX}:{line}")
        for side in ("first", "second"):
            if actions[row[side]] != row[side + "_origin"].lower():
                raise ValueError(f"Incorrect origin at {MATRIX}:{line}")
        matrix[pair] = line, row["outcome"], row["motif"]
    require_same("Canonical pairs", matrix, combinations_with_replacement(sorted(actions), 2))
    return ids, matrix


def report(features, ids):
    historical = defaultdict(list)
    for line, row in enumerate(rows(VERIFY / "26.4-live-coverage.csv"), 2):
        key = row["feature"].split(":")[-1]
        historical[row["type"], key].append(f"L{line} {row['observed scope']}")
    screens = {"PowerSelectionScreen": "power selection", "ArtifactCatalogueScreen": "artifact library",
               "GrimoireIndexScreen": "grimoire index", "ArcaneCrucibleScreen": "arcane crucible",
               "CelestialLocatorScreen": "locator", "TeleportInputScreen": "teleport",
               "RankMazeScreen": "rank maze light"}
    result = io.StringIO()
    writer = csv.writer(result, lineterminator="\n")
    writer.writerow(["type", "feature", "source", "interaction-matrix.csv action", "implementation",
                     "historical only (26.4-live-coverage.csv)", "remaining 1.0.9 verification"])
    for (kind, key), source in sorted(features.items()):
        prior = historical[kind, screens.get(key, key) if kind == "screen" else key]
        if key == "RankMazeScreen":
            prior = prior + historical[kind, "rank maze darkness"]
        remaining = {
            "block": "Check placement, interaction and save persistence in its realm.",
            "schematic": "Inspect materials, openings and chunk boundaries in a fresh world.",
            "item": "Obtain and use in survival. Check inventory and resulting state.",
            "screen": "Exercise every control, narration and scaled layouts.",
            "entity": "Exercise AI, phases, drops, death and reload.",
            "rank": "Earn and verify perks across reload.",
            "binding": "Select mode and verify the cast consumes the correct resources.",
            "dimension": "Enter, save, rejoin and return with companion.",
            "structure": "Find generated structure and verify placement and loot.",
            "knowledge_entries": "Check reveal conditions and answer against gameplay.",
            "advancement": "Earn in survival and check persistence.",
        }.get(kind, "Exercise in a fresh world and verify consequences.")
        if (kind, key) in ids:
            remaining = "Verify costs, outcomes, ordered interactions and cleanup in play."
        writer.writerow([kind, key, source, ids.get((kind, key), ""),
                         "Implemented but partially verified (source)", " | ".join(prior), remaining])
    return result.getvalue()


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--check", action="store_true")
    parser.add_argument("--ordered", type=Path, metavar="FILE")
    parser.add_argument("--results", type=Path, metavar="FILE",
                        help="Compare ordered resolver results with the canonical pairs.")
    args = parser.parse_args()
    features = inventory()
    ids, matrix = validate_matrix(features)
    # A rite reuses the school's resolver. Count each school only once in the pair matrix.
    schools = ids.copy()
    rites = JAVA / "power/rites/Rite.java"
    entries = re.findall(r'^\s*([A-Z_]+)\("(\w+)",', read(rites), re.M)
    if not entries:
        raise ValueError(f"No rites in {rites}")
    for name, school in entries:
        key = "rite", name.lower()
        if school not in ids.values() or key in features:
            raise ValueError(f"Invalid rite mapping {name} -> {school}")
        features[key] = rites
        schools[key] = school
    content = report(features, schools)
    target = VERIFY / "1.0.9-coverage.csv"
    if args.check:
        if read(target) != content:
            raise SystemExit(f"Outdated {target}. Run python3 scripts/release_coverage.py")
    else:
        (ROOT / target).write_text(content, encoding="utf-8")
    if args.results:
        seen = set()
        for row in rows(args.results):
            pair = row["first"], row["second"]
            if pair in seen or int(row["verified_resolver_contexts"]) != 1608:
                raise ValueError(f"Duplicate or incomplete execution for {pair}")
            seen.add(pair)
            _, outcome, motif = matrix[tuple(sorted(pair))]
            if (row["neutral"], row["motif"]) != (outcome, motif):
                raise ValueError(f"Unexpected neutral resolution for {pair}")
        require_same("Executed orders", seen, product(ids.values(), repeat=2))
        print(f"{len(seen) * 1608} resolver contexts checked")
    if args.ordered:
        with args.ordered.open("w", encoding="utf-8", newline="") as out:
            writer = csv.writer(out, lineterminator="\n")
            writer.writerow(["first action", "second action", "interaction-matrix.csv line",
                             "canonical outcome", "canonical motif", "ordered gameplay verification"])
            for pair in product(sorted(ids.values()), repeat=2):
                writer.writerow([*pair, *matrix[tuple(sorted(pair))], "Outstanding"])
    print(dict(sorted(Counter(kind for kind, _ in features).items())))
    print(f"{len(features)} features, {len(matrix)} canonical pairs, {len(ids)**2} ordered scenarios")


if __name__ == "__main__":
    main()

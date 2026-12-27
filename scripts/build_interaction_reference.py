#!/usr/bin/env python3
"""Update the data inside the standalone interaction reference."""

from __future__ import annotations

import argparse
import csv
import json
import re
from itertools import combinations_with_replacement
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1] / "docs" / "interactions"
PAGE = ROOT / "reference.html"
MARKER = '<script id="catalogue" type="application/json">'
ACTION_FIELDS = (
    "id", "origin", "aspects", "delivery", "intent", "significance",
    "potency", "range", "duration", "energy", "cooldown",
)
RULE_FIELDS = (
    "outcome", "motif", "intensity", "replacement_aspect", "mechanics",
    "first_potency", "second_potency", "first_duration", "second_duration",
    "first_range", "second_range", "blocks_first", "blocks_second",
)


def catalogue(text: str) -> dict[str, dict[str, str]]:
    rows = [
        [value.strip().strip("`") for value in row.strip("|").split("|")]
        for row in text.splitlines() if row.startswith("|")
    ]
    headings = [name.lower() for name in rows[0]]
    if not set(ACTION_FIELDS) <= set(headings):
        raise ValueError("Missing action catalogue columns")
    actions = {}
    for values in rows[2:]:
        row = dict(zip(headings, values, strict=True))
        name = row["id"]
        if not re.fullmatch("[a-z0-9_]+", name) or name in actions:
            raise ValueError(f"Unknown or duplicate action ID {name}")
        actions[name] = {key: row[key] for key in ACTION_FIELDS}
    if not actions:
        raise ValueError("No actions found")
    return actions


def build(actions, rows):
    # The CSV has one orientation per pair. Store only the upper triangle.
    # A small set of identical rules accounts for thousands of rows.
    ids = sorted(actions)
    rules = []
    pairs = {}
    for row in rows:
        a, b = row["first"], row["second"]
        if a > b or a not in actions or b not in actions or (a, b) in pairs:
            raise ValueError(f"Unexpected or duplicate pair {a}, {b}")
        if actions[a]["origin"] != row["first_origin"] or actions[b]["origin"] != row["second_origin"]:
            raise ValueError(f"Origin mismatch for {a}, {b}")
        rule = {key: row[key] for key in RULE_FIELDS}
        if rule not in rules:
            rules.append(rule)
        pairs[a, b] = rules.index(rule)
    for pair in combinations_with_replacement(ids, 2):
        if pair not in pairs:
            raise ValueError(f"Missing pair {pair}")
    return {
        "actions": [actions[key] for key in ids],
        "rules": rules,
        "pairs": [[pairs[a, b] for b in ids[i:]] for i, a in enumerate(ids)],
    }


def render(page: str, data: dict) -> str:
    before, after = page.split(MARKER)
    _, end = after.split("</script>", 1)
    encoded = json.dumps(data, ensure_ascii=False, separators=(",", ":"))
    # The parser recognises a closing script tag even in a JSON string.
    encoded = encoded.replace("<", "\\u003c")
    return before + MARKER + encoded + "</script>" + end


def main() -> int:
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--check", action="store_true", help="fail if the committed page is stale")
    args = parser.parse_args()
    actions = catalogue((ROOT / "action-catalogue.md").read_text(encoding="utf-8"))
    with (ROOT / "interaction-matrix.csv").open(newline="", encoding="utf-8") as stream:
        data = build(actions, csv.DictReader(stream))
    original = PAGE.read_text(encoding="utf-8")
    updated = render(original, data)
    if args.check and original != updated:
        print("Run python3 scripts/build_interaction_reference.py to refresh the reference.")
        return 1
    if not args.check:
        PAGE.write_text(updated, encoding="utf-8")
    print(f"{len(actions)} actions, {sum(map(len, data['pairs']))} pairs, {len(data['rules'])} rules")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())

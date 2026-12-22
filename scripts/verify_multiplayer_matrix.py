"""Join server cast receipts to the independent ordered resolver export."""
import argparse
import csv
import re
from pathlib import Path


def verify(resolver, server, output):
    rows = list(csv.DictReader(resolver))
    if len(rows) != 4096 or len({(r["first"], r["second"]) for r in rows}) != len(rows):
        raise ValueError("Expected 4,096 distinct resolver orders")
    log = server.read()
    if "All 1 required tests passed" not in log:
        raise ValueError("Missing isolated server pass")
    results = {}
    for existing, casts in re.findall(r"POWERS_LIVE_ORDERS existing=(\w+) casts=(\S+)", log):
        for cast in casts.split(","):
            caller, outcome, motif, decision = cast.split(":")
            key = caller, existing
            if key in results or decision not in ("commit", "block"):
                raise ValueError(f"Invalid or duplicate receipt {key}")
            results[key] = outcome, motif, decision
    for row in rows:
        key = row["first"], row["second"]
        outcome, motif, decision = results.pop(key, (None, None, None))
        if (outcome, motif) != (row["neutral"], row["motif"]):
            raise ValueError(f"Missing or incorrect response for {key}: {outcome}, {motif}")
        row["live_pair_coverage"] = "server cast lifecycle with three embedded players"
        row["caller_decision"] = decision
    if results or sum(r["caller_decision"] == "block" for r in rows) != 235:
        raise ValueError("Unexpected additional receipts or block count")
    writer = csv.DictWriter(output, fieldnames=list(rows[0]))
    writer.writeheader()
    writer.writerows(rows)


if __name__ == "__main__":
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("resolver", type=Path)
    parser.add_argument("server", type=Path)
    parser.add_argument("output", type=Path)
    args = parser.parse_args()
    if args.output.resolve() in (args.resolver.resolve(), args.server.resolve()):
        parser.error("Use a separate output path")
    with args.resolver.open() as resolver, args.server.open() as server, args.output.open("w", newline="") as out:
        verify(resolver, server, out)

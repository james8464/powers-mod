"""Assert server outcomes after driving a real client in a fresh arena."""
import re

from gameplay_replay import ROOT, prepare_client_launch, replay


def verify(log):
    chat = "\n".join(row for row in log.splitlines() if "[CHAT]" in row)
    health = [float(n) for n in re.findall(r"FireTarget has the following entity data: ([\d.]+)f", chat)]
    print("FireTarget health", health)
    failures = [marker for marker in ("VERIFIED_GROWTH", "VERIFIED_LAMP", "VERIFIED_FRAME",
                                     "VERIFIED_STORM_TERRAIN", "VERIFIED_FLING", "VERIFIED_LIFT", "VERIFIED_SPIRIT", "VERIFIED_BODY")
                if not any(row.endswith("] " + marker) for row in chat.splitlines())]
    if len(health) != 2 or health[0] != 100 or not 0 < health[1] < health[0]:
        failures.append("fireball damage")
    storm = [float(n) for n in re.findall(r"StormTarget has the following entity data: ([\d.]+)f", chat)]
    print("StormTarget health", storm)
    if len(storm) != 2 or storm[0] != 100 or not 0 < storm[1] < storm[0]:
        failures.append("lightning damage")
    quick = [float(n) for n in re.findall(r"QuickTarget has the following entity data: ([\d.]+)f", chat)]
    print("QuickTarget health", quick)
    if len(quick) != 2 or quick[0] != 100 or not 0 < quick[1] < quick[0]:
        failures.append("single-cast fireball damage")
    if failures:
        raise RuntimeError(f"Unverified outcomes: {failures}")


if __name__ == "__main__":
    output = ROOT / "build/gameplay-replay"
    replay("focused", {"Tester": ROOT / "scripts/interaction-proof.tsv"},
           prepare_client_launch(), output)
    verify((output / "focused/Tester.log").read_text(errors="replace"))

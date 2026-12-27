"""Assert server outcomes after driving a real client in a fresh arena."""
import re

from gameplay_replay import ROOT, prepare_client_launch, replay


def verify(log):
    chat = "\n".join(row for row in log.splitlines() if "[CHAT]" in row)
    health = [float(n) for n in re.findall(r"FireTarget has the following entity data: ([\d.]+)f", chat)]
    print("FireTarget health", health)
    failures = [marker for marker in ("VERIFIED_DROP", "VERIFIED_SHELL_BLAST", "VERIFIED_WARD", "VERIFIED_BROKEN", "VERIFIED_REFLECT",
                                     "VERIFIED_GROWTH", "VERIFIED_LAMP", "VERIFIED_FRAME",
                                     "VERIFIED_COPPER", "VERIFIED_ROD", "VERIFIED_STORM_TERRAIN", "VERIFIED_GRIP", "VERIFIED_FLING", "VERIFIED_LIFT", "VERIFIED_SPIRIT", "VERIFIED_BODY")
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
    # At rank 10 the relay must clear the delayed 7.375-block blast yet stay inside the 7.5-block chain.
    for target in ("CopperSource", "CopperRelay", "GroundSource", "GroundRelay"):
        samples = [float(n) for n in re.findall(
            rf"{target} has the following entity data: ([\d.]+)f", chat)]
        print(target, "health", samples)
        if len(samples) != 2 or samples[0] != 100:
            failures.append(f"{target} baseline or final health")
        elif target == "GroundRelay":
            if samples[1] != samples[0]:
                failures.append("rod failed to stop conduction")
        elif not 0 < samples[1] < samples[0]:
            failures.append(f"{target} did not take lightning damage")
    if failures:
        raise RuntimeError(f"Unverified outcomes: {failures}")


if __name__ == "__main__":
    output = ROOT / "build/gameplay-replay"
    replay("focused", {"Tester": ROOT / "scripts/interaction-proof.tsv"},
           prepare_client_launch(), output)
    verify((output / "focused/Tester.log").read_text(errors="replace"))

"""Run two clients through one uninterrupted, disposable local server campaign."""
import argparse
import csv
import json
import os
import re
from collections import Counter

from gameplay_replay import ROOT, instructions, prepare_client_launch, projection_returns, replay, scenarios
from interaction_proof import verify


def append(rows, offset, steps, rename=None):
    for step in steps:
        tick, operation, argument = step.split("\t", 2)
        if rename:
            argument = argument.replace("SpellCaster", rename)
        rows.append((offset + int(tick), operation.upper(), argument))


def plan(output, short=False):
    output.mkdir(parents=True, exist_ok=True)
    first, second = [], []
    append(first, 0, instructions(ROOT / "scripts/interaction-proof.tsv"))
    first.append((195, "COMMAND", "powers testing profile start 1 2"))
    # Under load the first probe can reach the server in the arrow's spawn tick.
    # Resample the same tagged arrow beyond its spawn point, without firing another.
    reflect = next(arg for _, _, arg in first if arg.endswith("run say VERIFIED_REFLECT"))
    first.append((2275, "COMMAND", reflect))
    append(second, 0, instructions(ROOT / "scripts/party-workload.tsv"))
    if not short:
        recordings = scenarios()

        def archived(name):
            return instructions(next(iter(recordings[name].values())))

        first.extend([(2260, "COMMAND", "forceload add 776 776 824 824"),
                      (2280, "COMMAND", "effect give @s minecraft:instant_health 1 5 true")])
        innates = [s.replace("{NoAI:1b,PersistenceRequired:1b}",
                             "{NoAI:1b,NoGravity:1b,PersistenceRequired:1b}")
                   .replace("800.5 101 800.5 0 28", "800.5 101 800.5 0 21.5")
                   .replace("unless block 800 101 804 minecraft:wheat[age=0]",
                            "if block 800 101 804 minecraft:wheat unless block 800 101 804 minecraft:wheat[age=0]")
                   for s in archived("dark-routed-innates")]
        innates = projection_returns(innates)
        # Reset the range after knockback, flight and destructive casts. Keep targets above craters.
        for tick in (2442, 2802, 2932, 3072):
            innates.extend([f"{tick}\tCOMMAND\tfill 798 100 798 802 100 806 minecraft:stone",
                            f"{tick+2}\tCOMMAND\tfill 798 101 798 802 105 806 minecraft:air",
                            f"{tick+4}\tCOMMAND\ttp @s 800.5 101 800.5 0 0"])
        append(first, 2400, innates)
        first.append((5770, "COMMAND", "forceload remove 776 776 824 824"))
        first.append((5800, "COMMAND", "forceload add 1400 1400 1450 1450"))
        routed = [s.replace("1425.5 0 34", "1425.5 0 90")
                  .replace("1450 180 1450 minecraft:air", "1450 112 1450 minecraft:air")
                  .replace("data merge entity @s {Health:4.0f}", "attribute @s minecraft:max_health get")
                  .replace("1425 101 1428 #powers:crucible_frame", "1425 103 1425 minecraft:glowstone")
                  .replace("powers:darkness_block", "powers:darkness")
                  for s in archived("dark-crystals-uniques")]
        # Echoes kill fresh actors before the test can position them. A surviving
        # Soul Link owns the caster's mind until the linked pair is released.
        routed.extend(["980\tCOMMAND\tkill @e[type=powers:echo_clone,distance=..72]",
                       "1790\tCOMMAND\tkill @e[name=LinkedOne]",
                       "1800\tCOMMAND\tkill @e[name=LinkedTwo]",
                       "2560\tCOMMAND\tkill @e[type=powers:darkness_creature,distance=..48]"])
        # Let Ally's Chrono Stop finish before Tester opens Time Shift. For
        # realm round trips keep the selected blade and use it again to return.
        # Allow 275 client ticks to generate each realm before sending the use.
        arrival_delay = 0
        for step in sorted(routed, key=lambda s: int(s.split("\t", 1)[0])):
            raw, op, arg = step.split("\t", 2)
            tick = int(raw)
            if tick in (2980, 3340, 3700):
                arrival_delay += 95
            if tick in (3040, 3400, 3760):
                op, arg = "USE", "main"
            first.append((6080 + tick + arrival_delay, op, arg))
        second.extend([(2240, "COMMAND", "gamemode creative @s"), (2260, "COMMAND", "tag @s remove darkness"),
                       (2290, "COMMAND", "forceload add -16 -16 80 16"),
                       (2310, "COMMAND", "forceload add 296 296 304 308")])
        # The default ward dampens within 20 blocks. Aim from beyond it but within spell reach.
        practical = [s.replace("40 101 12", "40 101 26").replace("40 102 12", "40 102 26")
                     .replace("60 101 0 0 0", "60 101 0 0 10")
                     .replace("10 101 0 0 0", "10 101 0 0 10")
                     .replace("summon minecraft:cow 10 101 5 {", "summon minecraft:cow 10.5 101 5.5 {Invulnerable:1b,")
                     .replace("summon minecraft:cow 60 101 5 {", "summon minecraft:cow 60.5 101 5.5 {Invulnerable:1b,")
                     .replace("summon powers:power_test_actor 0 101 5",
                              "powers testing actor spawn AnchorTarget")
                     for s in archived("practical-spells")]
        # Remove leftover combatants from the disposable arena before spawning spell targets.
        practical.extend(["350\tCOMMAND\tkill @e[type=!minecraft:player,distance=..96]",
                          "511\tCOMMAND\ttp @s 0.5 101 0.5 0 6",
                          "515\tCOMMAND\tfill -2 100 -1 2 100 7 minecraft:stone",
                          "530\tCOMMAND\ttp @e[name=AnchorTarget,limit=1] 0.5 101 5.5",
                          "535\tCOMMAND\tdata merge entity @e[name=AnchorTarget,limit=1] {NoAI:1b,NoGravity:1b,PersistenceRequired:1b}"])
        append(second, 2350, practical, "Ally")
        append(second, 4550, archived("soul-scenario"))
        # Soul Compass puts the reader in Spectator for up to 600 ticks. End the
        # view after the result frame, before using the book to change pages.
        second.extend([(4820, "COMMAND", "powers return"),
                       (4850, "COMMAND", "execute if entity @s[gamemode=creative] run say PARTY_COMPASS_RETURNED")])
        # Exercise the time-lock race. Retry once after the other player's freeze window.
        cartographer = [s for s in archived("cartographer-scenario") if "\tLOCATOR\t" not in s]
        # Select the page before the other player stops the world. Opening
        # the selection UI during the freeze is intentionally disallowed.
        append(second, 4830, cartographer)
        second.extend([(5250, "CLOSE", "screen"), (5270, "USE", "main"),
                       (5300, "LOCATOR", "biome minecraft:plains")])
        second.extend([(5330, "CLOSE", "screen"),
                       (5340, "COMMAND", "fill -3 140 -7 3 140 3 minecraft:stone"),
                       (5350, "COMMAND", "tp @s 0 141 0 0 90"),
                       (5400, "COMMAND", "item replace entity @s weapon.mainhand with powers:imported_book_grimoire_wild"),
                       (5420, "GRIMOIRE", "book_grimoire_wild 2"),
                       (5460, "USE", "main"), (5550, "SCREENSHOT", "sanctuary"),
                       (5600, "COMMAND", "fill 296 65 296 304 85 308 minecraft:air")])
        append(second, 5700, archived("scenario-ruin-cancel"))
        second.extend([(6350, "COMMAND", "execute in minecraft:overworld run tp @s 0.5 101 0.5 0 0"),
                       (6380, "COMMAND", "gamemode survival @s")])
        # Clear the earlier chamber's footprint and place from its central aisle.
        crystals = [s.replace("-8.5 106 0.5", "-8.5 101 0.5")
                    .replace("kill @e[type=powers:echo_clone]", "kill @e[type=powers:echo_clone,distance=..48]")
                    for s in archived("crystals")]
        crystals.append("450\tCOMMAND\tfill -15 101 -6 -3 110 6 minecraft:air")
        append(second, 6500, crystals)
        # The menu driver inserts 50 ticks per binding and 36 per menu opening.
        # Keep the second client active while the first finishes its realm journeys.
        # Compensate for menu expansion and the second connection joining after Tester.
        menus = 36 * sum(op == "GRIMOIRE" for _, op, _ in second)
        second.extend([(12860 - menus, "LOOK", "180 5"), (12900 - menus, "SCREENSHOT", "aura"),
                       (12910 - menus, "SCREENSHOT", "aura-moving")])
        for tick in range(8550, 13100, 600):
            second.extend([(tick, "COMMAND", "tick query"), (tick+60, "SCREENSHOT", "party")])
        # A real recipient takes three hits. Even the breaking hit must be absorbed.
        finale = [
            (12800, "CLOSE", "screen"),
            (12810, "COMMAND", "execute in minecraft:overworld run tp @s 3.5 101 1.5 0 0"),
            (12825, "COMMAND", "fill -8 100 -8 10 100 15 minecraft:stone"),
            (12835, "COMMAND", "fill -8 101 -8 10 108 15 minecraft:air"),
            (12840, "COMMAND", "kill @e[type=!minecraft:player,distance=..30]"),
            (12845, "COMMAND", "tp Ally 3.5 101 8.5 180 0"),
            (12850, "COMMAND", "tp @s 3.5 101 1.5 0 0"),
            (12855, "COMMAND", "effect clear Ally"),
            (12865, "COMMAND", "effect give Ally minecraft:instant_health 1 7 true"),
            (12875, "COMMAND", "gamemode survival Ally"),
            # Ally's earlier self-cast can still be up. It must not stand in for Tester's gift.
            # Temporary absorption keeps this reset harmless if that field has already broken.
            (12876, "COMMAND", "effect give Ally minecraft:absorption 5 130 true"),
            (12878, "COMMAND", "damage Ally 500 minecraft:magic"),
            (12880, "COMMAND", "powers testing refill"),
            (12882, "COMMAND", "effect clear Ally minecraft:absorption"),
            (12885, "COMMAND", "item replace entity @s weapon.mainhand with powers:imported_book_grimoire_wild"),
            (12905, "GRIMOIRE", "book_grimoire_wild 2"), (12945, "LOOK", "0 0"), (12955, "USE", "main"),
            (13005, "COMMAND", "data get entity Ally Health"),
            (13025, "SCREENSHOT", "party-ward"), (13030, "COMMAND", "damage Ally 12 minecraft:magic"),
            (13045, "COMMAND", "data get entity Ally Health"), (13055, "COMMAND", "damage Ally 500 minecraft:magic"),
            (13075, "COMMAND", "data get entity Ally Health"), (13090, "COMMAND", "damage Ally 4 minecraft:magic"),
            (13100, "COMMAND", "data get entity Ally Health"),
            (13110, "COMMAND", "execute as Ally run powers consent locator allow"),
            (13120, "COMMAND", "item replace entity @s weapon.mainhand with powers:imported_book_grimoire_blight"),
            (13135, "GRIMOIRE", "book_grimoire_blight 0"), (13160, "USE", "main"),
            (13225, "SCREENSHOT", "paired-reading")]
        # The archived Starfall, Plant Healing and Light Crystal groups each switch to
        # the Partisan and back. live_menus waits 16 ticks per switch before binding.
        blade_swaps = 3 * 2 * 16
        offset = 86 + blade_swaps + 50 * sum(op == "ARTIFACT" for _, op, _ in first)
        first.extend((t - offset, op, arg) for t, op, arg in finale)
        # A second pass targets an actual consenting player, independent of mob positioning.
        duel = [
            (13290, "COMMAND", "execute as Ally run powers consent teleport allow"),
            (13300, "COMMAND", "execute as Ally run powers consent possession allow"),
            (13310, "COMMAND", "execute as Ally run powers consent dreamwalk allow"),
            (13320, "COMMAND", "execute as Ally run powers testing refill"),
            (13330, "COMMAND", "item replace entity @s weapon.mainhand with powers:lycanbane"),
            (13350, "KEY", "sneak on"), (13358, "USE", "main"),
            (13390, "CLOSE", "screen"), (13400, "KEY", "sneak off")]
        for tick, action in ((13500, "innate/energy_drain"), (13700, "innate/vessel_possession"),
                             (14100, "crystal/dreamwalking")):
            duel.extend([(tick-60, "COMMAND", "tp @s 3.5 101 1.5 0 0"),
                         (tick-50, "COMMAND", "tp Ally 3.5 101 6.5 180 0"),
                         (tick-30, "COMMAND", "effect give Ally minecraft:instant_health 1 7 true"),
                         (tick, "ARTIFACT", "darkness " + action + " -1"),
                         (tick+50, "COMMAND", "data get entity @s playerGameType"),
                         (tick+60, "SCREENSHOT", "paired-cast")])
            if action != "innate/energy_drain":
                duel.append((tick+120, "COMMAND", "powers return"))
        # Allow the full 600-tick dreamwalk to end before the next ritual.
        # Anchor a consenting player, then remove their active effect with Dispel.
        duel.extend([(14900, "COMMAND", "tp @s 3.5 101 1.5 0 0"),
                     (14910, "COMMAND", "tp Ally 3.5 101 7.5 180 0"),
                     (14920, "COMMAND", "item replace entity @s weapon.mainhand with powers:imported_book_grimoire_deep"),
                     (14940, "GRIMOIRE", "book_grimoire_deep 0"), (14960, "USE", "main"),
                     (15040, "COMMAND", "effect give Ally minecraft:resistance 90 1 true"),
                     (15060, "COMMAND", "item replace entity @s weapon.mainhand with powers:imported_book_grimoire_abyssal"),
                     (15090, "GRIMOIRE", "book_grimoire_abyssal 1"), (15110, "USE", "main"),
                     (15170, "COMMAND", "execute unless data entity Ally active_effects[{id:'minecraft:resistance'}] run say PARTY_DISPEL")])
        first.extend((t - offset - 72, op, arg) for t, op, arg in duel)
        for role in (first, second):
            shift = offset + 144 + 150 if role is first else 36 * sum(op == "GRIMOIRE" for _, op, _ in second)
            role.extend([(15600 - shift, "COMMAND", "execute if entity Tester if entity Ally run say PARTY_TOGETHER"),
                         (15650 - shift, "COMMAND", "powers diagnose"), (15700 - shift, "SCREENSHOT", "finish")])
    paths = {}
    for role, rows in (("Tester", first), ("Ally", second)):
        path = output / (role + ".tsv")
        path.write_text("".join(f"{t}\t{op}\t{arg}\n" for t, op, arg in sorted(rows, key=lambda row: row[0])))
        paths[role] = path
    return paths


def verify_gift(chat):
    gifts = [line for line in chat if re.search(r"Tester wrapped .*Ally in a Darkness ward \(320 integrity\)", line)]
    if len(gifts) != 1:
        raise RuntimeError("Missing or duplicate gift from Tester to Ally")


def check(home, short=False):
    log = (home / "server.log").read_text(errors="replace")
    records = re.findall(r"POWERS_QA_CAST (\d+) (\d+) (\S+) (\w+)", log)
    with (home / "attempts.csv").open("w") as stream:
        writer = csv.writer(stream)
        writer.writerow(["tick", "actor", "action", "result"])
        writer.writerows(records)
    counts = Counter(action for _, _, action, result in records if result == "NONE")
    (home / "successes.json").write_text(json.dumps(counts, indent=2, sort_keys=True) + "\n")
    for role in ("Tester", "Ally"):
        text = (home / (role + ".log")).read_text(errors="replace")
        chat = [row.split("[CHAT] ", 1)[1] for row in text.splitlines() if "[CHAT] " in row]
        if not short and not any(row.endswith("] PARTY_TOGETHER") for row in chat):
            raise RuntimeError(f"{role} did not see both players at completion")
        if not short:
            verify_gift(chat)
        if role == "Tester":
            verify(text)
            if not short:
                health = [float(m) for m in re.findall(r"Ally has the following entity data: ([\d.]+)f",
                                                       "\n".join(chat))]
                if len(health) < 4 or not (health[-4] == health[-3] == health[-2] > health[-1] > 0):
                    raise RuntimeError(f"Unexpected gift health sequence {health}")
        else:
            if not short and not any(row.endswith("] PARTY_COMPASS_RETURNED") for row in chat):
                raise RuntimeError("Ally did not return from the Soul Compass view")
            for marker in ("Look through my eyes", "Your eyes are yours again", "I remember watch",
                           "I saw no spell fail", "I return to the blade"):
                if not any(marker in row for row in chat):
                    raise RuntimeError(f"Missing Shadow feedback {marker}")
    if not short:
        rejected = [row for row in records if row[-1] != "NONE"]
        if rejected:
            raise RuntimeError(f"Rejected campaign casts {rejected}")
        with (ROOT / "docs/verification/1.0.9-coverage.csv").open() as register:
            expected = {r["interaction-matrix.csv action"] for r in csv.DictReader(register)
                        if r["type"] in ("innate", "crystal", "spell")}
        if len(expected) != 45 or expected - counts.keys():
            raise RuntimeError(f"Missing server-confirmed casts {sorted(expected - counts.keys())}")
    if not records or not counts:
        raise RuntimeError("No server-confirmed successful casts recorded")


if __name__ == "__main__":
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--short", action="store_true")
    parser.add_argument("--name", default="party")
    args = parser.parse_args()
    if not re.fullmatch("[a-zA-Z0-9_-]+", args.name):
        parser.error("Use a fresh alphanumeric run name")
    out = ROOT / "build" / "continuous" / args.name
    scripts = plan(out / "inputs", args.short)
    os.environ["POWERS_QA_CASTS"] = "1"
    replay("campaign", scripts, prepare_client_launch(), out)
    check(out / "campaign", args.short)

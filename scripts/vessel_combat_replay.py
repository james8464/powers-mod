"""Verify possession on two real loopback clients. Run via python scripts/vessel_combat_replay.py."""
import json
import re
from pathlib import Path
from tempfile import mkdtemp

import gameplay_replay as replay


def scenario(home):
    target = "@e[type=minecraft:iron_golem,tag=target,limit=1]"
    caster = [
        (55, "CLOSE", "screen"),
        (180, "COMMAND", "powers testing on"),
        (188, "COMMAND", "execute as Host run powers testing on"),
        (196, "COMMAND", "gamemode survival @a"),
        (206, "COMMAND", "powers assign Caster vessel_possession 1"),
        (214, "COMMAND", "powers assign Host double_health 0"),
        (222, "COMMAND", "powers assign Host lightning_strike 1"),
        (230, "COMMAND", "powers assign Host fireball 2"),
        (238, "COMMAND", "execute as Host run powers testing off"),
        (246, "COMMAND", "execute as Host run powers consent possession allow"),
        (250, "COMMAND", "item replace entity Caster weapon.mainhand with minecraft:snowball"),
        (254, "COMMAND", "item replace entity Host hotbar.0 with minecraft:stick"),
        (262, "COMMAND", "item replace entity Host hotbar.1 with minecraft:diamond_sword"),
        (270, "COMMAND", "item replace entity Host hotbar.2 with minecraft:bow"),
        (278, "COMMAND", "give Host minecraft:arrow 10"),
        (286, "COMMAND", "tp Host 0.5 101 5.5 0 0"),
        (296, "COMMAND", "tp Caster 0.5 101 0.5 0 0"),
        (306, "COMMAND", 'summon minecraft:iron_golem 0.5 101 8.0 {NoAI:1b,Silent:1b,Tags:["target"]}'),
        (316, "COMMAND", f"data get entity {target} Health"),
        (324, "COMMAND", "attribute Host minecraft:max_health get"),
        (334, "ACTIVATE", "1"),
        (352, "COMMAND", "execute if entity @s[gamemode=spectator] run say ENTERED_HOST"),
        (360, "KEY", "hotbar2 on"),
        (363, "KEY", "hotbar2 off"),
        (372, "COMMAND", "execute if items entity Host weapon.mainhand minecraft:diamond_sword run say HOST_SWORD"),
        (378, "CLEAN", "ui"),
        (382, "SCREENSHOT", "sword"),
        (385, "KEY", "attack on"),
        (388, "KEY", "attack off"),
        (391, "SCREENSHOT", "hit"),
        (399, "COMMAND", f"data get entity {target} Health"),
        (406, "KEY", "slot1 on"),
        (410, "KEY", "slot1 off"),
        (417, "COMMAND", "attribute Host minecraft:max_health get"),
        (422, "KEY", "hotbar3 on"),
        (425, "KEY", "hotbar3 off"),
        (432, "KEY", "use on"),
        (452, "CLEAN", "ui"),
        (456, "SCREENSHOT", "drawing"),
        (460, "KEY", "use off"),
        (471, "COMMAND", f"data get entity {target} Health"),
        (474, "COMMAND", "attribute Host minecraft:max_health get"),
        (477, "KEY", "sneak on"),
        (480, "COMMAND", "execute if entity @s[gamemode=spectator] run say SNEAK_HELD"),
        (484, "KEY", "use on"),
        (487, "KEY", "use off"),
        (490, "KEY", "sneak off"),
        (496, "COMMAND", "execute if entity @s[gamemode=survival] run say CASTER_RETURNED"),
        (501, "COMMAND", "execute if items entity Host weapon.mainhand minecraft:stick run say HOST_RESTORED"),
        (505, "COMMAND", "execute if items entity Caster weapon.mainhand minecraft:snowball run say EXIT_NO_USE"),
        (507, "COMMAND", "attribute Host minecraft:max_health get"),
        (516, "CLEAN", "ui"),
        (521, "SCREENSHOT", "returned"),
        (531, "COMMAND", "gamerule natural_health_regeneration false"),
        (536, "COMMAND", "tag Host add darkness"),
        (546, "COMMAND", "tp Caster 0.5 101 0.5 0 0"),
        (553, "COMMAND", "data get entity Caster Health"),
        (564, "ACTIVATE", "1"),
        (586, "COMMAND", "execute if entity @s[gamemode=spectator] run say ENTERED_DARK_HOST"),
        (608, "COMMAND", "data get entity Caster Health"),
        (617, "CLEAN", "ui"),
        (623, "SCREENSHOT", "strain"),
        (645, "COMMAND", "data get entity Caster Health"),
        (734, "COMMAND", "execute if entity @s[gamemode=survival] run say HOST_BROKE_LINK"),
        (741, "COMMAND", "say VESSEL_COMPLETE"),
    ]
    host = [(55, "CLOSE", "screen"), (384, "SCREENSHOT", "host"),
            (444, "ACTIVATE", "0"), (448, "SCREENSHOT", "host-bow"),
            (526, "SCREENSHOT", "restored"), (686, "COMMAND", "powers return"),
            (712, "SCREENSHOT", "escaped")]
    scripts = {}
    for role, rows in (("Caster", caster), ("Host", host)):
        path = home / (role + ".tsv")
        path.write_text("".join(f"{tick}\t{action}\t{arg}\n" for tick, action, arg in rows))
        scripts[role] = path
    return scripts


def verify(home):
    """Check authoritative command results. A logged keypress alone cannot prove a hit."""
    caster = (home / "Caster.log").read_text(errors="replace")
    host = (home / "Host.log").read_text(errors="replace")
    chat = [line.split("[CHAT] ", 1)[1] for line in caster.splitlines() if "[CHAT] " in line]
    markers = ("ENTERED_HOST", "HOST_SWORD", "SNEAK_HELD", "CASTER_RETURNED", "HOST_RESTORED", "EXIT_NO_USE",
               "ENTERED_DARK_HOST", "HOST_BROKE_LINK")
    missing = [marker for marker in markers if not any(line.endswith("] " + marker) for line in chat)]
    if "[CHAT] You broke the link and regained control." not in host:
        missing.append("Host /powers return")
    golem, body, health = [], [], []
    for line in chat:
        reading = re.search(r"(Iron Golem|Caster) has the following entity data: ([0-9.]+)f$", line)
        if reading:
            (golem if reading[1] == "Iron Golem" else body).append(float(reading[2]))
        if line.startswith("The value of attribute Max Health") and "Host is " in line:
            health.append(float(line.rsplit(" is ", 1)[1]))
    if len(golem) != 3 or not (golem[0] == 100 and golem[1] == 93 and 0 < golem[2] < golem[1]):
        missing.append("diamond sword and charged bow hits")
    if health != [20, 40, 40, 20]:
        missing.append("borrowed power, rejected host override and cleanup")
    if len(body) != 3 or not (body[0] > body[1] > body[2] > 0):
        missing.append("progressive body damage during dark possession")
    outcome = {"golem_health": golem, "host_max_health": health, "caster_health": body, "failed": missing}
    (home / "outcome.json").write_text(json.dumps(outcome, indent=2) + "\n")
    print(outcome)
    if missing:
        raise RuntimeError(f"Possession verification failed in {home}")


if __name__ == "__main__":
    inputs = replay.prepare_client_launch()
    output = replay.ROOT / "build"
    root = Path(mkdtemp(prefix="vessel-", dir=output))
    print(root, flush=True)
    replay.replay("possession", scenario(root), inputs, root)
    verify(root / "possession")

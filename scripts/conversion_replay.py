"""Two local Survival clients prove both conversion thresholds and Shadow's counter."""
from pathlib import Path
from tempfile import mkdtemp

import gameplay_replay as replay


def scenario(home):
    caster = [(55, "CLOSE", "screen")]
    host = [(55, "CLOSE", "screen")]

    def command(tick, command):
        caster.append((tick, "COMMAND", command))

    def check(tick, tag, label):
        command(tick, f"execute if entity @a[name=Host,tag={tag}] run say {label}")

    command(175, "difficulty peaceful")
    command(184, "gamemode survival @a")
    command(197, "tag Caster add darkness")
    command(207, "advancement grant Caster only powers:darkness/level_08")
    command(218, "item replace entity Caster weapon.mainhand with powers:lycanbane")
    command(239, "tp Host 0.5 101 6.5 180 0")
    command(247, "tp Caster 0.5 101 0.5 0 0")
    caster.append((311, "ARTIFACT", "darkness unique/darkness_infusion -1"))
    # Committing a wheel binding casts once. Holding use contributes just one more.
    caster.extend([(340, "KEY", "use on"), (372, "KEY", "use off")])
    caster.extend((384 + 10 * n, "USE", "main") for n in range(27))
    caster.append((636, "SCREENSHOT", "dark-bolt"))
    check(661, "!darkness", "STILL_LIGHT_AT_29")
    caster.extend([(667, "SCREENSHOT", "infusing"), (675, "USE", "main")])
    check(686, "darkness", "INFECTED_AT_30")
    command(696, "data get entity Host Health")
    command(715, "item replace entity Caster weapon.mainhand with air")
    command(720, "tag Caster remove darkness")
    command(729, "advancement grant Caster only powers:skill/level_08")
    command(735, "advancement grant Host only powers:darkness/level_08")
    command(746, "item replace entity Host weapon.mainhand with powers:lycanbane")
    command(752, "item replace entity Caster weapon.mainhand with powers:heavenly_partisan")
    caster.extend([(823, "ARTIFACT", "light dominion/purification -1"), (864, "USE", "main"),
                   (875, "SCREENSHOT", "repelled")])
    command(892, "item replace entity Host weapon.mainhand with air")
    caster.extend((906 + 10 * n, "USE", "main") for n in range(29))
    caster.append((1158, "SCREENSHOT", "light-bolt"))
    check(1192, "darkness", "STILL_DARK_AT_29")
    caster.extend([(1196, "SCREENSHOT", "purifying"), (1203, "USE", "main")])
    check(1217, "!darkness", "PURIFIED_AT_30")
    command(1227, "data get entity Host Health")
    caster.append((1243, "SCREENSHOT", "clear"))
    host.extend([(630, "SCREENSHOT", "infection"), (847, "SCREENSHOT", "changed"),
                 (1062, "SCREENSHOT", "defense"), (1260, "SCREENSHOT", "without-sword"),
                 (1490, "SCREENSHOT", "purified")])
    scripts = {}
    for role, rows in (("Caster", caster), ("Host", host)):
        path = home / f"{role}.tsv"
        path.write_text("".join(f"{tick}\t{action}\t{arg}\n" for tick, action, arg in sorted(rows)))
        scripts[role] = path
    return scripts


def verify(home):
    chat = [line.split("[CHAT] ", 1)[1] for line in (home / "Caster.log").read_text().splitlines()
            if "[CHAT] " in line]
    for marker in ("STILL_LIGHT_AT_29", "INFECTED_AT_30", "STILL_DARK_AT_29", "PURIFIED_AT_30"):
        if sum(line.endswith(marker) for line in chat) != 1:
            raise RuntimeError(f"Missing conversion checkpoint {marker}")
    if sum("Host has the following entity data: 20.0f" in line for line in chat) != 2:
        raise RuntimeError("Conversion affected the target’s health")
    defender = (home / "Host.log").read_text()
    for reply in ("The blade is ours.", "enough Darkness without the Shadow Sword"):
        if defender.count(reply) != 1 or any(reply in line for line in chat):
            raise RuntimeError(f"Expected one private warning containing {reply}")
    print("Both thresholds, target health and private Shadow responses verified")


if __name__ == "__main__":
    inputs = replay.prepare_client_launch()
    root = Path(mkdtemp(prefix="conversion-", dir=replay.ROOT / "build"))
    print(root, flush=True)
    replay.replay("allegiance", scenario(root), inputs, root)
    verify(root / "allegiance")

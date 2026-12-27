"""Replay archived inputs against real loopback clients. Completion is distinct from outcome review."""
import argparse
from contextlib import ExitStack
import json
import math
import queue
import subprocess
import threading
import time

from four_client_campaign import executed
from quest_telemetry_campaign import drain, wait_for
from restart_soak import (ROOT, client_command, enqueue_output, prepare_client_launch,
                          send, stop_process_group)

ARCHIVE = ROOT / "docs/verification/evidence"


def valid_double_health(readings):
    if len(readings) < 3:
        return False
    try:
        before, boosted, restored = map(float, readings[-3:])
    except ValueError:
        return False
    return (math.isfinite(before) and before > 0 and math.isclose(boosted, before * 6)
            and math.isclose(restored, before))


def scenarios():
    result = {}
    for path in sorted(ARCHIVE.glob("2026-08-14-qa-005-*/**/*.tsv")):
        if "four-client" in path.parts:  # Covered by the synchronized four-role campaign.
            continue
        if "dimensional-anchor" in path.parts:
            result.setdefault("anchor", {})["Anchor" + path.stem.title()] = path
            continue
        name = path.parent.name if path.stem == "scenario" else path.stem
        if name in result:
            raise ValueError(f"duplicate scenario {name}")
        username = next((role for role in ("SmokeTest", "SpellCaster", "SpellTargeter")
                         if role in path.read_text()), "Tester")
        result[name] = {username: path}
    return result


def instructions(path):
    return [line.strip() for line in path.read_text().splitlines()
            if line.strip() and not line.lstrip().startswith("#")]


def actor_mobility(command, actors):
    # Deserializing a POWERS actor reapplies its profile after vanilla NoAI.
    target, space, changes = command.partition(" {")
    if (not space or not target.startswith("data merge entity @e[")
            or "PowersTestMobile:" in changes):
        return command
    filters = target.removeprefix("data merge entity @e[").removesuffix("]").split(",")
    if "type=powers:power_test_actor" not in filters and not any(
            f"name={name}" in filters for name in actors):
        return command
    for disabled, mobile in (("1b", "0b"), ("0b", "1b")):
        if changes.startswith("NoAI:" + disabled):
            return target + space + "PowersTestMobile:" + mobile + "," + changes
    return command


def partisan_fixture(step):
    # Leave the combat crater and remove the beam target before dropping resistance.
    # A vanilla player cannot be healed via the old /data merge command.
    if step.startswith("1380\tCOMMAND\tdata merge entity @s "):
        return ["1350\tCOMMAND\tkill @e[name=LightTarget]",
                "1360\tCOMMAND\ttp @s 1620.5 101 1617.5 0 28",
                "1370\tCOMMAND\teffect give @s minecraft:instant_health 1 5 true",
                "1380\tCOMMAND\tgamerule random_tick_speed 0"]
    if step.startswith("1580\tCOMMAND\ttp @s "):
        return [step, "1590\tCOMMAND\texecute if block 1620 101 1620 minecraft:wheat[age=0] "
                "run say PARTISAN_PLANTED"]
    if step.endswith("run say PARTISAN_PLANT_GREW"):
        # Air, broken crops and unloaded positions are never successful growth.
        return [step.replace("execute unless block", "execute if block 1620 101 1620 minecraft:wheat unless block")]
    return [step]


def partisan_errors(text):
    errors = []
    before, _, after = text.partition("executed ARTIFACT [light innate/plant_healing_acceleration -1]")
    for segment, marker in ((before, "PARTISAN_PLANTED"), (after, "PARTISAN_PLANT_GREW")):
        if not any("[CHAT]" in row and row.endswith("] " + marker) for row in segment.splitlines()):
            errors.append("missing " + marker)
    if any("[CHAT]" in row and "was consumed by ancient power" in row for row in text.splitlines()):
        errors.append("unexpected combat death")
    return errors


def targeted_fixture(step):
    if step.startswith("140\tCOMMAND\tfill "):
        return [step, "145\tCOMMAND\tgamerule random_tick_speed 0"]
    if step.startswith("350\tCOMMAND\tsummon "):
        # NoAI freezes travel even when a real impulse is applied. Disable walking only.
        return [step.replace("NoAI:1b", "NoAI:0b"),
                "351\tCOMMAND\tattribute @e[type=minecraft:husk,limit=1] minecraft:movement_speed base set 0",
                "352\tCOMMAND\tattribute @e[type=minecraft:husk,limit=1] minecraft:max_health base set 600",
                "355\tCOMMAND\tdata merge entity @e[type=minecraft:husk,limit=1] {Health:600f}"]
    if step.startswith("420\tCOMMAND\tdata get entity"):
        return [step, "425\tCOMMAND\texecute positioned 950.5 101 954.5 if entity "
                "@e[type=minecraft:husk,distance=1..64] run say THUNDERCLAP_MOVED"]
    if step.startswith("790\tCOMMAND\tdata get block"):
        return ["790\tCOMMAND\texecute if block 950 101 954 minecraft:wheat unless block "
                "950 101 954 minecraft:wheat[age=0] run say PARTISAN_PLANT_GREW"]
    if step.startswith("800\tCOMMAND\texecute unless block"):
        return []
    if step.startswith("750\tLOOK"):
        return [step, "760\tCOMMAND\texecute if block 950 101 954 minecraft:wheat[age=0] run say PARTISAN_PLANTED"]
    return [step]


def projection_returns(steps):
    """A spectator must release possession or projection before using the wheel again."""
    returns = {"2590\tARTIFACT\tdarkness innate/vessel_possession -1",
               "2740\tARTIFACT\tdarkness innate/astral_projection -1"}
    return [s.split("\t", 1)[0] + "\tUSE\tmain" if s in returns else s for s in steps]


def heavenfall_fixture(steps):
    """Keep the original cast and respawn check, then look into the crater after the flash."""
    cast = next(int(s.split("\t", 1)[0]) for s in steps if s.endswith("\tUSE\tmain"))
    impact = cast + 200 + 1200  # channel and countdown, before live_menus adds the grimoire delay
    timing = {"impact-whiteout": impact + 35, "whiteout-side": impact + 35,
              "aftermath": impact + 740, "aftermath-side": impact + 740}
    # The rank-ten crater consumes the original lookout and world spawn. Stay in Survival.
    result = ["113\tCOMMAND\tfill 118 112 -2 122 112 2 minecraft:bedrock",
              "116\tCOMMAND\tspawnpoint @s 120 113 0",
              "1740\tCOMMAND\texecute positioned 120.5 113 0.5 if entity @s[distance=..5] run say VERIFIED_LOOKOUT",
              f"{impact + 680}\tLOOK\t90 25"]
    for step in steps:
        _, action, arg = step.split("\t", 2)
        if action == "SCREENSHOT" and arg in timing:
            step = f"{timing[arg]}\t{action}\t{arg}"
        result.append(step)
    return sorted(result, key=lambda s: int(s.split("\t", 1)[0]))


def live_menus(script, home, role):
    """Fetch menu snapshots before using entries from the archived client recordings."""
    steps = instructions(script)
    if home.name in {"visual-scenario", "functional-scenario"}:
        steps = heavenfall_fixture(steps)
    if home.name == "dark-routed-innates":
        steps = projection_returns(steps)
    if home.name == "light-partisan":
        steps = [line for step in steps for line in partisan_fixture(step)]
    if home.name == "targeted-routed-innates":
        steps = [line for step in steps for line in targeted_fixture(step)]
    actors = set()
    swapped_blade = False
    orange = choosing_plan = False
    output, shift, has_revision = [], 0, False
    if not any("\tCLOSE\t" in s.upper() for s in steps) and int(steps[0].split("\t")[0]) > 80:
        output.append("80\tCLOSE\tscreen")
    for index, step in enumerate(steps):
        raw, action, arg = step.split("\t", 2)
        # Keep a level runway for possession and crop targeting after the rank-ten clap.
        if (home.name in {"dark-routed-innates", "targeted-routed-innates", "3491749-innates", "86a45d1-retry"}
                and action == "COMMAND" and arg.startswith("fill ") and arg.endswith(" minecraft:stone")):
            arg = arg.replace("minecraft:stone", "minecraft:bedrock")
        # Keep the archived knockback checks. Thunderclap replaces Gravity's Repel mode.
        if action == "ARTIFACT" and arg == "darkness innate/gravity_displacement 2":
            arg = "darkness innate/thunderclap -1"
        if action == "COMMAND" and arg == "powers assign @s gravity_displacement 0":
            arg = "powers assign @s thunderclap 0"
        if action == "SELECT" and index and steps[index - 1].endswith("powers assign @s gravity_displacement 0"):
            continue
        if action == "SCREENSHOT":
            arg = arg.replace("gravity-repel", "thunderclap-repel").replace("gravity-isolated", "thunderclap-isolated")
            arg = {"dark-artifact-starfall": "partisan-starfall",
                   "dark-artifact-plant-isolated": "partisan-plant-isolated",
                   "artifact-light-realm-via-sword": "artifact-light-realm-via-partisan"}.get(arg, arg)
        tick = int(raw) + shift
        action = action.upper()
        if action == "COMMAND":
            if arg.startswith("item replace entity @s weapon.mainhand with "):
                orange = arg.endswith(" with powers:orange_crystal")
                choosing_plan = False
            if arg.startswith("powers testing actor spawn "):
                actors.add(arg.split()[4])
            arg = actor_mobility(arg, actors)
        # Both Orange recordings sneak-use once to enter Creation. Pick Amber Atelier
        # on that open wheel before the next cast, without the Rainbow menu opener below.
        if orange and action == "KEY" and arg == "sneak off":
            choosing_plan = True
        if choosing_plan and action == "USE":
            output.append(f"{tick-10}\tCRYSTAL\t1")
            choosing_plan = False
        # Old recordings routed three Light actions through a Shadow Sword.
        # Equip the real Partisan before opening those menus, then restore the blade on the next dark action.
        if action == "ARTIFACT" and arg.startswith("darkness "):
            radiant = arg.split()[1] in {"innate/starfall", "innate/plant_healing_acceleration", "crystal/light_crystal"}
            if radiant != swapped_blade:
                weapon = "heavenly_partisan" if radiant else "lycanbane"
                output.append(f"{tick}\tCOMMAND\titem replace entity @s weapon.mainhand with powers:{weapon}")
                tick += 16
                shift += 16
                swapped_blade = radiant
            if radiant:
                arg = "light " + arg.removeprefix("darkness ")
        if action == "ARTIFACT" and not has_revision:
            # Allow the initial dimension, equipment and rank updates to reach slow clients.
            shift += 50
            tick += 50
        if action in ("GRIMOIRE", "CRYSTAL") or (action == "ARTIFACT" and not has_revision):
            output += [f"{tick}\tKEY\tsneak on", f"{tick+8}\tUSE\tmain",
                       f"{tick+20}\tCLEAN\tui", f"{tick+22}\tSCREENSHOT\tmenu-{tick}"]
            if action == "ARTIFACT":
                output.append(f"{tick+24}\tCLOSE\tscreen")
            output.append(f"{tick+26}\tKEY\tsneak off")
            tick += 36
            shift += 36
            has_revision = True
        if action == "ARTIFACT":
            output.append(f"{tick}\tBIND\t{arg}")
            # Binding refreshes an open menu only. Reopen via the actual held item.
            output += [f"{tick+4}\tKEY\tsneak on", f"{tick+14}\tUSE\tmain"]
            output.append(f"{tick+42}\tCLEAN\tui")
            output.append(f"{tick+44}\tSCREENSHOT\tbinding-{tick}")
            shift += 50
            tick += 50
        # The item gallery records only the held model. Keep diagnostics in the logs.
        if action == "SCREENSHOT" and home.name == "items":
            output.append(f"{tick}\tCLEAN\tui")
        output.append(f"{tick}\t{action}\t{arg}")
        if action == "ARTIFACT":
            output.append(f"{tick+1}\tKEY\tsneak off")
        # These recordings predate sustained beams. Release the equipped action after
        # capturing its frame, before a later target or crop can enter the line of fire.
        if action == "SCREENSHOT" and arg in ("dark-artifact-energy-beam", "partisan-energy-beam"):
            output.append(f"{tick+4}\tUSE\tmain")
    path = home / f"{role}.tsv"
    path.write_text("\n".join(output) + "\n")
    return path


def replay(name, scripts, inputs, output):
    home = output / name
    runtime = home / "server"
    runtime.mkdir(parents=True)
    heavenfall = name in ("functional-scenario", "visual-scenario")
    height = 153 if heavenfall else (
        137 if name in ("scenario-body-travel", "scenario-ruin-cancel") else
        211 if name in ("cartographer-scenario", "soul-scenario") else 164)
    (runtime / "server.properties").write_text(
        "server-ip=127.0.0.1\nserver-port=25565\nonline-mode=false\nwhite-list=false\n"
        "enforce-secure-profile=false\nlevel-type=minecraft:flat\ngenerate-structures=false\n"
        'generator-settings={"biome":"minecraft:plains","layers":[{"block":"minecraft:bedrock",'
        '"height":1},{"block":"minecraft:stone","height":' + str(height) + '}]}\n'
        f"view-distance={10 if heavenfall else 5}\nsimulation-distance=5\nmax-players=2\n")
    lines, source = [], queue.Queue()
    with ExitStack() as stack:
        log = stack.enter_context((home / "server.log").open("w"))
        server = subprocess.Popen(
            ["./gradlew", "runServer", "--console=plain", f"-PpowersRunDir={runtime}"],
            cwd=ROOT, stdin=subprocess.PIPE, stdout=subprocess.PIPE, stderr=subprocess.STDOUT,
            text=True, bufsize=1, start_new_session=True)
        stack.callback(stop_process_group, server)
        reader = threading.Thread(target=enqueue_output, args=(server.stdout, source), daemon=True)
        reader.start()

        def wait(predicate, reason, timeout=180):
            wait_for(predicate, server, source, lines, log, timeout, reason)

        wait(lambda rows: any("Done (" in row for row in rows), "startup")
        for cmd in ("gamerule keep_inventory true", "gamerule immediate_respawn true",
                    "gamerule max_block_modifications 250000", "difficulty normal", "time set noon", "gamerule spawn_mobs false"):
            send(server, cmd)
        # The archived sessions used prepared arenas. Generate distant platforms before arrival.
        arenas = {
            "dark-creation-uniques": "2190 2190 2310 2310",
            "dark-routed-innates": "776 776 824 824",
            "realm-return": "3793 3793 3807 3807",
            "blight-ground": "2390 2390 2410 2410",
            "scenario-ruin-cancel": "300 300 300 305",
            "light-partisan-combat": "2990 2990 3010 3350",
            "visual-scenario": "-16 -16 124 16",
            "functional-scenario": "-16 -16 124 16",
            "practical-spells": "-16 -16 80 16",
            "targeted-routed-innates": "934 934 966 966",
        }
        if name in arenas:
            send(server, "forceload add " + arenas[name])
        clients, steps = {}, {}
        for role, script in scripts.items():
            folder = home / role
            folder.mkdir()
            (folder / "options.txt").write_text(
                f"pauseOnLostFocus:false\nmaxFps:30\nrenderDistance:{10 if heavenfall else 4}\ntutorialStep:none\nguiScale:2\n")
            if name in {"3491749-innates", "86a45d1-retry"}:
                # The allegiance-exclusive power is reconciled into the last slot.
                live = script.read_text().replace("assign @s starfall 0", "assign @s starfall 2")
                if name == "3491749-innates":
                    # Flight grants vanilla double-jump. Check the actual flying flag instead
                    # of matching the obsolete custom velocity and Slow Falling effect.
                    live = live.replace("350\tKEY\tjump on", "350\tKEY\tjump on\n353\tKEY\tjump off\n355\tKEY\tjump on")
                    live = live.replace("400\tSCREENSHOT", "390\tCOMMAND\texecute if entity @s[nbt={abilities:{flying:1b}}] run say FLIGHT_ACTIVE\n400\tSCREENSHOT")
                    live = live.replace("490\tCOMMAND", "485\tCOMMAND\texecute if entity @s[nbt={abilities:{flying:0b,mayfly:0b}}] run say FLIGHT_RELEASED\n490\tCOMMAND")
                    live = live.replace("\n580\tACTIVATE\t0", "\n580\tACTIVATE\t2")
                    live = live.replace("assign @s energy_drain 0", "assign @s energy_drain 2")
                    live = live.replace("\n2260\tACTIVATE\t0", "\n2260\tACTIVATE\t2")
                    live = live.replace("2870\tACTIVATE", "2860\tCOMMAND\tpowers assign @s double_health 1\n2870\tACTIVATE")
                    live = live.replace("2980\tACTIVATE", "2970\tCOMMAND\tpowers assign @s time_freeze 2\n2980\tACTIVATE")
                else:
                    live = live.replace("\n330\tACTIVATE\t0", "\n330\tACTIVATE\t2")
                    live = live.replace("1140\tACTIVATE", "1130\tCOMMAND\tpowers assign @s energy_drain 2\n1140\tACTIVATE")
                    live = live.replace("1700\tACTIVATE", "1695\tCOMMAND\tpowers assign @s double_health 1\n1700\tACTIVATE")
                # Testing mode grants rank 10. Measure this player's base with any
                # passive heart modifiers in place before testing the 6x toggle.
                before = 2865 if name == "3491749-innates" else 1697
                toggle = 2870 if name == "3491749-innates" else 1700
                live = live.replace(f"{toggle}\tACTIVATE", f"{before}\tCOMMAND\tattribute @s minecraft:max_health get\n{toggle}\tACTIVATE")
                script = home / "live.tsv"
                script.write_text(live)
            if name == "dark-routed-innates":
                live = script.read_text()
                script = home / "live.tsv"
                script.write_text(live.replace("2780\tCOMMAND\tpowers diagnose",
                                              "2780\tCOMMAND\tpowers diagnose\n2785\tSCREENSHOT\tastral-return"))
            if name == "dark-crystals-uniques":
                # Keep the original evidence intact. Aim straight down at the chamber origin.
                source_text = script.read_text().replace("1425.5 0 34", "1425.5 0 90")
                source_text = source_text.replace("1425 101 1428 #powers:crucible_frame",
                                                  "1425 103 1425 minecraft:glowstone")
                script = home / "live.tsv"
                script.write_text(source_text.replace("powers:darkness_block", "powers:darkness"))
            script = live_menus(script, home, role)
            command = client_command(*inputs, folder, script, role=role, username=role)
            command[-3:] = ["854", "--height", "480"]
            out = stack.enter_context((home / f"{role}.log").open("wb"))
            clients[role] = subprocess.Popen(command, cwd=ROOT, stdout=out, stderr=subprocess.STDOUT,
                                             start_new_session=True)
            stack.callback(stop_process_group, clients[role])
            steps[role] = instructions(script)

        # An offline lookup before login can resolve a different profile.
        # Grant only the connected loopback tester in this disposable server.
        for role in scripts:
            wait(lambda rows: any(f"{role} joined the game" in row for row in rows), role)
            if name in {"3491749-innates", "86a45d1-retry", "956ad4f-final-toggle", "956ad4f-time-shift"}:
                # Any two other slots can block at most two of these three distinct choices.
                # This clears random initial values without editing player data.
                for slot in range(3):
                    for candidate in ("flight", "fireball", "size_shift"):
                        send(server, f"powers assign {role} {candidate} {slot}")
                for slot, power in enumerate(("forcefield", "double_health", "energy_beam")):
                    send(server, f"powers assign {role} {power} {slot}")
            send(server, "op " + role)
            wait(lambda rows: any(f"Made {role} a server operator" in row for row in rows),
                 "operator setup", 20)

        def complete(rows):
            for role, client in clients.items():
                text = (home / f"{role}.log").read_text(errors="replace")
                if client.poll() is not None or "rejected acceptance script" in text:
                    raise RuntimeError(f"Client failure in {name}/{role}")
                if not executed(role, steps[role][-1], text):
                    return False
                count = sum(s.split("\t")[1].upper() == "SCREENSHOT" for s in steps[role])
                if len(list((home / role / "screenshots").glob("*.png"))) < count + 1:
                    return False
            return True

        duration = max(int(seq[-1].split("\t")[0]) for seq in steps.values())
        wait(complete, name, 180 + duration / 10)
        time.sleep(2)
        send(server, "powers diagnose")
        for client in clients.values():
            stop_process_group(client)
        send(server, "stop")
        code = server.wait(timeout=100)
        reader.join(timeout=5)
        drain(source, lines, log)
        if code or any("/ERROR]" in line for line in lines):
            raise RuntimeError(f"Inspect {name}/server.log")
        receipt = {}
        for role, seq in steps.items():
            text = (home / f"{role}.log").read_text(errors="replace")
            missing = [step for step in seq if not executed(role, step, text)]
            rejected = [line.split("[CHAT] ", 1)[-1] for line in text.splitlines()
                        if "[CHAT]" in line and "<--[HERE]" in line]
            rejected.extend(line.split("[CHAT] ", 1)[-1] for line in text.splitlines()
                            if "[CHAT]" in line and any(problem in line for problem in (
                                "Too many blocks in the specified area", "That position is not loaded",
                                "fell from a high place", "suffocated in a wall")))
            if name in {"3491749-innates", "86a45d1-retry", "956ad4f-final-toggle", "956ad4f-time-shift"}:
                if "already assigned to another slot" in text or "other allegiance" in text:
                    rejected.append("incorrect innate loadout")
            if name in {"3491749-innates", "86a45d1-retry"}:
                readings = [row.rsplit(" is ", 1)[-1] for row in text.splitlines()
                            if "[CHAT] The value of attribute Max Health" in row]
                if not valid_double_health(readings):
                    rejected.append(f"Double Health toggle readings {readings}")
            if name in {"visual-scenario", "functional-scenario"} and not any(
                    "[CHAT]" in line and line.endswith("] VERIFIED_LOOKOUT") for line in text.splitlines()):
                rejected.append("observer did not return to the lookout")
            if name == "dark-routed-innates":
                start, _, segment = text.partition("executed SCREENSHOT [dark-artifact-astral]")
                entered = start.rpartition("executed ARTIFACT [darkness innate/astral_projection -1]")[2]
                returned = segment.partition("executed SCREENSHOT [astral-return]")[0]
                if ("entity data: 3" not in entered or "proxies=1;" not in entered
                        or "entity data: 0" not in returned or "proxies=0;" not in returned):
                    rejected.append("Astral right-click did not return to Survival and release the body")
            if name in {"light-partisan", "targeted-routed-innates"}:
                rejected.extend(partisan_errors(text))
            if name == "targeted-routed-innates":
                if not any("[CHAT]" in row and row.endswith("] THUNDERCLAP_MOVED") for row in text.splitlines()):
                    rejected.append("Thunderclap failed to move the target")
                entry = text.partition("executed ARTIFACT [darkness innate/vessel_possession -1]")[2]
                entered, _, returned = entry.partition("executed USE [main]")
                if "entity data: 3" not in entered or "entity data: 0" not in returned:
                    rejected.append("Sword possession failed to enter and return to Survival")
            if name == "scenario-ruin-cancel":
                start = text.find("celestialEvents=1")
                if start < 0 or "celestialEvents=0" not in text[start:]:
                    rejected.append("missing Ruin start or cancellation")
            if rejected:
                raise RuntimeError(f"{name}/{role} rejected commands: {rejected[:5]}")
            if missing or "could not submit locator input" in text:
                raise RuntimeError(f"{name}/{role} missing or refused steps {missing[:3]}")
            receipt[role] = dict(script=str(scripts[role].relative_to(ROOT)), steps=len(seq),
                                 captures=len(list((home / role / "screenshots").glob("*.png"))))
        (home / "receipt.json").write_text(json.dumps(receipt, indent=2) + "\n")
        print(name, receipt, flush=True)


if __name__ == "__main__":
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--lane", type=int, default=0)
    parser.add_argument("--lanes", type=int, default=1)
    parser.add_argument("--case", choices=list(scenarios()))
    options = parser.parse_args()
    cases = scenarios()
    if not 0 <= options.lane < options.lanes <= len(cases):
        parser.error("invalid lane")
    selected = [options.case] if options.case else list(cases)[options.lane::options.lanes]
    inputs = prepare_client_launch()
    failures = []
    for case in selected:
        try:
            replay(case, cases[case], inputs, ROOT / "build/gameplay-replay")
        except Exception as error:
            print(case, error, flush=True)
            failures.append(case)
    if failures:
        raise SystemExit(f"Failed scenarios: {failures}")

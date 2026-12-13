"""Replay archived inputs against real loopback clients. Completion is distinct from outcome review."""
import argparse
from contextlib import ExitStack
import json
import queue
import subprocess
import threading
import time

from four_client_campaign import executed
from quest_telemetry_campaign import drain, wait_for
from restart_soak import (ROOT, client_command, enqueue_output, prepare_client_launch,
                          send, stop_process_group)

ARCHIVE = ROOT / "docs/verification/evidence"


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


def replay(name, scripts, inputs, output):
    home = output / name
    runtime = home / "server"
    runtime.mkdir(parents=True)
    height = 153 if name in ("functional-scenario", "visual-scenario") else (
        137 if name in ("scenario-body-travel", "scenario-ruin-cancel") else
        211 if name in ("cartographer-scenario", "soul-scenario") else 164)
    (runtime / "server.properties").write_text(
        "server-ip=127.0.0.1\nserver-port=25565\nonline-mode=false\nwhite-list=false\n"
        "enforce-secure-profile=false\nlevel-type=minecraft:flat\n"
        'generator-settings={"biome":"minecraft:plains","layers":[{"block":"minecraft:bedrock",'
        '"height":1},{"block":"minecraft:stone","height":' + str(height) + '}]}\n'
        "view-distance=5\nsimulation-distance=5\nmax-players=2\n")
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
            "blight-ground": "2390 2390 2410 2410",
            "scenario-ruin-cancel": "300 300 300 305",
            "light-partisan-combat": "2990 2990 3010 3350",
            "visual-scenario": "-16 -16 124 16",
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
                "pauseOnLostFocus:false\nmaxFps:30\nrenderDistance:4\ntutorialStep:none\nguiScale:2\n")
            if name == "dark-crystals-uniques":
                # Keep the original evidence intact. Aim straight down at the chamber origin.
                source_text = script.read_text().replace("1425.5 0 34", "1425.5 0 90")
                source_text = source_text.replace("1425 101 1428 #powers:crucible_frame",
                                                  "1425 103 1425 minecraft:glowstone")
                script = home / "live.tsv"
                script.write_text(source_text.replace("powers:darkness_block", "powers:darkness"))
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

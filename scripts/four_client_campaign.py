#!/usr/bin/env python3
"""Replay the archived four-role scenario on an isolated loopback Fabric server."""
from __future__ import annotations

import json
from pathlib import Path
import queue
import re
import subprocess
import threading
import time
from contextlib import ExitStack

from quest_telemetry_campaign import drain, wait_for
from restart_soak import (ROOT, client_command, enqueue_output, prepare_client_launch,
                          send, stop_process_group)

ROLES = ("Caster", "Ally", "Enemy", "Observer")
# Rank 10 Energy Beam hits at ages 8, 18, 28 and 38 before the tick-1040
# capture. Allow six unopposed pulses (235.2 HP) plus fire and render skew.
DUEL_HP = 256
DUELISTS = ("Caster", "Enemy")
SCRIPTS = ROOT / "docs/verification/evidence/2026-08-14-qa-005-7455a02/four-client/scripts"
OUTPUT = ROOT / "build/four-client"


def connected_clients(rows, clients):
    for role, client in zip(ROLES, clients):
        code = client.poll()
        if code is not None:
            raise RuntimeError(f"{role} exited with status {code} during the campaign. Inspect {role}.log")
    return together(rows)


def prepare_slots(role):
    """Vacate the campaign powers even if a fresh save rolled them in the wrong slots."""
    # The other two slots can block at most two of these three distinct shared powers.
    return tuple(f"powers assign {role} {power} {slot}" for slot in range(3)
                 for power in ("speed_burst", "fireball", "size_shift"))


def arena_ready(rows, clients):
    return connected_clients(rows, clients) and all(
        f"QA client role={role} ready in arena" in (OUTPUT / f"{role}.log").read_text(errors="replace")
        for role in ROLES)


def duel_setup():
    return (*(f"attribute {role} minecraft:max_health base set {DUEL_HP}" for role in DUELISTS),
            *(f"effect give {role} instant_health 1 6 true" for role in DUELISTS))


def together(lines: list[str]) -> bool:
    online = set()
    for line in lines:
        for role in ROLES:
            if f"{role} joined the game" in line:
                online.add(role)
            if f"{role} left the game" in line:
                online.discard(role)
    return len(online) == len(ROLES)


def executed(role: str, step: str, text: str) -> bool:
    tick, operation, argument = step.split("\t")
    marker = f"QA client role={role} executed {operation.upper()} [{argument}] at connected tick {tick}"
    return re.search(re.escape(marker) + r"$", text, re.MULTILINE) is not None


def script(role: str) -> Path:
    return SCRIPTS / f"{role.lower()}.tsv"


def complete(role: str) -> bool:
    text = (OUTPUT / f"{role}.log").read_text(errors="replace")
    steps = script(role).read_text().splitlines()
    shots = sum("\tscreenshot\t" in step for step in steps)
    images = [p for p in (OUTPUT / role / "screenshots").glob("*.png") if p.stat().st_size]
    return (len(images) >= shots + 1 and "Shadow of Caster:" in text
            and all(executed(role, step, text) for step in steps))


def run() -> None:
    inputs = prepare_client_launch()
    runtime = OUTPUT / "server"
    runtime.mkdir(parents=True, exist_ok=False)
    (runtime / "server.properties").write_text(
        "server-ip=127.0.0.1\nserver-port=25565\nonline-mode=false\nwhite-list=false\nenforce-secure-profile=false\n"
        # Bring the surrounding terrain up to the arena floor so knockback past
        # its edge cannot drop a client 160 blocks before the final screenshot.
        'level-type=minecraft:flat\ngenerator-settings={"biome":"minecraft:plains",'
        '"layers":[{"block":"minecraft:bedrock","height":1},{"block":"minecraft:stone","height":163}]}\n'
        "view-distance=4\nsimulation-distance=4\nmax-players=4\n")
    lines: list[str] = []
    source: queue.Queue[str] = queue.Queue()
    with ExitStack() as stack:
        log = stack.enter_context((OUTPUT / "server.log").open("w"))
        server = subprocess.Popen(
            ["./gradlew", "runServer", "--no-daemon", "--console=plain", f"-PpowersRunDir={runtime}"],
            cwd=ROOT, stdin=subprocess.PIPE, stdout=subprocess.PIPE, stderr=subprocess.STDOUT,
            text=True, bufsize=1, start_new_session=True)
        stack.callback(stop_process_group, server)
        reader = threading.Thread(target=enqueue_output, args=(server.stdout, source), daemon=True)
        reader.start()

        def wait(predicate, reason, timeout=180):
            print(f"Waiting for {reason}", flush=True)
            wait_for(predicate, server, source, lines, log, timeout, reason)

        wait(lambda rows: any("Done (" in row for row in rows), "server readiness")
        for cmd in ("forceload add 984 984 1016 1016", "gamerule keep_inventory true",
                    "gamerule immediate_respawn true", "difficulty peaceful", "time set noon"):
            send(server, cmd)
        # Forceload schedules chunk creation. Wait for all nine columns before filling.
        checks = " ".join(f"if loaded {x} 99 {z}" for x in (984, 1000, 1016)
                          for z in (984, 1000, 1016))
        for _ in range(60):
            # A destructible floor drops combatants out of view during the beam exchange.
            send(server, f"execute {checks} run fill 984 99 984 1016 99 1016 minecraft:bedrock")
            time.sleep(1)
            drain(source, lines, log)
            if any("filled 1089" in row for row in lines):
                break
        else:
            raise TimeoutError("Arena chunks did not finish loading")
        clients = []
        start = runtime / "start-arena"
        for role in ROLES:
            home = OUTPUT / role
            home.mkdir()
            (home / "options.txt").write_text(
                "pauseOnLostFocus:false\nmaxFps:20\nrenderDistance:2\nsimulationDistance:5\ntutorialStep:none\nguiScale:2\n")
            command = client_command(*inputs, home, script(role), role=role, username=role)
            # Concurrent JVMs must not unpack native libraries into the same directory.
            scratch = home / "tmp"
            scratch.mkdir()
            command[1:1] = [f"-Djava.io.tmpdir={scratch.resolve()}", "-Dpowers.qa.arenaFloor=100",
                            f"-Dpowers.qa.arenaStart={start.resolve()}",
                            f"-Dpowers.qa.arenaHealth={DUEL_HP if role in DUELISTS else 20}"]
            output = stack.enter_context((OUTPUT / f"{role}.log").open("wb"))
            client = subprocess.Popen(command, cwd=ROOT, stdout=output, stderr=subprocess.STDOUT,
                                      start_new_session=True)
            stack.callback(stop_process_group, client)
            clients.append(client)
        wait(lambda rows: connected_clients(rows, clients), "four concurrent clients", 300)
        # The opposing beams can land before the other cast reaches the server.
        # Keep both actors alive for the capture without changing damage or knockback.
        for cmd in ("op Caster", "op Ally", "op Enemy", "gamemode spectator Observer",
                    "tp Caster 1000.5 100 1000.5 0 0", "tp Ally 1001.5 100 1000.5 0 0",
                    "tp Enemy 1000.5 100 1008.5 180 0", "tp Observer 1010.5 104 1004.5 90 18",
                    # The aim line is x=1000.5. A held beam survives the opponent's death.
                    # Respawn at the sidelines facing the action, clear of both rays.
                    "spawnpoint Caster 992 100 1000 -63 0", "spawnpoint Ally 992 100 1004 -90 0",
                    "spawnpoint Enemy 1008 100 1008 117 0", "effect give @a slow_falling 180 0 true",
                    *duel_setup(),
                    *prepare_slots("Caster"), "powers assign Caster forcefield 0", "powers assign Caster energy_beam 1",
                    "powers assign Caster flight 2", "tag Enemy add darkness",
                    *prepare_slots("Enemy"), "powers assign Enemy thunderclap 0", "powers assign Enemy void_beam 1",
                    "powers assign Enemy flight 2", "tag Caster add darkness",
                    "give Caster powers:lycanbane", "list"):
            send(server, cmd)
        expected = (("Caster", "Forcefield", 1), ("Caster", "Energy Beam", 2),
                    ("Enemy", "Thunderclap", 1), ("Enemy", "Void Beam", 2))
        wait(lambda rows: all(any(f"Assigned {name} to slot {slot} of {role}" in row for row in rows)
                              for role, name, slot in expected),
             "server-confirmed loadouts", 30)
        wait(lambda rows: arena_ready(rows, clients), "four loaded arena views and full health", 90)
        start.touch(exist_ok=False)

        def campaign_complete(rows):
            return connected_clients(rows, clients) and all(complete(role) for role in ROLES)

        wait(campaign_complete, "script execution, screenshots and visible Shadow dialogue", 300)
        send(server, "forceload remove all")
        send(server, "powers diagnose")
        wait(lambda rows: all(any(marker in line for line in rows)
                              for marker in ("forcedChunks=0", "travelLoads=0", "revealed=1")),
             "cleanup diagnostics", 30)
        for client in clients:
            stop_process_group(client)
        wait(lambda rows: all(any(f"{role} left the game" in line for line in rows)
                              for role in ROLES), "disconnects", 45)
        send(server, "save-all flush")
        wait(lambda rows: any("Saved the game" in line for line in rows), "save")
        send(server, "stop")
        code = server.wait(timeout=90)
        reader.join(timeout=5)
        drain(source, lines, log)
        if code or any("/ERROR]" in line for line in lines) or not any(
                "BUILD SUCCESSFUL" in line for line in lines):
            raise RuntimeError("Inspect server.log for errors or incomplete shutdown")
    summary = {"commit": subprocess.check_output(["git", "rev-parse", "HEAD"], cwd=ROOT,
               text=True).strip(), "roles": ROLES, "steps": {
                   role: len(script(role).read_text().splitlines()) for role in ROLES},
               "visualReview": "pending"}
    (OUTPUT / "summary.json").write_text(json.dumps(summary, indent=2) + "\n")


if __name__ == "__main__":
    run()

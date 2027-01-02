#!/usr/bin/env python3
"""Photograph the Scarlet Wood campaign in a disposable, fresh Middleworld."""
from contextlib import ExitStack
import queue
import subprocess
import threading
import time

from quest_telemetry_campaign import wait_for
from restart_soak import (ROOT, client_command, enqueue_output, prepare_client_launch,
                          send, stop_process_group)

OUTPUT = ROOT / "build" / "scarlet-gallery"
# Label, x, feet y, z, yaw, pitch, connected ticks for lighting and mesh upload.
VIEWS = (
    ("gate", 4016, 81, 2174, 180, -13, 520),
    ("cradle", 4024, 87, 2089, 164, -9, 200),
    ("market", 2172, 101, 2112, 107, -7, 520),
    ("aisle", 2154, 94, 2100, 90, -12, 165),
    ("gallery", 2117, 102, 2094, -73, 9, 145),
    ("mill", 932, 73, 2067, 104, -10, 520),
    ("drive", 908, 68, 2056, 90, -15, 170),
    ("repair", 883, 66, 2057, 156, 3, 145),
    ("hearth", 877, 66, 2059, 7, 2, 145),
    ("bridge", 2304, 15, 2062, 180, -22, 520),
    ("counterweight", 2304, -2, 2058, 180, -37, 130),
    ("stair", 2315, 15, 2068, -90, 40, 160),
    ("heart", 2354, -15, 2068, -90, -15, 200),
    ("ward", 2379, -8, 2068, 90, 8, 140),
    ("forge", 2395, -15, 2068, -90, -15, 160),
    ("frame", 2402, -15, 2058, -90, -9, 120),
    ("relay", 2307, 93, 2099, -158, 5, 160),
)


def itinerary():
    rows = ["38\tCLOSE\tscreen", "60\tCOMMAND\tgamemode spectator"]
    tick = 100
    for label, x, y, z, yaw, pitch, delay in VIEWS:
        rows.append(f"{tick}\tCOMMAND\texecute in powers:middleworld run tp @s {x+.5} {y} {z+.5} {yaw} {pitch}")
        tick += delay
        rows.append(f"{tick}\tSCREENSHOT\t{label}")
        tick += 20
    return "\n".join(rows) + "\n"


def run():
    launch = prepare_client_launch()
    runtime = OUTPUT / "server"
    runtime.mkdir(parents=True)
    (runtime / "server.properties").write_text(
        "server-ip=127.0.0.1\nserver-port=25565\nonline-mode=false\nwhite-list=false\nenforce-secure-profile=false\n"
        "level-type=minecraft:flat\nlevel-seed=12533321\nview-distance=7\nsimulation-distance=3\n")
    home = OUTPUT / "Scout"
    home.mkdir()
    (home / "options.txt").write_text(
        "renderDistance:7\nsimulationDistance:5\npauseOnLostFocus:false\nmaxFps:20\n"
        "enableVsync:false\ntutorialStep:none\nguiScale:2\nonboardAccessibility:false\n")
    route = OUTPUT / "steps.tsv"
    route.write_text(itinerary())
    log = OUTPUT / "client.log"
    with ExitStack() as stack:
        server_log = stack.enter_context((OUTPUT / "server.log").open("w"))
        server = subprocess.Popen(
            ["./gradlew", "runServer", "--no-daemon", "--console=plain", f"-PpowersRunDir={runtime}"],
            cwd=ROOT, stdin=subprocess.PIPE, stdout=subprocess.PIPE, stderr=subprocess.STDOUT,
            text=True, bufsize=1, start_new_session=True)
        stack.callback(stop_process_group, server)
        output = queue.Queue()
        threading.Thread(target=enqueue_output, args=(server.stdout, output), daemon=True).start()
        lines = []

        def wait(marker):
            wait_for(lambda rows: any(marker in row for row in rows), server, output, lines,
                     server_log, 300, marker)

        wait("Done (")
        for command in ("difficulty peaceful", "time set 3000", "op Scout"):
            send(server, command)
        cmd = client_command(*launch, home, route, role="Scout", username="Scout")
        cmd[cmd.index("-Xmx640m")] = "-Xmx1800m"
        cmd[cmd.index("--width")+1] = "960"
        cmd[cmd.index("--height")+1] = "540"
        cmd.insert(1, "-Dpowers.qa.worldOnly=true")
        client = subprocess.Popen(cmd, cwd=ROOT, stdout=stack.enter_context(log.open("wb")),
                                  stderr=subprocess.STDOUT, start_new_session=True)
        stack.callback(stop_process_group, client)
        wait("Scout joined")
        send(server, "op Scout")
        deadline = time.monotonic() + 1500
        while time.monotonic() < deadline:
            text = log.read_text(errors="replace")
            if client.poll() is not None or server.poll() is not None:
                raise RuntimeError("Capture stopped early")
            images = sorted((home / "screenshots").glob("*.png"))
            if (len(images) >= len(VIEWS)+1 and all(p.stat().st_size for p in images)
                    and all(f"executed SCREENSHOT [{v[0]}]" in text for v in VIEWS)):
                time.sleep(2)
                for image, view in zip(images[-len(VIEWS):], VIEWS):
                    image.rename(OUTPUT / (view[0] + ".png"))
                return
            time.sleep(2)
        raise TimeoutError("Incomplete gallery")


if __name__ == "__main__":
    run()

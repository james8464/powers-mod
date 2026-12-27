"""Render a private Shadow hunt and check the surviving entities from the server."""

from pathlib import Path
from tempfile import mkdtemp

import gameplay_replay as replay


SCENE = """\
60	CLOSE	screen
80	COMMAND	powers testing on
100	COMMAND	gamemode survival @s
110	COMMAND	tp @s 40.5 101 40.5 0 0
140	COMMAND	fill 29 100 29 58 100 58 minecraft:stone
146	COMMAND	effect give @s minecraft:resistance 999999 255 true
150	COMMAND	tag @s add darkness
160	COMMAND	item replace entity @s weapon.mainhand with powers:lycanbane
180	CHAT	shadow, come
200	CHAT	shadow, reveal yourself
222	CHAT	Shadow, stand down
244	COMMAND	summon minecraft:cow 40.5 101 48.5 {NoAI:1b,PersistenceRequired:1b,Tags:["old"]}
250	COMMAND	summon minecraft:cow 44.5 101 48.5 {NoAI:1b,PersistenceRequired:1b,Tags:["old"]}
255	COMMAND	summon minecraft:cow 40.5 101 37.5 {NoAI:1b,PersistenceRequired:1b,Tags:["behind"]}
280	CHAT	Shadow, mark the cows I can see
299	SCREENSHOT	marks
310	COMMAND	summon minecraft:cow 41.5 101 46.5 {NoAI:1b,PersistenceRequired:1b,Tags:["late"]}
332	CHAT	Shadow, kill them then come back
340	SCREENSHOT	hunt
359	SCREENSHOT	pursuit
389	SCREENSHOT	survivor
419	CHAT	Shadow, how many are left?
447	COMMAND	execute unless entity @e[tag=old] if entity @e[tag=late] if entity @e[tag=behind] run say VERIFIED_MARKS
453	CHAT	Shadow, why did you use that?
490	SCREENSHOT	report
510	CHAT	Shadow, explain amethyst
555	CHAT	Would it suppress lightning as well?
600	COMMAND	give @s minecraft:amethyst_shard
627	CHAT	Shadow, kill all cows I can see
671	COMMAND	execute if entity @e[tag=late] run say VERIFIED_SUPPRESSION
675	SCREENSHOT	suppression
690	COMMAND	clear @s minecraft:amethyst_shard
716	CHAT	Shadow, kill all cows I can see
728	SCREENSHOT	last
798	COMMAND	execute unless entity @e[tag=late] if entity @e[tag=behind] run say VERIFIED_SIGHT
830	SCREENSHOT	final
855	CHAT	Shadow, why would you pick a sword over a bow in the rain?
910	SCREENSHOT	advice
"""


def verify(home):
    messages = [line.split("[CHAT] ", 1)[1]
                for line in (home / "Tester.log").read_text().splitlines() if "[CHAT] " in line]
    for check in ("VERIFIED_MARKS", "VERIFIED_SUPPRESSION", "VERIFIED_SIGHT"):
        if sum(line.endswith("] " + check) for line in messages) != 1:
            raise RuntimeError(f"Wrong survivors at {check}")
    replies = [line for line in messages if line.startswith("Shadow of Tester: ")]
    for phrase in ("Both dead", "carrying amethyst", "Amethyst stops us calling lightning", "open ground"):
        if sum(phrase in line for line in replies) != 1:
            raise RuntimeError(f"Missing or duplicate Shadow reply containing {phrase}")
    finished = next(i for i, line in enumerate(replies) if "Both dead" in line)
    returned = next((i for i in range(finished + 1, len(replies)) if "at your side" in replies[i]), None)
    if returned is None:
        raise RuntimeError("Shadow did not come back after both marks died")
    if sum("None left" in line and "both" in line for line in replies[returned + 1:]) != 1:
        raise RuntimeError("Shadow forgot the two completed marks after recall")
    if any("Clear for now" in line for line in replies):
        raise RuntimeError("An automatic disengage interrupted the hunt report")
    print("Original marks, late arrival, suppression, recall and follow-up advice verified")


if __name__ == "__main__":
    root = Path(mkdtemp(prefix="hunt-", dir=replay.ROOT / "build"))
    print(root, flush=True)
    script = root / "Tester.tsv"
    script.write_text(SCENE)
    replay.replay("hunt", {"Tester": script}, replay.prepare_client_launch(), root)
    verify(root / "hunt")

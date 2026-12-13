"""Check ordered, server-reported outcomes in downloaded gameplay replay artifacts."""
import argparse
import json
from pathlib import Path


# Only client chat feedback counts. The agent also echoes commands that contain
# success markers, even when the execute predicate is false.
CHECKS = {
    "scenario-remaining-commands": {
        "list": ["Available powers:"],
        "slots": ["  [1] ", "  [2] ", "  [3] "],
        "assign": ["Assigned Void Beam to slot 1", "Assigned Time Freeze to slot 1"],
        "reroll": ["Rerolled powers for Tester"],
        "consent": ["teleport consent denied", "teleport consent allowed"],
        "reload": ["Reloaded POWERS configuration", "dropped=0"],
        "path list": ["Focused title:", "Unlockable:"],
        "path unlock": ["Unlocked and focused: Star-Listener"],
        "path focus": ["Focused title: insight_1"],
        "path respec": ["Branch titles reset", "earned rank depth was preserved"],
        "darkprefix": ["Your darkness title is hidden", "Your true darkness title is revealed"],
        "boss spawn": ["] FIRST_VESSEL_PRESENT"],
        "diagnose": ["operatorAudit: total=", "Energy history:"],
        "ruin preview": ["Heavenfall dry run"],
        "shadow learning reset": ["Reset bounded Shadow combat learning for Tester"],
        "testing status": ["Testing limits — energy:"],
        "testing on": ["Testing limits — energy: DISABLED, cooldowns: DISABLED"],
        "testing off": ["Testing limits — energy: normal, cooldowns: normal"],
        "testing reset": ["Testing limits — energy: normal, cooldowns: normal"] * 2,
        "testing energy": ["energy: normal, cooldowns: DISABLED", "energy: DISABLED, cooldowns: DISABLED"],
        "testing cooldowns": ["energy: DISABLED, cooldowns: normal", "energy: DISABLED, cooldowns: DISABLED"],
        "testing refill": ["Energy refilled and saved power cooldowns cleared."],
        "testing coverage": ["Acceptance catalogue — innate=23, spell=12, crystal=11, artifact=56"],
        "testing quest-telemetry": ["questTelemetrySamples=0"],
        "testing profile": ["Profile active=false", "Profile active=true", "Profile active=false"],
        "testing profile start": ["Started a 1 minute profile", "expectedPlayers=1; connectedPlayers=1"],
        "testing arena": ["] TEST_ARENA_PRESENT", "] TEST_ARENA_CLEARED"],
        "testing actor spawn": ["Spawned test actor: CommandActor", "] TEST_ACTOR_PRESENT"],
    },
    "scenario-body-travel": {
        "return": ["] RETURN_SESSION_ENTERED", "] PLAYER_RETURN_SUCCEEDED"],
        "recover": ["] RECOVERY_SESSION_ENTERED", "] ADMIN_RECOVERY_SUCCEEDED"],
        "travel": ["Preparing travel to minecraft:the_nether", "Preparing travel to minecraft:overworld",
                   "operatorAudit action=forced_travel; result=success; count=2"],
    },
    "crystals": {
        "inferno": ["InfernoTarget has the following entity data: 94.0f",
                    "InfernoTarget has the following entity data: 158s"],
        "clone_swarm": ["] CLONE_SWARM_PRESENT"],
        "size_shift": ["Scale for entity [Dormant] Tester is 0.0625"],
        "soul_link": [f"Soul{actor} has the following entity data: {health}.0f"
                      for health in (100, 92) for actor in "AB"],
        "chrono_stop": ["The game is frozen", "The game is running normally"],
        "dreamwalking": ["Tester has the following entity data: 3",
                         "DreamHost has the following entity data: [",
                         "Tester has the following entity data: 0"],
        "middleworld": ["] MIDDLEWORLD_ENTERED", "] REALM_MATE_ENTERED",
                        "] MIDDLEWORLD_RETURNED", "] REALM_MATE_RETURNED"],
    },
    "client-interactions": {
        "life_bloom": ['id: "minecraft:absorption"', 'id: "minecraft:regeneration"',
                       'id: "minecraft:saturation"'],
    },
    "dark-crystals-uniques": {
        "dark_crystal": ['entity data: "powers:dark_realm"', 'entity data: "minecraft:overworld"'],
    },
    "realm-return": {"light_crystal": ['entity data: "powers:light_realm"']},
    "soul-scenario": {"soul_compass": ["bearing SoulWitness", "Coordinates: 0 150 -4"]},
    "cartographer-scenario": {"cartographers_star": ["minecraft:plains lies here", "0, 148, 0"]},
    "practical-spells": {
        "augury": ["the moon stands at phase", "this augury reads authoritative loaded state"],
        "verdant_tending": ["Verdant Tending renewed 2 blocks."],
        "dimensional_anchor": ["Anchored ", " to overworld."],
        "grave_recall": ["Last death dimension: minecraft:overworld", "Last death coordinates: 10, 101, 0"],
        "purification_circle": ["Applied 1 effect(s)", "Found no elements matching active_effects"],
    },
    "targeted-spells": {"blood_reading": ["Cow — 10.0/10.0 health (100%)."]},
    "scenario-ruin-cancel": {"celestial_ruin": ["celestialEvents=1", "celestialEvents=0"]},
    "targeted-routed-innates": {"plant_healing_acceleration": ["] DARK_ARTIFACT_PLANT_GREW"]},
    "3491749-innates": {
        "size_shift": ["Scale for entity [Dormant] Tester is 0.5", "Scale for entity [Dormant] Tester is 1.0"],
        "flight": ["Assigned Flight", "[0.0d, 0.9d, 3.2d]", "minecraft:slow_falling"],
        "invisibility": ["Assigned Invisibility", "minecraft:invisibility"],
        "double_health": ["Max Health for entity", " is 40.0", "Max Health for entity", " is 20.0"],
    },
    "86a45d1-retry": {
        "ice_manipulation": ["Assigned Ice Manipulation", "entity data: 92.0f", "minecraft:slowness"],
        "energy_drain": ["Assigned Energy Drain", "powers:exhaustion"],
        "vessel_possession": ["Assigned Vessel Possession", "Tester has the following entity data: 3",
                              "Tester has the following entity data: 0"],
        "double_health": ["Max Health for entity", " is 40.0", "Max Health for entity", " is 20.0"],
    },
    "956ad4f-final-toggle": {"time_freeze": ["The game is frozen", "The game is running normally"]},
    "956ad4f-time-shift": {"time_shift": ["Assigned Teleport", "Tester has the following entity data: [192.5d",
                                         "TravelMate has the following entity data: [192.5d"]},
}


def verify(root):
    results = {}
    for case, checks in CHECKS.items():
        receipt, = root.rglob(f"{case}/receipt.json")
        role, = json.loads(receipt.read_text())
        log = (receipt.parent / f"{role}.log").read_text(errors="replace")
        chat = "\n".join(line.partition("[CHAT] ")[2] for line in log.splitlines() if "[CHAT] " in line)
        for feature, markers in checks.items():
            tail = chat
            for marker in markers:
                _, matched, tail = tail.partition(marker)
                if not matched:
                    raise ValueError(f"{case}/{feature} missing feedback {marker!r}")
            results[f"{case}/{feature}"] = markers
    return results


if __name__ == "__main__":
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("artifacts", type=Path)
    print(json.dumps(verify(parser.parse_args().artifacts), indent=2))

from pathlib import Path
import sys
import unittest
from unittest.mock import Mock

SCRIPTS = Path(__file__).resolve().parents[1]
sys.path.insert(0, str(SCRIPTS))
try:
    import four_client_campaign as campaign
finally:
    sys.path.pop(0)


class FourClientTest(unittest.TestCase):
    def test_every_starting_loadout_releases_the_campaign_slots(self):
        from itertools import permutations
        powers = ("forcefield", "energy_beam", "thunderclap", "void_beam", "flight",
                  "speed_burst", "fireball", "size_shift", *(f"other{i}" for i in range(15)))
        commands = campaign.prepare_slots("Caster")
        for initial in permutations(powers, 3):
            slots = list(initial)
            for cmd in commands:
                _, _, role, power, slot = cmd.split()
                self.assertEqual(role, "Caster")
                if power not in slots:
                    slots[int(slot)] = power
            self.assertEqual(set(slots), {"speed_burst", "fireball", "size_shift"})

    def test_launch_failure_reports_role_and_exit_before_join_timeout(self):
        clients = [Mock() for role in campaign.ROLES]
        for client in clients:
            client.poll.return_value = None
        self.assertFalse(campaign.connected_clients([], clients))
        clients[0].poll.return_value = -7
        with self.assertRaisesRegex(RuntimeError, "Caster exited with status -7"):
            campaign.connected_clients([], clients)

    def test_disconnect_before_last_join_is_not_a_campaign(self):
        joins = [f"[Dormant] {role} joined the game" for role in campaign.ROLES]
        self.assertTrue(campaign.together(joins))
        self.assertFalse(campaign.together(joins[:2] + ["Ally left the game"] + joins[2:]))
        self.assertFalse(campaign.together(joins[:-1] + [joins[0]]))

    def test_every_step_requires_exact_role_argument_and_tick(self):
        step = "QA client role=Caster executed ACTIVATE [0] at connected tick 800"
        self.assertTrue(campaign.executed("Caster", "800\tactivate\t0", step))
        for bad in (step + "0", step.replace("Caster", "Enemy"), step.replace("[0]", "[1]")):
            self.assertFalse(campaign.executed("Caster", "800\tactivate\t0", bad))

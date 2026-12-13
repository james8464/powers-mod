from pathlib import Path
import sys
import unittest

SCRIPTS = Path(__file__).resolve().parents[1]
sys.path.insert(0, str(SCRIPTS))
try:
    import four_client_campaign as campaign
finally:
    sys.path.pop(0)


class FourClientTest(unittest.TestCase):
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

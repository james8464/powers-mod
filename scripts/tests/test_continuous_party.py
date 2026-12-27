import io
import sys
import tempfile
import unittest
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parents[1]))
import continuous_party
import gameplay_replay
import verify_multiplayer_matrix


class ContinuousPartyTests(unittest.TestCase):
    def test_fresh_world_schedule(self):
        with tempfile.TemporaryDirectory() as temp:
            folder = Path(temp)
            roster = continuous_party.plan(folder / "inputs")
            self.assertEqual(set(roster), {"Tester", "Ally"})
            pages, artifacts = set(), set()
            for role, script in roster.items():
                prepared = gameplay_replay.live_menus(script, folder, role)
                steps = [line.split("\t", 2) for line in gameplay_replay.instructions(prepared)]
                ticks = [int(t) for t, _, _ in steps]
                self.assertEqual(ticks, sorted(ticks))
                self.assertEqual(ticks[-1], 15700)
                pages.update(arg for _, op, arg in steps if op == "GRIMOIRE")
                artifacts.update(arg.split()[1] for _, op, arg in steps if op == "ARTIFACT")
            self.assertEqual(12, len(pages))
            self.assertEqual(22, sum(key.startswith("innate/") for key in artifacts))
            self.assertNotIn("innate/gravity_displacement", artifacts)
            self.assertIn("innate/thunderclap", artifacts)
            self.assertEqual(11, sum(key.startswith("crystal/") for key in artifacts))

    def test_short_profile_uses_both_clients(self):
        with tempfile.TemporaryDirectory() as temp:
            roster = continuous_party.plan(Path(temp), short=True)
            self.assertIn("profile start 1 2", roster["Tester"].read_text())
            self.assertIn("shadow, view", roster["Ally"].read_text())

    def test_old_ward_cannot_masquerade_as_a_player_gift(self):
        receipt = "[Nightfall] Tester wrapped [Origin] Ally in a Darkness ward (320 integrity)."
        continuous_party.verify_gift([receipt])
        for chat in ([], [receipt, receipt], [receipt.replace("Tester", "Ally")],
                     [receipt.replace("320", "40")], ["Hearth Sanctuary raised 1 independent forcefields."]):
            with self.assertRaisesRegex(RuntimeError, "gift"):
                continuous_party.verify_gift(chat)

    def test_partial_resolver_is_not_a_full_run(self):
        with self.assertRaisesRegex(ValueError, "4,225"):
            verify_multiplayer_matrix.verify(io.StringIO("first,second\na,b\n"), io.StringIO(), io.StringIO())

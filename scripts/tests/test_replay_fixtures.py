import sys
import tempfile
import unittest
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parents[1]))
import gameplay_replay as replay


class ReplayFixturesTest(unittest.TestCase):
    def test_orange_creation_selects_the_atelier_once_between_opening_and_casting(self):
        plans = sorted((replay.ROOT / "src/main/resources/data/powers/creation_blueprints").glob("*.json"))
        source = replay.scenarios()["crystals"]["Tester"]
        with tempfile.TemporaryDirectory() as tmp:
            for script in (source, replay.ROOT / "scripts/interaction-proof.tsv"):
                path = replay.live_menus(script, Path(tmp), "Tester")
                steps = replay.instructions(path)
                self.assertEqual(sum("\tSCREENSHOT\t" in s for s in replay.instructions(script)),
                                 sum("\tSCREENSHOT\t" in s for s in steps))
                selection, = [i for i, s in enumerate(steps) if "\tCRYSTAL\t" in s]
                self.assertEqual("orange_chamber", plans[int(steps[selection].split("\t")[2])].stem)
                self.assertTrue(steps[selection + 1].endswith("\tUSE\tmain"))
                self.assertTrue(any(s.endswith("\tKEY\tsneak off") for s in steps[selection-2:selection]))
                ticks = [int(s.split("\t")[0]) for s in steps]
                self.assertEqual(ticks, sorted(ticks))

    def test_heavenfall_photos_span_the_flash_and_the_recovered_lookout(self):
        with tempfile.TemporaryDirectory() as tmp:
            for name in ("visual-scenario", "functional-scenario"):
                folder = Path(tmp) / name
                folder.mkdir()
                script = replay.scenarios()[name]["Tester"]
                steps = replay.instructions(replay.live_menus(script, folder, "Tester"))
                ticks = [int(s.split("\t")[0]) for s in steps]
                self.assertEqual(ticks, sorted(ticks))
                impact = next(t for t, s in zip(ticks, steps) if s.endswith("\tUSE\tmain")) + 1400
                flash, = [t for t, s in zip(ticks, steps) if "whiteout" in s]
                self.assertTrue(impact < flash < impact + 100)
                self.assertGreater(ticks[-1], impact + 600)
                self.assertIn("\tSCREENSHOT\taftermath", steps[-1])
                self.assertTrue(steps[-2].endswith("\tLOOK\t90 25"))
                self.assertIn("VERIFIED_LOOKOUT", steps[-3])
                self.assertEqual(1 + sum("\tSCREENSHOT\t" in s for s in replay.instructions(script)),
                                 sum("\tSCREENSHOT\t" in s for s in steps))

    def test_mobility_follows_noai_only_for_test_actors(self):
        cmd = 'data merge entity @e[name=Dummy,limit=1] {NoAI:1b,Glowing:1b}'
        self.assertEqual(cmd, replay.actor_mobility(cmd, {'Dummy2'}))
        self.assertIn('PowersTestMobile:0b,NoAI:1b', replay.actor_mobility(cmd, {'Dummy'}))
        mobile = cmd.replace('NoAI:1b', 'NoAI:0b').replace('name=Dummy', 'type=powers:power_test_actor')
        self.assertIn('PowersTestMobile:1b,NoAI:0b', replay.actor_mobility(mobile, set()))

    def test_partisan_fixture_isolates_ward_and_checks_real_wheat(self):
        with tempfile.TemporaryDirectory() as tmp:
            folder = Path(tmp) / 'light-partisan'
            folder.mkdir()
            source = replay.scenarios()['light-partisan']['Tester']
            script = replay.live_menus(source, folder, 'Tester').read_text()
            self.assertEqual(3, script.count('PowersTestMobile:0b'))
            self.assertLess(script.rindex('kill @e[name=LightTarget]'), script.index('damage @s 1000'))
            self.assertNotIn('data merge entity @s ', script)
            self.assertIn('gamerule random_tick_speed 0', script)
            self.assertIn('if block 1620 101 1620 minecraft:wheat unless block', script)
            ticks = [int(line.split()[0]) for line in script.splitlines()]
            self.assertEqual(sorted(ticks), ticks)

    def test_spectator_returns_do_not_try_to_reopen_the_wheel(self):
        with tempfile.TemporaryDirectory() as tmp:
            folder = Path(tmp) / "dark-routed-innates"
            folder.mkdir()
            source = replay.scenarios()[folder.name]["Tester"]
            steps = replay.instructions(replay.live_menus(source, folder, "Tester"))
            for power, shot in (("vessel_possession", "possession"), ("astral_projection", "astral")):
                self.assertEqual(1, sum(s.endswith("\tARTIFACT\tdarkness innate/" + power + " -1")
                                        for s in steps))
                index = next(i for i, s in enumerate(steps) if s.endswith("dark-artifact-" + shot))
                self.assertTrue(steps[index + 1].endswith("\tUSE\tmain"))

    def test_archived_opposite_actions_switch_to_the_correct_blade_before_binding(self):
        with tempfile.TemporaryDirectory() as tmp:
            for name in ("dark-crystals-uniques", "dark-routed-innates", "realm-return", "targeted-routed-innates"):
                source = next(iter(replay.scenarios()[name].values()))
                script = replay.live_menus(source, Path(tmp), "Tester")
                blade = None
                radiant = 0
                for line in replay.instructions(script):
                    _, action, arg = line.split("\t", 2)
                    if action == "COMMAND" and arg.startswith("item replace entity @s weapon.mainhand with "):
                        blade = arg.split(":")[-1]
                    if action in ("BIND", "ARTIFACT"):
                        side, key, _ = arg.split()
                        self.assertEqual("heavenly_partisan" if side == "light" else "lycanbane", blade, name)
                        if key in {"innate/starfall", "innate/plant_healing_acceleration", "crystal/light_crystal"}:
                            self.assertEqual("light", side)
                            radiant += 1
                self.assertGreater(radiant, 0, name)

    def test_retired_gravity_replays_use_thunderclap_without_mode_selection(self):
        with tempfile.TemporaryDirectory() as tmp:
            for name in ("dark-routed-innates", "targeted-routed-innates", "3491749-innates", "86a45d1-retry"):
                source = next(iter(replay.scenarios()[name].values()))
                folder = Path(tmp) / name
                folder.mkdir()
                script = replay.live_menus(source, folder, "Tester").read_text()
                self.assertIn("minecraft:bedrock", script)
                self.assertNotIn("gravity", script)
                if "routed-" in name:
                    self.assertIn("ARTIFACT\tdarkness innate/thunderclap -1", script)
                else:
                    self.assertIn("powers assign @s thunderclap 0", script)
                    self.assertNotRegex(script, "thunderclap 0\n[0-9]+\tSELECT")

    def test_cross_blade_fixture_protects_runway_and_checks_the_actual_crop(self):
        with tempfile.TemporaryDirectory() as tmp:
            folder = Path(tmp) / "targeted-routed-innates"
            folder.mkdir()
            source = next(iter(replay.scenarios()[folder.name].values()))
            script = replay.live_menus(source, folder, "Tester").read_text()
            self.assertIn("THUNDERCLAP_MOVED", script)
            self.assertIn("gamerule random_tick_speed 0", script)
            self.assertIn("if block 950 101 954 minecraft:wheat unless block", script)
            self.assertNotIn("data get block", script)
            cast = script.index("ARTIFACT\tlight innate/plant_healing_acceleration")
            self.assertLess(script.index("PARTISAN_PLANTED"), cast)
            self.assertLess(cast, script.index("PARTISAN_PLANT_GREW"))

    def test_crop_checks_require_before_and_after_server_messages(self):
        planted = '[CHAT] [Tester] PARTISAN_PLANTED\n'
        cast = 'executed ARTIFACT [light innate/plant_healing_acceleration -1]\n'
        grew = '[CHAT] [Tester] PARTISAN_PLANT_GREW\n'
        self.assertFalse(replay.partisan_errors(planted + cast + grew))
        for bad in (cast + grew, planted + grew, grew + cast + planted, planted + cast,
                    planted + cast + 'executed COMMAND [say PARTISAN_PLANT_GREW]',
                    '[CHAT] Tester was consumed by ancient power\n' + planted + cast + grew):
            self.assertTrue(replay.partisan_errors(bad))

import sys
import tempfile
import unittest
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parents[1]))
import gameplay_replay as replay


class ReplayFixturesTest(unittest.TestCase):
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

    def test_crop_checks_require_before_and_after_server_messages(self):
        planted = '[CHAT] [Tester] PARTISAN_PLANTED\n'
        cast = 'executed ARTIFACT [light innate/plant_healing_acceleration -1]\n'
        grew = '[CHAT] [Tester] PARTISAN_PLANT_GREW\n'
        self.assertFalse(replay.partisan_errors(planted + cast + grew))
        for bad in (cast + grew, planted + grew, grew + cast + planted, planted + cast,
                    planted + cast + 'executed COMMAND [say PARTISAN_PLANT_GREW]',
                    '[CHAT] Tester was consumed by ancient power\n' + planted + cast + grew):
            self.assertTrue(replay.partisan_errors(bad))

"""Check the actual decoded power sounds and their Minecraft event definitions."""

import json
from pathlib import Path
import subprocess
import sys
import tempfile
import unittest

import numpy as np
import soundfile as sf


ROOT = Path(__file__).resolve().parents[2]
ASSETS = ROOT / "src/main/resources/assets/powers"
BANK = ASSETS / "sounds/magic"
NAMES = ("grip", "grip_release", "ward_raise", "ward_shadow", "ward_fold",
         "siphon", "size_shift", "veil", "solar_focus", "solar_beam",
         "thunderclap", "thunder_echo", "frost_wind", "time_tick")


class PowerFoleyTest(unittest.TestCase):
    def test_every_recording_is_audible_positional_mono_and_subtitled(self):
        sounds = json.loads((ASSETS / "sounds.json").read_text())
        translations = json.loads((ASSETS / "lang/en_us.json").read_text())
        for name in NAMES:
            event = sounds[name]
            self.assertIn(event["subtitle"], translations)
            with self.subTest(cue=name):
                self.assertEqual(2 if name in ("frost_wind", "thunderclap") else 1,
                                 len(event["sounds"]))
                for clip in event["sounds"]:
                    sample = clip["name"].removeprefix("powers:magic/")
                    wave, rate = sf.read(BANK / (sample + ".ogg"))
                    self.assertEqual((1, 44100), (wave.ndim, rate))
                    self.assertLess(np.max(np.abs(wave)), .7071)
                    self.assertGreater(np.std(wave), .065)
                    self.assertLess(np.std(wave), .18)
                    # A usable signature must remain on small speakers. Original
                    # grip was almost entirely sub-bass, frost was mostly hiss.
                    spectrum = np.abs(np.fft.rfft(wave)) ** 2
                    hz = np.fft.rfftfreq(len(wave), 1 / rate)
                    middle = spectrum[(hz > 180) & (hz < 2200)].sum()
                    self.assertGreater(middle / spectrum.sum(), .19)

    def test_laser_channel_loop_has_no_splice_spike_or_silent_retrigger(self):
        wave, rate = sf.read(BANK / "solar_beam.ogg")
        self.assertLess(abs(wave[-1] - wave[0]), 3 * np.std(np.diff(wave)))
        sections = np.array_split(wave, len(wave) // (rate // 20))
        self.assertGreater(min(np.std(s) for s in sections), .5 * np.std(wave))
        focus, rate = sf.read(BANK / "solar_focus.ogg")
        # Last burst occurs at the end of the eight-tick focus period.
        self.assertGreater(np.std(focus[int(.38 * rate):int(.43 * rate)]), .05)
        self.assertLess(np.std(focus[int(.62 * rate):]), .025)

    def test_cliff_return_does_not_mask_the_initial_thunderclap(self):
        echo, rate = sf.read(BANK / "thunder_echo.ogg")
        self.assertLess(np.max(np.abs(echo[:int(.095 * rate)])), .002)
        self.assertGreater(np.std(echo[int(.15 * rate):int(.35 * rate)]), .08)

    def test_renderer_outputs_the_named_bank_without_modifying_other_sounds(self):
        with tempfile.TemporaryDirectory() as directory:
            subprocess.run([sys.executable, str(ROOT / "scripts/generate_power_foley.py"),
                            "--root", directory], check=True)
            files = Path(directory) / BANK.relative_to(ROOT)
            self.assertEqual(set(NAMES) | {"frost_wind_alt", "thunderclap_alt"},
                             {clip.stem for clip in files.glob("*.ogg")})
            for p in files.glob("*.ogg"):
                self.assertEqual(sf.info(BANK / p.name).frames, sf.info(p).frames)


if __name__ == "__main__":
    unittest.main()

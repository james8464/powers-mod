#!/usr/bin/env python3
"""Build the original spell instruments, then render their spatial and comfort layers.

Everything here is synthesized offline from seeded noise and analytic oscillators.
The three long Heavenfall recordings have their own production chain.
"""

import argparse
from pathlib import Path

import numpy as np
from scipy import signal

from generate_layered_magic_sounds import CUES, RATE, generate, write_ogg


TAU = 2 * np.pi
DURATIONS = {
    "rune_hum": .95, "crystal_resonate": 1.75, "amethyst_fracture": 1.16,
    "time_suspend": 1.52, "celestial_ring": 5., "beam_ring": 1.19,
    "boss_impact_ring": 1.84, "time_release": 1.12, "rift_open": 1.56,
    "rift_close": .98, "soul_tether": 1.61, "light_chorus": 1.92,
    "dark_whisper": 1.6, "ward_impact": 1.18, "rank_awaken": 2.7,
    "interaction_clash": 1.04,
}


class Voice:
    """A mono source in a small resonant space. Event offsets are in seconds."""

    def __init__(self, cue):
        self.rng = np.random.default_rng(0xACADE + CUES.index(cue))
        self.samples = np.zeros(round(RATE * DURATIONS[cue]))

    def event(self, start, duration):
        i = round(start * RATE)
        y = self.samples[i:i + round(duration * RATE)]
        t = np.arange(len(y)) / RATE
        return y, t

    def strike(self, start, freq, gain, duration, attack=.002, glide=0, damping=4):
        """A damped mode whose initial detuning relaxes as the surface loses tension."""
        y, t = self.event(start, duration)
        phase = TAU * (freq * t + glide * .045 * (1 - np.exp(-t / .045)))
        envelope = -np.expm1(-t / attack) * np.exp(-damping * t / duration)
        y += gain * np.sin(phase) * envelope * np.minimum(1, (duration - t) * 60)

    def air(self, start, lo, hi, gain, duration, peak=.03):
        y, t = self.event(start, duration)
        sos = signal.butter(3, [lo, hi], btype="bandpass", fs=RATE, output="sos")
        noise = signal.sosfilt(sos, self.rng.normal(size=len(y)))
        env = np.minimum(t / peak, 1) * np.exp(-4 * np.maximum(t - peak, 0) / (duration - peak))
        y += gain * env * noise / max(1e-6, np.std(noise)) * np.minimum(1, (duration - t) * 60)

    def glass(self, start, freq, gain, length):
        # Bell modes decay at different rates. The two fundamentals beat slowly.
        for ratio, weight, sustain in [(1, .74, 1), (1.006, .32, .85), (2.02, .22, .68),
                                        (2.74, .13, .37), (4.12, .07, .23)]:
            self.strike(start, freq * ratio, weight * gain, length * sustain, .003, freq * .02)

    def body(self, start, freq, gain, duration):
        self.strike(start, freq, gain, duration, .004, freq * 2.6)
        self.strike(start, freq * 2.01, .44 * gain, duration * .8, .004, freq * 2.2)
        self.air(start, 95, 420, .25 * gain, duration * .8, .014)
        self.air(start, 460, 4500, .16 * gain, .13, .004)

    def choir(self, start, notes, gain, duration, dark=False):
        """Breath and moving vowel formants on slightly independent pitches."""
        for note in notes:
            for _ in range(2):
                y, t = self.event(start + self.rng.uniform(0, .035), duration)
                u = t / duration
                env = np.sin(np.pi * u) ** 1.35
                detune = self.rng.uniform(.992, 1.008)
                vibrato = .004 * np.sin(TAU * self.rng.uniform(4.3, 5.7) * t)
                phase = TAU * np.cumsum(note * (detune + vibrato - .035 * np.exp(-18 * u))) / RATE
                mouth = (395 if dark else 550) + (140 if dark else 320) * env
                for h in range(1, min(23, int(3200 / note))):
                    formant = np.exp(-((h * note - mouth) / 155) ** 2)
                    second = np.exp(-((h * note - (890 if dark else 1280)) / 220) ** 2)
                    y += gain * env * np.sin(phase * h) * (.33 + formant + .45 * second) / h
        self.air(start, 500, 2400, .07 * gain, duration, duration * .42)

    def render(self, decay, wet, level):
        """Diffuse room tail with three early reflections and no circular wrap."""
        t = np.arange(round(decay * RATE)) / RATE
        ir = self.rng.normal(size=len(t)) * np.exp(-6.5 * t / decay)
        ir[:round(.014 * RATE)] = 0
        ir /= np.linalg.norm(ir)
        for offset, gain in [(.024, .47), (.047, -.31), (.079, .28)]:
            ir[round(offset * RATE)] += gain
        reflected = signal.fftconvolve(self.samples, ir)[:len(self.samples)]
        reflected = signal.sosfilt(signal.butter(2, 3100, fs=RATE, output="sos"), reflected)
        dry = self.samples + wet * reflected
        dry = signal.sosfilt(signal.butter(2, 34, btype="highpass", fs=RATE, output="sos"), dry)
        n = min(round(RATE * .115), len(dry) // 4)
        dry[-n:] *= np.linspace(1, 0, n) ** 2
        # Keep transients, allow room for Vorbis overshoot and overlapping casts.
        rms = np.sqrt(np.mean(dry * dry))
        return .62 * np.tanh(dry * min(level / (.62 * rms), 2.1 / np.max(np.abs(dry))))


def arrange(cue):
    v = Voice(cue)
    if cue == "rune_hum":
        # Short enough to articulate successive strokes of a sustained ritual.
        v.strike(0, 146.83, .37, .79, .057, -7, 3.2)
        v.strike(.048, 220, .29, .72, .078, -8, 3.1)
        v.air(0, 390, 1680, .074, .38, .14)
        v.glass(.124, 587.33, .08, .67)
        v.choir(.02, [146.83, 293.66], .18, .72)
        return v.render(.91, .4, .113)
    if cue == "crystal_resonate":
        for i, note in enumerate((440, 659.26, 880, 1174.66)):
            v.glass(i * .135, note, .42 / (1 + .52 * i), 1.4 - .08 * i)
        v.strike(0, 220, .35, 1, .035)
        v.air(.024, 1550, 5600, .036, .69, .14)
        return v.render(1.5, .52, .16)
    elif cue == "amethyst_fracture":
        v.body(0, 126, .45, .38)
        for i in range(15):
            t = i ** 1.3 * .014
            v.glass(t, v.rng.uniform(670, 1710), .39 / (1 + i * .32), v.rng.uniform(.11, .4))
            v.air(t, 1400, 8100, .16 / (1 + i * .36), .08, .002)
    elif cue in ("time_suspend", "time_release"):
        freeze = cue == "time_suspend"
        ticks = (0, .108, .297, .615, 1.128) if freeze else (0, .26, .42, .512, .571)
        for i, t in enumerate(ticks):
            v.strike(t, 935 if i % 2 == 0 else 686, .32, .095, .001, 64)
            v.air(t, 1600, 5200, .14, .054, .002)
        v.air(0, 105, 740, .24, ticks[-1] + .115, ticks[-1])
        v.strike(0, 113 if freeze else 224, .29, ticks[-1], .022, 314 if freeze else -160, 1.4)
        v.body(ticks[-1], 58 if freeze else 99, .58, .43)
        if not freeze:
            v.glass(.585, 587.33, .27, .43)
        return v.render(.44, .18, .163)
    elif cue == "celestial_ring":
        # A vast toll with a falling crown of overtones instead of a sustained piercing sine.
        v.body(0, 50, .62, 2.25)
        v.air(.03, 110, 510, .135, 3.7, .44)
        for t, freq, gain in [(0, 146.83, .48), (.063, 220, .32), (.19, 440, .14), (.33, 880, .1)]:
            v.glass(t, freq, gain, 4.35)
        v.air(.08, 3800, 6800, .038, 1.35, .07)
        v.choir(.28, [110, 164.81, 220], .22, 4.38, True)
        return v.render(2.7, .52, .133)
    elif cue == "beam_ring":
        v.strike(0, 243, .36, .53, .002, 840)
        v.strike(.016, 486, .16, .56, .003, 940)
        v.body(.012, 84, .74, .79)
        v.air(.02, 760, 4400, .18, .71)
        v.glass(.079, 729, .22, .93)
        v.air(.054, 90, 280, .18, .87, .094)
        return v.render(1.2, .43, .18)
    elif cue == "boss_impact_ring":
        v.body(0, 59, .83, 1.4)
        v.body(.115, 79, .4, .76)
        v.air(.056, 50, 275, .21, 1.45, .23)
        v.glass(.04, 311.13, .27, 1.41)
        for i in range(14):
            v.air(.08 + i * .055, 340, 2800, .095 / (1 + i * .18), .11, .007)
        return v.render(1.64, .38, .21)
    elif cue in ("rift_open", "rift_close"):
        opening = cue == "rift_open"
        peak = .35 if opening else .51
        for i in range(8):
            t = .039 * i
            f = 74 * 2 ** ((i if opening else 7 - i) / 3.7)
            v.strike(t, f, .28, .6 if opening else .29, .022, -.33 * f if opening else f)
        v.air(0, 190, 1970, .17, 1.27 if opening else .59, peak)
        v.body(peak, 69, .54, .85 if opening else .26)
        if opening:
            v.choir(.2, [98, 146.83], .24, 1.13, True)
        else:
            v.glass(.51, 294, .3, .34)
    elif cue == "soul_tether":
        for t, level in [(0, .5), (.18, .35), (.7, .4), (.84, .28)]:
            v.body(t, 84, level, .39)
        v.choir(.03, [146.83, 220], .26, 1.36)
        for i in range(5):
            v.glass(.15 + i * .107, 587 - 58 * i, .15, .69)
    elif cue == "light_chorus":
        v.choir(0, [146.83, 220, 293.66, 369.99], .27, 1.64)
        v.glass(.023, 587.33, .18, 1.19)
        v.glass(.184, 880, .115, 1.21)
        v.air(0, 1300, 4600, .035, 1.56, .47)
        return v.render(1.68, .43, .122)
    elif cue == "dark_whisper":
        # Unvoiced sibilants pass through a low, unstable vocal tract.
        for start, center, strength in [(0, 2150, .074), (.22, 950, .13), (.51, 490, .15), (.79, 1230, .07)]:
            v.air(start, center * .65, center * 1.5, strength, .58, .17)
        v.choir(0, [73.42, 77.78, 110], .26, 1.36, True)
        v.strike(.043, 69, .41, 1.32, .085, 101, 2)
        v.air(.22, 83, 145, .11, 1.26, .25)
        v.air(.72, 1700, 3150, .055, .73, .27)
        return v.render(1.36, .33, .126)
    elif cue == "ward_impact":
        v.body(0, 99, .68, .57)
        for i, freq in enumerate((246.94, 370, 623, 974)):
            v.glass(.006 * i, freq, .38 / (1 + i * .6), .69 - i * .065)
        v.strike(.12, 294, .24, .41, .018, -166)
        for i, note in enumerate([1480, 1109, 740, 494]):
            v.glass(.033 + .055 * i, note, .14, .73)
        return v.render(1.21, .44, .18)
    elif cue == "rank_awaken":
        v.body(0, 73.42, .7, 1.02)
        for i, n in enumerate((220, 293.66, 440, 554.37, 659.26, 880)):
            v.glass(i * .143, n, .31, 1.53)
        v.choir(.28, [146.83, 220, 293.66, 369.99], .24, 2.04)
        v.air(.32, 700, 3700, .08, 1.69, .44)
        return v.render(1.71, .45, .172)
    elif cue == "interaction_clash":
        v.strike(0, 130, .4, .48, .007, 722)
        v.strike(0, 440, .34, .44, .005, -351)
        v.body(.06, 72, .7, .68)
        v.air(.054, 820, 5800, .17, .44, .019)
        for i in range(7):
            v.glass(.088 + i * .049, v.rng.uniform(500, 1570), .19 / (1 + .38 * i), .29)
    else:
        raise ValueError(cue)
    return v.render(.86, .32, .17)


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--root", type=Path, default=Path(__file__).resolve().parents[1])
    root = parser.parse_args().root.resolve()
    output = root / "src/main/resources/assets/powers/sounds/magic"
    output.mkdir(exist_ok=True, parents=True)
    for cue in CUES:
        write_ogg(output / f"{cue}.ogg", arrange(cue), f"{cue}.ogg")
    print(f"Rendered {len(CUES)} masters and {generate(root)} spatial layers")


if __name__ == "__main__":
    main()

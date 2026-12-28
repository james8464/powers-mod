#!/usr/bin/env python3
"""Render mono positional effects. Uses the same seed, rate and OGG writer on every rebuild."""

import argparse
from pathlib import Path

import numpy as np
from scipy import signal

from generate_magic_sounds import RATE, TAU, Voice, write_ogg


class Stroke(Voice):
    def __init__(self, seconds, seed):
        self.rng = np.random.default_rng(seed)
        self.samples = np.zeros(round(RATE * seconds))

    def sweep(self, start, length, low, high, gain, roughness=0., peak=.28):
        """A changing resonance that follows a gesture. Noise bends the pitch at the edges."""
        y, t = self.event(start, length)
        u = t / length
        rate = self.rng.uniform(6, 14)
        f = low * (high / low) ** u
        wobble = np.sin(TAU * rate * t) + .4 * np.sin(TAU * 31 * t)
        phase = TAU * np.cumsum(f * (1 + roughness * wobble)) / RATE
        attack = np.minimum(1, u / peak)
        release = np.minimum(1, (1 - u) / (1 - peak))
        y += gain * np.sin(phase) * np.sin(np.pi * .5 * attack * release) ** 2

    def grit(self, start, count, interval, strength, lo, hi, duration):
        for i in range(count):
            at = start + interval * self.rng.uniform(.72, 1.32) * i ** 1.18
            if at + .015 >= len(self.samples) / RATE:
                continue
            amp = self.rng.uniform(.53, 1.15) * strength / (1 + i * .23)
            self.air(at, lo, hi, amp, duration * self.rng.uniform(.52, 1.17), .001)


def frost(variation):
    v = Stroke(2.1, 22 + variation)
    # Travelling cracks through sheet ice, frost glazing over, then the wind dies out.
    v.air(0, 140, 670, .134, 1.67, .19)
    v.air(.025, 550, 1790, .131, 1.56, .33)
    v.air(.087, 2300, 7600, .113, 1.7, .43)
    v.sweep(0, .64, 310, 196, .11, .076)
    for t, a in ((.037, 1), (.19, .59), (.47, .46), (.91, .24)):
        v.grit(t, 13, .009, .42 * a, 780, 7380, .062)
        v.strike(t, v.rng.uniform(230, 430), .46 * a, .143, .001, 50)
        # Higher modes arrive before the long bending wave.
        for k in range(3):
            v.sweep(t + k * .019, .145 + k * .034, v.rng.uniform(940, 1800),
                    v.rng.uniform(620, 980), .047 * a, .016, .04)
    for i in range(18):
        t = .09 + i * .051 + v.rng.uniform(0, .05)
        v.glass(t, v.rng.uniform(831, 3740), .28 / (1 + i * .096), v.rng.uniform(.16, .59))
    v.grit(.51, 15, .046, .21, 900, 6200, .05)
    return v.render(1.27, .44, .14)


def pressure(release):
    v = Stroke(.82 if release else 1.05, 307 + release)
    if release:
        v.air(0, 318, 2650, .25, .41, .096)
        v.body(.102, 125, .39, .35)
        v.sweep(0, .27, 560, 123, .193, .078, .356)
        v.sweep(.025, .31, 1100, 230, .084, .094, .258)
        v.air(.03, 123, 572, .42, .54, .095)
        v.grit(.134, 5, .017, .13, 2200, 6900, .052)
    else:
        v.air(0, 180, 1250, .33, .37, .128)
        v.air(.019, 1400, 4800, .141, .22, .099)
        v.sweep(0, .165, 104, 560, .32, .013, .87)
        v.sweep(.01, .14, 258, 1170, .19, .045, .88)
        v.body(.127, 95, .77, .49)
        v.grit(.13, 5, .008, .24, 610, 3190, .056)
        for f, amp in ((278, .32), (282, .25), (603, .168), (944, .079)):
            v.strike(.131, f, amp, .76, .007, -f * .37, 3.1)
    return v.render(.78, .36, .144)


def clap(variation):
    v = Stroke(3.36, 800 + variation)
    # A nearly simultaneous pair of palm cracks, expanding pressure and uneven valley returns.
    for t, gain in ((0, .72), (.014, .96), (.04, .55)):
        v.air(t, 240, 4300, .4 * gain, .23, .002)
        v.air(t, 1720, 8550, .16 * gain, .13, .002)
    v.air(.009, 64, 580, .48, .68, .037)
    v.sweep(0, .51, 148, 43, .73, .097, .046)
    v.sweep(.023, .66, 216, 83, .52, .13, .058)
    v.air(.081, 40, 194, .37, 1.43, .136)
    v.grit(.14, 13, .027, .127, 540, 3460, .132)
    for t, gain in ((.146, .39), (.309, .35), (.49, .29), (.68, .21), (.97, .18), (1.44, .129), (2.01, .071)):
        t += v.rng.uniform(-.037, .045)
        v.air(t, 51, 246, gain, 1.05, .081)
        v.air(t, 174, 1680 / (1 + t), .54 * gain, .69, .021)
    return v.render(1.94, .41, .173)


def echo():
    # A return from the cliff, delayed in the asset so it cannot race the dry transient.
    v = Stroke(1.94, 1770)
    for t, amp in ((.113, .34), (.209, .25), (.443, .14), (.69, .09)):
        v.air(t, 68, 415, amp, .95, .047)
        v.air(t, 355, 1310, .45 * amp, .37, .031)
        v.grit(t, 9, .035, .27 * amp, 770, 2840, .113)
    return v.render(1.3, .59, .121)


def solar_loop():
    """Overlap two equal-power sections of a slowly drifting, continuous plasma jet."""
    seconds = 4
    v = Stroke(seconds * 2, 520)
    t = np.arange(len(v.samples)) / RATE
    jet = 1 + .011 * np.sin(TAU * 1.33 * t) + .007 * np.sin(TAU * 3.71 * t)
    phase = TAU * (np.cumsum(jet) / RATE) * 91
    tension = np.sin(phase * 2.018 + .54 * np.sin(phase * 6.74))
    v.samples = .15 * np.sin(phase) + .218 * tension
    # Periodically narrow the aperture, bending the upper modes as they brighten.
    aperture = .5 - .5 * np.cos(TAU * .79 * t + .53 * np.sin(TAU * .39 * t))
    v.samples += .139 * np.sin(phase * 4.12 + .43 * np.sin(phase * 3.46))
    v.samples += (.084 + .06 * aperture) * np.sin(phase * 5.054 + 2 * np.sin(TAU * 9 * t))
    v.samples += .08 * np.sin(phase * (10.027) + 4 * np.sin(TAU * 6.1 * t)) * aperture
    v.samples += .048 * np.sin(phase * 6.96 + 1.3 * np.sin(phase * .38))
    v.samples += .06 * np.sin(phase * 2.98 + .37 * np.sin(phase * 5.44))
    for lo, hi, gain in [(80, 520, .078), (645, 1700, .05), (2190, 6200, .041)]:
        noise = v.rng.normal(size=len(t))
        band = signal.sosfilt(signal.butter(3, [lo, hi], btype="bandpass", fs=RATE, output="sos"), noise)
        v.samples += gain * band / np.std(band)
    v.samples *= .91 + .078 * np.sin(TAU * 2.24 * t) + .051 * np.sin(TAU * 18.67 * t)
    for start in v.rng.uniform(0, 2 * seconds - .19, 62):
        v.air(start, 710, 5800, v.rng.uniform(.021, .093), v.rng.uniform(.013, .067), .004)
    a, b = np.split(v.samples, 2)
    theta = np.linspace(0, np.pi * .5, len(a))
    return .54 * np.tanh(.9 * (np.cos(theta) * b + np.sin(theta) * a))


def focus():
    v = Stroke(.81, 611)
    # Charge through eight ticks into the sustained burn. Stop the rising band at ignition.
    v.air(0, 540, 2450, .212, .48, .287)
    for f, gain in ((94, .41), (199, .29), (590, .132)):
        v.sweep(0, .404, f, f * 1.82, gain * .61, .044, .88)
    v.grit(.12, 9, .019, .12, 1100, 5100, .04)
    v.body(.397, 131, .56, .27)
    v.air(.395, 680, 5900, .177, .276, .009)
    return v.render(.42, .19, .138)


def bind(dark):
    v = Stroke(1.44, 89 + dark)
    # The lattice pulses out from its centre. Dark wards use bowed low, inharmonic modes.
    v.body(0, 73 if dark else 106, .412, .68)
    v.air(0, 140, 1210, .172, .62, .142)
    v.air(.076, 975, 4700, .093, .55, .19)
    for i, freq in enumerate((220, 323, 499, 810, 1133)):
        f = freq * (.69 if dark else 1)
        t = .025 * i
        v.sweep(t, .32, f * (1.39 if dark else .816), f, .061, .024, .72)
        v.glass(t + .193, f, .37 / (i + 1) ** .48, 1.14)
        if dark:
            v.air(t + .034, 240 + 71 * i, 490 + 115 * i, .097, .73, .128)
        else:
            v.glass(t * 1.6 + .211, f * 1.682, .154, .8)
    v.grit(.216, 6, .033, .11, 550, 2950, .077)
    return v.render(1.03, .39, .15)


def fold():
    v = Stroke(.72, 702)
    for i, freq in enumerate((831, 473, 269)):
        v.strike(i * .041, freq, .168, .32, .008, .24 * freq)
    v.sweep(0, .302, 341, 115, .145, .06)
    v.air(0, 210, 1220, .23, .39, .13)
    v.body(.156, 86, .49, .295)
    return v.render(.52, .25, .13)


def veil():
    v = Stroke(.54, 191)
    v.air(0, 2110, 6140, .116, .23, .056)
    v.air(0, 410, 2160, .28, .33, .114)
    v.sweep(.01, .205, 387, 143, .14, .035)
    v.sweep(.03, .228, 905, 245, .041, .031)
    v.grit(.089, 6, .009, .095, 1140, 4900, .049)
    return v.render(.43, .19, .108)


def stretch():
    v = Stroke(.85, 314)
    # Uneven timber and stone compression with a quick air cushion.
    v.air(.01, 120, 970, .20, .48, .11)
    v.grit(.016, 7, .019, .18, 950, 3600, .048)
    for i in range(9):
        f = v.rng.uniform(151, 562) / (1 + .05 * i)
        v.strike(.025 * i, f, .22, .157, .004, f * .17)
    v.body(.20, 87, .3, .42)
    v.grit(.163, 10, .016, .22, 139, 987, .113)
    v.air(.028, 83, 441, .29, .43, .144)
    return v.render(.43, .19, .14)


def siphon():
    v = Stroke(1.14, 811)
    for i in range(4):
        t = (0, .12, .318, .408)[i]
        f = 117 + i * 12
        v.sweep(t, .21, f, 1.67 * f, .176, .08, .74)
        v.sweep(t, .25, f * 2.23, 3.46 * f, .069, .069, .56)
        v.air(t, 350, 1260, .136, .269, .155)
        v.air(t + .07, 1590, 4140, .084, .15, .076)
        v.strike(t + .147, f * .75, .43, .31, .002, 192)
        v.grit(t + .027, 4, .023, .065, 1350, 5800, .036)
    v.choir(.03, [76, 82], .22, .78, True)
    v.air(.108, 130, 320, .08, .76, .18)
    return v.render(.92, .37, .135)


def escapement():
    # Short split wooden click, then a faint glass overtone in the empty space.
    v = Stroke(.419, 113)
    v.strike(0, 496, .32, .074, .0008, 84)
    v.air(0, 670, 3790, .163, .043, .001)
    v.strike(.019, 727, .14, .063, .001, 36)
    v.glass(.021, 1294, .095, .313)
    v.air(.015, 360, 1040, .06, .145, .005)
    return v.render(.41, .26, .121)


def sources():
    for i, suffix in enumerate(("", "_alt")):
        yield "frost_wind" + suffix, frost(i)
        yield "thunderclap" + suffix, clap(i)
    yield "thunder_echo", echo()
    yield "time_tick", escapement()
    yield "grip", pressure(False)
    yield "grip_release", pressure(True)
    yield "solar_beam", solar_loop()
    yield "solar_focus", focus()
    yield "ward_raise", bind(False)
    yield "ward_shadow", bind(True)
    yield "ward_fold", fold()
    yield "veil", veil()
    yield "size_shift", stretch()
    yield "siphon", siphon()


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--root", type=Path, default=Path(__file__).resolve().parents[1])
    root = parser.parse_args().root
    out = root / "src/main/resources/assets/powers/sounds/magic"
    out.mkdir(parents=True, exist_ok=True)
    for name, samples in sources():
        # Leave room for inter-sample peaks on noisy material after compression.
        samples *= min(1., .551 / np.max(np.abs(samples)))
        write_ogg(out / (name + ".ogg"), samples, name + ".ogg")


if __name__ == "__main__":
    main()

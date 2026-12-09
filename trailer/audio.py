"""The trailer's sound: the licensed track, cut to the edit, with Mindustry's own machine sounds under it.

  python audio.py <track.mp3> <sounds dir> <out.wav>

The track plays from its start to the cut to black, fades fast, and its final bar (with the ring-out) comes back on the
logo. Sound effects sit well under the music during gameplay and carry the black gap before the logo.
"""
import os, subprocess, sys
import numpy as np

sys.path.insert(0, os.path.dirname(__file__))
import plan

SR = 48000
LENGTH = 60.0
FINAL_BAR = 139.594  # the track's last downbeat: a final hit and about 2.5 s of ring-out

track, sounds, out = sys.argv[1], sys.argv[2], sys.argv[3]


def decode(path):
    raw = subprocess.run(["ffmpeg", "-v", "error", "-i", path, "-f", "f32le", "-ac", "2", "-ar", str(SR), "-"],
                         capture_output=True, check=True).stdout
    return np.frombuffer(raw, np.float32).reshape(-1, 2).copy()


def db(v):
    return 10 ** (v / 20)


mix = np.zeros((int(LENGTH * SR), 2), np.float32)


def place(audio, at, gain_db=0.0, fade_in=0.0, fade_out=0.0, length=None):
    a = audio if length is None else audio[:int(length * SR)]
    a = a.copy() * db(gain_db)
    n = len(a)
    if fade_in > 0:
        k = min(n, int(fade_in * SR))
        a[:k] *= np.linspace(0, 1, k)[:, None]
    if fade_out > 0:
        k = min(n, int(fade_out * SR))
        a[n - k:] *= np.linspace(1, 0, k)[:, None]
    i = int(at * SR)
    j = min(len(mix), i + n)
    mix[i:j] += a[:j - i]


def loop(audio, length):
    reps = int(np.ceil(length * SR / len(audio)))
    return np.concatenate([audio] * reps)[:int(length * SR)]


def sfx(name):
    """A game sound at a common peak (0.5): the game's files range from very quiet loops to very loud impacts."""
    a = decode(os.path.join(sounds, name + ".ogg"))
    return a * (0.5 / max(np.abs(a).max(), 1e-6))


# ---- music ----
song = decode(track)
part_a = song[:int((plan.T_BLACK + 0.45) * SR)]
place(part_a, 0.0, 0.0, fade_out=0.45)
start = FINAL_BAR - 0.006
place(song[int(start * SR):], plan.T_LOGO - 0.006, 0.0, fade_in=0.006)

# ---- sound effects (gain in dB from a 0.5 peak) ----
hum, machine, steam, flux = sfx("loopHum"), sfx("loopMachine"), sfx("loopSteam"), sfx("loopFlux")
place(loop(sfx("loopThoriumReactor"), 7.8), 0.3, -14, fade_in=2.5, fade_out=1.5)       # a low plant drone under the opening
place(loop(hum, 7.6), 0.5, -16, fade_in=3.0, fade_out=1.0)
place(sfx("payloadDrop1"), plan.T_HIT, -5)                                               # first hit: metal on metal
place(loop(machine, 1.9), plan.T_HIT, -16, fade_in=0.05, fade_out=0.3)                   # reactors running
place(loop(sfx("loopSpray"), 1.9), plan.bar(5), -17, fade_out=0.3)                       # separator fan
place(loop(steam, 1.9), plan.bar(6), -16, fade_out=0.3)                                  # gas into the tower
place(loop(flux, 1.9), plan.bar(7), -16, fade_out=0.3)                                   # liquid in the pipes
place(sfx("chargeLancer"), plan.bar(8, 2) - 0.7, -8)                                     # the electrolyzer switching on
place(loop(sfx("loopElectricHum"), 2.9), plan.bar(8, 2), -16, fade_in=0.2, fade_out=0.6)
place(sfx("drillImpact"), plan.T_DROP, -6)                                               # the drop
place(sfx("explosionDull"), plan.T_CRASH, -9)                                            # the crash: heat
place(loop(sfx("loopFire"), 1.9), plan.T_CRASH, -15, fade_out=0.4)
place(loop(machine, 1.9), plan.bar(16, 3), -17, fade_out=0.3)
place(loop(steam, 1.4), plan.bar(17, 3), -15, fade_out=0.3)                              # regeneration
place(loop(sfx("loopConveyor"), 8.5), plan.T_FINALE, -18, fade_in=1.0, fade_out=0.6)     # the whole plant
place(loop(sfx("loopMachine2"), 8.5), plan.T_FINALE, -19, fade_in=1.5, fade_out=0.6)

# the black gap: a pressure release and a clank, the core-landing roar rising to its impact on the logo
place(loop(steam, 1.2), plan.T_BLACK + 0.04, -3, fade_in=0.02, fade_out=1.0)
place(sfx("door"), plan.T_BLACK + 0.75, -4)
CORE_LAND_IMPACT = 2.23
place(sfx("coreLand"), plan.T_LOGO - CORE_LAND_IMPACT, -4, fade_in=0.6)
place(sfx("explosionDull"), plan.T_LOGO, -6)
place(loop(hum, 5.6), plan.T_LOGO + 0.5, -20, fade_in=1.5, fade_out=1.6)                # a low hum under the title, out with the picture

#written as float: the final encode limits the peaks and sets the loudness
subprocess.run(["ffmpeg", "-v", "error", "-y", "-f", "f32le", "-ac", "2", "-ar", str(SR), "-i", "-", "-c:a", "pcm_f32le", out],
               input=mix.astype(np.float32).tobytes(), check=True)
print("audio done, peak %.2f" % np.abs(mix).max())

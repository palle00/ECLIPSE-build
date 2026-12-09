"""The ECLIPSE Chemistry Update trailer: shots, cut points, text and sound cues in one place.

Times are trailer seconds. The music ("Hit Back", BalloonPlanet, Artlist licence) runs from its own start, so trailer time
equals song time up to the cut to black; its downbeats fall on 0.522 + n * 1.9051 s (126 BPM).
Each shot is recorded with handles (PRE before, POST after) so cuts can move without re-recording.
"""

FPS = 60
PRE, POST = 0.5, 0.5
BEAT = 60 / 125.98
DOWNBEAT0 = 0.046 + BEAT  # the track's bars start one beat after its first transient


def bar(n, beat=0):
    """Trailer time of bar n (plus beats) on the track's grid."""
    return round(DOWNBEAT0 + (4 * n + beat) * BEAT, 3)


DUSK = {"r": 0.02, "g": 0.02, "b": 0.06, "a": 0.2}
NIGHT = {"r": 0.01, "g": 0.01, "b": 0.05, "a": 0.5}
EVENING = {"r": 0.02, "g": 0.02, "b": 0.06, "a": 0.3}


def shot(name, start, end, a, b, light=DUSK, ease="smooth", events=None, note=""):
    """a, b: (x, y, view) at the clip's first and last frame (handles included); x, y in tiles, view = tiles tall."""
    return dict(name=name, start=start, end=end, a=a, b=b, light=light, ease=ease, events=events or [], note=note)


# cut points (bars of the track): 8.14 first hit, 15.76 bass in, 19.57 drop, 30.53 crash, 35.77 build, 43.39, 51.96 dip
T_HIT, T_BASS, T_DROP = bar(4), bar(8), bar(10)
T_CRASH = round(DOWNBEAT0 + 63 * BEAT, 3)  # the crash lands a beat before bar 16
T_BUILD, T_FINALE, T_BLACK, T_LOGO = bar(18, 2), bar(22, 2), bar(27), bar(28)

SHOTS = [
    # 1 Opening: night over the sulfuric acid line, drifting east and pulling out
    shot("01-open", 0.0, T_HIT, (50, 72, 14), (66, 71, 26), NIGHT, "slow", note="Absorption Tower, acid tank, Electrolyzer at night"),
    # 2 Chemical processing: four cuts, one per bar
    shot("02-reactors", T_HIT, bar(5), (45, 48.5, 9), (47, 48.5, 8), note="HCl and aqua regia Chemical Reactors"),
    shot("03-separator", bar(5), bar(6), (60.5, 23.5, 9), (61.5, 23, 8), note="Gas Separator: fan, needle, two gas outputs"),
    shot("04-tower", bar(6), bar(7), (51.5, 72.5, 8.5), (53.5, 72.5, 7.5), note="Absorption Tower taking SO2 from three sources"),
    shot("05-pipes", bar(7), T_BASS, (44, 41, 8.5), (51, 41, 8.5), ease="linear", note="feed lines into the nitric tower"),
    # 3 Interconnected chains
    shot("06-start", T_BASS, T_DROP, (31, 48, 12), (31.5, 48, 11), events=[{"off": "chlor-alkali", "until_t": bar(8, 2)}],
         note="chlor-alkali Electrolyzer switching on: chlorine, hydrogen and lye leave three sides"),
    shot("07-sulfur-chain", T_DROP, bar(12), (44, 74, 16), (66, 74, 16), ease="linear", note="flare/acid plant SO2 -> tower -> acid tank -> Electrolyzer"),
    shot("08-chlorine-chain", bar(12), bar(14), (32, 48, 15), (54, 48, 15), ease="linear", note="chlor-alkali -> HCl -> aqua regia"),
    shot("09-co2-chain", bar(14), T_CRASH, (54, 25, 15), (74, 25, 15), ease="linear", note="heater flue gas -> Gas Separator -> CO2 -> soda ash -> Crystallizer"),
    # 4 Heat, catalysts, recovery
    shot("10-heat", T_CRASH, bar(16, 3), (47, 28.5, 8), (47.5, 28, 7), NIGHT, note="Industrial Heaters glowing into the Blast Furnace"),
    shot("11-catalyst", bar(16, 3), bar(17, 3), (40, 29.5, 12), (43, 29, 11.5), note="Ostwald + Catalyst Bank, spent platinum to the furnace and back"),
    shot("12-recovery", bar(17, 3), T_BUILD, (72.5, 75, 11), (73.5, 76.5, 10), note="spent acid regenerated back into SO2"),
    # 5 Advanced refining
    shot("13-crystallizer", T_BUILD, bar(19, 2), (75.5, 25.5, 8), (75.5, 24.5, 7.2), note="Crystallizer: lithium out of brine"),
    shot("14-gold", bar(19, 2), bar(20, 2), (78, 46.5, 10), (78, 47.5, 8.5), note="Solvent Extraction cascade: gold"),
    shot("15-palladium", bar(20, 2), bar(21, 2), (78, 50.5, 10), (78.5, 53.5, 9.5), note="palladium, then the platinum salt"),
    shot("16-core", bar(21, 2), T_FINALE, (89, 51, 13), (93.5, 51, 12), ease="linear", note="refined metals into the core"),
    # 6 The complete factory: one pull-back to the whole plant
    shot("17-finale", T_FINALE, T_BLACK, (62, 50, 12), (61, 51, 52), EVENING, "slow", note="pull back over the whole factory"),
]

TEXT = [
    # (text, in, out, style)
    ("INDUSTRY IS EVOLVING.", 2.6, 7.6, "line"),
    ("NEW PROCESSES. NEW POSSIBILITIES.", bar(6) + 0.1, T_BASS - 0.1, "line"),
    ("BUILD INTERCONNECTED PRODUCTION CHAINS.", T_DROP + 0.15, bar(12) - 0.15, "line"),
    ("EVERY RESOURCE HAS A PURPOSE.", T_CRASH + 0.15, bar(17, 3) + 1.4, "line"),
    ("REFINE.", bar(19, 2), bar(21, 2), "word0"),
    ("RECOVER.", bar(19, 3), bar(21, 2), "word1"),
    ("OPTIMIZE.", bar(20, 0), bar(21, 2), "word2"),
]


def frames(s):
    return round((s["end"] - s["start"] + PRE + POST) * FPS)


def job_shots():
    out = []
    for s in SHOTS:
        n = frames(s)
        (ax, ay, av), (bx, by, bv) = s["a"], s["b"]
        js = {"name": s["name"], "frames": n, "ease": s["ease"], "light": s["light"],
              "keys": [{"f": 0, "dx": ax, "dy": ay, "view": av}, {"f": n - 1, "dx": bx, "dy": by, "view": bv}]}
        ev = []
        for e in s["events"]:
            ev.append({"off": e["off"], "until": round((e["until_t"] - s["start"] + PRE) * FPS)})
        if ev:
            js["events"] = ev
        out.append(js)
    return out


if __name__ == "__main__":
    for s in SHOTS:
        print("%-18s %6.2f - %6.2f (%4.2f s, %d frames)  %s" % (s["name"], s["start"], s["end"], s["end"] - s["start"], frames(s), s["note"]))
    print("logo", T_LOGO)

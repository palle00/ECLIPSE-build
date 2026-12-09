<sub>[ECLIPSE developer docs](README.md) › Systems and interface</sub>

# Sprites and sounds

Where sprites go and what each layer does, the pixel art source files, the review sheets, and the sounds.

**Sprites** next to each definition, under `src/eclipse/content/` &nbsp;·&nbsp; **Interface sprites** `assets/sprites/`
&nbsp;·&nbsp; **Sounds** `assets/sounds/` &nbsp;·&nbsp; **Tools** `tools/`, `art/pixel/`

**On this page:** [Where sprites go](#where-sprites-go) · [Style](#style) · [Pixel art sources](#pixel-art-sources) ·
[Review sheets](#review-sheets) · [Sounds](#sounds)

## Where sprites go

A content's sprites sit next to its definition file, named after the content. `build.ps1` copies them into the mod,
and `test.ps1` fails on any sprite the content asks for that isn't there.

| File | Use |
|---|---|
| `wire-drawer.png` | The block, item, liquid or unit. Required. |
| `wire-drawer-glow.png` | A crafter's glow, pulsing in the colour of its product while working (added automatically). |
| `wire-drawer-rotator.png` | Turns around the centre while working (added automatically). |
| `wire-drawer-press.png` | Presses down at the end of every craft (added automatically). |
| `wire-drawer-heat.png` | A turret's or heater's heat glow, as in vanilla. |
| `wire-drawer-bottom.png` and others | Any layer the block's `drawer = new DrawMulti(...)` names. |
| `environment/ore-zinc1.png` | Ores, floors and other terrain go in an `environment/` subfolder, where the game looks for them. |

Units have their own set (`-cell`, `-glow`, leg parts, `-rotor`); see
[Units and factions](units-and-factions.md#sprites). Interface sprites (the logo, the pause menu icons) are in
`assets/sprites/`.

Sprites are 32 pixels per tile, like vanilla's:

| 1x1 | 2x2 | 3x3 |
|:-:|:-:|:-:|
| <img src="../src/eclipse/content/turrets/rivet/rivet.png" alt="Rivet, 32x32"> | <img src="../src/eclipse/content/machines/gearpress/gear-press.png" alt="Gear Press, 64x64"> | <img src="../src/eclipse/content/machines/blastfurnace/blast-furnace.png" alt="Blast Furnace, 96x96"> |
| 32x32 | 64x64 | 96x96 |

> [!NOTE]
> Glow and heat layers are white masks that the game tints while drawing, so they look blank in an image viewer on a
> light background.

## Style

Every sprite is drawn in vanilla's own pixel style, and every machine is shaped by what it does, so a player can tell a
press from an extruder, or a distillation column from a reactor, at a glance. Heat shows on the side that receives it.
Compare new sprites against vanilla before they go in (see [Review sheets](#review-sheets)). The rules themselves,
measured from vanilla's sprites, are in [Drawing sprites](drawing-sprites.md).

## Pixel art sources

Hand-drawn sprites keep their source text in `art/pixel/<name>.txt`, one letter per pixel, rendered by
`tools/PixelArt.java`. Only the finished PNG goes in the content folder.

<table>
<tr><th>art/pixel/rivet.txt (shortened)</th><th>Result</th></tr>
<tr><td>

```
size 32 32
mirror
color a 8f665b b
color b c8a58f a
color s 4d4e58 t
color t 7b7b7b s
color m b0b9c0 n
color n f4f4f4 m
base 1
heat m n
ref duo hail arc
grid
..........mm..mm
.........sssssss
.........sssssss
..........mm..mm
.........ammssss
........aaaasssz
......aaaaabsssz
......aaaaabbbww
```

</td><td align="center">

<img src="../src/eclipse/content/turrets/rivet/rivet.png" width="32" alt="Rivet">

`rivet.png`

</td></tr>
</table>

| Line | Meaning |
|---|---|
| `size w h` | Canvas size in pixels |
| `mirror` | The grid is the left half; the right half mirrors it with each letter swapped for its partner, which gives vanilla's look of plates dark on the left and lit on the right |
| `color a 8f665b b` | A letter, its colour, and its mirror partner (left out for letters that stay the same) |
| `heat m n` | Letters that also go into `<name>-heat.png` |
| `mask glow d e` | Letters that also go into `<name>-glow.png` (any layer name works) |
| `base 1`, `ref duo hail arc` | Preview only: draw it on a vanilla turret base, and show vanilla sprites beside it |
| `grid` | Then one line per pixel row; `.` is transparent |

The full list of commands (team colour cells, preview-only weapons and outlines) is in the comment at the top of
`tools/PixelArt.java`. To render:

```
java -cp desktop.jar tools/PixelArt.java desktop.jar art/pixel <output folder> [preview.png] [name...]
```

It writes `<name>.png` (and its masks) into the output folder; copy them into the content's folder.

## Review sheets

| Tool | What it makes |
|---|---|
| `review.ps1` (`tools/SpriteSheet.java`) | `build\sprite-review.png`: vanilla Serpulo blocks on the top row, every ECLIPSE sprite under them |
| `tools/ArtCompare.java` | ECLIPSE sprites beside chosen vanilla ones at native size and 3x, on dark and light ground. Names are sprite file names, or `v:` plus a vanilla atlas region (`v:graphite-press`); `\|` starts a new row |
| `sheet.ps1` | Every item, liquid, block and unit with its name on one picture, for the Workshop page |
| `tools/IconGen.java` | The mod icon (`assets/icon.png`), 64x64 pixel art scaled 4x |
| `tools/CoverArt.java` | The Workshop cover (`assets/preview.png`) from a night screenshot and the logo |

## Sounds

ECLIPSE mostly uses the game's own sounds:

- Machines get a looping working sound by their `kind` (see [Machines](machines.md#kinds-of-work)). The Machine sounds
  setting scales their volume.
- Turrets and units set `shootSound` and the like from the game's `Sounds`, as vanilla content does.

The mod's own sounds are in `assets/sounds/`; so far only `milestone.ogg`, the milestone chime. To add one:

1. Put an `.ogg` file in `assets/sounds/` (`.mp3` also works).
2. Load it in `loadContent()` with `Vars.tree.loadSound("<name>")`, as `Milestones.loadSound()` does. On a server it
   returns a silent sound.
3. Play it with `sound.play()`, or `sound.at(x, y)` for a sound in the world.

> [!WARNING]
> Don't load sounds in the mod's constructor: the game adds the mod's files to its file tree only after the
> constructor runs, so the file isn't found yet.

Keep new sounds about as loud as the game's interface sounds: its notification sound peaks around -11 dB, and the
milestone chime at -10 dB.

---

<sub>[← Wiki and texts](wiki-and-texts.md) &nbsp;·&nbsp; [All pages](README.md) &nbsp;·&nbsp; [Drawing sprites →](drawing-sprites.md)</sub>

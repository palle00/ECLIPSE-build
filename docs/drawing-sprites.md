<sub>[ECLIPSE developer docs](README.md) › Systems and interface</sub>

# Drawing sprites

How to draw sprites that look like the game's own: the rules for blocks, machines, turrets, units and items, measured
from vanilla's sprites, and the tools that draw and check them. Where the files go and which layers the game reads is in
[Sprites and sounds](sprites-and-sounds.md).

**Study** `art/drafts/vanilla.py` &nbsp;·&nbsp; **Draw blocks** `art/drafts/shapelib.py` &nbsp;·&nbsp; **Draw turrets,
units, items** `tools/PixelArt.java` with the `art/drafts` libraries &nbsp;·&nbsp; **Compare** `tools/ArtCompare.java`

**On this page:** [How to work](#how-to-work) · [Rules for every sprite](#rules-for-every-sprite) ·
[Team colour](#team-colour) · [Blocks and machines](#blocks-and-machines) · [Turrets](#turrets) · [Units](#units) ·
[Items and liquids](#items-and-liquids) · [Drawing blocks with shapelib](#drawing-blocks-with-shapelib) ·
[Worked example: the cores](#worked-example-the-cores) · [Checklist](#checklist)

## How to work

1. **Pick the vanilla references.** Take vanilla sprites of the same kind and size, plus whatever the new sprite
   stands next to in the tech tree: a core that comes after the Nucleus is judged beside the Nucleus.
2. **Pull them out and read them.** `art/drafts/vanilla.py` reads the game's packed atlas (from the Steam install, or
   the jar named by `MINDUSTRY_JAR`):

   ```
   cd art/drafts
   python vanilla.py list "^core-"                     # region names and sizes
   python vanilla.py sheet refs.png 3 core-foundation core-nucleus "|" kiln separator
   python vanilla.py palette core-nucleus               # its colours, in % of its pixels
   python vanilla.py map core-nucleus 0 0 80 40         # one letter per colour per pixel
   python vanilla.py extract refs core-nucleus core-nucleus-team
   ```

   The letter map shows what a picture hides: how wide the grooves are, where a part changes tone, which edges are
   blended. Read one before drawing a kind of sprite for the first time.
3. **Draw it.** Blocks and machines with [shapelib](#drawing-blocks-with-shapelib); turrets, units and items as letter
   grids for `tools/PixelArt.java` (see [Pixel art sources](sprites-and-sounds.md#pixel-art-sources)).
4. **Compare.** Put it beside the references at native size and at 2-3x, with team colours applied: `shapelib.preview`
   with `vanilla_sprite(...)`, or `tools/ArtCompare.java` with `v:` names. Judge it at native size first; that is how
   players see it.
5. **Look at it in the game.** Copy the PNGs into the content's folder, run `build.ps1 -Install`, and place it on a
   sandbox map next to the vanilla block you compared with, for two teams.

> [!WARNING]
> Draw from the references, not from an idea of how game art looks. Sprites made from "sci-fi metal" (black outlines,
> many thin panels, dark plates) look foreign next to vanilla even when they are tidy. The cores took two failed tries
> that way before they were redrawn from the real Shard, Foundation and Nucleus.

## Rules for every sprite

### Size

32 pixels per tile: 32, 64, 96, 128, 160, 192, 224 for 1x1 up to 7x7. Turret and unit parts can be any size.

### Colours

Every Serpulo block is drawn in three grays, plus a few accent colours:

| Colour | Use |
|---|---|
| `b0b9c0` | Lit faces |
| `989aa4` | Grooves between parts, holes, flat surfaces at the base level |
| `6e7080` | Shaded faces |
| `4a4b53` | Recesses: the pit under a drill's rotor, router and sorter bodies, reactor pits |
| `565666` | Tank floors (`-bottom` layers), and the outline the game draws round units |

In vanilla's blocks 85 to 95% of the pixels are these grays and the block's accent colours (the cores: 95%). The rest
are blends on diagonal and round edges (`adb6bc`, `9a9da7`, `9395a0`, `727484`).

No outlines drawn into a block or an item, and nothing darker than `3c3837` (the graphite press's plates); the usual
darkest tone is `4a4b53`. Parts are told apart by grooves of `989aa4`, 2 to 4 pixels wide. The game outlines turrets
and units itself (see [Turrets](#turrets) and [Units](#units)).

### Light

The light comes from the top-right.

| Kind | Lit | Shaded |
|---|---|---|
| Blocks, machines, walls, items | Slopes and edges that face up and right | Slopes and edges that face down and left |
| Turrets | Each part's right half | Its left half; a part on the centre line splits there |
| Units | The top and outer rim of each plate | The bottom and inner rim; left and right are exact mirrors |

On a block:

- The frame is a bevel: its top and right faces are lit, its left and bottom faces shaded. Where they meet, at the
  top-left and bottom-right corners, a 1-2 px groove-gray seam runs along the diagonal.
- Rings, plates, team bands and ports change from lit to shaded on that same diagonal, from the top-left corner to the
  bottom-right one. The kiln's top and right ports are light copper, its left and bottom ones dark.
- Recesses are lit the other way round: the wall on their top and right side is shaded, the wall on their bottom and
  left side lit. See the graphite press's die, the separator's bowl, the laser drill's pit.
- Flat surfaces are mid gray at the base level and light gray where raised (turret bases, the vault). The cores go
  further and shade their whole plate by the diagonal.
- Small raised gray parts (lugs, bolts) are light all over, set off by a groove.

### Shapes

- Few, bold shapes: octagons, pills with round ends, circles, chamfered corners. Team and accent bands on a 5x5 block
  are 12-16 px wide.
- Nothing thinner than 2 px, except a glint or a bolt.
- Blocks are usually symmetric in shape (left and right, top and bottom, often across the diagonals too), but never
  in light: the light above still applies.
- Diagonal and round edges get 1-2 px of blended colour; straight edges stay hard. Layers drawn over the block
  (rotators, tops, glow masks) soften their edges with alpha instead.

### Detail grows with size

A bigger block gets more parts, never thinner ones:

| Size | Frame face | What vanilla puts on it |
|---|---|---|
| 1x1 | 4 px | One feature: a port, a light, a window |
| 2x2 | 4 px | A centre part and ports on the edges |
| 3x3, 4x4 | 8 px | Corner pads or bolts, rims, a moving part |
| 5x5 and up | 12-16 px | Rings, corner lugs, slotted clamps, a layered hatch |

The frame face is the bevel round the block: lit on top and right, shaded on the left and bottom, with a groove inside.

### Accent ramps

An accent shows what a machine handles, where it goes in or out: ports at the edge midpoints, crossing the frame. The
light tone goes on lit faces, the dark tone on shaded faces, the mid tone where the part dips into a groove.

| Ramp | Light | Mid | Dark | Vanilla uses it on |
|---|---|---|---|---|
| Heat | `fdb380` | `ea8878` | `bc5452` | Separator, melter, thermal generator, blast drill |
| Power | `ffe08f` | `f8c166` | `de9458` | Batteries, generators, surge tower (power nodes: `fbd267`) |
| Water, cryofluid | `88a4ff` | `6f80e8` | `5757c0` | Pumps, tanks, cryofluid mixer, with `ffffff` highlights |
| Thorium, spores | `bf92f8` | `8a73c6` | `665c9f` | Laser drill, RTG and thorium reactor, spore press |
| Plastanium, oil | `edf2a8` | `cbd87e` | `9cb664` | Plastanium compressor, coal centrifuge, oil extractor |
| Mending | `84f490` | | `62ae7e` | Mender, mend projector |
| Copper | `c8a58f` | `b18768` | `8f665b` | Kiln, mechanical drill and pump |
| Surge | `f7e87e` | `e2ae6f` | `d57c64` | Surge smelter |
| Phase | `ffd27e` | `eab678` | `d4806b` | Phase weaver |
| Press metal | `646467` | `515151` | `3c3837` | The plates of the graphite press and multi-press |

`shapelib.py` has most of these as ramps (`HEAT`, `POWER`, `COOL`, `SPORE`, `PLAST`, `MEND`, `COPPER`, `SURGE`,
`PRESS`).

## Team colour

Only some content has a team-coloured layer:

| Content | Layer |
|---|---|
| Storage (container, vault), cores, shield projectors | `<name>-team.png` over the block |
| Units | `<name>-cell.png` |
| Turrets, machines, everything else | None |

The layer uses exactly three colours, and the game swaps them for the team's own:

| In the layer | Sharded | Crux | Malis | Use |
|---|---|---|---|---|
| `ffffff` | `ffd37f` | `fc8e6c` | `c7a4f5` | Team parts on the lit side |
| `dcc6c6` | `eab678` | `f25555` | `896fd6` | Where a team part dips into a groove or a lower layer |
| `9d7f7f` | `d4816b` | `a04553` | `504cba` | Team parts on the shaded side |

The swap only touches those exact colours at full opacity (`dbc5c5` and `9e8080` also pass). Any other pixel in the
layer, including a half-transparent edge, is drawn as it is and shows up white or pink on an enemy's core. So team
edges are never blended. Teams without a palette (derelict, green, blue) get the whole layer tinted with their colour
instead. Under the team layer the block sprite can hold anything, since it never shows.

The mid tone is what gives vanilla's team parts depth: a band is white or `9d7f7f` on top, and `dcc6c6` where it sinks
into the frame's groove or steps down a level.

![The two files of Core: Bastion and what the game makes of them](images/sprite-core-layers.png)

A unit's cell is white with `dcc6c6` shading; the game tints it with the team colour.

## Blocks and machines

<img src="images/sprite-core-anatomy.png" width="300" align="right" alt="Core: Bastion with its parts numbered">

**The body.** A frame face round the edge (see [Detail grows with size](#detail-grows-with-size)), a groove inside it,
and a plate inside that. On anything 2x2 or bigger, the plate carries a raised centre part: an octagon, a ring, a hatch.

**Ports.** Pills or tabs at the edge midpoints in the accent of what flows through them, crossing the frame and turning
the accent's mid tone where they pass its groove. The kiln has copper ports; the separator and pyratite mixer have heat
ports.

**Moving parts** are full-size layers on a transparent canvas, drawn with the same diagonal light: `-rotator` (drills,
pulverizer), `-spinner`, `-top` caps. Under a rotor the block has a pit of `4a4b53`; in a drill that is half the sprite. ECLIPSE
also animates `-press` and named parts; see [Machines › Animations](machines.md#animations).

**Windows and tanks.** The window is a hole in the block sprite. Under it is a `-bottom` layer (vanilla's tank floor is
flat `565666`), and the game draws the liquid between the two. White glare stripes cross the hole from top-left to
bottom-right, 6 px wide with 6 px gaps. A `-liquid` layer is a white mask that the game tints with the liquid's colour
(pumps, steam generator).

**Glow and heat** layers (`-glow`, `-heat`) are white masks that the game tints and fades in and out, with soft edges.
A few glows are drawn in their own colour instead, like the mender's green `-top`.

**Walls** have no grays at all: a three-tone ramp of the material, with the same diagonal split, a bevel and a plate.

| Wall | Light | Mid | Dark |
|---|---|---|---|
| Copper | `c8a58f` | `b18768` | `8f665b` |
| Titanium | `8aa3f4` | `6874c4` | `5757c0` |
| Plastanium | `edf2a8` | `cbd87e` | `9cb664` |
| Thorium | `9c88c3` | `8075a5` | `676486` |
| Phase | `efe4c9` | `efc998` | `e2a880` |
| Surge | `f2e878` | `e8d074` | `d89f6b` |

**Logistics** blocks sit low: junctions, routers, sorters and bridges are mostly `6e7080`, `4a4b53` and `989aa4`, darker
than machines.

**Storage and cores** are gray with a team layer. The cores are the [worked example](#worked-example-the-cores).

## Turrets

- They point up and stand on a plain gray base (`block-1` to `block-4`) that the game draws under them, so don't draw
  a base.
- Each part is dark on its left half and lit on its right half, in pairs of one material:

  | Material | Dark | Lit |
  |---|---|---|
  | Copper | `8f665b` | `c8a58f` |
  | Dark metal | `4d4e58` | `7b7b7b` |
  | Titanium | `6874c4` | `8aa3f4` |
  | White metal | `c0c3d4` | `f4f4f4` |
  | Heat | `d96b68` | `fdb380` |
  | Surge | `d89f6b` | `f2e878` |
  | Meltdown, spectre | `ec7458` | `ff9c5a` |

- A spine down the middle, chevron plates pointing forward, accent stripes. Parts that move (`-barrel`, `-side-l`,
  `-side-r`, `-mid`) are separate sprites that the turret's drawer moves.
- The game outlines every part with 4 px of `404049` and fills the gaps between parts with it. Leave at least 4 px
  empty at the canvas edge, or the outline is cut off.
- `-heat` is a white mask of the parts that glow after firing; its edges are mostly soft.

`tools/PixelArt.java`'s `mirror` mode gives the turret light: draw the left half, and the right half is mirrored with
dark and light swapped. `base N` previews it on the vanilla base with the game's outline. Helpers: `turretlib.py`,
`draft.py`, `turret_preview.py`.

## Units

- They point up, and left and right are exact mirrors, light included. Each armour plate has a light top and outer
  rim and a dark bottom and inner rim.
- Block grays plus one accent for the unit's power core: `ffa664` / `d06b53` for attack units, `84f490` / `62ae7e`
  for support units, `bf92f8` / `665c9f` for crawler-type units.
- The cell (`-cell`) is a few small pieces in `ffffff` and `dcc6c6`.
- The game adds a 3 px `565666` outline and makes the wrecks, so draw neither, and leave 3 px of margin.

Legs, bases and rotors are separate sprites; see [Units and factions › Sprites](units-and-factions.md#sprites).
Helper: `unitlib.py` (`panel()` draws a plate with its rims).

## Items and liquids

- Items are 32x32: one bold shape filling most of the icon (metals as an ingot lying at 45 degrees, minerals as
  chunks, crystals, fabric), in a three- to five-tone ramp of the item's colour, lit on its top and right edges, dark
  on its bottom and left edges, with no outline. Copper is `eac1a8` / `d89d73` / `b8705c`; titanium `a4b8fa` / `909fe6`
  / `7575c8`.
- Liquids are a drop, a blob or a splash in the liquid's ramp with a highlight; gases are a swirl. Helpers:
  `itemlib.py`, `fluids.py`.

> [!NOTE]
> `itemlib.py` lights the top and left rim of an icon (the current icons were drawn that way); vanilla's items are lit
> on the top and right. Likewise `blocklib.py` and `smalllib.py` draw grooves in `757887` and `5c5e6c`, darker than
> vanilla's `989aa4`.

## Drawing blocks with shapelib

`art/drafts/shapelib.py` draws a block from shapes and applies the rules above: the diagonal light, grooves round
parts, blended diagonal edges, and a team layer in the exact three colours. The cores were drawn with it. It only does
block light, so turrets and units stay with `PixelArt.java`.

**Shapes** are distance fields in sprite pixels: `circle`, `box` (with corner radius), `octagon`, `diamond`, `segment`.
Combine them with `np.minimum` (union) and `np.maximum(a, -b)` (a minus b). Their coordinates are folded so one shape
repeats symmetrically:

| Coordinates | A shape at `(u, v)` appears | Use it for |
|---|---|---|
| `U`, `V` (default) | Up to 8 times: once per side when it sits on an axis (`v == 0`), once per corner when it sits on a diagonal (`u == v`) | Most parts of a symmetric block |
| `AX`, `AY` | 4 times: mirrored left/right and up/down | Parts only on two opposite sides |
| `DU`, `DV` | 8 times, measured along the diagonals | Lugs and arms in the corners |
| `X`, `Y` | Once, in plain pixel coordinates | Anything one-sided |

Pass other coordinates as `U=..., V=...` to a shape.

**Materials** are a ramp and a role, such as `GRAY.FACE` or `TEAM.GROOVE`:

| Role | Colour |
|---|---|
| `FACE` | Light on the lit side, dark on the shaded side |
| `GROOVE` | Mid tone |
| `LIGHT`, `DARK` | Always light, always dark |
| `DEEP` | The recess tone (`4a4b53` for gray) |
| `STEP` | Light on the lit side, mid on the shaded side: a low raised plate |

`TEAM` parts go to the team layer, `WHITE` is for glow masks and glare, `EMPTY` is transparent.

**Painting:**

| Call | Does |
|---|---|
| `paint(shape, material)` | Fills the shape |
| `part(shape, material, groove=2)` | Fills it with a groove round it, the usual way to add a part |
| `recolor(region, [materials], material)` | Changes materials inside a region: a strap across a band, team parts dipping into a groove |
| `frame(face, groove)` | The bevelled frame and its seams; returns the groove's region |
| `window(shape)` | A hole with glare stripes |
| `glint(region, [materials])` | A white line along the light split |
| `Sprite(n, empty=True)` | A transparent canvas, for `-rotator`, `-top` and mask layers |
| `save(name, folder)` | Writes `name.png` and `name-team.png`, and prints what `check()` finds wrong |

A 3x3 machine with water ports on two sides, heat ports on the other two, and a rotor:

```python
import sys
from shapelib import *
out = sys.argv[1]

s = Sprite(96)
rim = s.frame(8, 3)
s.part(s.circle(34, 34, 6), GRAY.LIGHT, 2)                      # bolted pads in the corners
s.paint(s.circle(34, 34, 2.2), GRAY.GROOVE)
s.part(s.box(42, 0, 10, 9, 5, U=s.AX, V=s.AY), COOL.FACE)       # water in, left and right
s.part(s.box(42, 0, 10, 9, 5, U=s.AY, V=s.AX), HEAT.FACE)       # heat in, top and bottom
s.recolor(rim, [COOL.FACE], COOL.GROOVE)                        # ports dip into the frame's groove
s.recolor(rim, [HEAT.FACE], HEAT.GROOVE)
s.part(s.octagon(28), GRAY.STEP)
s.part(s.circle(0, 0, 17), GRAY.DEEP, 2)                        # the pit the rotor turns in
s.save("my-mixer", out)

r = Sprite(96, empty=True)                                      # -rotator, turned by the game while it works
r.part(r.box(8, 0, 9, 4, 4), GRAY.FACE, 1.5)
r.part(r.circle(0, 0, 5), GRAY.LIGHT, 1.5)
r.save("my-mixer-rotator", out)

g = Sprite(96, empty=True)                                      # -glow, a white mask the game tints and pulses
g.paint(g.box(42, 0, 6, 5, 3, U=g.AY, V=g.AX), WHITE.FACE)
g.save("my-mixer-glow", out)
```

Save it in `art/drafts` (it imports `shapelib` from there), run `python my_mixer.py out`, and look at the result with
`composite()` and `preview()`. Work in small steps: add a part, render, look at it at 3x beside a vanilla reference,
adjust.

## Worked example: the cores

Core: Bastion (6x6) and Core: Citadel (7x7) come after vanilla's Nucleus, so they keep the parts every Serpulo core
has and add more of them. In the picture at the top of [Blocks and machines](#blocks-and-machines):

1. **Frame**: a 12 px bevelled face, lit on top and right and shaded on the left and bottom, a 4 px groove inside it,
   and the seams at the top-left and bottom-right corners: `s.frame(12, 4)`.
2. **Vents**: groove-gray slits on the frame faces.
3. **Corner lugs**: raised and always light gray, with four lobes, a socket and four bolts. Every vanilla core has gray
   lugs in its corners.
4. **Side bands**: team bands from the ring out over the frame. They turn mid tone in the frame's groove and have a
   mid-tone strap where they leave the ring.
5. **Clamps**: a rounded pill over each edge with a slot, a pin hole and a bolt, after the Nucleus's slotted pills.
6. **Ring**: raised plates with a lower inner step in the mid tone, grooves at the octagon's corners and rivets on the
   diagonal plates. Mid-tone arms run under the lugs.
7. **Hatch**: a split team octagon with notches, a lower step, a raised gray seat and the capsule glint in the middle,
   with a white glint along the light split. Every Serpulo core has the capsule.

The Citadel adds a diamond ring that runs under the octagon ring, wedges pointing at the clamps, and clamps with two
slots.

They were made by reading the Nucleus's letter map (`python vanilla.py map core-nucleus`), keeping its parts but
drawing new shapes for them, then comparing at native size and at 2x beside the Foundation and the Nucleus with three
teams' colours. To rebuild them:

```
cd art/drafts
python cores.py out --preview
```

That writes the four PNGs and `out/preview.png`, the new cores beside vanilla's. Copy the PNGs into
`src/eclipse/content/cores/coreupgrades/`.

## Checklist

- [ ] Compared at native size beside vanilla sprites of the same kind and size, and beside its neighbours in the tech
      tree.
- [ ] Lit from the top-right: on blocks and items the slopes facing up and right are light (recesses the other way
      round); on turrets each part's right half.
- [ ] No drawn outlines; parts are separated by `989aa4` grooves, and nothing is darker than `3c3837`.
- [ ] Most of its pixels (85 to 95%) in the grays and ramps above (`check()` warns below 80%).
- [ ] Turrets keep 4 px and units 3 px of empty margin for the game's outline.
- [ ] Team pixels are exactly `ffffff`, `dcc6c6` or `9d7f7f` at full opacity, with no blended edges.
- [ ] Nothing thinner than 2 px that should read at native size.
- [ ] No leftover layers from an older design: a `-glow` or `-top` that no longer fits keeps drawing over the new
      sprite.
- [ ] Seen in the game, for two teams.

---

<sub>[← Sprites and sounds](sprites-and-sounds.md) &nbsp;·&nbsp; [All pages](README.md)</sub>

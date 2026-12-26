<sub>[ECLIPSE developer docs](README.md) › Content</sub>

# Machines

<img src="../src/eclipse/content/machines/gearpress/gear-press.png" height="64" alt="Gear Press">&nbsp;
<img src="../src/eclipse/content/machines/lathe/lathe.png" height="64" alt="Lathe">&nbsp;
<img src="../src/eclipse/content/machines/blastfurnace/blast-furnace.png" height="64" alt="Blast Furnace">

Production machines: anything that makes, processes or generates something. Most ECLIPSE machines are universal, so
one Gear Press makes every gear and one Assembler every part, and every one gets a working sound, light and animation
from its kind of work.

**Code** `src/eclipse/content/machines/` &nbsp;·&nbsp; **Base class** `Machine` &nbsp;·&nbsp; **Shared** `RecipeCrafter`,
`Recipe`, `ChemicalReactor`, `Chemistry`, `Polish`, `Animations`, `Biomes`

**On this page:** [A complete machine](#a-complete-machine) · [Kinds of work](#kinds-of-work) ·
[Fixed or universal](#fixed-or-universal) · [Recipes](#recipes) · [Heat](#heat) ·
[Catalysts, pressure and waste](#catalysts-pressure-and-waste) · [Why a machine stopped](#why-a-machine-stopped) ·
[Animations](#animations) · [Floors](#floors)

## A complete machine

```
src/eclipse/content/machines/wiredrawer/
├── WireDrawer.java          block, texts, Codex page, kind, research and menu place
├── wire-drawer.png          its sprite
└── wire-drawer-glow.png     optional layers (see Animations)
```

A Wire Drawer that pulls copper wire from copper plates:

```java
package eclipse.content.machines.wiredrawer;

import eclipse.content.machines.*;
import eclipse.content.machines.Polish.*;
import eclipse.content.machines.extruder.*;
import mindustry.content.*;
import mindustry.ctype.*;
import mindustry.type.*;
import mindustry.world.*;
import mindustry.world.blocks.production.*;

import static eclipse.content.materials.copper.Copper.*;
import static mindustry.type.ItemStack.*;

public class WireDrawer extends Machine{
    public static Block wireDrawer;

    public WireDrawer(){
        name = "Wire Drawer";
        description = "Pulls copper plates through a die into copper wire.";
        kind = Kind.press;
        wiki = """
            Draws copper wire from copper plates, two wires per plate. Faster than the Extruder for wire alone.

            !tip Feed it from the Metal Press|One Metal Press makes enough plates for two Wire Drawers.
            """;
    }

    @Override
    public Block create(){
        return wireDrawer = new GenericCrafter("wire-drawer"){{
            requirements(Category.crafting, with(Items.copper, 60, Items.lead, 40, copperGear, 10));
            size = 2;
            craftTime = 40f;
            consumeItem(copperPlate, 1);
            consumePower(0.5f);
            outputItem = new ItemStack(copperWire, 2);
        }};
    }

    @Override
    public UnlockableContent researchAfter(){
        return Extruder.extruder;
    }

    @Override
    public Content menuAfter(){
        return Extruder.extruder;
    }
}
```

Besides what every definition has (see [Adding content](adding-content.md)), a machine sets:

| Field | What it is |
|---|---|
| `kind` | The kind of work: sets the working sound, light and effects. Required; loading stops without it. |
| `rotorSpeed` | Only if the `-rotator` sprite should turn slower than the default (for example `0.6f`). |

A universal machine with `powered = false` runs without power: its recipes are tier 0 (`recipe(0, ...)`) and it has no
overclock. With `feedsFromCore = true` it takes its inputs out of a core it touches, and its products go back in. Only
the Stamp Mill, the first machine of a game, does either: it is also free, so a game that starts with an empty core
(Erekir's first sector) can refine what reaches the core.

Recipes can also come from a registry: `generate = self -> {...}` runs when the block initializes, after every mod has
loaded its content. The Stamp Mill and Ore Crusher make one recipe per declared mineral this way (see
[Ores and minerals](ores-and-minerals.md)), so a new ore, from ECLIPSE or another mod, needs no recipe written there. The Plasma Torch makes one per
waste and spent catalyst marked with `Chemistry.markWaste`, the same way.

## Kinds of work

`Polish.load()` gives every ECLIPSE machine, by its `kind`:

- a looping working sound, played only while it works;
- a light on dark maps that follows how warmed up it is;
- an effect in the product's colour when a batch finishes, and a light running effect.

A sound or effect the machine set itself is kept.

| Kind | Sound | For |
|---|---|---|
| `furnace` | `loopSmelter` | Smelters, kilns, anything with flame |
| `electric` | `loopElectricHum` | Electrolysis, electric heating |
| `chemical` | `loopSpray` | Reactors and plants that mix liquids |
| `steam` | `loopSteam` | Boilers, steam turbines, cooling towers |
| `combustion` | `loopCombustion` | Engines and turbines that burn fuel |
| `reactor` | `loopThoriumReactor` | Fission, breeder and fusion reactors |
| `cryo` | `loopHum` | Freezers and condensers |
| `press` | `loopMachine` | Presses, extruders, lathes |
| `grind` | `loopGrind` | Crushers and mills |
| `electronics` | `loopCircuit` | Chip and circuit fabrication |
| `bio` | `loopBio` | Cultivators, fermenters, digesters |
| `assembler` | `loopTech` | Assemblers and module assemblers |

A machine that belongs to chemistry (acids, gases, oil, water, waste) also sets `chemistry = true`, which puts it on the
build menu's Chemistry tab instead of Crafting. That is separate from its `kind`: the Electrolyzer hums like the other
`electric` machines.

The Machine sounds setting scales the volume of these sounds (`EclipseSettings.apply()`).

## Fixed or universal

| | Fixed machine | Universal machine |
|---|---|---|
| Makes | One thing | Whatever the player picks |
| Block class | Any vanilla crafter: `GenericCrafter`, `HeatCrafter` (needs heat), `AttributeCrafter` (faster on some floors), `Separator` (a random output), or ECLIPSE's `ChemicalReactor` (catalyst and pressure) | `RecipeCrafter`, with one `recipe(...)` line per recipe |
| Power | Whatever it consumes | Set by each recipe's tier |
| Examples | Steam Turbine, Steam Cracker | Gear Press, Assembler, Electrolyzer |

## Recipes

```java
return wireDrawer = new RecipeCrafter("wire-drawer"){{
    requirements(Category.crafting, with(Items.copper, 60, Items.lead, 40, copperGear, 10));
    size = 2;
    //recipe(power tier 1-5, ticks per craft, inputs, outputs)
    recipe(1, 40f, with(copperPlate, 1), with(copperWire, 2));
    recipe(2, 60f, with(aluminiumPlate, 1), with(aluminiumWire, 2));
}};
```

> [!IMPORTANT]
> Each recipe is named by its first output, so two recipes of one machine can't share a first output. A recipe with
> only liquid outputs passes `ItemStack.empty` and is named by its first liquid output. When two recipes must share
> one, `.named(...)` names one by something else.

Optional parts, chained after `recipe(...)`:

| Add | Meaning |
|---|---|
| `.liquidsIn(acid, 2f / 60f)` | Liquid inputs, per tick, as liquid/amount pairs. |
| `.liquidsOut(waste, 1f / 60f)` | Liquid outputs, per tick. |
| `.sides(1, 3)` | Each liquid output leaves from a fixed side, in output order: 0 front, 1 left, 2 back, 3 right, relative to the machine's rotation. Conduits are drawn joined to the chosen recipe's sides only. |
| `.vented()` | The liquid outputs are exhaust: vented when nothing takes them, so they never stop the machine. |
| `.vented(hydrogenSulfide)` | Only these outputs vent; the others still stop the machine when full. A toxic gas that vents shows leak feedback. |
| `.heat(8f)` | Needs that much heat from adjacent heaters; stops below it. |
| `.heat(10f, 2f)` | Heat scales the speed instead, as a vanilla heat crafter: half speed at 5 heat, double at 20 (the cap). The Steam Cracker's ethylene recipe keeps its 1.1 behaviour this way. |
| `.heatOut(4f)` | Gives that much heat out of the machine's front while it runs, like a heater. Unused heat is lost; it never stops the machine. Can't be combined with `.heat()`. |
| `.catalyst(platinum, 60)` | Needs one platinum in the machine, used up every 60 crafts. |
| `.catalyst(platinum, 60, spentPlatinum)` | The same, and the worn-out catalyst leaves the machine as spent platinum. |
| `.filter(ironOxide, 30, 1.5f)` | Optional: while iron oxide is in the machine the recipe runs 1.5x as fast, using one every 30 crafts. Without it, normal speed. |
| `.pressure(0.8f)` | Builds up 80% pressure with power before it runs; loses it slowly while idle. |
| `.named(cooperite)` | Names the recipe by other content (usually its input) when two recipes share a first output: the Platinum Refinery dissolves three ores into the same acid. |
| `.erekir()` | Made from Erekir's own materials (beryllium, oxide, ozone): offered only on Erekir. Its product must have another recipe for the other planets (a test checks it); a machine already set to it keeps running it. |

> [!WARNING]
> A full liquid output stops the machine, unless the recipe is `.vented()` or vents that output. Every waste liquid needs
> somewhere to go.

### Moving a recipe to another machine

When an update moves a recipe (the Chemical Reactor's gas recipes went to the Absorption Tower), note it in the old
machine's `create()`: `moved(nitricAcid, "eclipse-absorption-tower")`, with the new machine's full name (looked up
when needed, so it doesn't matter which definition loads first).

When a recipe keeps its place but its product changes (Ostwald made nitric acid in 1.1 and nitrogen dioxide since
1.2), keep old configurations working with `alias(nitricAcid, recipe(...))`: a configuration naming the old product finds
the recipe. A save or schematic that still
names the recipe on the old machine then clears it there, and the status line says "This recipe moved to the Absorption
Tower". A recipe keeps its name (its product, or its `.named(...)` content) when it moves, so schematics re-pointed at
the new machine still find it.

A recipe appears in the recipe menu once all its ingredients are unlocked (always, outside the campaign).

### Power tiers and overclocking

<table>
<tr><th>Power tiers</th><th>Overclocking</th></tr>
<tr><td>

| Tier | Power/s | Per tick |
|:-:|--:|--:|
| I | 30 | 0.5 |
| II | 120 | 2 |
| III | 480 | 8 |
| IV | 1,920 | 32 |
| V | 7,680 | 128 |

</td><td>

| Level | Speed | Power |
|:-:|:-:|--:|
| 0 | x1 | x1 |
| I | x2 | x5 |
| II | x4 | x30 |
| III | x8 | x200 |

</td></tr>
</table>

Every recipe has a tier, and the tier sets its power draw (`RecipeCrafter.tierPower`). A machine runs only while its
grid covers that draw in full (`minSatisfaction`, 0.999). Below it, the machine stops instead of slowing down, and its
status says "Underpowered".

The player sets an overclock level next to the recipe. Each level doubles the speed for a steeply rising power cost
(`overclockSpeed`, `overclockPower`): a tier V recipe at level III wants about 1.5 million power/s.

### Automatic recipes

> [!TIP]
> `autoSelect = true;` makes a machine with no recipe chosen accept every recipe's inputs and run whichever recipe its
> inputs complete, in turn, so a mixed belt never jams it. The Vacuum Freezer uses it to cool any hot metal that
> arrives. A recipe the player picks still overrides it.

### How the choice is stored

A universal machine's configuration is `"level:product"`, for example `"2:eclipse-titanium-gear"` (`"0:"` for none);
see `RecipeCrafter.configOf`. Schematics, copy and paste and logic all use it. Because a recipe is stored by its
product rather than its place in the list, new recipes can go anywhere in the list. Older configurations stored as a
number (the recipe's index) still load.

A logic processor sets the recipe with `control config` and the product item, or with `econtrol recipe`
(see [Logic](logic.md)).

## Heat

Heat comes from heaters, geothermal taps, reactors and heat exchangers next to the machine, like vanilla Erekir heat. A
fixed machine that needs heat is a `HeatCrafter`; a universal machine's recipe uses `.heat(amount)`.
`MachineIO.needsHeat(block)` answers both; module compatibility, the logic `heat` field and the placement hints use it.

## Catalysts, pressure and waste

The shared mechanics are in `Chemistry`, used by `ChemicalReactor` (fixed machines) and by `RecipeCrafter` recipes:

| Mechanic | How it works | Module that helps |
|---|---|---|
| Catalyst | An item that must be in the machine, used up once every `craftsPerCatalyst` crafts. Counted, never random, so the server and clients agree. | Catalyst Optimizer: lasts longer |
| Pressure | Built up with power while the machine wants to run (`pressurizeSpeed`, 1/300 per tick), lost while idle (`depressurizeSpeed`, 1/600). | Pressure Stabilizer: faster both ways |
| Waste | A full waste output stops the machine. | Waste Recovery: turns part of the waste back into the acid the machine consumes |
| Spent catalyst | A catalyst named with a spent item becomes that item when it wears out. It stays in the machine (up to its item capacity; more is thrown away) for an unloader to take out and regenerate or recycle. It is never dumped with the products, so it can't jam a product belt. A Catalyst Bank next to the machine takes it out, and keeps the machine stocked with its catalyst and filter. | |
| Filter | An optional item that speeds a recipe up while it lasts. | |
| Heat output | `heatOut` recipes are heat sources for Heat Exchangers, Thermal Storage and boilers; the logic `heat` field reads it. | Thermal Recovery: power from the heat |
| Discharge | `.discharge()` on a recipe that throws something away (flaring, neutralizing waste); vented outputs that overflow count by themselves. Either resets the zero-discharge milestone (`systems/ZeroDischarge.java`). | Flare Stack |
| Crucible | `crucible = iridium; crucibleHeat = 2f;` on a `RecipeCrafter`: while the item is in the machine its heated recipes need that much less heat; one wears out every `craftsPerCrucible` heated crafts. | |
| Cryogen | `consume(new ConsumeCryogen(liquidNitrogen, amount))` on a fixed machine (and liquid nitrogen in any recipe): a coupled Superconducting Busbar removes the need. | Superconducting Busbar |
| Leaks | `Chemistry.markToxic(gas)` marks a gas; when a machine vents it, coloured puffs rise and the status says "Venting …". The Leak sound setting adds a quiet hiss. | |
| Recovery | `Chemistry.markWaste(...)` marks wastes and spent catalysts. A recipe that takes one (and isn't `.discharge()`) recovers: the production panel shows what it makes as Recovered. | |

`ChemicalReactor` fields for a fixed machine: `catalyst`, `craftsPerCatalyst` (10), `catalystOptional` with
`catalystBoost` (runs without the catalyst, faster with it), and `pressureRequired` (0 turns pressure off).

Acids and other corrosive liquids eat ordinary liquid blocks; see [Game systems](systems.md#corrosion).

### What a machine makes and uses

`MachineIO.jobs(block)` is the one answer to "what does this block take and make": one job per recipe of a universal
machine, the fixed one of any other crafter or generator, none for other blocks. The production panel, recipe chains,
the Codex's recipe cards and build examples, placement hints and module compatibility all read it. A universal machine
lists its own jobs (`RecipeCrafter.jobs`, from `MachineIO.Jobs`), and `Recipe.of(job)` gives a job's recipe back. A new
kind of fixed crafter only needs teaching to `MachineIO.read`.

## Why a machine stopped

`MachineStatus` puts a status line on every ECLIPSE crafter ("Stopped: Acidic Waste has nowhere to go", "No heat (needs
10)"). It checks in the order a player should fix things:

```mermaid
flowchart TD
    A{"Recipe chosen?"} -- no --> N["No recipe"]
    A -- yes --> B{"Outputs have<br/>somewhere to go?"}
    B -- no --> O["Output full"]
    B -- yes --> C{"All inputs there?"}
    C -- no --> M["Missing input"]
    C -- yes --> D{"Catalyst, pressure,<br/>heat and full power?"}
    D -- no --> P["No catalyst / pressurizing /<br/>no heat / underpowered"]
    D -- yes --> W["Working"]
```

Two more lines never stop a machine: "Venting …" (a toxic gas leaks because nothing takes it) and "This recipe
moved to …". A working machine with a filter shows how many crafts it has left. The same status feeds the stall marks,
the production panel and the logic `status` field. The Machine status line setting hides the bar.

The general checks are in `MachineStatus`; what only universal machines have (no recipe, its outputs, heat, tier power,
venting) is in `RecipeBuild.blocked` and `processShort`, and the catalyst and pressure checks in `Chemistry.processShort`.

## Animations

`Animations.load()` animates every ECLIPSE crafter while it works, from sprites it finds by name:

| Sprite | What it does |
|---|---|
| `<name>-glow.png` | Pulses in the colour of what the machine makes. Crafters with their own glow colour keep it; heat-output blocks use it for their heat port. |
| `<name>-rotator.png` | Turns around the block's centre with production progress (`rotorSpeed` slows it). |
| `<name>-press.png` | A press plate seen from above: goes down and back up over the last 30% of every cycle. |

Nearly every machine goes further and acts out its job in frames: `new DrawFrames(){{ frames = 60; interval = 3f;
sine = false; }}` loops `<name>-frame0.png` to `-frame59.png` with production progress. Everything that moves is in the
frames, never in the main sprite. Empty margins may be trimmed off the frames, the same amount on opposite sides, but
not off `-frame0.png`: it is part of the build menu's icon and needs the block's full size. For more, give the block a
drawer that names it:

- `new Animations.DrawWork(frames, interval)`: the workpiece of a machine with recipes. `<name>-work0.png` and on are
  painted in light grays and take the colour of what the recipe makes. Put it under a `DrawFrames` with the same frames
  and interval; `x` and `y` shift it if it covers only a part of the block.
- `Animations.spin(suffix, speed, x, y)`: a small part (a fan, a spool) spinning at an offset from the centre.
- `new Animations.DrawMove(suffix)`: a full-size layer that swings about a pivot and/or slides back and forth while the
  machine works (`pivotX`, `pivotY`, `swing`, `slideX`, `slideY`, `period`).
- `new Animations.DrawWarmFrames(suffix, frames, interval)`: looping frames that fade in and out with the machine, for
  what is only there while it runs (a flame, a jet, a plasma). `layer` lifts them over the neighbouring blocks.

The layers of two machines, each with one of its frames:

| Gear Press | `-work` | `-frame` | Steam Cracker | `-work` | `-frame` |
|:-:|:-:|:-:|:-:|:-:|:-:|
| <img src="../src/eclipse/content/machines/gearpress/gear-press.png" width="64" alt=""> | <img src="../src/eclipse/content/machines/gearpress/gear-press-work10.png" width="64" alt=""> | <img src="../src/eclipse/content/machines/gearpress/gear-press-frame10.png" width="64" alt=""> | <img src="../src/eclipse/content/machines/steamcracker/steam-cracker.png" width="96" alt=""> | <img src="../src/eclipse/content/machines/steamcracker/steam-cracker-work10.png" width="86" alt=""> | <img src="../src/eclipse/content/machines/steamcracker/steam-cracker-frame10.png" width="96" alt=""> |

See [Sprites and sounds](sprites-and-sounds.md) for every sprite name.

## Floors

`Biomes` ties machines to vanilla Serpulo floors, so the effects work on every map:

| Floor | Attribute | Effect |
|---|---|---|
| Hot rock, magma rock | vanilla `heat` | The Geothermal Heat Tap makes free heat |
| Ice, snow | ECLIPSE's `Biomes.cold` | The Cooling Tower and Cryogenic Condenser run faster |
| Moss, spore moss | vanilla `spores` | The Biomass Cultivator grows faster |

`Biomes.load()` runs before every definition, so blocks and planet terrain can use `cold`.

A universal machine's tap menu (recipe grid, chosen recipe, overclock, Codex link) uses `BlockMenu` to stay on screen
on phones; see [Logistics](logistics.md#block-menus).

---

<sub>[← Adding content](adding-content.md) &nbsp;·&nbsp; [All pages](README.md) &nbsp;·&nbsp; [Ores and minerals →](ores-and-minerals.md)</sub>

<sub>[ECLIPSE developer docs](README.md) › Systems and interface</sub>

# Logic

Three processor instructions for what vanilla sensors (`@heat`, `@progress`, `@config`...) don't cover. The wiki shows
on every block page what that block answers, and the in-game Logic guide has programs to paste.

**Code** `src/eclipse/logic/EclipseLogic.java` &nbsp;·&nbsp; **Guide** `assets/wiki/guides/17-logic.md`

**On this page:** [Examples](#examples) · [esensor](#esensor) · [econtrol](#econtrol) · [recipe](#recipe) ·
[How they are registered](#how-they-are-registered) · [Adding a field](#adding-a-field)

## Examples

From the Logic guide, where they are code blocks: tapping one in the game copies it, and the processor editor's Edit,
Load from Clipboard pastes it. Link the blocks to the processor first.

**Overclock only while power is spare**

```
sensor stored node1 @powerNetStored
sensor cap node1 @powerNetCapacity
op div f stored cap
op greaterThan spare f 0.8
op mul lvl spare 2
econtrol overclock assembler1 lvl 0
```

**Make gears or plates, whichever the core has less of**

```
sensor g core @eclipse-titanium-gear
sensor p core @eclipse-titanium-plate
jump 5 lessThan g p
control config press1 @eclipse-titanium-plate
end
control config press1 @eclipse-titanium-gear
```

**Light a lamp when a machine is stuck**

```
esensor bad assembler1 stalled
control enabled illuminator1 bad
```

## esensor

```
esensor result block field
```

Reads an ECLIPSE value from a block. A block that doesn't have the value gives `null` (0 when used as a number).

| Field | Blocks | Value |
|---|---|---|
| `status` | Crafters | Why it is stopped, as a number (below); 0 is working |
| `stalled` | Crafters | 1 if stopped by a problem (not just warming up), else 0 |
| `missing` | Crafters | The item or liquid it waits for or can't get rid of |
| `recipe` | Universal machines | The product of the running recipe |
| `overclock` | Universal machines | Overclock level 0-3 |
| `heat` | Heat producers, heat users, heat conductors, couplers | Heat it has or receives |
| `pressure` | Machines that use pressure | Pressure built up, 0-1 |
| `catalyst` | Machines that use a catalyst | Crafts left before the catalyst runs out |
| `charge` | Orbital Platform, World Engine | Platform charge, or World Engine build progress, 0-1 |
| `stored` | World Engine | Energy in its store |
| `stage` | World Engine | Construction stage (6 when complete) |
| `targetX`, `targetY` | Orbital Platform | Target tile, or -1 |
| `waveGround`, `waveAir`, `waveBoss`, `waveTime` | Wave Scanner (powered) | The next wave's ground units, aircraft, bosses, and seconds until it comes |
| `modules` | Augmentation couplers | Working modules |
| `filter` | Machines with a filter recipe | Crafts left on the filter in it, 0 without one |
| `spent` | Machines whose catalyst wears out to a spent one | Spent catalyst in it, waiting to be taken out |
| `leaking` | Machines that vent a toxic gas | The gas it is venting now, or `null` |
| `liquid` | Liquid Analyzer | The liquid that passed last, or `null` |

### Status numbers

| # | Status | # | Status |
|--:|---|--:|---|
| 0 | Working | 7 | Pressurizing |
| 1 | Disabled | 8 | Low heat |
| 2 | Output full | 9 | No recipe |
| 3 | No power | 10 | Waiting for inputs (automatic recipe) |
| 4 | Missing input | 11 | Underpowered |
| 5 | No catalyst | 12 | Heat short |
| 6 | No heat | 13 | Venting a toxic gas (working) |
| | | 14 | Recipe moved to another machine |
| | | 15 | Not learned (Ore Processing Complex) |

> [!IMPORTANT]
> The numbers are the order of `MachineStatus.Kind`, and players' programs compare against them. Only ever add new
> kinds at the end of the enum.

## econtrol

```
econtrol setting block value [value2]
```

Sets something on a block. Like vanilla `control`, the block must be linked to the processor.

| Setting | Blocks | Value |
|---|---|---|
| `overclock` | Universal machines | Level 0-3 |
| `recipe` | Universal machines | The product, as content (`@eclipse-titanium-gear`) |
| `target` | Orbital Platform | Target tile x, y |

Vanilla `control config` with the product also sets a universal machine's recipe.

## recipe

```
recipe result item field index
```

What the ECLIPSE machine making an item needs, or `null` when no ECLIPSE machine makes it.

| Field | Value |
|---|---|
| `machine` | The ECLIPSE machine that makes it |
| `time` | Seconds per craft at base speed |
| `amount` | Amount made per craft |
| `power` | Power per second while running |
| `tier` | Power tier 1-5 (0 for machines outside the tier system) |
| `inputs` | Number of item and liquid inputs |
| `input` | The index-th input (items first, then liquids) |
| `inputAmount` | Amount of the index-th input per craft |

## How they are registered

`EclipseLogic.register()` runs in the mod's constructor, on servers too, since servers parse logic:

- a parser for each instruction goes into `LAssembler.customParsers`;
- the statements go into `LogicIO.allStatements`, so they appear in the processor's instruction list;
- each statement's options are enums, picked in the editor with one shared enum picker.

## Adding a field

1. Add a constant to `EclipseLogic.Field`, with a doc comment and the test that says which blocks answer it:
   `heat(b -> b instanceof HeatProducer || MachineIO.needsHeat(b) ...)`.
2. Return its value in `number(building, field)`, or in `sense(...)` for a content value.
3. Add it at the end of the enum: programs store the field's name, but the order is what the editor shows.
4. Mention it in the Logic guide's field list.

The wiki lists a block's fields with `EclipseLogic.fields(block)` and its settings with `EclipseLogic.settings(block)`,
so block pages update by themselves.

A new `econtrol` setting works the same way: a constant in `Setting` with the blocks that take it, and its effect in
`EclipseLogic.control(...)`.

> [!TIP]
> Settings change the building through `configureAny(...)` (a config that doesn't need a player), and only when the
> value differs, so a processor looping every tick doesn't flood the network. Do the same for new settings.

---

<sub>[← Game systems](systems.md) &nbsp;·&nbsp; [All pages](README.md) &nbsp;·&nbsp; [Interface →](ui.md)</sub>

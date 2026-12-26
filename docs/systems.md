<sub>[ECLIPSE developer docs](README.md) › Systems and interface</sub>

# Game systems

The systems content plugs into: corrosion, milestones, production statistics, machine status, shield grants, wave
information, terrain excavation, the crash log, and ECLIPSE's changes to vanilla content. Most register their event listeners in the mod's
constructor (`EclipseMod`).

**Code** `src/eclipse/systems/`, plus `VanillaCosts` and `EclipsePal` in `src/eclipse/setup/`; production statistics and
machine status in `src/eclipse/qol/production/`; terrain excavation in `src/eclipse/world/`

**On this page:** [How the numbers flow](#how-the-numbers-flow) · [Corrosion](#corrosion) · [Milestones](#milestones) ·
[Production statistics](#production-statistics) · [Machine status](#machine-status) · [Shield grants](#shield-grants) ·
[Wave information](#wave-information) · [Terrain excavation](#terrain-excavation) · [Crash log](#crash-log) · [Changes to vanilla content](#changes-to-vanilla-content) ·
[Colours](#colours)

## How the numbers flow

```mermaid
flowchart LR
    J["MachineIO.jobs(block)<br/>what a block takes and makes"] --> R["Rates<br/>per second, per building"]
    J --> T["RecipeTree<br/>whole chains"]
    J --> U["MaterialUse<br/>makes / uses"]
    R --> P["ProductionStats<br/>sampled twice a second"]
    S["MachineStatus<br/>why it stopped"] --> P
    S --> O["StallOverlay<br/>marks on the map"]
    S --> L["Logic status field"]
    P --> D["Production panel"]
    T --> W["Codex Chain tab"]
    T --> D
```

Every number the player sees about production starts at `MachineIO.jobs(block)`, so a new machine shows up everywhere
once `MachineIO` can read it (see [Machines](machines.md#what-a-machine-makes-and-uses)).

All of this except `MaterialUse` is in `src/eclipse/qol/production/`, because it is also published as the Production
Panel mod ([qol/README.md](../qol/README.md)). That code only knows the game: ECLIPSE plugs in from outside. Universal
machines list their jobs (`MachineIO.Jobs`), their buildings say which one they run and their own reasons for stopping
(`MachineIO.Working`, `MachineStatus.Explained`), and `EclipseMod` sets the rest: `RecipeTree.usable` (Erekir-only
recipes, minerals that can't be mined here), the status bar's blocks and setting, and the panel's links to the Codex.

## Corrosion

<img src="../src/eclipse/content/materials/acids/sulfuric-acid.png" height="32" alt="Sulfuric acid">&nbsp;
<img src="../src/eclipse/content/materials/acids/hydrochloric-acid.png" height="32" alt="Hydrochloric acid">&nbsp;
<img src="../src/eclipse/content/materials/acids/chlorine.png" height="32" alt="Chlorine">&nbsp;
<img src="../src/eclipse/content/materials/acids/sodium-hydroxide.png" height="32" alt="Sodium hydroxide">&nbsp;
<img src="../src/eclipse/content/materials/acids/acidic-waste.png" height="32" alt="Acidic waste">

`Corrosion` lets corrosive liquids (`CorrosiveLiquid`: acids, chlorine, sodium hydroxide, acidic waste) slowly destroy
liquid blocks that are not resistant.

| Rule | Detail |
|---|---|
| **Damage** | 1% of the block's maximum health per second, applied every 30 ticks |
| **Resistant** | Every ECLIPSE block (chemical equipment and polymer transport), vanilla plated conduits, the sandbox-only creative blocks. `Corrosion.resistant(block)` answers it. |
| **Runs on** | The server or single player; the game syncs the damage. The vapour-and-drip effect plays on every client. |

## Milestones

`Milestones` shows a one-time popup the first time any building of the player's team holds a key material. The popup
also shows the material and how long it took, as this save's game time ("Titanium Rod  1:32"), and plays the milestone
chime (`assets/sounds/milestone.ogg`).

| | Id | Reached by | Message |
|:-:|---|---|---|
| <img src="../src/eclipse/content/materials/copper/copper-gear.png" height="24" alt=""> | `gears` | Copper gear | Machine shop open: your first copper gears! |
| <img src="../src/eclipse/content/materials/titanium/titanium-rod.png" height="24" alt=""> | `titanium-parts` | Titanium rod | Titanium parts in production: the industrial tier begins. |
| <img src="../src/eclipse/content/materials/acids/sulfuric-acid.png" height="24" alt=""> | `chemistry` | Sulfuric acid | Chemical industry online: first sulfuric acid! |
| <img src="../src/eclipse/content/materials/polymers/polyethylene.png" height="24" alt=""> | `plastic` | Polyethylene | First plastic: polyethylene from your oil line. |
| <img src="../src/eclipse/content/materials/superalloy/superalloy.png" height="24" alt=""> | `superalloy` | Superalloy | First superalloy cast! |
| | `carbide` | Carbide | Tungsten carbide: harder tools, faster drills. |
| <img src="../src/eclipse/content/materials/electronics/microchip.png" height="24" alt=""> | `microchip` | Microchip | Microchips: the electronics age begins. |
| <img src="../src/eclipse/content/materials/aetherite/aetherite.png" height="24" alt=""> | `aetherite` | Aetherite | Aetherite found: energy crystals for the endgame. |
| <img src="../src/eclipse/content/materials/surgesuperalloy/surge-superalloy.png" height="24" alt=""> | `surge-superalloy` | Surge superalloy | Surge superalloy: the strongest metal yet. |
| <img src="../src/eclipse/content/materials/machineparts/experimental-core.png" height="24" alt=""> | `experimental-core` | Experimental core | First experimental core assembled! |
| <img src="../src/eclipse/content/materials/aetherite/superconductor.png" height="24" alt=""> | `superconductor` | Superconductor | Superconductors: the World Engine is within reach. |
| | `refinery` | The first craft of a metal's top refining recipe (`.milestone("refinery")`): any Advanced Refining recipe, or titanium's, thorium's or beryllium's last step | Full refinery: the most metal a mined ore can give! |

> [!TIP]
> To add a milestone, add a row to `Milestones.list` (an id and the material's name, in progression order) and a
> bundle key `eclipse-milestone.<id>` with the message.

- It checks every 2 seconds. Nothing shows in sandbox (infinite resources), in the editor, or with the Milestone
  popups setting off.
- Reached milestones are stored in the rules, one tag per team, so each save shows each one once and PvP teams don't
  hide each other's. The first look at a save from before milestones records what it already has, without popups.
- The popup is built like the game's own toast and goes into the game's toast queue (its private `scheduleToast`,
  reached by reflection with a fallback), so it never covers another toast. It is built here rather than with
  `showToast`, because the game's toast plays its own sound.
- The chime is loaded with `Vars.tree.loadSound("milestone")` in `loadContent()`, because the mod's files join the
  game's file tree only after the mod's constructor.

## Production statistics

| Class | Answers |
|---|---|
| `Rates` | Items and liquids per second one machine makes and uses. `Rates.of(building, in, out)` is a running building's actual rate (speed, overclock, power and modules included); `Rates.base(block, job, in, out)` is a block's base rate for a job, used while placing it. |
| `ProductionStats` | The production panel's data. Twice a second, on every client, it samples the player's team in one pass over its buildings: per item and liquid, how much is made and used per second, a minute of history (120 samples) and totals since the world loaded; power made, used and stored, by block; the part of what is made that recipes recover from wastes and spent catalysts; and the stopped machines grouped by block and reason. |
| `RecipeTree` | The whole production chain of an item down to raw materials, for a target rate: `RecipeTree.plan(item, perSecond)`. Machines run at base speed. |
| `MaterialUse` | Whether a block makes or uses one material, ammo included. |

`RecipeTree` decides what counts as raw from the loaded map: what drills can mine there, plus anything no machine
available here makes. So graphite is raw on Erekir (graphitic walls) but made from coal on Serpulo.

## Machine status

`MachineStatus.of(building)` says why a crafter isn't working, in words; see
[Machines](machines.md#why-a-machine-stopped) for the order it checks. `StallOverlay` marks every stopped machine on the
map: K on desktop, or the Show/Hide button in the production panel on every platform.

`TurretStats`, the turret equivalent, is on [Turrets and combat](turrets-and-combat.md#turret-statistics).

## Shield grants

`ShieldGrants` is the shield one source (a Unit Shield Beacon, a shield drone) has given to units. It works through the
units' own shield value, but:

- it only tops a unit up to a cap, so overlapping sources can't stack past it;
- it remembers what it gave, so it never overwrites a unit's own shield and can take its grant back;
- damage eats the shield first, so a grant shrinks as the unit is hit.

Only the server changes unit shields. Unit ids survive saving, so a saved grant can still be taken back after loading.

## Wave information

`WaveInfo.nextWave()` reads the next wave from the map's spawn groups, with the formula the game itself uses to spawn
it. Nothing here changes the wave. It is computed once per wave and game second, however many callers ask. In the
campaign, difficulty scales the counts, so the Wave Scanner shows them as approximate (`WaveInfo.approximate()`).

The eclipse (`EclipseEvent`) is on [Units and factions](units-and-factions.md#the-eclipse).

## Terrain excavation

<img src="../src/eclipse/content/machines/boringmachine/boring-machine.png" height="40" alt="Boring Machine">&nbsp;
<img src="../src/eclipse/content/machines/advancedboringmachine/advanced-boring-machine.png" height="40" alt="Advanced Boring Machine">&nbsp;
<img src="../src/eclipse/content/support/titaniumsupport/titanium-support.png" height="40" alt="Titanium Support">&nbsp;
<img src="../src/eclipse/content/support/surgesupport/surge-support.png" height="40" alt="Surge Support">&nbsp;
<img src="../src/eclipse/content/support/surgesuperalloysupport/surge-superalloy-support.png" height="40" alt="Surge Superalloy Support">

Boring machines blast or dissolve natural walls, supports carry the rock above what was dug, and rock without enough
support falls in again.

| Class | What it does |
|---|---|
| `TunnelExcavation` | Which walls are rock and which must stay; digs them and remembers what each tile was; what the machines hold; the cave-ins; the save |
| `TunnelStability` | The loads for one state of the map: what each support carries, how stressed it is, and the groups of tiles nothing carries. Made anew after every change, and also for plans (`planDig`, `planSupport`) that the menus and previews show |
| `TunnelLight` | How dark each tile of a tunnel is and what lights it. Only drawn; off with the game's light setting |
| `RockType` | What each natural wall is made of: the liquids that dissolve it, how long that takes and the waste |
| `BoringMachineBlock` | The pair: link, route, method, cost, progress and wear, and the cutters that drive out of their docks |
| `SupportBlock` | A support with its capacity, reach and lamps |

| Rule | Detail |
|---|---|
| **Rock** | Every natural wall except trees and metal ruins. A new planet's metal walls go into the `metal` set in `TunnelExcavation.init()`. |
| **Protected** | The dark band at the edge of the map, enemy core areas and enemy drop zones |
| **Weight** | A dug tile with rock on one of its four sides carries itself. Every other one weighs 1 on the nearest support in reach. |
| **Rock loss** | A support's load is multiplied by how much of the rock within 16 tiles is gone: 1x up to 40%, 1.75x at 60%, 2.5x at 80%, 5x at 100% |
| **Cave-in** | A support above 100%, or more than 12 connected tiles without one, falls after 45 seconds. Tiles within 8 of a cutter are held until a minute after the job. |
| **Outcrops** | A formation of at most 60 tiles, counting what was dug from it, never weighs anything |
| **Width** | Always even, so that a route is centred on its 2x2 machines |
| **Dissolving** | A pair is set to one reagent. In each row the rock it can't dissolve is blasted first, then the rest is dissolved. A tile takes the same reagent however long it takes. |
| **Load** | A tile takes 0.5x its time when it is the only one the cutter works on, rising to 1.25x when it has a full width of them (`BoringMachineBlock.strain`). Power and coolant run at the same rate, so a heavy row costs more of both. |
| **Wear** | Every tile wears both machines. From 60% they work at 75% speed, at 100% they stop. Surge alloy takes 10% away; the repair bay renews whatever implements `RepairDispatchBay.Wearing`. |
| **Darkness** | 65% from 3 tiles inside. Illuminators light 8 tiles and supports 2, neither through rock; cutters light 4 |

- The server digs and lets rock fall, and sends clients the tiles in one packet. Loads, holds and countdowns are worked
  out from the same data everywhere, so nothing else is sent.
- The save has its own chunk (`eclipse-tunnels`) with every dug tile's wall, floor and overlay by name, the holds and
  the running countdowns. Joining players get it with the world. Without the mod the chunk is skipped and the tunnels
  stay open.
- Call `TunnelExcavation.changed()` when something that carries rock appears or goes; the loads follow on the next
  update.
- The walls of a new planet go into the lists in `RockType.load()`. A wall in no list is silicate rock.
- To add a support, make another definition with a `SupportBlock` and its own `capacity` and `reach`. Another kind of
  building can carry rock too if it implements `TunnelExcavation.Support`.

## Crash log

`CrashLog` writes ECLIPSE's own lines into the game log (`saves\last_log.txt`):

| When | What it writes |
|---|---|
| Startup | ECLIPSE and game versions, and how much content ECLIPSE loaded |
| Each world load | Map, mode, wave and how many ECLIPSE buildings it has |
| All the time | A trail of the last 40 ECLIPSE events (world loads, waves, ECLIPSE blocks built, destroyed or configured), in memory only, in preallocated entries so processors configuring blocks every tick make no garbage |
| A crash | A context block: game state, ECLIPSE buildings and units, the rules tags and the trail, right before the game's own crash report |

> [!NOTE]
> Every part is guarded, so logging can neither cause a crash nor hide the real one. `CrashLog.init()` runs first in
> the mod's constructor, so a crash while loading is covered too.

`CrashLog.optional(name, install)` installs the optional UI extras: if one fails because a game update changed what it
hooks into, it stays off and the log says why (see [Interface](ui.md#hooking-into-the-games-ui)).

## Changes to vanilla content

| Class | Change |
|---|---|
| `CoreRules` | Vanilla cores refuse upgrade modules. Cores from other mods are left alone. |
| `EnemyMining` | Vanilla drills of AI teams mine the metal, not its mineral, so enemy bases on attack maps can feed their turrets and factories. On map load, minerals already in AI buildings and belts become their metals. |
| `VanillaCosts` | Components in the build costs of a few late vanilla buildings. Research costs stay vanilla, so the campaign can't soft-lock, and each component's producer only needs earlier components to build (the test checks it). |
| `Munitions` | ECLIPSE ammo for vanilla turrets (see [Turrets and combat](turrets-and-combat.md#ammunition-for-vanilla-turrets)). |
| `Conveyors` | The vanilla junction, bridge and phase conveyor sped up to keep up with ECLIPSE belts. |
| `EclipseItems` | Vanilla tungsten and carbide used on Serpulo and the ECLIPSE planets too. |
| `Minerals` (setup) | The mineral registry: every ore drops a mineral, never a metal. Ore drops and mining units are finished on `ModContentLoadEvent`; the Stamp Mill and Ore Crusher generate their recipes from it. See [Ores and minerals](ores-and-minerals.md). |

### Vanilla costs and ores as a setting

Two settings, both off by default, take a change back: "Vanilla building costs" (`VanillaCosts.useVanilla`) and "Vanilla
ores drop metal" (`Minerals.useVanillaDrops`). `VanillaRules` puts them in place:

| When | By |
|---|---|
| A map loads (`WorldLoadBeginEvent`, before its blocks are read) | The player's settings; on a client or a dedicated server, the tags in the rules |
| The map is loaded, or a new game starts | Writes the choice into the rules as the tags `eclipse-vanilla-costs` and `eclipse-vanilla-ores` |
| Back in the menu, or a setting changed there | The player's settings |

- Clients get the rules before the map, so they always build and mine by the host's choice.
- A dedicated server has no settings screen. It keeps the choice of the save it loads, so host a save made with the
  setting on.
- Only a cost or drop that is still the one `VanillaCosts` or `Minerals` put there is swapped, so a map's own data patch
  wins.
- With vanilla costs, Erekir's Electric Heater makes 3 heat from 100 power/s again, and ECLIPSE's steam turbine makes
  about 210 power/s from 3 heat (70 per heat). The higher price is what normally closes that loop.

## Colours

`EclipsePal` holds the content colours that mean the same thing everywhere:

| Colour | Hex | Means |
|---|---|---|
| `heatGlow` | `ff8a3d` | Furnace flames, heater glows, heat turrets, fire |
| `electric` | `8fd8ff` | Lightning, arcs, EMP, electrowinning |
| `jamming` | `b37aff` | The Jammer, Jammed, EW pulses |

A colour only one piece of content uses stays with that content. The interface's colours are in `EclipseStyles` (see
[Interface](ui.md#look)).

---

<sub>[← Logistics](logistics.md) &nbsp;·&nbsp; [All pages](README.md) &nbsp;·&nbsp; [Logic →](logic.md)</sub>

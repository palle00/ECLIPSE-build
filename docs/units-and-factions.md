<sub>[ECLIPSE developer docs](README.md) › Content</sub>

# Units and factions

Unit lines, the shared unit code, abilities, the three enemy factions and when they attack, and the eclipse.

**Code** `src/eclipse/content/units/` &nbsp;·&nbsp; **Base class** `UnitLine` &nbsp;·&nbsp; **Shared** `UnitParts`,
`UnitPolish`, `EclipseAbility`, `PulseAbility` &nbsp;·&nbsp; **Waves** `src/eclipse/setup/FactionWaves.java`

**On this page:** [A line of units](#a-line-of-units) · [UnitParts](#unitparts) · [Abilities](#abilities) ·
[Sprites](#sprites) · [UnitPolish](#unitpolish) · [Enemy units](#enemy-units) · [The factions](#the-factions) ·
[FactionWaves](#factionwaves) · [The eclipse](#the-eclipse) · [Robots](#robots)

## A line of units

A `UnitLine` per folder under `src/eclipse/content/units/<line>/`: a reconstructor line (`tankline`, `strikeline`), a few
units that belong together (`robots`, `ewdrone`, `dreadnought`), or an enemy faction (`swarm`, `tide`). Unit lines load
before every block, so a block may build their units (the Titan Complex builds the Dreadnought).

| Tank line | | | | |
|:-:|:-:|:-:|:-:|:-:|
| <img src="../src/eclipse/content/units/tankline/reaper.png" height="40" alt="Reaper"> | <img src="../src/eclipse/content/units/tankline/bulwark.png" height="48" alt="Bulwark"> | <img src="../src/eclipse/content/units/tankline/rampart.png" height="56" alt="Rampart"> | <img src="../src/eclipse/content/units/tankline/annihilator.png" height="64" alt="Annihilator"> | <img src="../src/eclipse/content/units/tankline/colossus.png" height="80" alt="Colossus"> |
| Reaper | Bulwark | Rampart | Annihilator | Colossus |
| **Strike line** | | | | |
| <img src="../src/eclipse/content/units/strikeline/wraith.png" height="40" alt="Wraith"> | <img src="../src/eclipse/content/units/strikeline/interceptor.png" height="48" alt="Interceptor"> | <img src="../src/eclipse/content/units/strikeline/valkyrie.png" height="56" alt="Valkyrie"> | <img src="../src/eclipse/content/units/strikeline/tempest.png" height="64" alt="Tempest"> | <img src="../src/eclipse/content/units/strikeline/leviathan.png" height="80" alt="Leviathan"> |
| Wraith | Interceptor | Valkyrie | Tempest | Leviathan |

A shortened line:

```java
public class StrikeLine extends UnitLine{
    public static UnitType wraith, interceptor;

    public StrikeLine(){
        unit("wraith", "Wraith", "A fast scout that marks targets.", """
            The Codex page.
            """);
        unit("interceptor", "Interceptor", "...", """
            ...
            """);
    }

    @Override
    public void create(){
        wraith = flyer("wraith", t -> { t.health = 170f; });
        interceptor = flyer("interceptor", t -> { t.health = 400f; });

        //how they are built
        ((UnitFactory)Blocks.airFactory).plans.add(new UnitPlan(wraith, 60f * 15f, with(Items.silicon, 15)));
        upgrade(Blocks.additiveReconstructor, wraith, interceptor);
    }

    @Override
    public void research(Research r){
        r.reconstructorLine(Blocks.airFactory, wraith, interceptor); //each tier also needs its reconstructor researched
    }
}
```

## UnitParts

`eclipse.content.units.UnitParts` has what the lines share:

| Method | Makes |
|---|---|
| `tank(name, sprite, treadX, treadH, setup)` | A Serpulo tank: Erekir's tread system with Serpulo outlines and research costs. Treads are one strip per side. |
| `flyer(name, setup)` | A flying unit. |
| `ap(speed, damage, lifetime, width, height)` | The armour-piercing carbide round. |
| `upgrade(reconstructor, from, to, from, to...)` | Reconstructor upgrades. |
| `regen(perTick)` | A regeneration ability. |

## Abilities

An ECLIPSE ability extends `EclipseAbility`, which looks its name up under an `eclipse-` prefix: `DiveAbility` reads
`ability.eclipse-dive` from the bundle (vanilla's would be `ability.dive`). Put the name in `bundle.properties`.

`PulseAbility` is a base for abilities that pulse every `interval` ticks within `range`, drawn as the Jammer's ring in
their colour; `JamPulseAbility` (the Leviathan's) is one. An ability only one line uses lives in that line's folder: the
Swarm's `EggSpawnAbility` and `ExoskeletonAbility`, the Tide's `DiveAbility`, `LatchAbility` and `AmphibiousAbility`.

## Sprites

| Sprite | Use |
|---|---|
| `<name>.png` | The unit. Required. |
| `<name>-cell.png` | The team-colour cell, as vanilla. A weapon's `<weapon>-cell.png` does the same for a gun. |
| `<name>-glow.png` | Accent lights (eye slits, vents, glowing sacs), pulsed slowly in their own colours by `UnitPolish`. |
| `<name>-leg.png`, `-joint.png`, `-base.png`, `-leg-base.png`, `-foot.png` | Legged units, as vanilla. |
| `<name>-rotor.png` | Rotor drones: two pairs of rotors spin over the pods. |

> [!NOTE]
> The game generates outlines and wrecks for mod units, so don't draw them.

## UnitPolish

`UnitPolish.load()` runs after every unit exists and adds what the game doesn't move by itself:

- the slow pulse over `-glow` sprites, the drones' rotors and the Wasp's wings;
- muzzle effects that fit each weapon: lasers flash, sprays splash, missiles launch with a puff, heavy guns smoke,
  Dominion guns throw casings, big shots shake the screen. Weapons that set their own effect keep it;
- deaths by faction: the Swarm bursts into flesh and acid, Tide boats sink in a splash, big Dominion machines go out in
  a massive explosion, and every death shakes the screen by the unit's size.

## Enemy units

A unit only an enemy faction sends is never researched or built. Give it a counter in the line's constructor:

```java
counter("wasp", "Fast flyers with an acid sting. Anti-air that hits several at once (Thunderhead, Cloudbreaker, Scatter) beats them.");
```

It shows as a tip on the unit's Codex page, next to when the unit comes (read from the faction's wave lists by
`GuideChapters.schedule`).

## The factions

| | Faction | Units | Comes on |
|:-:|---|---|---|
| <img src="../src/eclipse/content/units/swarm/mite.png" height="32" alt=""> | **The Swarm** | `units/swarm/`: self-repairing biological machines that split and breed | every 2nd wave |
| <img src="../src/eclipse/content/units/tankline/reaper.png" height="32" alt=""> | **The Dominion** | The tank and strike lines, the same units the player builds, few and heavily shielded | every 3rd wave |
| <img src="../src/eclipse/content/units/tide/barracuda.png" height="32" alt=""> | **The Tide** | `units/tide/`: amphibious boats, and submarines from spawn points on water | every 5th wave |

The factions come on top of the map's own waves, which keep running. Their rhythms make them take turns:

| Wave | 1 | 2 | 3 | 4 | 5 | 6 | 7 | 8 | 9 | 10 | 11 | 12 |
|---|:-:|:-:|:-:|:-:|:-:|:-:|:-:|:-:|:-:|:-:|:-:|:-:|
| Swarm | | ● | | ● | | ● | | ● | | ● | | ● |
| Dominion | | | ● | | | ● | | | ● | | | ● |
| Tide | | | | | ● | | | | | ● | | |

Every 6th wave the Swarm and the Dominion arrive together, and every 10th the Tide joins the Swarm.

The Tide's boats are `TideBoatUnit`s: hovering, so they cross water and land, and blocked only by terrain walls; they
drive over buildings, player walls included. The class is registered with `EntityMapping` (as `eclipse-tide-boat`) in
`Tide.create()`, so saves and clients know it before any save loads.

## FactionWaves

`src/eclipse/setup/FactionWaves.java` decides when the factions attack. What happens when a game starts or a save loads:

```mermaid
flowchart TD
    S["Game starts or save loads"] --> P{"PvP or editor?"}
    P -- "yes, and the wave team<br/>owns a core" --> N["Waves left alone"]
    P -- no --> W{"On a faction's<br/>own planet?"}
    W -- yes --> O["Only that faction, every wave,<br/>heavier groups sooner"]
    W -- no --> T{"Tag eclipse-faction<br/>in the rules?"}
    W -- "no, a Serpulo sector" --> C["Factions join once, all but their<br/>first units 15 waves later"]
    T -- no --> A["Add the factions to the map's waves,<br/>write the tag"]
    T -- yes --> K["Keep what the save has"]
    A --> E{"On Erekir?"}
    K --> E
    E -- yes --> X["Factions x3 as tough,<br/>as wave shields"]
```

- **Once per game.** The tag `eclipse-faction` records that the factions were added, so the save keeps them. An older
  save with only the first two factions gets the Tide added.
- **PvP** only when the wave team owns no core and so attacks every team alike (`neutralWaves()`).
- **Faction worlds** are checked on every load, because the game writes fresh vanilla waves when it invades a captured
  sector. Heavier groups start later the closer a sector is to the start sector (`worldDelay()`).
- **Serpulo's sectors** get the campaign's schedule (`campaignWaves()`): each faction's first unit as everywhere, everything
  else 15 waves later (16 for the Swarm, so it keeps its rhythm). `+later` in the tag marks it; a sector in progress from
  before gets it on its next load. Units with 7,000 health or more come from one spawn point, not from every one
  (`oneSpawnEach()`). A test in `FactionWavesTest` keeps every wave under twice the hardest one the map itself has sent by then.
- **Erekir** gets the factions three times as tough (`erekirToughness`), given as wave shields so the units themselves
  are unchanged.
- **Deep water.** A ground group from every spawn point would drown at a spawn on deep water, so on such maps each one
  is pinned to the land spawns. Submarine groups are pinned to the water spawns; a map without one gets no submarines.
- **Submarines on the Tide's world** (`subWorldGroups()`) come only from spawn points `SeaRoute` finds they can attack the core
  from. About a quarter of its sectors have none. A sector is won once no enemy is left, so a submarine stuck in a pond
  would make it unwinnable.

The wave lists are built with `group(type, begin, end, spacing, amount, scaling, shieldScaling, max)` and
`boss(type, begin, spacing, shieldScaling, max)`. Change a faction's waves in `swarmWaves()`, `dominionWaves()`,
`tideWaves()`, `subGroups()`, and the `*WorldWaves()` and `subWorldGroups()` versions for their own planets.

> [!NOTE]
> Wave numbers in the wave lists are 0-based: `begin = 1` is the second wave.

## The eclipse

`EclipseEvent`: every 5th wave may bring an eclipse. Until the next wave the wave team's units are tougher and hit
harder, and the sky darkens.

| Wave | 5 | 10 | 30 | 100 | 200 |
|---|:-:|:-:|:-:|:-:|:-:|
| Chance of an eclipse | 5% | 10% | 30% | 59% | 100% |
| Enemy strength | x1.05 | x1.1 | x1.3 | x1.59 | x2 |

Strength (`multiplier(wave)`) grows 1% per wave up to wave 30, then evenly to x2 at wave 200, and keeps rising after.
The chance (`chance(wave)`) is the strength minus one, capped at 100%.

The server decides and applies it through the team rules (tag `eclipse-eclipse`), so it saves with the map and clients
see it through the synced rules. In PvP it only happens when the wave team owns no core.

## Robots

The Robot Dispatch Hub's logistics, repair and shield drones are in `units/robots/` (`Robots`, `RobotType`, `RobotAI`).
Shields given by drones and by the Unit Shield Beacon go through `ShieldGrants` (see
[Game systems](systems.md#shield-grants)).

---

<sub>[← Turrets and combat](turrets-and-combat.md) &nbsp;·&nbsp; [All pages](README.md) &nbsp;·&nbsp; [Planets →](planets.md)</sub>

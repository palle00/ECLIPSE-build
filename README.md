<p align="center">
  <img src="docs/images/banner.png" width="420" alt="ECLIPSE">
</p>

ECLIPSE is a large industry mod for Mindustry. It replaces the short vanilla production chains with long ones. Ore is
crushed or leached into metal, the metal is pressed into plates, rods and wire, those become bolts, springs and motors,
and the motors go into the buildings you actually want. On the way there is real chemistry, heat, power tiers and acid
that eats through ordinary pipes.

There is a war side too: 19 new turrets, two new unit lines, three enemy factions that join your waves, and a planet
for each of them.

All in all it adds 167 buildings, 141 items, 66 liquids and gases, 71 upgrade modules, 32 units and 13 ores.

**[Download the latest release](https://github.com/palle00/ECLIPSE-build/releases/latest)** &nbsp;·&nbsp;
[Steam Workshop](https://steamcommunity.com/sharedfiles/filedetails/?id=3838312796) &nbsp;·&nbsp;
[Discord](https://discord.gg/tbeqDZed2) &nbsp;·&nbsp; [Report a bug](https://github.com/palle00/ECLIPSE-build/issues)

![A night-time ECLIPSE base](docs/images/hero-night.png)

## New in 2.0

- Every block, unit, item and liquid is redrawn in the game's own style, and machines act out their job while they work.
- You can dig tunnels through mountains. See [Digging tunnels](#digging-tunnels).
- The Tide's submarines attack on its own planet too.
- Item lists have a search box, and the Codex and the production panel fit phones held upright.

The full list is in the [release notes](https://github.com/palle00/ECLIPSE-build/releases/tag/v2.0.0), and in the game
under What's new.

![Machines at work](docs/images/machines.gif)

## Installing

You need Mindustry v8, build 160 or newer. ECLIPSE runs on PC (Steam or not) and on Android. iOS can't load Java mods,
so it doesn't run there.

There are three ways to get it:

1. In the game, open Mods → Browse and search for ECLIPSE.
2. Download `Eclipse.jar` from [Releases](https://github.com/palle00/ECLIPSE-build/releases/latest), then use
   Mods → Import Mod → Import File.
3. On Steam, subscribe to ECLIPSE on the [Workshop](https://steamcommunity.com/sharedfiles/filedetails/?id=3838312796).

Restart the game after installing. To update, do the same again with the new version; your saves carry over.

ECLIPSE works in the Serpulo campaign, on Erekir, on its own three planets and in custom games on any Serpulo map.
New sectors and the premade maps get the new ores when you first play them, so you can add it to a campaign you
already started.

## Getting started

The mod comes with its own Codex. Open it from the pause menu (or press I over any ECLIPSE block on desktop) and start
with the Getting Started guide. Its checklists tick themselves off as you build, so it doubles as a to-do list.

A good first order:

1. Build a Gear Press and an Extruder. Gears and wire are in almost every early ECLIPSE building.
2. Put a Rivet at each entrance. It is a tiny gatling that fires faster the longer it keeps shooting.
3. Drop a Flow Meter into any belt to see how many items per second pass through it.
4. Once titanium flows, add a Metal Press, a Lathe and an Assembler for the parts the mid game is built from.

![The Codex](docs/images/wiki.png)

When something stops, the machine tells you why ("Brine has nowhere to go", "No heat", "Underpowered: needs 480/s").
The production panel (O, or the button in the Codex) shows what your base makes and uses, what runs short and which
machines are stuck. K marks every stopped machine on the map.

All of the mod's options are under Settings → ECLIPSE.

## Production

Most machines are universal. One Gear Press makes every gear, one Assembler every part, one Electrolyzer everything
that needs electrolysis. Tap the machine and pick what it should make.

Every recipe belongs to one of five power tiers, from 30 to 7680 power/s. A machine that gets less than its tier needs
stops instead of running slower. If you can afford the power, you can overclock it to 2, 4 or 8 times the speed.

The chemistry follows real processes and their ratios, so it has byproducts as well. Neutralised acid becomes brine for
the Electrolyzer, captured CO₂ becomes soda ash for glass, and anything you leave lying around backs up until the line
stalls. Machines with more than one liquid output always send each liquid out of the same side.

Some other things you will run into:

- Metal and glass come out of the furnaces hot and have to go through a Vacuum Freezer before you can use them.
- Acids and chlorine corrode ordinary conduits, so they need polymer or plated ones.
- Furnaces and reactors run on heat from heaters, geothermal taps or a fission reactor. Heat can be passed along with
  heat exchangers and kept in thermal storage.
- The new ore veins are real minerals: pentlandite, chromite, cobaltite, wolframite, molybdenite, three platinum ores
  (native platinum, isoferroplatinum, cooperite), gold-bearing quartz, bauxite, fluorite and phosphate rock. The only
  invented one is aetherite. Crushing gives 1 metal per ore; flotation, smelting, leaching and pressure leaching give
  1.25, 1.5, 2 and 3. Platinum can also be refined through aqua regia for 2.5 per ore. Scrap can be washed for metals
  on any map.
- Power goes from fuel cells, methane turbines and biofuel engines up through solar farms and combined-cycle turbines
  to fission, breeder and fusion reactors. At the very end is the World Engine, which is built in six stages.
- The Lattice Drill spreads over a whole ore patch and mines all of it through one building. Coolant speeds it up, by
  up to 2.65x with liquid nitrogen.
- A Component Depot keeps your core stocked with parts, so you don't run out halfway through building something.

![Blast Furnaces and Electric Furnaces, each line ending in a Vacuum Freezer](docs/images/smelting.png)

| Chemistry | Power |
|---|---|
| ![Chemistry](docs/images/chemistry.png) | ![Fission, fusion, a combined-cycle turbine and solar farms](docs/images/fission.png) |
| Components | Lattice Drill |
| ![Component production](docs/images/components.png) | ![Lattice Drill](docs/images/lattice.png) |

### Digging tunnels

Place two Boring Machines on opposite sides of a mountain, link them and start them. They dig towards each other and
leave a permanent tunnel, up to 30 tiles long and 4 wide. The Advanced Boring Machine manages 60 tiles and 8 wide.

![Two Advanced Boring Machines dig a tunnel, sped up](docs/images/tunnel.gif)

- They blast the rock with ANFO or Blast Compound, cooled with cryofluid, or dissolve it with a liquid that suits it: water for ice
  and sand, acids or lye for harder stone.
- The more rock they cut at once, the slower they go, so a narrow tunnel is done much sooner than a wide one.
- Tunnels wider than 2 tiles need supports. Without enough of them the rock comes down again, on whatever you built there.
- It is dark inside, so bring Illuminators.
- The machines wear out as they dig. Surge Alloy or an Emergency Repair Dispatch Bay renews them.
- Ground enemies use your tunnels too.

![A finished tunnel with supports, a belt and a conduit](docs/images/tunnel.png)

### Upgrade modules

Modules are items you make in your factory and belt into a coupler placed next to a machine, vanilla or ECLIPSE. They
can make it faster, use less power, give more output or recycle part of its inputs, and there are drill and turret
modules too. There are five tiers, and the top ones run on aetherite crystals. Each extra module of the same kind
counts for half as much as the one before, and some can't be used together, so you have to think about which ones go
where.

### Logistics

Sorters with rules, priority mergers, ratio splitters, line balancers, buffers that keep a reserve, batch gates and
smart unloaders. The routers never lose or duplicate items. Belts go up to 60 items/s and conduits up to 6000
liquid/s, with chromium and carbide junctions, bridges and phase blocks to match.

The Robot Dispatch Hub sends logistics, repair and shield drones to jobs you give them, and logic processors can read
ECLIPSE machines, set their recipe and overclock, and look up recipes.

## Turrets

![ECLIPSE turrets](docs/images/gallery-turrets.png)

| Turret | What it does |
|---|---|
| Rivet | A tiny gatling that fires up to three times faster the longer it keeps shooting. |
| Sickle | Throws a sawblade that flies out and comes back, cutting ground units both ways. |
| Minelayer | Lobs mines onto the enemy's path. |
| Acid Mortar | Long-range acid shells that etch armour and leave corrosive pools. |
| Heat Lance | A beam that runs on heat instead of electricity. |
| Tremor | Slams the ground, throwing enemies back and slowing them down. |
| Jammer | Slows the weapons of every enemy in range. |
| Piledriver | Fires a carbide slug that goes through three tanks in a row. |
| Bombard | A siege mortar with the longest range of any turret, but it can't hit anything close to it. |
| Primer + Stardust Launcher | Together they make the Supernova. The Launcher scatters clouds of almost any item and the Primer pulls them into one blast that grows with every cloud. |
| Sonar | Finds the Tide's submarines underwater so your other turrets can hit them. |
| Payload Catapult | Throws whole blocks, like a container of blast compound or a charged battery, which blow up where they land. |
| Kestrel | Guided interceptors that go after the strongest aircraft first. |
| Thunderhead | Chain lightning that jumps through a whole flock. |
| Cloudbreaker | Fills the sky around it with floating mines. |
| Apiary | Launches drones that circle the enemy and shoot at ground and air. |
| Event Horizon | Fires a singularity that pulls enemies together and then collapses in a big explosion. |
| Orbital Weapons Platform | Calls down a strike anywhere within 150 blocks. |

Vanilla turrets get new ammunition as well: armour-piercing carbide rounds, sulfur shells that etch armour, and EMP
shells that slow every weapon in the blast. Every turret, vanilla ones included, shows its DPS, kills and total damage.

## Units and defence

There are two new unit lines from the vanilla factories: tanks from Reaper to Colossus, and strike aircraft from Wraith
to Leviathan. On top of those come the Dreadnought, a titan you can only have one of per team, and an Electronic
Warfare Drone that slows down enemy turrets.

After the Nucleus come two more cores, Rampart Keep and Citadel. They hold more, raise the unit cap, work as a power node and
bring their own builders.

Wave intelligence buildings tell you exactly what the next wave holds (logic displays can show it too), and others
delay the wave, shield your units or repair important buildings.

| Units | Defence |
|---|---|
| ![ECLIPSE units](docs/images/gallery-units.png) | ![A defended base](docs/images/defense.png) |

## Enemy factions

Custom games and campaign sectors with waves get three factions on top of the map's own waves:

- The Swarm comes every 2nd wave. Biological machines that repair themselves, split and breed.
- The Dominion comes every 3rd wave, with a few heavily armoured units behind shields.
- The Tide comes every 5th wave. Its boats cross both water and land, and each one sprays a liquid that sets up a
  reaction for the others. If the map has a spawn point at sea it also sends submarines, which can't be hit underwater
  until a Sonar has found them.

![The Swarm and the Tide](docs/images/gallery-factions.png)

Every 5th wave can also bring an eclipse, and the chance grows the longer the game goes on. The sky goes dark, and
until the next wave every enemy is tougher and hits harder.

## Planets

Each faction has a planet of its own, reached by launching from Serpulo and sharing Serpulo's research. Tide is an ocean
of islands, Hive is a spore jungle and Ironhold is an industrial wasteland. Each has its own ground, cliffs and plants,
and only its own faction attacks there.

On Erekir you can research and build ECLIPSE along with the Serpulo basics it depends on. Erekir maps get copper, lead,
titanium, coal, scrap and the ECLIPSE ores the first time they load, and the factions join Erekir's waves at three
times their usual strength.

## Phones

ECLIPSE is made to be played on Android held upright. Machine menus stay on screen, and the screens you would open with
a key on desktop have buttons: the Codex is in the pause menu, and the production panel and the stopped-machine marks
are reached from the Codex. The Upgrade Section shortcut and the placement hints are desktop only.

## Multiplayer

Multiplayer works. Everyone needs the same version of ECLIPSE as the host. Acid corrosion hasn't been tested with real
players yet, so tell me if anything about it goes out of sync.

## Translations

ECLIPSE follows the game's language when there is a translation for it. So far there are Russian, Korean and
Simplified Chinese, all made by players.
Settings → ECLIPSE → Language picks a different one, and the change applies the next time you start the game.

To translate ECLIPSE into your language, copy
[`assets/Languages/translation_blueprint.properties`](assets/Languages/translation_blueprint.properties) to
`bundle_<language code>.properties` (for example `bundle_de.properties`) and translate the text after each `=`. The
file explains the rest. Anything you don't translate stays in English, so partial translations are welcome too. Send it
in an [issue](https://github.com/palle00/ECLIPSE-build/issues) or on [Discord](https://discord.gg/tbeqDZed2).

## Good to know

- Since 1.0, ECLIPSE uses vanilla tungsten and carbide instead of its own. Saves from older versions keep the tungsten
  and carbide they had.
- Balance is still being tuned. Feedback is very welcome, on [Discord](https://discord.gg/tbeqDZed2) or in
  [Issues](https://github.com/palle00/ECLIPSE-build/issues).

## Reporting a bug

Open an [issue](https://github.com/palle00/ECLIPSE-build/issues) and say what you were doing when it happened. If the
game crashed or something broke, attach `last_log.txt`: in the game go to Settings → Game Data → Open Data Folder.
ECLIPSE writes its own notes into that log (versions, the map, the last things built), which makes most problems much
quicker to track down.

## For modders

The [developer docs](docs/README.md) explain how the code is organised and how to add machines, turrets, units,
modules and planets. [TESTING.md](TESTING.md) explains how to run and write the tests.

## Everything in the mod

<details>
<summary>Show all 490 items, liquids, blocks and units</summary>

![All ECLIPSE content](docs/images/content.png)

</details>

## Credits

[UnQuis](https://github.com/UnQuis) made the eclipse loading screen and the crisp text, which draws the UI font at the
size it is shown instead of stretching it. UnQuis also started the terrain excavation: the Boring Machines, the supports and
the cave-ins.

## License

ECLIPSE, Copyright (C) 2026 palle00

This program is free software: you can redistribute it and/or modify it under the terms of the GNU General Public License as published by the Free Software Foundation, version 3. It is distributed in the hope that it will be useful, but WITHOUT ANY WARRANTY; without even the implied warranty of MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE. See [LICENSE](LICENSE) for the full text.

**Additional term (GPL-3.0 section 7(b)):** If you distribute this work, or any work based on it, you must credit palle00 as the original author of ECLIPSE, with a link to https://github.com/palle00/ECLIPSE-build. The credit must be placed where users can reasonably see it, such as the mod description, the mod's download page, or its README.

# ECLIPSE developer docs

How the ECLIPSE code is put together, and how to add to it. Each page covers one part, so read the ones for what you
are working on. For playing the mod, see the [main README](../README.md).

## How it fits together

```mermaid
flowchart LR
    D["Definition files, one folder each"] --> C["Blocks, items, liquids, units"]
    D --> T["Names, descriptions, Codex pages"]
    C --> S["Systems: statistics, machine status, logic"]
    S --> I["Interface: Codex, production panel, menus"]
    T --> I
```

Everything ECLIPSE adds is defined in its own folder under `src/eclipse/content/`. The systems read what that content
makes and uses straight from the game, and the interface shows it. So a new machine shows up in the Codex, the
production panel and logic without being registered anywhere.

## Start here

| | Page | Covers |
|:-:|---|---|
| ![](../src/eclipse/content/materials/copper/copper-gear.png) | **[Adding content](adding-content.md)** | How one folder becomes a block, a material or a unit, research and menu order, and the checklist for anything new |
| ![](../src/eclipse/content/materials/electronics/sensor.png) | **[Testing](../TESTING.md)** | Running the tests, where a new test goes and how to write one |

## Content

| | Page | Covers |
|:-:|---|---|
| ![](../src/eclipse/content/materials/machineparts/electric-motor.png) | **[Machines](machines.md)** | Universal machines and their recipes, power tiers, overclocking, heat, catalysts, pressure, animations and sounds |
| ![](../src/eclipse/content/materials/copper/chalcocite.png) | **[Ores and minerals](ores-and-minerals.md)** | Why every ore gives a mineral, adding an ore, the generated basic refining, refining routes, the mineral API for other mods |
| ![](../src/eclipse/content/turrets/rivet/rivet.png) | **[Turrets and combat](turrets-and-combat.md)** | Turrets, bullets, ammunition for vanilla turrets, status effects, turret statistics, walls |
| ![](../src/eclipse/content/units/tankline/reaper.png) | **[Units and factions](units-and-factions.md)** | Unit lines, abilities, the enemy factions, their waves and the eclipse |
| ![](../src/eclipse/content/planets/tide/environment/tide-coral.png) | **[Planets](planets.md)** | The faction planets, their terrain and generators, ores on custom maps, Erekir |
| ![](../src/eclipse/content/augments/productionaccelerator/production-accelerator-3.png) | **[Upgrade modules](upgrade-modules.md)** | Module families, the coupler, and how module effects stack |
| ![](../src/eclipse/content/logistics/flowmeter/flow-meter.png) | **[Logistics](logistics.md)** | Routing blocks, side configs, block menus, belts and conduits, the Flow Meter |

## Systems and interface

| | Page | Covers |
|:-:|---|---|
| ![](../src/eclipse/content/materials/acids/sulfuric-acid.png) | **[Game systems](systems.md)** | Corrosion, milestones, production statistics, machine status, shield grants, terrain excavation, the crash log |
| ![](../src/eclipse/content/materials/electronics/microchip.png) | **[Logic](logic.md)** | The `esensor`, `econtrol` and `recipe` instructions, and how to add a field |
| ![](../src/eclipse/content/materials/electronics/transistor.png) | **[QOL mods](../qol/README.md)** | The features also published as mods of their own, how ECLIPSE plugs into them, and making a release |
| ![](../src/eclipse/content/materials/electronics/control-unit.png) | **[Interface](ui.md)** | Every screen and HUD element, settings, keys, styles, and hooking into the game's UI safely |
| ![](../src/eclipse/content/materials/electronics/circuit-board.png) | **[Codex and texts](wiki-and-texts.md)** | Where every text lives, bundle keys, page markup and the guide files |
| ![](../src/eclipse/content/materials/aetherite/aetherite.png) | **[Sprites and sounds](sprites-and-sounds.md)** | Sprite names and layers, the pixel art tool, review sheets, sounds |
| ![](../src/eclipse/content/materials/glass/reinforced-glass.png) | **[Drawing sprites](drawing-sprites.md)** | Vanilla's sprite rules for blocks, machines, turrets, units and items, team colour, and the drawing tools |

## Common tasks

| I want to | Read |
|---|---|
| Add a machine | [Adding content](adding-content.md), then [Machines](machines.md) |
| Add an ore or a metal | [Ores and minerals](ores-and-minerals.md) |
| Add minerals from another mod | [Ores and minerals › For other mods](ores-and-minerals.md#for-other-mods) |
| Add a recipe to an existing machine | [Machines › Recipes](machines.md#recipes) |
| Add a turret | [Turrets and combat](turrets-and-combat.md) |
| Add a unit, or change when a faction attacks | [Units and factions](units-and-factions.md) |
| Add an upgrade module | [Upgrade modules](upgrade-modules.md) |
| Add a block with a tap menu | [Logistics › Block menus](logistics.md#block-menus) |
| Add a setting | [Interface › Settings](ui.md#settings) |
| Add a logic field | [Logic › Adding a field](logic.md#adding-a-field) |
| Write or change a guide | [Codex and texts › Guides](wiki-and-texts.md#guides) |
| Add a sound | [Sprites and sounds › Sounds](sprites-and-sounds.md#sounds) |
| Draw a sprite that looks like vanilla's | [Drawing sprites](drawing-sprites.md) |

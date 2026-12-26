<sub>[ECLIPSE developer docs](README.md) › Content</sub>

# Ores and minerals

<img src="../src/eclipse/content/materials/copper/chalcocite.png" height="48" alt="Chalcocite">&nbsp;
<img src="../src/eclipse/content/materials/lead/galena.png" height="48" alt="Galena">&nbsp;
<img src="../src/eclipse/content/machines/stampmill/stamp-mill.png" height="48" alt="Stamp Mill">&nbsp;
<img src="../src/eclipse/content/materials/nickel/pentlandite.png" height="48" alt="Pentlandite">

In ECLIPSE no drill gives metal. Every ore gives the real mineral it is made of, and machines refine the mineral into
metal: a little for free from the first minute, more per ore the further you take it. Adding an ore is one line on top
of its items; the basic refining, the drops and the Codex facts follow from it.

**Code** `src/eclipse/setup/Minerals.java` (the registry) &nbsp;·&nbsp; **Declared in** `MaterialFamily`
&nbsp;·&nbsp; **Generated in** the Stamp Mill and Ore Crusher &nbsp;·&nbsp; **Player guide** `assets/wiki/guides/05-metallurgy.md`

**On this page:** [The rule](#the-rule) · [A complete ore](#a-complete-ore) · [Declaring minerals](#declaring-minerals) ·
[What is generated](#what-is-generated) · [Refining further](#refining-further) · [The first minute](#the-first-minute) ·
[When it happens](#when-it-happens) · [For other mods](#for-other-mods) · [Tests](#tests) · [Checklist](#checklist)

## The rule

```mermaid
flowchart LR
    O["Ore or ore wall"] -- "drops" --> M["Mineral<br/>chalcocite"]
    M --> S["Stamp Mill / Ore Crusher<br/>1 metal per ore (generated)"]
    M --> R["Refining recipes<br/>1.25 to 3 per ore (written by hand)"]
    S --> X["Metal<br/>copper"]
    R --> X
```

1. **An ore drops a mineral, never a metal.** Copper ore gives chalcocite, nickel ore pentlandite.
2. **Every mineral is declared**, with the metal it refines into. That one declaration gives it its basic refining.
3. **No recipe makes a mineral.** Only ores give them, so refining can never turn metal back into ore and loop.
4. **Ores may drop something mined as it is** only if it holds no metal to refine: sand, coal, scrap, graphite,
   aetherite, fluorite, phosphate rock.

Two exceptions:

- AI bases have no Stamp Mill, so vanilla drills of AI teams mine the metal (`systems/EnemyMining`).
- With the setting "Vanilla ores drop metal", ores that dropped a vanilla metal before `Minerals.finish()` drop it again
  (`systems/VanillaRules`). Their minerals can't be mined in such a game, so nothing may be obtainable from those minerals
  alone; `VanillaRulesTest` checks everything in the research tree and in building costs.

| Metal | Mineral | Basic refining (2 minerals into) |
|---|---|---|
| Copper, lead, titanium, thorium, beryllium | chalcocite, galena, ilmenite, monazite, beryl | 2 metal |
| Tungsten, nickel, chromium, cobalt, molybdenum | wolframite, pentlandite, chromite, cobaltite, molybdenite | 2 metal |
| Platinum | native platinum; isoferroplatinum, cooperite | 2 metal; chemistry only |
| Gold | gold-bearing quartz | 1 gold (crushing frees only the coarse gold) |
| Aluminium | bauxite | chemistry only (Alumina Refinery) |

## A complete ore

```
src/eclipse/content/materials/zinc/
├── Zinc.java                  the metal, the mineral, the ore, texts, research, menu
├── zinc.png                   the metal
├── zincblende.png             the mineral
└── environment/
    ├── ore-zinc1.png           ore overlays (art/drafts/materials/ores.py)
    ├── ore-zinc2.png
    └── ore-zinc3.png
```

```java
public class Zinc extends MaterialFamily{
    public static Item zincblende, zinc;
    public static Block oreZinc;

    public Zinc(){
        text("zincblende", "Zincblende", "Zinc sulfide, what zinc ore is mined as.", """
            Zinc sulfide: every drill on zinc ore mines this, not zinc.
            """);
        text("zinc", "Zinc", "A soft metal for galvanizing and brass.", """
            ...
            """);
        text("ore-zinc", "Zinc Ore", "", """
            ...
            """);
    }

    @Override
    public void create(){
        zinc = new Item("zinc", Color.valueOf("a8b0b8")){{ hardness = 2; cost = 0.8f; }};
        zincblende = new Item("zincblende", Color.valueOf("6a5a48")){{ hardness = zinc.hardness; cost = zinc.cost * 0.6f; }};
        oreZinc = new OreBlock("ore-zinc", zincblende);       //the ore drops the mineral
        vein(oreZinc, 26f, 0.84f, 0.79f, 0.05f);              //where it forms (see Planets)
        mineral(zincblende, zinc);                            //zincblende refines into zinc
    }

    @Override
    public void research(Research r){
        r.after(Items.titanium, zinc);
    }

    @Override
    public void menu(Menu m){
        m.after(Items.titanium, zincblende);
        m.after(zincblende, zinc);
        m.after(Blocks.oreThorium, oreZinc);
    }
}
```

Give the mineral the metal's hardness, so the same drills mine it, and about 0.6 of its cost. Zinc then needs at least
two uses (recipes or building costs), like every material. Nothing else has to be registered: the folder is found by
itself (see [Adding content](adding-content.md)).

## Declaring minerals

In a material family's `create()`, after making the items:

| Call | Means |
|---|---|
| `mineral(zincblende, zinc)` | Crushing two gives two zinc. The usual case. |
| `mineral(goldBearingQuartz, gold, 1)` | A poor ore: crushing two gives one. At least 1. |
| `chemistryOnly(bauxite, aluminium)` | A mineral no crusher refines; only your chemistry recipes do. |
| `minedAsIs(aetherite)` | An ore drop that holds no metal: allowed, never refined. |

A metal may have several minerals (platinum has three). An ore's mineral is simply what its block drops. The **first**
mineral declared for a metal is its *fallback*: an ore anywhere that drops the bare metal drops the fallback instead.

Mistakes stop the game at startup, naming the content:

| Message ends with | Meaning |
|---|---|
| `declared twice` | The mineral was already declared. |
| `it is already a declared metal` / `... is a declared mineral, not a metal` | A mineral and a metal got mixed up. |
| `crushing must give at least 1 metal per two` | Use `chemistryOnly` instead of a yield of 0. |
| `it is marked minedAsIs` | The item is declared as an ore drop with no metal. |
| `declared too late` | Declared after the registry was finished (see [When it happens](#when-it-happens)). |

## What is generated

| From one declaration | Where |
|---|---|
| A **Stamp Mill** recipe: 2 minerals into the metal, tier 0, no power | `StampMill`, `generate` |
| An **Ore Crusher** recipe: the same, twice as fast; tier I for hardness 1, tier II for harder | `OreCrusher`, `generate` |
| Ores dropping the bare metal (vanilla's, other mods') drop the mineral | `Minerals.finish()` |
| Units that mined the metal mine the mineral | `Minerals.finish()` |
| The Codex's "Mined as a mineral" note on the mineral's and the metal's pages | `WikiTexts.mineralFacts` |
| Codex recipe tabs, the chain calculator, the production panel, logic, search | read from the recipes |
| Its lines in the translation blueprint | `TranslationsTest` |

A chemistry-only mineral gets everything but the two recipes. When a metal already has a crushable mineral, the
generated recipes of the ones declared after it are named by the mineral. The first keeps the metal's name, so adding
a mineral never renames a recipe that saves, schematics and logic already pick.

## Refining further

Everything beyond the basic 1:1 is ordinary recipes in the machines ([Machines › Recipes](machines.md#recipes)). The
machines know nothing about metals or minerals. Every metal climbs the same ladder, the numbers being metal per mined
ore:

| Route | Machine | Per ore | Tier |
|---|---|:-:|:-:|
| Basic | Stamp Mill, Ore Crusher (generated) | 1 | 0, I–II |
| Basic Recovery | Flotation Cell: 4 minerals and water into 5 metal and wastewater | 1.25 | I |
| Smelting | Blast Furnace (sulfides, heat 2, sulfur dioxide vented) or Electric Furnace (oxides, with graphite) | 1.5 | II |
| Chemical Leaching | Acid Leaching Vat into a solution, then a refining step | 2 (2.5) | III |
| Advanced Refining | Pressure Reactor into the same solution, half as much again, then the same refining step | 3 | IV |

A metal may stop early (thorium tops out at 2, titanium and beryllium at 2.5), but never skips a rung's machine or
changes its yield or tier. The refining step after a leach follows the metal's chemistry; copy the one that fits:

| Solution | Refining step | Metals |
|---|---|---|
| A sulfate | Electrolyzer: the metal, most of the acid back, a little spent acid, oxygen | copper, nickel, cobalt, chromium |
| A sodium salt (from sodium hydroxide) | Crystallizer with hydrochloric acid: an oxide and brine; Electric Furnace with hydrogen: the metal | tungsten, molybdenum |
| A chloride in hot brine | Crystallizer: crystals; Electrolyzer: the metal and chlorine back | lead |
| Others | Crystallizer or Solvent Extraction Unit into a solid, reduced in a furnace | titanium, beryllium, thorium |

Precious metals and aluminium refine by their own chemistry from Chemical Leaching on: aqua regia in the Platinum
Refinery, the Alumina Refinery.

The **Ore Processing Complex** does a mineral's whole Advanced Refining line in one recipe: the Pressure Reactor
leach and the steps after it, at half the speed, with only the reagents the line really uses up (what the refining
returns stays inside). Each recipe is `.named(mineral).learned()`: it runs only once the team has crafted the Pressure
Reactor recipe of the same name, whose `.milestone(...)` leaves a per-team record (`Recipe.route()`). A new Advanced
Refining recipe can get a complex recipe the same way; the "ore processing complex" test checks the name, the yield
and the speed.

Rules for new refining recipes:

- **Routes replace each other.** Each is a full chain from the mineral; never let one route's output feed a better one
  as a mineral (the "no recipe makes a mineral" test enforces it).
- **Metal per ore is a balance number; reagents follow the chemistry**, per mole of metal made, at 1 mol = 3 liquid
  units = 1 item. Write the reaction in a comment where it isn't obvious.
- **Byproducts go somewhere useful** (spent acid to regeneration, sulfur dioxide to the Absorption Tower), and toxic
  gases are `vented(...)` so a leak shows.
- **Name recipes by the mineral** (`.named(chalcocite)`) when the product is ambiguous in that machine.
- **Mark the top route** of a metal with `.milestone("refinery")`.
- **New solutions and crystals** go in the menu next to the other refining intermediates (`OreProcessing.menu`). One
  whose only job is the next step goes in the `intermediates` list of `ContentRulesTest`.
- Add the route to `eachRefiningRouteGivesItsMetalPerOre` in `MineralsTest`, which multiplies the yield through the real
  recipes.

## The first minute

A game may start with an empty core (Erekir's first sector does). So the **Stamp Mill** is free, needs no power and is
unlocked from the start, and with `feedsFromCore` it takes minerals out of a core it touches and puts the metal back.
Whatever brings the first ore in (a core unit mining by hand, a map's first drill), the mill against the core turns it
into the first metal. Its recipes come from the registry, so every new mineral works from the first minute too.

## When it happens

```mermaid
flowchart TD
    A["ECLIPSE loadContent<br/>families declare minerals; machines are created"] --> B["Other mods' loadContent<br/>may declare minerals"]
    B --> C["ModContentLoadEvent<br/>Minerals.finish(): ore drops, mining units; registry frozen"]
    C --> D["Content init<br/>Stamp Mill and Ore Crusher generate their recipes"]
```

The game fires `ModContentLoadEvent` once every mod has loaded its content and before any is initialized. The registry
is complete then, so the ore drops change before the ores' sprites are built, and the generated recipes include every
mod's minerals. After that, declaring a mineral fails with `declared too late`. The test harness fires the event
itself, between ECLIPSE's `loadContent` and content init, as the game does.

## For other mods

A mod that depends on ECLIPSE can add its own minerals through `eclipse.setup.Minerals`, in its `loadContent`:

```java
zinc = new Item("zinc", Color.valueOf("a8b0b8")){{ hardness = 2; }};
zincblende = new Item("zincblende", Color.valueOf("6a5a48")){{ hardness = 2; }};
oreZinc = new OreBlock("ore-zinc", zincblende);
Minerals.add(zincblende, zinc);              //or add(m, metal, perTwo), chemistryOnly(m, metal), minedAsIs(item)
```

| Promise | |
|---|---|
| Public methods | `add`, `chemistryOnly`, `minedAsIs`; reading: `isMineral`, `metalOf`, `basicYield`, `fallbackMineral`, `minerals`, `crushable`, `namedByMineral`, `allowedDrop`, `isMinedAsIs`, `finished`, `problem`. The registry's collections are private; the lists returned are copies. |
| When | In `loadContent`. After `ModContentLoadEvent` it throws `declared too late`. |
| Same rules | Your minerals are validated like ECLIPSE's and get the same generated recipes, drop rewriting and Codex facts. |
| Your ores | Make them drop your mineral. Only an ore that drops a *declared* metal is rewritten; your own metals are never touched (an ore dropping an undeclared metal only logs a warning). ECLIPSE doesn't place your ores; your map generation does. |
| Stability | Public from ECLIPSE 1.2. Changes to these methods are announced in the release notes. |

## Tests

All in `MineralsTest` (`test/eclipse/setup`); the stand-in dependent mod is `TestGame.DependentMod`:

| Check | Fails when |
|---|---|
| `everyOreDropsAMineralOrSomethingMinedAsItIs`, `crushableMineralsHaveCrushingRecipesAndChemistryOnlyOnesDoNot` | An ore drops something that is neither a declared mineral nor `minedAsIs`, or a crushable mineral lacks its Stamp Mill or Ore Crusher recipe (or a chemistry-only one has one). |
| `theRegistryRefusesMistakesAndARefusedOneChangesNothing`, `theCodexExplainsMineralsAndTheirMetals` | A duplicate, a mixed-up pair or a yield of 0 is accepted; the Codex facts are missing or wrong. |
| `noMachineMakesAMineral` | Any machine, any mod, outputs a declared mineral. |
| `aDependentModsMineralsGetTheGeneratedRecipesDropsAndMining` | A stand-in mod's mineral, declared after ECLIPSE's `loadContent`, misses its recipes, its drop rewrite, mining or Codex facts; its second copper mineral renames chalcocite's recipe; or a declaration after the event is accepted. |
| `aGameCanStartRefiningFromAnEmptyCoreOnEveryPlanet` | The Stamp Mill costs anything, needs research, is hidden on a planet, doesn't take from the core, or a vanilla metal's mineral can't be refined by it; or a mill against a core with chalcocite makes no copper. |
| `eachRefiningRouteGivesItsMetalPerOre` | A route's yield, multiplied through the real recipes, isn't what it should be. |

## Checklist

- [ ] The metal, the mineral (the metal's hardness) and the ore that drops the mineral, in one folder under `materials/`.
- [ ] `mineral(...)`, `mineral(..., perTwo)` or `chemistryOnly(...)` in `create()`.
- [ ] `vein(...)` if it should form on generated maps.
- [ ] Texts for all three, sprites for the metal and the mineral, ore overlays.
- [ ] At least two uses for the metal.
- [ ] Optional: refining recipes beyond 1:1, each route in `eachRefiningRouteGivesItsMetalPerOre`, the top one marked
  `.milestone("refinery")`.
- [ ] The Ores and Metals guide mentions it, if players should know where it comes from.
- [ ] The tests pass: `gradlew test` (see [Testing](../TESTING.md)).

---

<sub>[← Machines](machines.md) &nbsp;·&nbsp; [All pages](README.md) &nbsp;·&nbsp; [Turrets and combat →](turrets-and-combat.md)</sub>

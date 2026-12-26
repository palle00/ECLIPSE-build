<sub>[ECLIPSE developer docs](README.md) › Start here</sub>

# Adding content

Everything ECLIPSE adds lives in its own folder under `src/eclipse/content/<kind>/`: one Java file with the definition,
its texts and Codex page, its sprites, and any class only it uses. To add something, make a folder and put the files in
it. Nothing else needs changing.

**Code** `src/eclipse/content/` &nbsp;·&nbsp; **Base classes** `src/eclipse/defs/`

**On this page:** [From folder to game](#from-folder-to-game) · [The kinds](#the-kinds) ·
[Two kinds of definition file](#two-kinds-of-definition-file) · [Naming](#naming) · [Research](#research) ·
[Menu order](#menu-order) · [Checklist](#checklist)

## From folder to game

```mermaid
flowchart LR
    F["Your folder<br/>WireDrawer.java<br/>wire-drawer.png"] --> B["build.ps1<br/>lists the definition,<br/>copies the sprites"]
    B --> L["loadContent()<br/>Definitions.load()"]
    L --> C["create()<br/>makes the block"]
    L --> T["Texts<br/>name, description, Codex"]
    C --> R["Tech tree<br/>researchAfter()"]
    C --> M["Build menu<br/>menuAfter()"]
    R --> X["gradlew test<br/>checks it all"]
    M --> X
    T --> X
```

`build.ps1` walks the content folders and writes `DefinitionList.java`, which lists every definition file by the class
it extends. At load time `Definitions` makes each one, gives it its texts, and the tech tree and menu order place it.

## The kinds

| Folder | What goes there | The file extends |
|---|---|---|
| `materials/<family>/` | Items, liquids and ores, by family (copper parts, superalloy, acids...) | `MaterialFamily` |
| `machines/<name>/` | Production machines: anything that makes, processes or generates something | `Machine` |
| `drills/<name>/` | Drills | `BlockDefinition` |
| `turrets/<name>/` | Turrets, and blocks that only serve one (the Casing Fabricator) | `BlockDefinition` |
| `walls/<family>/` | Walls, by family (a wall and its large version) | `ContentFamily` |
| `transport/<family>/` | Belt and conduit tiers, the polymer liquid blocks | `ContentFamily` |
| `logistics/<name>/` | Sorters, filters, splitters, buffers, valves, the Flow Meter | `BlockDefinition` |
| `power/<name>/` | Batteries, heat exchange and storage | `BlockDefinition` |
| `augments/<name>/` | Upgrade module families (all tiers in one file), the coupler and assembler blocks | `ModuleFamily` / `BlockDefinition` |
| `support/<name>/` | Defence and support blocks: Wave Scanner, Unit Shield Beacon, Robot Dispatch Hub, World Engine | `BlockDefinition` |
| `cores/<family>/` | Core upgrades with their core units | `ContentFamily` |
| `units/<line>/` | A line of units, a few units that belong together, or an enemy faction (`swarm`, `tide`) | `UnitLine` |
| `planets/<planet>/` | A planet and its terrain | `ContentFamily` |

Each kind has a page with a full example: [Machines](machines.md), [Turrets and combat](turrets-and-combat.md),
[Units and factions](units-and-factions.md), [Planets](planets.md), [Upgrade modules](upgrade-modules.md),
[Logistics](logistics.md).

> [!TIP]
> A class only one definition uses goes in that definition's folder (the Rivet's `SpinTurret.java` sits next to
> `Rivet.java`). When a second definition needs it, move it to the root of the kind's folder, next to the other
> shared code (`content/logistics/RoutingBlock.java`).

## Two kinds of definition file

### BlockDefinition: one block

The constructor sets the texts; three methods do the rest.

| Member | What it is |
|---|---|
| `name` | Shown in menus and as the Codex title. Required. |
| `description` | One or two sentences for the build menu and the top of the Codex page. Required. |
| `wiki` | The Codex page, in the markup described in [Codex and texts](wiki-and-texts.md#page-text). |
| `create()` | Makes the block and stores it in a static field. Runs after every item, liquid, module and unit exists. |
| `researchAfter()` | What is researched just before it: a vanilla block, another definition's block, or an item. `null` keeps it out of the tech tree. |
| `menuAfter()` | What it comes right after in the build menu. |

`Machine` is a `BlockDefinition` with a `kind` of work, which sets its working sound, light and effects. Every
production machine uses it.

### ContentFamily: several things that belong together

The constructor gives each piece its texts with `text(name, title, description, wiki)`; `create()` makes them;
`research(r)` and `menu(m)` place them, one line each. Three specialised forms:

| Class | Adds |
|---|---|
| `MaterialFamily` | `vein(ore, scale, near, far, minDst)`: where its ores form on generated maps. `mineral(mineral, metal)`, `mineral(mineral, metal, perTwo)`, `chemistryOnly(mineral, metal)`, `minedAsIs(item)`: what its ore drops and what that refines into (see [Ores and minerals](ores-and-minerals.md)). Material families load before any other content. |
| `UnitLine` | `unit(...)` for texts, `counter(...)` for how to beat an enemy unit. Unit lines load before every block, so a block may build their units. |
| `ModuleFamily` | `text(module, title, description)` per tier, and one `wiki` page all tiers share. |

`text(...)` names the content without the `eclipse-` prefix the game adds (`"zinc"`, not `"eclipse-zinc"`).

> [!NOTE]
> Loading stops with an error if a family gives texts to content it never makes, so a typo in a name shows up the
> first time you start the game.

A family can also take over vanilla content: the tungsten family gives vanilla tungsten its Codex page with
`wiki(Items.tungsten, text)`. The item keeps vanilla's name and description.

## Naming

| What | Rule | Example |
|---|---|---|
| Content name (in `new GenericCrafter("...")`) | lowercase words joined by `-` | `wire-drawer` |
| Folder and package | the name without the dashes | `wiredrawer`, `package eclipse.content.machines.wiredrawer;` |
| Class | the name in CamelCase | `WireDrawer` |
| Static field | the class name starting lowercase | `wireDrawer` |
| Sprites | the content name | `wire-drawer.png`, `wire-drawer-glow.png` |

If the file uses a class with the same name (the `ChemicalReactor` block class, a turret's own `Bombard` class), add
`Definition` to the definition's class name: `ChemicalReactorDefinition`, `BombardDefinition`.

The game prefixes every name with `eclipse-`, so the Wire Drawer's full name is `eclipse-wire-drawer`. Use the full
name in guide files and logic, and the short one in Java. Other code reaches the content through its static field:
`WireDrawer.wireDrawer` with `import eclipse.content.machines.wiredrawer.*;`, or every field of a family at once with
`import static eclipse.content.materials.copper.Copper.*;`.

> [!WARNING]
> Never rename content once it is released. Saves, maps, schematics, logic programs and guides store it by name, so a
> renamed block disappears from every existing save.

## Research

`EclipseTechTree.load()` puts every definition in Serpulo's tech tree under the parent it names:

- a block definition under `researchAfter()`;
- a family's content under the parents its `research(r)` gives with `r.after(parent, content)`;
- units through `r.reconstructorLine(factory, tiers...)`: the first unit after its factory, each next one after the one
  before and its reconstructor, the way vanilla units are researched.

Items and liquids are unlocked by producing them, like vanilla's; upgrade modules are the exception, researched for
a cost from their recipe. Research costs come from the
build costs, as in vanilla. The three ECLIPSE planets and Erekir show the same Serpulo tree, so research is shared.

## Menu order

`MenuOrder` places ECLIPSE content right after the vanilla content it extends, instead of at the end of every list: the
Rivet sits right after the Duo. The build menu, core inventory, item pickers and database all list content by id, so
`MenuOrder` reorders the lists and renumbers the ids. Saves and maps store content by name, so renumbering never breaks
them.

A block names its place with `menuAfter()`. A family places its content in `menu(m)`:

```java
@Override
public void menu(Menu m){
    m.after(Nickel.nickel, sphalerite, zinc); //both right after nickel, in this order
    m.after(Blocks.oreThorium, oreZinc);       //the ore with the other ores (map editor)
}
```

The build menu shows a `Machine` with `chemistry = true` on its Chemistry tab (`ChemistryTab`), still in this order. Its
block's category stays `Category.crafting`.

Placed content can itself be an anchor, so a row of blocks points each at the one before it.

## Checklist

For anything new:

- [ ] A folder under the right kind, named after the content, with the `package` line to match.
- [ ] `name` and `description` (or `text(...)` for each piece of a family), and a Codex page.
- [ ] A place in the tech tree (`researchAfter()` or `research(r)`), unless it should be unlocked by producing it.
- [ ] A place in the menus (`menuAfter()` or `menu(m)`).
- [ ] An ore drops a mineral, never the metal, declared with `mineral(...)` or `chemistryOnly(...)`: the basic
  refining is then generated. See [Ores and minerals › Checklist](ores-and-minerals.md#checklist).
- [ ] Its sprites, named after the content (see [Sprites and sounds](sprites-and-sounds.md)).
- [ ] A `Machine` has a `kind`.
- [ ] A building with a tap menu uses `BlockMenu` (see [Logistics](logistics.md#block-menus)).
- [ ] A building that saves state raises `version()` for new fields and reads them only for newer revisions.
- [ ] The tests pass: `gradlew test` (see [Testing](../TESTING.md)).

The tests fail for content without a name, description or Codex page, a building without a tech tree or menu place,
and any missing sprite (`ContentRulesTest`, `AssetsTest`, `CodexTest`).

---

<sub>[All pages](README.md) &nbsp;·&nbsp; [Machines →](machines.md)</sub>

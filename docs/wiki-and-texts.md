<sub>[ECLIPSE developer docs](README.md) › Systems and interface</sub>

# Wiki and texts

Where every text lives, the bundle's keys, the markup wiki pages and guides use, and how the guide files are built.

**Content texts** the definition files &nbsp;·&nbsp; **Interface strings** `assets/bundles/bundle.properties`
&nbsp;·&nbsp; **Guides** `assets/wiki/guides/` &nbsp;·&nbsp; **Code** `src/eclipse/ui/WikiTexts.java`, `GuideChapters.java`

**On this page:** [Where each text lives](#where-each-text-lives) · [Bundle keys](#bundle-keys) · [Page text](#page-text) ·
[Guides](#guides) · [Search](#search) · [Translations](#translations)

## Where each text lives

```mermaid
flowchart LR
    D["Definition files<br/>name, description, wiki,<br/>text(...), counter(...)"] --> P["A content's wiki page"]
    G["Guide files<br/>assets/wiki/guides/"] --> GP["Guide pages"]
    B["bundle.properties<br/>interface, settings, stats,<br/>abilities, statuses"] --> UI["Every screen"]
    GM["The game's data<br/>recipes, stats, research"] --> P
```

| Text | Where |
|---|---|
| A block's name, description and wiki page | Its definition file: `name`, `description`, `wiki` |
| A family's content (items, liquids, units, modules, terrain) | The family's constructor: `text(...)`, `unit(...)`, a module family's shared `wiki` |
| How to beat an enemy unit | The unit line's constructor: `counter(unit, text)` |
| A vanilla item ECLIPSE takes over | The family's constructor: `wiki(Items.tungsten, text)` |
| Guides | `assets/wiki/guides/NN-id.md` |
| Everything else: interface strings, settings, stats, abilities, status effects, milestones | `assets/bundles/bundle.properties` |

Content texts are in the definition files so everything about a piece of content is in one place. The bundle holds what
no single definition owns. The mod ships English only.

## Bundle keys

| Key | For |
|---|---|
| `eclipse-<screen>.<what>` | Interface strings, grouped by screen: `eclipse-wiki.*`, `eclipse-production.*`, `eclipse-pause.*`, `eclipse-menu.*` |
| `setting.<key>.name`, `.description` | A setting (see [Interface](ui.md#settings)) |
| `stat.eclipse-<name>` | A stat line in a block's or item's stats |
| `ability.eclipse-<name>` | An ECLIPSE ability's name (see [Units and factions](units-and-factions.md#abilities)) |
| `status.eclipse-<name>.name`, `.description` | A status effect no single family owns (Etched, Jammed) |
| `eclipse-milestone.<id>` | A milestone's message |
| `<key>.mobile` | The phone version of a string that mentions keys, the mouse or hovering |

Use `Core.bundle.get(key)` for a plain string and `Core.bundle.format(key, values...)` for one with `{0}`, `{1}`
placeholders. For a phone version: `Core.bundle.get(mobile ? "eclipse-build.hover.mobile" : "eclipse-build.hover")`.

In `bundle.properties`, `\n` is a line break; keep each string on one line, as the file does.

> [!NOTE]
> `test.ps1` fails if the interface code asks for a key the bundle doesn't have, or if ECLIPSE content has no name or
> description anywhere.

## Page text

A wiki page (`wiki = """..."""`) and a guide use the same markup:

| Write | Shows as |
|---|---|
| A blank line | A new paragraph. A single line break stays a line break. |
| `[accent]Stage 2: titanium[]` as a paragraph's first line | A heading |
| `!tip Title\|text` | A hint box |
| `!warn Title\|text` | A box about a common mistake |
| `!next Title\|text` | A box about what to build next |
| `[accent]word[]`, `[lightgray]word[]`, `[#8fd8ff]word[]` | Coloured text (the game's colour tags) |
| Lines starting with `- ` or `1. ` | A list, shown as written |
| A program between two lines of three backticks | A code block. Tapping it copies the program, ready for the processor editor's Edit, Load from Clipboard. The tests check every code block parses as logic. |

From the Wire Drawer example:

```java
wiki = """
    Draws copper wire from copper plates, two wires per plate. Faster than the Extruder for wire alone.

    !tip Feed it from the Metal Press|One Metal Press makes enough plates for two Wire Drawers.
    """;
```

> [!TIP]
> Write what the block does and why a player would build it, the numbers that matter (rates, damage per second, range
> against something vanilla), and what comes before and after it. The page's header and tabs already show the recipe,
> stats, research and logic fields from the game, so don't repeat them.

## Guides

Each guide is one file in `assets/wiki/guides/`, named `NN-id.md`: `NN` is its place in the wiki's menu and `id` is how
the code refers to it (`start` for `01-start.md`).

| # | Guide | Icon | Chapters |
|--:|---|---|:-:|
| 01 | [Getting Started](../assets/wiki/guides/01-start.md) | `play` | 6, with checklists |
| 02 | [Universal machines](../assets/wiki/guides/02-industry.md) | `eclipse-assembler` | 1 |
| 03 | [Quality of Life](../assets/wiki/guides/03-qol.md) | `eclipse-flow-meter` | 1 |
| 04 | [Mechanical Components](../assets/wiki/guides/04-components.md) | `eclipse-titanium-gear` | 1 |
| 05 | [Ores and Metals](../assets/wiki/guides/05-metallurgy.md) | `eclipse-superalloy` | 1 |
| 06 | [Heat](../assets/wiki/guides/06-heat.md) | `eclipse-industrial-heater` | 1 |
| 07 | [Chemistry and Corrosion](../assets/wiki/guides/07-chemistry.md) | `eclipse-sulfuric-acid` | 1 |
| 08 | [Electronics](../assets/wiki/guides/08-electronics.md) | `eclipse-microchip` | 1 |
| 09 | [Power and Storage](../assets/wiki/guides/09-power.md) | `eclipse-industrial-battery` | 1 |
| 10 | [Smart Logistics](../assets/wiki/guides/10-logistics.md) | `eclipse-three-way-sorter` | 1 |
| 11 | [Augmentation](../assets/wiki/guides/11-augmentation.md) | `eclipse-production-accelerator-1` | 1 |
| 12 | [Robotics](../assets/wiki/guides/12-robotics.md) | `eclipse-logistics-drone` | 1 |
| 13 | [Defense and Waves](../assets/wiki/guides/13-defense.md) | `eclipse-unit-shield-beacon` | 1 |
| 14 | [Military](../assets/wiki/guides/14-military.md) | `eclipse-acid-mortar` | 1 |
| 15 | [Enemy Factions](../assets/wiki/guides/15-factions.md) | `eclipse-brood` | 5 |
| 16 | [Exploration and Environment](../assets/wiki/guides/16-exploration.md) | `eclipse-aetherite` | 1 |
| 17 | [Logic](../assets/wiki/guides/17-logic.md) | `micro-processor` | 1 |
| 18 | [Comparison Tables](../assets/wiki/guides/18-compare.md) | `eclipse-steam-turbine` | 1 |

### A guide file

```
---
title: Getting Started
icon: play
related: eclipse-gear-press, eclipse-extruder, eclipse-rivet
---
ECLIPSE turns Serpulo into a deeper industry...

!tip Every machine has a Build examples tab|Animated, ratio-correct setups with the real items on the belts.

## The first minutes
Copper, lead and graphite.

1. Build a [accent]Gear Press[] (copper into copper gears) and an [accent]Extruder[] (copper into wire).

!check eclipse-gear-press Build a Gear Press|Copper into copper gears, which most early ECLIPSE costs need.
!check eclipse-extruder
```

The header sits between two `---` lines:

| Key | Meaning |
|---|---|
| `title` | The guide's name in the menu and on its page |
| `icon` | A content name, ECLIPSE (`eclipse-gear-press`) or vanilla (`micro-processor`), or a UI icon (`play`); a book if left out |
| `related` | Content names, comma-separated, listed under the last chapter |

The text after the header is split into chapters at lines starting with `## `; each chapter is a tab. The text before
the first `## ` is the first chapter.

### Checklists

A line starting with `!check` adds a row to the chapter's checklist, which ticks itself off from the player's base. The
content name comes first. "What to do|Why" after it is optional; without it the row says "Build a" and the block's
name, with its description.

### Rules for guide text

> [!IMPORTANT]
> Phones read the guides too. Say "tap" for things a phone player taps, and mark desktop-only features "(desktop)", as
> `03-qol.md` does for its keybinds.

- Name keys by their default and say they can be rebound, or avoid them.
- Keep numbers to the ones that won't change with balance, or check them after a balance pass: unlike the page headers,
  guide text is not read from the game.

`test.ps1` parses every guide and checks the chapters, callouts and checklist rows (`wiki guides parse`).

## Search

`WikiSearch` matches names first, and for the material that matches best shows where it comes from and where it goes:
the ore mineral that yields it, the machines that make it, the ones that use it, each with why it matched. Nothing
needs registering: it reads the content and `MachineIO`.

## Translations

Translations are player-made files in `assets/Languages/`, named `bundle_<code>.properties` (`bundle_ru.properties`).
`setup/Languages.java` loads one at startup and lays it over the English texts:

| Key in the file | Replaces |
|---|---|
| Any key from `bundle.properties` | That interface string |
| `block.eclipse-x.name`, `.description` (also `item.`, `liquid.`, `unit.`, `status.`, `planet.`) | A content's name and description from its definition file |
| `wiki.eclipse-x` | A content's wiki page (a module family's page is keyed by its first tier) |
| `wiki.eclipse-x.counter` | How to beat an enemy unit |
| `eclipse.font` | The language's font: a Font setting id (`openmono`, `manrope`, `monospace`, `default` for the game's own) |

Translated guides go in `assets/Languages/guides_<code>/`, with the same file names as `assets/wiki/guides/`.

```mermaid
flowchart LR
    S["Language setting<br/>empty: the game's language"] --> R["Languages.load()<br/>start of loadContent"]
    R --> B["Interface strings<br/>over the English bundle"]
    R --> C["Languages.applyContent()<br/>content names, before MenuOrder"]
    R --> W["WikiTexts<br/>pages, tips, guides"]
```

The setting (Settings → ECLIPSE → Language) holds a code, or nothing to follow the game's language when a translation
exists for it. Like the game's own language, a change applies at the next start, because content gets its names while
loading. Lines a translation doesn't have stay English.

**Fonts.** `FontChoice.apply()` picks the font at the client load, after the translation is read. With the Font setting
on Default, the translation's `eclipse.font` is used. A picked font that lacks any letter the translation uses (Lexend
has no Cyrillic or Hangul) is swapped for the translation's font, or for the game's own font when it names none, so
text never mixes two fonts. Fonts ship in `assets/fonts` with their licence; the game's FreeType reads TrueType only.

`test.ps1` writes `assets/Languages/translation_blueprint.properties`: every translatable text in English, the
interface strings and then every content's name, description, page and tip, read from the loaded game. Translators
start from it, so they never need to read the code. The test also checks every translation reads and reports how
much of the blueprint it covers (`translations read`). `build.ps1` leaves the blueprint out of the jar.

---

<sub>[← Interface](ui.md) &nbsp;·&nbsp; [All pages](README.md) &nbsp;·&nbsp; [Sprites and sounds →](sprites-and-sounds.md)</sub>

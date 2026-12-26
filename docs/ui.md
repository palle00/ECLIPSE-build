<sub>[ECLIPSE developer docs](README.md) › Systems and interface</sub>

# Interface

<table>
<tr>
<td><img src="images/menu.png" alt="The ECLIPSE main menu"></td>
<td><img src="images/wiki.png" alt="The ECLIPSE Codex"></td>
</tr>
<tr>
<td align="center"><sub>Main menu</sub></td>
<td align="center"><sub>Codex</sub></td>
</tr>
</table>

Everything ECLIPSE draws on screen: menus, the Codex, the production panel, HUD extras, settings and keys, the shared
look, and how to hook into the game's own UI without breaking on a game update. Design for phones too: held upright the
screen is about 590 units wide, with no hover and no keys.

**Code** `src/eclipse/ui/`

**On this page:** [Where screens open from](#where-screens-open-from) · [Screens](#screens) · [HUD and world](#hud-and-world) ·
[The Codex](#the-codex) · [Settings](#settings) · [Keys](#keys) · [Look](#look) ·
[Hooking into the game's UI](#hooking-into-the-games-ui)

## Where screens open from

```mermaid
flowchart LR
    MM["Main menu"] --> PP["Play panel"]
    MM --> WK["Codex"]
    MM --> VS["Game settings,<br/>ECLIPSE section"]
    G["In a game"] --> PM["Pause menu"]
    G -- "I over a block" --> WK
    G -- O --> PD["Production panel"]
    G -- K --> SO["Stall marks"]
    PM --> ES["ECLIPSE settings"]
    PM --> WK
    PM --> PD
    PM --> SO
    WK --> PD
    PD -- "Show / Hide" --> SO
```

Keys are desktop only; on phones every screen is reached through the pause menu and the Codex.

## Screens

| Screen | Classes | Desktop | Phone | Notes |
|---|---|:-:|:-:|---|
| Loading screen | `EclipseLoading` | ✓ | ✓ | Replaces the game's loading renderer once ECLIPSE loads: the eclipse forms with the progress. Falls back to the game's screen if anything fails. |
| Main menu backdrop | `MenuBackdrop`, `EclipseArt` | ✓ | ✓ | The dark grid, light pulses, the eclipse and the logo. |
| Main menu | `EclipseMenu`, `PlayPanel`, `MenuSaves`, `MenuFooter`, `LitButton` | ✓ | | Continue, Play (the Play panel), a grid of the other buttons, What's New and a footer. Phones keep the game's buttons, faded in with the intro. |
| Pause menu | `PauseMenu` | ✓ | | Resume, then Settings, Codex, production panel, stall marks, Save/Load, Planet/Research, Host and Quit. Vanilla buttons it doesn't draw (and other mods') are kept, small, at the bottom left. Phones, the editor and map playtests keep the game's pause menu, with a Codex button added. |
| Settings | `EclipseSettings`, `EclipseSettingsDialog` | ✓ | ✓ | See [Settings](#settings). |
| Codex | `EclipseWiki`, the `Wiki*` classes, `GuideChapters`, `ChainGraph`, `LayoutGen`, `BuildLayout`, `BuildDiagram` | ✓ | ✓ | See [The Codex](#the-codex). |
| Production panel | `ProductionDialog`, `ProductionOverview`, `ProductionChains`, `ProductionPower`, `ProductionGraphs` (in `qol/production`) | ✓ | ✓ | Overview, Resources, Chains and Power tabs, all from `ProductionStats`, refreshed once a second. Chains: pick a material, then its chain's totals, the machines it needs against those built, and the flow to drag around. |
| Deployment intro | `DeploymentIntro` | ✓ | ✓ | About 7 s, instead of the game's core landing, when a new game starts (not PvP, not a loaded save). |
| Welcome | `WelcomeHint` | ✓ | ✓ | Once per install, a few seconds into the first game: where the Codex is, the keys, a button to Getting Started. |

## HUD and world

| Element | Class | Desktop | Phone | Notes |
|---|---|:-:|:-:|---|
| Core item list | `CompactCoreDisplay` | ✓ | ✓ | Replaces the game's; lists only vanilla items and ECLIPSE items in some building cost. |
| Stall marks | `StallOverlay` (in `qol/production`) | ✓ | ✓ | A frame coloured by the reason, and the missing item's icon, on every stopped machine. |
| Placement hints | `PlacementHints` (in `qol/production`), `LiquidArrows` | ✓ | | The heat a heater delivers, how many suppliers keep a machine fed; liquid output arrows. |
| Block search | `BlockSearch` | ✓ | ✓ | A search box over the build menu's grid. |
| Chemistry tab | `ChemistryTab` | ✓ | ✓ | A tab of its own in the build menu for machines with `chemistry = true`. To the game they stay in Crafting: its category is an enum a mod can't add to. |
| Live map | `LiveMap` | ✓ | ✓ | Zoomed far in, the map screen fades into the live game with scanlines. Pinch zoom on phones. |
| Block menus | `BlockMenu` | ✓ | ✓ | Keeps ECLIPSE block menus on screen and above the HUD. See [Logistics](logistics.md#block-menus). |
| Small screens | `FitDialog` (in `qol/common`) | ✓ | ✓ | Scales a full-screen dialog down when the screen is too small for it, never below half size. On the Codex, production panel, settings, welcome and What's New dialogs. |

## The Codex

`EclipseWiki` is one dialog with a sidebar (`WikiSidebar`: search, pinned and recent pages, the catalogue) and a page.
It opens on Browse (`WikiBrowse`): Getting Started's next step, the recent pages, the guides and the catalogue as tiles.
A screen narrower than 760 units (a phone held upright) has no sidebar: search moves above the page and the sidebar's
list moves onto Browse.

Every page has a header (`WikiHeader`: icon, name, tags, key numbers) and tabs. In a game, a line under the header
says how many of a block the base has and how many are stopped, or how much of a material it makes and uses, with a
button to the production panel.

| Page | Tabs |
|---|---|
| Machine | Overview · Recipes (cards with rates) · Build examples · Logic |
| Material | Overview (how to get it: the main line of its chain with a calculator, then every recipe that makes it) · Chain (the whole chain as a flow) · Uses (building costs, recipes that take it in, everything else) |
| Unit | Overview, with when it comes and how to beat it |
| Guide | One tab per chapter |

Every number on a page is read from the game, so it can't go out of date. The texts come from the definition files and
the guide files (see [Codex and texts](wiki-and-texts.md)).

### Build examples

```mermaid
flowchart LR
    R["A recipe"] --> LG["LayoutGen<br/>minimal setup,<br/>or a full hot-metal line"]
    LG --> BL["BuildLayout<br/>blocks on a tile grid"]
    BL --> BD["BuildDiagram<br/>animated picture"]
    BL --> BT["Build this<br/>schematic on the cursor"]
    BL --> TS["CodexTest<br/>builds it, checks the rate"]
```

`LayoutGen` makes a minimal setup per recipe (one machine, each input on its own belt or pipe, heaters facing it, a
power node, polymer conduits for acids) and, for a furnace whose product comes out hot, the full line into a Vacuum
Freezer. Because the examples come from the recipes, they follow every balance change.

Desktop keys in the Codex: Alt+arrows go back and forward, Ctrl+F searches, P pins, B builds the example shown, 1-9 pick
a tab. Every one also has a button.

## Settings

Every ECLIPSE setting is defined once in `EclipseSettings`:

| Setting | Key | Section | Kind |
|---|---|---|---|
| Compact core display | `eclipse-compact-core` | interface | toggle |
| Machine status line | `eclipse-machine-status` | interface | toggle |
| Placement hints | `eclipse-placement-hints` | interface | toggle |
| Build menu search | `eclipse-block-search` | interface | toggle |
| Live map | `eclipse-live-map` | interface | toggle |
| Milestone popups | `eclipse-milestone-popups` | notifications | toggle |
| Wave announcements | `eclipse-announcements` | notifications | toggle |
| Main menu backdrop | `eclipse-menu` | visuals | toggle |
| Main menu intro | `eclipse-menu-intro` | visuals | toggle |
| Deployment intro | `eclipse-intro` | visuals | toggle |
| Eclipse darkness | `eclipse-darkness` | visuals | percent |
| Planet terrain particles | `eclipse-terrain-particles` | visuals | toggle |
| Machine sounds | `eclipse-machine-sounds` | sound | percent |
| Vanilla building costs | `eclipse-vanilla-costs` | gameplay | toggle, off |
| Vanilla ores drop metal | `eclipse-vanilla-ores` | gameplay | toggle, off |

To add one:

1. Add a line to the list in `EclipseSettings`: `toggle(key, section)` (on by default) or `percent(key, section)`
   (100% by default).
2. Add `setting.<key>.name` and `setting.<key>.description` to `bundle.properties`.
3. Read it with `EclipseSettings.yourSetting.on()` or `.fraction()` (0-1).
4. If changing it must change content (machine sound volume, the status bar), do that in `EclipseSettings.apply()`,
   which runs at startup and whenever a setting changes. If it changes how the game plays, all players of a game must
   have the same: see [`VanillaRules`](systems.md#vanilla-costs-and-ores-as-a-setting).

On desktop the settings appear on the ECLIPSE tab of the ECLIPSE settings screen, which the main menu and the pause menu
open in place of the game's: its other tabs hold the game's own settings and those other mods added to the game's menu.
On phones they are an ECLIPSE section in the game's own settings. `EclipseSettings.announce()` (Wave announcements) decides
whether systems show info toasts such as "The Tide joins the waves: amphibious boats every 5th wave." and the start of
an eclipse.

> [!WARNING]
> Never change a setting's key once it is released, or every player loses their choice. The four oldest settings kept
> their original keys for that reason.

## Keys

Key bindings are made with `KeyBind.add(name, defaultKey, "eclipse")` in the mod's constructor, so the Controls menu
lists them under ECLIPSE:

| Key | Does |
|:-:|---|
| I | Opens the Codex page of the ECLIPSE block or unit under the cursor |
| O | Production panel |
| K | Stall marks on and off |
| Alt (hold) | Upgrade Section: upgrade a whole connected belt, conduit or wall line |

They are only registered on desktop; on phones the fields stay `null`. Show a key's current binding with
`EclipseWiki.keyName(bind)` (it gives "-" when unbound), never the default letter, since players can rebind it.

> [!IMPORTANT]
> Every feature with a key also needs a button, or phone players can't reach it.

## Look

| Class | What it holds |
|---|---|
| `EclipseStyles` | Every colour the screens use, and the frames and button styles built from them. UI code imports it statically (`import static eclipse.ui.EclipseStyles.*;`). |
| `EclipseWidgets` | Widgets the Codex and the production panel share: tags, headings, callouts, a chain's summary line. |
| `Numbers` | How numbers are written, so a rate reads the same in the Codex, the build examples and the production panel. |
| `QolStyles`, `QolWidgets`, `QolFonts`, `SizedIcon` | In `qol/common`: the part of the look the QOL mods share with ECLIPSE. `EclipseStyles` and `EclipseWidgets` extend the first two, so ECLIPSE's screens keep importing those; `QolFonts.provider` is `EclipseFonts.provider`, so the shared screens use the sharp text too. |
| `SizedIcon` | An icon drawn at exactly its cell's size. The game's icons are font glyphs that draw at the font's size whatever size they are given, so small ones need it. A button with an icon and words gets it from `QolWidgets.iconText`. |
| `EclipseArt` | The eclipse itself, shared by the main menu, the loading screen and the deployment intro. |

## Hooking into the game's UI

Several features reach into the game's own UI: private fields, the order of its HUD, the shape of its dialogs. A game
update can change any of that, so:

- **Install it through `CrashLog.optional(name, install)`** on `ClientLoadEvent`. If it throws, including linkage
  errors from a changed game class, the feature stays off, the log says why, and the game runs on.
- **Read private fields every frame with `PrivateField`.** It looks the field up once and throws at creation if a game
  update renamed it or changed its type (`ofType(...)`). For a one-off read, Arc's `Reflect` is fine.
- **Prefer a fallback to a crash.** `Milestones` shows its popup at once if the game's toast queue moved, and
  `PauseMenu` rebuilds vanilla's quit confirmation if it can't call it.

> [!TIP]
> After a game update, start the game and search the log (`saves\last_log.txt`) for `[ECLIPSE]` lines saying a
> feature stayed off.

---

<sub>[← Logic](logic.md) &nbsp;·&nbsp; [All pages](README.md) &nbsp;·&nbsp; [Codex and texts →](wiki-and-texts.md)</sub>

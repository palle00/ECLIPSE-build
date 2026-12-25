<sub>[ECLIPSE developer docs](README.md) › Content</sub>

# Logistics

<img src="../src/eclipse/content/logistics/threewaysorter/three-way-sorter.png" height="32" alt="Three-Way Sorter">&nbsp;
<img src="../src/eclipse/content/logistics/prioritymerger/priority-merger.png" height="32" alt="Priority Merger">&nbsp;
<img src="../src/eclipse/content/logistics/controlledsplitter/controlled-splitter.png" height="32" alt="Controlled Splitter">&nbsp;
<img src="../src/eclipse/content/logistics/linebalancer/line-balancer.png" height="32" alt="Line Balancer">&nbsp;
<img src="../src/eclipse/content/logistics/advanceditemfilter/advanced-item-filter.png" height="32" alt="Advanced Item Filter">&nbsp;
<img src="../src/eclipse/content/logistics/distributionhub/distribution-hub.png" height="32" alt="Distribution Hub">&nbsp;
<img src="../src/eclipse/content/logistics/batchgate/batch-gate.png" height="32" alt="Batch Gate">&nbsp;
<img src="../src/eclipse/content/logistics/smartunloader/smart-unloader.png" height="32" alt="Smart Unloader">&nbsp;
<img src="../src/eclipse/content/logistics/flowmeter/flow-meter.png" height="32" alt="Flow Meter">&nbsp;
<img src="../src/eclipse/content/logistics/reservevalve/reserve-valve.png" height="32" alt="Reserve Valve">

Routers that never lose or duplicate an item, how blocks are configured side by side, block menus that work on phones,
belts and conduits, and the Flow Meter.

**Code** `src/eclipse/content/logistics/` &nbsp;·&nbsp; **Base class** `BlockDefinition` &nbsp;·&nbsp; **Shared**
`RoutingBlock`, `ControlledSplitter`, `FilterRouter`, `LiquidValve`, `LogisticsBuffer` &nbsp;·&nbsp; **Menus**
`src/eclipse/ui/BlockMenu.java`

**On this page:** [RoutingBlock](#routingblock) · [Side configs](#side-configs) · [Block menus](#block-menus) ·
[Belts and conduits](#belts-and-conduits) · [Flow Meter](#flow-meter)

## RoutingBlock

`RoutingBlock` is the base of the pass-through item routers: the sorters, the hub, the merger, the splitter, the
balancer and the filter. It promises four things, and a new router must keep them:

| Promise | How |
|---|---|
| **No loss, no duplication** | An item is only accepted when `route(...)` finds a destination that takes it right now; otherwise it stays on the incoming belt. If the destination refuses between accepting and handling, the item waits in a one-item safety buffer (`held`). |
| **Finite throughput** | `itemsPerSecond` (30 by default) tokens per second; one item costs one token. |
| **Relative sides** | Sides are counted from the block's rotation, so rotating a building rotates its routes. `rel(other)` gives a neighbour's side, and `sides[side]` the buildings on it. |
| **Determinism** | `route(source, item, false)` only peeks; `route(source, item, true)` commits round-robin state. The server and every client make the same decisions only if peeking changes nothing. |

What happens to one item:

```mermaid
sequenceDiagram
    participant Belt
    participant Router
    participant Target as Destination
    Belt->>Router: acceptItem?
    Router->>Router: route(source, item, false), peek only
    alt a destination takes it now
        Router-->>Belt: yes
        Belt->>Router: handleItem
        Router->>Router: route(source, item, true), commit round-robin
        Router->>Target: item
        Note over Router,Target: if it refuses after all,<br/>the item waits in held
    else nothing takes it
        Router-->>Belt: no, the item stays on the belt
    end
```

The sides, for a block facing right:

| | **1** left | |
|:-:|:-:|:-:|
| **2** back | block → | **0** front |
| | **3** right | |

A router's building extends `RoutingBuild` and implements two methods:

```java
/** Whether items may enter from this neighbour. */
public abstract boolean acceptsFrom(Building source);

/** Destination for an item, or null to hold it on the incoming belt. commit = false only peeks. */
public abstract @Nullable Building route(@Nullable Building source, Item item, boolean commit);
```

| Helper | Does |
|---|---|
| `canPass(from, to, item)` | Whether `to` takes the item now, respecting the game's no-chaining rule for instant-transfer blocks |
| `firstOnSide(from, side, item)` | The first building on a side that takes the item |
| `markBlocked(side)` | Draws a red mark on a side that refused items (`drawBlocked()`) |
| `drawItemOnSide(item, side)` | Draws a configured route |

> [!NOTE]
> Like vanilla sorters these transfer instantly, so two of them can't feed each other directly; a belt goes between.

The game bends a belt or conduit towards a rotating block only at its front. A block that also gives out on other sides
overrides `rotatedOutput(fromX, fromY, destination)` with `LineJoins.closed(...)` (`content/transport/`) and its output
sides, or lines starting there are drawn straight, as if not connected. If the outputs depend on a setting, call
`LineJoins.refresh(building)` when it changes. A block that only takes items returns false from `outputsItems()`, so
passing belts run straight. `LineJoinsTest` checks these.

Two blocks show their state on the sprite: the Batch Gate draws the items waiting in its tray and slides its doors
(`batch-gate-door`, split into two halves) open while a batch leaves, and the Smart Unloader lights its three sockets in
the chosen items' colours.

## Side configs

A building set up side by side implements `RoutingBlock.SideConfig` (`apply(Point2)`, `reset()`). Call
`RoutingBlock.sideConfigs(block)` in the block's constructor and its configs work like this:

| Config | Meaning |
|---|---|
| `Point2` | One side's setting (`x` and `y` mean what the block decides) |
| `Point2[]` | All of them: what schematics and copy/paste carry |
| cleared | Back to the default on every side |

Have `config()` return the `Point2[]`, so copies keep every side. `ControlledSplitter`, `FilterRouter` and
`LogisticsBuffer` use it.

> [!WARNING]
> An item in a `Point2` is stored by its id, and ids shift when content is added, so a schematic saved with an older
> version may pick a different item.

## Block menus

The game puts a block's tap menu under the block, never keeps it on screen, and draws its build menu and the rest of the
HUD over it. On a phone held upright that hides tall or wide menus. `eclipse.ui.BlockMenu` fixes that:

```mermaid
flowchart LR
    O["Menu opens"] --> L["Lift it above<br/>the HUD"]
    L --> R{"Room under<br/>the block?"}
    R -- yes --> U["Place it under<br/>the block"]
    R -- no --> A["Place it over<br/>the block"]
    U --> K["Keep it inside<br/>the screen"]
    A --> K
    K --> C["Menu closes:<br/>put it back"]
```

Every ECLIPSE building with a menu uses it:

```java
@Override
public void updateTableAlign(Table table){
    BlockMenu.place(this, table);
}

@Override
public void onConfigureClosed(){
    super.onConfigureClosed();
    BlockMenu.restore();
}
```

`restore` puts the menu back where the game keeps it, so vanilla blocks' menus stay as they were.

> [!IMPORTANT]
> `RoutingBuild`, `AnimatedBuild` and `RecipeBuild` already have both overrides, so their subclasses need nothing. Any
> other building with `buildConfiguration` must add them.

The game sizes a menu only when it opens. If yours changes size while open (rows added, a report that grows), call
`table.pack()` after the change, or the menu spills out of its background and the on-screen check uses the old size
(see `FilterRouter.rebuild`, `WaveScanner`).

### Menu helpers

| Helper | Draws |
|---|---|
| `RoutingBlock.itemToggles(table, checked, pick)` | A toggle per item, six to a row, with a search box and names on hover, scrolling past six rows (there are far too many items for one screen) |
| `RoutingBlock.sideButtons(table, allowed, current, pick, allowHold)` | One toggle per allowed side, plus "hold" if asked |
| `RoutingBlock.resetButton(table, build)` | A Reset button that clears the building's settings |
| `ItemSelection.buildTable(...)` (the game's) | A single-item picker that already scrolls and has a search box |

Design menus for a touch screen held upright: about 590 interface units wide, with no hover and no keys.

## Belts and conduits

Belt and conduit tiers are families in `src/eclipse/content/transport/` (`conveyors`, `conduits`,
`polymerliquidblocks`).

| | Fastest ECLIPSE tier |
|---|--:|
| Belt | 60 items/s |
| Conduit | 6,000 liquid/s |

Each family also has two tiers of the blocks that cross and bridge them, so a faster belt or conduit needs a matching
junction and bridge. The vanilla ones cover the first tier: the junction and bridge conveyor are brought up to the
aluminium belt's 20 items/s (from about 13 and 11), the bridge and phase conduit down to the plated conduit's 3,000/s
(from 6,000):

| | Vanilla | Chromium | Carbide |
|---|--:|--:|--:|
| Junction | 20 items/s | 40 | 60 |
| Bridge conveyor | 20 items/s | 40 | 60 |
| Phase conveyor | 30 items/s | 40 | 60 |
| Bridge conduit | 3,000 liquid/s | 4,800 | 6,000 |
| Phase conduit | 3,000 liquid/s | 4,800 | 6,000 |

The chromium tier is for the chromium and superalloy belts and conduits, the carbide tier for the carbide and surge ones;
those belts and conduits place their tier's junction and bridge when dragged across something (`junctionReplacement`,
`bridgeReplacement`). The vanilla liquid junction holds no liquid: it hands it straight to the next block, so it is
always as fast as the conduits around it and needs no tiers. Throughputs are checked in `LogisticsTests.bridgeTiers`.

ECLIPSE routers are capped to match: the Small Logistics Buffer at 20 items/s, the Distribution Hub and Line Balancer
at 40, the Industrial Logistics Buffer at 60.

Polymer and metal conduits resist corrosion; ordinary ones don't (see [Game systems](systems.md#corrosion)).

## Flow Meter

The Flow Meter counts items per second passing through it, per material, with a `RollingSum`: a sum over a rolling
window kept in half-second slots, cleared lazily so nothing runs every tick. Logic processors can read it.

The Liquid Analyzer (`logistics/liquidanalyzer/`) does the same for a pipe: liquid from its back goes straight out of
its front, counted per liquid. `sensor @<liquid>` and `@totalLiquids` read units per second; `esensor liquid` the liquid.

---

<sub>[← Upgrade modules](upgrade-modules.md) &nbsp;·&nbsp; [All pages](README.md) &nbsp;·&nbsp; [Game systems →](systems.md)</sub>

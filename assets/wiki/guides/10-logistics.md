---
title: Smart Logistics
icon: eclipse-three-way-sorter
related: eclipse-three-way-sorter, eclipse-distribution-hub, eclipse-priority-merger, eclipse-controlled-splitter, eclipse-line-balancer, eclipse-smart-unloader, eclipse-batch-gate, eclipse-liquid-overflow-valve
---
ECLIPSE routers never lose or duplicate items: if an item's destination is full, the item waits on its belt instead of going somewhere wrong. Sides are relative to the block's rotation, so rotating a router rotates its routes. Like vanilla sorters, two instant routers need a belt between them.
- [accent]Three-Way Sorter / Distribution Hub[]: send chosen items left, front or right, with a fallback side.
- [accent]Advanced Item Filter[]: an allow or deny list; passing items go straight, the rest to the sides.
- [accent]Priority Merger[]: merge three lines by priority or in turns.
- [accent]Controlled Splitter / Line Balancer[]: split one line evenly, by ratio (for example 2:1) or by priority.
- [accent]Logistics Buffers[]: smooth uneven supply, optionally keeping a reserve.
- [accent]Batch Gate[]: release items in batches.
- [accent]Smart Unloader[]: unload up to three chosen items.
- [accent]Liquid valves[]: overflow, balance, or keep a reserve in a tank.

Faster belts and conduits (aluminium up to surge) carry far more than vanilla ones. Junctions and bridges have to keep up too:
- Vanilla junction, bridge and phase conveyor: 20, 20 and 30 items per second, enough for the aluminium belt.
- [accent]Chromium[] junction, bridge and phase conveyor: 40 items per second, for the chromium and superalloy belts.
- [accent]Carbide[] junction, bridge and phase conveyor: 60 items per second, for the carbide and surge belts.
- Bridge and phase conduits: vanilla 3000 liquid per second, chromium 4800, carbide 6000. The vanilla liquid junction keeps up with any conduit.
Drag a chromium or faster belt across another belt or a gap and it places its own junction and bridge.

[accent]Flow Meter:[] a cheap block you put into a belt; it shows how many items per second pass.
[accent]Liquid Analyzer:[] the same for pipes; it shows which liquid passes and how much per second.
[accent]Self-Sealing Conduit:[] a silicone-sealed pipe that holds its liquid at an open end instead of spilling it, and seals its own damage.
[accent]Upgrade Section[] (desktop): select a better belt, conduit or wall, hold Alt (rebindable in Controls) over an existing line and click: the whole connected line or wall gets replacement plans, built normally.

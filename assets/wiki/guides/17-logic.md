---
title: Logic
icon: micro-processor
related: eclipse-assembler, eclipse-orbital-weapons-platform, eclipse-wave-intelligence-scanner, eclipse-world-engine, eclipse-flow-meter, eclipse-augmentation-coupler
---
Processors can read and drive most ECLIPSE machines.

[accent]Vanilla instructions[]
- [accent]sensor r machine @config[]: the product of a universal machine's recipe. @heat and @progress work too.
- [accent]control config machine @eclipse-titanium-gear[]: picks a recipe (keeps the overclock).
- [accent]control shoot platform x y 1[]: aims the Orbital Weapons Platform, like a turret.
- [accent]sensor r meter @copper[]: items per second through a Flow Meter.
- [accent]sensor r analyzer @water[]: liquid per second through a Liquid Analyzer; [accent]esensor r analyzer liquid[] the liquid.

[accent]ECLIPSE instructions[] (in the editor's Block and Operation lists)
- [accent]esensor result block field[]: status, stalled, missing, recipe, overclock, heat, pressure, catalyst, charge, stored, stage, targetX/Y, waveGround/Air/Boss/Time, modules, filter, spent, leaking. Every block page lists what it answers.
- [accent]econtrol overclock|recipe|target block value [y][]: sets overclock, recipe or the platform target. The block must be linked, as with control.
- [accent]recipe result item field index[]: what the ECLIPSE machine making an item needs: machine, time, amount, power, tier, inputs, input #, inputAmount #.

[accent]Examples[] (tap one to copy it, then open the processor and use Edit, Load from Clipboard; link the blocks first)

[lightgray]Overclock only while power is spare:[]
```
sensor stored node1 @powerNetStored
sensor cap node1 @powerNetCapacity
op div f stored cap
op greaterThan spare f 0.8
op mul lvl spare 2
econtrol overclock assembler1 lvl 0
```

[lightgray]Make gears or plates, whichever the core has less of:[]
```
sensor g core @eclipse-titanium-gear
sensor p core @eclipse-titanium-plate
jump 5 lessThan g p
control config press1 @eclipse-titanium-plate
end
control config press1 @eclipse-titanium-gear
```

[lightgray]Light a lamp when a machine is stuck:[]
```
esensor bad assembler1 stalled
control enabled illuminator1 bad
```

[lightgray]Orbital strike on the strongest enemy in range (link the platform):[]
```
radar enemy any any maxHealth platform1 1 u
jump 0 equal u null
sensor x u @x
sensor y u @y
control shoot platform1 x y 1
```

[lightgray]Warn before a big wave:[]
```
esensor n scanner1 waveGround
esensor t scanner1 waveTime
print "Next wave: "
print n
print " ground units in "
print t
printflush message1
```

[lightgray]Warn when a machine vents toxic gas:[]
```
esensor gas tower1 leaking
jump 0 equal gas null
print "Venting "
print gas
printflush message1
```

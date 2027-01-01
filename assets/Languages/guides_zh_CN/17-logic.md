---
title: 逻辑
icon: micro-processor
related: eclipse-assembler, eclipse-orbital-weapons-platform, eclipse-wave-intelligence-scanner, eclipse-world-engine, eclipse-flow-meter, eclipse-augmentation-coupler
---
处理器可以读取并操控大多数 ECLIPSE 机器。

[accent]原版指令[]
- [accent]sensor r machine @config[]：读取通用机器当前配方产出的物品。@heat 和 @progress 同样可用。
- [accent]control config machine @eclipse-titanium-gear[]：选择配方（保留超频设置）。
- [accent]control shoot platform x y 1[]：让轨道武器平台像炮塔一样瞄准目标。
- [accent]sensor r meter @copper[]：读取流量计中铜的每秒流量。
- [accent]sensor r analyzer @water[]：读取液体分析仪中水的每秒流量；[accent]esensor r analyzer liquid[]则返回该液体的种类。

[accent]ECLIPSE 指令[]（位于编辑器的“方块”和“操作”列表中）
- [accent]esensor result block field[]：可查询 status、stalled、missing、recipe、overclock、heat、pressure、catalyst、charge、stored、stage、targetX/Y、waveGround/Air/Boss/Time、modules、filter、spent、leaking。每个方块的页面都会列出它可查询的字段。
- [accent]econtrol overclock|recipe|target block value [y][]：设置超频、配方或平台目标。与 control 一样，方块必须先连接。
- [accent]recipe result item field index[]：查询生产某物品的 ECLIPSE 机器所需的信息：machine、time、amount、power、tier、inputs、input #、inputAmount #。

[accent]示例[]（点击任一示例即可复制，然后打开处理器并使用“编辑”→“从剪贴板加载”；请先连接方块）

[lightgray]仅在电力有富余时超频：[]
```
sensor stored node1 @powerNetStored
sensor cap node1 @powerNetCapacity
op div f stored cap
op greaterThan spare f 0.8
op mul lvl spare 2
econtrol overclock assembler1 lvl 0
```

[lightgray]制造齿轮或金属板，哪种在核心中的库存更少就造哪种：[]
```
sensor g core @eclipse-titanium-gear
sensor p core @eclipse-titanium-plate
jump 5 lessThan g p
control config press1 @eclipse-titanium-plate
end
control config press1 @eclipse-titanium-gear
```

[lightgray]机器卡住时点亮一盏灯：[]
```
esensor bad assembler1 stalled
control enabled illuminator1 bad
```

[lightgray]对范围内最强的敌人发动轨道打击（请先连接平台）：[]
```
radar enemy any any maxHealth platform1 1 u
jump 0 equal u null
sensor x u @x
sensor y u @y
control shoot platform1 x y 1
```

[lightgray]在大波次到来前发出警告：[]
```
esensor n scanner1 waveGround
esensor t scanner1 waveTime
print "Next wave: "
print n
print " ground units in "
print t
printflush message1
```

[lightgray]机器排放有毒气体时发出警告：[]
```
esensor gas tower1 leaking
jump 0 equal gas null
print "Venting "
print gas
printflush message1
```

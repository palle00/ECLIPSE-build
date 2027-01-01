---
title: 热量
icon: eclipse-industrial-heater
related: eclipse-industrial-heater, eclipse-electric-heater, eclipse-geothermal-heat-tap, eclipse-thermal-storage, eclipse-heat-exchanger
---
!warn 加热器只有整条边贴住机器时才能提供全部热量|热量按接触的格子共享：一台 2x2 加热器若有一半悬在 3x3 高炉外，就只能提供一半热量。对 3x3 机器，每条边只能放下一台 2x2 加热器。

许多 ECLIPSE 机器需要 [accent]热量[]，与塞普罗的较新方块使用同一套热量系统。机器会在属性中显示所需热量；热量不足时，它会减速运转，甚至完全停止。带热量配方的通用机器（例如高炉）在热量低于配方需求时会彻底停机。

[accent]热源[]会从朝向的一侧输出热量，因此请将它们对准机器：
- [accent]工业加热器[]：燃烧甲烷；废气为烟气。
- [accent]电加热器[]：将电力转化为热量，无需燃料。
- [accent]地热采热器[]：免费的热量，但只能建在热岩或岩浆岩上。
- [accent]裂变反应堆[]：为锅炉提供极其庞大的热量。

[accent]传输热量：[] [accent]热交换器[]从后方和两侧收集热量，并从前方输出，因此一台加热器可以为拐角另一侧的机器供热。有些反应会释放废热，可借此回收。[accent]储热器[]则像带储热库的热交换器：燃料耗尽后还能继续供热一段时间。

[accent]热量发电：[] [accent]工业锅炉[]利用热量将净化水变为蒸汽，[accent]蒸汽轮机[]再将蒸汽转化为电力，并回收大部分水。

[accent]放置加热器：[]其前方的方块会被描边，并显示它将获得多少热量以及需要多少热量。

---
title: 通用机器
icon: eclipse-assembler
related: eclipse-gear-press, eclipse-assembler, eclipse-circuit-assembler, eclipse-blast-furnace, eclipse-electric-furnace, eclipse-electrolyzer, eclipse-chemical-reactor, eclipse-pressure-reactor, eclipse-vacuum-freezer, eclipse-flotation-cell
---
大多数 ECLIPSE 生产都由[accent]通用机器[]完成：一台机器，多种配方。齿轮冲压机制造所有齿轮，组装机制造所有零件，电解槽包办所有电解工艺。

[accent]选择配方：[]点击机器并选择产物（桌面端先将鼠标悬停在选项上可预览配方）。选中后，配方会完整显示：输入、输出、电力等级、热量、压力、催化剂和时间，并提供选择其他配方或清除配方的按钮。逻辑处理器可通过[accent]control config[]指令并指定产物来设置配方；蓝图也会复制该配方。

[accent]自动模式：[]未选择配方的真空冷冻机会依次冷却送来的任何高温材料，因此混合传送带不会让它堵塞。

[accent]电力等级：[]每个配方都有等级：I 30 电力/秒，II 120，III 480，IV 1920，V 7680。只有当电网全额满足该需求时，机器才会运行；低于要求就会停机（状态栏会显示它需要多少、电网又提供多少）。

[accent]超频：[]等级 I 到 III 每升一级速度翻倍，耗电分别为原来的 5 倍、30 倍和 200 倍。等级 III 只适合电网非常强劲时的少数关键机器。生产加速模块可在此之上叠加，其额外耗电会随超频等级提高。

[accent]热量、压力与催化剂：[]部分配方需要相邻加热器提供的热量、耗电建立的压力，或机器内的催化剂物品。缺少什么，状态栏都会告诉你。

[accent]高温金属：[]ECLIPSE 熔炉产出的金属和玻璃出炉时处于高温状态，使用前必须在[accent]真空冷冻机[]中用低温流体冷却。

[accent]制造深度：[]金属先被加工成板材、棒材、线材和箔材，再制成螺栓、圆环、弹簧、电阻器和晶体管，随后组装成电动机、泵组、活塞和传感器，最终成为组件。每个物品页面都有[accent]配方树[]，列出每秒 1 个产量所需的完整生产链、原材料及所需机器。

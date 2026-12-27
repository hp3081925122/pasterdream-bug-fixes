> This non-invasive addon fixes known bugs, crashes, and performance bottlenecks—especially common issues stemming from MCreator-generated boilerplate and template limitations—alongside gameplay, datapack, and asset fixes, without modifying the original mod.

**PasterDream Bug Fixes** is a lightweight bug-fix and performance addon for **PasterDream**, resolving crashes, multiplayer conflicts, container exploits, and rendering issues while keeping the original gameplay intact.

## What It Fixes
- **Stability & Multiplayer**: Fixes dedicated server crashes, stalled delayed tasks, false End-credits triggers when changing dimensions, and client preview-world terrain crashes; isolates workshop forge/anvil recipes per block and synchronizes Dream Cauldron crafting safely across players and reloads.
- **Performance & Summon Caps**: Optimizes frequent entity scans, idle dungeon ticks, and redundant syncing; lowers oversized entity tracking ranges, adds configurable summon caps for low-sanity and repeatable mob summons, and streams large audio files.
- **Bags, Containers & Automation**: Fixes offhand Storage Bag opening, bag-in-bag exploits, Blueprint paging sync, and structure chest loot generation; protects output, bucket-return, and restricted slots on the Dream Cauldron, Shadow Blast Furnace, Accumulator, Dream Spawner, and workshop blocks from hoppers/pipes.
- **Combat, Effects & Game Modes**: Fixes attribute stacking glitches on buffs like Prayer, prevents armor set cleanup from wiping external Health Boost or upgraded effects, restores the prior game mode cleanly when leaving protected zones or arenas, and fixes vulnerability scaling, charge AI, and repeated one-time interactions.
- **Maps, Tools & Assets**: Adds map colors to 271 invisible blocks for Xaero's and vanilla maps, fixes block lighting glitches, restores standard mining/stripping tags and shear/mob drops, repairs broken model/animation references, and localizes container titles and messages.

Main options are configurable in `config/pasterdreambugfix-common.toml`.

---

> 本模组为非侵入式外部修复补丁，旨在解决原模组运行时的各类 Bug、崩溃与性能瓶颈（尤其是 MCreator 自动生成模板代码所带来的固有通病），同时涵盖玩法漏洞、数据包与资源修复，不修改原模组本体。

**PasterDream Bug Fixes（帕斯特之梦 Bug 修复）** 是面向 **帕斯特之梦（PasterDream）** 的轻量级修复与性能优化附属，在不改变原模组核心玩法的前提下解决崩溃、多人冲突、容器漏洞与资源异常。

## 修复内容
- **稳定性与多人同步**：修复专服崩溃、延迟任务积压、跨维度误弹通关界面及预览世界触发地形生成异常；工坊锻炉与铁砧按设备独立保存原胚并支持存档重载，梦境锅结算改为同锅统一校验。
- **性能与刷怪控制**：优化高频实体检测、地牢入口空转与冗余发包，收敛过大的实体追踪距离，为低理智及可重复召唤生物增加可配置数量上限，并为大体积音效启用流式加载。
- **背包、容器与自动化**：修复副手开储物袋、储物袋套娃、蓝图翻页同步及结构箱战利品生成问题；为梦境锅、暗影高炉、蓄能器、梦境刷怪方块与工坊设备补全漏斗/管道槽位限制，防止吞物品或复制刷怪蛋。
- **战斗、效果与模式安全**：修复祈愿等效果属性异常、套装卸除误删外部生命提升或同刻升级药水，修复离开竞技场与守护区域错误改回生存模式，并修正易伤倍率、冲锋目标丢失及一次性交互重复结算。
- **地图、工具与资源补全**：为 271 个隐形方块补齐地图色（适配 Xaero 与原版地图），修正部分方块遮光错误、挖掘与去皮标签、剪刀与实体掉落、模型动画路径引用，并补齐容器与提示文本本地化键。

主要开关可在 `config/pasterdreambugfix-common.toml` 中调整。

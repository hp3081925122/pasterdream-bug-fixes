# 帕斯特之梦 1.20.1 逐类核查

原包 beta0.4.2，CurseForge 文件 7461701，内部标记 0.3.5.7。采用 Forge 47.4.23、Java 17 和官方映射。补丁是独立附属。

## 如何复核

1. 在 [顶层类逐项记录](顶层类逐项记录.tsv) 过滤类名、批次、共性规则或补丁名。每行把匿名类、内部类合并到所属外部类。524 个过程按名称分为 175、175、174 三批。
2. 在 [内部类与顶层类明细](内部类与顶层类明细.tsv) 用完整名称核对具体目标，例如 procedures/BlackBeetleMotherPr0Procedure$1。省略 net/pasterdream/ 前缀。结构指纹根据父类和方法调用顺序生成，便于比较类似模板。
3. 在 [关键调用位置](关键调用位置.tsv) 筛选发起方法和被调用方法。行号取自原始 class 的 LineNumberTable。本文引用 Java 行号的地方使用映射后的反编译文件，二者行号可能不同。
4. [多人性能实测](性能量化.md) 给出各轮指标和采样记录。[交互图表](性能对照.html) 可切换五种指标。[修复记录](../扫描与修复记录.md) 末尾保留 70 项逐条结论，另见[原包命中计数](工坊续审.md)与[跨刻物品回溯](全局物品回溯.md)。

## 覆盖与边界

读取 JAR 中 2,829 个 class，和 1,814 份反编译顶层源码按路径匹配。提取 15,857 个方法（含编译器生成方法和构造器）、71,225 处方法调用及动态调用目标，记录 587 处向后跳转。原包类间的不同直接调用关系共 3,296 对。表中列出 15,795 个重点调用位置。反射、事件注册、数据驱动和外部模组调用未必形成直接边。

157 个 Mixin 配置项包括仅对早期蓝图样本生效的目标、原版及 Forge 接口和双端专用项。当前原包有 599 个字节码类被补丁直接指向，其中 538 个顶层类、61 个内部类。合并内部类后涉及 548 个顶层源码文件。这是静态目标集合，运行时加载数与 Bug 数另计。

所有类都做了源码与字节码索引、规则匹配和入口关联。人工复核集中在高频入口、可变数据、跨刻任务、投射物归属及双端调用链。结构指纹或无命中不能证明运行时行为正确。静态写入不含类初始化，也无法表示经引用修改集合或对象的情况。

## 本轮逐链核查

|入口及证据|判断和处理|验证范围|
|---|---|---|
|DreamCauldronGuiButtonMessage 第 66 行进入 DreamCauldronRecipePr0Procedure|五条配方各有立即扣液、58 刻减料、59 刻写槽和 60 刻弹出。按启动时的方块实体保存回调，在第 60 刻一起校验及执行，避免重复启动和换料扣错。前两次音效继续按原时间播放。|测试并发点击、替换原料。五种配方共用的注入点按 5、5、10 处约束。|
|DreamSpawner0Block 第 110 行至 DreamSpawner0Pr2Procedure|旧路径把主手栈直接赋给可提取的槽。右键样本独立保存，保留玩家物品。普通拆除回收真实槽，耗尽变种转换保持不变。原有非蛋物品跳过类型转换。|测试样本重载、真实槽优先、自动化输入。|
|DreamAccumulatorTileEntity.canPlaceItem 与 DreamAccumulatorGuiMenu|吸附剂只允许放入槽 1，槽 0 只出不进。原过程用可修改处理器直接写入产物，避开外部插入校验。|检查槽位谓词及原产出路径。|
|ShadowBlastFurnaceBlock 第 166 行注册 blastingTick|主副产物两处 isSameItem 均改为比较标签。无生产状态且物料及容器输入均为空时跳过流体模拟。|异标签阻塞、清空后继续出料通过。|
|AttributesMindhandPr0Procedure 第 42 至 122 行|四处数值被按布尔值截断。按主手事件本地读取数值，保留七个 UUID、倍率、物品标签与附魔条件。|测试 0.5、256 和副手。|
|ShadowBreathItem 第 25、44、60 行|写入动态键却读取字面量 name，修正为同一键，换档才写入，客户端不清除服务端状态。|校验攻击 1、2、4 三档修饰符。|
|ShadowSwordItem 第 70、103 行和中文被动说明|零值与缺失标签分开处理。达到或离开上下限必更新。缺失时不因查询创建数据。|主手修饰符、预览前后标签和客户端零理智实测。|
|ClientEvent 第 104 行|钓竿 cast 模型谓词使用只读标签。|客户端持有占星者的祈愿，服务端查询物品仅有 id 和 Count。|
|MeltDreamEnergyCapability 第 151 至 166 行|两端允许刚好扣清。拒绝负值与非有限数。两套能力增量只有实际数值变化才同步。|精确余额、余额不足、负消耗和预测端。多人场景另核对服务端扣费与饱和增量。|
|SanCapability.IsSanCheckSystem|专服直接取本服游戏规则，避免 ASM 计算两端汇合类型时解析 Minecraft 客户端。集成服沿用原判定。|专服启动实际暴露该异常，修正后回归通过。|
|SanDataMessage、MeltDreamEnergyDataMessage 和 OnBossDeathMessage|三个下行消息核对方向，能力整包在退出世界或缺 NBT 时跳过。|专服及集成服加载、进世界同步，未做异常网络流量测试。|
|AmarokUtil 第 41 至 58 行|独立检查左右 UUID，右手消失不清掉左手 ID。语言切换后刷新名称。|物理客户端用原实体翻译键创建成对 Boss 栏，依次移除右侧、左侧，核对三张截图。|
|CalleCard1Item 第 35 行、CalleCard6Item 第 39 行、TruestMoltengoldWandProjectileEntity 第 74 行|前两处传使用者，后一处依次传被击中者和弹主。三处在弹体加入世界前补归属。落星裂隙入口只有坐标，保留环境弹。|核对调用参数、描述符及 Mixin 应用。未逐一实战统计击杀归属。|

## 复核后未改动的候选

- 31 个自定义死亡过程和死亡时长档均已核对。原版 LivingEntity.die 经 dropAllDeathLoot 调用 dropExperience，死亡动画结束时再次调用会重复结算。
- BlackBeetleMotherPr0Procedure$1 已有 SkillReadMixin，200 刻复位的 lambda 也有 BeetleResetMixin。若只把锁持久化，重启丢失的复位任务可能使技能永久锁死，保留原补丁的实体重载重置行为。
- 75 个容器的 loadAllItems、saveAllItems 成对出现。反编译中 setItems 的同名参数不能据此判定自赋值，字节码使用传入对象。19 个菜单复核有效性及移动范围。16 个箭类检查拾取与显示物，43 个药水类中 7 种涉及 17 对基础属性修改，沿用已有修饰符补丁。
- ShadowBlastFurnaceRecipePr0Procedure 只由 ShadowBlastFurnacePr2Procedure 直接引用，后者没有原包直接入口。共发现 21 个无外部类直调且没有事件注解的过程，均保留在索引中。三个叶片装饰器继承原版 LeaveVineDecorator，不能凭泛型名称断言注册错误。
- 100 个类有 399 处延迟入队，60 个类有 129 处区域查询，68 个类有 266 处取或创建标签。触发频率需结合实际调用者判断。同一次执行的多分支、静态配方以及无直接入口过程均包含在计数中。
- 保留依赖距离顺序的命中及搜寻算法。压力场景专门选用只对玩家施加休息效果的 QymDoll0Pr1Procedure。

## 按包统计

|包|顶层|内部及匿名|方法|调用点|直接补丁目标|
|---|---:|---:|---:|---:|---:|
|根包|11|2|48|474|6|
|block|334|53|3149|8934|17|
|block/display|35|35|245|350|0|
|block/entity|79|3|1695|4360|75|
|block/listener|1|0|37|141|0|
|block/model|70|0|490|490|70|
|block/renderer|70|0|210|350|0|
|capability|2|4|88|244|2|
|client|1|0|8|31|1|
|client/gui|19|1|189|516|16|
|client/model|4|0|20|65|0|
|client/particle|34|34|251|372|0|
|client/renderer|44|0|289|589|3|
|command|3|0|41|347|1|
|communication|3|2|36|95|2|
|configuration|2|0|4|75|0|
|data|2|0|6|461|0|
|enchantment|2|0|6|2|0|
|entity|51|46|1402|5477|53|
|entity/layer|8|0|32|64|0|
|entity/model|32|0|230|280|32|
|event|4|2|24|115|4|
|fluid|2|4|28|43|0|
|fluid/types|2|2|12|34|0|
|init|34|19|1211|7612|3|
|item|307|100|1718|5875|59|
|item/inventory|17|17|221|408|4|
|item/model|5|0|35|35|5|
|item/renderer|2|0|26|106|0|
|jei|1|0|5|33|0|
|jei/claypot|2|0|10|30|1|
|jei/dreamcauldron|2|0|10|55|1|
|jei/shadowblastfurnace|2|0|12|57|1|
|jei/weaponworkshop|2|0|11|225|1|
|mixin|2|0|3|3|0|
|network|18|0|124|442|16|
|potion|43|7|200|225|7|
|procedures|524|545|3222|29125|191|
|recipes/brewing|1|0|6|18|0|
|recipes/dark_smithing|1|1|25|51|1|
|utils|4|0|13|69|1|
|world|3|0|17|180|2|
|world/dimension|4|8|30|68|0|
|world/features/treedecorators|6|0|45|213|0|
|world/inventory|19|130|373|2486|16|

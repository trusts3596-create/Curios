# Curios 26.3 Fabric 移植 — 交接文档

> 需求书：`C:\Users\muzi\Desktop\curios-port.md`
> 参考源码：`.reference/Curios`（26.x，17.0.2+26.3）、`.reference/Curios-fabric-legacy`（1.16.x-fabric）
> 工程：`C:\Users\muzi\Desktop\curios-fabric`
> 游戏实例：`D:\mc\.minecraft\versions\26.3-Fabric 0.20.1`

## 0. 一句话状态

`gradle build` 通过；`runServer` 冒烟通过（11 个槽位 / 2 个实体类型加载，无 Mixin 报错）；
jar 已装入实例 mods。**进游戏交互尚未人工验证**（GUI 无法在本环境点击）。

- 产物：`build/libs/curios-fabric-17.0.2+26.3-fabric.4.jar`
- 分发副本：`dist/curios-fabric-17.0.2+26.3-fabric.4.jar`
- SHA-256：`0272adc8fff9e62a97b2694a88809e9fda040ba7241f0d60bcce6963809808ec`
  （重新构建后需重新计算；以 `sha256sum dist/*.jar` 为准）
- 已安装：`D:\mc\.minecraft\versions\26.3-Fabric 0.20.1\mods\curios-fabric-17.0.2+26.3-fabric.4.jar`
- 已验证：`clean build` 成功；`runServer` 冒烟成功（Mixin 目标预加载无报错、11 槽位/2 实体）；
  `summon armor_stand`（player_like，含全部槽位）tick/存档/停服无异常，`/curios list` 正常输出；
  `runClient` 首次 assets 下载在受限网络下未完成，客户端 GUI 启动/交互未实测。
- 版本：`17.0.2+26.3-fabric.4`（修复维度切换后 UI/槽位消失：附件转移导致 owner 失配）
- GitHub fork：https://github.com/trusts3596-create/Curios/tree/26.x-fabric
- 上游分支请求 Issue：#671 https://github.com/TheIllusiveC4/Curios/issues/671
- 远程：`origin`=trusts3596-create/Curios（fork），`upstream`=TheIllusiveC4/Curios

## 1. 构建（勿改）

```bat
cd /d C:\Users\muzi\Desktop\curios-fabric
C:\Users\muzi\Desktop\beta\.scratch\gradle-9.8.2\bin\gradle.bat -Dorg.gradle.java.home="C:/Program Files/Eclipse Adoptium/jdk-25.0.5.10002-hotspot" --no-daemon --console=plain build
```

- JDK 25 不写死进仓库（便于上游 PR），构建时用 `-Dorg.gradle.java.home=<JDK25>` 指定；MC 26.3 / loader 0.20.1 / fabric-api 0.167.0+26.3 / Loom 1.19-SNAPSHOT。
- 服务端冒烟：`gradle -Dorg.gradle.java.home="<JDK25>" runServer`（`run/eula.txt` 已建；runDir=`run`）。
- 客户端：`gradle -Dorg.gradle.java.home="<JDK25>" runClient`（runDir=`runclient`；首次运行 Loom 会下载 assets，网络受限时可能很慢）。

## 2. NeoForge → Fabric 映射（本工程实际做法）

| 上游 NeoForge | 本移植 |
|---|---|
| EntityCapability INVENTORY | `CuriosCapability.INVENTORY` = Fabric `AttachmentType<CurioInventory>`（内存态） |
| 实体 NBT 保存 | `MixinLivingEntitySave` 注入 `addAdditionalSaveData` / `readAdditionalSaveData`（`CuriosInventory` 子标签） |
| ItemCapability ITEM | `CuriosApi.getCurio` 直接查注册表/`ICurioItem`，无需 capability 注册 |
| `ResourceHandler<ItemResource>` | Fabric transfer `Storage<ItemVariant>`（`CuriosResourceHandler` / `CombinedCuriosResourceHandler`） |
| NeoForge 事件总线 | 各事件类内 `public static final Event<Listener> EVENT`（Fabric EventFactory） |
| `RegisterPayloadHandlersEvent` | `PayloadTypeRegistry.clientboundPlay/serverboundPlay` + `ServerPlayNetworking.registerGlobalReceiver` |
| `IMenuTypeExtension.create` | `new MenuType<>(CuriosMenu::new, FeatureFlags.VANILLA_SET)`（fabric-menu-api-v1 classtweaker） |
| `ModConfigSpec` | `config/curios-common.json`、`curios-server.json`、`curios-client.json`（`ConfigValue.get()` 保留调用形态） |
| `EntityRenderersEvent.AddLayers` + `RegisterRenderStateModifiersEvent` | `LivingEntityRenderLayerRegistrationCallback` + `RenderStateDataKey` + `Mixin(LivingEntityRenderer#extractRenderState)` |
| `LivingDropsEvent` | `ServerLivingEntityEvents.AFTER_DEATH`，手工生成 `ItemEntity`（**不用** `placeItemBackInInventory`） |
| `EntityTickEvent.Post` | `MixinLivingEntityTick` 注入 `LivingEntity#tick` TAIL |
| `PlayerInteractEvent.RightClickItem` | `UseItemCallback.EVENT` |
| `OnDatapackSyncEvent` | `ServerLifecycleEvents.SERVER_STARTED` + `SYNC_DATA_PACK_CONTENTS` + `END_DATA_PACK_RELOAD` |
| 数据包槽位重载 | `CuriosSlotResources` 实现 Fabric `IdentifiableResourceReloadListener` |

## 3. 已实现 / 降级 / 未实现

### 已实现
- `data/curios/curios/slots/*.json`（11 个内置槽位）、`data/curios/curios/entities/player.json`（**新增**，因为 26.x 上游仓库没有实体分配数据；把标准槽位分配给 `#curios:player_like` = player + armor_stand）。
- 槽位动态大小（SlotAttribute 修正）、渲染开关、激活状态、cosmetic 槽位。
- UUID/实体级持久化、死亡掉落（DropRule/keepInventory）、跨维度与重生复制（COPY_FROM）。
- 服务端-客户端同步（SyncData/SyncCurios/SyncStack/SyncModifiers/SyncRender/SyncActiveState/Break）。
- `CuriosMenu` + `CuriosScreen`（G 键、背包左侧按钮、分页、cosmetic 切换、渲染开关）。
- `/curios list|replace|set|add|remove|clear|drop|reset`。
- 物品接入：`ICurioItem` / `ICurio` / `CuriosApi.registerCurio` / 数据组件 `curios:attribute_modifiers`。
- 物理渲染管线：`ICurioRenderer` + `CuriosLayer`（第三人称，基于 render state 数据）。
- 工具提示：槽位提示 + `getSlotsTooltip`。
- 药水/细雪/猪灵中立 hook（PiglinAi/PowderSnowBlock/Freeze 免疫）。

### 降级（明确差异）
- **Fortune/Looting 附魔加成**：NeoForge 26.3 的 `EnchantedBlockLootEvent/EnchantedEntityLootEvent` 在 Fabric 无对应事件，未接入（`ICurio#getFortuneLevel/getLootingLevel` API 仍存在）。
- **经验修补（Mending）作用于饰品**：无 XP pickup 事件，未接入。
- **方块经验加成**：无 `BlockDropsEvent` 等价物，未接入。
- **第一人称手部渲染**：NeoForge `RenderArmEvent` 无 Fabric 等价物，未渲染（第三人称正常）。
- **末影人面具**：26.3 移除了 `ItemStack#isGazeDisguise`，`ICurio#isEnderMask` 默认 false。
- **猪灵/细雪/冻结**：hook 已接，但 `ICurio` 默认实现返回 false（26.3 移除了 `ItemStack#makesPiglinsNeutral` 等）；第三方自定义 `ICurioItem` 覆盖后仍可生效。
- **饰品属性 tooltip 自动汇总**：NeoForge `AddAttributeTooltipsEvent` 无等价物，未显示自动属性行。
- **创造模式背包 Shift+点击“销毁物品”**：NeoForge 屏幕事件移植未做（`CPacketDestroy` 仍在）。
- **JEI/REI 集成**：未编译依赖，未加载（不影响启动）。
- **`@e[curios=...]` 选择器**：26.3 `EntitySelectorOptions.register` 为 private，未加 access widener，暂不可用。
- **`equip_curio` 进度触发器**：上游 26.x 本身为占位实现，未注册。
- **条件（`neoforge:conditions`）**：数据包里的条件字段会被读取但**不生效**（Fabric 无 NeoForge 条件系统）。

## 4. 人工验证清单（进游戏逐项）

1. 启动实例（26.3-Fabric 0.20.1），确认日志无 `Mixin apply failed`、无 `curios` 异常。
2. 按 G 打开 Curios 界面；背包界面左侧应出现饰品格按钮，可来回切换。
3. 用任意 `#curios:ring` 等标签物品（或第三方饰品）放入槽位；试放普通石头应失败。
4. 关闭/重开、退出重进、跨维度、死亡（keepInventory 开/关各一次）：物品不丢不刷。
5. Shift 左键在背包与饰品槽之间转移；分页按钮/滚轮切页（槽位 > 48 时）。
6. 渲染：佩戴带 `ICurioRenderer` 的饰品（需第三方模组）在第三人称可见；渲染开关按钮生效。
7. `/curios list`、`/curios add ring @s 2`、`/curios drop @s` 等指令。
8. 第三方 Fabric 模组对接：`CuriosApi.getCuriosInventory(player).flatMap(h -> h.getStacksHandler("ring"))` 可编译可用。

## 5. 本版修复（2026-12-09）

### fabric.4 — 维度切换后 UI/槽位消失（owner 失配死循环）

- **根因（已取证）**：Fabric API 附件模块自带 `ClientPacketListenerMixin#copyAttachmentsOnClientRespawn`
  （fabric-data-attachment-api-v1 2.2.36，javap 验证），客户端收到 `ClientboundRespawnPacket` 时调用
  `AttachmentTargetImpl.transfer(oldPlayer, newPlayer, onlyPersistent = !shouldKeep(1))`。
  **维度切换时 `shouldKeep(1)==true` → 非持久附件也整体转移到新 `LocalPlayer`**；死亡重生时
  `shouldKeep(1)==false` 只转移持久附件，所以只有维度切换出问题、死亡重生正常。
  转移走的 `CurioInventory.owner` 仍指向旧玩家实例，`CuriosCapability.getInventory` 的
  `inventory.getOwner() != livingEntity → return null` 使新玩家永久拿不到 handler：
  客户端每次 `SPacketSyncCurios` 都失败并请求重同步（日志循环 `Curio sync could not be applied (id N)`），
  `CuriosMenu` 以空数据构建 → 屏幕无饰品格面板（并且渲染层同样失效）。
- **修复**：`CurioInventory.owner` 改为可变，新增 `setOwner`；`getInventory` 在 owner 失配时
  **改绑到当前实体**（log `Rebinding transferred curio inventory to new owner instance`）而不是返回 null。
  改绑后槽位处理器内部 `curioInventory.getOwner()` 的槽位校验上下文也随之为新玩家。
- 服务器侧不受影响：维度切换不重建 `ServerPlayer`（实体+附件保留），死亡重生的数据复制仍由
  `COPY_FROM` 完整序列化/反序列化完成。

### fabric.3 — 点击槽位/开菜单即把饰品丢到地上

- **根因**：`CuriosCommonEvents.syncPlayerData` 每次都调用 `inventory.loadDatapacks()`
  （= `CurioInventory.loadInventoryConfiguration`）。该方法重建槽位时会把校验不通过/放不进新槽位的
  物品加入 `invalidStacks`，下一 tick `handleInvalidStacks()` 直接 `player.drop(...)` 丢到地上。
  而 `syncPlayerData` 在 **登录、开 Curios 菜单、客户端 `request_sync` 重同步、pending 延迟同步** 都会触发，
  于是每次点击/开菜单都反复重建并丢饰品。实例日志可见 `Synced own curios` 每数秒重复出现。
- **修复**：把 `loadDatapacks()` 从 `syncPlayerData` 移除；仅在 datapack 真正重载时执行
  （`SYNC_DATA_PACK_CONTENTS` 且 `joined == false`）。普通同步只发 `SyncData`/`SyncCurios` 包。
  对齐上游：上游只在 `OnDatapackSyncEvent` 调 `loadDatapacks`，登录/开菜单不调。
- 登录时的配置重建仍由 `CuriosCapability.getInventory` 的 `needsConfigReload` 一次性完成，不受影响。

### fabric.2 — 空槽序列化 / 首同步 / 重生复制 / 关菜单归还

- **空槽序列化**：`CuriosStacksResourceHandler` 改用 `ItemStack.OPTIONAL_CODEC`，空槽写为 `{}`；
  旧版用 `ItemStack.CODEC` 导致 `0 minecraft:air` 写入失败、`Items` 列表被压缩，物品在同步/重载后错位或看似消失。
  已用 armor stand + ring[1] 实测：重启后仍在索引 1，原始 NBT 为 `[{}, {id:"minecraft:diamond"}, {}]`。
- **首同步时序**：新增 `curios:request_sync` C2S（客户端 join 时请求）与 join 后延迟同步；
  打开 Curios 菜单前服务端先发 `SyncData`+`SyncCurios`，避免客户端以 0 槽位构建菜单导致 UI 丢失/错位。
- **重生/跨维度复制**：`COPY_FROM` 改为复制完整 `CurioInventory`（含 Size/PermanentModifiers/Stacks），
  不再只复制物品列表，避免扩容槽位在重生后被截断。
- **关菜单归还**：`CuriosMenu.removed` 不再调用 `clearContainer`/`placeItemBackInInventory`，改为 `player.drop(..., SERVER_ONLY)`。
- **槽位容器共享**：同一槽位类型的所有 `CurioSlot` 共用一个 `CurioSlotContainer`，修复跨槽拖拽/批量放置失效。
- 客户端新增日志：`Received curio slot data ...`、`Synced own curios ...`、失败时 `requested a resync`。

**旧存档注意**：修复前保存的 `Items` 列表已被压缩，首次加载只能按 0 开始对齐，物品可能出现在靠前的槽位，需要手动调整；
物品不会因该问题被删除（不合法槽位物品仍会按上游逻辑落到地上）。

## 6. 已知风险 / 排查

- 首次进入世界时若在 SERVER_STARTED 之前访问饰品（理论上不会），槽位数据可能为空；`CurioInventory.needsConfigReload` 会在数据就绪后重建。
- 饰品槽位扩容/缩容：缩容溢出物品走 `player.drop(..., Prediction.SERVER_ONLY)`（**红线**：禁用 `placeItemBackInInventory`）。
- 客户端 mixin 目标：`LivingEntityRenderer#extractRenderState`（泛型擦除签名）。
- 若客户端启动崩溃在 `LivingEntityRendererExtractMixin`，先核对 26.3 映射是否变更。
- 若界面仍无槽位：查客户端日志是否有 `Received curio slot data` 与 `Synced own curios`；
  若有 `requested a resync` 且仍失败，把最新 `logs/latest.log` 发回。
- 附件持久化标签键：`CuriosInventory`（实体 NBT）。

## 7. 下一步（若继续）

1. 进游戏跑第 4 节清单，优先验证登录/重进/死亡的数据与同步。
2. 若槽位界面黑框/图标缺失，检查 `assets/minecraft/atlases/gui.json` 与 `textures/slot/*.png`。
3. 需要补齐 Fortune/Looting/Mending 时，可加 `LootTableEvents`/`ExperienceOrb` mixin（范围外）。

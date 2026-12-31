# SafeGriefing 1.0.0

Minecraft **26.3** / Fabric 模组。按**具体行为来源**阻止方块被破坏，不关闭全局 `mobGriefing`，不影响其它生物行为。

## 五条独立游戏规则

规则以原版游戏规则形式注册（`GameRuleCategory.MOBS`），会出现在「编辑游戏规则」界面，并随世界存档保存。

| 标识符 | 中文名 | 默认 |
| --- | --- | --- |
| `safegriefing:endermen_move_blocks` | 阻止末影人搬运方块 | true |
| `safegriefing:creeper_explosions` | 阻止苦力怕爆炸破坏方块 | true |
| `safegriefing:wither_explosions` | 阻止凋零爆炸破坏方块 | true |
| `safegriefing:wither_destroys_blocks_when_hurt` | 阻止凋零受伤破坏方块 | true |
| `safegriefing:fireball_explosions` | 阻止生物火球爆炸破坏方块 | true |

值为 `true` 表示保护开启。命令行等价写法：`/gamerule safegriefing:endermen_move_blocks false`。

## 实现要点

- `ServerExplosionMixin`：在 `ServerExplosion.interactWithBlocks(List)` 与 `createFire(List)` 的 HEAD 处按单次爆炸的 `source` 实体判定并取消。爆炸本身照常发生，`hurtEntities()` 在此之前执行，因此伤害与击退保留。判定不使用任何全局可变状态。
- `EndermanGoalsMixin`：对 `Enderman$EndermanTakeBlockGoal` / `Enderman$EndermanLeaveBlockGoal` 的 `canUse()Z` 中 `GameRules.get(GameRules.MOB_GRIEFING)` 做 `@Redirect`，命中且本模组规则开启时返回 `Boolean.FALSE`。
- `WitherBossMixin`：对 `WitherBoss.customServerAiStep(ServerLevel)` 内 `GameRules.get` 做同类 `@Redirect`，只影响「受伤破坏方块」这段逻辑。
- 大型火球由 `ServerExplosionMixin` 按 `LargeFireball` 来源处理；`SmallFireball` 不产生爆炸，点火行为不做改动。
- 26.3 的 intermediary 为空表，运行时即官方 Mojang 名，产物无需 remap，也不需要 refmap。

## 构建

需要 **JDK 25** 与 **Gradle 9.9.4**（Loom 插件 `net.fabricmc.fabric-loom` 1.20.2）。

```
./gradlew build
```

产物：`build/libs/safegriefing-1.0.0.jar`。

## 依赖

`fabricloader >= 0.20.1`、`minecraft ~26.3`、`java >= 25`、`fabric-api`。

服务端生效。客户端未安装本模组时可以正常进入服务器，服务端保护照常工作；客户端装有时才能在「编辑游戏规则」界面看到并修改这五条规则。

## 已知限制

- 规则的中文名依赖本模组自带的语言文件；未装模组的客户端看不到这几条规则，也不会显示中文名。
- 只覆盖列出的五种来源。TNT、床、重生锚、风弹、末地水晶等爆炸不受影响。
- 末影人的「拾取」与「放置」两个 AI 目标同时受一条规则控制，这是原版单条 `mobGriefing` 闸门的最小改动方式。

## 许可证

MIT，见 `LICENSE`。

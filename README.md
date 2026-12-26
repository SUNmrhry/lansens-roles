# Lansen's Roles（角色附属 NoellesRoles）

面向 Minecraft 1.21.1 Fabric 的 Wathe / Noelle's Roles 附属模组，新增两个中立阵营职业：**少尉**与**士兵**。

## 依赖

- Minecraft 1.21.1 + Fabric Loader
- Wathe 1.5.6-spark（Spark 列车谋杀案 1.5.6 整合包版本）
- 不需要安装 HarpyModLoader 或 Noelle's Roles 本体

## 职业

### 少尉（Lieutenant）

中立阵营，无心情，无限体力。

- 登场物品：军用左轮手枪（开局冷却 45 秒，再次开火冷却 10 秒；击杀好人阵营玩家时不会掉落）
- 主动技能「提拔」：按技能键切换开/关；开启状态下击杀一名角色时，取消此次死亡并使该角色原地复活、职业变为士兵（可掉落物品正常掉落）；使用后本局永久不可再用
- 被动：击杀一名角色获得 50 金币
- 本能透视：可见场上所有角色，士兵以单独蓝色边框标出
- 商店新增：军用开锁器（75 金币，3 次次数；右键开门消耗 1 次，从未消耗过次数时可蹲下 + 右键锁门并消耗全部 3 次，次数用尽后销毁）
- 胜利条件：场上存活角色仅包含少尉和/或士兵时，少尉阵营获胜：「少尉和下属清除了所有不稳定因素」

### 士兵（Soldier）

中立阵营，无心情，正常体力，仅能由少尉主动技能生成（生成时不保留原物品栏）。

- 本能透视：只能看到少尉
- 被动：场上少尉死亡时立即变更为少尉，继承军用左轮手枪、商店、击杀得 50 金币被动与胜利条件，但不继承主动技能；完成任务获得 50 金币
- 胜利条件与少尉相同

## 构建

构建需要将以下第三方 jar 放在 `libs/`（仓库不包含这些依赖）：

- `wathe-1.5.6-spark-1.21.1.jar`
- Fabric API 模块：`fabric-api-base-0.4.42+6573ed8cd1.jar`、`fabric-networking-api-v1-4.3.0+c7469b2119.jar`、`fabric-key-binding-api-v1-1.0.47+0af3f5a719.jar`、`fabric-lifecycle-events-v1-2.6.0+0865547519.jar`、`fabric-rendering-v1-5.1.0+ab4c25a019.jar`
- Cardinal Components 6.1.1：`cardinal-components-base-6.1.1.jar`、`cardinal-components-entity-6.1.1.jar`、`cardinal-components-world-6.1.1.jar`
- `yet_another_config_lib_v3-3.8.1+1.21.1-fabric.jar`

然后执行：

```
./gradlew build
```

产物位于 `build/libs/noellesaddon-<version>.jar`。

## 许可

本项目以 GNU Lesser General Public License v3（LGPL-3.0-or-later）完全开源，详见 `LICENSE`（LGPL-3.0）与 `LICENSE.GPL`（GPL-3.0）。

> 您可以修改与发布本附属分支，但任何派生版本必须同样以 GNU LGPL v3 协议完全开源，明确禁止闭源使用或擅自更改授权协议。

作者：Renatus_un苏又年&DSH

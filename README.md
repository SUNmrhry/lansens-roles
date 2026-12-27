# Lansen’s Roles

面向 Minecraft 1.21.1 Fabric 的 Wathe / Noelle's Roles / SparkWitch 附属模组，为 Spark 列车谋杀案整合包新增职业，并优化、补全部分原版职业的机制。

- 当前版本：`1.2-beta+1.21.1`
- 模组 ID：`noellesaddon`
- 支持语言：简体中文 / English

## 依赖

- Minecraft 1.21.1 + Fabric Loader
- Wathe（Spark 列车谋杀案 1.5.6）
- Noelle's Roles - Wathe（Spark 版本）
- SparkWitch（Spark 版本）
- Fabric API 模块：`fabric-api-base`、`fabric-networking-api-v1`、`fabric-key-binding-api-v1`、`fabric-lifecycle-events-v1`、`fabric-rendering-v1`
- 可选：Simple Voice Chat（静语者的禁言效果依赖语音插件）

## 职业

### 乘客阵营

#### 传教士（Preacher）

- 有心情，正常体力。
- 被动：每完成一个任务获得 50 金币。
- 主动「净化」：开局冷却 60 秒，成功净化后冷却 150 秒。
  - 对准 4 格内的一名存活玩家（除自己），持有至少 150 金币时按下技能键，开始 5 秒读条。
  - 读条期间你或目标移动会取消读条并进入 15 秒冷却；成功时消耗 150 金币并播放饮用音效，使目标获得 20 秒【神圣】。
  - 【神圣】期间目标无敌，可抵挡一切能够致命的伤害或效果；效果结束后，若期间受到过致命伤害则立即死亡。
  - 金币不足时右下角提示「金币不足无法发动技能」。

#### 运动员（Athlete）

- 有心情，无限体力。
- 被动「不羁跳跃」：即使在不允许跳跃的地图也能跳跃。
- 主动「耐力与爆发」：开局冷却 40 秒，每次使用后冷却 90 秒；按下技能键获得 10 秒速度 III 与 10 秒无视碰撞效果。

### 中立阵营

#### 少尉（Lieutenant）

- 无心情，无限体力。
- 登场物品：军用左轮手枪（开局冷却 45 秒，再次开火冷却 10 秒，击杀好人阵营玩家时不会掉落）。
- 主动「提拔」：按技能键切换开/关；开启状态下击杀一名角色时取消此次死亡，使其原地复活并变更为士兵（可掉落物品正常掉落）；使用后本局永久不可再用。
- 被动：击杀一名角色获得 50 金币；每 10 秒获得 5 金币。
- 本能透视：按住本能键可看到全场所有角色，士兵以单独蓝色边框标出。
- 商店新增：军用开锁器（75 金币，3 次次数；右键门消耗 1 次开门，未消耗过次数时可蹲下 + 右键锁门并消耗全部 3 次，次数用尽后销毁）。
- 胜利条件：场上存活角色仅包含少尉和/或士兵时，少尉阵营获胜：「少尉和下属清除了所有不稳定因素」。

#### 士兵（Soldier）

- 有心情，正常体力，仅能由少尉主动技能生成；生成时不保留生成前的物品栏。
- 被动：本能透视只能看到少尉；场上少尉死亡时立即变更为少尉，继承军用左轮手枪、商店、击杀得 50 金币的被动与胜利条件，但不继承主动技能；每完成一个任务获得 50 金币。
- 胜利条件与少尉相同，场上仅剩士兵时同样按少尉获胜文本结算。

### 杀手阵营

#### 特工（Agent）

- 假心情，无限体力。
- 被动「经验丰富」：每用军用刀击杀一名角色后，本局的物品栏物品冷却与商店购买冷却全部减少 `ceil(300/(开局人数+3))%`（向上取整，最多累计叠加至 100%），并获得被击杀者生前相同比例的金币（向上取整）。示例：6 人局 34%，9 人局 25%，12 人局 20%，15 人局 17%，20 人局 14%。
- 商店中的原版刀替换为军用刀：80 金币一把（无购买次数限制）。右键消耗 3 点次数举刀；左键消耗 1 点次数击退。总次数 6 点，耗尽销毁。在手上的位置与模型、开局冷却、使用冷却和使用方式均与原版刀相同。

## 对原版职业的调整

### 乘务员（Attendant）

- 每完成一个任务获得 50 金币。
- 主动「检票」：对准一名玩家按下技能键，花费 150 金币随机查看其快捷栏内的一个物品（在屏幕中央的检票框中显示）；开局冷却 60 秒，每次使用后冷却 90 秒。
- 可用指令 `/wathe:gameSettings set lr attendant false` 关闭。

### 小丑（Jester）

- 登场物品改为假刀（可蓄力，不会造成击杀，不可左键击退）与假左轮手枪（可开枪并播放枪声，不会造成击杀）。
- 可用指令 `/wathe:gameSettings set lr jester false` 关闭。

### 病原体（Pathogen）

- 按技能键感染视野内 3 格范围内最近的未感染玩家（原版机制）。
- 周围没有可感染目标时，右下角提示按下技能键感染自己；自我感染每局仅一次，用过后提示次数已耗尽。
- 可用指令 `/wathe:gameSettings set lr pathogen false` 关闭。

### 派对狂（Party Animal）

- 主动释放改为打开背包界面点击玩家头像框：点击其他存活玩家头像对其变声，点击自己的头像框对自己变声。
- 每次释放后冷却 40 秒；不能连续对同一目标释放；成功释放后右下角显示「成功对[玩家名]变声！」。
- 新增被动「派对狂欢」：每当局内有一名角色第三次变声时，全场播放烟花爆炸音效，并减少你的背包物品冷却与商店购买冷却最多 40 秒。
- 金币奖励沿用原版：每名目标 1/2/3 级分别奖励 50/75/100 金币（每等级每局一次）；对杀手阵营或卧底释放不给金币。
- 可用指令 `/wathe:gameSettings set lr party_animal false` 恢复原机制。

### 静语者（Silencer）

- 主动释放改为打开背包界面点击其他存活玩家的头像框进行静语。
- 静语持续 60 秒；技能开局冷却 30 秒，每次成功静语后冷却 30 秒；成功释放后右下角显示「成功对[玩家名]静语！」。
- 可用指令 `/wathe:gameSettings set lr silencer false` 恢复原机制。

### 先知（Prophet）

- 将 SparkWitch 的死亡预兆替换为「窥视 / 预知」：
  - 主动「窥视」：开局冷却 60 秒；按下技能键标记 3 格内对准的一名存活角色；已标记角色时花费 100 金币再次按下技能键，以类似旁观者附身的方式观看该角色至多 15 秒（期间无法说话，屏幕有雾效滤镜）；退出后进入 90 秒冷却。
  - 被动「预知」：已标记角色死亡时，HUD 居中偏下显示「[玩家名]已死亡，凶手职业 [凶手职业]」，并播放仅自己可听见的玻璃破碎声；之后可透视其尸体位置持续 60 秒。
- 可用指令 `/wathe:gameSettings set lr prophet false` 关闭本模组对先知的修改，恢复 SparkWitch 原版先知。

## 指令

```
/wathe:gameSettings set lr <role> <true|false>
```

`<role>` 可用：`jester`、`pathogen`、`attendant`、`party_animal`、`silencer`、`prophet`、`all`。

## 职业书

所有新增与修改过的职业均在 SparkAssist 职业书中提供对应条目，并按阵营顺序排列：
- 乘客阵营：乘务员 → 传教士 → 运动员 → 先知
- 中立阵营：少尉 → 士兵 → 小丑 → 病原体
- 杀手阵营：特工 → 派对狂 → 静语者

## 构建

构建需要将以下第三方 jar 放在 `libs/`（仓库不包含这些依赖）：

- `wathe-1.5.6-spark-1.21.1.jar`
- `noellesroles-1.7.6-h1.5.6-spark.jar`
- `sparkwitch-0.1.5.8.jar`
- `voicechat-fabric-1.21.1-2.6.6.jar`
- Fabric API 模块：`fabric-api-base-0.4.42+6573ed8cd1.jar`、`fabric-networking-api-v1-4.3.0+c7469b2119.jar`、`fabric-key-binding-api-v1-1.0.47+0af3f5a719.jar`、`fabric-lifecycle-events-v1-2.6.0+0865547519.jar`、`fabric-rendering-v1-5.1.0+ab4c25a019.jar`
- Cardinal Components 6.1.1：`cardinal-components-base-6.1.1.jar`、`cardinal-components-entity-6.1.1.jar`、`cardinal-components-world-6.1.1.jar`
- `yet_another_config_lib_v3-3.8.1+1.21.1-fabric.jar`

然后执行：

```
./gradlew build
```

产物位于 `build/libs/Lansen’s Roles-<version>.jar`。

## 许可

本项目以 GNU Lesser General Public License v3（LGPL-3.0-or-later）完全开源，详见 `LICENSE`（LGPL-3.0）与 `LICENSE.GPL`（GPL-3.0）。

> 您可以修改与发布本附属分支，但任何派生版本必须同样以 GNU LGPL v3 协议完全开源，明确禁止闭源使用或擅自更改授权协议。

作者：Renatus_un苏又年 & DSH（DeepSeek Harness）

<div align="center">
  <img src="src/main/resources/assets/floral_shadow/icon.png" alt="Floral Shadow Logo" width="128" height="128" />
  <h1>Floral Shadow · 花弓箭影</h1>
  <p>A botanical magic ranged-weapon mod for <strong>Minecraft 26.3 (Fabric)</strong>.</p>
  <p>面向 <strong>Minecraft 26.3 (Fabric)</strong> 的花艺魔法远程武器模组。</p>
  <p>
    <a href="#english">English</a> ·
    <a href="#简体中文">简体中文</a> ·
    <a href="#building-from-source--从源码构建">Build / 构建</a>
  </p>
</div>

---

## English

**Floral Shadow** centers on the **Falling Blossom Bow** — an ornate recurve bow powered by five swappable **Flower God Cores**, featuring bespoke 3D models, botanical animated GUIs, Spirit Flower extraction, Blossom Altar multiblock rituals, a dedicated Flower Dust ammo satchel, and penalty-free Anvil core repair via brewed Blossom Dew.

### Requirements & Compatibility
- **Minecraft**: `26.3`
- **Mod Loader**: `Fabric Loader >= 0.20.1`
- **Required Dependency**: **Fabric API** (`0.167.0+26.3`)
- **Java**: `Java 25+`
- **Environment**: Required on **both Client and Server**
- **Optional Integration**: **Just Enough Items (JEI)** — custom categories for the **Floral Extractor** and **Blossom Altar** (with `+` recipe transfer), **Anvil** Blossom Dew repair recipes, and item information pages.

### Core Progression
Floral Shadow binds its floral magic to five vanilla flowers: **Rose Bush**, **Allium**, **Blue Orchid**, **Sunflower**, and **Wither Rose**.

1. **Flower Dust & Blossom Pouch**
   - Craft **Flower Dust** shapelessly from any bound vanilla flower + **Bone Meal** (`×4`, or `×8` from Wither Rose).
   - Craft the **Blossom Pouch** (`4 Leather + 4 Flower Dust + 1 String`) — a 9-slot satchel that automatically supplies matching Flower Dust to the Falling Blossom Bow from anywhere in your inventory (hotbar → offhand → main inventory).
2. **Floral Extractor**
   - Infuses **1 bound vanilla flower + 4 matching Flower Dust** into a luminous **Spirit Flower** in 4 seconds.
3. **Blossom Altar**
   - Surround the **Blossom Altar** in a **3×3 horizontal ring with 8 vanilla flower pots** holding any flowers.
   - Insert ingredients into the 3 shapeless slots to channel 3-second rituals:
     - **Spring Breath Crystal**: Any Flower Dust `×8` + Gold Ingot + Glass Bottle *(requires **Flower Forest** or **Sunflower Plains** biome)*.
     - **Falling Blossom Bow**: Vanilla Bow + Spring Breath Crystal *(3rd slot empty)*.
     - **Flower God Cores**: Spring Breath Crystal + matching Spirit Flower + Catalyst *(Redstone Block / Fermented Spider Eye / Golden Apple / Blaze Rod / Soul Sand)*.
4. **Blossom Dew & Anvil Repair**
   - Brew **Blossom Dew** from a **Water Bottle + bound vanilla flower** (stacks up to `16`).
   - Combine a damaged core (`250` max durability, never destroyed at `0`) with its matching Blossom Dew on an **Anvil** to restore **`50` durability per bottle for `5` XP levels** with **zero repair-cost penalty**.

### The Five Flower God Cores
Hold the **Falling Blossom Bow** (`400` durability, standard bow enchantments supported) in your main hand and press **`G`** *(rebindable)* to hot-swap cores. With a core active, **Infinity** provides a `30%` chance to save Flower Dust, and **Unbreaking** protects both the bow and the socketed core.

| Core | Flower | Catalyst | Highlights |
| :--- | :--- | :--- | :--- |
| **Redthorn Heart** | Rose Bush | Redstone Block | 10s Bleeding (stacks to 2×, bypasses i-frames); full-charge 3-arrow fan; kill-scaling crit up to `40%` (`1.5×` damage) |
| **Slumber Seed** | Allium | Fermented Spider Eye | 5s Slumber (`1s` vs Bosses) + 10s immunity → 2s Confusion; block hits spawn a 20s 3-block slowing mist |
| **Orchid Soul** | Blue Orchid | Golden Apple | Heals & cleanses allies with zero harm (`5s` CD); full-charge group Regen II (`2` dust); Undead true damage; 30s flower bounty |
| **Sun Ember** | Sunflower | Blaze Rod | `+30%` draw speed in direct daytime sunlight (`-20%` otherwise); 10s Sunburn (`+50%` vs Undead); grows Glow Lichen & 30s light-15 motes |
| **Wither Curse** | Wither Rose | Soul Sand | 5s Wither I + temporary 5s unbreakable Flower of Death; raises loyal Withered Minions (`30s`, max `2`); draws nearby Undead aggro in hotbar |

---

## 简体中文

**《花弓箭影》（Floral Shadow）** 是一款面向 **Minecraft 26.3（Fabric）** 的花艺魔法远程武器模组，围绕可热插拔五大「花神核心」的专属武器 **落芳弓** 构建完整的采花、淬炼、祭坛仪式与凝露修复玩法。

### 运行环境与联动
- **Minecraft**：`26.3`
- **加载器**：`Fabric Loader >= 0.20.1`
- **前置必装**：**Fabric API**（`0.167.0+26.3`）
- **Java 环境**：`Java 25+`
- **双端要求**：**客户端与服务端均需安装**
- **可选联动**：**JEI（Just Enough Items）** — 完整适配萃花台与花神石台自定义配方页（含 `+` 一键填料）、原版铁砧凝露修复配方及信息说明页。

### 核心流程
模组绑定五种原版花朵：**玫瑰丛、绒球葱、兰花、向日葵、凋零玫瑰**。

1. **花尘与缀花囊**
   - 对应原版花 + 骨粉无序合成花尘（前四种各产 `4` 份，凋零玫瑰产 `8` 份）。
   - 合成 9 格专用容器**缀花囊**（4 皮革 + 4 任意花尘 + 1 线），放背包任意位置即可自动为落芳弓供弹（快捷栏 → 副手 → 主背包）。
2. **萃花台**
   - 放入 `1` 朵原版绑定花 + `4` 份对应花尘，耗时 4 秒淬炼出专属发光灵花（赤棘玫瑰、紫梦眠花、灵韵幽兰、曜金阳葵、噬魂枯玫）。
3. **花神石台**
   - 在石台同一水平面周围 3×3 环绕摆满 `8` 个插有任意花朵的花盆，右键打开 3 槽无序仪式界面（耗时 3 秒）：
     - **春息结晶**：任意花尘 ×8 + 金锭 + 玻璃瓶（需位于**繁花森林**或**向日葵平原**群系）。
     - **落芳弓**：原版弓 + 春息结晶（第 3 槽留空）。
     - **五大花神核心**：春息结晶 + 对应灵花 + 催化物（红石块 / 发酵蛛眼 / 金苹果 / 烈焰棒 / 灵魂沙）。
4. **花神凝露与铁砧修复**
   - 酿造台用 **水瓶 + 对应原版花** 酿制花神凝露（堆叠上限 `16`）。
   - 在铁砧中用对应凝露批量修复受损核心（每瓶 `5` 级经验恢复 `50` 耐久），不累加铁砧惩罚值。

### 落芳弓与五大花神核心
主手持**落芳弓**（400 耐久，支持原版弓附魔）按默认快捷键 **`G`**（可自定义）打开核心插槽界面。镶嵌激活核心后，「无限」转为 `30%` 概率省尘，「耐久」同时保护弓与核心；核心独立耐久为 `250`，归零后失效但不销毁。

| 核心 | 绑定原版花 | 祭坛催化物 | 核心机制 |
| :--- | :--- | :--- | :--- |
| **红棘心** | 玫瑰丛 | 红石块 | 10 秒可叠 2 层无视无敌帧流血；满蓄 3 支扇形分裂箭；击杀成长暴击最高 `40%`（1.5 倍伤害） |
| **眠花种** | 绒球葱 | 发酵蛛眼 | 5 秒催眠（Boss 1 秒）+ 10 秒免疫 → 2 秒混乱互殴；命中方块生成 20 秒 3 格减速迷雾 |
| **幽兰魄** | 兰花 | 金苹果 | 命中友方免伤并治愈驱散（5 秒冷却）；满蓄耗 2 尘群奶；对亡灵真实伤害；30 秒赏金落花 |
| **逐阳烬** | 向日葵 | 烈焰棒 | 白天露天阳光下蓄力 `+30%`（其余 `-20%`）；10 秒阳光灼烧（亡灵 `+50%`）；贴面生发光地衣与 30 秒光球 |
| **枯荣咒** | 凋零玫瑰 | 灵魂沙 | 5 秒凋零 I + 5 秒不可破坏临时死亡之花；击杀召唤忠心小僵尸（30 秒，上限 2 只）；快捷栏吸引 16 格亡灵仇恨 |

---

## Building from Source / 从源码构建

Prerequisites: **JDK 25** and **Git**.

```bash
# Regenerate DataGen resources (translations & tags)
./gradlew runDatagen

# Run client / dedicated server in dev environment
./gradlew runClient
./gradlew runServer

# Build release JAR (outputs to build/libs/<version>/)
./gradlew build
```

On Windows PowerShell, replace `./gradlew` with `.\gradlew.bat`.

---

## License

This project is licensed under the [MIT License](LICENSE).

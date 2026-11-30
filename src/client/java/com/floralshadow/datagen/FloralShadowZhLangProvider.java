package com.floralshadow.datagen;

import com.floralshadow.registry.ModBlocks;
import com.floralshadow.registry.ModItems;
import com.floralshadow.registry.ModMobEffects;
import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricLanguageProvider;
import net.minecraft.core.HolderLookup;

import java.util.concurrent.CompletableFuture;

/**
 * 简体中文（zh_cn）语言文件生成器（M1 + M2 全量翻译）。
 */
public class FloralShadowZhLangProvider extends FabricLanguageProvider {
	public FloralShadowZhLangProvider(
			FabricPackOutput packOutput,
			CompletableFuture<HolderLookup.Provider> registryLookup
	) {
		super(packOutput, "zh_cn", registryLookup);
	}

	@Override
	public void generateTranslations(HolderLookup.Provider registryLookup, TranslationBuilder builder) {
		// 物品栏、标签与按键分类
		builder.add("itemGroup.floral_shadow.main", "花弓箭影");
		builder.add("tag.item.floral_shadow.flower_dusts", "花尘");
		builder.add("tag.item.floral_shadow.blossom_cores", "花神核心");
		builder.add("tag.item.floral_shadow.blossom_dews", "花神凝露");
		builder.add("tag.item.floral_shadow.spirit_flowers", "专属灵花");
		builder.add("key.category.floral_shadow.main", "花弓箭影");
		builder.add("key.floral_shadow.open_bow_core", "打开落芳弓核心插槽");

		// 容器标题
		builder.add("container.floral_shadow.blossom_pouch", "缀花囊");
		builder.add("container.floral_shadow.bow_core", "落芳弓 · 花神核心槽");
		builder.add("container.floral_shadow.floral_extractor", "萃花台");
		builder.add("container.floral_shadow.blossom_altar", "花神祭坛");

		// 方块
		builder.add(ModBlocks.FLORAL_EXTRACTOR, "萃花台");
		builder.add(ModBlocks.BLOSSOM_ALTAR, "花神石台");
		builder.add(ModBlocks.TEMPORARY_WITHER_ROSE, "死亡之花");
		builder.add(ModBlocks.TEMPORARY_SUNLIGHT_ORB, "圣光微粒");

		// 武器、容器与仪式结晶
		builder.add(ModItems.FALLING_BLOSSOM_BOW, "落芳弓");
		builder.add(ModItems.BLOSSOM_POUCH, "缀花囊");
		builder.add(ModItems.SPRING_BREATH_CRYSTAL, "春息结晶");

		// 五大花神核心
		builder.add(ModItems.REDTHORN_HEART, "红棘心");
		builder.add(ModItems.SLUMBER_SEED, "眠花种");
		builder.add(ModItems.ORCHID_SOUL, "幽兰魄");
		builder.add(ModItems.SUN_EMBER, "逐阳烬");
		builder.add(ModItems.WITHER_CURSE, "枯荣咒");

		// 五种专属发光灵花
		builder.add(ModItems.CRIMSON_ROSE, "赤棘玫瑰");
		builder.add(ModItems.SLUMBER_POPPY, "紫梦眠花");
		builder.add(ModItems.SPIRIT_ORCHID, "灵韵幽兰");
		builder.add(ModItems.SOLAR_SUNFLOWER, "曜金阳葵");
		builder.add(ModItems.WITHERED_ROSE, "噬魂枯玫");

		// 五种花尘
		builder.add(ModItems.REDTHORN_FLOWER_DUST, "红棘花尘");
		builder.add(ModItems.SLUMBER_FLOWER_DUST, "眠花花尘");
		builder.add(ModItems.ORCHID_FLOWER_DUST, "幽兰花尘");
		builder.add(ModItems.SUN_EMBER_FLOWER_DUST, "逐阳花尘");
		builder.add(ModItems.WITHER_CURSE_FLOWER_DUST, "枯荣花尘");

		// 五种凝露
		builder.add(ModItems.REDTHORN_BLOSSOM_DEW, "红棘凝露");
		builder.add(ModItems.SLUMBER_BLOSSOM_DEW, "眠花凝露");
		builder.add(ModItems.ORCHID_BLOSSOM_DEW, "幽兰凝露");
		builder.add(ModItems.SUN_EMBER_BLOSSOM_DEW, "逐阳凝露");
		builder.add(ModItems.WITHER_CURSE_BLOSSOM_DEW, "枯荣凝露");

		// 短名称
		builder.add("core.floral_shadow.redthorn.dust_short", "红棘花尘");
		builder.add("core.floral_shadow.slumber.dust_short", "眠花花尘");
		builder.add("core.floral_shadow.orchid.dust_short", "幽兰花尘");
		builder.add("core.floral_shadow.sun_ember.dust_short", "逐阳花尘");
		builder.add("core.floral_shadow.wither_curse.dust_short", "枯荣花尘");

		// 状态效果与实体
		builder.add(ModMobEffects.BLEEDING.value(), "流血");
		builder.add(ModMobEffects.SLEEP.value(), "催眠");
		builder.add(ModMobEffects.SLEEP_IMMUNITY.value(), "催眠免疫");
		builder.add(ModMobEffects.CONFUSION.value(), "混乱");
		builder.add(ModMobEffects.BOUNTY_MARK.value(), "赏金标记");
		builder.add(ModMobEffects.SUNBURN.value(), "阳光灼烧");
		builder.add("entity.floral_shadow.blossom_arrow", "落芳箭");
		builder.add("entity.floral_shadow.blossom_mist", "眠花迷雾");
		builder.add("entity.floral_shadow.summoned_minion", "枯荣小僵尸");

		// 死亡播报
		builder.add("death.attack.floral_shadow.bleeding", "%1$s 流血过多而亡");
		builder.add("death.attack.floral_shadow.bleeding.player", "%1$s 因 %2$s 施加的红棘流血而亡");
		builder.add("death.attack.floral_shadow.blossom_arrow", "%1$s 被落芳箭射杀");
		builder.add("death.attack.floral_shadow.blossom_arrow.player", "%1$s 被 %2$s 的落芳箭射杀");
		builder.add("death.attack.floral_shadow.sunburn", "%1$s 被炽烈阳光灼烧殆尽");
		builder.add("death.attack.floral_shadow.sunburn.player", "%1$s 被 %2$s 的逐阳烬灼烧殆尽");
		builder.add("death.attack.floral_shadow.orchid_purify", "%1$s 被幽兰灵光净化");
		builder.add("death.attack.floral_shadow.orchid_purify.player", "%1$s 被 %2$s 的幽兰魄净化");

		// Tooltip 说明
		builder.add("tooltip.floral_shadow.flower_dust", "装入「缀花囊」后，落芳弓将自动汲取作为弹药");
		builder.add("tooltip.floral_shadow.blossom_dew", "铁砧修复花神核心：每瓶消耗 %2$s 级经验恢复 %1$s 耐久（支持多瓶批量修复且免惩罚）");
		builder.add("tooltip.floral_shadow.spirit_flower", "由「萃花台」淬炼而成的灵气花朵，可在花神祭坛配合春息结晶与催化物铸造花神核心");
		builder.add("tooltip.floral_shadow.spring_breath_crystal", "凝聚春日生机的结晶，于繁花森林或向日葵平原的花神祭坛中诞生，用于铸造落芳弓与五大核心");
		builder.add("tooltip.floral_shadow.core_durability", "核心耐久：%1$s / %2$s");
		builder.add("tooltip.floral_shadow.core_withered", "⚠ 核心即将枯萎，建议及时使用凝露修复");
		builder.add("tooltip.floral_shadow.core_depleted", "✖ 核心已凋零失效，请取出并在铁砧用对应凝露修复");
		builder.add("tooltip.floral_shadow.redthorn_crit", "红棘暴击率：%1$s%% / 40%%（已击杀 %2$s）");
		builder.add("tooltip.floral_shadow.core_desc.redthorn", "物理爆发 · 10秒流血(最高2层) · 满蓄3连分裂箭 · 击杀成长暴击");
		builder.add("tooltip.floral_shadow.core_desc.slumber", "控制扰乱 · 5秒催眠(带10秒免疫)转2秒混乱互殴 · 击中方块生成20秒减速迷雾");
		builder.add("tooltip.floral_shadow.core_desc.orchid", "辅助治愈 · 命中友方免伤并治愈驱散，命中亡灵真伤 · 满蓄耗2尘群奶 · 敌方赏金落花");
		builder.add("tooltip.floral_shadow.core_desc.sun_ember", "环境转化 · 阳光下10秒灼烧(亡灵+50%) · 白天拉弓+30%/夜晚-20% · 贴面生发光地衣与临时光球");
		builder.add("tooltip.floral_shadow.core_desc.wither_curse", "黑暗诅咒 · 5秒凋零与临时凋零玫瑰 · 击杀召唤认主小僵尸(上限2) · 快捷栏吸引亡灵仇恨");
		builder.add("tooltip.floral_shadow.bow_no_core", "花槽空置（消耗普通箭矢）");
		builder.add("tooltip.floral_shadow.bow_socketed_core", "镶嵌核心：");
		builder.add("tooltip.floral_shadow.status_active", "[激活]");
		builder.add("tooltip.floral_shadow.status_withered", "[枯萎]");
		builder.add("tooltip.floral_shadow.status_depleted", "[已耗尽]");
		builder.add("tooltip.floral_shadow.bow_open_gui_hint", "主手持弓按 [G] 打开核心插槽（可在按键设置中修改）");
		builder.add("tooltip.floral_shadow.pouch_empty", "囊中空空如也（右键打开放入花尘）");
		builder.add("tooltip.floral_shadow.pouch_total", "已收纳花尘总计：%1$s");
		builder.add("tooltip.floral_shadow.pouch_hint", "携带在背包中即可自动为落芳弓供弹（快捷栏优先）");

		// GUI 状态与 ActionBar 提示
		builder.add("gui.floral_shadow.bow_core.empty", "请将花神核心放入中央花槽");
		builder.add("gui.floral_shadow.bow_core.depleted", "核心已凋零，请取出后用凝露修复");
		builder.add("gui.floral_shadow.bow_core.durability", "核心耐久：%1$s / %2$s");
		builder.add("gui.floral_shadow.bow_core.active_named", "%1$s · 耐久 %2$s/%3$s");
		builder.add("gui.floral_shadow.bow_core.withered_named", "⚠ %1$s 即将枯萎（%2$s/%3$s）");
		builder.add("gui.floral_shadow.bow_core.redthorn_status", "%1$s · %2$s/%3$s · 暴击 %4$s%%");
		builder.add("gui.floral_shadow.bow_core.sun_day", "%1$s · %2$s/%3$s · 烈日+30%%");
		builder.add("gui.floral_shadow.bow_core.sun_night", "%1$s · %2$s/%3$s · 暗夜-20%%");
		builder.add("gui.floral_shadow.bow_core.guide.title", "✿ 落芳弓 · 核心插槽指南");
		builder.add("gui.floral_shadow.bow_core.guide.swap", "• 随时按 [G] 打开并热插拔五大花神核心");
		builder.add("gui.floral_shadow.bow_core.guide.repair", "• 核心耗尽不会销毁，取出后在铁砧用对应凝露修复");
		builder.add("gui.floral_shadow.bow_core.guide.redthorn", "• 注意：取出或替换红棘心将重置暴击击杀计数");
		builder.add("gui.floral_shadow.pouch.total_short", "共 %1$s 份");
		builder.add("gui.floral_shadow.pouch.empty_short", "空囊");
		builder.add("gui.floral_shadow.pouch.guide.title", "✿ 缀花囊 · 随身采花弹药袋");
		builder.add("gui.floral_shadow.pouch.guide.feed", "• 放入 5 种花尘后，落芳弓射击时自动汲取供弹");
		builder.add("gui.floral_shadow.pouch.guide.priority", "• 放背包任意格皆生效，优先消耗快捷栏中的缀花囊");
		builder.add("gui.floral_shadow.pouch.guide.tally", "• 左侧实时统计各色花尘余量，右侧展示主色压花束");
		builder.add("gui.floral_shadow.extractor.idle", "放入对应原版花 + 4 份花尘开始淬炼");
		builder.add("gui.floral_shadow.extractor.progress", "灵花淬炼中：%1$s%%");
		builder.add("gui.floral_shadow.extractor.progress_named", "正在淬炼 %1$s · %2$s%%");
		builder.add("gui.floral_shadow.extractor.guide.title", "✿ 花艺小图鉴 · 灵花淬炼");
		builder.add("gui.floral_shadow.extractor.guide.rule", "原版绑定花 ×1 + 对应花尘 ×4 → 发光专属灵花");
		builder.add("gui.floral_shadow.extractor.guide.redthorn", "• 玫瑰丛 + 红棘花尘 → 赤棘玫瑰");
		builder.add("gui.floral_shadow.extractor.guide.slumber", "• 绒球葱 + 眠花花尘 → 紫梦眠花");
		builder.add("gui.floral_shadow.extractor.guide.orchid", "• 兰花 + 幽兰花尘 → 灵韵幽兰");
		builder.add("gui.floral_shadow.extractor.guide.sun_ember", "• 向日葵 + 逐阳花尘 → 曜金阳葵");
		builder.add("gui.floral_shadow.extractor.guide.wither_curse", "• 凋零玫瑰 + 枯荣花尘 → 噬魂枯玫");
		builder.add("gui.floral_shadow.altar.idle", "放入配方材料自动启动花神仪式");
		builder.add("gui.floral_shadow.altar.channeling", "花神仪式共鸣中：%1$s%%");
		builder.add("gui.floral_shadow.altar.channeling_named", "正在铸造 %1$s · %2$s%%");
		builder.add("gui.floral_shadow.altar.biome_required", "需在「繁花森林」或「向日葵平原」合成结晶");
		builder.add("gui.floral_shadow.altar.structure_broken", "周围 8 盆花结构不完整，仪式暂停");
		builder.add("gui.floral_shadow.altar.guide.title", "✿ 花神祭典图鉴 · 三槽无序");
		builder.add("gui.floral_shadow.altar.guide.structure", "石台四周 8 格需摆满种有花的花盆");
		builder.add("gui.floral_shadow.altar.guide.crystal", "• 春息结晶：任意花尘×8 + 金锭 + 玻璃瓶（繁花森林/向日葵平原）");
		builder.add("gui.floral_shadow.altar.guide.bow", "• 落芳弓：原版弓 + 春息结晶");
		builder.add("gui.floral_shadow.altar.guide.cores", "• 五大花神核心：春息结晶 + 对应灵花 + 催化物");
		builder.add("gui.floral_shadow.altar.guide.catalysts", "  红石块 / 发酵蛛眼 / 金苹果 / 烈焰棒 / 灵魂沙");
		builder.add("message.floral_shadow.missing_flower_dust", "缀花囊中缺少 %1$s！");
		builder.add("message.floral_shadow.core_depleted_hint", "当前花神核心已耗尽，将按普通弓消耗箭矢（按 G 取出修复）");
		builder.add("message.floral_shadow.core_just_depleted", "花神核心耐久已耗尽！请按 G 取出并使用对应凝露修复");
		builder.add("message.floral_shadow.redthorn_crit_up", "红棘心杀意凝结：暴击率提升至 %1$s%%（累计击杀 %2$s）");
		builder.add("message.floral_shadow.altar_incomplete", "花神祭坛结构不完整：周围 8 格还缺少 %1$s 盆种有花的花盆！");

		// JEI 配方分类与信息说明
		builder.add("jei.floral_shadow.category.floral_extractor", "萃花台淬炼");
		builder.add("jei.floral_shadow.category.blossom_altar", "花神石台仪式");
		builder.add("jei.floral_shadow.extractor.time", "耗时 %1$s 秒");
		builder.add("jei.floral_shadow.extractor.tooltip", "将 1 朵原版绑定花与 4 份对应花尘放入萃花台，耗时 4 秒淬炼出专属灵花。");
		builder.add("jei.floral_shadow.altar.requirement_pots", "周围 8 盆花 · 3.0 秒");
		builder.add("jei.floral_shadow.altar.requirement_biome", "繁花森林/向日葵平原 · 8 盆花");
		builder.add("jei.floral_shadow.altar.tooltip.structure", "仪式结构：石台四周 3×3 环绕摆放 8 个插有任意花朵的花盆。");
		builder.add("jei.floral_shadow.altar.tooltip.shapeless", "3 个输入槽不限摆放顺序，满足材料与结构后自动共鸣 3 秒完成。");
		builder.add("jei.floral_shadow.altar.tooltip.biome", "群系限定：必须在「繁花森林」或「向日葵平原」群系中才能凝聚春息结晶！");
		builder.add("jei.floral_shadow.info.floral_extractor", "萃花台可将 1 朵原版绑定花与 4 份对应花尘淬炼为发光专属灵花，用于后续在花神石台铸造五大花神核心。");
		builder.add("jei.floral_shadow.info.blossom_altar", "花神石台需在其周围 3×3 环绕摆放 8 个插有任意花朵的花盆才能启动。支持无序投入材料铸造春息结晶、落芳弓与五大花神核心。");
		builder.add("jei.floral_shadow.info.spring_breath_crystal", "春息结晶必须在「繁花森林」或「向日葵平原」群系中的花神石台合成（需周围 8 盆花，材料为任意花尘 ×8 + 金锭 + 玻璃瓶）。");
		builder.add("jei.floral_shadow.info.falling_blossom_bow", "主手持落芳弓按 [G] 打开花神核心插槽。镶嵌核心后，携带装有对应花尘的「缀花囊」即可自动供弹并触发专属花神技能。");
		builder.add("jei.floral_shadow.info.blossom_dew", "花神凝露可由酿造台用水瓶 + 对应原版花酿制（上限堆叠 16）。在铁砧中与对应花神核心合成，每瓶消耗 5 级经验恢复 50 点耐久，支持批量修复且无铁砧递增惩罚。");
	}
}

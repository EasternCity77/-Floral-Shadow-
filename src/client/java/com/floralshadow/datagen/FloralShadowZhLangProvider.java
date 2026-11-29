package com.floralshadow.datagen;

import com.floralshadow.registry.ModItems;
import com.floralshadow.registry.ModMobEffects;
import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricLanguageProvider;
import net.minecraft.core.HolderLookup;

import java.util.concurrent.CompletableFuture;

/**
 * 简体中文（zh_cn）语言文件生成器。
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
		builder.add("key.category.floral_shadow.main", "花弓箭影");
		builder.add("key.floral_shadow.open_bow_core", "打开落芳弓核心插槽");

		// 容器标题
		builder.add("container.floral_shadow.blossom_pouch", "缀花囊");
		builder.add("container.floral_shadow.bow_core", "落芳弓 · 花神核心槽");

		// 武器与容器
		builder.add(ModItems.FALLING_BLOSSOM_BOW, "落芳弓");
		builder.add(ModItems.BLOSSOM_POUCH, "缀花囊");

		// 五大花神核心
		builder.add(ModItems.REDTHORN_HEART, "红棘心");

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

		// 短名称（供缀花囊 Tooltip 与提示消息拼接）
		builder.add("core.floral_shadow.redthorn.dust_short", "红棘花尘");
		builder.add("core.floral_shadow.slumber.dust_short", "眠花花尘");
		builder.add("core.floral_shadow.orchid.dust_short", "幽兰花尘");
		builder.add("core.floral_shadow.sun_ember.dust_short", "逐阳花尘");
		builder.add("core.floral_shadow.wither_curse.dust_short", "枯荣花尘");

		// 状态效果与实体
		builder.add(ModMobEffects.BLEEDING.value(), "流血");
		builder.add("entity.floral_shadow.blossom_arrow", "落芳箭");

		// 死亡播报
		builder.add("death.attack.floral_shadow.bleeding", "%1$s 流血过多而亡");
		builder.add("death.attack.floral_shadow.bleeding.player", "%1$s 因 %2$s 施加的红棘流血而亡");
		builder.add("death.attack.floral_shadow.blossom_arrow", "%1$s 被落芳箭射杀");
		builder.add("death.attack.floral_shadow.blossom_arrow.player", "%1$s 被 %2$s 的落芳箭射杀");

		// Tooltip 说明
		builder.add("tooltip.floral_shadow.flower_dust", "装入「缀花囊」后，落芳弓将自动汲取作为弹药");
		builder.add("tooltip.floral_shadow.blossom_dew", "铁砧修复花神核心：每瓶消耗 %2$s 级经验恢复 %1$s 耐久（支持多瓶批量修复且免惩罚）");
		builder.add("tooltip.floral_shadow.core_durability", "核心耐久：%1$s / %2$s");
		builder.add("tooltip.floral_shadow.core_withered", "⚠ 核心即将枯萎，建议及时使用凝露修复");
		builder.add("tooltip.floral_shadow.core_depleted", "✖ 核心已凋零失效，请取出并在铁砧用对应凝露修复");
		builder.add("tooltip.floral_shadow.redthorn_crit", "红棘暴击率：%1$s%% / 40%%（已击杀 %2$s）");
		builder.add("tooltip.floral_shadow.redthorn_desc", "物理爆发 · 10秒流血(最高2层) · 满蓄3连分裂箭 · 击杀成长暴击");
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
		builder.add("message.floral_shadow.missing_flower_dust", "缀花囊中缺少 %1$s！");
		builder.add("message.floral_shadow.core_depleted_hint", "当前花神核心已耗尽，将按普通弓消耗箭矢（按 G 取出修复）");
		builder.add("message.floral_shadow.core_just_depleted", "花神核心耐久已耗尽！请按 G 取出并使用对应凝露修复");
		builder.add("message.floral_shadow.redthorn_crit_up", "红棘心杀意凝结：暴击率提升至 %1$s%%（累计击杀 %2$s）");
	}
}

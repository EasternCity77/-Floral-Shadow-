package com.floralshadow.registry;

import com.floralshadow.FloralShadowMod;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.damagesource.DamageType;

/**
 * 自定义伤害类型：
 * - BLEEDING：红棘心流血（绕过无敌帧、无击退）
 * - BLOSSOM_ARROW：花神箭矢弹射物（绕过无敌帧，确保 3 支分裂箭全额结算）
 * - SUNBURN：逐阳烬阳光灼烧（绕过无敌帧、无击退、火焰属性）
 * - ORCHID_PURIFY：幽兰魄对亡灵的纯净真实伤害（绕过护甲与无敌帧）
 */
public final class ModDamageTypes {
	public static final ResourceKey<DamageType> BLEEDING = ResourceKey.create(
			Registries.DAMAGE_TYPE,
			FloralShadowMod.id("bleeding")
	);

	public static final ResourceKey<DamageType> BLOSSOM_ARROW = ResourceKey.create(
			Registries.DAMAGE_TYPE,
			FloralShadowMod.id("blossom_arrow")
	);

	public static final ResourceKey<DamageType> SUNBURN = ResourceKey.create(
			Registries.DAMAGE_TYPE,
			FloralShadowMod.id("sunburn")
	);

	public static final ResourceKey<DamageType> ORCHID_PURIFY = ResourceKey.create(
			Registries.DAMAGE_TYPE,
			FloralShadowMod.id("orchid_purify")
	);

	private ModDamageTypes() {}
}

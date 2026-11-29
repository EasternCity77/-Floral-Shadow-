package com.floralshadow.registry;

import com.floralshadow.FloralShadowMod;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.damagesource.DamageType;

/**
 * 自定义伤害类型：
 * - BLEEDING：绕过受击无敌帧且无击退，不打断玩家连招。
 * - BLOSSOM_ARROW：绕过受击无敌帧的弹射物伤害，确保红棘心 3 支分裂箭全部结算。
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

	private ModDamageTypes() {}
}

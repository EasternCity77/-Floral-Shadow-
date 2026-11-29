package com.floralshadow.registry;

import com.floralshadow.FloralShadowMod;
import com.floralshadow.effect.BleedingMobEffect;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.effect.MobEffect;

/**
 * 自定义状态效果注册表（M1：流血；M2 将扩展催眠、混乱、赏金标记等）。
 */
public final class ModMobEffects {
	public static final Holder<MobEffect> BLEEDING = Registry.registerForHolder(
			BuiltInRegistries.MOB_EFFECT,
			FloralShadowMod.id("bleeding"),
			new BleedingMobEffect()
	);

	private ModMobEffects() {}

	public static void initialize() {
		FloralShadowMod.LOGGER.debug("Registered mob effects for {}", FloralShadowMod.MOD_ID);
	}
}

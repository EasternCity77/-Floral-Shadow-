package com.floralshadow.registry;

import com.floralshadow.FloralShadowMod;
import com.floralshadow.effect.BleedingMobEffect;
import com.floralshadow.effect.BountyMarkMobEffect;
import com.floralshadow.effect.ConfusionMobEffect;
import com.floralshadow.effect.SleepImmunityMobEffect;
import com.floralshadow.effect.SleepMobEffect;
import com.floralshadow.effect.SunburnMobEffect;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.effect.MobEffect;

/**
 * 自定义状态效果注册表（五大花神核心全部状态）。
 */
public final class ModMobEffects {
	public static final Holder<MobEffect> BLEEDING = register("bleeding", new BleedingMobEffect());
	public static final Holder<MobEffect> SLEEP = register("sleep", new SleepMobEffect());
	public static final Holder<MobEffect> SLEEP_IMMUNITY = register("sleep_immunity", new SleepImmunityMobEffect());
	public static final Holder<MobEffect> CONFUSION = register("confusion", new ConfusionMobEffect());
	public static final Holder<MobEffect> BOUNTY_MARK = register("bounty_mark", new BountyMarkMobEffect());
	public static final Holder<MobEffect> SUNBURN = register("sunburn", new SunburnMobEffect());

	private ModMobEffects() {}

	private static Holder<MobEffect> register(String path, MobEffect effect) {
		return Registry.registerForHolder(BuiltInRegistries.MOB_EFFECT, FloralShadowMod.id(path), effect);
	}

	public static void initialize() {
		FloralShadowMod.LOGGER.debug("Registered mob effects for {}", FloralShadowMod.MOD_ID);
	}
}

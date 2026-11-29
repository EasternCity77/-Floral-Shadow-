package com.floralshadow.effect;

import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;

/**
 * 眠花种「催眠免疫」标记效果：被催眠后的目标在结束后拥有 10 秒控制免疫期，防止无限连控。
 */
public class SleepImmunityMobEffect extends MobEffect {
	public SleepImmunityMobEffect() {
		super(MobEffectCategory.NEUTRAL, 0x6F5385);
	}
}

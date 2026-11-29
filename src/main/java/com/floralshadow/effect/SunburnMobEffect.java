package com.floralshadow.effect;

import com.floralshadow.registry.ModDamageTypes;
import net.fabricmc.fabric.api.tag.convention.v2.ConventionalEntityTypeTags;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.EntityTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.LivingEntity;

/**
 * 逐阳烬「阳光灼烧」状态效果（10 秒）：
 * - 每秒造成 4 伤害，对亡灵生物额外 +50%（6 伤害/秒），对 Boss 伤害减半；
 * - 使用绕过无敌帧且无击退的自定义 DamageType（floral_shadow:sunburn）。
 */
public class SunburnMobEffect extends MobEffect {
	private static final DustParticleOptions SOLAR_DUST = new DustParticleOptions(0xFFD54F, 1.0F);

	public SunburnMobEffect() {
		super(MobEffectCategory.HARMFUL, 0xFFB830);
	}

	@Override
	public boolean shouldApplyEffectTickThisTick(int duration, int amplifier) {
		return duration > 0 && duration % 20 == 0;
	}

	@Override
	public boolean applyEffectTick(ServerLevel level, LivingEntity entity, int amplifier) {
		float damage = 4.0F;
		if (entity.is(EntityTypeTags.UNDEAD)) {
			damage *= 1.5F; // 亡灵 6 伤/秒
		}
		if (entity.is(ConventionalEntityTypeTags.BOSSES)) {
			damage *= 0.5F; // Boss 减半
		}

		DamageSource source = level.damageSources().source(ModDamageTypes.SUNBURN);
		entity.hurtServer(level, source, damage);

		level.sendParticles(
				SOLAR_DUST,
				entity.getX(), entity.getY() + entity.getBbHeight() * 0.55, entity.getZ(),
				6, entity.getBbWidth() * 0.35, entity.getBbHeight() * 0.25, entity.getBbWidth() * 0.35, 0.02
		);
		level.sendParticles(
				ParticleTypes.FLAME,
				entity.getX(), entity.getY() + entity.getBbHeight() * 0.4, entity.getZ(),
				2, 0.25, 0.2, 0.25, 0.01
		);
		return true;
	}
}

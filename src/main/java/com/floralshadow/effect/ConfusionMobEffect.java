package com.floralshadow.effect;

import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.phys.AABB;

import java.util.List;

/**
 * 眠花种「混乱」状态效果（催眠结束后触发 2 秒，Boss 免疫）：
 * 允许移动，每 6 tick 强制随机锁定周围 8 格内任意存活生物（含敌我）发起攻击！
 */
public class ConfusionMobEffect extends MobEffect {
	private static final DustParticleOptions CONFUSION_DUST = new DustParticleOptions(0xD95BFF, 0.85F);

	public ConfusionMobEffect() {
		super(MobEffectCategory.HARMFUL, 0xC74BE8);
	}

	@Override
	public boolean shouldApplyEffectTickThisTick(int duration, int amplifier) {
		return duration % 6 == 0;
	}

	@Override
	public boolean applyEffectTick(ServerLevel level, LivingEntity entity, int amplifier) {
		if (entity instanceof Mob mob) {
			AABB box = mob.getBoundingBox().inflate(8.0);
			List<LivingEntity> candidates = level.getEntitiesOfClass(
					LivingEntity.class,
					box,
					other -> other != mob && other.isAlive() && !other.isSpectator()
			);
			if (!candidates.isEmpty()) {
				LivingEntity pick = candidates.get(level.getRandom().nextInt(candidates.size()));
				mob.setTarget(pick);
			}
		}

		level.sendParticles(
				CONFUSION_DUST,
				entity.getX(),
				entity.getY() + entity.getBbHeight() + 0.15,
				entity.getZ(),
				3, 0.3, 0.15, 0.3, 0.02
		);
		return true;
	}
}

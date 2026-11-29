package com.floralshadow.effect;

import com.floralshadow.registry.ModMobEffects;
import net.fabricmc.fabric.api.tag.convention.v2.ConventionalEntityTypeTags;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;

/**
 * 眠花种「催眠」状态效果：
 * - 持续 5 秒（Boss 为 1 秒打断），配合 MobSleepMixin 冻结生物移动与攻击；
 * - 结束瞬间自动触发 2 秒「混乱」（Boss 免疫）。
 */
public class SleepMobEffect extends MobEffect {
	private static final DustParticleOptions SLEEP_DUST = new DustParticleOptions(0xB466E8, 0.9F);

	public SleepMobEffect() {
		super(MobEffectCategory.HARMFUL, 0x9B4DCA);
	}

	@Override
	public boolean shouldApplyEffectTickThisTick(int duration, int amplifier) {
		return true;
	}

	@Override
	public boolean applyEffectTick(ServerLevel level, LivingEntity entity, int amplifier) {
		if (entity instanceof Mob mob) {
			mob.getNavigation().stop();
			mob.setTarget(null);
		}
		// 抑制水平移动（对玩家与其他实体同样生效）
		var vel = entity.getDeltaMovement();
		entity.setDeltaMovement(vel.x * 0.15, vel.y, vel.z * 0.15);

		if (entity.tickCount % 6 == 0) {
			level.sendParticles(
					SLEEP_DUST,
					entity.getX(),
					entity.getY() + entity.getBbHeight() + 0.25,
					entity.getZ(),
					2, 0.25, 0.1, 0.25, 0.01
			);
		}

		// 催眠最后 1 tick 自动衔接 2 秒「混乱」（Boss 免疫混乱）
		MobEffectInstance inst = entity.getEffect(ModMobEffects.SLEEP);
		if (inst != null && inst.getDuration() == 1 && !entity.is(ConventionalEntityTypeTags.BOSSES)) {
			entity.addEffect(new MobEffectInstance(ModMobEffects.CONFUSION, 40, 0, false, true, true));
		}
		return true;
	}
}

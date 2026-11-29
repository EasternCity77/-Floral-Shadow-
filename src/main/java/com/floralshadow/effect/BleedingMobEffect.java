package com.floralshadow.effect;

import com.floralshadow.registry.ModDamageTypes;
import net.fabricmc.fabric.api.tag.convention.v2.ConventionalEntityTypeTags;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;

import java.util.Collections;
import java.util.Map;
import java.util.UUID;
import java.util.WeakHashMap;

/**
 * 红棘心专属「流血」状态效果：
 * - 持续 10 秒，每秒造成 2 伤害（1❤️），最高叠加 2 层（4 伤害/秒）；
 * - 对 Boss（#c:bosses）生效，伤害减半以保持平衡；
 * - 使用绕过受击无敌帧且无击退的自定义 DamageType（floral_shadow:bleeding），不卡连招；
 * - 追踪施加流血的射手 UUID，确保流血致死依然能正确结算红棘心击杀暴击成长。
 */
public class BleedingMobEffect extends MobEffect {
	private static final int BLOOD_COLOR = 0xC4162E;
	private static final DustParticleOptions BLOOD_DUST = new DustParticleOptions(BLOOD_COLOR, 0.9F);
	private static final Map<LivingEntity, AttackerAttribution> ATTRIBUTIONS =
			Collections.synchronizedMap(new WeakHashMap<>());

	public BleedingMobEffect() {
		super(MobEffectCategory.HARMFUL, BLOOD_COLOR);
	}

	public static void recordAttacker(LivingEntity victim, UUID attackerUuid, long gameTime) {
		if (attackerUuid != null) {
			ATTRIBUTIONS.put(victim, new AttackerAttribution(attackerUuid, gameTime + 260L));
		}
	}

	public static UUID getAttributedAttacker(LivingEntity victim, long gameTime) {
		AttackerAttribution record = ATTRIBUTIONS.get(victim);
		if (record == null || gameTime > record.expiresAtTick) {
			return null;
		}
		return record.attackerUuid;
	}

	@Override
	public boolean shouldApplyEffectTickThisTick(int duration, int amplifier) {
		// 每 20 tick（1 秒）触发一次流血伤害
		return duration > 0 && duration % 20 == 0;
	}

	@Override
	public boolean applyEffectTick(ServerLevel level, LivingEntity entity, int amplifier) {
		int stacks = Math.min(2, amplifier + 1); // 最高叠加 2 层
		float damage = 2.0F * stacks;

		// Boss 生效但伤害减半
		if (entity.is(ConventionalEntityTypeTags.BOSSES)) {
			damage *= 0.5F;
		}

		UUID attackerId = getAttributedAttacker(entity, level.getGameTime());
		Entity attacker = attackerId != null ? level.getEntity(attackerId) : null;
		DamageSource source = attacker != null
				? level.damageSources().source(ModDamageTypes.BLEEDING, attacker, attacker)
				: level.damageSources().source(ModDamageTypes.BLEEDING);

		entity.hurtServer(level, source, damage);

		// 爆发少量血红花尘粒子提示流血跳伤
		level.sendParticles(
				BLOOD_DUST,
				entity.getX(),
				entity.getY() + entity.getBbHeight() * 0.55,
				entity.getZ(),
				4 + stacks * 2,
				entity.getBbWidth() * 0.35,
				entity.getBbHeight() * 0.25,
				entity.getBbWidth() * 0.35,
				0.02
		);
		return true;
	}

	private record AttackerAttribution(UUID attackerUuid, long expiresAtTick) {}
}

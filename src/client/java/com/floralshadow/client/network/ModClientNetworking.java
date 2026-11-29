package com.floralshadow.client.network;

import com.floralshadow.core.FlowerCoreType;
import com.floralshadow.network.BlossomEffectPayload;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.particles.ColorParticleOption;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.RandomSource;

/**
 * 客户端特效网络接收器：负责将服务端广播的动效包渲染为高密度花瓣与星尘爆发粒子。
 */
public final class ModClientNetworking {
	private ModClientNetworking() {}

	public static void initialize() {
		ClientPlayNetworking.registerGlobalReceiver(BlossomEffectPayload.TYPE, (payload, context) -> {
			context.client().execute(() -> {
				ClientLevel level = context.client().level;
				if (level == null) {
					return;
				}
				spawnEffect(level, payload);
			});
		});
	}

	private static void spawnEffect(ClientLevel level, BlossomEffectPayload payload) {
		RandomSource rand = level.getRandom();
		FlowerCoreType type = payload.coreType();
		double x = payload.x();
		double y = payload.y();
		double z = payload.z();

		switch (payload.kind()) {
			case FULL_CHARGE -> {
				// 满蓄瞬间：围绕弓臂绽放明亮醒目的发光花尘脉冲环 + 纷飞花瓣
				DustParticleOptions glowDust = new DustParticleOptions(type.glowColor(), 1.35F);
				ColorParticleOption petal = ColorParticleOption.create(ParticleTypes.TINTED_LEAVES, type.primaryColorArgb());
				for (int i = 0; i < 24; i++) {
					double angle = (Math.PI * 2.0 * i) / 24.0;
					double vx = Math.cos(angle) * 0.16;
					double vy = Math.sin(angle * 2.0) * 0.05 + 0.03;
					double vz = Math.sin(angle) * 0.16;
					level.addParticle(glowDust, x, y, z, vx, vy, vz);
					if (i % 2 == 0) {
						level.addParticle(petal, x, y, z, vx * 0.8, vy + 0.03, vz * 0.8);
					}
				}
				level.addParticle(ParticleTypes.END_ROD, x, y, z, 0.0, 0.04, 0.0);
			}
			case ARROW_HIT -> {
				// 命中爆发：红花瓣与花尘向四周四散绽放
				DustParticleOptions dust = new DustParticleOptions(type.primaryColor(), 1.0F);
				ColorParticleOption petal = ColorParticleOption.create(ParticleTypes.TINTED_LEAVES, type.primaryColorArgb());
				for (int i = 0; i < 14; i++) {
					double vx = (rand.nextDouble() - 0.5) * 0.35;
					double vy = (rand.nextDouble() - 0.2) * 0.3;
					double vz = (rand.nextDouble() - 0.5) * 0.35;
					level.addParticle(petal, x, y, z, vx, vy, vz);
					level.addParticle(dust, x, y, z, vx * 0.6, vy * 0.6, vz * 0.6);
				}
			}
			case ARROW_CRIT_HIT -> {
				// 红棘心暴击爆发：双环花瓣盛放 + 高亮辉光粒子 + 暴击星芒
				DustParticleOptions glowDust = new DustParticleOptions(type.glowColor(), 1.35F);
				ColorParticleOption petal = ColorParticleOption.create(ParticleTypes.TINTED_LEAVES, type.primaryColorArgb());
				for (int i = 0; i < 24; i++) {
					double angle = (Math.PI * 2.0 * i) / 24.0;
					double speed = 0.22 + rand.nextDouble() * 0.16;
					double vx = Math.cos(angle) * speed;
					double vy = (rand.nextDouble() - 0.15) * 0.35;
					double vz = Math.sin(angle) * speed;
					level.addParticle(petal, x, y, z, vx, vy, vz);
					level.addParticle(glowDust, x, y, z, vx * 0.8, vy * 0.8, vz * 0.8);
				}
				for (int i = 0; i < 10; i++) {
					level.addParticle(
							ParticleTypes.CRIT,
							x, y, z,
							(rand.nextDouble() - 0.5) * 0.45,
							rand.nextDouble() * 0.35,
							(rand.nextDouble() - 0.5) * 0.45
					);
				}
			}
			case CORE_DEPLETED -> {
				// 核心耐久归零：暗淡枯萎花瓣凋落 + 灰烟消散
				ColorParticleOption witheredPetal = ColorParticleOption.create(ParticleTypes.TINTED_LEAVES, type.witheredColorArgb());
				for (int i = 0; i < 18; i++) {
					level.addParticle(
							witheredPetal,
							x + (rand.nextDouble() - 0.5) * 0.6,
							y + (rand.nextDouble() - 0.5) * 0.4,
							z + (rand.nextDouble() - 0.5) * 0.6,
							(rand.nextDouble() - 0.5) * 0.08,
							-0.06,
							(rand.nextDouble() - 0.5) * 0.08
					);
					if (i % 3 == 0) {
						level.addParticle(ParticleTypes.SMOKE, x, y, z,
								(rand.nextDouble() - 0.5) * 0.05, 0.04, (rand.nextDouble() - 0.5) * 0.05);
					}
				}
			}
		}
	}
}

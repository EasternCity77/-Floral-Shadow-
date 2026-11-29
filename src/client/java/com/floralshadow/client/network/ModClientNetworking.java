package com.floralshadow.client.network;

import com.floralshadow.core.FlowerCoreType;
import com.floralshadow.network.BlossomEffectPayload;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.particles.ColorParticleOption;
import net.minecraft.core.particles.DustColorTransitionOptions;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.RandomSource;
import net.minecraft.world.phys.Vec3;

/**
 * 客户端特效网络接收器：负责渲染定向满蓄气旋风洞、花瓣命中爆裂与枯萎凋落特效。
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
		Vec3 pos = payload.pos();
		double x = pos.x;
		double y = pos.y;
		double z = pos.z;

		switch (payload.kind()) {
			case FULL_CHARGE -> {
				// 方案 A：满蓄刹那「气旋开道」——沿瞄准轴线轰然排开 3 道中空螺旋花瓣风环！
				Vec3 dir = payload.direction().lengthSqr() > 1.0E-4
						? payload.direction().normalize()
						: new Vec3(0.0, 0.0, 1.0);
				Vec3 worldUp = Math.abs(dir.y) > 0.96 ? new Vec3(1.0, 0.0, 0.0) : new Vec3(0.0, 1.0, 0.0);
				Vec3 right = dir.cross(worldUp).normalize();
				Vec3 up = right.cross(dir).normalize();

				ColorParticleOption petal = ColorParticleOption.create(ParticleTypes.TINTED_LEAVES, type.primaryColorArgb());
				DustColorTransitionOptions vortexGlow = new DustColorTransitionOptions(0xFFF2F6, type.glowColor(), 0.72F);

				// 3 道沿视线由近及远逐级张开的中空光环（中心半径 >= 0.90 格，绝不遮挡准星）
				double[] depths = {1.75, 2.95, 4.35};
				double[] radii = {0.92, 1.22, 1.58};
				int[] counts = {14, 16, 18};

				for (int ring = 0; ring < depths.length; ring++) {
					Vec3 center = pos.add(dir.scale(depths[ring]));
					int count = counts[ring];
					double radius = radii[ring];
					double phase = ring * 0.65;

					for (int i = 0; i < count; i++) {
						double angle = phase + (Math.PI * 2.0 * i) / count;
						Vec3 radial = right.scale(Math.cos(angle)).add(up.scale(Math.sin(angle)));
						Vec3 tangent = right.scale(-Math.sin(angle)).add(up.scale(Math.cos(angle)));
						Vec3 p = center.add(radial.scale(radius));

						// 切向急旋 + 径向外推（排开空气）+ 略微向前推进
						Vec3 vel = tangent.scale(0.15).add(radial.scale(0.10)).add(dir.scale(0.08));
						level.addParticle(petal, p.x, p.y, p.z, vel.x, vel.y, vel.z);
						level.addParticle(vortexGlow, p.x, p.y, p.z, vel.x * 0.75, vel.y * 0.75, vel.z * 0.75);

						if (i % 4 == 0) {
							level.addParticle(
									ParticleTypes.END_ROD,
									p.x, p.y, p.z,
									vel.x * 0.6, vel.y * 0.6, vel.z * 0.6
							);
						}
					}
				}
			}
			case ARROW_HIT -> {
				// 命中爆发：红花瓣与花尘向四周四散绽放
				DustParticleOptions dust = new DustParticleOptions(type.primaryColor(), 1.0F);
				ColorParticleOption petal = ColorParticleOption.create(ParticleTypes.TINTED_LEAVES, type.primaryColorArgb());
				for (int i = 0; i < 16; i++) {
					double vx = (rand.nextDouble() - 0.5) * 0.36;
					double vy = (rand.nextDouble() - 0.2) * 0.32;
					double vz = (rand.nextDouble() - 0.5) * 0.36;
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

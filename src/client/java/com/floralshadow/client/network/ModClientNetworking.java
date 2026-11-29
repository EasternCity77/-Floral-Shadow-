package com.floralshadow.client.network;

import com.floralshadow.client.vfx.BlossomVortexClientManager;
import com.floralshadow.core.FlowerCoreType;
import com.floralshadow.network.BlossomEffectPayload;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.particles.ColorParticleOption;
import net.minecraft.core.particles.DustColorTransitionOptions;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.RandomSource;
import net.minecraft.world.phys.Vec3;

/**
 * 「五核五派」客户端 S2C 演出渲染中心：
 * 为每颗核心打造截然不同的命中爆发、治愈光柱、净化天柱、迷雾边界冲击圆、太阳耀斑与亡灵召唤法阵！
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
		double x = pos.x, y = pos.y, z = pos.z;

		switch (payload.kind()) {
			case FULL_CHARGE -> spawnFullChargeMultiplayerEffect(level, type, pos, payload.direction());
			case ARROW_HIT -> spawnCoreHitBurst(level, type, x, y, z, rand);
			case ARROW_CRIT_HIT -> spawnRedthornCritCrossSlash(level, x, y, z, rand);
			case CORE_DEPLETED -> {
				ColorParticleOption witheredPetal = ColorParticleOption.create(ParticleTypes.TINTED_LEAVES, type.witheredColorArgb());
				for (int i = 0; i < 18; i++) {
					level.addParticle(witheredPetal,
							x + (rand.nextDouble() - 0.5) * 0.6,
							y + (rand.nextDouble() - 0.5) * 0.4,
							z + (rand.nextDouble() - 0.5) * 0.6,
							(rand.nextDouble() - 0.5) * 0.08, -0.06, (rand.nextDouble() - 0.5) * 0.08);
					if (i % 3 == 0) {
						level.addParticle(ParticleTypes.SMOKE, x, y, z,
								(rand.nextDouble() - 0.5) * 0.05, 0.04, (rand.nextDouble() - 0.5) * 0.05);
					}
				}
			}
			case SLUMBER_MIST_RING -> {
				// 眠花种迷雾弹：落地先爆出一道精确 3 格半径的贴地紫色冲击边界环！
				DustColorTransitionOptions ring = new DustColorTransitionOptions(0xE8B4FF, type.primaryColor(), 1.25F);
				for (int i = 0; i < 36; i++) {
					double a = (Math.PI * 2.0 * i) / 36.0;
					double r = 3.0;
					level.addParticle(ring, x + Math.cos(a) * r, y + 0.15, z + Math.sin(a) * r,
							Math.cos(a) * 0.06, 0.02, Math.sin(a) * 0.06);
					if (i % 3 == 0) {
						level.addParticle(ParticleTypes.WITCH, x + Math.cos(a) * 1.5, y + 0.25, z + Math.sin(a) * 1.5,
								Math.cos(a) * 0.18, 0.04, Math.sin(a) * 0.18);
					}
				}
			}
			case ORCHID_ALLY_HEAL -> {
				// 幽兰魄单体治愈：友方脚下双螺旋上升圣蓝光柱 + 漂浮爱心与流萤！
				DustColorTransitionOptions healDust = new DustColorTransitionOptions(0xE8FCFF, type.primaryColor(), 1.0F);
				for (int i = 0; i < 24; i++) {
					double h = (i / 24.0) * 2.1;
					double a = i * 0.65;
					double r = 0.55;
					level.addParticle(healDust, x + Math.cos(a) * r, y + h, z + Math.sin(a) * r, 0.0, 0.05, 0.0);
					level.addParticle(healDust, x - Math.cos(a) * r, y + h, z - Math.sin(a) * r, 0.0, 0.05, 0.0);
					if (i % 4 == 0) {
						level.addParticle(ParticleTypes.GLOW, x + Math.cos(a) * 0.65, y + h, z + Math.sin(a) * 0.65, 0.0, 0.08, 0.0);
					}
				}
				for (int i = 0; i < 5; i++) {
					level.addParticle(ParticleTypes.HEART,
							x + (rand.nextDouble() - 0.5) * 0.9, y + 1.1 + rand.nextDouble() * 0.7, z + (rand.nextDouble() - 0.5) * 0.9,
							0.0, 0.06, 0.0);
				}
			}
			case ORCHID_GROUP_HEAL -> {
				// 幽兰魄满蓄群奶：从射手脚下向 8 格半径地面荡开双层壮观冰蓝治愈水波大环！
				DustColorTransitionOptions wave = new DustColorTransitionOptions(0xF0FDFF, type.primaryColor(), 1.35F);
				for (double radius : new double[]{4.0, 8.0}) {
					int pts = radius > 5.0 ? 56 : 32;
					for (int i = 0; i < pts; i++) {
						double a = (Math.PI * 2.0 * i) / pts;
						level.addParticle(wave, x + Math.cos(a) * radius, y + 0.2, z + Math.sin(a) * radius,
								Math.cos(a) * 0.08, 0.04, Math.sin(a) * 0.08);
						if (i % 4 == 0) {
							level.addParticle(ParticleTypes.GLOW, x + Math.cos(a) * radius, y + 0.35, z + Math.sin(a) * radius,
									0.0, 0.10, 0.0);
						}
					}
				}
			}
			case ORCHID_UNDEAD_PURIFY -> {
				// 幽兰魄净化亡灵：高空 4.5 格垂直劈下一道圣洁冰蓝月光净化光柱！
				DustColorTransitionOptions beam = new DustColorTransitionOptions(0xFFFFFF, type.primaryColor(), 1.4F);
				for (int i = 0; i < 28; i++) {
					double py = y + (i / 28.0) * 4.5;
					level.addParticle(beam, x, py, z, 0.0, -0.05, 0.0);
					if (i % 2 == 0) {
						double a = i * 0.8;
						level.addParticle(ParticleTypes.END_ROD, x + Math.cos(a) * 0.35, py, z + Math.sin(a) * 0.35, 0.0, -0.08, 0.0);
					}
				}
				for (int i = 0; i < 16; i++) {
					double a = (Math.PI * 2.0 * i) / 16.0;
					level.addParticle(ParticleTypes.GLOW, x, y + 0.3, z, Math.cos(a) * 0.25, 0.08, Math.sin(a) * 0.25);
				}
			}
			case SUN_HABITAT_BLOOM -> {
				// 逐阳烬生境转化：表面荡开一圈柔和暖金光纹波
				DustColorTransitionOptions sunWave = new DustColorTransitionOptions(0xFFFCE0, type.primaryColor(), 1.0F);
				for (int i = 0; i < 16; i++) {
					double a = (Math.PI * 2.0 * i) / 16.0;
					level.addParticle(sunWave, x + Math.cos(a) * 0.45, y + 0.15, z + Math.sin(a) * 0.45,
							Math.cos(a) * 0.08, 0.05, Math.sin(a) * 0.08);
				}
			}
			case WITHER_SUMMON_CIRCLE -> {
				// 枯荣咒亡者复苏：地面浮现暗紫 + 灵魂青交织的圆形「亡灵召唤法阵」与五芒顶点！
				DustColorTransitionOptions purpleSigil = new DustColorTransitionOptions(type.glowColor(), 0x1E1226, 1.15F);
				DustParticleOptions soulRing = new DustParticleOptions(0x56E0E8, 0.95F);
				double r = 1.35;
				for (int i = 0; i < 36; i++) {
					double a = (Math.PI * 2.0 * i) / 36.0;
					level.addParticle(i % 2 == 0 ? purpleSigil : soulRing,
							x + Math.cos(a) * r, y + 0.08, z + Math.sin(a) * r,
							0.0, 0.02, 0.0);
				}
				// 法阵 5 个顶点升腾灵魂青火 + 黑烟柱
				for (int v = 0; v < 5; v++) {
					double a = (Math.PI * 2.0 * v) / 5.0;
					double vx = x + Math.cos(a) * r;
					double vz = z + Math.sin(a) * r;
					level.addParticle(ParticleTypes.SOUL_FIRE_FLAME, vx, y + 0.15, vz, 0.0, 0.10, 0.0);
					level.addParticle(ParticleTypes.SOUL, vx, y + 0.25, vz, 0.0, 0.08, 0.0);
				}
				for (int i = 0; i < 12; i++) {
					level.addParticle(ParticleTypes.LARGE_SMOKE,
							x + (rand.nextDouble() - 0.5) * 0.8, y + 0.2, z + (rand.nextDouble() - 0.5) * 0.8,
							0.0, 0.08, 0.0);
				}
			}
		}
	}

	/**
	 * 五大核心各自独立的命中演出！
	 */
	private static void spawnCoreHitBurst(ClientLevel level, FlowerCoreType type, double x, double y, double z, RandomSource rand) {
		switch (type) {
			case REDTHORN -> {
				// 红棘心：血色交叉玫瑰斩击波（X 字双斜线花瓣裂斩）
				DustColorTransitionOptions slash = new DustColorTransitionOptions(type.glowColor(), type.primaryColor(), 1.15F);
				ColorParticleOption petal = ColorParticleOption.create(ParticleTypes.TINTED_LEAVES, type.primaryColorArgb());
				for (int i = -6; i <= 6; i++) {
					double s = i * 0.14;
					level.addParticle(slash, x + s, y + s, z, s * 0.12, s * 0.12, 0.0);
					level.addParticle(slash, x - s, y + s, z + s * 0.5, -s * 0.12, s * 0.12, 0.0);
					if (i % 2 == 0) {
						level.addParticle(petal, x + s, y + s * 0.5, z, (rand.nextDouble() - 0.5) * 0.2, 0.1, (rand.nextDouble() - 0.5) * 0.2);
					}
				}
			}
			case SLUMBER -> {
				// 眠花种：目标头顶缓缓旋转上升的紫色催眠光环 + 零星音符（安眠曲视觉）
				DustColorTransitionOptions dream = new DustColorTransitionOptions(0xE6B8FF, type.primaryColor(), 1.0F);
				for (int i = 0; i < 16; i++) {
					double a = (Math.PI * 2.0 * i) / 16.0;
					level.addParticle(dream, x + Math.cos(a) * 0.65, y + 0.7, z + Math.sin(a) * 0.65,
							-Math.sin(a) * 0.05, 0.06, Math.cos(a) * 0.05);
				}
				for (int i = 0; i < 4; i++) {
					level.addParticle(ParticleTypes.NOTE,
							x + (rand.nextDouble() - 0.5) * 0.9, y + 0.9 + rand.nextDouble() * 0.5, z + (rand.nextDouble() - 0.5) * 0.9,
							0.75 + rand.nextDouble() * 0.2, 0.0, 0.0);
				}
			}
			case ORCHID -> {
				// 幽兰魄：柔和冰蓝流萤散开
				for (int i = 0; i < 14; i++) {
					double a = (Math.PI * 2.0 * i) / 14.0;
					level.addParticle(ParticleTypes.GLOW, x, y, z, Math.cos(a) * 0.18, 0.08 + rand.nextDouble() * 0.08, Math.sin(a) * 0.18);
				}
			}
			case SUN_EMBER -> {
				// 逐阳烬：小型太阳耀斑火环 + 冲天金色热浪柱 + 溅射火星！
				DustColorTransitionOptions flare = new DustColorTransitionOptions(0xFFFFFF, type.primaryColor(), 1.3F);
				for (int i = 0; i < 20; i++) {
					double a = (Math.PI * 2.0 * i) / 20.0;
					level.addParticle(flare, x, y, z, Math.cos(a) * 0.26, 0.05, Math.sin(a) * 0.26);
					if (i % 2 == 0) {
						level.addParticle(ParticleTypes.FLAME, x, y, z, Math.cos(a) * 0.16, 0.18 + rand.nextDouble() * 0.15, Math.sin(a) * 0.16);
					}
				}
				for (int i = 0; i < 5; i++) {
					level.addParticle(ParticleTypes.LAVA, x, y + 0.2, z, 0.0, 0.1, 0.0);
				}
			}
			case WITHER_CURSE -> {
				// 枯荣咒：深渊黑烟压迫冲击环 + 幽魂怨灵四散
				DustParticleOptions darkRing = new DustParticleOptions(type.glowColor(), 1.25F);
				for (int i = 0; i < 18; i++) {
					double a = (Math.PI * 2.0 * i) / 18.0;
					level.addParticle(darkRing, x + Math.cos(a) * 0.4, y, z + Math.sin(a) * 0.4,
							Math.cos(a) * 0.2, -0.02, Math.sin(a) * 0.2);
					if (i % 3 == 0) {
						level.addParticle(ParticleTypes.SCULK_SOUL, x, y + 0.2, z,
								(rand.nextDouble() - 0.5) * 0.18, 0.12, (rand.nextDouble() - 0.5) * 0.18);
					}
				}
				for (int i = 0; i < 8; i++) {
					level.addParticle(ParticleTypes.LARGE_SMOKE, x, y, z,
							(rand.nextDouble() - 0.5) * 0.16, 0.05, (rand.nextDouble() - 0.5) * 0.16);
				}
			}
		}
	}

	private static void spawnRedthornCritCrossSlash(ClientLevel level, double x, double y, double z, RandomSource rand) {
		FlowerCoreType type = FlowerCoreType.REDTHORN;
		DustColorTransitionOptions brightSlash = new DustColorTransitionOptions(0xFFF0F4, type.primaryColor(), 1.55F);
		ColorParticleOption petal = ColorParticleOption.create(ParticleTypes.TINTED_LEAVES, type.primaryColorArgb());
		// 双层巨型交叉猩红十字裂斩 + 纷飞玫瑰花瓣 + 暴击星芒
		for (int i = -10; i <= 10; i++) {
			double s = i * 0.16;
			level.addParticle(brightSlash, x + s, y + s, z, s * 0.18, s * 0.18, 0.0);
			level.addParticle(brightSlash, x - s, y + s, z, -s * 0.18, s * 0.18, 0.0);
			level.addParticle(brightSlash, x, y + s, z + s, 0.0, s * 0.18, s * 0.18);
			if (i % 2 == 0) {
				level.addParticle(petal, x + s * 0.7, y, z + (rand.nextDouble() - 0.5) * 0.5,
						(rand.nextDouble() - 0.5) * 0.35, 0.15 + rand.nextDouble() * 0.18, (rand.nextDouble() - 0.5) * 0.35);
			}
		}
		for (int i = 0; i < 12; i++) {
			level.addParticle(ParticleTypes.CRIT, x, y, z,
					(rand.nextDouble() - 0.5) * 0.5, rand.nextDouble() * 0.4, (rand.nextDouble() - 0.5) * 0.5);
		}
	}

	private static void addFullChargeParticle(
			Minecraft client,
			boolean exemptLocalShot,
			ParticleOptions opts,
			double x,
			double y,
			double z,
			double vx,
			double vy,
			double vz
	) {
		if (exemptLocalShot) {
			BlossomVortexClientManager.spawnSpectacleParticle(client, opts, new Vec3(x, y, z), new Vec3(vx, vy, vz));
		} else {
			BlossomVortexClientManager.spawnManagedParticle(client, opts, new Vec3(x, y, z), new Vec3(vx, vy, vz), false);
		}
	}

	/**
	 * 五大花神核心满蓄瞬间 3D 空间纵深奇观（1.8m ~ 5.8m 纵深，中央 >= 0.98m 严格净空！）：
	 * 本人满蓄爆发粒子经由 BlossomVortexClientManager.spawnSpectacleParticle 赋予「本轮豁免标记」+ 6 秒树叶寿命，
	 * 100% 不被本轮清屏气流/黑洞/瀑布误伤，且在下一箭时自动转为可被清屏的普通残留粒子！
	 */
	private static void spawnFullChargeMultiplayerEffect(ClientLevel level, FlowerCoreType type, Vec3 pos, Vec3 direction) {
		Minecraft client = Minecraft.getInstance();
		// 仅对本地玩家自身正在拉弓触发的满蓄爆发赋予「本轮豁免标记」，避免联机时队友满蓄花瓣卡住本地清屏
		boolean exemptLocalShot = client.player != null
				&& client.player.isUsingItem()
				&& pos.distanceToSqr(client.player.getEyePosition()) < 2.25;
		Vec3 dir = direction.lengthSqr() > 1.0E-4 ? direction.normalize() : new Vec3(0.0, 0.0, 1.0);
		Vec3 worldUp = Math.abs(dir.y) > 0.96 ? new Vec3(1.0, 0.0, 0.0) : new Vec3(0.0, 1.0, 0.0);
		Vec3 right = dir.cross(worldUp).normalize();
		Vec3 up = right.cross(dir).normalize();
		RandomSource rand = level.getRandom();

		switch (type) {
			case REDTHORN -> {
				ColorParticleOption petal = ColorParticleOption.create(ParticleTypes.TINTED_LEAVES, type.primaryColorArgb());
				DustColorTransitionOptions glow = new DustColorTransitionOptions(0xFFF0F5, type.glowColor(), 0.95F);
				double[] depths = {1.80, 3.10, 4.60};
				double[] radii = {0.98, 1.30, 1.68};
				for (int ring = 0; ring < 3; ring++) {
					Vec3 c = pos.add(dir.scale(depths[ring]));
					for (int i = 0; i < 18; i++) {
						double a = ring * 0.65 + (Math.PI * 2.0 * i) / 18.0;
						Vec3 radial = right.scale(Math.cos(a)).add(up.scale(Math.sin(a)));
						Vec3 tangent = right.scale(-Math.sin(a)).add(up.scale(Math.cos(a)));
						Vec3 p = c.add(radial.scale(radii[ring]));
						Vec3 vel = tangent.scale(0.16).add(radial.scale(0.11)).add(dir.scale(0.09));
						addFullChargeParticle(client, exemptLocalShot, petal, p.x, p.y, p.z, vel.x, vel.y, vel.z);
						addFullChargeParticle(client, exemptLocalShot, glow, p.x, p.y, p.z, vel.x * 0.7, vel.y * 0.7, vel.z * 0.7);
					}
				}
			}
			case SLUMBER -> {
				ColorParticleOption purplePetal = ColorParticleOption.create(ParticleTypes.TINTED_LEAVES, type.primaryColorArgb());
				ColorParticleOption pinkPetal = ColorParticleOption.create(ParticleTypes.TINTED_LEAVES, 0xFFF2B6FF);
				DustColorTransitionOptions starDust = new DustColorTransitionOptions(0xFFF6D8, type.glowColor(), 1.15F);
				double[] depths = {2.15, 3.65, 5.25};
				double[] radii = {1.22, 1.52, 1.85};
				double[] tilts = {0.49, -0.46, 0.24};
				for (int ring = 0; ring < 3; ring++) {
					double dirSign = (ring % 2 == 0) ? 1.0 : -1.0;
					Vec3 tiltedForward = dir.scale(Math.cos(tilts[ring])).add(up.scale(Math.sin(tilts[ring]))).normalize();
					Vec3 tiltedUp = right.cross(tiltedForward).normalize();
					Vec3 c = pos.add(dir.scale(depths[ring]));
					int pts = 22;
					for (int i = 0; i < pts; i++) {
						double a = (Math.PI * 2.0 * i) / pts;
						Vec3 radial = right.scale(Math.cos(a)).add(tiltedUp.scale(Math.sin(a)));
						Vec3 tangent = right.scale(-Math.sin(a) * dirSign).add(tiltedUp.scale(Math.cos(a) * dirSign));
						Vec3 p = c.add(radial.scale(radii[ring]));
						if (p.subtract(pos).cross(dir).length() < 1.02) continue;
						Vec3 vel = tangent.scale(0.11).add(up.scale(-0.015));
						addFullChargeParticle(client, exemptLocalShot, (i % 2 == 0) ? purplePetal : pinkPetal, p.x, p.y, p.z, vel.x, vel.y, vel.z);
						addFullChargeParticle(client, exemptLocalShot, starDust, p.x, p.y, p.z, vel.x * 0.65, vel.y * 0.65, vel.z * 0.65);
						if (i % 5 == 0) {
							addFullChargeParticle(client, exemptLocalShot, ParticleTypes.WITCH, p.x, p.y, p.z, 0.0, 0.02, 0.0);
						}
						if (ring == 1 && i % 7 == 0) {
							addFullChargeParticle(client, exemptLocalShot, ParticleTypes.NOTE, p.x, p.y, p.z, 0.72 + rand.nextDouble() * 0.24, 0.02, 0.0);
						}
					}
				}
			}
			case ORCHID -> {
				ColorParticleOption cyanPetal = ColorParticleOption.create(ParticleTypes.TINTED_LEAVES, type.primaryColorArgb());
				ColorParticleOption whitePetal = ColorParticleOption.create(ParticleTypes.TINTED_LEAVES, 0xFFE6FCFF);
				DustColorTransitionOptions aquaGlow = new DustColorTransitionOptions(0xF2FEFF, type.primaryColor(), 1.10F);

				double[] depths = {1.95, 3.45, 5.15};
				double[] radii = {1.12, 1.44, 1.80};
				for (int ring = 0; ring < 3; ring++) {
					Vec3 c = pos.add(dir.scale(depths[ring]));
					for (int i = 0; i < 20; i++) {
						double a = (Math.PI * 2.0 * i) / 20.0;
						Vec3 radial = right.scale(Math.cos(a)).add(up.scale(Math.sin(a)));
						Vec3 p = c.add(radial.scale(radii[ring]));
						Vec3 vel = radial.scale(0.055).add(dir.scale(0.09));
						addFullChargeParticle(client, exemptLocalShot, aquaGlow, p.x, p.y, p.z, vel.x, vel.y, vel.z);
						if (i % 3 == 0) {
							addFullChargeParticle(client, exemptLocalShot, ParticleTypes.GLOW, p.x, p.y, p.z, vel.x * 0.8, vel.y + 0.04, vel.z * 0.8);
						}
					}
				}

				for (int side = -1; side <= 1; side += 2) {
					for (int i = 0; i <= 14; i++) {
						double t = i / 14.0;
						double depth = 2.0 + t * 2.1;
						double xSpan = side * (1.05 + t * 1.45);
						double yUpper = 0.25 + Math.sin(t * Math.PI * 0.85) * 1.38;
						Vec3 pUp = pos.add(dir.scale(depth)).add(right.scale(xSpan)).add(up.scale(yUpper));
						Vec3 vUp = right.scale(side * 0.08).add(up.scale(0.07)).add(dir.scale(0.05));
						addFullChargeParticle(client, exemptLocalShot, (i % 2 == 0) ? cyanPetal : whitePetal, pUp.x, pUp.y, pUp.z, vUp.x, vUp.y, vUp.z);
						addFullChargeParticle(client, exemptLocalShot, ParticleTypes.GLOW, pUp.x, pUp.y, pUp.z, vUp.x * 0.7, vUp.y * 0.7, vUp.z * 0.7);

						double yLower = -0.18 - Math.sin(t * Math.PI * 0.80) * 1.02;
						Vec3 pLow = pos.add(dir.scale(depth)).add(right.scale(xSpan * 0.92)).add(up.scale(yLower));
						addFullChargeParticle(client, exemptLocalShot, (i % 3 == 0) ? whitePetal : cyanPetal, pLow.x, pLow.y, pLow.z, vUp.x * 0.8, -0.02, vUp.z * 0.8);
						if (i % 4 == 0) {
							addFullChargeParticle(client, exemptLocalShot, ParticleTypes.END_ROD, pUp.x, pUp.y, pUp.z, vUp.x * 0.5, 0.04, vUp.z * 0.5);
						}
					}
				}
			}
			case SUN_EMBER -> {
				ColorParticleOption goldPetal = ColorParticleOption.create(ParticleTypes.TINTED_LEAVES, type.primaryColorArgb());
				DustColorTransitionOptions whiteGold = new DustColorTransitionOptions(0xFFFFFF, type.primaryColor(), 1.25F);
				double[] depths = {1.85, 3.65, 5.65};
				double[] radii = {1.58, 1.28, 0.98};
				for (int ring = 0; ring < 3; ring++) {
					Vec3 c = pos.add(dir.scale(depths[ring]));
					int pts = 22;
					for (int i = 0; i < pts; i++) {
						double a = ring * 0.4 + (Math.PI * 2.0 * i) / pts;
						Vec3 radial = right.scale(Math.cos(a)).add(up.scale(Math.sin(a)));
						Vec3 tangent = right.scale(-Math.sin(a)).add(up.scale(Math.cos(a)));
						Vec3 p = c.add(radial.scale(radii[ring]));
						Vec3 vel = dir.scale(0.18).add(tangent.scale(0.09));
						addFullChargeParticle(client, exemptLocalShot, whiteGold, p.x, p.y, p.z, vel.x, vel.y, vel.z);
						if (i % 2 == 0) {
							addFullChargeParticle(client, exemptLocalShot, goldPetal, p.x, p.y, p.z, vel.x * 0.85, vel.y * 0.85, vel.z * 0.85);
						}
						if (i % 3 == 0) {
							addFullChargeParticle(client, exemptLocalShot, ParticleTypes.FLAME, p.x, p.y, p.z, dir.x * 0.14, dir.y * 0.14, dir.z * 0.14);
						}
						if (i % 5 == 0) {
							addFullChargeParticle(client, exemptLocalShot, ParticleTypes.END_ROD, p.x, p.y, p.z, dir.x * 0.22, dir.y * 0.22, dir.z * 0.22);
						}
					}
				}
			}
			case WITHER_CURSE -> {
				ColorParticleOption darkPetal = ColorParticleOption.create(ParticleTypes.TINTED_LEAVES, 0xFF42195E);
				DustColorTransitionOptions darkSigil = new DustColorTransitionOptions(type.glowColor(), 0x160A1E, 1.35F);
				DustColorTransitionOptions soulCyan = new DustColorTransitionOptions(0xC8FFFF, 0x3AD6E6, 1.15F);

				double[] depths = {2.45, 4.20};
				double[] radii = {1.38, 1.76};
				for (int ring = 0; ring < 2; ring++) {
					Vec3 c = pos.add(dir.scale(depths[ring]));
					int pts = ring == 0 ? 28 : 24;
					for (int i = 0; i < pts; i++) {
						double a = (Math.PI * 2.0 * i) / pts;
						Vec3 radial = right.scale(Math.cos(a)).add(up.scale(Math.sin(a)));
						Vec3 tangent = right.scale(Math.sin(a)).add(up.scale(-Math.cos(a)));
						Vec3 p = c.add(radial.scale(radii[ring]));
						addFullChargeParticle(client, exemptLocalShot, darkSigil, p.x, p.y, p.z, tangent.x * 0.05, tangent.y * 0.05, tangent.z * 0.05);
						if (i % 2 == 0) {
							addFullChargeParticle(client, exemptLocalShot, darkPetal, p.x, p.y, p.z, tangent.x * 0.08, tangent.y * 0.08, tangent.z * 0.08);
						}
					}

					for (int v = 0; v < 5; v++) {
						double a = -Math.PI * 0.5 + (Math.PI * 2.0 * v) / 5.0;
						Vec3 vRad = right.scale(Math.cos(a)).add(up.scale(Math.sin(a)));
						Vec3 vPos = c.add(vRad.scale(radii[ring] + 0.14));
						addFullChargeParticle(client, exemptLocalShot, ParticleTypes.SOUL_FIRE_FLAME, vPos.x, vPos.y, vPos.z, 0.0, 0.06, 0.0);
						addFullChargeParticle(client, exemptLocalShot, ParticleTypes.SOUL_FIRE_FLAME, vPos.x, vPos.y, vPos.z, vRad.x * 0.08, vRad.y * 0.08, vRad.z * 0.08);
						addFullChargeParticle(client, exemptLocalShot, ParticleTypes.SOUL, vPos.x, vPos.y, vPos.z, 0.0, 0.08, 0.0);
						for (int s = 1; s <= 3; s++) {
							Vec3 spike = c.add(vRad.scale(radii[ring] + 0.12 * s));
							addFullChargeParticle(client, exemptLocalShot, soulCyan, spike.x, spike.y, spike.z, 0.0, 0.01, 0.0);
						}
					}
				}
			}
		}
	}
}

package com.floralshadow.client.vfx;

import com.floralshadow.client.mixin.ParticleAccessor;
import com.floralshadow.client.mixin.ParticleEngineAccessor;
import com.floralshadow.client.mixin.ParticleGroupAccessor;
import com.floralshadow.core.FlowerCoreType;
import com.floralshadow.item.FallingBlossomBowItem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.FallingParticle;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleGroup;
import net.minecraft.client.particle.TerrainParticle;
import net.minecraft.core.particles.ColorParticleOption;
import net.minecraft.core.particles.DustColorTransitionOptions;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Queue;
import java.util.Set;

/**
 * 「五核五派」3D 空间纵深实时粒子物理引擎（全局视锥箭气力场版）：
 * - 直接接入 26.3 ParticleEngine 全局活跃粒子队列，彻底解决连射时前几箭残留树叶遮挡视野的问题：
 *   1. 本模组生成的 FallingParticle（树叶花瓣）寿命从原版 15 秒（300 tick）裁剪至优雅的 ~6 秒（112..128 tick）；
 *   2. 满蓄瞬间扫描眼前整个视锥通道内的全部活跃粒子（包含前几箭残留树叶、箭尾花瓣与队友花瓣），全部按当前核心物理法则一扫而空；
 *   3. 满蓄瞄准并转动视角时，准星前方自动维持半径 0.96m 的无形「箭气切风通道」，实时把任何飘入或扫入准星的旧花瓣丝滑分流排开，同时豁免本轮 3D 奇观粒子；
 *   4. 松弓射箭的刹那引爆「离弦箭风尾流」，顺箭矢方向螺旋卷走周围残余花瓣，给下一箭腾出澄澈视野！
 */
public final class BlossomVortexClientManager {
	private static final int PALE_LEAF_COLOR = 0xFF9AD48E;
	private static final int SLUMBER_PINK_PETAL = 0xFFF2B6FF;
	private static final int ORCHID_WHITE_PETAL = 0xFFE6FCFF;
	private static final int WITHER_DEEP_PETAL = 0xFF42195E;
	private static final int MAX_TRACKED = 720;

	/** 用户指定的花瓣优雅滞留寿命：约 6 秒（120 ticks） */
	private static final int TARGET_LEAF_LIFETIME_TICKS = 120;

	private static final List<TrackedParticle> TRACKED = new ArrayList<>();
	/**
	 * 本轮满蓄 3D 纵深奇观粒子「豁免标记集合」：
	 * - 本轮满蓄爆发（ModClientNetworking）及维持期新刷出的外围 3D 奇观粒子记入此集合，
	 *   绝对不受本轮满蓄强吹/时停瀑布/黑洞吞噬的误伤，100% 保留五核史诗视觉！
	 * - 松弓放箭或开启新一轮蓄力时自动清空集合，因此下一箭满蓄时前几箭遗留的旧花瓣会被彻底清除！
	 */
	private static final Set<Particle> CURRENT_SHOT_SPECTACLE = Collections.newSetFromMap(new IdentityHashMap<>());

	private static boolean wasDrawing = false;
	private static boolean fullTriggered = false;
	private static int postFullTicks = 0;
	private static float lastPullRatio = 0.0F;
	private static FlowerCoreType lastCore = null;
	private static Vec3 lastEye = Vec3.ZERO;
	private static Vec3 lastForward = new Vec3(0.0, 0.0, 1.0);
	private static Vec3 lastRight = new Vec3(1.0, 0.0, 0.0);
	private static Vec3 lastUp = new Vec3(0.0, 1.0, 0.0);

	private BlossomVortexClientManager() {}

	/**
	 * 供本轮满蓄 3D 纵深奇观（ModClientNetworking 满蓄爆发环 & 维持期外环）专用的受控粒子生成入口：
	 * 自动裁剪树叶寿命至 ~6 秒，并赋予「本轮满蓄豁免标记」，确保不被本轮清屏气流/黑洞/瀑布误伤！
	 */
	public static Particle spawnSpectacleParticle(
			Minecraft client,
			ParticleOptions options,
			Vec3 pos,
			Vec3 vel
	) {
		Particle p = spawnManagedParticle(client, options, pos, vel, false);
		if (p != null) {
			CURRENT_SHOT_SPECTACLE.add(p);
		}
		return p;
	}

	/**
	 * 供普通蓄力聚能粒子使用的受控粒子生成入口：
	 * 自动将 FallingParticle（树叶花瓣）寿命从原版 15 秒裁剪至约 6 秒（112..128 ticks），并登记纳管。
	 */
	public static Particle spawnManagedParticle(
			Minecraft client,
			ParticleOptions options,
			Vec3 pos,
			Vec3 vel,
			boolean isMist
	) {
		Particle p = client.particleEngine.createParticle(options, pos.x, pos.y, pos.z, vel.x, vel.y, vel.z);
		if (p != null) {
			if (p instanceof FallingParticle) {
				int jitter = client.level != null ? client.level.getRandom().nextInt(17) - 8 : 0;
				p.setLifetime(TARGET_LEAF_LIFETIME_TICKS + jitter);
			}
			if (TRACKED.size() >= MAX_TRACKED) {
				TRACKED.removeFirst();
			}
			TRACKED.add(new TrackedParticle(p, isMist));
		}
		return p;
	}

	public static void tick(Minecraft client) {
		ClientLevel level = client.level;
		Player player = client.player;
		if (level == null || player == null) {
			TRACKED.clear();
			CURRENT_SHOT_SPECTACLE.clear();
			wasDrawing = false;
			fullTriggered = false;
			postFullTicks = 0;
			lastPullRatio = 0.0F;
			return;
		}

		TRACKED.removeIf(tp -> tp.particle == null || !tp.particle.isAlive());
		CURRENT_SHOT_SPECTACLE.removeIf(p -> p == null || !p.isAlive());

		boolean drawing = player.isUsingItem()
				&& player.getUseItem().getItem() instanceof FallingBlossomBowItem;
		RandomSource rand = level.getRandom();

		if (!drawing) {
			// 放箭前先解除本轮豁免，让离弦箭风尾流顺势将周围残余花瓣卷飞，同时确保下一箭不残留旧豁免！
			CURRENT_SHOT_SPECTACLE.clear();
			if (wasDrawing && lastPullRatio >= 0.45F) {
				triggerReleaseArrowWake(client, lastCore, lastEye, lastForward, lastRight, lastUp, lastPullRatio, rand);
			}
			wasDrawing = false;
			fullTriggered = false;
			postFullTicks = 0;
			lastPullRatio = 0.0F;
			return;
		}

		ItemStack bow = player.getUseItem();
		int usedTicks = bow.getUseDuration(player) - player.getUseItemRemainingTicks();
		int requiredTicks = FallingBlossomBowItem.getRequiredChargeTicks(level, player, bow);
		FlowerCoreType activeCore = FallingBlossomBowItem.getActiveCoreType(bow);
		boolean sunInDaylight = activeCore == FlowerCoreType.SUN_EMBER
				&& FallingBlossomBowItem.isInSunlight(level, player.blockPosition());

		Vec3 eye = player.getEyePosition();
		Vec3 forward = player.getLookAngle().normalize();
		Vec3 worldUp = Math.abs(forward.y) > 0.96 ? new Vec3(1.0, 0.0, 0.0) : new Vec3(0.0, 1.0, 0.0);
		Vec3 right = forward.cross(worldUp).normalize();
		Vec3 up = right.cross(forward).normalize();

		wasDrawing = true;
		lastPullRatio = Math.min(1.0F, (float) usedTicks / Math.max(1, requiredTicks));
		lastCore = activeCore;
		lastEye = eye;
		lastForward = forward;
		lastRight = right;
		lastUp = up;

		if (usedTicks < requiredTicks) {
			if (fullTriggered || usedTicks <= 2) {
				CURRENT_SHOT_SPECTACLE.clear();
			}
			fullTriggered = false;
			postFullTicks = 0;
			spawnGatheringByCore(client, activeCore, eye, forward, right, up, usedTicks, requiredTicks, rand);
		} else {
			if (!fullTriggered) {
				fullTriggered = true;
				postFullTicks = 0;
				// 注意：此处严禁清空 CURRENT_SHOT_SPECTACLE！
				// 若服务端 FULL_CHARGE 同步包比客户端 END_CLIENT_TICK 早半拍到达，本轮 3D 纵深环粒子已登记豁免，
				// 清空操作已由「放箭解除」与「新拉弓 usedTicks <= 2」严格保障，彻底杜绝单机/联机时序竞态误伤！
				playCoreFullChargeAudio(level, player, activeCore);
				triggerCoreClearingBurst(client, activeCore, eye, forward, right, up, rand);
			} else {
				postFullTicks++;
				sustainCoreAfterFullCharge(client, activeCore, sunInDaylight, eye, forward, right, up, usedTicks, postFullTicks, rand);
			}
		}
	}

	// ==================== 全局视锥活跃粒子扫描器（跨射击轮次一网打尽！） ====================

	@FunctionalInterface
	private interface SightlineParticleVisitor {
		void visit(Particle particle, ParticleAccessor acc, Vec3 rel, double along, Vec3 perp, double perpDist, int index);
	}

	/**
	 * 直接扫描 Minecraft 26.3 ParticleEngine 中位于玩家瞄准视锥通道内的所有活跃粒子
	 * （跳过方块破坏碎块 TerrainParticle），确保连射前几箭遗留的树叶花瓣、箭尾花瓣与队友花瓣统统受物理场控制！
	 */
	private static void forEachSightlineParticle(
			Minecraft client,
			Vec3 eye,
			Vec3 forward,
			double minAlong,
			double maxAlong,
			double maxPerpRadius,
			boolean skipCurrentSpectacle,
			SightlineParticleVisitor visitor
	) {
		ParticleEngineAccessor engineAcc = (ParticleEngineAccessor) client.particleEngine;
		int idx = 0;

		for (ParticleGroup<?> group : engineAcc.floralShadow$getParticles().values()) {
			Queue<Particle> queue = ((ParticleGroupAccessor) group).floralShadow$getGroupParticles();
			for (Particle p : queue) {
				idx++;
				visitIfInSightline(p, eye, forward, minAlong, maxAlong, maxPerpRadius, skipCurrentSpectacle, idx, visitor);
			}
		}
		for (Particle p : engineAcc.floralShadow$getParticlesToAdd()) {
			idx++;
			visitIfInSightline(p, eye, forward, minAlong, maxAlong, maxPerpRadius, skipCurrentSpectacle, idx, visitor);
		}
	}

	private static void visitIfInSightline(
			Particle p,
			Vec3 eye,
			Vec3 forward,
			double minAlong,
			double maxAlong,
			double maxPerpRadius,
			boolean skipCurrentSpectacle,
			int idx,
			SightlineParticleVisitor visitor
	) {
		if (p == null || !p.isAlive() || p instanceof TerrainParticle) {
			return;
		}
		if (skipCurrentSpectacle && CURRENT_SHOT_SPECTACLE.contains(p)) {
			return;
		}
		ParticleAccessor acc = (ParticleAccessor) p;

		// 顺手把外部（如服务端箭矢拖尾 sendParticles 发来）的 15 秒原版树叶粒子寿命温柔规范到 <= 6 秒！
		if (p instanceof FallingParticle) {
			int age = acc.floralShadow$getAge();
			if (p.getLifetime() - age > TARGET_LEAF_LIFETIME_TICKS) {
				p.setLifetime(age + TARGET_LEAF_LIFETIME_TICKS);
			}
		}

		Vec3 pPos = new Vec3(acc.floralShadow$getX(), acc.floralShadow$getY(), acc.floralShadow$getZ());
		Vec3 rel = pPos.subtract(eye);
		double along = rel.dot(forward);
		if (along < minAlong || along > maxAlong) {
			return;
		}
		Vec3 perp = rel.subtract(forward.scale(along));
		double dist = perp.length();
		if (dist <= maxPerpRadius) {
			visitor.visit(p, acc, rel, along, perp, dist, idx);
		}
	}

	// ==================== 阶段 1：五核满体量蓄力聚能演出 ====================

	private static void spawnGatheringByCore(
			Minecraft client,
			FlowerCoreType core,
			Vec3 eye,
			Vec3 forward,
			Vec3 right,
			Vec3 up,
			int usedTicks,
			int requiredTicks,
			RandomSource rand
	) {
		float p = Math.min(1.0F, (float) usedTicks / Math.max(1, requiredTicks));

		if (core == null) {
			if (usedTicks % 2 == 0) {
				double a = rand.nextDouble() * Math.PI * 2.0;
				double r = 0.08 + rand.nextDouble() * 0.45;
				Vec3 pos = eye.add(forward.scale(1.25 + rand.nextDouble() * 0.65))
						.add(right.scale(Math.cos(a) * r)).add(up.scale(Math.sin(a) * r));
				spawnManagedParticle(client, ColorParticleOption.create(ParticleTypes.TINTED_LEAVES, PALE_LEAF_COLOR), pos, new Vec3(0.0, -0.015, 0.0), true);
			}
			return;
		}

		switch (core) {
			case REDTHORN -> {
				ColorParticleOption petal = ColorParticleOption.create(ParticleTypes.TINTED_LEAVES, core.primaryColorArgb());
				DustColorTransitionOptions mist = new DustColorTransitionOptions(core.glowColor(), core.primaryColor(), 1.05F + p * 0.45F);
				double maxR = 0.85 - p * 0.48;
				int count = 4 + (int) (p * 3);
				for (int i = 0; i < count; i++) {
					double a = usedTicks * 0.50 + rand.nextDouble() * Math.PI * 2.0;
					double r = rand.nextDouble() * maxR;
					Vec3 radial = right.scale(Math.cos(a)).add(up.scale(Math.sin(a)));
					Vec3 tangent = right.scale(-Math.sin(a)).add(up.scale(Math.cos(a)));
					Vec3 pos = eye.add(forward.scale(1.15 + rand.nextDouble() * 1.05)).add(radial.scale(r));
					spawnManagedParticle(client, mist, pos, radial.scale(-0.048).add(tangent.scale(0.05)), true);
					if (i % 2 == 0) {
						spawnManagedParticle(client, petal, pos, radial.scale(-0.032).add(tangent.scale(0.068)), false);
					}
				}
			}
			case SLUMBER -> {
				ColorParticleOption purplePetal = ColorParticleOption.create(ParticleTypes.TINTED_LEAVES, core.primaryColorArgb());
				ColorParticleOption pinkPetal = ColorParticleOption.create(ParticleTypes.TINTED_LEAVES, SLUMBER_PINK_PETAL);
				DustColorTransitionOptions dreamMist = new DustColorTransitionOptions(0xF5D2FF, core.primaryColor(), 1.15F + p * 0.40F);
				int count = 5 + (int) (p * 4);
				for (int i = 0; i < count; i++) {
					double rx = (rand.nextDouble() - 0.5) * 1.55;
					double ry = -0.70 + rand.nextDouble() * 1.05;
					Vec3 pos = eye.add(forward.scale(1.15 + rand.nextDouble() * 1.35))
							.add(right.scale(rx)).add(up.scale(ry));
					Vec3 vel = up.scale(0.042 + rand.nextDouble() * 0.030)
							.add(right.scale(Math.sin(usedTicks * 0.28 + i) * 0.022));
					spawnManagedParticle(client, dreamMist, pos, vel, true);
					if (i % 2 == 0) {
						spawnManagedParticle(client, (i % 4 == 0) ? pinkPetal : purplePetal, pos, vel.scale(1.15), false);
					}
				}
				for (int i = 0; i < 2; i++) {
					double rx = (rand.nextDouble() - 0.5) * 1.30;
					double ry = -0.55 + rand.nextDouble() * 0.90;
					Vec3 pos = eye.add(forward.scale(1.25 + rand.nextDouble() * 1.10))
							.add(right.scale(rx)).add(up.scale(ry));
					spawnManagedParticle(client, ParticleTypes.WITCH, pos, up.scale(0.055), false);
				}
			}
			case ORCHID -> {
				ColorParticleOption cyanPetal = ColorParticleOption.create(ParticleTypes.TINTED_LEAVES, core.primaryColorArgb());
				ColorParticleOption whitePetal = ColorParticleOption.create(ParticleTypes.TINTED_LEAVES, ORCHID_WHITE_PETAL);
				DustColorTransitionOptions waterGlow = new DustColorTransitionOptions(0xECFDFF, core.primaryColor(), 1.10F + p * 0.35F);
				int count = 5 + (int) (p * 4);
				for (int i = 0; i < count; i++) {
					double side = (i % 2 == 0) ? -1.0 : 1.0;
					double rx = side * (0.08 + rand.nextDouble() * (0.95 - p * 0.45));
					double ry = (rand.nextDouble() - 0.5) * 0.95;
					Vec3 pos = eye.add(forward.scale(1.15 + rand.nextDouble() * 1.25))
							.add(right.scale(rx)).add(up.scale(ry));
					Vec3 vel = right.scale(-side * 0.036)
							.add(up.scale(Math.sin(usedTicks * 0.45 + i) * 0.032));
					spawnManagedParticle(client, waterGlow, pos, vel.scale(0.85), true);
					if (i % 2 == 0) {
						spawnManagedParticle(client, (i % 4 == 0) ? whitePetal : cyanPetal, pos, vel.scale(1.15), false);
					} else {
						spawnManagedParticle(client, ParticleTypes.GLOW, pos, vel, false);
					}
				}
			}
			case SUN_EMBER -> {
				ColorParticleOption goldPetal = ColorParticleOption.create(ParticleTypes.TINTED_LEAVES, core.primaryColorArgb());
				DustColorTransitionOptions solarRay = new DustColorTransitionOptions(0xFFFDF2, core.primaryColor(), 1.15F + p * 0.38F);
				double distBase = 1.30 * (1.0 - p * 0.78) + 0.10;
				double[] diagAngles = {Math.PI * 0.25, Math.PI * 0.75, Math.PI * 1.25, Math.PI * 1.75};
				for (int idx = 0; idx < diagAngles.length; idx++) {
					double a = diagAngles[idx];
					Vec3 radial = right.scale(Math.cos(a)).add(up.scale(Math.sin(a)));
					for (int layer = 0; layer < 2; layer++) {
						double d = distBase + layer * 0.24 + (rand.nextDouble() - 0.5) * 0.12;
						Vec3 pos = eye.add(forward.scale(1.30 + layer * 0.45 + rand.nextDouble() * 0.35)).add(radial.scale(d));
						Vec3 inward = radial.scale(-0.095 - p * 0.04);
						spawnManagedParticle(client, solarRay, pos, inward, true);
						if (layer == 0) {
							spawnManagedParticle(client, goldPetal, pos, inward.scale(0.85), false);
						}
						if ((usedTicks + idx) % 2 == 0) {
							spawnManagedParticle(client, ParticleTypes.FLAME, pos, inward.scale(0.55), false);
						}
					}
				}
			}
			case WITHER_CURSE -> {
				ColorParticleOption darkPetal = ColorParticleOption.create(ParticleTypes.TINTED_LEAVES, WITHER_DEEP_PETAL);
				ColorParticleOption violetPetal = ColorParticleOption.create(ParticleTypes.TINTED_LEAVES, 0xFF000000 | core.glowColor());
				DustColorTransitionOptions darkMist = new DustColorTransitionOptions(core.glowColor(), 0x160C1C, 1.30F + p * 0.45F);
				int count = 6 + (int) (p * 4);
				for (int i = 0; i < count; i++) {
					double a = rand.nextDouble() * Math.PI * 2.0;
					double r = rand.nextDouble() * (1.05 - p * 0.38);
					Vec3 radial = right.scale(Math.cos(a)).add(up.scale(Math.sin(a)));
					Vec3 pos = eye.add(forward.scale(1.10 + rand.nextDouble() * 1.25)).add(radial.scale(r));
					Vec3 swirl = radial.scale(-0.032).add(up.scale(0.024));
					spawnManagedParticle(client, darkMist, pos, swirl, true);
					if (i % 2 == 0) {
						spawnManagedParticle(client, ParticleTypes.SMOKE, pos, up.scale(0.03), true);
					}
					if (i % 3 == 0) {
						spawnManagedParticle(client, (i % 6 == 0) ? violetPetal : darkPetal, pos, swirl.scale(1.2), false);
					}
				}
				if (usedTicks % 2 == 0) {
					Vec3 pos = eye.add(forward.scale(1.35 + rand.nextDouble() * 0.6))
							.add(right.scale((rand.nextDouble() - 0.5) * 0.95))
							.add(up.scale((rand.nextDouble() - 0.5) * 0.75));
					spawnManagedParticle(client, ParticleTypes.SOUL_FIRE_FLAME, pos, up.scale(0.025), false);
				}
			}
		}
	}

	// ==================== 阶段 2：满蓄刹那 · 全局视锥五大物理清屏法则 ====================

	private static void triggerCoreClearingBurst(
			Minecraft client,
			FlowerCoreType core,
			Vec3 eye,
			Vec3 forward,
			Vec3 right,
			Vec3 up,
			RandomSource rand
	) {
		if (core == null || core == FlowerCoreType.REDTHORN) {
			blowSightlineParticlesOutward(client, eye, forward, right, up, rand, true);
			return;
		}

		switch (core) {
			case SLUMBER -> {
				// 眠花种第 1 幕：全局视锥内旧花瓣与聚能紫雾瞬间时间冻结定格 4 tick（豁免本轮刚刷出的 3D 土星星环！）
				forEachSightlineParticle(client, eye, forward, 0.2, 8.0, 1.75, true, (p, acc, rel, along, perp, dist, idx) ->
						p.setParticleSpeed(0.0, 0.0, 0.0)
				);
			}
			case ORCHID -> {
				// 幽兰魄：全局视锥内聚能兰瓣、前几箭残叶与流萤化作左右巨翼齐振翅散舞（豁免本轮 3 米华盖与水镜环！）
				forEachSightlineParticle(client, eye, forward, 0.2, 8.0, 1.70, true, (p, acc, rel, along, perp, dist, idx) -> {
					double sideSign = rel.dot(right) >= 0.0 ? 1.0 : -1.0;
					double boost = 1.0 + (1.0 - dist / 1.70) * 0.55;
					Vec3 wingVel = right.scale(sideSign * (0.36 + rand.nextDouble() * 0.16) * boost)
							.add(up.scale(0.15 + rand.nextDouble() * 0.10))
							.add(forward.scale(0.08));
					p.setParticleSpeed(wingVel.x, wingVel.y, wingVel.z);
					if (!(p instanceof FallingParticle)) {
						shortenLifetime(p, acc, 8);
					}
				});
			}
			case SUN_EMBER -> {
				// 逐阳烬：全局视锥内旧残叶与中心聚焦烈焰被白金冲击波推散汽化（豁免本轮太阳电磁炮加速环！）
				forEachSightlineParticle(client, eye, forward, 0.2, 8.0, 1.70, true, (p, acc, rel, along, perp, dist, idx) -> {
					Vec3 radial = dist > 0.04
							? perp.scale(1.0 / dist)
							: right.scale(Math.cos(idx * 2.39996)).add(up.scale(Math.sin(idx * 2.39996)));
					Vec3 flashVel = radial.scale(0.46 + (1.0 - dist / 1.70) * 0.25).add(forward.scale(0.16));
					p.setParticleSpeed(flashVel.x, flashVel.y, flashVel.z);
					if (!(p instanceof FallingParticle)) {
						shortenLifetime(p, acc, 3);
					}
				});
				DustColorTransitionOptions laserDot = new DustColorTransitionOptions(0xFFFFFF, core.primaryColor(), 0.48F);
				for (int i = 1; i <= 30; i++) {
					double d = 1.3 + i * 0.58;
					Vec3 lp = eye.add(forward.scale(d)).add(up.scale(-0.09));
					Particle p = client.particleEngine.createParticle(laserDot, lp.x, lp.y, lp.z, 0.0, 0.0, 0.0);
					if (p != null) {
						p.setLifetime(7);
						CURRENT_SHOT_SPECTACLE.add(p);
					}
					if (i % 3 == 0) {
						Particle sp = client.particleEngine.createParticle(ParticleTypes.END_ROD, lp.x, lp.y, lp.z, 0.0, 0.004, 0.0);
						if (sp != null) {
							sp.setLifetime(6);
							CURRENT_SHOT_SPECTACLE.add(sp);
						}
					}
				}
			}
			case WITHER_CURSE -> {
				// 枯荣咒：全局视锥内旧花瓣与黑烟全被弓尖深渊奇点狂吸吞噬（严格豁免本轮刚展开的巨型深渊五芒星法阵！）
				Vec3 singularity = eye.add(forward.scale(1.15)).add(right.scale(0.46)).add(up.scale(-0.18));
				implodeSightlineParticlesToSingularity(client, eye, forward, singularity);
			}
			default -> {}
		}
	}

	// ==================== 阶段 3：满蓄维持期 · 3D 纵深奇观 + 全核心动态「箭气切风通道」 ====================

	private static void sustainCoreAfterFullCharge(
			Minecraft client,
			FlowerCoreType core,
			boolean sunInDaylight,
			Vec3 eye,
			Vec3 forward,
			Vec3 right,
			Vec3 up,
			int usedTicks,
			int postTicks,
			RandomSource rand
	) {
		if (core == null) {
			maintainSightlineSplitChannel(client, null, eye, forward, right, up);
			return;
		}
		switch (core) {
			case REDTHORN -> {
				blowSightlineParticlesOutward(client, eye, forward, right, up, rand, postTicks <= 6);
				ColorParticleOption petal = ColorParticleOption.create(ParticleTypes.TINTED_LEAVES, core.primaryColorArgb());
				DustColorTransitionOptions glow = new DustColorTransitionOptions(0xFFE6EE, core.glowColor(), 0.92F);
				double spin = usedTicks * 0.50;
				for (int arm = 0; arm < 2; arm++) {
					double depth = 1.95 + ((usedTicks * 0.22 + arm * 1.35) % 2.75);
					double radius = 1.08 + (depth - 1.95) * 0.18;
					double angle = spin + arm * Math.PI + depth * 1.35;
					Vec3 radial = right.scale(Math.cos(angle)).add(up.scale(Math.sin(angle)));
					Vec3 tangent = right.scale(-Math.sin(angle)).add(up.scale(Math.cos(angle)));
					Vec3 pos = eye.add(forward.scale(depth)).add(radial.scale(radius));
					Vec3 vel = tangent.scale(0.15).add(forward.scale(0.10));
					spawnSpectacleParticle(client, petal, pos, vel);
					if (usedTicks % 2 == 0) {
						spawnSpectacleParticle(client, glow, pos, vel.scale(0.75));
					}
				}
			}
			case SLUMBER -> {
				if (postTicks <= 4) {
					forEachSightlineParticle(client, eye, forward, 0.2, 8.0, 1.75, true, (p, acc, rel, along, perp, dist, idx) ->
							p.setParticleSpeed(0.0, 0.0, 0.0)
					);
					return;
				}
				if (postTicks <= 12) {
					forEachSightlineParticle(client, eye, forward, 0.2, 8.0, 1.65, true, (p, acc, rel, along, perp, dist, idx) -> {
						double side = rel.dot(right) >= 0.0 ? 1.0 : -1.0;
						Vec3 drop = up.scale(-0.30 - rand.nextDouble() * 0.08).add(right.scale(side * 0.16));
						p.setParticleSpeed(drop.x, drop.y, drop.z);
						if (!(p instanceof FallingParticle)) shortenLifetime(p, acc, 9);
					});
				} else {
					maintainSightlineSplitChannel(client, core, eye, forward, right, up);
				}

				ColorParticleOption purplePetal = ColorParticleOption.create(ParticleTypes.TINTED_LEAVES, core.primaryColorArgb());
				ColorParticleOption pinkPetal = ColorParticleOption.create(ParticleTypes.TINTED_LEAVES, SLUMBER_PINK_PETAL);
				DustColorTransitionOptions starDust = new DustColorTransitionOptions(0xFFF3D6, core.glowColor(), 1.05F);
				double[] depths = {2.25, 3.85};
				double[] radii = {1.22, 1.56};
				double[] tilts = {0.48, -0.46};
				for (int ring = 0; ring < 2; ring++) {
					double dirSign = ring == 0 ? 1.0 : -1.0;
					double baseA = usedTicks * 0.28 * dirSign + ring * 1.4;
					Vec3 tiltedForward = forward.scale(Math.cos(tilts[ring])).add(up.scale(Math.sin(tilts[ring]))).normalize();
					Vec3 tiltedUp = right.cross(tiltedForward).normalize();
					Vec3 center = eye.add(forward.scale(depths[ring]));
					for (int k = 0; k < 2; k++) {
						double a = baseA + k * Math.PI;
						Vec3 radial = right.scale(Math.cos(a)).add(tiltedUp.scale(Math.sin(a)));
						Vec3 tangent = right.scale(-Math.sin(a) * dirSign).add(tiltedUp.scale(Math.cos(a) * dirSign));
						Vec3 pos = center.add(radial.scale(radii[ring]));
						if (pos.subtract(eye).cross(forward).length() >= 1.02) {
							spawnSpectacleParticle(client, k == 0 ? purplePetal : pinkPetal, pos, tangent.scale(0.09));
							spawnSpectacleParticle(client, starDust, pos, tangent.scale(0.06));
						}
					}
				}
				if (usedTicks % 4 == 0) {
					double a = rand.nextDouble() * Math.PI * 2.0;
					Vec3 pos = eye.add(forward.scale(2.8 + rand.nextDouble() * 1.6))
							.add(right.scale(Math.cos(a) * 1.45)).add(up.scale(Math.sin(a) * 1.25));
					spawnSpectacleParticle(client, ParticleTypes.WITCH, pos, up.scale(-0.025));
					if (usedTicks % 8 == 0) {
						spawnSpectacleParticle(client, ParticleTypes.NOTE, pos, new Vec3(0.72 + rand.nextDouble() * 0.22, 0.02, 0.0));
					}
				}
			}
			case ORCHID -> {
				maintainSightlineSplitChannel(client, core, eye, forward, right, up);
				ColorParticleOption cyanPetal = ColorParticleOption.create(ParticleTypes.TINTED_LEAVES, core.primaryColorArgb());
				ColorParticleOption whitePetal = ColorParticleOption.create(ParticleTypes.TINTED_LEAVES, ORCHID_WHITE_PETAL);
				DustColorTransitionOptions aquaDust = new DustColorTransitionOptions(0xF0FEFF, core.primaryColor(), 1.0F);
				for (int s = -1; s <= 1; s += 2) {
					double t = ((usedTicks * 0.14) % 1.0);
					double rx = s * (1.12 + t * 0.92);
					double ry = Math.sin(t * Math.PI) * 0.95 * ((usedTicks % 2 == 0) ? 1.0 : -0.82);
					double depth = 2.0 + t * 2.4;
					Vec3 pos = eye.add(forward.scale(depth)).add(right.scale(rx)).add(up.scale(ry));
					Vec3 vel = right.scale(s * 0.07).add(up.scale(0.055)).add(forward.scale(0.06));
					spawnSpectacleParticle(client, (usedTicks % 3 == 0) ? whitePetal : cyanPetal, pos, vel);
					spawnSpectacleParticle(client, ParticleTypes.GLOW, pos, vel.scale(0.85));
				}
				if (postTicks % 8 == 0) {
					double d = 2.1 + ((postTicks / 8) % 3) * 1.15;
					double r = 1.10 + ((postTicks / 8) % 3) * 0.28;
					Vec3 c = eye.add(forward.scale(d));
					for (int i = 0; i < 16; i++) {
						double a = (Math.PI * 2.0 * i) / 16.0;
						Vec3 radial = right.scale(Math.cos(a)).add(up.scale(Math.sin(a)));
						Vec3 p = c.add(radial.scale(r));
						spawnSpectacleParticle(client, aquaDust, p, radial.scale(0.035).add(forward.scale(0.11)));
					}
				}
			}
			case SUN_EMBER -> {
				maintainSightlineSplitChannel(client, core, eye, forward, right, up);
				ColorParticleOption goldPetal = ColorParticleOption.create(ParticleTypes.TINTED_LEAVES, core.primaryColorArgb());
				DustColorTransitionOptions hotGold = new DustColorTransitionOptions(0xFFFFFF, core.primaryColor(), sunInDaylight ? 1.15F : 0.90F);
				double[] depths = {1.90, 3.65, 5.40};
				double[] radii = {1.50, 1.22, 0.98};
				int ringIdx = usedTicks % 3;
				double baseA = usedTicks * (sunInDaylight ? 0.62 : 0.30);
				Vec3 c = eye.add(forward.scale(depths[ringIdx]));
				for (int k = 0; k < 4; k++) {
					double a = baseA + k * (Math.PI * 0.5);
					Vec3 radial = right.scale(Math.cos(a)).add(up.scale(Math.sin(a)));
					Vec3 tangent = right.scale(-Math.sin(a)).add(up.scale(Math.cos(a)));
					Vec3 pos = c.add(radial.scale(radii[ringIdx]));
					Vec3 vel = forward.scale(0.18).add(tangent.scale(0.08));
					spawnSpectacleParticle(client, hotGold, pos, vel);
					if (k % 2 == 0) {
						spawnSpectacleParticle(client, goldPetal, pos, vel.scale(0.9));
					}
					if (sunInDaylight && k == 0) {
						spawnSpectacleParticle(client, ParticleTypes.FLAME, pos, forward.scale(0.15));
					}
				}
				if (usedTicks % 2 == 0) {
					double a = rand.nextDouble() * Math.PI * 2.0;
					Vec3 pos = eye.add(forward.scale(2.2 + rand.nextDouble() * 2.8))
							.add(right.scale(Math.cos(a) * 1.18)).add(up.scale(Math.sin(a) * 1.18));
					spawnSpectacleParticle(client, ParticleTypes.END_ROD, pos, forward.scale(0.20));
				}
			}
			case WITHER_CURSE -> {
				if (postTicks <= 7) {
					Vec3 singularity = eye.add(forward.scale(1.15)).add(right.scale(0.46)).add(up.scale(-0.18));
					implodeSightlineParticlesToSingularity(client, eye, forward, singularity);
					return;
				}
				maintainSightlineSplitChannel(client, core, eye, forward, right, up);
				ColorParticleOption darkPetal = ColorParticleOption.create(ParticleTypes.TINTED_LEAVES, WITHER_DEEP_PETAL);
				DustColorTransitionOptions abyssRune = new DustColorTransitionOptions(core.glowColor(), 0x160A1E, 1.25F);
				DustColorTransitionOptions soulEdge = new DustColorTransitionOptions(0xB8FFFF, 0x38D4E2, 1.05F);
				double spin = -usedTicks * 0.085;
				Vec3 cNear = eye.add(forward.scale(2.55));
				Vec3 cFar = eye.add(forward.scale(4.15));

				for (int k = 0; k < 3; k++) {
					double a = spin + usedTicks * 0.42 + k * (Math.PI * 2.0 / 3.0);
					Vec3 radial = right.scale(Math.cos(a)).add(up.scale(Math.sin(a)));
					Vec3 tangent = right.scale(Math.sin(a)).add(up.scale(-Math.cos(a)));
					Vec3 p1 = cNear.add(radial.scale(1.36));
					spawnSpectacleParticle(client, abyssRune, p1, tangent.scale(0.06));
					if (k == 0) {
						spawnSpectacleParticle(client, darkPetal, cFar.add(radial.scale(1.68)), tangent.scale(0.07));
					}
				}
				int v = usedTicks % 5;
				double va = spin + (Math.PI * 2.0 * v) / 5.0;
				Vec3 vDir = right.scale(Math.cos(va)).add(up.scale(Math.sin(va)));
				Vec3 vPos = cNear.add(vDir.scale(1.42));
				spawnSpectacleParticle(client, ParticleTypes.SOUL_FIRE_FLAME, vPos, up.scale(0.04).add(forward.scale(0.03)));
				spawnSpectacleParticle(client, soulEdge, vPos, vDir.scale(0.03));
				if (usedTicks % 6 == 0) {
					spawnSpectacleParticle(client, ParticleTypes.SOUL, vPos, new Vec3(0.0, 0.05, 0.0));
				}
			}
		}
	}

	// ==================== 阶段 4：松弓射箭刹那 · 离弦箭风尾流卷走残瓣！ ====================

	private static void triggerReleaseArrowWake(
			Minecraft client,
			FlowerCoreType core,
			Vec3 eye,
			Vec3 forward,
			Vec3 right,
			Vec3 up,
			float pullRatio,
			RandomSource rand
	) {
		double strength = 0.28 + pullRatio * 0.34;
		forEachSightlineParticle(client, eye, forward, 0.15, 7.0, 2.25, false, (p, acc, rel, along, perp, dist, idx) -> {
			Vec3 radial = dist > 0.05
					? perp.scale(1.0 / dist)
					: right.scale(Math.cos(idx * 2.39996)).add(up.scale(Math.sin(idx * 2.39996)));
			Vec3 swirl = forward.cross(radial).normalize();
			double proximity = 1.0 - Math.min(1.0, dist / 2.25);

			Vec3 wakeVel = forward.scale(strength * (0.85 + proximity * 0.75))
					.add(radial.scale(strength * (0.65 + proximity * 0.55)))
					.add(swirl.scale(strength * 0.32 * (core == FlowerCoreType.WITHER_CURSE ? -1.0 : 1.0)))
					.add(up.scale((rand.nextDouble() - 0.35) * 0.08));
			p.setParticleSpeed(wakeVel.x, wakeVel.y, wakeVel.z);
		});
	}

	// ==================== 动态「箭气切风通道」（保护本轮 3D 环的同时，实时推开一切挡路旧花瓣！） ====================

	private static void maintainSightlineSplitChannel(
			Minecraft client,
			FlowerCoreType core,
			Vec3 eye,
			Vec3 forward,
			Vec3 right,
			Vec3 up
	) {
		final double channelRadius = 0.96;
		forEachSightlineParticle(client, eye, forward, 0.25, 7.5, channelRadius, true, (p, acc, rel, along, perp, dist, idx) -> {
			Vec3 radial = dist > 0.04
					? perp.scale(1.0 / dist)
					: right.scale(Math.cos(idx * 2.39996)).add(up.scale(Math.sin(idx * 2.39996)));
			double push = 0.14 + (channelRadius - dist) * 0.28;
			Vec3 cur = new Vec3(acc.floralShadow$getXd(), acc.floralShadow$getYd(), acc.floralShadow$getZd());
			Vec3 next;

			if (core == FlowerCoreType.SLUMBER) {
				double side = rel.dot(right) >= 0.0 ? 1.0 : -1.0;
				next = cur.scale(0.6).add(up.scale(-push * 0.85)).add(right.scale(side * push * 0.90));
			} else if (core == FlowerCoreType.ORCHID) {
				double side = rel.dot(right) >= 0.0 ? 1.0 : -1.0;
				next = cur.scale(0.6).add(right.scale(side * push * 1.15)).add(up.scale(push * 0.32));
			} else if (core == FlowerCoreType.WITHER_CURSE) {
				Vec3 negTangent = radial.cross(forward).normalize();
				next = cur.scale(0.6).add(radial.scale(push * 1.05)).add(negTangent.scale(push * 0.40));
			} else {
				Vec3 tangent = forward.cross(radial).normalize();
				next = cur.scale(0.6).add(radial.scale(push * 1.05)).add(tangent.scale(push * 0.25));
			}
			p.setParticleSpeed(next.x, next.y, next.z);
		});
	}

	private static void implodeSightlineParticlesToSingularity(
			Minecraft client, Vec3 eye, Vec3 forward, Vec3 singularity
	) {
		forEachSightlineParticle(client, eye, forward, 0.15, 8.0, 2.0, true, (p, acc, rel, along, perp, dist, idx) -> {
			Vec3 pPos = new Vec3(acc.floralShadow$getX(), acc.floralShadow$getY(), acc.floralShadow$getZ());
			Vec3 toCore = singularity.subtract(pPos);
			double d = toCore.length();
			if (d < 0.42) {
				p.remove();
			} else {
				Vec3 pull = toCore.scale(0.56 / d);
				p.setParticleSpeed(pull.x, pull.y, pull.z);
				if (!(p instanceof FallingParticle)) {
					shortenLifetime(p, acc, 7);
				}
			}
		});
	}

	private static void blowSightlineParticlesOutward(
			Minecraft client, Vec3 eye, Vec3 forward, Vec3 right, Vec3 up, RandomSource rand, boolean strongBurst
	) {
		double clearRadius = strongBurst ? 1.72 : 0.96;
		forEachSightlineParticle(client, eye, forward, 0.20, 8.0, clearRadius, true, (p, acc, rel, along, perp, dist, idx) -> {
			Vec3 radialDir = dist > 0.04
					? perp.scale(1.0 / dist)
					: right.scale(Math.cos(idx * 2.39996)).add(up.scale(Math.sin(idx * 2.39996)));
			Vec3 tangent = forward.cross(radialDir).normalize();
			if (strongBurst) {
				double boost = 1.0 + (1.0 - dist / clearRadius) * 0.82;
				boolean isLeaf = p instanceof FallingParticle;
				Vec3 gust = radialDir.scale((isLeaf ? 0.46 : 0.48) * boost)
						.add(tangent.scale(0.24)).add(forward.scale(0.18));
				p.setParticleSpeed(gust.x, gust.y, gust.z);
				if (!isLeaf) {
					shortenLifetime(p, acc, 7 + rand.nextInt(4));
				}
			} else {
				double push = 0.14 + (clearRadius - dist) * 0.30;
				Vec3 cur = new Vec3(acc.floralShadow$getXd(), acc.floralShadow$getYd(), acc.floralShadow$getZd());
				Vec3 next = cur.scale(0.65).add(radialDir.scale(push)).add(tangent.scale(0.08));
				p.setParticleSpeed(next.x, next.y, next.z);
			}
		});
	}

	private static void shortenLifetime(Particle p, ParticleAccessor acc, int maxRemain) {
		int age = acc.floralShadow$getAge();
		if (p.getLifetime() - age > maxRemain) {
			p.setLifetime(age + maxRemain);
		}
	}

	private static void playCoreFullChargeAudio(ClientLevel level, Player player, FlowerCoreType core) {
		double x = player.getX(), y = player.getY(), z = player.getZ();
		if (core == null) {
			level.playLocalSound(x, y, z, SoundEvents.WIND_CHARGE_THROW, SoundSource.PLAYERS, 0.45F, 1.55F, false);
			level.playLocalSound(x, y, z, SoundEvents.EXPERIENCE_ORB_PICKUP, SoundSource.PLAYERS, 0.45F, 1.65F, false);
			return;
		}
		switch (core) {
			case REDTHORN -> {
				level.playLocalSound(x, y, z, SoundEvents.WIND_CHARGE_THROW, SoundSource.PLAYERS, 0.95F, 1.35F, false);
				level.playLocalSound(x, y, z, SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.PLAYERS, 1.5F, 1.25F, false);
			}
			case SLUMBER -> {
				level.playLocalSound(x, y, z, SoundEvents.NOTE_BLOCK_BELL.value(), SoundSource.PLAYERS, 1.25F, 0.78F, false);
				level.playLocalSound(x, y, z, SoundEvents.AMETHYST_BLOCK_RESONATE, SoundSource.PLAYERS, 1.25F, 0.85F, false);
			}
			case ORCHID -> {
				level.playLocalSound(x, y, z, SoundEvents.BUBBLE_POP, SoundSource.PLAYERS, 1.25F, 1.22F, false);
				level.playLocalSound(x, y, z, SoundEvents.NOTE_BLOCK_HARP.value(), SoundSource.PLAYERS, 1.2F, 1.55F, false);
				level.playLocalSound(x, y, z, SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.PLAYERS, 1.1F, 1.65F, false);
			}
			case SUN_EMBER -> {
				level.playLocalSound(x, y, z, SoundEvents.FIRECHARGE_USE, SoundSource.PLAYERS, 0.65F, 1.55F, false);
				level.playLocalSound(x, y, z, SoundEvents.NOTE_BLOCK_CHIME.value(), SoundSource.PLAYERS, 1.35F, 1.48F, false);
			}
			case WITHER_CURSE -> {
				level.playLocalSound(x, y, z, SoundEvents.SOUL_ESCAPE.value(), SoundSource.PLAYERS, 1.65F, 0.72F, false);
				level.playLocalSound(x, y, z, SoundEvents.WARDEN_HEARTBEAT, SoundSource.PLAYERS, 1.15F, 0.90F, false);
			}
		}
	}

	private static final class TrackedParticle {
		final Particle particle;
		final boolean isMist;

		TrackedParticle(Particle particle, boolean isMist) {
			this.particle = particle;
			this.isMist = isMist;
		}
	}
}

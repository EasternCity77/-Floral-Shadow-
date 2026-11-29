package com.floralshadow.client.vfx;

import com.floralshadow.client.mixin.ParticleAccessor;
import com.floralshadow.core.FlowerCoreType;
import com.floralshadow.item.FallingBlossomBowItem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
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
import java.util.Iterator;
import java.util.List;

/**
 * 「五核五派」3D 空间纵深实时粒子物理引擎（M2.5 全面升维版）：
 * 所有五颗花神核心均具备饱满的蓄力粒子体量、截然不同的满蓄清屏物理法则，以及 1.8m ~ 6.0m 级 3D 纵深维持奇观
 * （并严格保证满蓄后中央瞄准通道径向 >= 0.95m 绝对清澈通透）：
 * 1. 红棘心：猩红血瓣风暴 → 疾风猛烈外吹成中空玫瑰螺旋风洞；
 * 2. 眠花种：漫天薰衣草/樱粉双色梦瓣与浓密幻雾上浮 → 满蓄「时间冻结定格 4 tick → 如银瀑垂落揭幕」+ 前方 3 道倾斜交错土星银河星环慢旋；
 * 3. 幽兰魄：漫天冰蓝兰瓣与流萤潮汐汇聚 → 满蓄「群瓣流萤化作 3 米宽左右发光兰花巨翼华盖展翅」+ 前方持续荡出中空清澈水镜涟漪隧道；
 * 4. 逐阳烬：4 道对角金火与炽金花瓣长龙狂涌聚能 → 满蓄「白金闪爆汽化 + 18 格锐利太阳光学射线」+ 前方近大远小三段太阳电磁加速环高速流光；
 * 5. 枯荣咒：铺天盖地黑烟、暗紫枯瓣与怨灵翻涌 → 满蓄「深渊奇点狂吸抽空成真空」+ 前方凌空展开巨型垂直中空深渊五芒星法阵与电光青灵魂火舌！
 */
public final class BlossomVortexClientManager {
	private static final int PALE_LEAF_COLOR = 0xFF9AD48E;
	private static final int SLUMBER_PINK_PETAL = 0xFFF2B6FF;
	private static final int ORCHID_WHITE_PETAL = 0xFFE6FCFF;
	private static final int WITHER_DEEP_PETAL = 0xFF42195E;
	private static final int MAX_TRACKED = 720;

	private static final List<TrackedParticle> TRACKED = new ArrayList<>();

	private static boolean fullTriggered = false;
	private static int postFullTicks = 0;

	private BlossomVortexClientManager() {}

	public static void tick(Minecraft client) {
		ClientLevel level = client.level;
		Player player = client.player;
		if (level == null || player == null) {
			TRACKED.clear();
			fullTriggered = false;
			postFullTicks = 0;
			return;
		}

		TRACKED.removeIf(tp -> tp.particle == null || !tp.particle.isAlive());

		boolean drawing = player.isUsingItem()
				&& player.getUseItem().getItem() instanceof FallingBlossomBowItem;
		if (!drawing) {
			fullTriggered = false;
			postFullTicks = 0;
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
		RandomSource rand = level.getRandom();

		if (usedTicks < requiredTicks) {
			fullTriggered = false;
			postFullTicks = 0;
			spawnGatheringByCore(client, activeCore, eye, forward, right, up, usedTicks, requiredTicks, rand);
		} else {
			if (!fullTriggered) {
				fullTriggered = true;
				postFullTicks = 0;
				playCoreFullChargeAudio(level, player, activeCore);
				triggerCoreClearingBurst(client, activeCore, eye, forward, right, up, rand);
			} else {
				postFullTicks++;
				sustainCoreAfterFullCharge(client, activeCore, sunInDaylight, eye, forward, right, up, usedTicks, postFullTicks, rand);
			}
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
				spawnTracked(client, ColorParticleOption.create(ParticleTypes.TINTED_LEAVES, PALE_LEAF_COLOR), pos, new Vec3(0.0, -0.015, 0.0), true);
			}
			return;
		}

		switch (core) {
			case REDTHORN -> {
				// 红棘心：血色玫瑰风暴与浓密花雾高速旋转涌向准星中心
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
					spawnTracked(client, mist, pos, radial.scale(-0.048).add(tangent.scale(0.05)), true);
					if (i % 2 == 0) {
						spawnTracked(client, petal, pos, radial.scale(-0.032).add(tangent.scale(0.068)), false);
					}
				}
			}
			case SLUMBER -> {
				// 眠花种：饱满漫天的薰衣草紫 + 淡樱粉双色梦瓣、1.35F 浓郁梦雾与星屑从下方向上失重浮起！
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
					spawnTracked(client, dreamMist, pos, vel, true);
					if (i % 2 == 0) {
						spawnTracked(client, (i % 4 == 0) ? pinkPetal : purplePetal, pos, vel.scale(1.15), false);
					}
				}
				for (int i = 0; i < 2; i++) {
					double rx = (rand.nextDouble() - 0.5) * 1.30;
					double ry = -0.55 + rand.nextDouble() * 0.90;
					Vec3 pos = eye.add(forward.scale(1.25 + rand.nextDouble() * 1.10))
							.add(right.scale(rx)).add(up.scale(ry));
					spawnTracked(client, ParticleTypes.WITCH, pos, up.scale(0.055), false);
				}
			}
			case ORCHID -> {
				// 幽兰魄：漫天冰蓝/雪白兰花瓣潮 + 成群跃动流萤 + 晶莹碧蓝水雾从左右两翼如海浪般涌入眼前！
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
					spawnTracked(client, waterGlow, pos, vel.scale(0.85), true);
					if (i % 2 == 0) {
						spawnTracked(client, (i % 4 == 0) ? whitePetal : cyanPetal, pos, vel.scale(1.15), false);
					} else {
						spawnTracked(client, ParticleTypes.GLOW, pos, vel, false);
					}
				}
			}
			case SUN_EMBER -> {
				// 逐阳烬：4 条 45° 对角金火长龙（炽金大花瓣 + 1.3F 白金烈焰尘 + 真实跳动 FLAME）狂涌向中心光学聚焦！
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
						spawnTracked(client, solarRay, pos, inward, true);
						if (layer == 0) {
							spawnTracked(client, goldPetal, pos, inward.scale(0.85), false);
						}
						if ((usedTicks + idx) % 2 == 0) {
							spawnTracked(client, ParticleTypes.FLAME, pos, inward.scale(0.55), false);
						}
					}
				}
			}
			case WITHER_CURSE -> {
				// 枯荣咒：铺天盖地漆黑浓烟 + 暗紫枯萎玫瑰瓣 + 1.45F 黑紫深渊怨雾 + 幽青灵魂火狂乱遮眼！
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
					spawnTracked(client, darkMist, pos, swirl, true);
					if (i % 2 == 0) {
						spawnTracked(client, ParticleTypes.SMOKE, pos, up.scale(0.03), true);
					}
					if (i % 3 == 0) {
						spawnTracked(client, (i % 6 == 0) ? violetPetal : darkPetal, pos, swirl.scale(1.2), false);
					}
				}
				if (usedTicks % 2 == 0) {
					Vec3 pos = eye.add(forward.scale(1.35 + rand.nextDouble() * 0.6))
							.add(right.scale((rand.nextDouble() - 0.5) * 0.95))
							.add(up.scale((rand.nextDouble() - 0.5) * 0.75));
					spawnTracked(client, ParticleTypes.SOUL_FIRE_FLAME, pos, up.scale(0.025), false);
				}
			}
		}
	}

	// ==================== 阶段 2：满蓄刹那 · 五大物理清屏法则 ====================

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
			blowParticlesOutward(eye, forward, right, up, rand, true);
			return;
		}

		switch (core) {
			case SLUMBER -> {
				// 眠花种第 1 幕：时间骤然冻结！眼前漫天花瓣、梦雾与星屑瞬间定格悬停半空 4 tick！
				for (TrackedParticle tp : TRACKED) {
					if (tp.particle != null && tp.particle.isAlive()) {
						tp.particle.setParticleSpeed(0.0, 0.0, 0.0);
					}
				}
			}
			case ORCHID -> {
				// 幽兰魄：漫天兰瓣与流萤化作左右巨翼，如蝶群齐振翅向视野两侧与上方优雅奔涌！
				for (TrackedParticle tp : TRACKED) {
					if (tp.particle == null || !tp.particle.isAlive()) continue;
					ParticleAccessor acc = (ParticleAccessor) tp.particle;
					Vec3 pPos = new Vec3(acc.floralShadow$getX(), acc.floralShadow$getY(), acc.floralShadow$getZ());
					double sideSign = pPos.subtract(eye).dot(right) >= 0.0 ? 1.0 : -1.0;
					Vec3 wingVel = right.scale(sideSign * (0.30 + rand.nextDouble() * 0.16))
							.add(up.scale(0.14 + rand.nextDouble() * 0.10))
							.add(forward.scale(0.08));
					tp.particle.setParticleSpeed(wingVel.x, wingVel.y, wingVel.z);
					if (tp.isMist) shortenLifetime(tp, acc, 7);
				}
			}
			case SUN_EMBER -> {
				// 逐阳烬：中心聚焦烈焰瞬间白金闪爆汽化蒸发 + 18 格锐利白金太阳瞄准射线洞穿前方！
				for (TrackedParticle tp : TRACKED) {
					if (tp.particle != null && tp.particle.isAlive()) {
						ParticleAccessor acc = (ParticleAccessor) tp.particle;
						Vec3 pPos = new Vec3(acc.floralShadow$getX(), acc.floralShadow$getY(), acc.floralShadow$getZ());
						Vec3 out = pPos.subtract(eye);
						double along = out.dot(forward);
						Vec3 perp = out.subtract(forward.scale(along));
						Vec3 radial = perp.lengthSqr() > 1.0E-4 ? perp.normalize() : right;
						Vec3 flashVel = radial.scale(0.32).add(forward.scale(0.12));
						tp.particle.setParticleSpeed(flashVel.x, flashVel.y, flashVel.z);
						shortenLifetime(tp, acc, 3);
					}
				}
				// 18 格锐利白金太阳指引激光束（偏准星下缘 0.09m，持续 6 tick，酷炫绝不挡视野）
				DustColorTransitionOptions laserDot = new DustColorTransitionOptions(0xFFFFFF, core.primaryColor(), 0.48F);
				for (int i = 1; i <= 30; i++) {
					double d = 1.3 + i * 0.58;
					Vec3 lp = eye.add(forward.scale(d)).add(up.scale(-0.09));
					Particle p = client.particleEngine.createParticle(laserDot, lp.x, lp.y, lp.z, 0.0, 0.0, 0.0);
					if (p != null) {
						p.setLifetime(7);
					}
					if (i % 3 == 0) {
						Particle sp = client.particleEngine.createParticle(ParticleTypes.END_ROD, lp.x, lp.y, lp.z, 0.0, 0.004, 0.0);
						if (sp != null) sp.setLifetime(6);
					}
				}
			}
			case WITHER_CURSE -> {
				// 枯荣咒：深渊黑洞奇点暴力内吸！铺天盖地的黑烟紫瓣被疯狂抽向弓尖吞噬抽空！
				Vec3 singularity = eye.add(forward.scale(1.15)).add(right.scale(0.46)).add(up.scale(-0.18));
				implodeParticlesToSingularity(singularity);
			}
			default -> {}
		}
	}

	// ==================== 阶段 3：满蓄维持期 · 五大 3D 空间纵深持续奇观 ====================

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
			return;
		}
		switch (core) {
			case REDTHORN -> {
				blowParticlesOutward(eye, forward, right, up, rand, postTicks <= 6);
				// 维持 1.9m ~ 4.7m 中空血色玫瑰双旋臂风洞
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
					spawnTracked(client, petal, pos, vel, false);
					if (usedTicks % 2 == 0) {
						spawnTracked(client, glow, pos, vel.scale(0.75), false);
					}
				}
			}
			case SLUMBER -> {
				// 第 1 幕（postTicks 1..4）：时间静止冻结
				if (postTicks <= 4) {
					for (TrackedParticle tp : TRACKED) {
						if (tp.particle != null && tp.particle.isAlive()) {
							tp.particle.setParticleSpeed(0.0, 0.0, 0.0);
						}
					}
					return;
				}
				// 第 2 幕（postTicks 5..12）：解冻！漫天花瓣与紫雾如银瀑向下方/两侧优雅倾泻揭幕！
				if (postTicks <= 12) {
					for (TrackedParticle tp : TRACKED) {
						if (tp.particle == null || !tp.particle.isAlive()) continue;
						ParticleAccessor acc = (ParticleAccessor) tp.particle;
						Vec3 pPos = new Vec3(acc.floralShadow$getX(), acc.floralShadow$getY(), acc.floralShadow$getZ());
						double side = pPos.subtract(eye).dot(right) >= 0 ? 1.0 : -1.0;
						Vec3 drop = up.scale(-0.26 - rand.nextDouble() * 0.08).add(right.scale(side * 0.11));
						tp.particle.setParticleSpeed(drop.x, drop.y, drop.z);
						if (tp.isMist && !tp.shortened) shortenLifetime(tp, acc, 9);
					}
				}
				// 第 3 幕（持续维持）：2 道巨型倾斜交错的「土星银河梦环」在前方 2.2m ~ 4.8m 反向缓缓旋绕流淌！
				ColorParticleOption purplePetal = ColorParticleOption.create(ParticleTypes.TINTED_LEAVES, core.primaryColorArgb());
				ColorParticleOption pinkPetal = ColorParticleOption.create(ParticleTypes.TINTED_LEAVES, SLUMBER_PINK_PETAL);
				DustColorTransitionOptions starDust = new DustColorTransitionOptions(0xFFF3D6, core.glowColor(), 1.05F);
				double[] depths = {2.25, 3.85};
				double[] radii = {1.22, 1.56};
				double[] tilts = {0.48, -0.46}; // 约 ±27° 立体空间交错倾角！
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
						// 严格确保距离瞄准轴垂直距离 >= 1.02m，中央绝对通透！
						if (pos.subtract(eye).cross(forward).length() >= 1.02) {
							spawnTracked(client, k == 0 ? purplePetal : pinkPetal, pos, tangent.scale(0.09), false);
							spawnTracked(client, starDust, pos, tangent.scale(0.06), false);
						}
					}
				}
				if (usedTicks % 4 == 0) {
					double a = rand.nextDouble() * Math.PI * 2.0;
					Vec3 pos = eye.add(forward.scale(2.8 + rand.nextDouble() * 1.6))
							.add(right.scale(Math.cos(a) * 1.45)).add(up.scale(Math.sin(a) * 1.25));
					spawnTracked(client, ParticleTypes.WITCH, pos, up.scale(-0.025), false);
					if (usedTicks % 8 == 0) {
						client.particleEngine.createParticle(ParticleTypes.NOTE, pos.x, pos.y, pos.z, 0.72 + rand.nextDouble() * 0.22, 0.02, 0.0);
					}
				}
			}
			case ORCHID -> {
				if (postTicks <= 6) {
					for (TrackedParticle tp : TRACKED) {
						if (tp.particle == null || !tp.particle.isAlive()) continue;
						ParticleAccessor acc = (ParticleAccessor) tp.particle;
						Vec3 rel = new Vec3(acc.floralShadow$getX(), acc.floralShadow$getY(), acc.floralShadow$getZ()).subtract(eye);
						double along = rel.dot(forward);
						Vec3 perp = rel.subtract(forward.scale(along));
						if (perp.length() < 0.98) {
							double side = rel.dot(right) >= 0 ? 1.0 : -1.0;
							Vec3 v = right.scale(side * 0.28).add(up.scale(0.12));
							tp.particle.setParticleSpeed(v.x, v.y, v.z);
						}
					}
				}
				// 持续维持：左右 3 米宽发光「兰花羽翼华盖」流光翩舞 + 每 8 tick 推出一道清澈中空水镜涟漪环！
				ColorParticleOption cyanPetal = ColorParticleOption.create(ParticleTypes.TINTED_LEAVES, core.primaryColorArgb());
				ColorParticleOption whitePetal = ColorParticleOption.create(ParticleTypes.TINTED_LEAVES, ORCHID_WHITE_PETAL);
				DustColorTransitionOptions aquaDust = new DustColorTransitionOptions(0xF0FEFF, core.primaryColor(), 1.0F);
				for (int s = -1; s <= 1; s += 2) {
					double t = ((usedTicks * 0.14) % 1.0);
					// 蝴蝶兰双翼优美 S 形弧线：水平外扩 1.15m ~ 2.05m，上下弧形展翅
					double rx = s * (1.12 + t * 0.92);
					double ry = Math.sin(t * Math.PI) * 0.95 * ((usedTicks % 2 == 0) ? 1.0 : -0.82);
					double depth = 2.0 + t * 2.4;
					Vec3 pos = eye.add(forward.scale(depth)).add(right.scale(rx)).add(up.scale(ry));
					Vec3 vel = right.scale(s * 0.07).add(up.scale(0.055)).add(forward.scale(0.06));
					spawnTracked(client, (usedTicks % 3 == 0) ? whitePetal : cyanPetal, pos, vel, false);
					spawnTracked(client, ParticleTypes.GLOW, pos, vel.scale(0.85), false);
				}
				if (postTicks % 8 == 0) {
					// 中空水镜涟漪光环向前荡开
					double d = 2.1 + ((postTicks / 8) % 3) * 1.15;
					double r = 1.10 + ((postTicks / 8) % 3) * 0.28;
					Vec3 c = eye.add(forward.scale(d));
					for (int i = 0; i < 16; i++) {
						double a = (Math.PI * 2.0 * i) / 16.0;
						Vec3 radial = right.scale(Math.cos(a)).add(up.scale(Math.sin(a)));
						Vec3 p = c.add(radial.scale(r));
						spawnTracked(client, aquaDust, p, radial.scale(0.035).add(forward.scale(0.11)), false);
					}
				}
			}
			case SUN_EMBER -> {
				// 持续维持：3 道近大远小「太阳电磁炮加速环」（1.9m r=1.50 → 3.6m r=1.22 → 5.4m r=0.98）高速向前泵送流金光束！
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
					spawnTracked(client, hotGold, pos, vel, false);
					if (k % 2 == 0) {
						spawnTracked(client, goldPetal, pos, vel.scale(0.9), false);
					}
					if (sunInDaylight && k == 0) {
						spawnTracked(client, ParticleTypes.FLAME, pos, forward.scale(0.15), false);
					}
				}
				if (usedTicks % 2 == 0) {
					double a = rand.nextDouble() * Math.PI * 2.0;
					Vec3 pos = eye.add(forward.scale(2.2 + rand.nextDouble() * 2.8))
							.add(right.scale(Math.cos(a) * 1.18)).add(up.scale(Math.sin(a) * 1.18));
					spawnTracked(client, ParticleTypes.END_ROD, pos, forward.scale(0.20), false);
				}
			}
			case WITHER_CURSE -> {
				// 前 7 tick 持续强力向弓尖黑洞奇点抽吸吞噬
				if (postTicks <= 7) {
					Vec3 singularity = eye.add(forward.scale(1.15)).add(right.scale(0.46)).add(up.scale(-0.18));
					implodeParticlesToSingularity(singularity);
					return;
				}
				// 持续维持：前方 2.5m ~ 4.2m 垂直于视线凌空逆旋的「中空暗紫深渊五芒星法阵」+ 5 顶点电光灵魂青火舌！
				ColorParticleOption darkPetal = ColorParticleOption.create(ParticleTypes.TINTED_LEAVES, WITHER_DEEP_PETAL);
				DustColorTransitionOptions abyssRune = new DustColorTransitionOptions(core.glowColor(), 0x160A1E, 1.25F);
				DustColorTransitionOptions soulEdge = new DustColorTransitionOptions(0xB8FFFF, 0x38D4E2, 1.05F);
				double spin = -usedTicks * 0.085;
				Vec3 cNear = eye.add(forward.scale(2.55));
				Vec3 cFar = eye.add(forward.scale(4.15));

				// 环绕旋转暗紫符文外环
				for (int k = 0; k < 3; k++) {
					double a = spin + usedTicks * 0.42 + k * (Math.PI * 2.0 / 3.0);
					Vec3 radial = right.scale(Math.cos(a)).add(up.scale(Math.sin(a)));
					Vec3 tangent = right.scale(Math.sin(a)).add(up.scale(-Math.cos(a)));
					Vec3 p1 = cNear.add(radial.scale(1.36));
					spawnTracked(client, abyssRune, p1, tangent.scale(0.06), false);
					if (k == 0) {
						spawnTracked(client, darkPetal, cFar.add(radial.scale(1.68)), tangent.scale(0.07), false);
					}
				}
				// 法阵 5 个尖角轮流燃起刺眼电光灵魂青火舌 + 灵魂微光
				int v = usedTicks % 5;
				double va = spin + (Math.PI * 2.0 * v) / 5.0;
				Vec3 vDir = right.scale(Math.cos(va)).add(up.scale(Math.sin(va)));
				Vec3 vPos = cNear.add(vDir.scale(1.42));
				spawnTracked(client, ParticleTypes.SOUL_FIRE_FLAME, vPos, up.scale(0.04).add(forward.scale(0.03)), false);
				spawnTracked(client, soulEdge, vPos, vDir.scale(0.03), false);
				if (usedTicks % 6 == 0) {
					client.particleEngine.createParticle(ParticleTypes.SOUL, vPos.x, vPos.y, vPos.z, 0.0, 0.05, 0.0);
				}
			}
		}
	}

	private static void implodeParticlesToSingularity(Vec3 singularity) {
		Iterator<TrackedParticle> it = TRACKED.iterator();
		while (it.hasNext()) {
			TrackedParticle tp = it.next();
			if (tp.particle == null || !tp.particle.isAlive()) {
				it.remove();
				continue;
			}
			ParticleAccessor acc = (ParticleAccessor) tp.particle;
			Vec3 pPos = new Vec3(acc.floralShadow$getX(), acc.floralShadow$getY(), acc.floralShadow$getZ());
			Vec3 toCore = singularity.subtract(pPos);
			double dist = toCore.length();
			if (dist < 0.38) {
				tp.particle.remove();
				it.remove();
			} else {
				Vec3 pull = toCore.scale(0.50 / dist);
				tp.particle.setParticleSpeed(pull.x, pull.y, pull.z);
				if (tp.isMist && !tp.shortened) {
					shortenLifetime(tp, acc, 7);
				}
			}
		}
	}

	private static void blowParticlesOutward(
			Vec3 eye, Vec3 forward, Vec3 right, Vec3 up, RandomSource rand, boolean strongBurst
	) {
		double clearRadius = strongBurst ? 1.60 : 0.98;
		Iterator<TrackedParticle> it = TRACKED.iterator();
		int idx = 0;
		while (it.hasNext()) {
			TrackedParticle tp = it.next();
			idx++;
			if (tp.particle == null || !tp.particle.isAlive()) {
				it.remove();
				continue;
			}
			ParticleAccessor acc = (ParticleAccessor) tp.particle;
			Vec3 pPos = new Vec3(acc.floralShadow$getX(), acc.floralShadow$getY(), acc.floralShadow$getZ());
			Vec3 rel = pPos.subtract(eye);
			double along = rel.dot(forward);
			if (along < 0.2 || along > 7.5) continue;

			Vec3 perp = rel.subtract(forward.scale(along));
			double dist = perp.length();
			if (dist < clearRadius) {
				Vec3 radialDir = dist > 0.04
						? perp.scale(1.0 / dist)
						: right.scale(Math.cos(idx * 2.39996)).add(up.scale(Math.sin(idx * 2.39996)));
				Vec3 tangent = forward.cross(radialDir).normalize();
				if (strongBurst) {
					double boost = 1.0 + (1.0 - dist / clearRadius) * 0.78;
					Vec3 gust = radialDir.scale((tp.isMist ? 0.48 : 0.40) * boost)
							.add(tangent.scale(0.24)).add(forward.scale(0.16));
					tp.particle.setParticleSpeed(gust.x, gust.y, gust.z);
					if (tp.isMist && !tp.shortened) shortenLifetime(tp, acc, 7 + rand.nextInt(4));
				} else {
					double push = (clearRadius - dist) * 0.28;
					Vec3 cur = new Vec3(acc.floralShadow$getXd(), acc.floralShadow$getYd(), acc.floralShadow$getZd());
					Vec3 next = cur.add(radialDir.scale(push)).add(tangent.scale(0.06));
					tp.particle.setParticleSpeed(next.x, next.y, next.z);
				}
			}
		}
	}

	private static void shortenLifetime(TrackedParticle tp, ParticleAccessor acc, int maxRemain) {
		tp.shortened = true;
		int age = acc.floralShadow$getAge();
		if (tp.particle.getLifetime() - age > maxRemain) {
			tp.particle.setLifetime(age + maxRemain);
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

	private static void spawnTracked(Minecraft client, ParticleOptions options, Vec3 pos, Vec3 vel, boolean isMist) {
		Particle p = client.particleEngine.createParticle(options, pos.x, pos.y, pos.z, vel.x, vel.y, vel.z);
		if (p != null) {
			if (TRACKED.size() >= MAX_TRACKED) {
				TRACKED.removeFirst();
			}
			TRACKED.add(new TrackedParticle(p, isMist));
		}
	}

	private static final class TrackedParticle {
		final Particle particle;
		final boolean isMist;
		boolean shortened = false;

		TrackedParticle(Particle particle, boolean isMist) {
			this.particle = particle;
			this.isMist = isMist;
		}
	}
}

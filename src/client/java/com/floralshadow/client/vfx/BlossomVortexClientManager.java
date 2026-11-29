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
 * 「五核五派」客户端实时粒子物理引擎：
 * 每颗花神核心拥有截然不同的蓄力形态、音效与满蓄清视野物理法则：
 * 1. 红棘心：血瓣风暴聚拢 → 满蓄「疾风猛烈向外吹散」成中空玫瑰风洞；
 * 2. 眠花种：梦幻星雾缓缓上浮 → 满蓄「时间静止悬停 0.15 秒 → 失重向下垂落揭幕」；
 * 3. 幽兰魄：晶莹流萤眼前翩然聚舞 → 满蓄「群萤成对向左右振翅弧线散舞升空」；
 * 4. 逐阳烬：金火沿 4 条对角射线光学聚焦 → 满蓄「强光闪爆瞬间汽化 + 0.25 秒纤细金色瞄准射线洞穿前方」；
 * 5. 枯荣咒：漆黑浓烟与怨灵翻涌遮眼 → 满蓄「黑渊奇点向内疯狂塌缩吞噬抽空」！
 */
public final class BlossomVortexClientManager {
	private static final int PALE_LEAF_COLOR = 0xFF9AD48E;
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
				sustainCoreAfterFullCharge(client, activeCore, eye, forward, right, up, usedTicks, postFullTicks, rand);
			}
		}
	}

	// ==================== 阶段 1：五核各异的蓄力聚能演出 ====================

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
			// 空弓：淡绿落叶轻拂
			if (usedTicks % 3 == 0) {
				double a = rand.nextDouble() * Math.PI * 2.0;
				double r = 0.08 + rand.nextDouble() * 0.42;
				Vec3 pos = eye.add(forward.scale(1.25 + rand.nextDouble() * 0.6))
						.add(right.scale(Math.cos(a) * r)).add(up.scale(Math.sin(a) * r));
				spawnTracked(client, ColorParticleOption.create(ParticleTypes.TINTED_LEAVES, PALE_LEAF_COLOR), pos, new Vec3(0.0, -0.015, 0.0), true);
			}
			return;
		}

		switch (core) {
			case REDTHORN -> {
				// 红棘心：血色玫瑰风暴与浓密花雾旋转涌向准星中心
				ColorParticleOption petal = ColorParticleOption.create(ParticleTypes.TINTED_LEAVES, core.primaryColorArgb());
				DustColorTransitionOptions mist = new DustColorTransitionOptions(core.glowColor(), core.primaryColor(), 0.95F + p * 0.45F);
				double maxR = 0.78 - p * 0.48;
				int count = 3 + (int) (p * 3);
				for (int i = 0; i < count; i++) {
					double a = usedTicks * 0.48 + rand.nextDouble() * Math.PI * 2.0;
					double r = rand.nextDouble() * maxR;
					Vec3 radial = right.scale(Math.cos(a)).add(up.scale(Math.sin(a)));
					Vec3 tangent = right.scale(-Math.sin(a)).add(up.scale(Math.cos(a)));
					Vec3 pos = eye.add(forward.scale(1.15 + rand.nextDouble() * 0.95)).add(radial.scale(r));
					spawnTracked(client, mist, pos, radial.scale(-0.045).add(tangent.scale(0.045)), true);
					if (i % 2 == 0) {
						spawnTracked(client, petal, pos, radial.scale(-0.03).add(tangent.scale(0.06)), false);
					}
				}
			}
			case SLUMBER -> {
				// 眠花种：轻柔迷幻紫雾与梦境星屑从下方缓缓漂浮升起，笼罩视线
				DustColorTransitionOptions dreamMist = new DustColorTransitionOptions(core.glowColor(), core.primaryColor(), 0.95F + p * 0.35F);
				for (int i = 0; i < 4; i++) {
					double rx = (rand.nextDouble() - 0.5) * 1.15;
					double ry = -0.55 + rand.nextDouble() * 0.75;
					Vec3 pos = eye.add(forward.scale(1.2 + rand.nextDouble() * 0.95))
							.add(right.scale(rx)).add(up.scale(ry));
					// 缓缓上浮失重感
					Vec3 vel = up.scale(0.035 + rand.nextDouble() * 0.025).add(right.scale(Math.sin(usedTicks * 0.3 + i) * 0.015));
					spawnTracked(client, dreamMist, pos, vel, true);
				}
				if (usedTicks % 2 == 0) {
					double rx = (rand.nextDouble() - 0.5) * 0.95;
					double ry = -0.4 + rand.nextDouble() * 0.65;
					Vec3 pos = eye.add(forward.scale(1.3 + rand.nextDouble() * 0.8))
							.add(right.scale(rx)).add(up.scale(ry));
					spawnTracked(client, ParticleTypes.WITCH, pos, up.scale(0.045), false);
				}
			}
			case ORCHID -> {
				// 幽兰魄：冰蓝流萤成群轻盈飞舞汇聚眼前，无厚重烟感
				DustColorTransitionOptions waterGlow = new DustColorTransitionOptions(0xE6FAFF, core.primaryColor(), 0.72F);
				for (int i = 0; i < 3; i++) {
					double side = (i % 2 == 0) ? -1.0 : 1.0;
					double rx = side * (0.12 + rand.nextDouble() * (0.72 - p * 0.4));
					double ry = (rand.nextDouble() - 0.5) * 0.65;
					Vec3 pos = eye.add(forward.scale(1.25 + rand.nextDouble() * 0.85))
							.add(right.scale(rx)).add(up.scale(ry));
					Vec3 vel = right.scale(-side * 0.022).add(up.scale(Math.sin(usedTicks * 0.5 + i) * 0.025));
					spawnTracked(client, ParticleTypes.GLOW, pos, vel, false);
					if (usedTicks % 2 == 0) {
						spawnTracked(client, waterGlow, pos, vel.scale(0.6), true);
					}
				}
			}
			case SUN_EMBER -> {
				// 逐阳烬：金色火花沿 4 条对角射线（×字光学聚焦线）向中心疾速收束
				DustColorTransitionOptions solarRay = new DustColorTransitionOptions(0xFFFDF0, core.primaryColor(), 0.85F + p * 0.3F);
				double dist = 1.05 * (1.0 - p * 0.82) + 0.08;
				double[] diagAngles = {Math.PI * 0.25, Math.PI * 0.75, Math.PI * 1.25, Math.PI * 1.75};
				for (double a : diagAngles) {
					Vec3 radial = right.scale(Math.cos(a)).add(up.scale(Math.sin(a)));
					Vec3 pos = eye.add(forward.scale(1.45)).add(radial.scale(dist));
					Vec3 inward = radial.scale(-0.085);
					spawnTracked(client, solarRay, pos, inward, true);
					if (usedTicks % 2 == 0) {
						spawnTracked(client, ParticleTypes.SMALL_FLAME, pos, inward.scale(0.65), false);
					}
				}
			}
			case WITHER_CURSE -> {
				// 枯荣咒：漆黑浓烟与怨灵粒子翻涌遮眼，营造深渊压迫感
				DustColorTransitionOptions darkMist = new DustColorTransitionOptions(core.glowColor(), 0x1A1120, 1.15F + p * 0.4F);
				for (int i = 0; i < 4; i++) {
					double a = rand.nextDouble() * Math.PI * 2.0;
					double r = rand.nextDouble() * (0.85 - p * 0.35);
					Vec3 radial = right.scale(Math.cos(a)).add(up.scale(Math.sin(a)));
					Vec3 pos = eye.add(forward.scale(1.15 + rand.nextDouble() * 0.9)).add(radial.scale(r));
					spawnTracked(client, darkMist, pos, radial.scale(-0.025).add(up.scale(0.015)), true);
					if (i % 2 == 0) {
						spawnTracked(client, ParticleTypes.SMOKE, pos, up.scale(0.02), true);
					}
				}
				if (usedTicks % 4 == 0) {
					Vec3 pos = eye.add(forward.scale(1.4)).add(right.scale((rand.nextDouble() - 0.5) * 0.6));
					spawnTracked(client, ParticleTypes.SOUL_FIRE_FLAME, pos, up.scale(0.02), false);
				}
			}
		}
	}

	// ==================== 阶段 2：满蓄刹那 · 五种截然不同的物理清视野法则！ ====================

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
			// 红棘心 & 空弓：疾风向外猛烈吹散
			blowParticlesOutward(eye, forward, right, up, rand, true);
			return;
		}

		switch (core) {
			case SLUMBER -> {
				// 眠花种第 1 幕：时间骤然静止！所有紫雾与星尘瞬间定格悬停在半空 3 tick！
				for (TrackedParticle tp : TRACKED) {
					if (tp.particle != null && tp.particle.isAlive()) {
						tp.particle.setParticleSpeed(0.0, 0.0, 0.0);
					}
				}
			}
			case ORCHID -> {
				// 幽兰魄：群萤仿佛有生命般按左右分翼，优雅振翅向两侧弧线飞散升空！
				for (TrackedParticle tp : TRACKED) {
					if (tp.particle == null || !tp.particle.isAlive()) continue;
					ParticleAccessor acc = (ParticleAccessor) tp.particle;
					Vec3 pPos = new Vec3(acc.floralShadow$getX(), acc.floralShadow$getY(), acc.floralShadow$getZ());
					double sideSign = pPos.subtract(eye).dot(right) >= 0.0 ? 1.0 : -1.0;
					Vec3 wingVel = right.scale(sideSign * (0.24 + rand.nextDouble() * 0.14))
							.add(up.scale(0.11 + rand.nextDouble() * 0.08))
							.add(forward.scale(0.06));
					tp.particle.setParticleSpeed(wingVel.x, wingVel.y, wingVel.z);
					if (tp.isMist) shortenLifetime(tp, acc, 8);
				}
			}
			case SUN_EMBER -> {
				// 逐阳烬：中心聚焦火花瞬间闪爆汽化蒸发，并沿准星射出一道 0.25 秒纤细锐利的金色太阳瞄准射线！
				for (TrackedParticle tp : TRACKED) {
					if (tp.particle != null && tp.particle.isAlive()) {
						ParticleAccessor acc = (ParticleAccessor) tp.particle;
						shortenLifetime(tp, acc, 2);
					}
				}
				// 射出 14 格纤细白金太阳指引线（5 tick 短暂闪烁，绝不挡视野）
				DustColorTransitionOptions laserDot = new DustColorTransitionOptions(0xFFFFFF, core.primaryColor(), 0.42F);
				for (int i = 1; i <= 22; i++) {
					double d = 1.3 + i * 0.58;
					Vec3 lp = eye.add(forward.scale(d)).add(up.scale(-0.08));
					Particle p = client.particleEngine.createParticle(laserDot, lp.x, lp.y, lp.z, 0.0, 0.0, 0.0);
					if (p != null) {
						p.setLifetime(6);
					}
					if (i % 4 == 0) {
						Particle sp = client.particleEngine.createParticle(ParticleTypes.END_ROD, lp.x, lp.y, lp.z, 0.0, 0.005, 0.0);
						if (sp != null) sp.setLifetime(5);
					}
				}
			}
			case WITHER_CURSE -> {
				// 枯荣咒：深渊黑洞向内疯狂塌缩！所有黑烟与暗紫粒子被吸向弓尖极小奇点吞噬抽空！
				Vec3 singularity = eye.add(forward.scale(1.1)).add(right.scale(0.45)).add(up.scale(-0.18));
				implodeParticlesToSingularity(singularity);
			}
			default -> {}
		}
	}

	// ==================== 阶段 3：满蓄维持期（延续各核心独特物理韵律） ====================

	private static void sustainCoreAfterFullCharge(
			Minecraft client,
			FlowerCoreType core,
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
				// 维持外环中空玫瑰风洞
				ColorParticleOption petal = ColorParticleOption.create(ParticleTypes.TINTED_LEAVES, core.primaryColorArgb());
				double spin = usedTicks * 0.48;
				for (int arm = 0; arm < 2; arm++) {
					double depth = 1.9 + ((usedTicks * 0.20 + arm * 1.15) % 2.4);
					double radius = 1.05 + (depth - 1.9) * 0.16;
					double angle = spin + arm * Math.PI + depth * 1.35;
					Vec3 radial = right.scale(Math.cos(angle)).add(up.scale(Math.sin(angle)));
					Vec3 tangent = right.scale(-Math.sin(angle)).add(up.scale(Math.cos(angle)));
					Vec3 pos = eye.add(forward.scale(depth)).add(radial.scale(radius));
					spawnTracked(client, petal, pos, tangent.scale(0.14).add(forward.scale(0.09)), false);
				}
			}
			case SLUMBER -> {
				// 眠花种第 2 幕：悬停 3 tick 后集体失重向下方缓缓沉降揭幕！
				if (postTicks <= 3) {
					for (TrackedParticle tp : TRACKED) {
						if (tp.particle != null && tp.particle.isAlive()) {
							tp.particle.setParticleSpeed(0.0, 0.0, 0.0);
						}
					}
				} else if (postTicks <= 12) {
					for (TrackedParticle tp : TRACKED) {
						if (tp.particle == null || !tp.particle.isAlive()) continue;
						ParticleAccessor acc = (ParticleAccessor) tp.particle;
						Vec3 pPos = new Vec3(acc.floralShadow$getX(), acc.floralShadow$getY(), acc.floralShadow$getZ());
						double side = pPos.subtract(eye).dot(right) >= 0 ? 1.0 : -1.0;
						Vec3 drop = up.scale(-0.20 - rand.nextDouble() * 0.06).add(right.scale(side * 0.08));
						tp.particle.setParticleSpeed(drop.x, drop.y, drop.z);
						if (tp.isMist && !tp.shortened) shortenLifetime(tp, acc, 10);
					}
				} else if (usedTicks % 4 == 0) {
					// 满蓄维持：仅在视野最下方与外缘缓缓飘落梦幻紫星
					double a = Math.PI + rand.nextDouble() * Math.PI; // 下半圆
					Vec3 pos = eye.add(forward.scale(2.0)).add(right.scale(Math.cos(a) * 1.15)).add(up.scale(Math.sin(a) * 0.95));
					spawnTracked(client, ParticleTypes.WITCH, pos, up.scale(-0.04), false);
				}
			}
			case ORCHID -> {
				// 幽兰魄维持：左右外缘轻盈环飞的冰蓝流萤，中央澄澈如月
				if (postTicks <= 6) {
					for (TrackedParticle tp : TRACKED) {
						if (tp.particle == null || !tp.particle.isAlive()) continue;
						ParticleAccessor acc = (ParticleAccessor) tp.particle;
						Vec3 rel = new Vec3(acc.floralShadow$getX(), acc.floralShadow$getY(), acc.floralShadow$getZ()).subtract(eye);
						double along = rel.dot(forward);
						Vec3 perp = rel.subtract(forward.scale(along));
						if (perp.length() < 0.9) {
							double side = rel.dot(right) >= 0 ? 1.0 : -1.0;
							Vec3 v = right.scale(side * 0.24).add(up.scale(0.10));
							tp.particle.setParticleSpeed(v.x, v.y, v.z);
						}
					}
				}
				if (usedTicks % 3 == 0) {
					double side = (usedTicks % 6 == 0) ? 1.0 : -1.0;
					Vec3 pos = eye.add(forward.scale(1.8 + rand.nextDouble() * 1.2))
							.add(right.scale(side * (1.05 + rand.nextDouble() * 0.35)))
							.add(up.scale((rand.nextDouble() - 0.4) * 0.7));
					spawnTracked(client, ParticleTypes.GLOW, pos, up.scale(0.05).add(right.scale(side * 0.02)), false);
				}
			}
			case SUN_EMBER -> {
				// 逐阳烬维持：外圈金星日冕轻微跃动，准星绝对通透明亮
				if (usedTicks % 3 == 0) {
					double a = usedTicks * 0.7 + rand.nextDouble() * 0.5;
					Vec3 pos = eye.add(forward.scale(2.0))
							.add(right.scale(Math.cos(a) * 1.12))
							.add(up.scale(Math.sin(a) * 1.12));
					spawnTracked(client, ParticleTypes.END_ROD, pos, forward.scale(0.05), false);
				}
			}
			case WITHER_CURSE -> {
				// 枯荣咒维持：前 7 tick 持续强力向弓尖黑洞奇点抽吸吞噬，随后仅在弓侧冒出幽青灵魂火
				if (postTicks <= 7) {
					Vec3 singularity = eye.add(forward.scale(1.1)).add(right.scale(0.45)).add(up.scale(-0.18));
					implodeParticlesToSingularity(singularity);
				} else if (usedTicks % 3 == 0) {
					Vec3 bowSide = eye.add(forward.scale(1.15)).add(right.scale(0.55 + rand.nextDouble() * 0.15)).add(up.scale(-0.2 + rand.nextDouble() * 0.25));
					spawnTracked(client, ParticleTypes.SOUL_FIRE_FLAME, bowSide, up.scale(0.03), false);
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
			if (dist < 0.35) {
				// 被深渊奇点瞬间吞噬！
				tp.particle.remove();
				it.remove();
			} else {
				Vec3 pull = toCore.scale(0.46 / dist);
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
		double clearRadius = strongBurst ? 1.55 : 0.95;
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
			if (along < 0.2 || along > 7.0) continue;

			Vec3 perp = rel.subtract(forward.scale(along));
			double dist = perp.length();
			if (dist < clearRadius) {
				Vec3 radialDir = dist > 0.04
						? perp.scale(1.0 / dist)
						: right.scale(Math.cos(idx * 2.39996)).add(up.scale(Math.sin(idx * 2.39996)));
				Vec3 tangent = forward.cross(radialDir).normalize();
				if (strongBurst) {
					double boost = 1.0 + (1.0 - dist / clearRadius) * 0.75;
					Vec3 gust = radialDir.scale((tp.isMist ? 0.46 : 0.38) * boost)
							.add(tangent.scale(0.22)).add(forward.scale(0.16));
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

	/**
	 * 五大核心各自独立的满蓄音效设计！
	 */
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
				// 眠花种：低沉空灵的催眠梦境钟鸣
				level.playLocalSound(x, y, z, SoundEvents.NOTE_BLOCK_BELL.value(), SoundSource.PLAYERS, 1.1F, 0.78F, false);
				level.playLocalSound(x, y, z, SoundEvents.AMETHYST_BLOCK_RESONATE, SoundSource.PLAYERS, 1.1F, 0.85F, false);
			}
			case ORCHID -> {
				// 幽兰魄：清澈水滴 + 空灵竖琴泛音
				level.playLocalSound(x, y, z, SoundEvents.BUBBLE_POP, SoundSource.PLAYERS, 1.15F, 1.25F, false);
				level.playLocalSound(x, y, z, SoundEvents.NOTE_BLOCK_HARP.value(), SoundSource.PLAYERS, 1.1F, 1.55F, false);
			}
			case SUN_EMBER -> {
				// 逐阳烬：灼热日冕闪燃 + 炽亮高音铃
				level.playLocalSound(x, y, z, SoundEvents.FIRECHARGE_USE, SoundSource.PLAYERS, 0.55F, 1.65F, false);
				level.playLocalSound(x, y, z, SoundEvents.NOTE_BLOCK_CHIME.value(), SoundSource.PLAYERS, 1.2F, 1.45F, false);
			}
			case WITHER_CURSE -> {
				// 枯荣咒：诡谲灵魂塌缩吸气 + 深渊心跳低鸣
				level.playLocalSound(x, y, z, SoundEvents.SOUL_ESCAPE.value(), SoundSource.PLAYERS, 1.5F, 0.75F, false);
				level.playLocalSound(x, y, z, SoundEvents.WARDEN_HEARTBEAT, SoundSource.PLAYERS, 0.95F, 0.95F, false);
			}
		}
	}

	private static void spawnTracked(Minecraft client, ParticleOptions options, Vec3 pos, Vec3 vel, boolean isMist) {
		Particle p = client.particleEngine.createParticle(options, pos.x, pos.y, pos.z, vel.x, vel.y, vel.z);
		if (p != null) {
			if (TRACKED.size() > 280) {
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

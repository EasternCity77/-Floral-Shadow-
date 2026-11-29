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
 * 客户端「蓄力聚雾 → 满蓄气流物理吹散」实时粒子控制器：
 * 1. 蓄力 0%~99%（ticks 0..19）：将浓郁花雾与花瓣真正聚拢至准星前方，营造蓄能压迫感；
 * 2. 满蓄瞬间（tick 20）：响起清脆气流呼啸 + 花灵共鸣音，直接对当前存活的每一颗蓄力粒子施加
 *    强力径向 + 螺旋切向风压冲量，把挡在准星前的花雾和花瓣真真切切地“吹”向四周屏幕边缘！
 * 3. 满蓄维持（ticks 20+）：持续风道维持中心净空，即便玩家转动准星，气流也会柔和排开靠近中心的花瓣。
 */
public final class BlossomVortexClientManager {
	private static final int PALE_LEAF_COLOR = 0xFF9AD48E;
	private static final List<TrackedParticle> TRACKED = new ArrayList<>();

	private static boolean gustTriggeredForCurrentDraw = false;
	private static int postGustTicks = 0;

	private BlossomVortexClientManager() {}

	public static void tick(Minecraft client) {
		ClientLevel level = client.level;
		Player player = client.player;
		if (level == null || player == null) {
			TRACKED.clear();
			gustTriggeredForCurrentDraw = false;
			postGustTicks = 0;
			return;
		}

		// 清理已经消亡的粒子引用
		TRACKED.removeIf(tp -> tp.particle == null || !tp.particle.isAlive());

		boolean drawing = player.isUsingItem()
				&& player.getUseItem().getItem() instanceof FallingBlossomBowItem;
		if (!drawing) {
			gustTriggeredForCurrentDraw = false;
			postGustTicks = 0;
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
			gustTriggeredForCurrentDraw = false;
			postGustTicks = 0;
			spawnGatheringCloud(client, activeCore, eye, forward, right, up, usedTicks, requiredTicks, rand);
		} else {
			if (!gustTriggeredForCurrentDraw) {
				gustTriggeredForCurrentDraw = true;
				postGustTicks = 0;
				playFullChargeWindAndChime(level, player, activeCore);
				// 满蓄刹那：强力气流猛烈吹散眼前所有已生成的花瓣与花雾！
				applyWindGustToTrackedParticles(eye, forward, right, up, rand, true);
			} else {
				postGustTicks++;
				// 吹散后的前 6 tick 持续施加外推风压（克服粒子自身阻力），随后维持中心风道净空
				applyWindGustToTrackedParticles(eye, forward, right, up, rand, postGustTicks <= 6);
				spawnOuterTunnelPetals(client, activeCore, eye, forward, right, up, usedTicks, rand);
			}
		}
	}

	/**
	 * 阶段 1（蓄力 0%~99%）：在准星前方聚拢花瓣与花雾（允许短暂遮挡准星中心，蓄积爆发张力）。
	 */
	private static void spawnGatheringCloud(
			Minecraft client,
			FlowerCoreType activeCore,
			Vec3 eye,
			Vec3 forward,
			Vec3 right,
			Vec3 up,
			int usedTicks,
			int requiredTicks,
			RandomSource rand
	) {
		float progress = Math.min(1.0F, (float) usedTicks / Math.max(1, requiredTicks));

		if (activeCore == null) {
			// 空弓：几片淡绿落叶轻盈拂过准星前方
			if (usedTicks % 3 == 0) {
				double angle = rand.nextDouble() * Math.PI * 2.0;
				double r = 0.08 + rand.nextDouble() * 0.42;
				double depth = 1.2 + rand.nextDouble() * 0.7;
				Vec3 pos = eye.add(forward.scale(depth))
						.add(right.scale(Math.cos(angle) * r))
						.add(up.scale(Math.sin(angle) * r));
				ColorParticleOption leaf = ColorParticleOption.create(ParticleTypes.TINTED_LEAVES, PALE_LEAF_COLOR);
				spawnTracked(client, leaf, pos, new Vec3(0.0, -0.015, 0.0), false);
			}
			return;
		}

		// 激活核心：随着蓄力推进，越来越浓郁的花瓣与血色花雾向准星中心旋转收拢！
		ColorParticleOption petal = ColorParticleOption.create(ParticleTypes.TINTED_LEAVES, activeCore.primaryColorArgb());
		DustColorTransitionOptions mist = new DustColorTransitionOptions(
				activeCore.glowColor(),
				activeCore.primaryColor(),
				0.95F + progress * 0.45F
		);

		int mistCount = 3 + (int) (progress * 3); // 3 -> 6 颗花雾粒子/tick
		double maxR = 0.78 - progress * 0.48;     // 半径从 0.78 聚拢至 0.30（真正汇聚到准星中央！）
		for (int i = 0; i < mistCount; i++) {
			double angle = usedTicks * 0.45 + rand.nextDouble() * Math.PI * 2.0;
			double r = rand.nextDouble() * maxR;
			double depth = 1.15 + rand.nextDouble() * 0.95;

			Vec3 radial = right.scale(Math.cos(angle)).add(up.scale(Math.sin(angle)));
			Vec3 tangent = right.scale(-Math.sin(angle)).add(up.scale(Math.cos(angle)));
			Vec3 pos = eye.add(forward.scale(depth)).add(radial.scale(r));

			// 温柔地旋向准星中心聚集
			Vec3 vel = radial.scale(-0.045).add(tangent.scale(0.04));
			spawnTracked(client, mist, pos, vel, true);
		}

		// 伴随大量鲜明花瓣涌入准星前
		int petalCount = 2 + (progress > 0.5F ? 2 : 0);
		for (int i = 0; i < petalCount; i++) {
			double angle = rand.nextDouble() * Math.PI * 2.0;
			double r = rand.nextDouble() * (maxR + 0.18);
			double depth = 1.10 + rand.nextDouble() * 1.0;

			Vec3 radial = right.scale(Math.cos(angle)).add(up.scale(Math.sin(angle)));
			Vec3 tangent = right.scale(-Math.sin(angle)).add(up.scale(Math.cos(angle)));
			Vec3 pos = eye.add(forward.scale(depth)).add(radial.scale(r));
			Vec3 vel = radial.scale(-0.03).add(tangent.scale(0.06)).add(new Vec3(0.0, 0.01, 0.0));
			spawnTracked(client, petal, pos, vel, false);
		}
	}

	/**
	 * 阶段 2（满蓄瞬间及维持期）：对眼前所有存活粒子施加真实径向风压，像一道疾风把花雾和花瓣全数吹开！
	 */
	private static void applyWindGustToTrackedParticles(
			Vec3 eye,
			Vec3 forward,
			Vec3 right,
			Vec3 up,
			RandomSource rand,
			boolean strongBurst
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
			if (along < 0.2 || along > 7.0) {
				continue;
			}

			// 计算粒子到准星射线的垂直偏移矢量
			Vec3 perp = rel.subtract(forward.scale(along));
			double dist = perp.length();

			if (dist < clearRadius) {
				Vec3 radialDir;
				if (dist > 0.04) {
					radialDir = perp.scale(1.0 / dist);
				} else {
					// 正好卡在准星正中心的粒子：按黄金角均匀向四周吹散
					double fallbackAngle = idx * 2.399963 + rand.nextDouble() * 0.4;
					radialDir = right.scale(Math.cos(fallbackAngle)).add(up.scale(Math.sin(fallbackAngle)));
				}

				Vec3 tangent = forward.cross(radialDir).normalize();

				if (strongBurst) {
					// 强力疾风吹散冲量：越靠近中心，受到的径向推力越猛烈！
					double boost = 1.0 + (1.0 - dist / clearRadius) * 0.75;
					double radialSpeed = (tp.isMist ? 0.44 : 0.36) * boost;
					double swirlSpeed = 0.20;
					double forwardPush = 0.16;

					Vec3 gustVel = radialDir.scale(radialSpeed)
							.add(tangent.scale(swirlSpeed))
							.add(forward.scale(forwardPush));
					tp.particle.setParticleSpeed(gustVel.x, gustVel.y, gustVel.z);

					// 浓雾被风吹散后迅速淡薄消散，而花瓣继续飞向屏幕四周保留浪漫视觉！
					if (tp.isMist && !tp.shortened) {
						tp.shortened = true;
						int currentAge = acc.floralShadow$getAge();
						int maxRemain = 7 + rand.nextInt(5);
						if (tp.particle.getLifetime() - currentAge > maxRemain) {
							tp.particle.setLifetime(currentAge + maxRemain);
						}
					}
				} else {
					// 维持期柔和护航：转动准星时把误入中心区的花瓣优雅拨向风道壁
					double push = (clearRadius - dist) * 0.28;
					Vec3 curVel = new Vec3(acc.floralShadow$getXd(), acc.floralShadow$getYd(), acc.floralShadow$getZd());
					Vec3 nextVel = curVel.add(radialDir.scale(push)).add(tangent.scale(0.06));
					tp.particle.setParticleSpeed(nextVel.x, nextVel.y, nextVel.z);
				}
			}
		}
	}

	/**
	 * 阶段 3（满蓄维持）：沿被气流吹开的外围风洞壁（半径 >= 1.05 格）持续飘飞旋转花瓣，中心绝对清澈。
	 */
	private static void spawnOuterTunnelPetals(
			Minecraft client,
			FlowerCoreType activeCore,
			Vec3 eye,
			Vec3 forward,
			Vec3 right,
			Vec3 up,
			int usedTicks,
			RandomSource rand
	) {
		if (activeCore == null) {
			return;
		}
		ColorParticleOption petal = ColorParticleOption.create(ParticleTypes.TINTED_LEAVES, activeCore.primaryColorArgb());
		double spin = usedTicks * 0.48;

		for (int arm = 0; arm < 2; arm++) {
			double depth = 1.9 + ((usedTicks * 0.20 + arm * 1.15) % 2.4);
			double radius = 1.05 + (depth - 1.9) * 0.16;
			double angle = spin + arm * Math.PI + depth * 1.35;

			Vec3 radial = right.scale(Math.cos(angle)).add(up.scale(Math.sin(angle)));
			Vec3 tangent = right.scale(-Math.sin(angle)).add(up.scale(Math.cos(angle)));
			Vec3 pos = eye.add(forward.scale(depth)).add(radial.scale(radius));
			Vec3 vel = tangent.scale(0.14).add(forward.scale(0.09)).add(radial.scale(0.025));

			spawnTracked(client, petal, pos, vel, false);

			if ((usedTicks + arm) % 3 == 0) {
				DustColorTransitionOptions spark = new DustColorTransitionOptions(0xFFF2F6, activeCore.glowColor(), 0.52F);
				spawnTracked(client, spark, pos, vel.scale(0.75), true);
			}
		}
	}

	private static void playFullChargeWindAndChime(ClientLevel level, Player player, FlowerCoreType activeCore) {
		double x = player.getX(), y = player.getY(), z = player.getZ();
		if (activeCore != null) {
			// 清脆疾风吹散声 + 花灵紫水晶共鸣 + 满蓄锁定轻音
			level.playLocalSound(x, y, z, SoundEvents.WIND_CHARGE_THROW, SoundSource.PLAYERS, 0.95F, 1.35F, false);
			level.playLocalSound(x, y, z, SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.PLAYERS, 1.55F, 1.25F, false);
			level.playLocalSound(x, y, z, SoundEvents.EXPERIENCE_ORB_PICKUP, SoundSource.PLAYERS, 0.65F, 1.48F, false);
		} else {
			level.playLocalSound(x, y, z, SoundEvents.WIND_CHARGE_THROW, SoundSource.PLAYERS, 0.45F, 1.55F, false);
			level.playLocalSound(x, y, z, SoundEvents.EXPERIENCE_ORB_PICKUP, SoundSource.PLAYERS, 0.45F, 1.65F, false);
		}
	}

	private static void spawnTracked(
			Minecraft client,
			ParticleOptions options,
			Vec3 pos,
			Vec3 vel,
			boolean isMist
	) {
		Particle p = client.particleEngine.createParticle(options, pos.x, pos.y, pos.z, vel.x, vel.y, vel.z);
		if (p != null) {
			if (TRACKED.size() > 260) {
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

package com.floralshadow.entity;

import com.floralshadow.core.FlowerCoreType;
import com.floralshadow.effect.BleedingMobEffect;
import com.floralshadow.item.FallingBlossomBowItem;
import com.floralshadow.network.BlossomEffectPayload;
import com.floralshadow.network.ModNetworking;
import com.floralshadow.registry.ModBlocks;
import com.floralshadow.registry.ModDamageTypes;
import com.floralshadow.registry.ModEntities;
import com.floralshadow.registry.ModMobEffects;
import net.fabricmc.fabric.api.tag.convention.v2.ConventionalEntityTypeTags;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ColorParticleOption;
import net.minecraft.core.particles.DustColorTransitionOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.EntityTypeTags;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.MultifaceBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * 落芳弓专属花神箭矢实体（全五大花神核心战斗效果）：
 * - 红棘心：绕过无敌帧 3 分裂箭 + 10 秒可叠 2 层流血 + 暴击爆裂；
 * - 眠花种：5 秒催眠（Boss 1 秒、10 秒免疫）→ 2 秒混乱 + 命中方块生成 20 秒减速迷雾弹；
 * - 幽兰魄：命中友方拦截物理伤改为单体治愈与驱散（5 秒冷却）+ 亡灵真实伤害 + 敌方 30 秒赏金落花标记；
 * - 逐阳烬：露天阳光下 10 秒阳光灼烧（亡灵 +50%）+ 命中特定方块贴面附着发光地衣 / 10% 临时圣光微粒（5 秒冷却）；
 * - 枯荣咒：5 秒凋零 I + 脚下安全生成 5 秒不可破坏临时凋零玫瑰。
 */
public class BlossomArrowEntity extends AbstractArrow {
	private static final EntityDataAccessor<Integer> DATA_CORE_TYPE_ID =
			SynchedEntityData.defineId(BlossomArrowEntity.class, EntityDataSerializers.INT);
	private static final EntityDataAccessor<Boolean> DATA_REDTHORN_CRIT =
			SynchedEntityData.defineId(BlossomArrowEntity.class, EntityDataSerializers.BOOLEAN);

	// 幽兰魄单体治疗 5 秒冷却（按目标 UUID）& 逐阳烬生境转化 5 秒冷却（按方块坐标）
	private static final Map<UUID, Long> ORCHID_HEAL_COOLDOWN = new HashMap<>();
	private static final Map<Long, Long> SUN_CONVERT_COOLDOWN = new HashMap<>();

	private float computedDamage = 6.0F;
	private float chargePower = 1.0F;
	private boolean splitArrow = false;
	private boolean flameEnhanced = false;
	private int punchLevel = 0;

	public BlossomArrowEntity(EntityType<? extends BlossomArrowEntity> entityType, Level level) {
		super(entityType, level);
		this.pickup = Pickup.DISALLOWED;
	}

	public BlossomArrowEntity(
			Level level,
			LivingEntity shooter,
			ItemStack weaponStack,
			FlowerCoreType coreType
	) {
		super(ModEntities.BLOSSOM_ARROW, shooter, level, new ItemStack(Items.ARROW), weaponStack);
		this.pickup = Pickup.DISALLOWED;
		setCoreType(coreType);
	}

	@Override
	protected void defineSynchedData(SynchedEntityData.Builder builder) {
		super.defineSynchedData(builder);
		builder.define(DATA_CORE_TYPE_ID, FlowerCoreType.REDTHORN.id());
		builder.define(DATA_REDTHORN_CRIT, false);
	}

	public FlowerCoreType getCoreType() {
		return FlowerCoreType.BY_ID.apply(this.entityData.get(DATA_CORE_TYPE_ID));
	}

	public void setCoreType(FlowerCoreType type) {
		this.entityData.set(DATA_CORE_TYPE_ID, type.id());
	}

	public boolean isRedthornCrit() {
		return this.entityData.get(DATA_REDTHORN_CRIT);
	}

	public void setRedthornCrit(boolean crit) {
		this.entityData.set(DATA_REDTHORN_CRIT, crit);
		setCritArrow(crit);
	}

	public void configureCombatStats(float damage, float chargePower, boolean splitArrow, boolean flame, int punchLevel) {
		this.computedDamage = damage;
		this.chargePower = chargePower;
		this.splitArrow = splitArrow;
		this.flameEnhanced = flame;
		this.punchLevel = punchLevel;
		if (flame) {
			this.igniteForSeconds(100.0F);
		}
	}

	@Override
	public void tick() {
		super.tick();
		if (this.level().isClientSide() && !this.isInGround()) {
			spawnClientFlightTrail();
		} else if (!this.level().isClientSide() && this.isInGround() && this.tickCount > 60) {
			this.discard();
		}
	}

	private void spawnClientFlightTrail() {
		FlowerCoreType type = getCoreType();
		boolean crit = isRedthornCrit();

		double dx = this.getX() - this.xo;
		double dy = this.getY() - this.yo;
		double dz = this.getZ() - this.zo;
		if (dx * dx + dy * dy + dz * dz < 1.0E-4) {
			Vec3 vel = this.getDeltaMovement();
			dx = vel.x;
			dy = vel.y;
			dz = vel.z;
		}

		// 构建垂直于弹道方向的正交基，供 5 种核心渲染截然不同的弹道几何轨迹
		Vec3 fwd = new Vec3(dx, dy, dz);
		double len = fwd.length();
		Vec3 dir = len > 1.0E-4 ? fwd.scale(1.0 / len) : new Vec3(0.0, 0.0, 1.0);
		Vec3 worldUp = Math.abs(dir.y) > 0.96 ? new Vec3(1.0, 0.0, 0.0) : new Vec3(0.0, 1.0, 0.0);
		Vec3 right = dir.cross(worldUp).normalize();
		Vec3 up = right.cross(dir).normalize();

		switch (type) {
			case REDTHORN -> {
				// 1. 红棘心：双股高速螺旋血红玫瑰丝带 + 纷飞红花瓣（暴击加星芒）
				DustColorTransitionOptions ribbon = new DustColorTransitionOptions(
						crit ? 0xFFF0F4 : type.glowColor(), type.primaryColor(), crit ? 1.65F : 1.30F);
				ColorParticleOption petal = ColorParticleOption.create(ParticleTypes.TINTED_LEAVES, type.primaryColorArgb());
				int steps = crit ? 12 : 9;
				for (int i = 0; i < steps; i++) {
					double t = i / (double) steps;
					double angle = (this.tickCount + t) * 1.65;
					double r = crit ? 0.16 : 0.11;
					double bx = this.getX() - dx * t;
					double by = this.getY() - dy * t;
					double bz = this.getZ() - dz * t;
					Vec3 off = right.scale(Math.cos(angle) * r).add(up.scale(Math.sin(angle) * r));
					this.level().addParticle(ribbon, bx + off.x, by + off.y, bz + off.z, 0.0, 0.004, 0.0);
					if (crit) {
						this.level().addParticle(ribbon, bx - off.x, by - off.y, bz - off.z, 0.0, 0.004, 0.0);
					}
					if (i % 3 == 0) {
						this.level().addParticle(petal, bx, by, bz,
								(this.random.nextDouble() - 0.5) * 0.06, -0.015, (this.random.nextDouble() - 0.5) * 0.06);
					}
				}
				if (crit) {
					this.level().addParticle(ParticleTypes.END_ROD, this.getX(), this.getY(), this.getZ(), 0.0, 0.0, 0.0);
				}
			}
			case SLUMBER -> {
				// 2. 眠花种：梦幻左右摇曳的「S 型正弦波浪紫梦飘带」+ 魔幻星屑 + 轻盈紫粉双色花瓣点缀
				DustColorTransitionOptions wave = new DustColorTransitionOptions(0xE8B8FF, type.primaryColor(), 1.15F);
				ColorParticleOption purplePetal = ColorParticleOption.create(ParticleTypes.TINTED_LEAVES, type.primaryColorArgb());
				ColorParticleOption pinkPetal = ColorParticleOption.create(ParticleTypes.TINTED_LEAVES, 0xFFF2B6FF);
				for (int i = 0; i < 8; i++) {
					double t = i / 8.0;
					double sway = Math.sin((this.tickCount - t) * 1.15) * 0.24;
					double bx = this.getX() - dx * t + right.x * sway;
					double by = this.getY() - dy * t + right.y * sway;
					double bz = this.getZ() - dz * t + right.z * sway;
					this.level().addParticle(wave, bx, by, bz, 0.0, 0.012, 0.0);
					if (i % 4 == 0) {
						this.level().addParticle(ParticleTypes.WITCH, bx, by, bz, 0.0, 0.02, 0.0);
						ColorParticleOption petal = ((this.tickCount + i) % 8 == 0) ? pinkPetal : purplePetal;
						this.level().addParticle(petal, bx, by, bz,
								(this.random.nextDouble() - 0.5) * 0.045, -0.01, (this.random.nextDouble() - 0.5) * 0.045);
					}
				}
			}
			case ORCHID -> {
				// 3. 幽兰魄：零烟雾的「清澈上浮流萤星廊」——冰蓝萤火、纤细水光点 + 轻扬冰青霜白兰瓣点缀
				DustColorTransitionOptions glowRibbon = new DustColorTransitionOptions(0xF0FDFF, type.primaryColor(), 0.72F);
				ColorParticleOption cyanPetal = ColorParticleOption.create(ParticleTypes.TINTED_LEAVES, type.primaryColorArgb());
				ColorParticleOption whitePetal = ColorParticleOption.create(ParticleTypes.TINTED_LEAVES, 0xFFE6FCFF);
				for (int i = 0; i < 6; i++) {
					double t = i / 6.0;
					double bx = this.getX() - dx * t;
					double by = this.getY() - dy * t;
					double bz = this.getZ() - dz * t;
					this.level().addParticle(glowRibbon, bx, by, bz, 0.0, 0.02, 0.0);
					if (i % 2 == 0) {
						this.level().addParticle(ParticleTypes.GLOW,
								bx + (this.random.nextDouble() - 0.5) * 0.22,
								by + (this.random.nextDouble() - 0.5) * 0.22,
								bz + (this.random.nextDouble() - 0.5) * 0.22,
								(this.random.nextDouble() - 0.5) * 0.02, 0.045, (this.random.nextDouble() - 0.5) * 0.02);
					}
					if (i % 3 == 0) {
						ColorParticleOption petal = ((this.tickCount + i) % 2 == 0) ? cyanPetal : whitePetal;
						this.level().addParticle(petal,
								bx + (this.random.nextDouble() - 0.5) * 0.14,
								by + (this.random.nextDouble() - 0.5) * 0.14,
								bz + (this.random.nextDouble() - 0.5) * 0.14,
								(this.random.nextDouble() - 0.5) * 0.04, 0.012, (this.random.nextDouble() - 0.5) * 0.04);
					}
				}
			}
			case SUN_EMBER -> {
				// 4. 逐阳烬：笔直炽烈「太阳彗星火尾」——中心白金光芯 + 四散火星 + 暖金向日葵花瓣点缀
				DustColorTransitionOptions coreBeam = new DustColorTransitionOptions(0xFFFFFF, type.primaryColor(), 1.15F);
				ColorParticleOption goldPetal = ColorParticleOption.create(ParticleTypes.TINTED_LEAVES, type.primaryColorArgb());
				ColorParticleOption paleGoldPetal = ColorParticleOption.create(ParticleTypes.TINTED_LEAVES, 0xFFFFF0A8);
				for (int i = 0; i < 10; i++) {
					double t = i / 10.0;
					double bx = this.getX() - dx * t;
					double by = this.getY() - dy * t;
					double bz = this.getZ() - dz * t;
					this.level().addParticle(coreBeam, bx, by, bz, 0.0, 0.0, 0.0);
					if (i % 3 == 0) {
						this.level().addParticle(ParticleTypes.SMALL_FLAME, bx, by, bz,
								(this.random.nextDouble() - 0.5) * 0.07,
								(this.random.nextDouble() - 0.5) * 0.07,
								(this.random.nextDouble() - 0.5) * 0.07);
					}
					if (i % 5 == 0) {
						ColorParticleOption petal = ((this.tickCount + i) % 2 == 0) ? goldPetal : paleGoldPetal;
						this.level().addParticle(petal, bx, by, bz,
								(this.random.nextDouble() - 0.5) * 0.055, -0.008, (this.random.nextDouble() - 0.5) * 0.055);
					}
				}
				this.level().addParticle(ParticleTypes.END_ROD, this.getX(), this.getY(), this.getZ(), 0.0, 0.0, 0.0);
			}
			case WITHER_CURSE -> {
				// 5. 枯荣咒：漆黑怨烟与跃动的青色灵魂火（SOUL_FIRE_FLAME）双股交织疾驰 + 深紫凋零枯瓣点缀
				DustColorTransitionOptions darkStrand = new DustColorTransitionOptions(type.glowColor(), 0x160D1C, 1.35F);
				ColorParticleOption deepPetal = ColorParticleOption.create(ParticleTypes.TINTED_LEAVES, 0xFF42195E);
				ColorParticleOption violetPetal = ColorParticleOption.create(ParticleTypes.TINTED_LEAVES, 0xFF000000 | type.glowColor());
				for (int i = 0; i < 8; i++) {
					double t = i / 8.0;
					double bx = this.getX() - dx * t;
					double by = this.getY() - dy * t;
					double bz = this.getZ() - dz * t;
					this.level().addParticle(darkStrand, bx, by, bz, 0.0, 0.008, 0.0);
					if (i % 3 == 0) {
						this.level().addParticle(ParticleTypes.SMOKE, bx, by, bz, 0.0, 0.015, 0.0);
					}
					if (i % 4 == 0) {
						this.level().addParticle(ParticleTypes.SOUL_FIRE_FLAME,
								bx + (this.random.nextDouble() - 0.5) * 0.14,
								by + (this.random.nextDouble() - 0.5) * 0.14,
								bz + (this.random.nextDouble() - 0.5) * 0.14,
								0.0, 0.02, 0.0);
						ColorParticleOption petal = ((this.tickCount + i) % 8 == 0) ? violetPetal : deepPetal;
						this.level().addParticle(petal, bx, by, bz,
								(this.random.nextDouble() - 0.5) * 0.05, -0.02, (this.random.nextDouble() - 0.5) * 0.05);
					}
				}
			}
		}
	}

	@Override
	protected void onHitEntity(EntityHitResult result) {
		Entity target = result.getEntity();
		Entity owner = this.getOwner();

		if (!(this.level() instanceof ServerLevel serverLevel)) {
			return;
		}
		if (target == owner && this.tickCount < 5) {
			return;
		}

		FlowerCoreType coreType = getCoreType();

		// 幽兰魄友方保护：拦截并完全跳过物理箭矢伤害与击退，转为治疗 + 驱散负面状态！
		if (coreType == FlowerCoreType.ORCHID
				&& target instanceof LivingEntity livingTarget
				&& FallingBlossomBowItem.isAlly(owner, livingTarget)) {
			handleOrchidAllyHeal(serverLevel, livingTarget, result.getLocation());
			this.discard();
			return;
		}

		float finalDamage = Math.max(1.0F, this.computedDamage);
		DamageSource source = serverLevel.damageSources().source(
				ModDamageTypes.BLOSSOM_ARROW,
				this,
				owner != null ? owner : this
		);

		if (this.flameEnhanced) {
			target.igniteForSeconds(5.0F);
		}

		boolean hurt = target.hurtServer(serverLevel, source, finalDamage);
		if (hurt) {
			if (target instanceof LivingEntity livingTarget) {
				if (this.punchLevel > 0) {
					Vec3 horiz = this.getDeltaMovement().multiply(1.0, 0.0, 1.0);
					if (horiz.lengthSqr() > 1.0E-5) {
						Vec3 push = horiz.normalize().scale(this.punchLevel * 0.6);
						livingTarget.push(push.x, 0.1, push.z);
					}
				}

				applyCoreEntityHitEffect(serverLevel, coreType, livingTarget, owner);
				this.doPostHurtEffects(livingTarget);
			}

			BlossomEffectPayload.EffectKind effectKind = isRedthornCrit()
					? BlossomEffectPayload.EffectKind.ARROW_CRIT_HIT
					: BlossomEffectPayload.EffectKind.ARROW_HIT;
			ModNetworking.broadcastEffect(serverLevel, effectKind, coreType, result.getLocation());

			this.playSound(
					isRedthornCrit() ? SoundEvents.PLAYER_ATTACK_CRIT : SoundEvents.ARROW_HIT,
					1.0F,
					isRedthornCrit() ? 1.25F : (1.1F + this.random.nextFloat() * 0.2F)
			);
		}

		this.discard();
	}

	private void handleOrchidAllyHeal(ServerLevel level, LivingEntity ally, Vec3 hitPos) {
		long now = level.getGameTime();
		long readyAt = ORCHID_HEAL_COOLDOWN.getOrDefault(ally.getUUID(), 0L);
		if (now >= readyAt) {
			ORCHID_HEAL_COOLDOWN.put(ally.getUUID(), now + 100L); // 5 秒冷却
			float healAmount = Math.max(1.0F, 5.0F * this.chargePower);
			ally.heal(healAmount);

			// 驱散全部负面状态
			List<MobEffectInstance> active = new ArrayList<>(ally.getActiveEffects());
			for (MobEffectInstance inst : active) {
				if (inst.getEffect().value().getCategory() == MobEffectCategory.HARMFUL) {
					ally.removeEffect(inst.getEffect());
				}
			}

			this.playSound(SoundEvents.AMETHYST_BLOCK_CHIME, 1.1F, 1.4F);
			ModNetworking.broadcastEffect(level, BlossomEffectPayload.EffectKind.ORCHID_ALLY_HEAL, FlowerCoreType.ORCHID, ally.position());
		} else {
			this.playSound(SoundEvents.AMETHYST_BLOCK_STEP, 0.6F, 1.2F);
		}
	}

	private void applyCoreEntityHitEffect(ServerLevel level, FlowerCoreType coreType, LivingEntity target, Entity owner) {
		boolean isBoss = target.is(ConventionalEntityTypeTags.BOSSES);
		switch (coreType) {
			case REDTHORN -> {
				MobEffectInstance existing = target.getEffect(ModMobEffects.BLEEDING);
				int nextAmp = existing == null ? 0 : Math.min(1, existing.getAmplifier() + 1);
				target.addEffect(new MobEffectInstance(ModMobEffects.BLEEDING, 200, nextAmp, false, true, true), owner);
				if (owner != null) {
					BleedingMobEffect.recordAttacker(target, owner.getUUID(), level.getGameTime());
				}
			}
			case SLUMBER -> {
				if (!target.hasEffect(ModMobEffects.SLEEP_IMMUNITY)) {
					int sleepTicks = isBoss ? 20 : 100; // Boss 1 秒打断，普通生物 5 秒催眠
					target.addEffect(new MobEffectInstance(ModMobEffects.SLEEP, sleepTicks, 0, false, true, true), owner);
					// 催眠期 + 10 秒免疫期
					target.addEffect(new MobEffectInstance(ModMobEffects.SLEEP_IMMUNITY, sleepTicks + 200, 0, false, false, true), owner);
				}
			}
			case ORCHID -> {
				// 命中亡灵造成等量真实伤害（至多 5 点）并降下圣洁月光净化光柱！
				if (target.is(EntityTypeTags.UNDEAD)) {
					float purifyDmg = Math.max(1.0F, 5.0F * this.chargePower);
					DamageSource purify = level.damageSources().source(ModDamageTypes.ORCHID_PURIFY, this, owner != null ? owner : this);
					target.hurtServer(level, purify, purifyDmg);
					ModNetworking.broadcastEffect(level, BlossomEffectPayload.EffectKind.ORCHID_UNDEAD_PURIFY, FlowerCoreType.ORCHID, target.position());
				}
				// 敌方施加 30 秒赏金标记（Boss 免疫）
				if (!isBoss) {
					target.addEffect(new MobEffectInstance(ModMobEffects.BOUNTY_MARK, 600, 0, false, true, true), owner);
				}
			}
			case SUN_EMBER -> {
				// 阳光下（露天且天空光照 > 12）附加 10 秒阳光灼烧
				if (FallingBlossomBowItem.isInSunlight(level, target.blockPosition())) {
					target.addEffect(new MobEffectInstance(ModMobEffects.SUNBURN, 200, 0, false, true, true), owner);
				}
			}
			case WITHER_CURSE -> {
				// 5 秒凋零 I（Boss 减半 2.5 秒）
				int witherTicks = isBoss ? 50 : 100;
				target.addEffect(new MobEffectInstance(MobEffects.WITHER, witherTicks, 0, false, true, true), owner);

				// 死亡之花：仅在目标脚下为空气或可替换杂草时生成 5 秒不可破坏临时凋零玫瑰（防拆红石/箱子）
				BlockPos feetPos = target.blockPosition();
				BlockState feetState = level.getBlockState(feetPos);
				if (feetState.isAir() || feetState.is(Blocks.SHORT_GRASS) || feetState.is(Blocks.TALL_GRASS)) {
					level.setBlock(feetPos, ModBlocks.TEMPORARY_WITHER_ROSE.defaultBlockState(), 3);
				}
			}
		}
	}

	@Override
	protected void onHitBlock(BlockHitResult result) {
		super.onHitBlock(result);
		if (!(this.level() instanceof ServerLevel serverLevel)) {
			return;
		}
		FlowerCoreType coreType = getCoreType();

		// 眠花种命中方块：生成半径 3 格、持续 20 秒的紫色减速迷雾弹，并播放精确 3 格边界冲击环
		if (coreType == FlowerCoreType.SLUMBER) {
			Vec3 loc = result.getLocation();
			UUID ownerId = this.getOwner() != null ? this.getOwner().getUUID() : null;
			BlossomMistCloudEntity mist = new BlossomMistCloudEntity(serverLevel, loc.x, loc.y, loc.z, ownerId);
			serverLevel.addFreshEntity(mist);
			ModNetworking.broadcastEffect(serverLevel, BlossomEffectPayload.EffectKind.SLUMBER_MIST_RING, FlowerCoreType.SLUMBER, loc);
			this.playSound(SoundEvents.SPLASH_POTION_BREAK, 0.85F, 1.15F);
			this.discard();
			return;
		} else if (coreType == FlowerCoreType.SUN_EMBER) {
			// 逐阳烬「生境转化（防拆家版）」：命中石头/花岗岩/泥土/草方块时，在相邻空气表面附着发光地衣或 10% 临时圣光微粒
			if (handleSunEmberHabitatConvert(serverLevel, result)) {
				ModNetworking.broadcastEffect(serverLevel, BlossomEffectPayload.EffectKind.SUN_HABITAT_BLOOM, FlowerCoreType.SUN_EMBER, result.getLocation());
				return;
			}
		}

		ModNetworking.broadcastEffect(serverLevel, BlossomEffectPayload.EffectKind.ARROW_HIT, coreType, result.getLocation());
	}

	private boolean handleSunEmberHabitatConvert(ServerLevel level, BlockHitResult result) {
		BlockPos hitPos = result.getBlockPos();
		BlockState hitState = level.getBlockState(hitPos);
		if (!hitState.is(Blocks.STONE)
				&& !hitState.is(Blocks.GRANITE)
				&& !hitState.is(Blocks.DIRT)
				&& !hitState.is(Blocks.GRASS_BLOCK)) {
			return false;
		}

		long posKey = hitPos.asLong();
		long now = level.getGameTime();
		if (now < SUN_CONVERT_COOLDOWN.getOrDefault(posKey, 0L)) {
			return false;
		}
		SUN_CONVERT_COOLDOWN.put(posKey, now + 100L); // 同位置 5 秒冷却

		Direction hitFace = result.getDirection();
		BlockPos attachPos = hitPos.relative(hitFace);
		BlockState attachState = level.getBlockState(attachPos);

		// 10% 概率在相邻空气生成 30 秒临时圣光微粒（照明且不拆家、不刷萤石）
		if (attachState.isAir() && level.getRandom().nextFloat() < 0.10F) {
			level.setBlock(attachPos, ModBlocks.TEMPORARY_SUNLIGHT_ORB.defaultBlockState(), 3);
			return true;
		}

		// 90% 概率在相邻空气面附着生长发光地衣（若已有发光地衣则叠加该面）
		BooleanProperty faceProp = MultifaceBlock.getFaceProperty(hitFace.getOpposite());
		if (attachState.isAir()) {
			level.setBlock(attachPos, Blocks.GLOW_LICHEN.defaultBlockState().setValue(faceProp, true), 3);
			return true;
		} else if (attachState.is(Blocks.GLOW_LICHEN) && !attachState.getValue(faceProp)) {
			level.setBlock(attachPos, attachState.setValue(faceProp, true), 3);
			return true;
		}
		return false;
	}

	@Override
	protected ItemStack getDefaultPickupItem() {
		return new ItemStack(Items.ARROW);
	}

	@Override
	protected void addAdditionalSaveData(ValueOutput output) {
		super.addAdditionalSaveData(output);
		output.putInt("CoreType", getCoreType().id());
		output.putBoolean("RedthornCrit", isRedthornCrit());
		output.putFloat("ComputedDamage", this.computedDamage);
		output.putFloat("ChargePower", this.chargePower);
		output.putBoolean("SplitArrow", this.splitArrow);
		output.putBoolean("FlameEnhanced", this.flameEnhanced);
		output.putInt("PunchLevel", this.punchLevel);
	}

	@Override
	protected void readAdditionalSaveData(ValueInput input) {
		super.readAdditionalSaveData(input);
		setCoreType(FlowerCoreType.BY_ID.apply(input.getIntOr("CoreType", FlowerCoreType.REDTHORN.id())));
		setRedthornCrit(input.getBooleanOr("RedthornCrit", false));
		this.computedDamage = input.getFloatOr("ComputedDamage", 6.0F);
		this.chargePower = input.getFloatOr("ChargePower", 1.0F);
		this.splitArrow = input.getBooleanOr("SplitArrow", false);
		this.flameEnhanced = input.getBooleanOr("FlameEnhanced", false);
		this.punchLevel = input.getIntOr("PunchLevel", 0);
	}

	public void shootWithYawOffset(LivingEntity shooter, float yawOffsetDeg, float speed, float inaccuracy) {
		float pitch = shooter.getXRot();
		float yaw = shooter.getYRot() + yawOffsetDeg;
		float x = -Mth.sin(yaw * Mth.DEG_TO_RAD) * Mth.cos(pitch * Mth.DEG_TO_RAD);
		float y = -Mth.sin(pitch * Mth.DEG_TO_RAD);
		float z = Mth.cos(yaw * Mth.DEG_TO_RAD) * Mth.cos(pitch * Mth.DEG_TO_RAD);
		this.shoot(x, y, z, speed, inaccuracy);
		Vec3 shooterVel = shooter.getKnownMovement();
		this.setDeltaMovement(this.getDeltaMovement().add(shooterVel.x, shooter.onGround() ? 0.0 : shooterVel.y, shooterVel.z));
	}
}

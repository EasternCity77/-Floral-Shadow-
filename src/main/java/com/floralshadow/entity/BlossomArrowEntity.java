package com.floralshadow.entity;

import com.floralshadow.core.FlowerCoreType;
import com.floralshadow.effect.BleedingMobEffect;
import com.floralshadow.network.BlossomEffectPayload;
import com.floralshadow.network.ModNetworking;
import com.floralshadow.registry.ModDamageTypes;
import com.floralshadow.registry.ModEntities;
import com.floralshadow.registry.ModMobEffects;
import net.minecraft.core.particles.ColorParticleOption;
import net.minecraft.core.particles.DustColorTransitionOptions;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;

/**
 * 落芳弓专属花神箭矢实体：
 * - 同步核心类型与暴击状态，客户端实时渲染对应花尘拖尾与花瓣轨迹；
 * - 命中时使用绕过无敌帧的自定义 DamageType（floral_shadow:blossom_arrow），确保红棘心 3 支分裂箭贴脸/打 Boss 全部结算；
 * - 命中后通过 S2C 特效包广播花瓣爆裂与暴击特效。
 */
public class BlossomArrowEntity extends AbstractArrow {
	private static final EntityDataAccessor<Integer> DATA_CORE_TYPE_ID =
			SynchedEntityData.defineId(BlossomArrowEntity.class, EntityDataSerializers.INT);
	private static final EntityDataAccessor<Boolean> DATA_REDTHORN_CRIT =
			SynchedEntityData.defineId(BlossomArrowEntity.class, EntityDataSerializers.BOOLEAN);

	private float computedDamage = 6.0F;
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

	public void configureCombatStats(float damage, boolean splitArrow, boolean flame, int punchLevel) {
		this.computedDamage = damage;
		this.splitArrow = splitArrow;
		this.flameEnhanced = flame;
		this.punchLevel = punchLevel;
		if (flame) {
			this.igniteForSeconds(100.0F);
		}
	}

	public boolean isSplitArrow() {
		return this.splitArrow;
	}

	@Override
	public void tick() {
		super.tick();
		if (this.level().isClientSide() && !this.isInGround()) {
			spawnClientFlightTrail();
		} else if (!this.level().isClientSide() && this.isInGround() && this.tickCount > 60) {
			// 花尘凝聚的箭矢落地 3 秒后自动化尘消散，避免堆积实体
			this.discard();
		}
	}

	private void spawnClientFlightTrail() {
		FlowerCoreType type = getCoreType();
		boolean crit = isRedthornCrit();

		// 沿上一帧位置 (xo, yo, zo) 到当前位置高密度线性插值，并加入螺旋漂移形成丝带状花尘拖尾
		double dx = this.getX() - this.xo;
		double dy = this.getY() - this.yo;
		double dz = this.getZ() - this.zo;

		// 首帧 xo 可能尚未拉开距离，兜底使用速度矢量反向铺设起手尾迹
		if (dx * dx + dy * dy + dz * dz < 1.0E-4) {
			Vec3 vel = this.getDeltaMovement();
			dx = vel.x;
			dy = vel.y;
			dz = vel.z;
		}

		DustColorTransitionOptions ribbonDust = new DustColorTransitionOptions(
				crit ? 0xFFF0F4 : type.glowColor(),
				type.primaryColor(),
				crit ? 1.65F : 1.35F
		);
		ColorParticleOption petal = ColorParticleOption.create(ParticleTypes.TINTED_LEAVES, type.primaryColorArgb());

		int steps = crit ? 14 : 10;
		for (int i = 0; i < steps; i++) {
			double t = i / (double) steps;
			double spiralAngle = (this.tickCount + t) * 1.45;
			double spiralRadius = crit ? 0.14 : 0.09;
			double px = this.getX() - dx * t + Math.cos(spiralAngle) * spiralRadius;
			double py = this.getY() - dy * t + Math.sin(spiralAngle) * spiralRadius;
			double pz = this.getZ() - dz * t + Math.sin(spiralAngle + 1.57) * spiralRadius;
			this.level().addParticle(ribbonDust, px, py, pz, 0.0, 0.005, 0.0);

			if (i % 3 == 0) {
				this.level().addParticle(
						petal,
						this.getX() - dx * t,
						this.getY() - dy * t,
						this.getZ() - dz * t,
						(this.random.nextDouble() - 0.5) * 0.06,
						-0.015 + (this.random.nextDouble() - 0.5) * 0.03,
						(this.random.nextDouble() - 0.5) * 0.06
				);
			}
		}

		// 暴击箭矢附带明亮的星芒尾羽粒子
		if (crit) {
			this.level().addParticle(
					ParticleTypes.END_ROD,
					this.getX(),
					this.getY(),
					this.getZ(),
					(this.random.nextDouble() - 0.5) * 0.05,
					(this.random.nextDouble() - 0.5) * 0.05,
					(this.random.nextDouble() - 0.5) * 0.05
			);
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
		float finalDamage = Math.max(1.0F, this.computedDamage);

		// 使用绕过无敌帧冷却的自定义弹射物伤害，确保红棘心 3 支分裂箭全部命中结算
		DamageSource source = serverLevel.damageSources().source(ModDamageTypes.BLOSSOM_ARROW, this, owner != null ? owner : this);

		if (this.flameEnhanced) {
			target.igniteForSeconds(5.0F);
		}

		boolean hurt = target.hurtServer(serverLevel, source, finalDamage);
		if (hurt) {
			if (target instanceof LivingEntity livingTarget) {
				// 冲击附魔击退
				if (this.punchLevel > 0) {
					Vec3 horiz = this.getDeltaMovement().multiply(1.0, 0.0, 1.0);
					if (horiz.lengthSqr() > 1.0E-5) {
						Vec3 push = horiz.normalize().scale(this.punchLevel * 0.6);
						livingTarget.push(push.x, 0.1, push.z);
					}
				}

				// 应用红棘心流血（10 秒，最高叠加 2 层）
				if (coreType == FlowerCoreType.REDTHORN) {
					applyRedthornBleeding(serverLevel, livingTarget, owner);
				}

				this.doPostHurtEffects(livingTarget);
			}

			// 广播命中/暴击红花瓣爆裂特效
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

	private void applyRedthornBleeding(ServerLevel level, LivingEntity target, Entity owner) {
		MobEffectInstance existing = target.getEffect(ModMobEffects.BLEEDING);
		// 最高叠加 2 层（amplifier 0 = 1 层，amplifier 1 = 2 层）
		int nextAmplifier = existing == null ? 0 : Math.min(1, existing.getAmplifier() + 1);
		target.addEffect(new MobEffectInstance(ModMobEffects.BLEEDING, 200, nextAmplifier, false, true, true), owner);

		if (owner != null) {
			BleedingMobEffect.recordAttacker(target, owner.getUUID(), level.getGameTime());
		}
	}

	@Override
	protected void onHitBlock(BlockHitResult result) {
		super.onHitBlock(result);
		if (this.level() instanceof ServerLevel serverLevel) {
			ModNetworking.broadcastEffect(
					serverLevel,
					BlossomEffectPayload.EffectKind.ARROW_HIT,
					getCoreType(),
					result.getLocation()
			);
		}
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
		this.splitArrow = input.getBooleanOr("SplitArrow", false);
		this.flameEnhanced = input.getBooleanOr("FlameEnhanced", false);
		this.punchLevel = input.getIntOr("PunchLevel", 0);
	}

	/**
	 * 以偏航角增量发射（用于红棘心满蓄 3 支扇形分裂箭）。
	 */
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

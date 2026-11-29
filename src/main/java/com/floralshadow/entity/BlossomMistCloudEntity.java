package com.floralshadow.entity;

import com.floralshadow.core.FlowerCoreType;
import com.floralshadow.registry.ModEntities;
import net.minecraft.core.particles.ColorParticleOption;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.AABB;

import java.util.UUID;

/**
 * 眠花种「迷雾弹」区域实体：
 * - 箭矢命中方块时生成，半径 3 格，持续 20 秒（400 tick）；
 * - 区域内敌对/其他生物减速 50%（缓慢 III）；
 * - 迷雾贴近地面飘散，呈现梦幻紫色花雾，不遮挡玩家视线。
 */
public class BlossomMistCloudEntity extends Entity {
	public static final double RADIUS = 3.0;
	public static final int DURATION_TICKS = 400; // 20 秒
	private static final DustParticleOptions MIST_DUST = new DustParticleOptions(FlowerCoreType.SLUMBER.primaryColor(), 1.15F);

	private UUID ownerUuid;
	private int remainingTicks = DURATION_TICKS;

	public BlossomMistCloudEntity(EntityType<? extends BlossomMistCloudEntity> entityType, Level level) {
		super(entityType, level);
		this.noPhysics = true;
	}

	public BlossomMistCloudEntity(Level level, double x, double y, double z, UUID ownerUuid) {
		this(ModEntities.BLOSSOM_MIST, level);
		this.setPos(x, y, z);
		this.ownerUuid = ownerUuid;
	}

	@Override
	protected void defineSynchedData(SynchedEntityData.Builder builder) {
		// 无需额外同步字段
	}

	@Override
	public void tick() {
		super.tick();
		if (this.level().isClientSide()) {
			spawnLowMistParticles();
			return;
		}

		this.remainingTicks--;
		if (this.remainingTicks <= 0) {
			this.discard();
			return;
		}

		// 每 10 tick 给半径 3 格内的生物施加减速 50%（缓慢 III，不减速射手本人）
		if (this.remainingTicks % 10 == 0 && this.level() instanceof ServerLevel serverLevel) {
			AABB area = new AABB(
					this.getX() - RADIUS, this.getY() - 0.5, this.getZ() - RADIUS,
					this.getX() + RADIUS, this.getY() + 2.5, this.getZ() + RADIUS
			);
			for (LivingEntity target : serverLevel.getEntitiesOfClass(LivingEntity.class, area, LivingEntity::isAlive)) {
				if (this.ownerUuid != null && this.ownerUuid.equals(target.getUUID())) {
					continue;
				}
				if (target.distanceToSqr(this) <= RADIUS * RADIUS) {
					target.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 25, 2, true, true, true));
				}
			}
		}
	}

	private void spawnLowMistParticles() {
		// 保持在脚踝至膝盖高度飘动，既能清晰看清 3 格范围又不阻挡视线
		for (int i = 0; i < 4; i++) {
			double angle = this.random.nextDouble() * Math.PI * 2.0;
			double r = Math.sqrt(this.random.nextDouble()) * RADIUS;
			double px = this.getX() + Math.cos(angle) * r;
			double py = this.getY() + 0.12 + this.random.nextDouble() * 0.55;
			double pz = this.getZ() + Math.sin(angle) * r;
			this.level().addParticle(MIST_DUST, px, py, pz, 0.0, 0.01, 0.0);
		}
		if (this.tickCount % 3 == 0) {
			double angle = this.random.nextDouble() * Math.PI * 2.0;
			double r = this.random.nextDouble() * RADIUS;
			ColorParticleOption petal = ColorParticleOption.create(
					ParticleTypes.TINTED_LEAVES,
					FlowerCoreType.SLUMBER.primaryColorArgb()
			);
			this.level().addParticle(
					petal,
					this.getX() + Math.cos(angle) * r,
					this.getY() + 0.65,
					this.getZ() + Math.sin(angle) * r,
					0.0, -0.015, 0.0
			);
		}
	}

	@Override
	public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
		return false;
	}

	@Override
	protected void readAdditionalSaveData(ValueInput input) {
		this.remainingTicks = input.getIntOr("RemainingTicks", DURATION_TICKS);
		input.getString("OwnerUuid").ifPresent(s -> {
			try {
				this.ownerUuid = UUID.fromString(s);
			} catch (IllegalArgumentException ignored) {}
		});
	}

	@Override
	protected void addAdditionalSaveData(ValueOutput output) {
		output.putInt("RemainingTicks", this.remainingTicks);
		if (this.ownerUuid != null) {
			output.putString("OwnerUuid", this.ownerUuid.toString());
		}
	}
}

package com.floralshadow.entity;

import com.floralshadow.core.FlowerCoreType;
import com.floralshadow.network.BlossomEffectPayload;
import com.floralshadow.network.ModNetworking;
import com.floralshadow.registry.ModEntities;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.OwnableEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.monster.zombie.Zombie;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * 枯荣咒「亡者复苏」召唤的专属友方小僵尸：
 * - 绑定主人 UUID，绝不攻击主人、队友或主人驯服的宠物，主动攻击周边敌对怪物；
 * - 免疫阳光自燃、不水下转化、死亡不掉落任何装备与经验（防刷装刷经验）；
 * - 随机穿戴外观装备，持续 30 秒（600 tick）后化作黑烟消散；
 * - 每位玩家最多同时存在 2 只，超限时自动消散最早召唤的那一只。
 */
public class SummonedMinionEntity extends Zombie {
	public static final int LIFETIME_TICKS = 600; // 30 秒
	public static final int MAX_PER_OWNER = 2;

	private static final Map<UUID, List<SummonedMinionEntity>> ACTIVE_BY_OWNER = new HashMap<>();

	private UUID ownerUuid;
	private int remainingTicks = LIFETIME_TICKS;

	public SummonedMinionEntity(EntityType<? extends Zombie> entityType, Level level) {
		super(entityType, level);
		this.setBaby(true);
		this.xpReward = 0;
	}

	public static SummonedMinionEntity spawnForOwner(ServerLevel level, Player owner, double x, double y, double z) {
		// 维护单玩家最多 2 只上限，超限时顶掉最早的一只
		List<SummonedMinionEntity> list = ACTIVE_BY_OWNER.computeIfAbsent(owner.getUUID(), k -> new ArrayList<>());
		list.removeIf(e -> e == null || !e.isAlive());
		while (list.size() >= MAX_PER_OWNER) {
			SummonedMinionEntity oldest = list.removeFirst();
			oldest.vanishInSmoke(level);
		}

		SummonedMinionEntity minion = new SummonedMinionEntity(ModEntities.SUMMONED_MINION, level);
		minion.setPos(x, y, z);
		minion.ownerUuid = owner.getUUID();
		minion.setBaby(true);
		minion.equipRandomCosmeticGear();
		level.addFreshEntity(minion);
		list.add(minion);

		// 在地面绘出暗紫 + 灵魂青「亡灵召唤法阵」并伴随灵魂破土音效！
		ModNetworking.broadcastEffect(
				level,
				BlossomEffectPayload.EffectKind.WITHER_SUMMON_CIRCLE,
				FlowerCoreType.WITHER_CURSE,
				new Vec3(x, y, z)
		);
		level.playSound(null, x, y, z, SoundEvents.SOUL_ESCAPE, SoundSource.PLAYERS, 1.2F, 0.85F);
		return minion;
	}

	public static AttributeSupplier.Builder createMinionAttributes() {
		return Zombie.createAttributes()
				.add(Attributes.MAX_HEALTH, 16.0)
				.add(Attributes.MOVEMENT_SPEED, 0.32)
				.add(Attributes.ATTACK_DAMAGE, 4.0)
				.add(Attributes.FOLLOW_RANGE, 24.0);
	}

	private void equipRandomCosmeticGear() {
		// 随机装备且掉率强制归零
		int roll = this.random.nextInt(3);
		ItemStack weapon = switch (roll) {
			case 0 -> new ItemStack(Items.IRON_SWORD);
			case 1 -> new ItemStack(Items.STONE_SWORD);
			default -> new ItemStack(Items.IRON_AXE);
		};
		this.setItemSlot(EquipmentSlot.MAINHAND, weapon);
		this.setItemSlot(EquipmentSlot.HEAD, new ItemStack(roll == 0 ? Items.IRON_HELMET : Items.LEATHER_HELMET));
		if (this.random.nextBoolean()) {
			this.setItemSlot(EquipmentSlot.CHEST, new ItemStack(Items.LEATHER_CHESTPLATE));
		}
		for (EquipmentSlot slot : EquipmentSlot.values()) {
			this.setDropChance(slot, 0.0F);
		}
	}

	@Override
	protected void registerGoals() {
		this.goalSelector.addGoal(1, new FloatGoal(this));
		this.goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.25, true));
		this.goalSelector.addGoal(5, new WaterAvoidingRandomStrollGoal(this, 1.0));
		this.goalSelector.addGoal(6, new LookAtPlayerGoal(this, Player.class, 8.0F));
		this.goalSelector.addGoal(7, new RandomLookAroundGoal(this));

		// 仅主动锁定敌对怪物（且绝不锁定己方召唤物或主人）
		this.targetSelector.addGoal(1, new NearestAttackableTargetGoal<>(
				this,
				LivingEntity.class,
				10,
				true,
				false,
				(candidate, serverLevel) -> candidate instanceof Enemy
						&& !(candidate instanceof SummonedMinionEntity)
						&& !isOwnerOrAlly(candidate)
		));
	}

	public boolean isOwnerOrAlly(LivingEntity candidate) {
		if (candidate == null) return false;
		if (this.ownerUuid != null && this.ownerUuid.equals(candidate.getUUID())) {
			return true;
		}
		if (candidate instanceof SummonedMinionEntity other
				&& this.ownerUuid != null
				&& this.ownerUuid.equals(other.ownerUuid)) {
			return true;
		}
		if (candidate instanceof OwnableEntity ownable
				&& this.ownerUuid != null
				&& ownable.getOwner() != null
				&& this.ownerUuid.equals(ownable.getOwner().getUUID())) {
			return true;
		}
		return candidate instanceof Player;
	}

	@Override
	public boolean canAttack(LivingEntity target) {
		if (isOwnerOrAlly(target)) {
			return false;
		}
		return super.canAttack(target);
	}

	@Override
	protected boolean isSunSensitive() {
		return false; // 免疫阳光自燃
	}

	@Override
	protected boolean convertsInWater() {
		return false;
	}

	@Override
	protected int getBaseExperienceReward(ServerLevel level) {
		return 0; // 不掉落经验
	}

	@Override
	public boolean shouldDropLoot(ServerLevel level) {
		return false; // 不掉落装备/腐肉
	}

	@Override
	public void tick() {
		super.tick();
		if (this.level() instanceof ServerLevel serverLevel) {
			this.remainingTicks--;
			if (this.remainingTicks <= 0) {
				vanishInSmoke(serverLevel);
				return;
			}

			// 若主人正在战斗且自己没有目标，主动协同攻击主人最近攻击或受到攻击的敌方
			if (this.getTarget() == null && this.ownerUuid != null && this.tickCount % 10 == 0) {
				Entity ownerEnt = serverLevel.getEntity(this.ownerUuid);
				if (ownerEnt instanceof Player owner) {
					LivingEntity assist = owner.getLastHurtMob();
					if (assist == null || !assist.isAlive() || isOwnerOrAlly(assist)) {
						assist = owner.getLastHurtByMob();
					}
					if (assist != null && assist.isAlive() && !isOwnerOrAlly(assist) && assist.distanceToSqr(this) < 400.0) {
						this.setTarget(assist);
					} else if (this.distanceToSqr(owner) > 100.0) {
						this.getNavigation().moveTo(owner, 1.25);
					}
				}
			}

			if (this.tickCount % 8 == 0) {
				serverLevel.sendParticles(
						ParticleTypes.SMOKE,
						this.getX(), this.getY() + 0.6, this.getZ(),
						1, 0.2, 0.2, 0.2, 0.01
				);
			}
		}
	}

	private void vanishInSmoke(ServerLevel level) {
		level.sendParticles(ParticleTypes.LARGE_SMOKE, this.getX(), this.getY() + 0.5, this.getZ(), 10, 0.25, 0.25, 0.25, 0.02);
		this.discard();
	}

	@Override
	protected void addAdditionalSaveData(ValueOutput output) {
		super.addAdditionalSaveData(output);
		output.putInt("RemainingTicks", this.remainingTicks);
		if (this.ownerUuid != null) {
			output.putString("OwnerUuid", this.ownerUuid.toString());
		}
	}

	@Override
	protected void readAdditionalSaveData(ValueInput input) {
		super.readAdditionalSaveData(input);
		this.remainingTicks = input.getIntOr("RemainingTicks", LIFETIME_TICKS);
		input.getString("OwnerUuid").ifPresent(s -> {
			try {
				this.ownerUuid = UUID.fromString(s);
			} catch (IllegalArgumentException ignored) {}
		});
		this.setBaby(true);
	}
}

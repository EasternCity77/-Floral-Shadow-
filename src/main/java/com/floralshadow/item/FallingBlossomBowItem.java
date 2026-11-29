package com.floralshadow.item;

import com.floralshadow.core.FlowerCoreType;
import com.floralshadow.entity.BlossomArrowEntity;
import com.floralshadow.entity.SummonedMinionEntity;
import com.floralshadow.network.BlossomEffectPayload;
import com.floralshadow.network.ModNetworking;
import com.floralshadow.registry.ModDataComponents;
import com.floralshadow.util.TooltipHelper;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.particles.ColorParticleOption;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.tags.EntityTypeTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.OwnableEntity;
import net.minecraft.world.entity.animal.golem.IronGolem;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BowItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.ItemContainerContents;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.List;
import java.util.function.Consumer;

/**
 * 落芳弓 (Falling Blossom Bow) — 《花弓箭影》核心武器（M2 五大花神核心全实装版）：
 * - 400 耐久、史诗品质、完美兼容原版弓附魔；
 * - 支持全部五大核心：红棘心、眠花种、幽兰魄、逐阳烬（动态昼夜蓄力）、枯荣咒（快捷栏亡灵仇恨）；
 * - 所有视觉与蓄力状态统一封装为静态查询方法，保证客户端 HUD、风洞引擎与未来 M3 3D 渲染完全同步。
 */
public class FallingBlossomBowItem extends BowItem {
	public static final int MAX_DURABILITY = 400;
	public static final int DEFAULT_STRING_COLOR = 0xFFD2B48C;
	public static final int BASE_CHARGE_TICKS = 20;

	public FallingBlossomBowItem(Properties properties) {
		super(properties);
	}

	// ==================== 核心状态与环境辅助查询 ====================

	public static ItemStack getCoreStack(ItemStack bow) {
		ItemContainerContents contents = bow.get(ModDataComponents.BLOSSOM_CORE);
		if (contents == null) {
			return ItemStack.EMPTY;
		}
		ItemStack copy = contents.copyOne();
		return copy.getItem() instanceof BlossomCoreItem ? copy : ItemStack.EMPTY;
	}

	public static void setCoreStack(ItemStack bow, ItemStack coreStack) {
		if (coreStack == null || coreStack.isEmpty() || !(coreStack.getItem() instanceof BlossomCoreItem)) {
			bow.remove(ModDataComponents.BLOSSOM_CORE);
		} else {
			bow.set(ModDataComponents.BLOSSOM_CORE, ItemContainerContents.fromItems(List.of(coreStack.copyWithCount(1))));
		}
	}

	public static FlowerCoreType getSocketedCoreType(ItemStack bow) {
		ItemStack core = getCoreStack(bow);
		if (core.getItem() instanceof BlossomCoreItem coreItem) {
			return coreItem.getCoreType();
		}
		return null;
	}

	public static FlowerCoreType getActiveCoreType(ItemStack bow) {
		ItemStack core = getCoreStack(bow);
		if (core.getItem() instanceof BlossomCoreItem coreItem && !BlossomCoreItem.isDepleted(core)) {
			return coreItem.getCoreType();
		}
		return null;
	}

	public static boolean isCoreWithered(ItemStack bow) {
		ItemStack core = getCoreStack(bow);
		return !core.isEmpty() && BlossomCoreItem.isWithered(core);
	}

	public static boolean isCoreDepleted(ItemStack bow) {
		ItemStack core = getCoreStack(bow);
		return !core.isEmpty() && BlossomCoreItem.isDepleted(core);
	}

	public static float getCoreDurabilityRatio(ItemStack bow) {
		ItemStack core = getCoreStack(bow);
		if (core.isEmpty() || core.getMaxDamage() <= 0) {
			return 0.0F;
		}
		return (float) BlossomCoreItem.getRemainingDurability(core) / core.getMaxDamage();
	}

	/**
	 * 逐阳烬精准阳光判定：主世界白天（0..12000）+ 露天 + 天空光照 > 12（忽略雨天衰减，不受火把影响）。
	 */
	public static boolean isInSunlight(Level level, BlockPos pos) {
		if (!level.dimensionType().hasSkyLight()) {
			return false;
		}
		if (level.getBrightness(LightLayer.SKY, pos) <= 12) {
			return false;
		}
		long timeOfDay = level.getOverworldClockTime() % 24000L;
		boolean daytime = timeOfDay >= 0L && timeOfDay < 12000L;
		return daytime && level.canSeeSky(pos);
	}

	/**
	 * 计算当前满蓄所需 tick 数（逐阳烬「光合作用」：白天 +30% → 15 tick，夜晚/低光 -20% → 25 tick，雨天无影响）。
	 */
	public static int getRequiredChargeTicks(Level level, LivingEntity entity, ItemStack bow) {
		FlowerCoreType active = getActiveCoreType(bow);
		if (active == FlowerCoreType.SUN_EMBER) {
			return isInSunlight(level, entity.blockPosition()) ? 15 : 25;
		}
		return BASE_CHARGE_TICKS;
	}

	public static float getScaledPowerForTime(int chargeTicks, int requiredTicks) {
		float f = (float) chargeTicks / Math.max(1, requiredTicks);
		f = (f * f + f * 2.0F) / 3.0F;
		return Math.min(1.0F, f);
	}

	/**
	 * 幽兰魄统一「友方」判定：玩家（非敌对）、村民、铁傀儡、已驯服宠物与己方召唤小僵尸。
	 */
	public static boolean isAlly(Entity shooter, LivingEntity candidate) {
		if (candidate == null) return false;
		if (candidate == shooter) return true;
		if (candidate instanceof Player) return true;
		if (candidate instanceof Villager || candidate instanceof IronGolem) return true;
		if (candidate instanceof SummonedMinionEntity minion) {
			return shooter instanceof LivingEntity l && minion.isOwnerOrAlly(l);
		}
		if (candidate instanceof OwnableEntity ownable && ownable.getOwner() != null) {
			return shooter == null || ownable.getOwner().getUUID().equals(shooter.getUUID())
					|| ownable.getOwner() instanceof Player;
		}
		return false;
	}

	// ==================== 拉弓判定、蓄力同步与被动光效 ====================

	@Override
	public InteractionResult use(Level level, Player player, InteractionHand hand) {
		ItemStack bow = player.getItemInHand(hand);
		FlowerCoreType activeCore = getActiveCoreType(bow);

		if (activeCore == null) {
			boolean hasVanillaArrow = !player.getProjectile(bow).isEmpty();
			if (!player.hasInfiniteMaterials() && !hasVanillaArrow) {
				if (isCoreDepleted(bow) && !level.isClientSide()) {
					player.sendOverlayMessage(
							Component.translatable("message.floral_shadow.core_depleted_hint").withStyle(ChatFormatting.RED)
					);
				}
				return InteractionResult.FAIL;
			}
			player.startUsingItem(hand);
			return InteractionResult.CONSUME;
		}

		boolean hasDust = player.hasInfiniteMaterials() || BlossomPouchItem.hasFlowerDust(player, activeCore, 1);
		if (!hasDust) {
			if (!level.isClientSide()) {
				player.sendOverlayMessage(
						Component.translatable(
								"message.floral_shadow.missing_flower_dust",
								Component.translatable(activeCore.translationKeyPrefix() + ".dust_short")
						).withColor(activeCore.primaryColor())
				);
				level.playSound(null, player.getX(), player.getY(), player.getZ(),
						SoundEvents.DISPENSER_FAIL, SoundSource.PLAYERS, 0.5F, 1.3F);
			}
			return InteractionResult.FAIL;
		}

		player.startUsingItem(hand);
		return InteractionResult.CONSUME;
	}

	@Override
	public void onUseTick(Level level, LivingEntity entity, ItemStack bow, int remainingUseDuration) {
		super.onUseTick(level, entity, bow, remainingUseDuration);
		int usedTicks = this.getUseDuration(bow, entity) - remainingUseDuration;
		int requiredTicks = getRequiredChargeTicks(level, entity, bow);
		FlowerCoreType activeCore = getActiveCoreType(bow);

		// 本地射手的第一人称蓄力聚雾与满蓄气流物理吹散由客户端 BlossomVortexClientManager 驱动；
		// 服务端在满蓄瞬间同步向周边其他玩家广播音效与定向花瓣风洞特效。
		if (!level.isClientSide() && usedTicks == requiredTicks && level instanceof ServerLevel serverLevel) {
			Player excludeShooter = entity instanceof Player p ? p : null;
			if (activeCore != null) {
				switch (activeCore) {
					case REDTHORN -> {
						serverLevel.playSound(excludeShooter, entity.getX(), entity.getY(), entity.getZ(),
								SoundEvents.WIND_CHARGE_THROW, SoundSource.PLAYERS, 0.9F, 1.35F);
						serverLevel.playSound(excludeShooter, entity.getX(), entity.getY(), entity.getZ(),
								SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.PLAYERS, 1.4F, 1.25F);
					}
					case SLUMBER -> {
						serverLevel.playSound(excludeShooter, entity.getX(), entity.getY(), entity.getZ(),
								SoundEvents.NOTE_BLOCK_BELL.value(), SoundSource.PLAYERS, 1.2F, 0.78F);
						serverLevel.playSound(excludeShooter, entity.getX(), entity.getY(), entity.getZ(),
								SoundEvents.AMETHYST_BLOCK_RESONATE, SoundSource.PLAYERS, 1.15F, 0.85F);
					}
					case ORCHID -> {
						serverLevel.playSound(excludeShooter, entity.getX(), entity.getY(), entity.getZ(),
								SoundEvents.BUBBLE_POP, SoundSource.PLAYERS, 1.2F, 1.22F);
						serverLevel.playSound(excludeShooter, entity.getX(), entity.getY(), entity.getZ(),
								SoundEvents.NOTE_BLOCK_HARP.value(), SoundSource.PLAYERS, 1.15F, 1.55F);
					}
					case SUN_EMBER -> {
						serverLevel.playSound(excludeShooter, entity.getX(), entity.getY(), entity.getZ(),
								SoundEvents.FIRECHARGE_USE, SoundSource.PLAYERS, 0.65F, 1.55F);
						serverLevel.playSound(excludeShooter, entity.getX(), entity.getY(), entity.getZ(),
								SoundEvents.NOTE_BLOCK_CHIME.value(), SoundSource.PLAYERS, 1.3F, 1.48F);
					}
					case WITHER_CURSE -> {
						serverLevel.playSound(excludeShooter, entity.getX(), entity.getY(), entity.getZ(),
								SoundEvents.SOUL_ESCAPE.value(), SoundSource.PLAYERS, 1.5F, 0.72F);
						serverLevel.playSound(excludeShooter, entity.getX(), entity.getY(), entity.getZ(),
								SoundEvents.WARDEN_HEARTBEAT, SoundSource.PLAYERS, 1.1F, 0.90F);
					}
				}
				Vec3 look = entity.getLookAngle().normalize();
				ModNetworking.broadcastDirectionalEffect(
						serverLevel,
						BlossomEffectPayload.EffectKind.FULL_CHARGE,
						activeCore,
						entity.getEyePosition(),
						look
				);
			} else {
				serverLevel.playSound(excludeShooter, entity.getX(), entity.getY(), entity.getZ(),
						SoundEvents.EXPERIENCE_ORB_PICKUP, SoundSource.PLAYERS, 0.4F, 1.65F);
			}
		}
	}

	@Override
	public void inventoryTick(ItemStack bow, ServerLevel level, Entity entity, EquipmentSlot slot) {
		super.inventoryTick(bow, level, entity, slot);
		FlowerCoreType activeCore = getActiveCoreType(bow);
		if (activeCore == null) {
			return;
		}

		// 1. 手持激活核心时，闲置缓慢飘落对应花瓣粒子
		if ((slot == EquipmentSlot.MAINHAND || slot == EquipmentSlot.OFFHAND)
				&& entity instanceof LivingEntity living
				&& level.getGameTime() % 14L == 0L
				&& !living.isUsingItem()) {
			int colorArgb = isCoreWithered(bow) ? activeCore.witheredColorArgb() : activeCore.primaryColorArgb();
			ColorParticleOption petal = ColorParticleOption.create(ParticleTypes.TINTED_LEAVES, colorArgb);
			level.sendParticles(
					petal,
					living.getX(), living.getY() + living.getBbHeight() * 0.65, living.getZ(),
					1, 0.35, 0.25, 0.35, 0.01
			);
		}

		// 2. 枯荣咒负面代价：手持或位于快捷栏时，每 10 秒（200 tick）散发憎恶粒子并吸引 16 格内所有亡灵仇恨
		if (activeCore == FlowerCoreType.WITHER_CURSE
				&& entity instanceof Player player
				&& !player.isCreative()
				&& !player.isSpectator()
				&& level.getGameTime() % 200L == 0L
				&& isInHotbarOrOffhand(player, bow)) {
			level.sendParticles(
					new DustParticleOptions(FlowerCoreType.WITHER_CURSE.glowColor(), 1.2F),
					player.getX(), player.getY() + 1.0, player.getZ(),
					12, 0.5, 0.5, 0.5, 0.03
			);
			level.sendParticles(
					ParticleTypes.SMOKE,
					player.getX(), player.getY() + 1.1, player.getZ(),
					6, 0.4, 0.3, 0.4, 0.02
			);

			AABB aggroBox = player.getBoundingBox().inflate(16.0);
			for (Mob mob : level.getEntitiesOfClass(Mob.class, aggroBox, Mob::isAlive)) {
				if (mob.is(EntityTypeTags.UNDEAD) && !(mob instanceof SummonedMinionEntity)) {
					mob.setTarget(player);
				}
			}
		}
	}

	private static boolean isInHotbarOrOffhand(Player player, ItemStack targetBow) {
		if (player.getOffhandItem() == targetBow) return true;
		for (int i = 0; i < 9; i++) {
			if (player.getInventory().getItem(i) == targetBow) return true;
		}
		return false;
	}

	// ==================== 释放射击核心逻辑（全五大核心） ====================

	@Override
	public boolean releaseUsing(ItemStack bow, Level level, LivingEntity entity, int timeLeft) {
		if (!(entity instanceof Player player)) {
			return false;
		}

		FlowerCoreType activeCore = getActiveCoreType(bow);
		if (activeCore == null) {
			return super.releaseUsing(bow, level, entity, timeLeft);
		}

		int charge = this.getUseDuration(bow, entity) - timeLeft;
		int requiredTicks = getRequiredChargeTicks(level, entity, bow);
		float power = getScaledPowerForTime(charge, requiredTicks);
		if (power < 0.1F) {
			return false;
		}

		boolean creative = player.hasInfiniteMaterials();
		boolean fullCharge = power >= 1.0F;

		// 幽兰魄满蓄群体恢复尝试消耗 2 份花尘；若仅剩 1 份则自动退回单发普通幽兰箭
		boolean orchidGroupHeal = activeCore == FlowerCoreType.ORCHID
				&& fullCharge
				&& (creative || BlossomPouchItem.hasFlowerDust(player, activeCore, 2));
		int dustCost = orchidGroupHeal ? 2 : 1;

		if (!creative && !BlossomPouchItem.hasFlowerDust(player, activeCore, 1)) {
			return false;
		}

		if (level instanceof ServerLevel serverLevel) {
			HolderLookup.RegistryLookup<Enchantment> enchants = serverLevel.registryAccess().lookupOrThrow(Registries.ENCHANTMENT);
			int powerLvl = EnchantmentHelper.getItemEnchantmentLevel(enchants.getOrThrow(Enchantments.POWER), bow);
			int punchLvl = EnchantmentHelper.getItemEnchantmentLevel(enchants.getOrThrow(Enchantments.PUNCH), bow);
			int flameLvl = EnchantmentHelper.getItemEnchantmentLevel(enchants.getOrThrow(Enchantments.FLAME), bow);
			int infinityLvl = EnchantmentHelper.getItemEnchantmentLevel(enchants.getOrThrow(Enchantments.INFINITY), bow);
			int unbreakingLvl = EnchantmentHelper.getItemEnchantmentLevel(enchants.getOrThrow(Enchantments.UNBREAKING), bow);

			// 无限附魔交互：镶嵌核心后转为 30% 概率不消耗花尘
			boolean savedByInfinity = infinityLvl > 0 && serverLevel.getRandom().nextFloat() < 0.30F;
			if (!creative && !savedByInfinity) {
				if (!BlossomPouchItem.consumeFlowerDust(player, activeCore, dustCost)) {
					return false;
				}
			}

			float baseDamage = computeBowDamage(power, powerLvl);

			// 红棘心暴击成长判定（0% ~ 40%，暴击 1.5× 伤害）
			ItemStack coreStack = getCoreStack(bow);
			boolean isCrit = false;
			if (activeCore == FlowerCoreType.REDTHORN && !coreStack.isEmpty()) {
				int critPercent = BlossomCoreItem.getRedthornCritPercent(coreStack);
				if (critPercent > 0 && serverLevel.getRandom().nextInt(100) < critPercent) {
					isCrit = true;
					baseDamage *= 1.5F;
				}
			}

			// 幽兰魄满蓄：为自身及周围 8 格友方施加 3 秒生命恢复 II + 治愈光环特效
			if (orchidGroupHeal) {
				AABB healArea = player.getBoundingBox().inflate(8.0);
				for (LivingEntity nearby : serverLevel.getEntitiesOfClass(LivingEntity.class, healArea, LivingEntity::isAlive)) {
					if (isAlly(player, nearby) && nearby.distanceToSqr(player) <= 64.0) {
						nearby.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 60, 1));
					}
				}
				serverLevel.playSound(null, player.getX(), player.getY(), player.getZ(),
						SoundEvents.AMETHYST_BLOCK_RESONATE, SoundSource.PLAYERS, 1.0F, 1.35F);
				ModNetworking.broadcastEffect(
						serverLevel,
						BlossomEffectPayload.EffectKind.ORCHID_GROUP_HEAL,
						FlowerCoreType.ORCHID,
						player.position()
				);
			}

			if (activeCore == FlowerCoreType.REDTHORN && fullCharge) {
				// 红棘心满蓄：3 支扇形分裂箭（每支 50% 伤害，均带流血，仅耗 1 份花尘）
				float splitDamage = baseDamage * 0.5F;
				float[] yawOffsets = {-6.5F, 0.0F, 6.5F};
				for (float yawOffset : yawOffsets) {
					spawnBlossomArrow(serverLevel, player, bow, activeCore, splitDamage, power, true, isCrit, flameLvl > 0, punchLvl, power * 3.0F, yawOffset);
				}
			} else {
				spawnBlossomArrow(serverLevel, player, bow, activeCore, baseDamage, power, false, isCrit, flameLvl > 0, punchLvl, power * 3.0F, 0.0F);
			}

			// 消耗弓本体耐久与核心独立耐久（耐久附魔同时保护两者）
			if (!creative) {
				bow.hurtAndBreak(1, player, player.getUsedItemHand());
				if (!coreStack.isEmpty()) {
					boolean justDepleted = BlossomCoreItem.consumeDurability(coreStack, serverLevel.getRandom(), unbreakingLvl);
					setCoreStack(bow, coreStack);
					if (justDepleted) {
						serverLevel.playSound(null, player.getX(), player.getY(), player.getZ(),
								SoundEvents.AMETHYST_CLUSTER_BREAK, SoundSource.PLAYERS, 0.9F, 0.7F);
						ModNetworking.broadcastEffect(
								serverLevel,
								BlossomEffectPayload.EffectKind.CORE_DEPLETED,
								activeCore,
								player.getEyePosition()
						);
						player.sendOverlayMessage(
								Component.translatable("message.floral_shadow.core_just_depleted").withStyle(ChatFormatting.RED)
						);
					}
				}
			}
		}

		level.playSound(
				null,
				player.getX(), player.getY(), player.getZ(),
				SoundEvents.ARROW_SHOOT,
				SoundSource.PLAYERS,
				1.0F,
				1.0F / (level.getRandom().nextFloat() * 0.4F + 1.2F) + power * 0.5F
		);
		player.awardStat(Stats.ITEM_USED.get(this));
		return true;
	}

	private static float computeBowDamage(float power, int powerEnchantLevel) {
		float base = 1.0F + power * 9.0F;
		if (powerEnchantLevel > 0) {
			base += (powerEnchantLevel * 0.5F + 0.5F) * 2.0F * power;
		}
		return base;
	}

	private static void spawnBlossomArrow(
			ServerLevel level,
			Player shooter,
			ItemStack bow,
			FlowerCoreType coreType,
			float damage,
			float chargePower,
			boolean splitArrow,
			boolean isCrit,
			boolean flame,
			int punchLevel,
			float speed,
			float yawOffsetDeg
	) {
		BlossomArrowEntity arrow = new BlossomArrowEntity(level, shooter, bow, coreType);
		arrow.setRedthornCrit(isCrit);
		arrow.configureCombatStats(damage, chargePower, splitArrow, flame, punchLevel);
		arrow.shootWithYawOffset(shooter, yawOffsetDeg, speed, splitArrow ? 0.6F : 1.0F);
		level.addFreshEntity(arrow);

		// 离弦瞬间沿外环飘散 8 片对应花瓣
		if (yawOffsetDeg == 0.0F) {
			Vec3 forward = shooter.getLookAngle().normalize();
			Vec3 worldUp = Math.abs(forward.y) > 0.96 ? new Vec3(1.0, 0.0, 0.0) : new Vec3(0.0, 1.0, 0.0);
			Vec3 right = forward.cross(worldUp).normalize();
			Vec3 up = right.cross(forward).normalize();
			Vec3 ringCenter = shooter.getEyePosition().add(forward.scale(1.4));
			ColorParticleOption petal = ColorParticleOption.create(ParticleTypes.TINTED_LEAVES, coreType.primaryColorArgb());
			for (int i = 0; i < 8; i++) {
				double a = (Math.PI * 2.0 * i) / 8.0;
				Vec3 p = ringCenter.add(right.scale(Math.cos(a) * 0.65)).add(up.scale(Math.sin(a) * 0.65));
				level.sendParticles(petal, p.x, p.y, p.z, 1, 0.05, 0.05, 0.05, 0.03);
			}
		}
	}

	/**
	 * 红棘心击杀成长更新。
	 */
	public static void recordRedthornKill(ServerPlayer player) {
		ItemStack bow = player.getMainHandItem();
		if (!(bow.getItem() instanceof FallingBlossomBowItem)) {
			bow = player.getOffhandItem();
			if (!(bow.getItem() instanceof FallingBlossomBowItem)) {
				return;
			}
		}
		ItemStack core = getCoreStack(bow);
		if (core.isEmpty() || !(core.getItem() instanceof BlossomCoreItem coreItem)
				|| coreItem.getCoreType() != FlowerCoreType.REDTHORN
				|| BlossomCoreItem.isDepleted(core)) {
			return;
		}

		int oldCrit = BlossomCoreItem.getRedthornCritPercent(core);
		int kills = BlossomCoreItem.incrementKills(core);
		int newCrit = BlossomCoreItem.getRedthornCritPercent(core);
		setCoreStack(bow, core);

		if (newCrit > oldCrit) {
			player.sendOverlayMessage(
					Component.translatable("message.floral_shadow.redthorn_crit_up", newCrit, kills)
							.withColor(FlowerCoreType.REDTHORN.glowColor())
			);
		}
	}

	// ==================== Tooltip 展示 ====================

	@Override
	public void appendHoverText(
			ItemStack stack,
			TooltipContext context,
			TooltipDisplay tooltipDisplay,
			Consumer<Component> tooltipAdder,
			TooltipFlag flag
	) {
		ItemStack core = getCoreStack(stack);
		if (core.isEmpty()) {
			TooltipHelper.addWrapped(tooltipAdder, Component.translatable("tooltip.floral_shadow.bow_no_core").withStyle(ChatFormatting.GRAY));
		} else if (core.getItem() instanceof BlossomCoreItem coreItem) {
			FlowerCoreType type = coreItem.getCoreType();
			int remaining = BlossomCoreItem.getRemainingDurability(core);
			int max = core.getMaxDamage();
			boolean depleted = BlossomCoreItem.isDepleted(core);
			boolean withered = BlossomCoreItem.isWithered(core);

			Component statusTag = depleted
					? Component.translatable("tooltip.floral_shadow.status_depleted").withStyle(ChatFormatting.RED)
					: (withered
					? Component.translatable("tooltip.floral_shadow.status_withered").withStyle(ChatFormatting.GOLD)
					: Component.translatable("tooltip.floral_shadow.status_active").withStyle(ChatFormatting.GREEN));

			tooltipAdder.accept(
					Component.translatable("tooltip.floral_shadow.bow_socketed_core")
							.withStyle(ChatFormatting.GRAY)
							.append(core.getHoverName().copy())
							.append(Component.literal(" "))
							.append(statusTag)
			);
			tooltipAdder.accept(
					Component.translatable("tooltip.floral_shadow.core_durability", remaining, max)
							.withStyle(depleted ? ChatFormatting.DARK_RED : (withered ? ChatFormatting.YELLOW : ChatFormatting.AQUA))
			);

			if (type == FlowerCoreType.REDTHORN && !depleted) {
				tooltipAdder.accept(
						Component.translatable(
								"tooltip.floral_shadow.redthorn_crit",
								BlossomCoreItem.getRedthornCritPercent(core),
								BlossomCoreItem.getKills(core)
						).withStyle(ChatFormatting.LIGHT_PURPLE)
				);
			}
		}

		TooltipHelper.addWrapped(tooltipAdder, Component.translatable("tooltip.floral_shadow.bow_open_gui_hint").withStyle(ChatFormatting.DARK_GRAY));
	}
}

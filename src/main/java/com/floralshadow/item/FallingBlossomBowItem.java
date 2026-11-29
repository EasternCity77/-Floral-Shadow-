package com.floralshadow.item;

import com.floralshadow.core.FlowerCoreType;
import com.floralshadow.entity.BlossomArrowEntity;
import com.floralshadow.network.BlossomEffectPayload;
import com.floralshadow.network.ModNetworking;
import com.floralshadow.registry.ModDataComponents;
import com.floralshadow.util.TooltipHelper;
import net.minecraft.ChatFormatting;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.particles.ColorParticleOption;
import net.minecraft.core.particles.DustColorTransitionOptions;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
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
import net.minecraft.world.phys.Vec3;

import java.util.List;
import java.util.function.Consumer;

/**
 * 落芳弓 (Falling Blossom Bow) — 《花弓箭影》核心武器：
 * - 耐久 400 点，史诗品质，兼容原版弓全部附魔（力量/冲击/火矢/耐久/经验修补/无限）；
 * - 拥有 1 个花神核心插槽（主手持弓按 G 打开 GUI 插拔）；
 * - 未嵌核心或核心耗尽：作为精良反曲弓消耗普通箭矢；
 * - 嵌入激活核心：自动从背包「缀花囊」（快捷栏优先）扣除对应花尘，无限附魔转为 30% 概率不消耗花尘；
 * - 耐久附魔同时保护弓本体与核心耐久；
 * - 所有视觉态（核心类型、枯萎态、耗尽态）统一读取自 DataComponent，天然解耦，便于 M3 无缝升级 3D SpecialModelRenderer。
 */
public class FallingBlossomBowItem extends BowItem {
	public static final int MAX_DURABILITY = 400;
	public static final int DEFAULT_STRING_COLOR = 0xFFD2B48C; // 淡棕色麻绳
	private static final int PALE_LEAF_COLOR = 0xFF9AD48E;

	public FallingBlossomBowItem(Properties properties) {
		super(properties);
	}

	// ==================== 核心状态读取（客户端渲染 & 通用逻辑统一入口） ====================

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

	/**
	 * 返回已镶嵌核心的类型（即使耐久归零也会返回，供 Tooltip 与 GUI 使用）。
	 */
	public static FlowerCoreType getSocketedCoreType(ItemStack bow) {
		ItemStack core = getCoreStack(bow);
		if (core.getItem() instanceof BlossomCoreItem coreItem) {
			return coreItem.getCoreType();
		}
		return null;
	}

	/**
	 * 返回当前「处于激活状态（耐久 > 0）」的核心类型；无核心或核心已耗尽时返回 null。
	 */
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

	/**
	 * 核心耐久占比（0.0 ~ 1.0），预留给 M3 3D 花瓣开合/凋萎动画使用。
	 */
	public static float getCoreDurabilityRatio(ItemStack bow) {
		ItemStack core = getCoreStack(bow);
		if (core.isEmpty() || core.getMaxDamage() <= 0) {
			return 0.0F;
		}
		return (float) BlossomCoreItem.getRemainingDurability(core) / core.getMaxDamage();
	}

	// ==================== 拉弓判定、蓄力动画与粒子反馈 ====================

	@Override
	public InteractionResult use(Level level, Player player, InteractionHand hand) {
		ItemStack bow = player.getItemInHand(hand);
		FlowerCoreType activeCore = getActiveCoreType(bow);

		if (activeCore == null) {
			// 无核心或核心已耗尽：按原版弓逻辑检查普通箭矢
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

		// 已激活核心：检查背包中的「缀花囊」是否存有对应花尘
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
		FlowerCoreType activeCore = getActiveCoreType(bow);

		if (level.isClientSide()) {
			spawnChargeParticles(level, entity, activeCore, usedTicks);

			// 满蓄瞬间（usedTicks == 20）：客户端零延迟播放清晰提示音，确保射手本人必定清晰听到
			if (usedTicks == 20) {
				if (activeCore != null) {
					level.playLocalSound(
							entity.getX(), entity.getY(), entity.getZ(),
							SoundEvents.AMETHYST_BLOCK_CHIME,
							SoundSource.PLAYERS,
							1.6F,
							1.2F,
							false
					);
					level.playLocalSound(
							entity.getX(), entity.getY(), entity.getZ(),
							SoundEvents.EXPERIENCE_ORB_PICKUP,
							SoundSource.PLAYERS,
							0.7F,
							1.45F,
							false
					);
				} else {
					// 空弓满蓄也提供清脆的轻音提示
					level.playLocalSound(
							entity.getX(), entity.getY(), entity.getZ(),
							SoundEvents.EXPERIENCE_ORB_PICKUP,
							SoundSource.PLAYERS,
							0.45F,
							1.65F,
							false
					);
				}
			}
		} else if (usedTicks == 20 && level instanceof ServerLevel serverLevel) {
			Player excludeShooter = entity instanceof Player p ? p : null;
			if (activeCore != null) {
				// 同步向周边玩家播放满蓄共鸣音效，并广播沿瞄准轴线展开的中空螺旋花瓣风洞
				serverLevel.playSound(
						excludeShooter,
						entity.getX(), entity.getY(), entity.getZ(),
						SoundEvents.AMETHYST_BLOCK_CHIME,
						SoundSource.PLAYERS,
						1.4F,
						1.2F
				);
				Vec3 look = entity.getLookAngle().normalize();
				ModNetworking.broadcastDirectionalEffect(
						serverLevel,
						BlossomEffectPayload.EffectKind.FULL_CHARGE,
						activeCore,
						entity.getEyePosition(),
						look
				);
			} else {
				serverLevel.playSound(
						excludeShooter,
						entity.getX(), entity.getY(), entity.getZ(),
						SoundEvents.EXPERIENCE_ORB_PICKUP,
						SoundSource.PLAYERS,
						0.4F,
						1.65F
				);
			}
		}
	}

	/**
	 * 方案 A「花开让路 · 中空螺旋花瓣风洞」：
	 * - 基于瞄准视线构建正交坐标系 (forward, right, up)；
	 * - 蓄力阶段：花瓣与细光尘沿外圈（半径 >= 0.72 格）螺旋聚拢，绝不侵入准星中心通道；
	 * - 满蓄维持：形成半径 0.95~1.25 格的空心旋转花瓣风洞，中央视野 100% 清澈，箭矢射出直穿风洞正心！
	 */
	private void spawnChargeParticles(Level level, LivingEntity entity, FlowerCoreType activeCore, int usedTicks) {
		Vec3 forward = entity.getLookAngle().normalize();
		Vec3 worldUp = Math.abs(forward.y) > 0.96 ? new Vec3(1.0, 0.0, 0.0) : new Vec3(0.0, 1.0, 0.0);
		Vec3 right = forward.cross(worldUp).normalize();
		Vec3 up = right.cross(forward).normalize();
		Vec3 eye = entity.getEyePosition();

		if (activeCore == null) {
			// 无核心基础形态：外圈飘落几片淡绿落叶，不遮准星
			if (usedTicks % 5 == 0) {
				double angle = level.getRandom().nextDouble() * Math.PI * 2.0;
				double radius = 0.85 + level.getRandom().nextDouble() * 0.35;
				double depth = 1.4 + level.getRandom().nextDouble() * 0.8;
				Vec3 pos = eye.add(forward.scale(depth))
						.add(right.scale(Math.cos(angle) * radius))
						.add(up.scale(Math.sin(angle) * radius));
				ColorParticleOption leaf = ColorParticleOption.create(ParticleTypes.TINTED_LEAVES, PALE_LEAF_COLOR);
				level.addParticle(leaf, pos.x, pos.y, pos.z, 0.0, -0.025, 0.0);
			}
			return;
		}

		ColorParticleOption petal = ColorParticleOption.create(ParticleTypes.TINTED_LEAVES, activeCore.primaryColorArgb());

		if (usedTicks < 20) {
			// 蓄力中 (0%~99%)：花瓣与细腻微光从外围向风洞壁收束（始终保留 >=0.72 格的中心安全视野）
			float progress = usedTicks / 20.0F;
			double ringRadius = 1.45 - progress * 0.70; // 1.45 -> 0.75
			double depth = 1.65 + (1.0 - progress) * 1.1;
			double baseAngle = usedTicks * 0.52;

			for (int i = 0; i < 2; i++) {
				double a = baseAngle + i * Math.PI;
				Vec3 radial = right.scale(Math.cos(a)).add(up.scale(Math.sin(a)));
				Vec3 tangent = right.scale(-Math.sin(a)).add(up.scale(Math.cos(a)));
				Vec3 pos = eye.add(forward.scale(depth)).add(radial.scale(ringRadius));

				// 仅沿切线旋转并略微内收，绝不穿入准星中心
				Vec3 vel = tangent.scale(0.09).add(radial.scale(-0.03));
				level.addParticle(petal, pos.x, pos.y, pos.z, vel.x, vel.y, vel.z);

				if (usedTicks % 2 == 0) {
					DustColorTransitionOptions fineMist = new DustColorTransitionOptions(
							activeCore.glowColor(),
							activeCore.primaryColor(),
							0.55F
					);
					level.addParticle(fineMist, pos.x, pos.y, pos.z, vel.x * 0.5, vel.y * 0.5, vel.z * 0.5);
				}
			}
		} else {
			// 满蓄维持 (100%)：中空螺旋花瓣风洞——半径 0.95~1.25 格高速环绕，准星中心绝对净空！
			double spin = usedTicks * 0.38;
			for (int arm = 0; arm < 2; arm++) {
				double depth = 1.85 + ((usedTicks * 0.17 + arm * 1.1) % 2.2);
				double tunnelRadius = 0.92 + (depth - 1.85) * 0.14; // 向前略微喇叭形张开
				double angle = spin + arm * Math.PI + depth * 1.3;

				Vec3 radial = right.scale(Math.cos(angle)).add(up.scale(Math.sin(angle)));
				Vec3 tangent = right.scale(-Math.sin(angle)).add(up.scale(Math.cos(angle)));
				Vec3 pos = eye.add(forward.scale(depth)).add(radial.scale(tunnelRadius));
				Vec3 vel = tangent.scale(0.11).add(forward.scale(0.07)).add(radial.scale(0.015));

				level.addParticle(petal, pos.x, pos.y, pos.z, vel.x, vel.y, vel.z);

				// 极细发光星尘点缀风洞壁（小尺寸 0.55F，保留氛围感但不成烟团）
				if ((usedTicks + arm) % 2 == 0) {
					DustColorTransitionOptions spark = new DustColorTransitionOptions(
							0xFFF0F4,
							activeCore.glowColor(),
							0.55F
					);
					level.addParticle(spark, pos.x, pos.y, pos.z, vel.x * 0.7, vel.y * 0.7, vel.z * 0.7);
				}
			}
		}
	}

	@Override
	public void inventoryTick(ItemStack bow, ServerLevel level, Entity entity, EquipmentSlot slot) {
		super.inventoryTick(bow, level, entity, slot);
		// 手持激活核心的落芳弓时，闲置缓慢飘落对应花瓣粒子
		if ((slot == EquipmentSlot.MAINHAND || slot == EquipmentSlot.OFFHAND) && entity instanceof LivingEntity living) {
			FlowerCoreType activeCore = getActiveCoreType(bow);
			if (activeCore != null && level.getGameTime() % 14L == 0L && !living.isUsingItem()) {
				int colorArgb = isCoreWithered(bow) ? activeCore.witheredColorArgb() : activeCore.primaryColorArgb();
				ColorParticleOption petal = ColorParticleOption.create(ParticleTypes.TINTED_LEAVES, colorArgb);
				level.sendParticles(
						petal,
						living.getX(),
						living.getY() + living.getBbHeight() * 0.65,
						living.getZ(),
						1,
						0.35,
						0.25,
						0.35,
						0.01
				);
			}
		}
	}

	// ==================== 释放射击核心逻辑 ====================

	@Override
	public boolean releaseUsing(ItemStack bow, Level level, LivingEntity entity, int timeLeft) {
		if (!(entity instanceof Player player)) {
			return false;
		}

		FlowerCoreType activeCore = getActiveCoreType(bow);
		if (activeCore == null) {
			// 无核心或核心已耗尽：走原版普通箭矢射击
			return super.releaseUsing(bow, level, entity, timeLeft);
		}

		int charge = this.getUseDuration(bow, entity) - timeLeft;
		float power = getPowerForTime(charge);
		if (power < 0.1F) {
			return false;
		}

		boolean creative = player.hasInfiniteMaterials();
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
				if (!BlossomPouchItem.consumeFlowerDust(player, activeCore, 1)) {
					return false;
				}
			}

			// 结算基础伤害（原版弓 1~10 曲线 + 力量附魔加成）
			float baseDamage = computeBowDamage(power, powerLvl);

			// 红棘心暴击成长判定（0% ~ 40%，暴击 1.5 倍伤害）
			ItemStack coreStack = getCoreStack(bow);
			boolean isCrit = false;
			if (activeCore == FlowerCoreType.REDTHORN && !coreStack.isEmpty()) {
				int critPercent = BlossomCoreItem.getRedthornCritPercent(coreStack);
				if (critPercent > 0 && serverLevel.getRandom().nextInt(100) < critPercent) {
					isCrit = true;
					baseDamage *= 1.5F;
				}
			}

			boolean fullCharge = power >= 1.0F;
			if (activeCore == FlowerCoreType.REDTHORN && fullCharge) {
				// 红棘心满蓄：分裂为 3 支箭，每支 50% 伤害，均附带流血，仅消耗 1 份花尘
				float splitDamage = baseDamage * 0.5F;
				float[] yawOffsets = {-6.5F, 0.0F, 6.5F};
				for (float yawOffset : yawOffsets) {
					spawnBlossomArrow(serverLevel, player, bow, activeCore, splitDamage, true, isCrit, flameLvl > 0, punchLvl, power * 3.0F, yawOffset);
				}
			} else {
				spawnBlossomArrow(serverLevel, player, bow, activeCore, baseDamage, false, isCrit, flameLvl > 0, punchLvl, power * 3.0F, 0.0F);
			}

			// 消耗弓本体耐久（自动遵循耐久附魔）与核心独立耐久（同步遵循弓的耐久附魔）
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
		// 对齐原版弓满蓄 1~10 伤害区间，并叠加力量附魔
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
			boolean splitArrow,
			boolean isCrit,
			boolean flame,
			int punchLevel,
			float speed,
			float yawOffsetDeg
	) {
		BlossomArrowEntity arrow = new BlossomArrowEntity(level, shooter, bow, coreType);
		arrow.setRedthornCrit(isCrit);
		arrow.configureCombatStats(damage, splitArrow, flame, punchLevel);
		arrow.shootWithYawOffset(shooter, yawOffsetDeg, speed, splitArrow ? 0.6F : 1.0F);
		level.addFreshEntity(arrow);

		// 离弦瞬间沿风洞外环释放一圈花瓣与细光尘，既具爆发力又不遮挡视线追踪箭矢
		if (yawOffsetDeg == 0.0F) {
			Vec3 forward = shooter.getLookAngle().normalize();
			Vec3 worldUp = Math.abs(forward.y) > 0.96 ? new Vec3(1.0, 0.0, 0.0) : new Vec3(0.0, 1.0, 0.0);
			Vec3 right = forward.cross(worldUp).normalize();
			Vec3 up = right.cross(forward).normalize();
			Vec3 ringCenter = shooter.getEyePosition().add(forward.scale(1.4));
			ColorParticleOption petal = ColorParticleOption.create(ParticleTypes.TINTED_LEAVES, coreType.primaryColorArgb());
			for (int i = 0; i < 8; i++) {
				double a = (Math.PI * 2.0 * i) / 8.0;
				Vec3 offset = right.scale(Math.cos(a) * 0.65).add(up.scale(Math.sin(a) * 0.65));
				Vec3 p = ringCenter.add(offset);
				level.sendParticles(petal, p.x, p.y, p.z, 1, 0.05, 0.05, 0.05, 0.03);
			}
		}
	}

	/**
	 * 红棘心击杀成长：击杀生物后更新手持落芳弓中红棘心核心的击杀计数。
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

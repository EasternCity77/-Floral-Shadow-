package com.floralshadow.item;

import com.floralshadow.core.FlowerCoreType;
import com.floralshadow.entity.BlossomArrowEntity;
import com.floralshadow.network.BlossomEffectPayload;
import com.floralshadow.network.ModNetworking;
import com.floralshadow.registry.ModDataComponents;
import net.minecraft.ChatFormatting;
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
		} else if (usedTicks == 20 && activeCore != null && level instanceof ServerLevel serverLevel) {
			// 拉弓刚满瞬间：播放清脆共鸣音 + 向附近广播满蓄光环特效
			serverLevel.playSound(
					null,
					entity.getX(), entity.getY(), entity.getZ(),
					SoundEvents.AMETHYST_BLOCK_CHIME,
					SoundSource.PLAYERS,
					0.9F,
					1.35F
			);
			Vec3 handPos = entity.getEyePosition().add(entity.getLookAngle().scale(0.65));
			ModNetworking.broadcastEffect(serverLevel, BlossomEffectPayload.EffectKind.FULL_CHARGE, activeCore, handPos);
		}
	}

	private void spawnChargeParticles(Level level, LivingEntity entity, FlowerCoreType activeCore, int usedTicks) {
		Vec3 origin = entity.getEyePosition().add(entity.getLookAngle().scale(0.6)).add(0.0, -0.15, 0.0);

		if (activeCore == null) {
			// 无核心基础形态：拉弓时飘落极淡的几片落叶
			if (usedTicks % 6 == 0) {
				ColorParticleOption leaf = ColorParticleOption.create(ParticleTypes.TINTED_LEAVES, PALE_LEAF_COLOR);
				level.addParticle(
						leaf,
						origin.x + (level.getRandom().nextDouble() - 0.5) * 0.45,
						origin.y + 0.15,
						origin.z + (level.getRandom().nextDouble() - 0.5) * 0.45,
						(level.getRandom().nextDouble() - 0.5) * 0.02,
						-0.02,
						(level.getRandom().nextDouble() - 0.5) * 0.02
				);
			}
			return;
		}

		// 激活红棘心：拉弓时血色光点向弓中心汇聚，拉满后花瓣边缘持续散发辉光
		if (usedTicks % 2 == 0) {
			double angle = level.getRandom().nextDouble() * Math.PI * 2.0;
			double radius = usedTicks >= 20 ? 0.35 : (0.65 - Math.min(usedTicks, 20) * 0.02);
			double sx = origin.x + Math.cos(angle) * radius;
			double sy = origin.y + (level.getRandom().nextDouble() - 0.5) * 0.35;
			double sz = origin.z + Math.sin(angle) * radius;
			int color = usedTicks >= 20 ? activeCore.glowColor() : activeCore.primaryColor();
			level.addParticle(
					new DustParticleOptions(color, usedTicks >= 20 ? 0.95F : 0.7F),
					sx, sy, sz,
					(origin.x - sx) * 0.18,
					(origin.y - sy) * 0.18,
					(origin.z - sz) * 0.18
			);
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
			tooltipAdder.accept(Component.translatable("tooltip.floral_shadow.bow_no_core").withStyle(ChatFormatting.GRAY));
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

		tooltipAdder.accept(Component.translatable("tooltip.floral_shadow.bow_open_gui_hint").withStyle(ChatFormatting.DARK_GRAY));
	}
}

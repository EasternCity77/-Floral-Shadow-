package com.floralshadow.item;

import com.floralshadow.core.FlowerCoreType;
import com.floralshadow.registry.ModDataComponents;
import com.floralshadow.util.TooltipHelper;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;

import java.util.function.Consumer;

/**
 * 花神核心通用基类：
 * - 独立 250 点耐久，耗尽归零时失效但绝不销毁，需取出用对应凝露在铁砧修复；
 * - 耐久低于 20%（< 50）进入枯萎预警态；
 * - 耐久损耗受落芳弓上的「耐久（Unbreaking）」附魔保护。
 */
public class BlossomCoreItem extends Item {
	public static final int MAX_DURABILITY = 250;
	public static final int WITHERED_THRESHOLD = 50; // 20% of 250
	public static final int REDTHORN_MAX_KILLS = 400; // 40% crit cap (1% per 10 kills)

	private final FlowerCoreType coreType;

	public BlossomCoreItem(FlowerCoreType coreType, Properties properties) {
		super(properties);
		this.coreType = coreType;
	}

	public FlowerCoreType getCoreType() {
		return this.coreType;
	}

	@Override
	public Component getName(ItemStack stack) {
		int color = isDepleted(stack) ? 0x7A7A7A
				: (isWithered(stack) ? this.coreType.witheredColor() : this.coreType.primaryColor());
		return super.getName(stack).copy().withColor(color);
	}

	public static int getRemainingDurability(ItemStack stack) {
		if (stack.isEmpty() || !(stack.getItem() instanceof BlossomCoreItem)) {
			return 0;
		}
		return Math.max(0, stack.getMaxDamage() - stack.getDamageValue());
	}

	public static boolean isDepleted(ItemStack stack) {
		return stack.isEmpty() || getRemainingDurability(stack) <= 0;
	}

	public static boolean isWithered(ItemStack stack) {
		int remaining = getRemainingDurability(stack);
		return remaining > 0 && remaining < WITHERED_THRESHOLD;
	}

	/**
	 * 每次射击消耗 1 点核心耐久，受弓的耐久附魔等级保护（原版公式：1 / (level + 1) 概率扣除）。
	 * 耐久最多扣到 0，不会销毁物品。
	 *
	 * @return 本次扣减后是否刚好耗尽归零
	 */
	public static boolean consumeDurability(ItemStack coreStack, RandomSource random, int unbreakingLevel) {
		if (isDepleted(coreStack)) {
			return false;
		}
		if (unbreakingLevel > 0 && random.nextInt(unbreakingLevel + 1) > 0) {
			return false;
		}
		int nextDamage = Math.min(coreStack.getMaxDamage(), coreStack.getDamageValue() + 1);
		coreStack.setDamageValue(nextDamage);
		return nextDamage >= coreStack.getMaxDamage();
	}

	public static int getKills(ItemStack coreStack) {
		return Math.max(0, coreStack.getOrDefault(ModDataComponents.CORE_KILLS, 0));
	}

	/**
	 * 红棘心当前暴击率（0 ~ 40，每击杀 10 只提升 1%）。
	 */
	public static int getRedthornCritPercent(ItemStack coreStack) {
		return Math.min(40, getKills(coreStack) / 10);
	}

	public static int incrementKills(ItemStack coreStack) {
		int next = Math.min(REDTHORN_MAX_KILLS, getKills(coreStack) + 1);
		coreStack.set(ModDataComponents.CORE_KILLS, next);
		return next;
	}

	public static void resetKills(ItemStack coreStack) {
		if (coreStack.has(ModDataComponents.CORE_KILLS)) {
			coreStack.set(ModDataComponents.CORE_KILLS, 0);
		}
	}

	@Override
	public int getBarColor(ItemStack stack) {
		if (isDepleted(stack)) {
			return 0x666666;
		}
		return isWithered(stack) ? this.coreType.witheredColor() : this.coreType.primaryColor();
	}

	@Override
	public void appendHoverText(
			ItemStack stack,
			TooltipContext context,
			TooltipDisplay tooltipDisplay,
			Consumer<Component> tooltipAdder,
			TooltipFlag flag
	) {
		int remaining = getRemainingDurability(stack);
		ChatFormatting durColor = isDepleted(stack) ? ChatFormatting.DARK_RED
				: (isWithered(stack) ? ChatFormatting.YELLOW : ChatFormatting.GREEN);

		tooltipAdder.accept(
				Component.translatable("tooltip.floral_shadow.core_durability", remaining, stack.getMaxDamage())
						.withStyle(durColor)
		);

		if (isDepleted(stack)) {
			TooltipHelper.addWrapped(tooltipAdder, Component.translatable("tooltip.floral_shadow.core_depleted").withStyle(ChatFormatting.RED));
		} else if (isWithered(stack)) {
			TooltipHelper.addWrapped(tooltipAdder, Component.translatable("tooltip.floral_shadow.core_withered").withStyle(ChatFormatting.GOLD));
		}

		if (this.coreType == FlowerCoreType.REDTHORN) {
			int kills = getKills(stack);
			int critPct = getRedthornCritPercent(stack);
			tooltipAdder.accept(
					Component.translatable("tooltip.floral_shadow.redthorn_crit", critPct, kills)
							.withStyle(ChatFormatting.LIGHT_PURPLE)
			);
		}
		TooltipHelper.addWrapped(
				tooltipAdder,
				Component.translatable("tooltip.floral_shadow.core_desc." + this.coreType.getSerializedName())
						.withStyle(ChatFormatting.GRAY)
		);
	}
}

package com.floralshadow.item;

import com.floralshadow.core.FlowerCoreType;
import com.floralshadow.util.TooltipHelper;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;

import java.util.function.Consumer;

/**
 * 凝露：可堆叠的自定义修复材料（上限 16），由酿造台用水瓶 + 对应原版花酿制。
 * 在铁砧中可一次放入多瓶批量修复对应花神核心（每瓶 5 级经验恢复 50 耐久，不累加铁砧惩罚）。
 */
public class BlossomDewItem extends Item {
	public static final int REPAIR_PER_BOTTLE = 50;
	public static final int XP_LEVELS_PER_BOTTLE = 5;

	private final FlowerCoreType coreType;

	public BlossomDewItem(FlowerCoreType coreType, Properties properties) {
		super(properties);
		this.coreType = coreType;
	}

	public FlowerCoreType getCoreType() {
		return this.coreType;
	}

	@Override
	public Component getName(ItemStack stack) {
		return super.getName(stack).copy().withColor(this.coreType.primaryColor());
	}

	@Override
	public void appendHoverText(
			ItemStack stack,
			TooltipContext context,
			TooltipDisplay tooltipDisplay,
			Consumer<Component> tooltipAdder,
			TooltipFlag flag
	) {
		TooltipHelper.addWrapped(
				tooltipAdder,
				Component.translatable(
						"tooltip.floral_shadow.blossom_dew",
						REPAIR_PER_BOTTLE,
						XP_LEVELS_PER_BOTTLE
				).withStyle(ChatFormatting.GRAY)
		);
	}
}

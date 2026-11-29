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
 * 专属灵花（5 种）：在「萃花台」中由对应原版花 + 4 份对应花尘淬炼而成，
 * 自带灵气微光质感，用于在「花神祭坛」中铸造对应的花神核心。
 */
public class SpiritFlowerItem extends Item {
	private final FlowerCoreType coreType;

	public SpiritFlowerItem(FlowerCoreType coreType, Properties properties) {
		super(properties);
		this.coreType = coreType;
	}

	public FlowerCoreType getCoreType() {
		return this.coreType;
	}

	@Override
	public boolean isFoil(ItemStack stack) {
		return true;
	}

	@Override
	public Component getName(ItemStack stack) {
		return super.getName(stack).copy().withColor(this.coreType.glowColor());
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
				Component.translatable("tooltip.floral_shadow.spirit_flower").withStyle(ChatFormatting.GRAY)
		);
	}
}

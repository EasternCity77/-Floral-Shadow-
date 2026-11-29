package com.floralshadow.item;

import com.floralshadow.util.TooltipHelper;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;

import java.util.function.Consumer;

/**
 * 春息结晶：必须在「繁花森林」或「向日葵平原」群系的花神祭坛中凝聚而成，
 * 是铸造「落芳弓」与五大「花神核心」的关键媒介。
 */
public class SpringBreathCrystalItem extends Item {
	public static final int CRYSTAL_COLOR = 0x7CF2A4;

	public SpringBreathCrystalItem(Properties properties) {
		super(properties);
	}

	@Override
	public boolean isFoil(ItemStack stack) {
		return true;
	}

	@Override
	public Component getName(ItemStack stack) {
		return super.getName(stack).copy().withColor(CRYSTAL_COLOR);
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
				Component.translatable("tooltip.floral_shadow.spring_breath_crystal").withStyle(ChatFormatting.GRAY)
		);
	}
}

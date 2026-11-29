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
 * 花尘弹药：装在透明小袋中的花瓣粉末，放入「缀花囊」供落芳弓自动扣除。
 */
public class FlowerDustItem extends Item {
	private final FlowerCoreType coreType;

	public FlowerDustItem(FlowerCoreType coreType, Properties properties) {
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
				Component.translatable("tooltip.floral_shadow.flower_dust").withStyle(ChatFormatting.GRAY)
		);
	}
}

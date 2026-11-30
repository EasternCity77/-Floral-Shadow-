package com.floralshadow.client.compat.jei;

import com.floralshadow.core.FlowerCoreType;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;

/**
 * 萃花台 JEI 展示配方数据：原版绑定花 ×1 + 对应花尘 ×4 -> 专属发光灵花 ×1。
 */
public record ExtractorJeiRecipe(
		Identifier id,
		FlowerCoreType coreType,
		ItemStack flower,
		ItemStack dust,
		ItemStack output
) {
}

package com.floralshadow.client.compat.jei;

import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;

import java.util.List;

/**
 * 花神石台 JEI 展示配方数据：3 个无序输入槽（落芳弓第 3 槽留空）-> 仪式产物。
 */
public record AltarJeiRecipe(
		Identifier id,
		int ritualId,
		List<List<ItemStack>> inputs,
		ItemStack output,
		boolean requiresFlowerBiome
) {
}

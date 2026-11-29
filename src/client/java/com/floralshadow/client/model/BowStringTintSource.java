package com.floralshadow.client.model;

import com.floralshadow.core.FlowerCoreType;
import com.floralshadow.item.FallingBlossomBowItem;
import com.mojang.serialization.MapCodec;
import net.minecraft.client.color.item.ItemTintSource;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;

/**
 * 落芳弓弓弦动态染色源（floral_shadow:bow_string）：
 * - 无核心或耗尽：淡棕色麻绳；
 * - 激活核心正常：对应花神核心主色（如红棘心深红）；
 * - 核心枯萎（<20%）：暗淡枯萎色。
 */
public record BowStringTintSource() implements ItemTintSource {
	public static final MapCodec<BowStringTintSource> MAP_CODEC = MapCodec.unit(new BowStringTintSource());

	@Override
	public int calculate(ItemStack stack, ClientLevel level, LivingEntity entity) {
		FlowerCoreType active = FallingBlossomBowItem.getActiveCoreType(stack);
		if (active == null) {
			return FallingBlossomBowItem.DEFAULT_STRING_COLOR;
		}
		return FallingBlossomBowItem.isCoreWithered(stack)
				? active.witheredColorArgb()
				: active.primaryColorArgb();
	}

	@Override
	public MapCodec<? extends ItemTintSource> type() {
		return MAP_CODEC;
	}
}

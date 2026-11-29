package com.floralshadow.client.model;

import com.floralshadow.item.FallingBlossomBowItem;
import com.mojang.serialization.MapCodec;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.item.properties.conditional.ConditionalItemModelProperty;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;

/**
 * 物品模型条件属性（floral_shadow:core_withered）：
 * 当落芳弓所嵌核心耐久低于 20%（枯萎预警态）时返回 true，用于切换暗淡/下垂的枯萎花瓣图层。
 */
public record CoreWitheredProperty() implements ConditionalItemModelProperty {
	public static final MapCodec<CoreWitheredProperty> MAP_CODEC = MapCodec.unit(new CoreWitheredProperty());

	@Override
	public boolean get(
			ItemStack stack,
			ClientLevel level,
			LivingEntity entity,
			int seed,
			ItemDisplayContext displayContext
	) {
		return FallingBlossomBowItem.isCoreWithered(stack);
	}

	@Override
	public MapCodec<? extends ConditionalItemModelProperty> type() {
		return MAP_CODEC;
	}
}

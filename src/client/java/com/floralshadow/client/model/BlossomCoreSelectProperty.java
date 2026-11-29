package com.floralshadow.client.model;

import com.floralshadow.core.FlowerCoreType;
import com.floralshadow.item.FallingBlossomBowItem;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.item.properties.select.SelectItemModelProperty;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;

/**
 * 物品模型选择属性（floral_shadow:blossom_core）：
 * 返回落芳弓当前「激活核心」的名称（"redthorn" 等），无核心或核心耗尽返回 "none"。
 */
public record BlossomCoreSelectProperty() implements SelectItemModelProperty<String> {
	public static final MapCodec<BlossomCoreSelectProperty> MAP_CODEC = MapCodec.unit(new BlossomCoreSelectProperty());
	public static final SelectItemModelProperty.Type<BlossomCoreSelectProperty, String> TYPE =
			SelectItemModelProperty.Type.create(MAP_CODEC, Codec.STRING);

	@Override
	public String get(
			ItemStack stack,
			ClientLevel level,
			LivingEntity entity,
			int seed,
			ItemDisplayContext displayContext
	) {
		FlowerCoreType active = FallingBlossomBowItem.getActiveCoreType(stack);
		return active != null ? active.getSerializedName() : "none";
	}

	@Override
	public Codec<String> valueCodec() {
		return Codec.STRING;
	}

	@Override
	public SelectItemModelProperty.Type<? extends SelectItemModelProperty<String>, String> type() {
		return TYPE;
	}
}

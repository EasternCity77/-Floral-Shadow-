package com.floralshadow.registry;

import com.floralshadow.FloralShadowMod;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;

/**
 * 模组自定义标签。
 */
public final class ModTags {
	public static final TagKey<Item> FLOWER_DUSTS = TagKey.create(Registries.ITEM, FloralShadowMod.id("flower_dusts"));
	public static final TagKey<Item> BLOSSOM_CORES = TagKey.create(Registries.ITEM, FloralShadowMod.id("blossom_cores"));
	public static final TagKey<Item> BLOSSOM_DEWS = TagKey.create(Registries.ITEM, FloralShadowMod.id("blossom_dews"));
	public static final TagKey<Item> SPIRIT_FLOWERS = TagKey.create(Registries.ITEM, FloralShadowMod.id("spirit_flowers"));

	private ModTags() {}
}

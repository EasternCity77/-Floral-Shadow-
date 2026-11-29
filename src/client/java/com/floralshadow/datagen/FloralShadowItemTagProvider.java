package com.floralshadow.datagen;

import com.floralshadow.core.FlowerCoreType;
import com.floralshadow.registry.ModItems;
import com.floralshadow.registry.ModTags;
import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricTagsProvider;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.Item;

import java.util.concurrent.CompletableFuture;

/**
 * 物品标签生成器：
 * - 让落芳弓完美接入原版弓附魔（力量/冲击/火矢/无限/耐久/经验修补）；
 * - 生成花尘、花神核心、凝露三大自定义标签。
 */
public class FloralShadowItemTagProvider extends FabricTagsProvider.ItemTagsProvider {
	public FloralShadowItemTagProvider(
			FabricPackOutput output,
			CompletableFuture<HolderLookup.Provider> registriesFuture
	) {
		super(output, registriesFuture);
	}

	private static ResourceKey<Item> keyOf(Item item) {
		return BuiltInRegistries.ITEM.getResourceKey(item).orElseThrow();
	}

	@Override
	protected void addTags(HolderLookup.Provider wrapperLookup) {
		// 原版附魔与武器分类兼容
		builder(ItemTags.BOW_ENCHANTABLE).add(keyOf(ModItems.FALLING_BLOSSOM_BOW));
		builder(ItemTags.DURABILITY_ENCHANTABLE).add(keyOf(ModItems.FALLING_BLOSSOM_BOW));

		// 花尘标签
		var dustTag = builder(ModTags.FLOWER_DUSTS);
		for (FlowerCoreType type : FlowerCoreType.values()) {
			dustTag.add(keyOf(ModItems.getDust(type)));
		}

		// 凝露标签
		var dewTag = builder(ModTags.BLOSSOM_DEWS);
		for (FlowerCoreType type : FlowerCoreType.values()) {
			dewTag.add(keyOf(ModItems.getDew(type)));
		}

		// 花神核心标签
		builder(ModTags.BLOSSOM_CORES).add(keyOf(ModItems.REDTHORN_HEART));
	}
}

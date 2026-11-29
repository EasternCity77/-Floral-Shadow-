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
 * 物品标签生成器（落芳弓附魔标签 + 全部花尘、凝露、灵花、花神核心标签）。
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
		builder(ItemTags.BOW_ENCHANTABLE).add(keyOf(ModItems.FALLING_BLOSSOM_BOW));
		builder(ItemTags.DURABILITY_ENCHANTABLE).add(keyOf(ModItems.FALLING_BLOSSOM_BOW));

		var dustTag = builder(ModTags.FLOWER_DUSTS);
		var dewTag = builder(ModTags.BLOSSOM_DEWS);
		var spiritTag = builder(ModTags.SPIRIT_FLOWERS);
		var coreTag = builder(ModTags.BLOSSOM_CORES);
		for (FlowerCoreType type : FlowerCoreType.values()) {
			dustTag.add(keyOf(ModItems.getDust(type)));
			dewTag.add(keyOf(ModItems.getDew(type)));
			spiritTag.add(keyOf(ModItems.getSpiritFlower(type)));
			coreTag.add(keyOf(ModItems.getCore(type)));
		}
	}
}

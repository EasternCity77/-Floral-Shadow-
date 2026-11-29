package com.floralshadow.registry;

import com.floralshadow.FloralShadowMod;
import com.floralshadow.core.FlowerCoreType;
import net.fabricmc.fabric.api.creativetab.v1.FabricCreativeModeTab;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;

/**
 * 创造模式物品栏：《花弓箭影》。
 */
public final class ModCreativeTabs {
	public static final ResourceKey<CreativeModeTab> MAIN_TAB_KEY = ResourceKey.create(
			Registries.CREATIVE_MODE_TAB,
			FloralShadowMod.id("main")
	);

	public static final CreativeModeTab MAIN_TAB = Registry.register(
			BuiltInRegistries.CREATIVE_MODE_TAB,
			MAIN_TAB_KEY,
			FabricCreativeModeTab.builder()
					.title(Component.translatable("itemGroup.floral_shadow.main"))
					.icon(() -> new ItemStack(ModItems.FALLING_BLOSSOM_BOW))
					.displayItems((params, output) -> {
						output.accept(ModItems.FALLING_BLOSSOM_BOW);
						output.accept(ModItems.REDTHORN_HEART);
						output.accept(ModItems.BLOSSOM_POUCH);

						for (FlowerCoreType type : FlowerCoreType.values()) {
							output.accept(ModItems.getDust(type));
						}
						for (FlowerCoreType type : FlowerCoreType.values()) {
							output.accept(ModItems.getDew(type));
						}
					})
					.build()
	);

	private ModCreativeTabs() {}

	public static void initialize() {
		FloralShadowMod.LOGGER.debug("Registered creative tabs for {}", FloralShadowMod.MOD_ID);
	}
}

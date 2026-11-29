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
 * 创造模式物品栏：《花弓箭影》（包含 M1 + M2 全部武器、核心、灵花、弹药、凝露与仪式方块）。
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
						// 核心武器、容器、仪式材料与方块
						output.accept(ModItems.FALLING_BLOSSOM_BOW);
						output.accept(ModItems.BLOSSOM_POUCH);
						output.accept(ModItems.SPRING_BREATH_CRYSTAL);
						output.accept(ModItems.FLORAL_EXTRACTOR_ITEM);
						output.accept(ModItems.BLOSSOM_ALTAR_ITEM);

						// 五大花神核心
						for (FlowerCoreType type : FlowerCoreType.values()) {
							output.accept(ModItems.getCore(type));
						}
						// 五种专属灵花
						for (FlowerCoreType type : FlowerCoreType.values()) {
							output.accept(ModItems.getSpiritFlower(type));
						}
						// 五种花尘
						for (FlowerCoreType type : FlowerCoreType.values()) {
							output.accept(ModItems.getDust(type));
						}
						// 五种凝露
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

package com.floralshadow.registry;

import com.floralshadow.FloralShadowMod;
import com.floralshadow.menu.BlossomAltarMenu;
import com.floralshadow.menu.BlossomPouchMenu;
import com.floralshadow.menu.BowCoreMenu;
import com.floralshadow.menu.FloralExtractorMenu;
import net.fabricmc.fabric.api.menu.v1.ExtendedMenuType;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.inventory.MenuType;

/**
 * 容器菜单类型注册表（缀花囊、落芳弓核心槽、萃花台、花神祭坛）。
 */
public final class ModMenus {
	public static final ExtendedMenuType<BlossomPouchMenu, Integer> BLOSSOM_POUCH = Registry.register(
			BuiltInRegistries.MENU,
			FloralShadowMod.id("blossom_pouch"),
			new ExtendedMenuType<>(BlossomPouchMenu::new, ByteBufCodecs.VAR_INT)
	);

	public static final ExtendedMenuType<BowCoreMenu, Integer> BOW_CORE = Registry.register(
			BuiltInRegistries.MENU,
			FloralShadowMod.id("bow_core"),
			new ExtendedMenuType<>(BowCoreMenu::new, ByteBufCodecs.VAR_INT)
	);

	public static final MenuType<FloralExtractorMenu> FLORAL_EXTRACTOR = Registry.register(
			BuiltInRegistries.MENU,
			FloralShadowMod.id("floral_extractor"),
			new MenuType<>(FloralExtractorMenu::new, FeatureFlags.VANILLA_SET)
	);

	public static final MenuType<BlossomAltarMenu> BLOSSOM_ALTAR = Registry.register(
			BuiltInRegistries.MENU,
			FloralShadowMod.id("blossom_altar"),
			new MenuType<>(BlossomAltarMenu::new, FeatureFlags.VANILLA_SET)
	);

	private ModMenus() {}

	public static void initialize() {
		FloralShadowMod.LOGGER.debug("Registered menus for {}", FloralShadowMod.MOD_ID);
	}
}

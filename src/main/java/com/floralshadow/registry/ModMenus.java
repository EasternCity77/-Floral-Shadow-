package com.floralshadow.registry;

import com.floralshadow.FloralShadowMod;
import com.floralshadow.menu.BlossomPouchMenu;
import com.floralshadow.menu.BowCoreMenu;
import net.fabricmc.fabric.api.menu.v1.ExtendedMenuType;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.codec.ByteBufCodecs;

/**
 * 容器菜单类型注册表（使用 Fabric ExtendedMenuType 同步锁定槽位索引）。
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

	private ModMenus() {}

	public static void initialize() {
		FloralShadowMod.LOGGER.debug("Registered menus for {}", FloralShadowMod.MOD_ID);
	}
}

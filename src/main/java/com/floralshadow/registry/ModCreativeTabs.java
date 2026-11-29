package com.floralshadow.registry;

import com.floralshadow.FloralShadowMod;

/**
 * 创造模式物品栏注册表（集中收纳《花弓箭影》所有物品与方块）。
 */
public final class ModCreativeTabs {
	private ModCreativeTabs() {}

	public static void initialize() {
		FloralShadowMod.LOGGER.debug("Registering creative tabs for {}", FloralShadowMod.MOD_ID);
	}
}

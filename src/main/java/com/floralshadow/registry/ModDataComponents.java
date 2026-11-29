package com.floralshadow.registry;

import com.floralshadow.FloralShadowMod;

/**
 * 自定义 Data Component 注册表（核心插槽、核心耐久与击杀统计、缀花囊内容等）。
 */
public final class ModDataComponents {
	private ModDataComponents() {}

	public static void initialize() {
		FloralShadowMod.LOGGER.debug("Registering data components for {}", FloralShadowMod.MOD_ID);
	}
}

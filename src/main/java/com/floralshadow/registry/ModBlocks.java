package com.floralshadow.registry;

import com.floralshadow.FloralShadowMod;

/**
 * 方块注册表（萃花台、花神石台、临时凋零玫瑰、临时微光方块等）。
 */
public final class ModBlocks {
	private ModBlocks() {}

	public static void initialize() {
		FloralShadowMod.LOGGER.debug("Registering blocks for {}", FloralShadowMod.MOD_ID);
	}
}

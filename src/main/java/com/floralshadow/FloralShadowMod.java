package com.floralshadow;

import com.floralshadow.registry.ModBlocks;
import com.floralshadow.registry.ModCreativeTabs;
import com.floralshadow.registry.ModDataComponents;
import com.floralshadow.registry.ModItems;
import net.fabricmc.api.ModInitializer;
import net.minecraft.resources.Identifier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * 《花弓箭影》主入口（通用/服务端安全，严禁直接引用客户端渲染类）。
 */
public class FloralShadowMod implements ModInitializer {
	public static final String MOD_ID = "floral_shadow";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	@Override
	public void onInitialize() {
		// 按依赖顺序初始化各注册表
		ModDataComponents.initialize();
		ModBlocks.initialize();
		ModItems.initialize();
		ModCreativeTabs.initialize();

		LOGGER.info("花弓箭影 (Floral Shadow) 通用模块初始化完成！");
	}

	/**
	 * 统一构造本模组的资源标识符（Minecraft 26.3 原生 Identifier）。
	 */
	public static Identifier id(String path) {
		return Identifier.fromNamespaceAndPath(MOD_ID, path);
	}
}

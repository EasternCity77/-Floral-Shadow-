package com.floralshadow.client;

import com.floralshadow.FloralShadowMod;
import com.floralshadow.client.gui.BlossomPouchScreen;
import com.floralshadow.client.gui.BowCoreScreen;
import com.floralshadow.client.gui.FloralReticleHud;
import com.floralshadow.client.model.BlossomCoreSelectProperty;
import com.floralshadow.client.model.BlossomPouchTintSource;
import com.floralshadow.client.model.BowStringTintSource;
import com.floralshadow.client.model.CoreWitheredProperty;
import com.floralshadow.client.network.ModClientNetworking;
import com.floralshadow.client.render.BlossomArrowRenderer;
import com.floralshadow.client.vfx.BlossomVortexClientManager;
import com.floralshadow.item.FallingBlossomBowItem;
import com.floralshadow.network.OpenBowCoreGuiPayload;
import com.floralshadow.registry.ModEntities;
import com.floralshadow.registry.ModMenus;
import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.color.item.ItemTintSources;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraft.client.renderer.item.properties.conditional.ConditionalItemModelProperties;
import net.minecraft.client.renderer.item.properties.select.SelectItemModelProperties;

/**
 * 《花弓箭影》客户端入口（按键绑定、GUI 屏幕、实体渲染、模型属性/染色与粒子特效）。
 */
public class FloralShadowClient implements ClientModInitializer {
	public static KeyMapping OPEN_BOW_CORE_KEY;

	@Override
	public void onInitializeClient() {
		// 1. 注册容器 GUI 屏幕
		MenuScreens.register(ModMenus.BLOSSOM_POUCH, BlossomPouchScreen::new);
		MenuScreens.register(ModMenus.BOW_CORE, BowCoreScreen::new);

		// 2. 注册实体渲染器
		EntityRendererRegistry.register(ModEntities.BLOSSOM_ARROW, BlossomArrowRenderer::new);

		// 3. 注册 26.3 分层动态模型属性与染色源（为 M3 3D 渲染保留同一状态契约）
		SelectItemModelProperties.ID_MAPPER.put(FloralShadowMod.id("blossom_core"), BlossomCoreSelectProperty.TYPE);
		ConditionalItemModelProperties.ID_MAPPER.put(FloralShadowMod.id("core_withered"), CoreWitheredProperty.MAP_CODEC);
		ItemTintSources.ID_MAPPER.put(FloralShadowMod.id("bow_string"), BowStringTintSource.MAP_CODEC);
		ItemTintSources.ID_MAPPER.put(FloralShadowMod.id("pouch_embroidery"), BlossomPouchTintSource.MAP_CODEC);

		// 4. 注册快捷键（默认 G 键打开落芳弓核心插槽，可在按键设置中自定义修改）
		KeyMapping.Category keyCategory = KeyMapping.Category.register(FloralShadowMod.id("main"));
		OPEN_BOW_CORE_KEY = KeyMappingHelper.registerKeyMapping(new KeyMapping(
				"key.floral_shadow.open_bow_core",
				InputConstants.Type.KEYBOARD,
				InputConstants.KEY_G,
				keyCategory
		));

		ClientTickEvents.END_CLIENT_TICK.register(client -> {
			while (OPEN_BOW_CORE_KEY.consumeClick()) {
				if (client.player != null
						&& client.gui.screen() == null
						&& client.player.getMainHandItem().getItem() instanceof FallingBlossomBowItem) {
					ClientPlayNetworking.send(new OpenBowCoreGuiPayload());
				}
			}
			// 驱动本地射手的「蓄力聚雾 → 满蓄气流物理吹散」实时粒子引擎
			BlossomVortexClientManager.tick(client);
		});

		// 5. 注册客户端 S2C 特效广播接收器与花瓣光圈动态准星 HUD（紧贴原版准星之后渲染）
		ModClientNetworking.initialize();
		HudElementRegistry.attachElementAfter(
				VanillaHudElements.CROSSHAIR,
				FloralShadowMod.id("floral_reticle"),
				FloralReticleHud::render
		);

		FloralShadowMod.LOGGER.info("花弓箭影 (Floral Shadow) 客户端模块初始化完成！");
	}
}

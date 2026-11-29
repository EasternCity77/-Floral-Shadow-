package com.floralshadow.client;

import com.floralshadow.FloralShadowMod;
import net.fabricmc.api.ClientModInitializer;

/**
 * 《花弓箭影》客户端入口（按键绑定、粒子工厂、自定义渲染器、GUI 界面与网络特效接收）。
 */
public class FloralShadowClient implements ClientModInitializer {
	@Override
	public void onInitializeClient() {
		FloralShadowMod.LOGGER.info("花弓箭影 (Floral Shadow) 客户端模块初始化完成！");
	}
}

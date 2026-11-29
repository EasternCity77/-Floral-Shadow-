package com.floralshadow.datagen;

import net.fabricmc.fabric.api.datagen.v1.DataGeneratorEntrypoint;
import net.fabricmc.fabric.api.datagen.v1.FabricDataGenerator;

/**
 * 《花弓箭影》数据生成入口（自动生成物品模型、配方、标签与中英文翻译文件）。
 */
public class FloralShadowDataGenerator implements DataGeneratorEntrypoint {
	@Override
	public void onInitializeDataGenerator(FabricDataGenerator fabricDataGenerator) {
		FabricDataGenerator.Pack pack = fabricDataGenerator.createPack();
		// M1 起在此注册语言、模型、标签与配方 Provider
	}
}

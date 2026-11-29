package com.floralshadow.datagen;

import net.fabricmc.fabric.api.datagen.v1.DataGeneratorEntrypoint;
import net.fabricmc.fabric.api.datagen.v1.FabricDataGenerator;

/**
 * 《花弓箭影》数据生成入口（自动生成中英文翻译文件与物品标签）。
 */
public class FloralShadowDataGenerator implements DataGeneratorEntrypoint {
	@Override
	public void onInitializeDataGenerator(FabricDataGenerator fabricDataGenerator) {
		FabricDataGenerator.Pack pack = fabricDataGenerator.createPack();
		pack.addProvider(FloralShadowZhLangProvider::new);
		pack.addProvider(FloralShadowEnLangProvider::new);
		pack.addProvider(FloralShadowItemTagProvider::new);
	}
}

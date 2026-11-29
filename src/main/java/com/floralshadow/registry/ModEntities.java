package com.floralshadow.registry;

import com.floralshadow.FloralShadowMod;
import com.floralshadow.entity.BlossomArrowEntity;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;

/**
 * 自定义实体注册表（M1：花神箭矢；M2 将加入迷雾区域实体、召唤小僵尸等）。
 */
public final class ModEntities {
	public static final ResourceKey<EntityType<?>> BLOSSOM_ARROW_KEY = ResourceKey.create(
			Registries.ENTITY_TYPE,
			FloralShadowMod.id("blossom_arrow")
	);

	public static final EntityType<BlossomArrowEntity> BLOSSOM_ARROW = Registry.register(
			BuiltInRegistries.ENTITY_TYPE,
			BLOSSOM_ARROW_KEY,
			EntityType.Builder.<BlossomArrowEntity>of(BlossomArrowEntity::new, MobCategory.MISC)
					.sized(0.5F, 0.5F)
					.clientTrackingRange(4)
					.updateInterval(20)
					.build(BLOSSOM_ARROW_KEY)
	);

	private ModEntities() {}

	public static void initialize() {
		FloralShadowMod.LOGGER.debug("Registered entities for {}", FloralShadowMod.MOD_ID);
	}
}

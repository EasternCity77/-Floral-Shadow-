package com.floralshadow.registry;

import com.floralshadow.FloralShadowMod;
import com.floralshadow.entity.BlossomArrowEntity;
import com.floralshadow.entity.BlossomMistCloudEntity;
import com.floralshadow.entity.SummonedMinionEntity;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;

/**
 * 自定义实体注册表（落芳箭、眠花迷雾云、枯荣召唤小僵尸）。
 */
public final class ModEntities {
	public static final EntityType<BlossomArrowEntity> BLOSSOM_ARROW = register(
			"blossom_arrow",
			EntityType.Builder.<BlossomArrowEntity>of(BlossomArrowEntity::new, MobCategory.MISC)
					.sized(0.5F, 0.5F)
					.clientTrackingRange(8)
					.updateInterval(1)
	);

	public static final EntityType<BlossomMistCloudEntity> BLOSSOM_MIST = register(
			"blossom_mist",
			EntityType.Builder.<BlossomMistCloudEntity>of(BlossomMistCloudEntity::new, MobCategory.MISC)
					.sized(6.0F, 0.5F)
					.clientTrackingRange(8)
					.updateInterval(10)
	);

	public static final EntityType<SummonedMinionEntity> SUMMONED_MINION = register(
			"summoned_minion",
			EntityType.Builder.<SummonedMinionEntity>of(SummonedMinionEntity::new, MobCategory.CREATURE)
					.sized(0.6F, 1.95F)
					.clientTrackingRange(8)
					.updateInterval(3)
	);

	private ModEntities() {}

	private static <T extends Entity> EntityType<T> register(String path, EntityType.Builder<T> builder) {
		ResourceKey<EntityType<?>> key = ResourceKey.create(Registries.ENTITY_TYPE, FloralShadowMod.id(path));
		return Registry.register(BuiltInRegistries.ENTITY_TYPE, key, builder.build(key));
	}

	public static void initialize() {
		FabricDefaultAttributeRegistry.register(SUMMONED_MINION, SummonedMinionEntity.createMinionAttributes());
		FloralShadowMod.LOGGER.debug("Registered entities for {}", FloralShadowMod.MOD_ID);
	}
}

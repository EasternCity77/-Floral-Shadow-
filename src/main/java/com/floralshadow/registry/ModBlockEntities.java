package com.floralshadow.registry;

import com.floralshadow.FloralShadowMod;
import com.floralshadow.block.entity.BlossomAltarBlockEntity;
import com.floralshadow.block.entity.FloralExtractorBlockEntity;
import net.fabricmc.fabric.api.object.builder.v1.block.entity.FabricBlockEntityTypeBuilder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.block.entity.BlockEntityType;

/**
 * 方块实体注册表（萃花台、花神石台）。
 */
public final class ModBlockEntities {
	public static final BlockEntityType<FloralExtractorBlockEntity> FLORAL_EXTRACTOR = Registry.register(
			BuiltInRegistries.BLOCK_ENTITY_TYPE,
			FloralShadowMod.id("floral_extractor"),
			FabricBlockEntityTypeBuilder.create(FloralExtractorBlockEntity::new, ModBlocks.FLORAL_EXTRACTOR).build()
	);

	public static final BlockEntityType<BlossomAltarBlockEntity> BLOSSOM_ALTAR = Registry.register(
			BuiltInRegistries.BLOCK_ENTITY_TYPE,
			FloralShadowMod.id("blossom_altar"),
			FabricBlockEntityTypeBuilder.create(BlossomAltarBlockEntity::new, ModBlocks.BLOSSOM_ALTAR).build()
	);

	private ModBlockEntities() {}

	public static void initialize() {
		FloralShadowMod.LOGGER.debug("Registered block entities for {}", FloralShadowMod.MOD_ID);
	}
}

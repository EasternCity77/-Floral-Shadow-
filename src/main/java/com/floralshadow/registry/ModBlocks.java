package com.floralshadow.registry;

import com.floralshadow.FloralShadowMod;
import com.floralshadow.block.BlossomAltarBlock;
import com.floralshadow.block.FloralExtractorBlock;
import com.floralshadow.block.TemporarySunlightOrbBlock;
import com.floralshadow.block.TemporaryWitherRoseBlock;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;

import java.util.function.Function;

/**
 * 方块注册表（萃花台、花神石台、临时凋零玫瑰、临时圣光微粒）。
 */
public final class ModBlocks {
	public static final FloralExtractorBlock FLORAL_EXTRACTOR = register(
			"floral_extractor",
			FloralExtractorBlock::new,
			BlockBehaviour.Properties.of()
					.strength(2.0F, 6.0F)
					.sound(SoundType.WOOD)
					.noOcclusion()
					.lightLevel(state -> state.getValue(FloralExtractorBlock.WORKING) ? 9 : 0)
	);

	public static final BlossomAltarBlock BLOSSOM_ALTAR = register(
			"blossom_altar",
			BlossomAltarBlock::new,
			BlockBehaviour.Properties.of()
					.strength(2.0F, 6.0F)
					.requiresCorrectToolForDrops()
					.sound(SoundType.STONE)
					.noOcclusion()
					.lightLevel(state -> state.getValue(BlossomAltarBlock.ACTIVE) ? 13 : 0)
	);

	public static final TemporaryWitherRoseBlock TEMPORARY_WITHER_ROSE = register(
			"temporary_wither_rose",
			TemporaryWitherRoseBlock::new,
			BlockBehaviour.Properties.of()
					.strength(-1.0F, 3600000.0F)
					.noCollision()
					.noOcclusion()
					.noLootTable()
					.sound(SoundType.GRASS)
	);

	public static final TemporarySunlightOrbBlock TEMPORARY_SUNLIGHT_ORB = register(
			"temporary_sunlight_orb",
			TemporarySunlightOrbBlock::new,
			BlockBehaviour.Properties.of()
					.instabreak()
					.noCollision()
					.noOcclusion()
					.replaceable()
					.noLootTable()
					.lightLevel(state -> 15)
	);

	private ModBlocks() {}

	private static <T extends Block> T register(
			String path,
			Function<BlockBehaviour.Properties, T> factory,
			BlockBehaviour.Properties properties
	) {
		ResourceKey<Block> key = ResourceKey.create(Registries.BLOCK, FloralShadowMod.id(path));
		T block = factory.apply(properties.setId(key));
		return Registry.register(BuiltInRegistries.BLOCK, key, block);
	}

	public static void initialize() {
		FloralShadowMod.LOGGER.debug("Registered blocks for {}", FloralShadowMod.MOD_ID);
	}
}

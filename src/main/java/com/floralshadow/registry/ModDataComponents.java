package com.floralshadow.registry;

import com.floralshadow.FloralShadowMod;
import com.mojang.serialization.Codec;
import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.world.item.component.ItemContainerContents;

import java.util.function.UnaryOperator;

/**
 * 自定义 Data Component 注册表。
 * 所有视觉与玩法状态统一通过标准组件同步，方便后期无缝切换为 3D SpecialModelRenderer。
 */
public final class ModDataComponents {
	/**
	 * 落芳弓中镶嵌的花神核心（最多 1 个物品，完整保留核心耐久与击杀数等数据）。
	 */
	public static final DataComponentType<ItemContainerContents> BLOSSOM_CORE = register(
			"blossom_core",
			builder -> builder
					.persistent(ItemContainerContents.CODEC)
					.networkSynchronized(ItemContainerContents.STREAM_CODEC)
	);

	/**
	 * 缀花囊内存储的 9 格花尘。
	 */
	public static final DataComponentType<ItemContainerContents> POUCH_CONTENTS = register(
			"pouch_contents",
			builder -> builder
					.persistent(ItemContainerContents.CODEC)
					.networkSynchronized(ItemContainerContents.STREAM_CODEC)
	);

	/**
	 * 红棘心核心累计击杀数（每 10 杀提升 1% 暴击率，上限 400 杀 = 40%）。
	 */
	public static final DataComponentType<Integer> CORE_KILLS = register(
			"core_kills",
			builder -> builder
					.persistent(Codec.INT)
					.networkSynchronized(ByteBufCodecs.VAR_INT)
	);

	private ModDataComponents() {}

	private static <T> DataComponentType<T> register(String name, UnaryOperator<DataComponentType.Builder<T>> operator) {
		return Registry.register(
				BuiltInRegistries.DATA_COMPONENT_TYPE,
				FloralShadowMod.id(name),
				operator.apply(DataComponentType.builder()).build()
		);
	}

	public static void initialize() {
		FloralShadowMod.LOGGER.debug("Registered data components for {}", FloralShadowMod.MOD_ID);
	}
}

package com.floralshadow.core;

import com.mojang.serialization.Codec;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.ByIdMap;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;

import java.util.function.IntFunction;

/**
 * 五大花神核心统一枚举（全模组唯一数据源，涵盖配色、原版花绑定与花尘产出倍率）。
 */
public enum FlowerCoreType implements StringRepresentable {
	REDTHORN(0, "redthorn", 0xD92038, 0x7A2B36, 0xFF5C72, Items.ROSE_BUSH, 4),
	SLUMBER(1, "slumber", 0x9B4DCA, 0x573B66, 0xC77DFF, Items.ALLIUM, 4),
	ORCHID(2, "orchid", 0x4FC3F7, 0x3D6A7D, 0x8CE3FF, Items.BLUE_ORCHID, 4),
	SUN_EMBER(3, "sun_ember", 0xFFB830, 0x8F753D, 0xFFE27A, Items.SUNFLOWER, 4),
	WITHER_CURSE(4, "wither_curse", 0x4E3659, 0x29232C, 0x8B5EA8, Items.WITHER_ROSE, 8);

	public static final Codec<FlowerCoreType> CODEC = StringRepresentable.fromEnum(FlowerCoreType::values);
	public static final IntFunction<FlowerCoreType> BY_ID = ByIdMap.continuous(
			FlowerCoreType::id, values(), ByIdMap.OutOfBoundsStrategy.ZERO
	);
	public static final StreamCodec<ByteBuf, FlowerCoreType> STREAM_CODEC = ByteBufCodecs.idMapper(BY_ID, FlowerCoreType::id);

	private final int id;
	private final String name;
	private final int primaryColor;
	private final int witheredColor;
	private final int glowColor;
	private final Item vanillaFlower;
	private final int dustCraftCount;

	FlowerCoreType(
			int id,
			String name,
			int primaryColor,
			int witheredColor,
			int glowColor,
			Item vanillaFlower,
			int dustCraftCount
	) {
		this.id = id;
		this.name = name;
		this.primaryColor = primaryColor;
		this.witheredColor = witheredColor;
		this.glowColor = glowColor;
		this.vanillaFlower = vanillaFlower;
		this.dustCraftCount = dustCraftCount;
	}

	public int id() {
		return this.id;
	}

	public int primaryColor() {
		return this.primaryColor;
	}

	/**
	 * 核心耐久低于 20% 时使用的暗淡枯萎色。
	 */
	public int witheredColor() {
		return this.witheredColor;
	}

	/**
	 * 满蓄发光 / 暴击粒子高亮色。
	 */
	public int glowColor() {
		return this.glowColor;
	}

	/**
	 * 绑定的唯一原版花（避免重名冲突）。
	 */
	public Item vanillaFlower() {
		return this.vanillaFlower;
	}

	/**
	 * 1 朵原版花在工作台可合成的花尘数量。
	 */
	public int dustCraftCount() {
		return this.dustCraftCount;
	}

	/**
	 * 带不透明 Alpha 通道的 ARGB 颜色（供客户端染色 TintSource 使用）。
	 */
	public int primaryColorArgb() {
		return 0xFF000000 | this.primaryColor;
	}

	public int witheredColorArgb() {
		return 0xFF000000 | this.witheredColor;
	}

	public String translationKeyPrefix() {
		return "core.floral_shadow." + this.name;
	}

	@Override
	public String getSerializedName() {
		return this.name;
	}
}

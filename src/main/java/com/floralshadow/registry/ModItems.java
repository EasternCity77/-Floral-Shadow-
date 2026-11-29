package com.floralshadow.registry;

import com.floralshadow.FloralShadowMod;
import com.floralshadow.core.FlowerCoreType;
import com.floralshadow.item.BlossomCoreItem;
import com.floralshadow.item.BlossomDewItem;
import com.floralshadow.item.BlossomPouchItem;
import com.floralshadow.item.FallingBlossomBowItem;
import com.floralshadow.item.FlowerDustItem;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;

import java.util.Collections;
import java.util.EnumMap;
import java.util.Map;
import java.util.function.Function;

/**
 * 物品注册表（M1：落芳弓、缀花囊、5 种花尘、5 种可堆叠凝露、红棘心核心）。
 */
public final class ModItems {
	private static final EnumMap<FlowerCoreType, FlowerDustItem> DUST_BY_TYPE = new EnumMap<>(FlowerCoreType.class);
	private static final EnumMap<FlowerCoreType, BlossomDewItem> DEW_BY_TYPE = new EnumMap<>(FlowerCoreType.class);
	private static final EnumMap<FlowerCoreType, BlossomCoreItem> CORE_BY_TYPE = new EnumMap<>(FlowerCoreType.class);

	// 武器与容器
	public static final FallingBlossomBowItem FALLING_BLOSSOM_BOW = register(
			"falling_blossom_bow",
			FallingBlossomBowItem::new,
			new Item.Properties()
					.durability(FallingBlossomBowItem.MAX_DURABILITY)
					.rarity(Rarity.EPIC)
					.enchantable(1)
	);

	public static final BlossomPouchItem BLOSSOM_POUCH = register(
			"blossom_pouch",
			BlossomPouchItem::new,
			new Item.Properties()
					.stacksTo(1)
					.rarity(Rarity.UNCOMMON)
	);

	// 5 种花尘（堆叠 64）
	public static final FlowerDustItem REDTHORN_FLOWER_DUST = registerDust(FlowerCoreType.REDTHORN);
	public static final FlowerDustItem SLUMBER_FLOWER_DUST = registerDust(FlowerCoreType.SLUMBER);
	public static final FlowerDustItem ORCHID_FLOWER_DUST = registerDust(FlowerCoreType.ORCHID);
	public static final FlowerDustItem SUN_EMBER_FLOWER_DUST = registerDust(FlowerCoreType.SUN_EMBER);
	public static final FlowerDustItem WITHER_CURSE_FLOWER_DUST = registerDust(FlowerCoreType.WITHER_CURSE);

	// 5 种凝露（堆叠 16，支持酿造台酿造与铁砧多瓶批量修复核心）
	public static final BlossomDewItem REDTHORN_BLOSSOM_DEW = registerDew(FlowerCoreType.REDTHORN);
	public static final BlossomDewItem SLUMBER_BLOSSOM_DEW = registerDew(FlowerCoreType.SLUMBER);
	public static final BlossomDewItem ORCHID_BLOSSOM_DEW = registerDew(FlowerCoreType.ORCHID);
	public static final BlossomDewItem SUN_EMBER_BLOSSOM_DEW = registerDew(FlowerCoreType.SUN_EMBER);
	public static final BlossomDewItem WITHER_CURSE_BLOSSOM_DEW = registerDew(FlowerCoreType.WITHER_CURSE);

	// M1 首位花神核心：红棘心（独立 250 耐久）
	public static final BlossomCoreItem REDTHORN_HEART = registerCore("redthorn_heart", FlowerCoreType.REDTHORN);

	private ModItems() {}

	private static FlowerDustItem registerDust(FlowerCoreType type) {
		FlowerDustItem item = register(
				type.getSerializedName() + "_flower_dust",
				props -> new FlowerDustItem(type, props),
				new Item.Properties().stacksTo(64)
		);
		DUST_BY_TYPE.put(type, item);
		return item;
	}

	private static BlossomDewItem registerDew(FlowerCoreType type) {
		BlossomDewItem item = register(
				type.getSerializedName() + "_blossom_dew",
				props -> new BlossomDewItem(type, props),
				new Item.Properties().stacksTo(16).rarity(Rarity.UNCOMMON)
		);
		DEW_BY_TYPE.put(type, item);
		return item;
	}

	private static BlossomCoreItem registerCore(String id, FlowerCoreType type) {
		BlossomCoreItem item = register(
				id,
				props -> new BlossomCoreItem(type, props),
				new Item.Properties()
						.durability(BlossomCoreItem.MAX_DURABILITY)
						.rarity(Rarity.RARE)
		);
		CORE_BY_TYPE.put(type, item);
		return item;
	}

	private static <T extends Item> T register(String path, Function<Item.Properties, T> factory, Item.Properties properties) {
		ResourceKey<Item> key = ResourceKey.create(Registries.ITEM, FloralShadowMod.id(path));
		T item = factory.apply(properties.setId(key));
		return Registry.register(BuiltInRegistries.ITEM, key, item);
	}

	public static FlowerDustItem getDust(FlowerCoreType type) {
		return DUST_BY_TYPE.get(type);
	}

	public static BlossomDewItem getDew(FlowerCoreType type) {
		return DEW_BY_TYPE.get(type);
	}

	public static BlossomCoreItem getCore(FlowerCoreType type) {
		return CORE_BY_TYPE.get(type);
	}

	public static Map<FlowerCoreType, FlowerDustItem> allDusts() {
		return Collections.unmodifiableMap(DUST_BY_TYPE);
	}

	public static Map<FlowerCoreType, BlossomDewItem> allDews() {
		return Collections.unmodifiableMap(DEW_BY_TYPE);
	}

	public static Map<FlowerCoreType, BlossomCoreItem> allCores() {
		return Collections.unmodifiableMap(CORE_BY_TYPE);
	}

	public static void initialize() {
		FloralShadowMod.LOGGER.debug("Registered items for {}", FloralShadowMod.MOD_ID);
	}
}

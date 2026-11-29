package com.floralshadow.datagen;

import com.floralshadow.registry.ModItems;
import com.floralshadow.registry.ModMobEffects;
import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricLanguageProvider;
import net.minecraft.core.HolderLookup;

import java.util.concurrent.CompletableFuture;

/**
 * 英文（en_us）语言文件生成器。
 */
public class FloralShadowEnLangProvider extends FabricLanguageProvider {
	public FloralShadowEnLangProvider(
			FabricPackOutput packOutput,
			CompletableFuture<HolderLookup.Provider> registryLookup
	) {
		super(packOutput, "en_us", registryLookup);
	}

	@Override
	public void generateTranslations(HolderLookup.Provider registryLookup, TranslationBuilder builder) {
		builder.add("itemGroup.floral_shadow.main", "Floral Shadow");
		builder.add("tag.item.floral_shadow.flower_dusts", "Flower Dusts");
		builder.add("tag.item.floral_shadow.blossom_cores", "Flower God Cores");
		builder.add("tag.item.floral_shadow.blossom_dews", "Blossom Dews");
		builder.add("key.category.floral_shadow.main", "Floral Shadow");
		builder.add("key.floral_shadow.open_bow_core", "Open Falling Blossom Bow Core Slot");

		builder.add("container.floral_shadow.blossom_pouch", "Blossom Pouch");
		builder.add("container.floral_shadow.bow_core", "Falling Blossom Bow Core");

		builder.add(ModItems.FALLING_BLOSSOM_BOW, "Falling Blossom Bow");
		builder.add(ModItems.BLOSSOM_POUCH, "Blossom Pouch");
		builder.add(ModItems.REDTHORN_HEART, "Redthorn Heart");

		builder.add(ModItems.REDTHORN_FLOWER_DUST, "Redthorn Flower Dust");
		builder.add(ModItems.SLUMBER_FLOWER_DUST, "Slumber Flower Dust");
		builder.add(ModItems.ORCHID_FLOWER_DUST, "Orchid Flower Dust");
		builder.add(ModItems.SUN_EMBER_FLOWER_DUST, "Sun Ember Flower Dust");
		builder.add(ModItems.WITHER_CURSE_FLOWER_DUST, "Wither Curse Flower Dust");

		builder.add(ModItems.REDTHORN_BLOSSOM_DEW, "Redthorn Dew");
		builder.add(ModItems.SLUMBER_BLOSSOM_DEW, "Slumber Dew");
		builder.add(ModItems.ORCHID_BLOSSOM_DEW, "Orchid Dew");
		builder.add(ModItems.SUN_EMBER_BLOSSOM_DEW, "Sun Ember Dew");
		builder.add(ModItems.WITHER_CURSE_BLOSSOM_DEW, "Wither Curse Dew");

		builder.add("core.floral_shadow.redthorn.dust_short", "Redthorn Dust");
		builder.add("core.floral_shadow.slumber.dust_short", "Slumber Dust");
		builder.add("core.floral_shadow.orchid.dust_short", "Orchid Dust");
		builder.add("core.floral_shadow.sun_ember.dust_short", "Sun Ember Dust");
		builder.add("core.floral_shadow.wither_curse.dust_short", "Wither Curse Dust");

		builder.add(ModMobEffects.BLEEDING.value(), "Bleeding");
		builder.add("entity.floral_shadow.blossom_arrow", "Blossom Arrow");

		builder.add("death.attack.floral_shadow.bleeding", "%1$s bled out");
		builder.add("death.attack.floral_shadow.bleeding.player", "%1$s bled out from %2$s's Redthorn");
		builder.add("death.attack.floral_shadow.blossom_arrow", "%1$s was pierced by a Blossom Arrow");
		builder.add("death.attack.floral_shadow.blossom_arrow.player", "%1$s was shot by %2$s's Falling Blossom Bow");

		builder.add("tooltip.floral_shadow.flower_dust", "Store in a Blossom Pouch to supply Falling Blossom Bow");
		builder.add("tooltip.floral_shadow.blossom_dew", "Anvil repair: restores %1$s core durability for %2$s XP levels per bottle (stackable, no penalty)");
		builder.add("tooltip.floral_shadow.core_durability", "Core Durability: %1$s / %2$s");
		builder.add("tooltip.floral_shadow.core_withered", "Warning: Core is withering (<20%), repair with Dew soon");
		builder.add("tooltip.floral_shadow.core_depleted", "Core depleted! Remove via GUI and repair on an Anvil with Dew");
		builder.add("tooltip.floral_shadow.redthorn_crit", "Redthorn Crit: %1$s%% / 40%% (%2$s kills)");
		builder.add("tooltip.floral_shadow.redthorn_desc", "Physical Burst · 10s Bleed (max 2) · Full-charge 3x Split · Kill Crit Scaling");
		builder.add("tooltip.floral_shadow.bow_no_core", "No Core Socketed (uses regular arrows)");
		builder.add("tooltip.floral_shadow.bow_socketed_core", "Socketed Core: ");
		builder.add("tooltip.floral_shadow.status_active", "[Active]");
		builder.add("tooltip.floral_shadow.status_withered", "[Withered]");
		builder.add("tooltip.floral_shadow.status_depleted", "[Depleted]");
		builder.add("tooltip.floral_shadow.bow_open_gui_hint", "Hold in main hand and press [G] to open Core Slot");
		builder.add("tooltip.floral_shadow.pouch_empty", "Empty (Right-click to store Flower Dust)");
		builder.add("tooltip.floral_shadow.pouch_total", "Total Flower Dust: %1$s");
		builder.add("tooltip.floral_shadow.pouch_hint", "Keep in inventory to auto-feed Falling Blossom Bow (hotbar first)");

		builder.add("gui.floral_shadow.bow_core.empty", "Insert a Flower God Core");
		builder.add("gui.floral_shadow.bow_core.depleted", "Core depleted - remove & repair with Dew");
		builder.add("gui.floral_shadow.bow_core.durability", "Core Durability: %1$s / %2$s");
		builder.add("message.floral_shadow.missing_flower_dust", "Missing %1$s in your Blossom Pouch!");
		builder.add("message.floral_shadow.core_depleted_hint", "Core depleted - firing regular arrows (press G to remove & repair)");
		builder.add("message.floral_shadow.core_just_depleted", "Flower Core depleted! Press G to remove and repair with Dew");
		builder.add("message.floral_shadow.redthorn_crit_up", "Redthorn Crit Chance increased to %1$s%% (%2$s kills)");
	}
}

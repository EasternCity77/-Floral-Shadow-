package com.floralshadow.datagen;

import com.floralshadow.registry.ModBlocks;
import com.floralshadow.registry.ModItems;
import com.floralshadow.registry.ModMobEffects;
import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricLanguageProvider;
import net.minecraft.core.HolderLookup;

import java.util.concurrent.CompletableFuture;

/**
 * 英文（en_us）语言文件生成器（M1 + M2 全量翻译）。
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
		builder.add("tag.item.floral_shadow.spirit_flowers", "Spirit Flowers");
		builder.add("key.category.floral_shadow.main", "Floral Shadow");
		builder.add("key.floral_shadow.open_bow_core", "Open Falling Blossom Bow Core Slot");

		builder.add("container.floral_shadow.blossom_pouch", "Blossom Pouch");
		builder.add("container.floral_shadow.bow_core", "Falling Blossom Bow Core");
		builder.add("container.floral_shadow.floral_extractor", "Floral Extractor");
		builder.add("container.floral_shadow.blossom_altar", "Blossom Altar");

		builder.add(ModBlocks.FLORAL_EXTRACTOR, "Floral Extractor");
		builder.add(ModBlocks.BLOSSOM_ALTAR, "Blossom Altar");
		builder.add(ModBlocks.TEMPORARY_WITHER_ROSE, "Flower of Death");
		builder.add(ModBlocks.TEMPORARY_SUNLIGHT_ORB, "Sunlight Mote");

		builder.add(ModItems.FALLING_BLOSSOM_BOW, "Falling Blossom Bow");
		builder.add(ModItems.BLOSSOM_POUCH, "Blossom Pouch");
		builder.add(ModItems.SPRING_BREATH_CRYSTAL, "Spring Breath Crystal");

		builder.add(ModItems.REDTHORN_HEART, "Redthorn Heart");
		builder.add(ModItems.SLUMBER_SEED, "Slumber Seed");
		builder.add(ModItems.ORCHID_SOUL, "Orchid Soul");
		builder.add(ModItems.SUN_EMBER, "Sun Ember");
		builder.add(ModItems.WITHER_CURSE, "Wither Curse");

		builder.add(ModItems.CRIMSON_ROSE, "Crimson Spirit Rose");
		builder.add(ModItems.SLUMBER_POPPY, "Slumber Spirit Bloom");
		builder.add(ModItems.SPIRIT_ORCHID, "Spirit Blue Orchid");
		builder.add(ModItems.SOLAR_SUNFLOWER, "Solar Spirit Sunflower");
		builder.add(ModItems.WITHERED_ROSE, "Cursed Spirit Rose");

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
		builder.add(ModMobEffects.SLEEP.value(), "Slumber");
		builder.add(ModMobEffects.SLEEP_IMMUNITY.value(), "Slumber Immunity");
		builder.add(ModMobEffects.CONFUSION.value(), "Confusion");
		builder.add(ModMobEffects.BOUNTY_MARK.value(), "Blossom Bounty");
		builder.add(ModMobEffects.SUNBURN.value(), "Sunburn");
		builder.add("entity.floral_shadow.blossom_arrow", "Blossom Arrow");
		builder.add("entity.floral_shadow.blossom_mist", "Slumber Mist");
		builder.add("entity.floral_shadow.summoned_minion", "Withered Minion");

		builder.add("death.attack.floral_shadow.bleeding", "%1$s bled out");
		builder.add("death.attack.floral_shadow.bleeding.player", "%1$s bled out from %2$s's Redthorn");
		builder.add("death.attack.floral_shadow.blossom_arrow", "%1$s was pierced by a Blossom Arrow");
		builder.add("death.attack.floral_shadow.blossom_arrow.player", "%1$s was shot by %2$s's Falling Blossom Bow");
		builder.add("death.attack.floral_shadow.sunburn", "%1$s was scorched by sunlight");
		builder.add("death.attack.floral_shadow.sunburn.player", "%1$s was scorched by %2$s's Sun Ember");
		builder.add("death.attack.floral_shadow.orchid_purify", "%1$s was purified by Orchid light");
		builder.add("death.attack.floral_shadow.orchid_purify.player", "%1$s was purified by %2$s's Orchid Soul");

		builder.add("tooltip.floral_shadow.flower_dust", "Store in a Blossom Pouch to supply Falling Blossom Bow");
		builder.add("tooltip.floral_shadow.blossom_dew", "Anvil repair: restores %1$s core durability for %2$s XP levels per bottle (stackable, no penalty)");
		builder.add("tooltip.floral_shadow.spirit_flower", "Infused in a Floral Extractor; combine with Spring Breath Crystal & catalyst at a Blossom Altar to forge a Core");
		builder.add("tooltip.floral_shadow.spring_breath_crystal", "Forged at a Blossom Altar in Flower Forest or Sunflower Plains; catalyst for Falling Blossom Bow and Cores");
		builder.add("tooltip.floral_shadow.core_durability", "Core Durability: %1$s / %2$s");
		builder.add("tooltip.floral_shadow.core_withered", "Warning: Core is withering (<20%), repair with Dew soon");
		builder.add("tooltip.floral_shadow.core_depleted", "Core depleted! Remove via GUI and repair on an Anvil with Dew");
		builder.add("tooltip.floral_shadow.redthorn_crit", "Redthorn Crit: %1$s%% / 40%% (%2$s kills)");
		builder.add("tooltip.floral_shadow.core_desc.redthorn", "Physical Burst · 10s Bleed (max 2) · Full-charge 3x Split · Kill Crit Scaling");
		builder.add("tooltip.floral_shadow.core_desc.slumber", "Crowd Control · 5s Sleep (10s immunity) into 2s Confusion · Block hit creates 20s slow mist");
		builder.add("tooltip.floral_shadow.core_desc.orchid", "Support & Heal · Heals/cleanses allies without harm, true dmg to Undead · Full-charge group Regen II · Bounty flower drop");
		builder.add("tooltip.floral_shadow.core_desc.sun_ember", "Solar Mastery · 10s Sunburn in daylight (+50% vs Undead) · +30% day / -20% night draw · Grows glow lichen & light orbs");
		builder.add("tooltip.floral_shadow.core_desc.wither_curse", "Dark Curse · 5s Wither & temporary Wither Rose · Kills raise loyal baby zombies (max 2) · Attracts undead in hotbar");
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
		builder.add("gui.floral_shadow.bow_core.active_named", "%1$s · %2$s/%3$s");
		builder.add("gui.floral_shadow.bow_core.withered_named", "⚠ %1$s Withering (%2$s/%3$s)");
		builder.add("gui.floral_shadow.bow_core.redthorn_status", "%1$s · %2$s/%3$s · Crit %4$s%%");
		builder.add("gui.floral_shadow.bow_core.sun_day", "%1$s · %2$s/%3$s · Sun +30%%");
		builder.add("gui.floral_shadow.bow_core.sun_night", "%1$s · %2$s/%3$s · Night -20%%");
		builder.add("gui.floral_shadow.bow_core.guide.title", "✿ Falling Blossom Bow Core Guide");
		builder.add("gui.floral_shadow.bow_core.guide.swap", "• Press [G] anytime to hot-swap Flower God Cores");
		builder.add("gui.floral_shadow.bow_core.guide.repair", "• Depleted cores never break; repair on Anvil with Dew");
		builder.add("gui.floral_shadow.bow_core.guide.redthorn", "• Note: Removing Redthorn Heart resets kill-crit stacks");
		builder.add("gui.floral_shadow.pouch.total_short", "Total: %1$s");
		builder.add("gui.floral_shadow.pouch.empty_short", "Empty");
		builder.add("gui.floral_shadow.pouch.guide.title", "✿ Blossom Pouch · Ammo Satchel");
		builder.add("gui.floral_shadow.pouch.guide.feed", "• Auto-feeds matching Flower Dust to Falling Blossom Bow");
		builder.add("gui.floral_shadow.pouch.guide.priority", "• Works anywhere in inventory (hotbar prioritized)");
		builder.add("gui.floral_shadow.pouch.guide.tally", "• Left tally tracks all 5 dust counts live");
		builder.add("gui.floral_shadow.extractor.idle", "Place matching flower + 4 Flower Dust");
		builder.add("gui.floral_shadow.extractor.progress", "Infusing Spirit Flower: %1$s%%");
		builder.add("gui.floral_shadow.extractor.progress_named", "Infusing %1$s · %2$s%%");
		builder.add("gui.floral_shadow.extractor.guide.title", "✿ Floral Guide · Spirit Infusing");
		builder.add("gui.floral_shadow.extractor.guide.rule", "Matching Flower ×1 + Flower Dust ×4 → Spirit Flower");
		builder.add("gui.floral_shadow.extractor.guide.redthorn", "• Rose Bush + Redthorn Dust → Crimson Spirit Rose");
		builder.add("gui.floral_shadow.extractor.guide.slumber", "• Allium + Slumber Dust → Slumber Spirit Bloom");
		builder.add("gui.floral_shadow.extractor.guide.orchid", "• Blue Orchid + Orchid Dust → Spirit Blue Orchid");
		builder.add("gui.floral_shadow.extractor.guide.sun_ember", "• Sunflower + Sun Ember Dust → Solar Spirit Sunflower");
		builder.add("gui.floral_shadow.extractor.guide.wither_curse", "• Wither Rose + Wither Curse Dust → Cursed Spirit Rose");
		builder.add("gui.floral_shadow.altar.idle", "Place ritual ingredients to begin");
		builder.add("gui.floral_shadow.altar.channeling", "Channeling Ritual: %1$s%%");
		builder.add("gui.floral_shadow.altar.channeling_named", "Forging %1$s · %2$s%%");
		builder.add("gui.floral_shadow.altar.biome_required", "Requires Flower Forest or Sunflower Plains!");
		builder.add("gui.floral_shadow.altar.structure_broken", "8 surrounding potted flowers incomplete!");
		builder.add("gui.floral_shadow.altar.guide.title", "✿ Altar Ritual Guide (Shapeless)");
		builder.add("gui.floral_shadow.altar.guide.structure", "Requires 8 surrounding potted flowers");
		builder.add("gui.floral_shadow.altar.guide.crystal", "• Spring Crystal: Any Dust ×8 + Gold Ingot + Glass Bottle (Flower Biome)");
		builder.add("gui.floral_shadow.altar.guide.bow", "• Falling Blossom Bow: Bow + Spring Breath Crystal");
		builder.add("gui.floral_shadow.altar.guide.cores", "• Flower Cores: Spring Crystal + Spirit Flower + Catalyst");
		builder.add("gui.floral_shadow.altar.guide.catalysts", "  Redstone Block / Fermented Eye / Golden Apple / Blaze Rod / Soul Sand");
		builder.add("message.floral_shadow.missing_flower_dust", "Missing %1$s in your Blossom Pouch!");
		builder.add("message.floral_shadow.core_depleted_hint", "Core depleted - firing regular arrows (press G to remove & repair)");
		builder.add("message.floral_shadow.core_just_depleted", "Flower Core depleted! Press G to remove and repair with Dew");
		builder.add("message.floral_shadow.redthorn_crit_up", "Redthorn Crit Chance increased to %1$s%% (%2$s kills)");
		builder.add("message.floral_shadow.altar_incomplete", "Blossom Altar incomplete: missing %1$s potted flower(s) around it!");
	}
}

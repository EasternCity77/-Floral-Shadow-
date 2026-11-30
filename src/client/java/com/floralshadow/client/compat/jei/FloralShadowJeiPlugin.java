package com.floralshadow.client.compat.jei;

import com.floralshadow.FloralShadowMod;
import com.floralshadow.block.entity.BlossomAltarBlockEntity;
import com.floralshadow.block.entity.FloralExtractorBlockEntity;
import com.floralshadow.client.gui.BlossomAltarScreen;
import com.floralshadow.client.gui.FloralExtractorScreen;
import com.floralshadow.core.FlowerCoreType;
import com.floralshadow.item.BlossomCoreItem;
import com.floralshadow.item.BlossomDewItem;
import com.floralshadow.menu.BlossomAltarMenu;
import com.floralshadow.menu.FloralExtractorMenu;
import com.floralshadow.registry.ModBlocks;
import com.floralshadow.registry.ModItems;
import com.floralshadow.registry.ModMenus;
import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.constants.RecipeTypes;
import mezz.jei.api.gui.handlers.IGuiContainerHandler;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.vanilla.IJeiAnvilRecipe;
import mezz.jei.api.recipe.vanilla.IVanillaRecipeFactory;
import mezz.jei.api.registration.IGuiHandlerRegistration;
import mezz.jei.api.registration.IRecipeCatalystRegistration;
import mezz.jei.api.registration.IRecipeCategoryRegistration;
import mezz.jei.api.registration.IRecipeRegistration;
import mezz.jei.api.registration.IRecipeTransferRegistration;
import net.minecraft.client.renderer.Rect2i;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.util.ArrayList;
import java.util.List;

/**
 * 《花弓箭影》可选 JEI 兼容插件（Fabric 入口点 "jei_mod_plugin"，仅客户端加载）：
 * - 萃花台淬炼分类（5 种专属灵花 + 点击区 + "+" 自动填料）；
 * - 花神石台仪式分类（春息结晶、落芳弓、五大花神核心 + 点击区 + "+" 自动填料）；
 * - 原版铁砧分类补充（五大花神核心 + 对应凝露修复配方，由 AnvilMenuMixin 自动给出 5 级花费）；
 * - JEI 信息说明页（祭坛 8 花盆、春息结晶群系限制、落芳弓 G 键与凝露免惩罚修复）。
 */
@JeiPlugin
public final class FloralShadowJeiPlugin implements IModPlugin {
	private static final Identifier PLUGIN_UID = FloralShadowMod.id("jei_plugin");

	@Override
	public Identifier getPluginUid() {
		return PLUGIN_UID;
	}

	@Override
	public void registerCategories(IRecipeCategoryRegistration registration) {
		IGuiHelper guiHelper = registration.getJeiHelpers().getGuiHelper();
		registration.addRecipeCategories(
				new FloralExtractorJeiCategory(guiHelper),
				new BlossomAltarJeiCategory(guiHelper)
		);
	}

	@Override
	public void registerRecipes(IRecipeRegistration registration) {
		// 1. 萃花台 5 种专属灵花淬炼配方
		List<ExtractorJeiRecipe> extractorRecipes = new ArrayList<>();
		for (FlowerCoreType type : FlowerCoreType.values()) {
			extractorRecipes.add(new ExtractorJeiRecipe(
					FloralShadowMod.id("jei_extractor_" + type.getSerializedName()),
					type,
					new ItemStack(type.vanillaFlower(), 1),
					new ItemStack(ModItems.getDust(type), FloralExtractorBlockEntity.REQUIRED_DUST),
					new ItemStack(ModItems.getSpiritFlower(type), 1)
			));
		}
		registration.addRecipes(FloralExtractorJeiCategory.RECIPE_TYPE, extractorRecipes);

		// 2. 花神石台 7 种仪式配方（春息结晶 + 落芳弓 + 五大花神核心）
		List<AltarJeiRecipe> altarRecipes = new ArrayList<>();

		// 2a. 春息结晶：任意花尘 ×8 + 金锭 ×1 + 玻璃瓶 ×1（需繁花森林/向日葵平原）
		List<ItemStack> anyDustStackOf8 = new ArrayList<>();
		for (FlowerCoreType type : FlowerCoreType.values()) {
			anyDustStackOf8.add(new ItemStack(ModItems.getDust(type), 8));
		}
		altarRecipes.add(new AltarJeiRecipe(
				FloralShadowMod.id("jei_altar_spring_breath_crystal"),
				BlossomAltarBlockEntity.RITUAL_SPRING_CRYSTAL,
				List.of(
						anyDustStackOf8,
						List.of(new ItemStack(Items.GOLD_INGOT, 1)),
						List.of(new ItemStack(Items.GLASS_BOTTLE, 1))
				),
				new ItemStack(ModItems.SPRING_BREATH_CRYSTAL, 1),
				true
		));

		// 2b. 落芳弓：原版弓 ×1 + 春息结晶 ×1（第 3 槽留空）
		altarRecipes.add(new AltarJeiRecipe(
				FloralShadowMod.id("jei_altar_falling_blossom_bow"),
				BlossomAltarBlockEntity.RITUAL_FALLING_BOW,
				List.of(
						List.of(new ItemStack(Items.BOW, 1)),
						List.of(new ItemStack(ModItems.SPRING_BREATH_CRYSTAL, 1)),
						List.of()
				),
				new ItemStack(ModItems.FALLING_BLOSSOM_BOW, 1),
				false
		));

		// 2c. 五大花神核心：春息结晶 ×1 + 对应专属灵花 ×1 + 对应催化物 ×1
		for (FlowerCoreType type : FlowerCoreType.values()) {
			altarRecipes.add(new AltarJeiRecipe(
					FloralShadowMod.id("jei_altar_core_" + type.getSerializedName()),
					BlossomAltarBlockEntity.RITUAL_CORE_BASE + type.id(),
					List.of(
							List.of(new ItemStack(ModItems.SPRING_BREATH_CRYSTAL, 1)),
							List.of(new ItemStack(ModItems.getSpiritFlower(type), 1)),
							List.of(new ItemStack(BlossomAltarBlockEntity.catalystFor(type), 1))
					),
					new ItemStack(ModItems.getCore(type), 1),
					false
			));
		}
		registration.addRecipes(BlossomAltarJeiCategory.RECIPE_TYPE, altarRecipes);

		// 3. 原版铁砧：五大花神核心 + 对应花神凝露修复（每瓶 5 级经验恢复 50 耐久且免惩罚）
		IVanillaRecipeFactory vanillaFactory = registration.getVanillaRecipeFactory();
		List<IJeiAnvilRecipe> anvilRecipes = new ArrayList<>();
		int sampleStartDamage = BlossomCoreItem.MAX_DURABILITY / 2; // 125/250 受损态，清晰展示修复增量
		int sampleRepairedDamage = Math.max(0, sampleStartDamage - BlossomDewItem.REPAIR_PER_BOTTLE); // 75/250 (+50 耐久)
		for (FlowerCoreType type : FlowerCoreType.values()) {
			ItemStack damagedCore = new ItemStack(ModItems.getCore(type));
			damagedCore.setDamageValue(sampleStartDamage);

			ItemStack dew = new ItemStack(ModItems.getDew(type), 1);

			ItemStack repairedCore = new ItemStack(ModItems.getCore(type));
			repairedCore.setDamageValue(sampleRepairedDamage);

			anvilRecipes.add(vanillaFactory.createAnvilRecipe(
					damagedCore,
					List.of(dew),
					List.of(repairedCore),
					FloralShadowMod.id("jei_anvil_dew_repair_" + type.getSerializedName())
			));
		}
		registration.addRecipes(RecipeTypes.ANVIL, anvilRecipes);

		// 4. JEI 信息说明页（关键机制一目了然）
		registration.addIngredientInfo(
				ModBlocks.FLORAL_EXTRACTOR,
				Component.translatable("jei.floral_shadow.info.floral_extractor")
		);
		registration.addIngredientInfo(
				ModBlocks.BLOSSOM_ALTAR,
				Component.translatable("jei.floral_shadow.info.blossom_altar")
		);
		registration.addIngredientInfo(
				ModItems.SPRING_BREATH_CRYSTAL,
				Component.translatable("jei.floral_shadow.info.spring_breath_crystal")
		);
		registration.addIngredientInfo(
				ModItems.FALLING_BLOSSOM_BOW,
				Component.translatable("jei.floral_shadow.info.falling_blossom_bow")
		);
		List<ItemStack> allDewStacks = new ArrayList<>();
		for (FlowerCoreType type : FlowerCoreType.values()) {
			allDewStacks.add(new ItemStack(ModItems.getDew(type)));
		}
		registration.addItemStackInfo(
				allDewStacks,
				Component.translatable("jei.floral_shadow.info.blossom_dew")
		);
	}

	@Override
	public void registerRecipeCatalysts(IRecipeCatalystRegistration registration) {
		registration.addCraftingStation(FloralExtractorJeiCategory.RECIPE_TYPE, ModBlocks.FLORAL_EXTRACTOR);
		registration.addCraftingStation(BlossomAltarJeiCategory.RECIPE_TYPE, ModBlocks.BLOSSOM_ALTAR);
	}

	@Override
	public void registerGuiHandlers(IGuiHandlerRegistration registration) {
		// 中央花环 / 神圣共鸣阵点击即可直接打开 JEI 配方列表
		registration.addRecipeClickArea(
				FloralExtractorScreen.class,
				71, 30, 38, 38,
				FloralExtractorJeiCategory.RECIPE_TYPE
		);
		registration.addRecipeClickArea(
				BlossomAltarScreen.class,
				90, 30, 32, 32,
				BlossomAltarJeiCategory.RECIPE_TYPE
		);

		// 向 JEI 声明破框常春藤与野花边饰区域，防止小窗口下 JEI 侧栏遮挡破框画框
		registration.addGuiContainerHandler(FloralExtractorScreen.class, new IGuiContainerHandler<>() {
			@Override
			public List<Rect2i> getGuiExtraAreas(FloralExtractorScreen screen) {
				int x = screen.floralLeftPos();
				int y = screen.floralTopPos();
				return List.of(
						new Rect2i(x - 12, y - 10, 12, 216),
						new Rect2i(x + 176, y - 10, 12, 216)
				);
			}
		});
		registration.addGuiContainerHandler(BlossomAltarScreen.class, new IGuiContainerHandler<>() {
			@Override
			public List<Rect2i> getGuiExtraAreas(BlossomAltarScreen screen) {
				int x = screen.floralLeftPos();
				int y = screen.floralTopPos();
				return List.of(
						new Rect2i(x - 12, y - 10, 12, 216),
						new Rect2i(x + 176, y - 10, 12, 216)
				);
			}
		});
	}

	@Override
	public void registerRecipeTransferHandlers(IRecipeTransferRegistration registration) {
		// 萃花台：输入槽 0..1（共 2 格），玩家背包 3..38（共 36 格）
		registration.addRecipeTransferHandler(
				FloralExtractorMenu.class,
				ModMenus.FLORAL_EXTRACTOR,
				FloralExtractorJeiCategory.RECIPE_TYPE,
				0, 2, 3, 36
		);
		// 花神石台：输入槽 0..2（共 3 格），玩家背包 4..39（共 36 格）
		registration.addRecipeTransferHandler(
				BlossomAltarMenu.class,
				ModMenus.BLOSSOM_ALTAR,
				BlossomAltarJeiCategory.RECIPE_TYPE,
				0, 3, 4, 36
		);
	}
}

package com.floralshadow.client.compat.jei;

import com.floralshadow.FloralShadowMod;
import com.floralshadow.client.gui.FloralGuiArt;
import com.floralshadow.core.FlowerCoreType;
import com.floralshadow.registry.ModBlocks;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.builder.ITooltipBuilder;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.category.AbstractRecipeCategory;
import mezz.jei.api.recipe.types.IRecipeType;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;

/**
 * 萃花台 JEI 自定义配方分类（繁花树叶暖羊皮纸风格 + 实时五瓣盛开动效）。
 */
public final class FloralExtractorJeiCategory extends AbstractRecipeCategory<ExtractorJeiRecipe> {
	public static final IRecipeType<ExtractorJeiRecipe> RECIPE_TYPE = IRecipeType.create(
			FloralShadowMod.id("floral_extractor"),
			ExtractorJeiRecipe.class
	);

	public static final int WIDTH = 148;
	public static final int HEIGHT = 68;

	public FloralExtractorJeiCategory(IGuiHelper guiHelper) {
		super(
				RECIPE_TYPE,
				Component.translatable("jei.floral_shadow.category.floral_extractor"),
				guiHelper.createDrawableItemLike(ModBlocks.FLORAL_EXTRACTOR),
				WIDTH,
				HEIGHT
		);
	}

	@Override
	public void setRecipe(IRecipeLayoutBuilder builder, ExtractorJeiRecipe recipe, IFocusGroup focuses) {
		// 槽位顺序严格对应 FloralExtractorMenu：槽 0 = 原版绑定花，槽 1 = 对应花尘 (×4)
		builder.addInputSlot(14, 10)
				.setStandardSlotBackground()
				.add(recipe.flower());
		builder.addInputSlot(14, 38)
				.setStandardSlotBackground()
				.add(recipe.dust());
		builder.addOutputSlot(116, 24)
				.setOutputSlotBackground()
				.add(recipe.output());
	}

	@Override
	public void draw(
			ExtractorJeiRecipe recipe,
			IRecipeSlotsView recipeSlotsView,
			GuiGraphicsExtractor graphics,
			double mouseX,
			double mouseY
	) {
		long nowMs = System.currentTimeMillis();
		float timeSec = (nowMs % 3_600_000L) / 1000.0F;
		float progress = (nowMs % 4000L) / 4000.0F;

		FlowerCoreType type = recipe.coreType();
		int activeRgb = type.primaryColor();
		int glowRgb = type == FlowerCoreType.WITHER_CURSE ? 0x5CF2FF : type.glowColor();

		// 1. 暖木羊皮纸底板与淡绿藤蔓边框（亮暗主题下皆清晰耐看）
		graphics.fill(0, 0, WIDTH, HEIGHT, 0xFF8C7250);
		graphics.fill(1, 1, WIDTH - 1, HEIGHT - 1, 0xFFF3ECD9);
		graphics.fill(2, 2, WIDTH - 2, 3, 0xFFB8CA9E);
		graphics.fill(2, HEIGHT - 3, WIDTH - 2, HEIGHT - 2, 0xFFB8CA9E);
		graphics.fill(2, 2, 3, HEIGHT - 2, 0xFFB8CA9E);
		graphics.fill(WIDTH - 3, 2, WIDTH - 2, HEIGHT - 2, 0xFFB8CA9E);

		// 四角精致嫩叶点缀
		FloralGuiArt.drawCenteredWidget(graphics, 7.0F, 7.0F, -0.6F, 8.5F, 8.5F, 64, 0, 64, 64, 0xB874BA68);
		FloralGuiArt.drawCenteredWidget(graphics, WIDTH - 7.0F, 7.0F, 0.7F, 8.5F, 8.5F, 64, 0, 64, 64, 0xB874BA68);
		FloralGuiArt.drawCenteredWidget(graphics, 7.0F, HEIGHT - 7.0F, -2.4F, 8.5F, 8.5F, 64, 0, 64, 64, 0xB874BA68);
		FloralGuiArt.drawCenteredWidget(graphics, WIDTH - 7.0F, HEIGHT - 7.0F, 2.4F, 8.5F, 8.5F, 64, 0, 64, 64, 0xB874BA68);

		// 2. 双路藤蔓叶脉与发光花露光流（左输入槽 -> 中央花环）
		graphics.fill(32, 18, 43, 19, 0xFF7CA46A);
		graphics.fill(42, 18, 43, 30, 0xFF7CA46A);
		graphics.fill(42, 29, 54, 30, 0xFF7CA46A);

		graphics.fill(32, 46, 43, 47, 0xFF7CA46A);
		graphics.fill(42, 34, 43, 47, 0xFF7CA46A);
		graphics.fill(42, 34, 54, 35, 0xFF7CA46A);

		FloralGuiArt.drawConduitFlow(
				graphics,
				32.0F, 18.5F, 42.0F, 18.5F, 44.0F, 28.0F, 54.0F, 30.0F,
				timeSec, 0.65F, 2, glowRgb, 0.90F
		);
		FloralGuiArt.drawConduitFlow(
				graphics,
				32.0F, 46.5F, 42.0F, 46.5F, 44.0F, 36.0F, 54.0F, 34.0F,
				timeSec + 0.35F, 0.65F, 2, activeRgb, 0.90F
		);

		// 3. 右侧出口藤蔓进度条（中央花环 -> 输出槽）
		graphics.fill(91, 31, 110, 33, 0xFFD9CFAF);
		int stemLen = Math.round(progress * 19.0F);
		if (stemLen > 0) {
			graphics.fill(91, 31, 91 + stemLen, 33, 0xFF4CA854);
			graphics.fill(91, 31, 91 + stemLen, 32, FloralGuiArt.argb(0.75F, glowRgb));
			if (progress > 0.35F) {
				FloralGuiArt.drawCenteredWidget(graphics, 97.0F, 29.0F, -0.75F, 6.4F, 6.4F, 64, 0, 64, 64, 0xE882DC78);
			}
			if (progress > 0.70F) {
				FloralGuiArt.drawCenteredWidget(graphics, 103.0F, 34.5F, 2.35F, 6.4F, 6.4F, 64, 0, 64, 64, 0xE882DC78);
			}
			FloralGuiArt.drawCenteredWidget(graphics, 91.0F + stemLen, 32.0F, timeSec * 2.2F, 6.0F, 6.0F, 0, 128, 32, 32, FloralGuiArt.argb(0.92F, glowRgb));
		}

		// 4. 中央双层绿叶光环 × 五瓣逐瓣盛放核心
		float cx = 72.0F;
		float cy = 32.0F;
		float spin = timeSec * 0.85F;

		FloralGuiArt.drawCenteredWidget(
				graphics, cx, cy, -spin * 0.65F,
				34.0F + progress * 4.0F, 34.0F + progress * 4.0F,
				0, 64, 64, 64,
				FloralGuiArt.argb(0.60F + progress * 0.30F, 0x7ED878)
		);
		FloralGuiArt.drawCenteredWidget(
				graphics, cx, cy, spin * 0.85F,
				30.0F + progress * 6.0F, 30.0F + progress * 6.0F,
				128, 0, 128, 128,
				FloralGuiArt.argb(0.28F + progress * 0.45F, glowRgb)
		);

		for (int i = 0; i < 5; i++) {
			float petalFill = Mth.clamp((progress - i * 0.2F) / 0.2F, 0.0F, 1.0F);
			float angle = spin + (float) (Math.PI * 2.0 * i / 5.0);
			float dist = 4.6F + petalFill * 4.6F;
			float pw = 8.2F + petalFill * 4.2F;
			float ph = 9.0F + petalFill * 4.8F;
			float px = cx + Mth.sin(angle) * dist;
			float py = cy - Mth.cos(angle) * dist;

			int petalColor = petalFill <= 0.01F
					? FloralGuiArt.argb(0.32F, 0xA4B898)
					: FloralGuiArt.argb(Mth.lerp(petalFill, 0.45F, 0.96F), petalFill > 0.78F ? glowRgb : activeRgb);
			FloralGuiArt.drawCenteredWidget(graphics, px, py, angle, pw, ph, 0, 0, 64, 64, petalColor);
		}

		float starSize = 7.5F + progress * 5.2F + Mth.sin(timeSec * 6.0F) * 1.0F;
		FloralGuiArt.drawCenteredWidget(graphics, cx, cy, timeSec * 1.4F, starSize, starSize, 64, 64, 64, 64, FloralGuiArt.argb(0.85F, 0xFFF49A));

		// 输出槽柔和金环
		float outGlow = 0.26F + 0.12F * Mth.sin(timeSec * 2.8F);
		FloralGuiArt.drawCenteredWidget(graphics, 124.0F, 32.0F, timeSec * 0.5F, 28.0F, 28.0F, 128, 0, 128, 128, FloralGuiArt.argb(outGlow, 0xFFE484));

		// 5. 底部耗时说明
		Font font = Minecraft.getInstance().font;
		Component timeText = Component.translatable("jei.floral_shadow.extractor.time", "4.0");
		int tw = font.width(timeText);
		graphics.text(font, timeText, Math.round(cx - tw / 2.0F), 56, 0xFF5A4028, false);
	}

	@Override
	public void getTooltip(
			ITooltipBuilder tooltip,
			ExtractorJeiRecipe recipe,
			IRecipeSlotsView recipeSlotsView,
			double mouseX,
			double mouseY
	) {
		if (mouseX >= 48.0 && mouseX <= 96.0 && mouseY >= 10.0 && mouseY <= 65.0) {
			tooltip.add(Component.translatable("jei.floral_shadow.extractor.tooltip").withStyle(ChatFormatting.GRAY));
		}
	}

	@Override
	public Identifier getIdentifier(ExtractorJeiRecipe recipe) {
		return recipe.id();
	}
}

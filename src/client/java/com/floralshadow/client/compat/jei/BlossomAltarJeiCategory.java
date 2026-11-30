package com.floralshadow.client.compat.jei;

import com.floralshadow.FloralShadowMod;
import com.floralshadow.block.entity.BlossomAltarBlockEntity;
import com.floralshadow.client.gui.FloralGuiArt;
import com.floralshadow.core.FlowerCoreType;
import com.floralshadow.item.SpringBreathCrystalItem;
import com.floralshadow.registry.ModBlocks;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.builder.IRecipeSlotBuilder;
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
import net.minecraft.world.item.ItemStack;
import org.joml.Matrix3x2fStack;

import java.util.List;

/**
 * 花神石台 JEI 自定义配方分类（白玉鎏金花神圣庭风格 + 对应仪式流光圣阵 + 8花盆/群系条件提示）。
 */
public final class BlossomAltarJeiCategory extends AbstractRecipeCategory<AltarJeiRecipe> {
	public static final IRecipeType<AltarJeiRecipe> RECIPE_TYPE = IRecipeType.create(
			FloralShadowMod.id("blossom_altar"),
			AltarJeiRecipe.class
	);

	public static final int WIDTH = 160;
	public static final int HEIGHT = 80;

	public BlossomAltarJeiCategory(IGuiHelper guiHelper) {
		super(
				RECIPE_TYPE,
				Component.translatable("jei.floral_shadow.category.blossom_altar"),
				guiHelper.createDrawableItemLike(ModBlocks.BLOSSOM_ALTAR),
				WIDTH,
				HEIGHT
		);
	}

	@Override
	public void setRecipe(IRecipeLayoutBuilder builder, AltarJeiRecipe recipe, IFocusGroup focuses) {
		// 3 个输入槽不限顺序（顶部右上角显示 JEI 无序合成标记）
		builder.setShapeless(146, 5);

		int[][] slotCoords = {{10, 32}, {32, 10}, {54, 32}};
		List<List<ItemStack>> inputs = recipe.inputs();
		for (int i = 0; i < 3; i++) {
			IRecipeSlotBuilder slot = builder.addInputSlot(slotCoords[i][0], slotCoords[i][1])
					.setStandardSlotBackground();
			if (i < inputs.size() && !inputs.get(i).isEmpty()) {
				slot.addItemStacks(inputs.get(i));
			}
		}

		builder.addOutputSlot(126, 24)
				.setOutputSlotBackground()
				.add(recipe.output());
	}

	@Override
	public void draw(
			AltarJeiRecipe recipe,
			IRecipeSlotsView recipeSlotsView,
			GuiGraphicsExtractor graphics,
			double mouseX,
			double mouseY
	) {
		long nowMs = System.currentTimeMillis();
		float timeSec = (nowMs % 3_600_000L) / 1000.0F;
		float progress = (nowMs % 3000L) / 3000.0F;
		int ritualRgb = ritualColor(recipe.ritualId(), nowMs);

		// 1. 白玉翡翠鎏金底板
		graphics.fill(0, 0, WIDTH, HEIGHT, 0xFF7D937C);
		graphics.fill(1, 1, WIDTH - 1, HEIGHT - 1, 0xFFEFF4EC);
		graphics.fill(2, 2, WIDTH - 2, 3, 0xFFCBB275);
		graphics.fill(2, HEIGHT - 3, WIDTH - 2, HEIGHT - 2, 0xFFCBB275);
		graphics.fill(2, 2, 3, HEIGHT - 2, 0xFFCBB275);
		graphics.fill(WIDTH - 3, 2, WIDTH - 2, HEIGHT - 2, 0xFFCBB275);

		// 四角翡翠嫩叶点缀
		FloralGuiArt.drawCenteredWidget(graphics, 7.0F, 7.0F, -0.6F, 8.0F, 8.0F, 64, 0, 64, 64, 0xB86CC484);
		FloralGuiArt.drawCenteredWidget(graphics, 7.0F, HEIGHT - 7.0F, -2.4F, 8.0F, 8.0F, 64, 0, 64, 64, 0xB86CC484);
		FloralGuiArt.drawCenteredWidget(graphics, WIDTH - 7.0F, HEIGHT - 7.0F, 2.4F, 8.0F, 8.0F, 64, 0, 64, 64, 0xB86CC484);

		// 若第 3 输入槽留空（落芳弓 2 材料仪式），绘制柔和星莲水印以示该槽留空
		if (recipe.inputs().size() < 3 || recipe.inputs().get(2).isEmpty()) {
			float breathe = 0.50F + 0.18F * Mth.sin(timeSec * 2.0F);
			FloralGuiArt.drawCenteredWidget(
					graphics, 62.0F, 40.0F, timeSec * 0.25F, 13.0F, 13.0F,
					160, 128, 32, 32, FloralGuiArt.argb(breathe, 0xFFFFFF)
			);
		}

		// 2. 三路仪式流光轨 -> 中央圣阵 -> 输出莲座
		FloralGuiArt.drawConduitFlow(
				graphics,
				26.0F, 40.0F, 44.0F, 48.0F, 68.0F, 45.0F, 83.0F, 35.0F,
				timeSec, 0.70F, 2, ritualRgb, 0.92F
		);
		FloralGuiArt.drawConduitFlow(
				graphics,
				49.0F, 18.0F, 64.0F, 16.0F, 75.0F, 23.0F, 84.0F, 29.0F,
				timeSec + 0.28F, 0.70F, 2, ritualRgb, 0.92F
		);
		if (recipe.inputs().size() >= 3 && !recipe.inputs().get(2).isEmpty()) {
			FloralGuiArt.drawConduitFlow(
					graphics,
					71.0F, 38.0F, 76.0F, 36.0F, 79.0F, 34.5F, 83.0F, 33.5F,
					timeSec + 0.56F, 0.85F, 2, ritualRgb, 0.92F
			);
		}
		FloralGuiArt.drawConduitFlow(
				graphics,
				111.0F, 32.0F, 115.0F, 32.0F, 118.0F, 32.0F, 121.5F, 32.0F,
				timeSec, 1.10F, 2, 0xFFF4A8, 0.85F
		);

		// 3. 中央八瓣神圣共鸣阵 + 6 片向心聚能白玉花瓣
		float cx = 97.0F;
		float cy = 32.0F;
		float spin = timeSec * (1.0F + progress * 1.6F);

		FloralGuiArt.drawCenteredWidget(
				graphics, cx, cy, spin,
				29.0F + progress * 5.0F, 29.0F + progress * 5.0F,
				128, 0, 128, 128,
				FloralGuiArt.argb(0.55F + progress * 0.35F, ritualRgb)
		);
		FloralGuiArt.drawCenteredWidget(
				graphics, cx, cy, -spin * 0.8F,
				24.0F + progress * 3.0F, 24.0F + progress * 3.0F,
				0, 64, 64, 64,
				FloralGuiArt.argb(0.45F + progress * 0.35F, 0x9AF2BC)
		);

		float convergeDist = Mth.lerp(progress, 9.2F, 3.4F);
		for (int i = 0; i < 6; i++) {
			float ang = -spin * 1.1F + (float) (Math.PI * 2.0 * i / 6.0);
			float px = cx + Mth.sin(ang) * convergeDist;
			float py = cy - Mth.cos(ang) * convergeDist;
			float pSz = Mth.lerp(progress, 7.0F, 9.2F);
			FloralGuiArt.drawCenteredWidget(
					graphics, px, py, ang, pSz, pSz, 0, 0, 64, 64,
					FloralGuiArt.argb(0.68F + progress * 0.28F, ritualRgb)
			);
		}

		float starSz = 8.5F + progress * 7.5F + Mth.sin(timeSec * 8.0F) * 1.0F;
		FloralGuiArt.drawCenteredWidget(graphics, cx, cy, timeSec * 2.2F, starSz, starSz, 64, 64, 64, 64, FloralGuiArt.argb(0.88F, 0xFFFFFF));

		// 输出莲座呼吸金环
		float outGlow = 0.28F + 0.14F * Mth.sin(timeSec * 2.8F);
		FloralGuiArt.drawCenteredWidget(graphics, 134.0F, 32.0F, -timeSec * 0.55F, 30.0F, 30.0F, 128, 0, 128, 128, FloralGuiArt.argb(outGlow, 0xFFF29C));

		// 4. 底部祭坛结构 / 群系条件提示栏
		graphics.fill(8, 56, WIDTH - 8, 57, recipe.requiresFlowerBiome() ? 0xFFD9B48F : 0xFFB8CCB5);
		Font font = Minecraft.getInstance().font;
		Component reqText = recipe.requiresFlowerBiome()
				? Component.translatable("jei.floral_shadow.altar.requirement_biome")
				: Component.translatable("jei.floral_shadow.altar.requirement_pots");
		int textColor = recipe.requiresFlowerBiome() ? 0xFF9C3822 : 0xFF2B6B44;

		int rawWidth = font.width(reqText);
		float iconSpace = recipe.requiresFlowerBiome() ? 11.0F : 0.0F;
		float maxAllowed = WIDTH - 14.0F - iconSpace;
		float scale = rawWidth > maxAllowed ? (maxAllowed / rawWidth) : 1.0F;
		float drawnWidth = rawWidth * scale;
		float totalWidth = drawnWidth + iconSpace;
		float startX = (WIDTH - totalWidth) / 2.0F;

		if (recipe.requiresFlowerBiome()) {
			FloralGuiArt.drawCenteredWidget(graphics, startX + 4.5F, 66.5F, 0.0F, 8.5F, 8.5F, 192, 128, 32, 32, 0xF0FFFFFF);
		}

		float textX = startX + iconSpace;
		if (scale < 0.999F) {
			Matrix3x2fStack pose = graphics.pose();
			pose.pushMatrix();
			pose.translate(textX, 63.0F + (1.0F - scale) * 4.0F);
			pose.scale(scale, scale);
			graphics.text(font, reqText, 0, 0, textColor, false);
			pose.popMatrix();
		} else {
			graphics.text(font, reqText, Math.round(textX), 63, textColor, false);
		}
	}

	@Override
	public void getTooltip(
			ITooltipBuilder tooltip,
			AltarJeiRecipe recipe,
			IRecipeSlotsView recipeSlotsView,
			double mouseX,
			double mouseY
	) {
		boolean onMandala = mouseX >= 78.0 && mouseX <= 116.0 && mouseY >= 12.0 && mouseY <= 52.0;
		boolean onBanner = mouseX >= 4.0 && mouseX <= WIDTH - 4.0 && mouseY >= 55.0 && mouseY <= HEIGHT - 2.0;
		if (onMandala || onBanner) {
			tooltip.add(Component.translatable("jei.floral_shadow.altar.tooltip.structure").withStyle(ChatFormatting.GREEN));
			tooltip.add(Component.translatable("jei.floral_shadow.altar.tooltip.shapeless").withStyle(ChatFormatting.GRAY));
			if (recipe.requiresFlowerBiome()) {
				tooltip.add(Component.translatable("jei.floral_shadow.altar.tooltip.biome").withStyle(ChatFormatting.GOLD));
			}
		}
	}

	@Override
	public Identifier getIdentifier(AltarJeiRecipe recipe) {
		return recipe.id();
	}

	private static int ritualColor(int ritualId, long nowMs) {
		if (ritualId == BlossomAltarBlockEntity.RITUAL_SPRING_CRYSTAL) {
			return SpringBreathCrystalItem.CRYSTAL_COLOR;
		}
		if (ritualId == BlossomAltarBlockEntity.RITUAL_FALLING_BOW) {
			float hue = (nowMs % 3000L) / 3000.0F;
			return Mth.hsvToRgb(hue, 0.82F, 0.98F);
		}
		if (ritualId >= BlossomAltarBlockEntity.RITUAL_CORE_BASE) {
			int idx = ritualId - BlossomAltarBlockEntity.RITUAL_CORE_BASE;
			if (idx >= 0 && idx < FlowerCoreType.values().length) {
				FlowerCoreType type = FlowerCoreType.BY_ID.apply(idx);
				return type == FlowerCoreType.WITHER_CURSE ? 0x5CF2FF : type.primaryColor();
			}
		}
		return 0x7CF2A4;
	}
}

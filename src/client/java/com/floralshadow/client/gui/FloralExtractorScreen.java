package com.floralshadow.client.gui;

import com.floralshadow.FloralShadowMod;
import com.floralshadow.core.FlowerCoreType;
import com.floralshadow.menu.FloralExtractorMenu;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Inventory;
import org.joml.Matrix3x2fStack;

/**
 * 萃花台专属花艺 GUI：
 * 中央展示一朵随淬炼进度「逐瓣点亮盛开」的 5 瓣花朵动画进度条，
 * 花色实时匹配正在淬炼的灵花属性，兼具清晰度与观赏性！
 */
public class FloralExtractorScreen extends AbstractContainerScreen<FloralExtractorMenu> {
	private static final Identifier TEXTURE = FloralShadowMod.id("textures/gui/container/floral_extractor.png");
	private static final Identifier PETAL_TEX = FloralShadowMod.id("textures/gui/hud/reticle_petal.png");
	private static final Identifier HALO_TEX = FloralShadowMod.id("textures/gui/hud/reticle_halo.png");

	public FloralExtractorScreen(FloralExtractorMenu menu, Inventory playerInventory, Component title) {
		super(menu, playerInventory, title);
	}

	@Override
	protected void init() {
		super.init();
		this.titleLabelX = (this.imageWidth - this.font.width(this.title)) / 2;
	}

	@Override
	public void extractBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
		super.extractBackground(graphics, mouseX, mouseY, partialTick);
		int x = (this.width - this.imageWidth) / 2;
		int y = (this.height - this.imageHeight) / 2;
		graphics.blit(RenderPipelines.GUI_TEXTURED, TEXTURE, x, y, 0.0F, 0.0F, this.imageWidth, this.imageHeight, 256, 256);

		// 绘制中央五瓣花朵进度动画（中心坐标 x+91, y+44）
		float progress = this.menu.getProgressRatio();
		FlowerCoreType active = this.menu.getActiveCoreType();
		int activeRgb = active != null ? active.primaryColor() : 0xA89C88;
		int glowRgb = active != null ? active.glowColor() : 0xD6CEBF;

		float centerX = x + 91.0F;
		float centerY = y + 43.0F;
		Matrix3x2fStack pose = graphics.pose();
		float gentleSpin = this.menu.isWorking() ? ((System.currentTimeMillis() % 6000L) / 6000.0F) * (float) (Math.PI * 2.0) : 0.0F;

		// 外圈微光晕
		if (this.menu.isWorking()) {
			int haloAlpha = (int) ((0.25F + progress * 0.55F) * 255.0F);
			int haloColor = (haloAlpha << 24) | (glowRgb & 0x00FFFFFF);
			pose.pushMatrix();
			pose.translate(centerX, centerY);
			pose.rotate(-gentleSpin * 0.5F);
			pose.scale(0.45F + progress * 0.12F, 0.45F + progress * 0.12F);
			graphics.blit(RenderPipelines.GUI_TEXTURED, HALO_TEX, -32, -32, 0.0F, 0.0F, 64, 64, 64, 64, haloColor);
			pose.popMatrix();
		}

		// 5 片花瓣逐片随进度 0%->20%->40%->60%->80%->100% 依次点亮舒展！
		for (int i = 0; i < 5; i++) {
			float petalFill = Mth.clamp((progress - i * 0.2F) / 0.2F, 0.0F, 1.0F);
			float angle = gentleSpin + (float) (Math.PI * 2.0 * i / 5.0);
			float scale = 0.26F + petalFill * 0.14F;
			float dist = 3.5F + petalFill * 3.5F;

			int color;
			if (petalFill <= 0.01F) {
				color = 0x559E9280; // 未点亮的淡灰花瓣轮廓
			} else {
				int alpha = (int) (Mth.lerp(petalFill, 0.35F, 0.95F) * 255.0F);
				int rgb = petalFill > 0.85F ? glowRgb : activeRgb;
				color = (alpha << 24) | (rgb & 0x00FFFFFF);
			}

			pose.pushMatrix();
			pose.translate(centerX, centerY);
			pose.rotate(angle);
			pose.translate(0.0F, -dist);
			pose.scale(scale, scale);
			graphics.blit(RenderPipelines.GUI_TEXTURED, PETAL_TEX, -16, -26, 0.0F, 0.0F, 32, 32, 32, 32, color);
			pose.popMatrix();
		}

		// 底部清晰无阴影进度文字
		Component hint;
		int textColor;
		if (this.menu.isWorking() && active != null) {
			int pct = Math.round(progress * 100.0F);
			hint = Component.translatable("gui.floral_shadow.extractor.progress", pct);
			textColor = 0xFF000000 | active.primaryColor();
		} else {
			hint = Component.translatable("gui.floral_shadow.extractor.idle");
			textColor = 0xFF6B5D4D;
		}
		int tw = this.font.width(hint);
		graphics.text(this.font, hint, x + (this.imageWidth - tw) / 2, y + 70, textColor, false);
	}
}

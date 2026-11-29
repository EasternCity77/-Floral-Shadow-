package com.floralshadow.client.gui;

import com.floralshadow.FloralShadowMod;
import com.floralshadow.block.entity.BlossomAltarBlockEntity;
import com.floralshadow.core.FlowerCoreType;
import com.floralshadow.item.SpringBreathCrystalItem;
import com.floralshadow.menu.BlossomAltarMenu;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Inventory;
import org.joml.Matrix3x2fStack;

/**
 * 花神祭坛仪式 GUI：
 * - 实时展示当前匹配的仪式（春息结晶 / 落芳弓 / 五大花神核心）与对应流光进度；
 * - 若春息结晶未处于繁花森林/向日葵平原，给出醒目红字群系提示。
 */
public class BlossomAltarScreen extends AbstractContainerScreen<BlossomAltarMenu> {
	private static final Identifier TEXTURE = FloralShadowMod.id("textures/gui/container/blossom_altar.png");
	private static final Identifier HALO_TEX = FloralShadowMod.id("textures/gui/hud/reticle_halo.png");
	private static final Identifier PETAL_TEX = FloralShadowMod.id("textures/gui/hud/reticle_petal.png");

	public BlossomAltarScreen(BlossomAltarMenu menu, Inventory playerInventory, Component title) {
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

		float progress = this.menu.getProgressRatio();
		int ritualId = this.menu.getRitualId();
		int statusCode = this.menu.getStatusCode();
		int ritualRgb = ritualColor(ritualId);

		// 绘制中间仪式能量进度花环与进度条（x+107, y+38）
		if (statusCode == 1 && progress > 0.0F) {
			float cx = x + 109.0F;
			float cy = y + 38.0F;
			float spin = ((System.currentTimeMillis() % 2800L) / 2800.0F) * (float) (Math.PI * 2.0);
			Matrix3x2fStack pose = graphics.pose();

			int ringColor = (0xCC << 24) | (ritualRgb & 0x00FFFFFF);
			pose.pushMatrix();
			pose.translate(cx, cy);
			pose.rotate(spin);
			pose.scale(0.32F + progress * 0.10F, 0.32F + progress * 0.10F);
			graphics.blit(RenderPipelines.GUI_TEXTURED, HALO_TEX, -32, -32, 0.0F, 0.0F, 64, 64, 64, 64, ringColor);
			pose.popMatrix();

			for (int i = 0; i < 4; i++) {
				float a = -spin * 1.3F + (float) (Math.PI * 0.5 * i);
				pose.pushMatrix();
				pose.translate(cx, cy);
				pose.rotate(a);
				pose.translate(0.0F, -4.5F);
				pose.scale(0.24F, 0.24F);
				graphics.blit(RenderPipelines.GUI_TEXTURED, PETAL_TEX, -16, -26, 0.0F, 0.0F, 32, 32, 32, 32, ringColor);
				pose.popMatrix();
			}

			// 简洁流光进度条 (x+98..122, y+51)
			int barW = Math.round(progress * 24.0F);
			graphics.fill(x + 97, y + 51, x + 97 + barW, y + 54, 0xFF000000 | ritualRgb);
		}

		// 底部仪式状态提示（无阴影锐利字体）
		Component statusText;
		int textColor;
		if (statusCode == 2) {
			statusText = Component.translatable("gui.floral_shadow.altar.biome_required");
			textColor = 0xFFC42B2B;
		} else if (statusCode == 3) {
			statusText = Component.translatable("gui.floral_shadow.altar.structure_broken");
			textColor = 0xFFC42B2B;
		} else if (statusCode == 1) {
			int pct = Math.round(progress * 100.0F);
			statusText = Component.translatable("gui.floral_shadow.altar.channeling", pct);
			textColor = 0xFF2E6E47;
		} else {
			statusText = Component.translatable("gui.floral_shadow.altar.idle");
			textColor = 0xFF6B5D4D;
		}
		int tw = this.font.width(statusText);
		graphics.text(this.font, statusText, x + (this.imageWidth - tw) / 2, y + 65, textColor, false);
	}

	private static int ritualColor(int ritualId) {
		if (ritualId == BlossomAltarBlockEntity.RITUAL_SPRING_CRYSTAL) {
			return SpringBreathCrystalItem.CRYSTAL_COLOR;
		}
		if (ritualId == BlossomAltarBlockEntity.RITUAL_FALLING_BOW) {
			float hue = (System.currentTimeMillis() % 3000L) / 3000.0F;
			return Mth.hsvToRgb(hue, 0.85F, 0.98F);
		}
		if (ritualId >= BlossomAltarBlockEntity.RITUAL_CORE_BASE) {
			FlowerCoreType type = FlowerCoreType.BY_ID.apply(ritualId - BlossomAltarBlockEntity.RITUAL_CORE_BASE);
			return type.primaryColor();
		}
		return 0x7CF2A4;
	}
}

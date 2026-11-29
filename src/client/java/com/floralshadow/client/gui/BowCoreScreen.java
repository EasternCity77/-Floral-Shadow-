package com.floralshadow.client.gui;

import com.floralshadow.FloralShadowMod;
import com.floralshadow.item.BlossomCoreItem;
import com.floralshadow.item.FallingBlossomBowItem;
import com.floralshadow.menu.BowCoreMenu;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;

/**
 * 落芳弓核心插槽 GUI 界面（按 G 打开，支持热插拔并实时显示核心耐久状态）。
 */
public class BowCoreScreen extends AbstractContainerScreen<BowCoreMenu> {
	private static final Identifier TEXTURE = FloralShadowMod.id("textures/gui/container/bow_core.png");

	public BowCoreScreen(BowCoreMenu menu, Inventory playerInventory, Component title) {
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

		// 在插槽下方展示当前镶嵌核心的实时状态文字
		ItemStack core = FallingBlossomBowItem.getCoreStack(this.menu.getBowStack());
		Component status;
		int color;
		if (core.isEmpty()) {
			status = Component.translatable("gui.floral_shadow.bow_core.empty");
			color = 0xFF7A6A58;
		} else if (BlossomCoreItem.isDepleted(core)) {
			status = Component.translatable("gui.floral_shadow.bow_core.depleted");
			color = 0xFFC42B2B;
		} else {
			int rem = BlossomCoreItem.getRemainingDurability(core);
			status = Component.translatable("gui.floral_shadow.bow_core.durability", rem, core.getMaxDamage());
			color = BlossomCoreItem.isWithered(core) ? 0xFFC27A1A : 0xFF2E7D47;
		}
		// 在插槽花环下方留出充足间距展示状态文字（关闭阴影，在浅色羊皮纸背景上更清晰锐利）
		int textWidth = this.font.width(status);
		graphics.text(this.font, status, x + (this.imageWidth - textWidth) / 2, y + 61, color, false);
	}
}

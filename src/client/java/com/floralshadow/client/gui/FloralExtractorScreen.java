package com.floralshadow.client.gui;

import com.floralshadow.FloralShadowMod;
import com.floralshadow.core.FlowerCoreType;
import com.floralshadow.menu.FloralExtractorMenu;
import com.floralshadow.registry.ModItems;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Inventory;

import java.util.List;

/**
 * 萃花台「林间花艺萃露台」2× 高精繁花树叶动态 GUI（176×196）：
 * - 2× 高精破框常春藤与野花木艺画框（512×512 无损采样）；
 * - 面板内常驻 60fps 飘零嫩叶与花瓣微尘；
 * - 双路蜿蜒叶脉藤蔓在淬炼时奔涌对应花神色的发光花露光珠；
 * - 中央双层绿叶光环逆旋 + 五瓣手绘丝绸花瓣随进度逐瓣盛开 + 完工金光涟漪；
 * - 右上角悬停「花艺小图鉴」嫩叶书签，随时查看 5 种灵花配方。
 */
public class FloralExtractorScreen extends AbstractContainerScreen<FloralExtractorMenu> {
	private static final Identifier TEXTURE = FloralShadowMod.id("textures/gui/container/floral_extractor.png");
	private static final int GUI_W = 176;
	private static final int GUI_H = 196;
	private static final int BOOKMARK_X = 148;
	private static final int BOOKMARK_Y = 5;

	private float prevProgress = 0.0F;
	private long finishBurstStartMs = 0L;
	private int finishBurstRgb = 0xFFE870;

	public FloralExtractorScreen(FloralExtractorMenu menu, Inventory playerInventory, Component title) {
		super(menu, playerInventory, title, GUI_W, GUI_H);
	}

	public int floralLeftPos() {
		return this.leftPos;
	}

	public int floralTopPos() {
		return this.topPos;
	}

	@Override
	protected void init() {
		super.init();
		this.titleLabelX = (this.imageWidth - this.font.width(this.title)) / 2;
		this.titleLabelY = 10;
		this.inventoryLabelX = 9;
		this.inventoryLabelY = 103;
	}

	@Override
	protected void extractLabels(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
		graphics.text(this.font, this.title, this.titleLabelX, this.titleLabelY, 0xFF4A311D, false);
		graphics.text(this.font, this.playerInventoryTitle, this.inventoryLabelX, this.inventoryLabelY, 0xFF5A4028, false);
	}

	@Override
	public void extractBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
		super.extractBackground(graphics, mouseX, mouseY, partialTick);
		int x = this.leftPos;
		int y = this.topPos;
		long nowMs = System.currentTimeMillis();
		float timeSec = (nowMs % 3_600_000L) / 1000.0F;

		// 1. 绘制 2× 高精破框木艺繁花底板（覆盖 200×216 视觉画布，四角叶片与野花优雅探出边框）
		graphics.blit(
				RenderPipelines.GUI_TEXTURED, TEXTURE,
				x - 12, y - 10,
				0.0F, 0.0F,
				200, 216,
				400, 432,
				512, 512,
				0xFFFFFFFF
		);

		float progress = this.menu.getProgressRatio();
		boolean working = this.menu.isWorking();
		FlowerCoreType active = this.menu.getActiveCoreType();
		int activeRgb = active != null ? active.primaryColor() : 0xF09BB8;
		int glowRgb = active != null ? (active == FlowerCoreType.WITHER_CURSE ? 0x5CF2FF : active.glowColor()) : 0xFFE8B8;

		// 检测淬炼刚刚完成的一瞬，触发输出槽金色花环绽放涟漪
		if (this.prevProgress > 0.72F && !working && this.menu.slots.get(2).hasItem()) {
			this.finishBurstStartMs = nowMs;
			this.finishBurstRgb = glowRgb;
		}
		this.prevProgress = progress;

		// 2. 面板内部常驻飘落嫩叶与花瓣（严格裁剪在上方花房视口内）
		FloralGuiArt.drawAmbientFoliage(graphics, x, y, timeSec, working ? glowRgb : 0xF5B4CC, working);

		// 3. 空槽淡雅手绘水印（放入对应花朵/花尘后自动隐藏）
		if (!this.menu.slots.get(0).hasItem()) {
			float breathe = 0.65F + 0.20F * Mth.sin(timeSec * 2.2F);
			FloralGuiArt.drawCenteredWidget(graphics, x + 42.0F, y + 34.0F, 0.0F, 15.0F, 15.0F, 96, 128, 32, 32, FloralGuiArt.argb(breathe, 0xFFFFFF));
		}
		if (!this.menu.slots.get(1).hasItem()) {
			float breathe = 0.65F + 0.20F * Mth.sin(timeSec * 2.2F + 1.4F);
			FloralGuiArt.drawCenteredWidget(graphics, x + 42.0F, y + 64.0F, 0.0F, 15.0F, 15.0F, 128, 128, 32, 32, FloralGuiArt.argb(breathe, 0xFFFFFF));
		}

		// 4. 淬炼启动时：双路叶脉藤蔓奔涌花露光流 + 右侧出口藤蔓逐段生长并冒出嫩芽！
		float cx = x + 90.0F;
		float cy = y + 49.0F;
		if (working) {
			// 上藤蔓（槽 0 -> 中央花环外缘）
			FloralGuiArt.drawConduitFlow(
					graphics,
					x + 52.0F, y + 34.0F, x + 62.0F, y + 34.0F, x + 66.0F, y + 42.0F, x + 71.0F, y + 46.0F,
					timeSec, 0.68F, 3, glowRgb, 0.92F
			);
			// 下藤蔓（槽 1 -> 中央花环外缘）
			FloralGuiArt.drawConduitFlow(
					graphics,
					x + 52.0F, y + 64.0F, x + 62.0F, y + 64.0F, x + 66.0F, y + 56.0F, x + 71.0F, y + 52.0F,
					timeSec + 0.35F, 0.68F, 3, activeRgb, 0.92F
			);

			// 右侧出口藤蔓进度光条（从花环右缘 x+110 -> 输出槽左框 x+127, y+49）
			int stemLen = Math.round(progress * 17.0F);
			if (stemLen > 0) {
				graphics.fill(x + 110, y + 48, x + 110 + stemLen, y + 50, 0xFF4CA854);
				graphics.fill(x + 110, y + 48, x + 110 + stemLen, y + 49, FloralGuiArt.argb(0.75F, glowRgb));
				// 进度推进途中生出嫩绿小芽与末端小花蕾
				if (progress > 0.35F) {
					FloralGuiArt.drawCenteredWidget(graphics, x + 116.0F, y + 46.5F, -0.75F, 6.8F, 6.8F, 64, 0, 64, 64, 0xE882DC78);
				}
				if (progress > 0.70F) {
					FloralGuiArt.drawCenteredWidget(graphics, x + 121.0F, y + 51.5F, 2.35F, 6.8F, 6.8F, 64, 0, 64, 64, 0xE882DC78);
				}
				float budScale = 5.5F + progress * 3.0F;
				FloralGuiArt.drawCenteredWidget(graphics, x + 110.0F + stemLen, y + 49.0F, timeSec * 2.2F, budScale, budScale, 0, 128, 32, 32, FloralGuiArt.argb(0.92F, glowRgb));
			}
		}

		// 5. 中央「双层绿叶光环 × 五瓣丝绸繁花盛放核心」
		float gentleSpin = working ? timeSec * 0.95F : timeSec * 0.16F;
		float idlePulse = 0.94F + 0.06F * Mth.sin(timeSec * 2.4F);

		// 底层旋转嫩叶花环（常驻淡雅，工作时亮起并放大）
		float wreathSize = working ? (38.0F + progress * 5.0F) : (34.0F * idlePulse);
		int wreathColor = working ? FloralGuiArt.argb(0.65F + progress * 0.30F, 0x7ED878) : FloralGuiArt.argb(0.42F, 0x86AE78);
		FloralGuiArt.drawCenteredWidget(graphics, cx, cy, -gentleSpin * 0.65F, wreathSize, wreathSize, 0, 64, 64, 64, wreathColor);

		// 工作中叠加旋转神圣光阵
		if (working) {
			float haloSize = 33.0F + progress * 8.0F;
			FloralGuiArt.drawCenteredWidget(graphics, cx, cy, gentleSpin * 0.85F, haloSize, haloSize, 128, 0, 128, 128, FloralGuiArt.argb(0.32F + progress * 0.50F, glowRgb));
		}

		// 5 片精致丝绸花瓣随 0% -> 100% 依次舒展绽放！
		for (int i = 0; i < 5; i++) {
			float petalFill = working ? Mth.clamp((progress - i * 0.2F) / 0.2F, 0.0F, 1.0F) : 0.0F;
			float angle = gentleSpin + (float) (Math.PI * 2.0 * i / 5.0);
			float dist = working ? (5.0F + petalFill * 5.2F) : (5.4F * idlePulse);
			float pw = working ? (9.0F + petalFill * 4.8F) : 9.2F;
			float ph = working ? (10.0F + petalFill * 5.6F) : 10.2F;

			float px = cx + Mth.sin(angle) * dist;
			float py = cy - Mth.cos(angle) * dist;

			int petalColor;
			if (!working || petalFill <= 0.01F) {
				petalColor = FloralGuiArt.argb(0.34F, 0xA4B898); // 待机柔和嫩绿花蕾轮廓
			} else {
				float alpha = Mth.lerp(petalFill, 0.45F, 0.96F);
				int rgb = petalFill > 0.78F ? glowRgb : activeRgb;
				petalColor = FloralGuiArt.argb(alpha, rgb);
			}
			FloralGuiArt.drawCenteredWidget(graphics, px, py, angle, pw, ph, 0, 0, 64, 64, petalColor);
		}

		// 花心金色花蕊星芒
		float starSize = working ? (8.5F + progress * 6.5F + Mth.sin(timeSec * 6.0F) * 1.2F) : (6.8F * idlePulse);
		int starColor = working ? FloralGuiArt.argb(0.75F + progress * 0.25F, 0xFFF49A) : FloralGuiArt.argb(0.45F, 0xD8C480);
		FloralGuiArt.drawCenteredWidget(graphics, cx, cy, timeSec * 1.4F, starSize, starSize, 64, 64, 64, 64, starColor);

		// 6. 输出槽：若有灵花成品则常驻柔和呼吸花环；刚淬炼完成时触发华丽绽放涟漪！
		if (this.menu.slots.get(2).hasItem()) {
			float outGlow = 0.26F + 0.14F * Mth.sin(timeSec * 3.0F);
			FloralGuiArt.drawCenteredWidget(graphics, x + 140.0F, y + 49.0F, timeSec * 0.5F, 28.0F, 28.0F, 128, 0, 128, 128, FloralGuiArt.argb(outGlow, 0xFFE484));
		}
		long burstElapsed = nowMs - this.finishBurstStartMs;
		if (this.finishBurstStartMs > 0L && burstElapsed >= 0L && burstElapsed < 850L) {
			float bt = burstElapsed / 850.0F;
			float fade = 1.0F - bt;
			float ringSz = 22.0F + bt * 26.0F;
			FloralGuiArt.drawCenteredWidget(graphics, x + 140.0F, y + 49.0F, bt * 2.2F, ringSz, ringSz, 128, 0, 128, 128, FloralGuiArt.argb(fade * 0.85F, this.finishBurstRgb));
		}

		// 7. 右上角「花艺小图鉴」悬停嫩叶书签
		boolean guideHovered = isGuideHovered(mouseX, mouseY);
		FloralGuiArt.drawGuideBookmark(graphics, x + BOOKMARK_X, y + BOOKMARK_Y, guideHovered, timeSec);

		// 8. 底部藤叶缎带状态文字（与下方物品栏彻底隔离，永不重叠！）
		Component hint;
		int textColor;
		if (working && active != null) {
			int pct = Math.round(progress * 100.0F);
			Component flowerName = ModItems.getSpiritFlower(active).getDefaultInstance().getHoverName();
			hint = Component.translatable("gui.floral_shadow.extractor.progress_named", flowerName, pct);
			textColor = 0xFF000000 | darkenForParchment(active.primaryColor());
		} else {
			hint = Component.translatable("gui.floral_shadow.extractor.idle");
			textColor = 0xFF6B533B;
		}
		int tw = this.font.width(hint);
		graphics.text(this.font, hint, x + (this.imageWidth - tw) / 2, y + 83, textColor, false);
	}

	@Override
	protected void extractTooltip(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
		super.extractTooltip(graphics, mouseX, mouseY);
		if (this.menu.getCarried().isEmpty() && isGuideHovered(mouseX, mouseY)) {
			List<Component> lines = List.of(
					Component.translatable("gui.floral_shadow.extractor.guide.title").withStyle(ChatFormatting.GOLD, ChatFormatting.BOLD),
					Component.translatable("gui.floral_shadow.extractor.guide.rule").withStyle(ChatFormatting.GRAY),
					Component.translatable("gui.floral_shadow.extractor.guide.redthorn").withStyle(ChatFormatting.RED),
					Component.translatable("gui.floral_shadow.extractor.guide.slumber").withStyle(ChatFormatting.LIGHT_PURPLE),
					Component.translatable("gui.floral_shadow.extractor.guide.orchid").withStyle(ChatFormatting.AQUA),
					Component.translatable("gui.floral_shadow.extractor.guide.sun_ember").withStyle(ChatFormatting.YELLOW),
					Component.translatable("gui.floral_shadow.extractor.guide.wither_curse").withStyle(ChatFormatting.DARK_AQUA)
			);
			graphics.setComponentTooltipForNextFrame(this.font, lines, mouseX, mouseY);
		}
	}

	private boolean isGuideHovered(int mouseX, int mouseY) {
		int gx = this.leftPos + BOOKMARK_X;
		int gy = this.topPos + BOOKMARK_Y;
		return mouseX >= gx && mouseX <= gx + 16 && mouseY >= gy && mouseY <= gy + 16;
	}

	private static int darkenForParchment(int rgb) {
		int r = (int) (((rgb >> 16) & 0xFF) * 0.72F);
		int g = (int) (((rgb >> 8) & 0xFF) * 0.72F);
		int b = (int) ((rgb & 0xFF) * 0.72F);
		return (r << 16) | (g << 8) | b;
	}
}

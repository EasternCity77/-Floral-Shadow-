package com.floralshadow.client.gui;

import com.floralshadow.FloralShadowMod;
import com.floralshadow.block.entity.BlossomAltarBlockEntity;
import com.floralshadow.core.FlowerCoreType;
import com.floralshadow.item.SpringBreathCrystalItem;
import com.floralshadow.menu.BlossomAltarMenu;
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
 * 花神石台「白玉神殿花庭」2× 高精繁花树叶动态 GUI（176×196）：
 * - 2× 高精破框白玉莲瓣、翡翠苔叶与鎏金长青藤画框（512×512 无损采样）；
 * - 圣庭内部常驻升腾灵光孢子与飘零白玉花瓣；
 * - 3 条金叶仪式光轨实时汇聚对应花神色 / 落芳弓七彩流光进入中央圣阵；
 * - 中央双层八瓣花神圣阵逆向加速旋转 + 6 片白玉莲瓣向心聚能；
 * - 下方「藤蔓开花」动态进度轨随进度生长翠绿藤条，并沿途绽放 4 朵仪式主题小花！
 * - 右上角悬停「花神祭典图鉴」嫩叶书签，清晰展示全部三阶无序仪式配方。
 */
public class BlossomAltarScreen extends AbstractContainerScreen<BlossomAltarMenu> {
	private static final Identifier TEXTURE = FloralShadowMod.id("textures/gui/container/blossom_altar.png");
	private static final int GUI_W = 176;
	private static final int GUI_H = 196;
	private static final int BOOKMARK_X = 148;
	private static final int BOOKMARK_Y = 5;

	private float prevProgress = 0.0F;
	private long finishBurstStartMs = 0L;
	private int finishBurstRgb = 0x7CF2A4;

	public BlossomAltarScreen(BlossomAltarMenu menu, Inventory playerInventory, Component title) {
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
		graphics.text(this.font, this.title, this.titleLabelX, this.titleLabelY, 0xFF3A4B3C, false);
		graphics.text(this.font, this.playerInventoryTitle, this.inventoryLabelX, this.inventoryLabelY, 0xFF4C5B4D, false);
	}

	@Override
	public void extractBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
		super.extractBackground(graphics, mouseX, mouseY, partialTick);
		int x = this.leftPos;
		int y = this.topPos;
		long nowMs = System.currentTimeMillis();
		float timeSec = (nowMs % 3_600_000L) / 1000.0F;

		// 1. 绘制 2× 高精破框白玉鎏金莲花圣庭底板（200×216 视觉画布）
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
		int ritualId = this.menu.getRitualId();
		int statusCode = this.menu.getStatusCode();
		boolean channeling = (statusCode == 1 && progress > 0.0F);
		int ritualRgb = ritualColor(ritualId, nowMs);

		// 检测仪式完成瞬间的礼赞圣辉涟漪
		if (this.prevProgress > 0.72F && !channeling && this.menu.slots.get(3).hasItem()) {
			this.finishBurstStartMs = nowMs;
			this.finishBurstRgb = ritualRgb;
		}
		this.prevProgress = progress;

		// 2. 圣庭内部常驻升腾翡翠孢子与飘零白玉花瓣（精准裁剪防溢出）
		FloralGuiArt.drawAmbientFoliage(graphics, x, y, timeSec, channeling ? ritualRgb : 0xB8F5D4, true);

		// 3. 3 个无序仪式输入槽的淡雅星莲空槽水印
		int[][] inputCenters = {{26, 56}, {50, 35}, {74, 56}};
		for (int i = 0; i < 3; i++) {
			if (!this.menu.slots.get(i).hasItem()) {
				float breathe = 0.58F + 0.20F * Mth.sin(timeSec * 2.0F + i * 1.1F);
				FloralGuiArt.drawCenteredWidget(
						graphics,
						x + inputCenters[i][0], y + inputCenters[i][1],
						timeSec * 0.25F * (i % 2 == 0 ? 1.0F : -1.0F),
						14.0F, 14.0F,
						160, 128, 32, 32,
						FloralGuiArt.argb(breathe, 0xFFFFFF)
				);
			}
		}

		// 4. 中央神圣共鸣阵（cx = x+106, cy = y+46）
		float cx = x + 106.0F;
		float cy = y + 46.0F;
		float idleBreath = 0.94F + 0.06F * Mth.sin(timeSec * 2.0F);

		// 常驻淡金圣阵呼吸底纹
		float baseHaloSize = channeling ? (32.0F + progress * 8.0F) : (26.0F * idleBreath);
		float baseSpin = channeling ? timeSec * (1.2F + progress * 2.2F) : timeSec * 0.22F;
		int baseHaloColor = channeling
				? FloralGuiArt.argb(0.55F + progress * 0.40F, ritualRgb)
				: FloralGuiArt.argb(0.32F, 0xD2B86A);
		FloralGuiArt.drawCenteredWidget(graphics, cx, cy, baseSpin, baseHaloSize, baseHaloSize, 128, 0, 128, 128, baseHaloColor);

		if (channeling) {
			// 三路金叶光轨奔涌流光汇入中央圣阵外环！
			FloralGuiArt.drawConduitFlow(
					graphics,
					x + 34.0F, y + 56.0F, x + 52.0F, y + 62.0F, x + 77.0F, y + 58.0F, x + 92.5F, y + 49.0F,
					timeSec, 0.72F, 3, ritualRgb, 0.95F
			);
			FloralGuiArt.drawConduitFlow(
					graphics,
					x + 59.0F, y + 35.0F, x + 75.0F, y + 32.5F, x + 85.0F, y + 38.0F, x + 93.0F, y + 43.0F,
					timeSec + 0.28F, 0.72F, 3, ritualRgb, 0.95F
			);
			FloralGuiArt.drawConduitFlow(
					graphics,
					x + 82.0F, y + 53.0F, x + 87.0F, y + 51.5F, x + 90.0F, y + 50.0F, x + 92.5F, y + 48.0F,
					timeSec + 0.56F, 0.85F, 2, ritualRgb, 0.95F
			);
			// 通往输出莲座的圣光流桥
			FloralGuiArt.drawConduitFlow(
					graphics,
					x + 120.5F, y + 46.0F, x + 125.0F, y + 46.0F, x + 129.0F, y + 46.0F, x + 133.0F, y + 46.0F,
					timeSec, 1.15F, 2, 0xFFF4A8, 0.55F + progress * 0.45F
			);

			// 逆旋内层绿叶圣环
			FloralGuiArt.drawCenteredWidget(
					graphics, cx, cy, -baseSpin * 0.85F,
					27.0F + progress * 4.0F, 27.0F + progress * 4.0F,
					0, 64, 64, 64,
					FloralGuiArt.argb(0.50F + progress * 0.40F, 0xA8F8C6)
			);

			// 6 片白玉花瓣随进度逆旋向心聚能！
			float convergeDist = Mth.lerp(progress, 10.5F, 3.8F);
			for (int i = 0; i < 6; i++) {
				float ang = -baseSpin * 1.15F + (float) (Math.PI * 2.0 * i / 6.0);
				float px = cx + Mth.sin(ang) * convergeDist;
				float py = cy - Mth.cos(ang) * convergeDist;
				float pSz = Mth.lerp(progress, 8.2F, 10.8F);
				FloralGuiArt.drawCenteredWidget(
						graphics, px, py, ang, pSz, pSz, 0, 0, 64, 64,
						FloralGuiArt.argb(0.65F + progress * 0.30F, ritualRgb)
				);
			}

			// 圣阵中心璀璨星芒
			float starSz = 10.0F + progress * 10.0F + Mth.sin(timeSec * 8.0F) * 1.5F;
			FloralGuiArt.drawCenteredWidget(graphics, cx, cy, timeSec * 2.4F, starSz, starSz, 64, 64, 64, 64, FloralGuiArt.argb(0.85F, 0xFFFFFF));

			// 5. 下方「藤蔓开花」动态进度轨 (x+25..151, y+72..74)：藤条向右生长，沿途绽放 4 朵小花！
			int trackLeft = x + 26;
			int trackW = 124;
			int fillW = Math.round(progress * trackW);
			if (fillW > 0) {
				graphics.fill(trackLeft, y + 72, trackLeft + fillW, y + 74, 0xFF3E9C5C);
				graphics.fill(trackLeft, y + 72, trackLeft + fillW, y + 73, FloralGuiArt.argb(0.80F, ritualRgb));

				// 沿途 4 个开花里程碑（20% / 45% / 70% / 95%）
				float[] milestones = {0.20F, 0.45F, 0.70F, 0.95F};
				for (int m = 0; m < milestones.length; m++) {
					if (progress >= milestones[m]) {
						float bloomT = Mth.clamp((progress - milestones[m]) / 0.12F, 0.0F, 1.0F);
						float fx = trackLeft + milestones[m] * trackW;
						float fy = y + 73.0F;
						float leafDir = (m % 2 == 0) ? -0.85F : 2.30F;
						FloralGuiArt.drawCenteredWidget(graphics, fx - 3.5F, fy + (m % 2 == 0 ? -1.8F : 1.8F), leafDir, 6.2F * bloomT, 6.2F * bloomT, 64, 0, 64, 64, 0xEE7CE896);
						float flSz = (5.0F + 3.2F * bloomT) + Mth.sin(timeSec * 4.0F + m) * 0.4F;
						FloralGuiArt.drawCenteredWidget(graphics, fx, fy, timeSec * 0.9F + m, flSz, flSz, 0, 128, 32, 32, FloralGuiArt.argb(0.96F, ritualRgb));
					}
				}
			}
		} else {
			// 待机微弱星心
			FloralGuiArt.drawCenteredWidget(graphics, cx, cy, timeSec * 0.6F, 7.5F * idleBreath, 7.5F * idleBreath, 64, 64, 64, 64, FloralGuiArt.argb(0.45F, 0xE8D894));
		}

		// 6. 输出圣莲槽：成品礼赞光环 & 完成瞬间圣辉绽放涟漪
		if (this.menu.slots.get(3).hasItem()) {
			float outGlow = 0.30F + 0.14F * Mth.sin(timeSec * 2.8F);
			FloralGuiArt.drawCenteredWidget(graphics, x + 146.0F, y + 46.0F, -timeSec * 0.55F, 30.0F, 30.0F, 128, 0, 128, 128, FloralGuiArt.argb(outGlow, 0xFFF29C));
		}
		long burstElapsed = nowMs - this.finishBurstStartMs;
		if (this.finishBurstStartMs > 0L && burstElapsed >= 0L && burstElapsed < 900L) {
			float bt = burstElapsed / 900.0F;
			float fade = 1.0F - bt;
			float ringSz = 24.0F + bt * 28.0F;
			FloralGuiArt.drawCenteredWidget(graphics, x + 146.0F, y + 46.0F, bt * 2.6F, ringSz, ringSz, 128, 0, 128, 128, FloralGuiArt.argb(fade * 0.90F, this.finishBurstRgb));
		}

		// 7. 右上角「花神祭典图鉴」悬停嫩叶书签
		boolean guideHovered = isGuideHovered(mouseX, mouseY);
		FloralGuiArt.drawGuideBookmark(graphics, x + BOOKMARK_X, y + BOOKMARK_Y, guideHovered, timeSec);

		// 8. 底部白玉鎏金缎带状态提示（与下方物品栏彻底隔离！）
		Component statusText;
		int textColor;
		boolean isWarning = false;
		if (statusCode == 2) {
			statusText = Component.translatable("gui.floral_shadow.altar.biome_required");
			textColor = 0xFFB82A2A;
			isWarning = true;
		} else if (statusCode == 3) {
			statusText = Component.translatable("gui.floral_shadow.altar.structure_broken");
			textColor = 0xFFB82A2A;
			isWarning = true;
		} else if (channeling) {
			int pct = Math.round(progress * 100.0F);
			Component targetName = ritualTargetName(ritualId);
			statusText = targetName != null
					? Component.translatable("gui.floral_shadow.altar.channeling_named", targetName, pct)
					: Component.translatable("gui.floral_shadow.altar.channeling", pct);
			textColor = 0xFF286E46;
		} else {
			statusText = Component.translatable("gui.floral_shadow.altar.idle");
			textColor = 0xFF5D6659;
		}
		int tw = this.font.width(statusText);
		int textX = x + (this.imageWidth - tw) / 2 + (isWarning ? 5 : 0);
		if (isWarning) {
			float shake = Mth.sin(timeSec * 14.0F) * 0.55F;
			FloralGuiArt.drawCenteredWidget(graphics, textX - 7.0F + shake, y + 87.5F, 0.0F, 9.5F, 9.5F, 192, 128, 32, 32, 0xF0FFFFFF);
		}
		graphics.text(this.font, statusText, textX, y + 84, textColor, false);
	}

	@Override
	protected void extractTooltip(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
		super.extractTooltip(graphics, mouseX, mouseY);
		if (this.menu.getCarried().isEmpty() && isGuideHovered(mouseX, mouseY)) {
			List<Component> lines = List.of(
					Component.translatable("gui.floral_shadow.altar.guide.title").withStyle(ChatFormatting.GOLD, ChatFormatting.BOLD),
					Component.translatable("gui.floral_shadow.altar.guide.structure").withStyle(ChatFormatting.GREEN),
					Component.translatable("gui.floral_shadow.altar.guide.crystal").withStyle(ChatFormatting.AQUA),
					Component.translatable("gui.floral_shadow.altar.guide.bow").withStyle(ChatFormatting.LIGHT_PURPLE),
					Component.translatable("gui.floral_shadow.altar.guide.cores").withStyle(ChatFormatting.YELLOW),
					Component.translatable("gui.floral_shadow.altar.guide.catalysts").withStyle(ChatFormatting.GRAY)
			);
			graphics.setComponentTooltipForNextFrame(this.font, lines, mouseX, mouseY);
		}
	}

	private boolean isGuideHovered(int mouseX, int mouseY) {
		int gx = this.leftPos + BOOKMARK_X;
		int gy = this.topPos + BOOKMARK_Y;
		return mouseX >= gx && mouseX <= gx + 16 && mouseY >= gy && mouseY <= gy + 16;
	}

	private static Component ritualTargetName(int ritualId) {
		if (ritualId == BlossomAltarBlockEntity.RITUAL_SPRING_CRYSTAL) {
			return ModItems.SPRING_BREATH_CRYSTAL.getDefaultInstance().getHoverName();
		}
		if (ritualId == BlossomAltarBlockEntity.RITUAL_FALLING_BOW) {
			return ModItems.FALLING_BLOSSOM_BOW.getDefaultInstance().getHoverName();
		}
		if (ritualId >= BlossomAltarBlockEntity.RITUAL_CORE_BASE) {
			int idx = ritualId - BlossomAltarBlockEntity.RITUAL_CORE_BASE;
			if (idx >= 0 && idx < FlowerCoreType.values().length) {
				FlowerCoreType type = FlowerCoreType.BY_ID.apply(idx);
				return ModItems.getCore(type).getDefaultInstance().getHoverName();
			}
		}
		return null;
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

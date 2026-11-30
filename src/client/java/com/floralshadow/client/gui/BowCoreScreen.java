package com.floralshadow.client.gui;

import com.floralshadow.FloralShadowMod;
import com.floralshadow.core.FlowerCoreType;
import com.floralshadow.item.BlossomCoreItem;
import com.floralshadow.item.FallingBlossomBowItem;
import com.floralshadow.menu.BowCoreMenu;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

import java.util.List;

/**
 * 落芳弓核心插槽「活体灵木弓匣 · 六境动态蜕变」2× 高精 GUI（176×196，按 G 打开）：
 * - 空槽时为「休眠缠绕青藤枝」，纯净绿藤无花朵；
 * - 放入 5 种不同花神核心时，界面主色调、四角花朵、弓心图腾与「左右两侧专属装饰侧翼」
 *   （红棘刺刃翼 / 眠花捕梦帘 / 幽兰水波飞羽 / 逐阳日冕金翼 / 枯荣枯枝魂链）
 *   全部在 ~0.48 秒内以核心槽为中心向左右两侧动态生长展开！
 */
public class BowCoreScreen extends AbstractContainerScreen<BowCoreMenu> {
	private static final Identifier BASE_TEX = FloralShadowMod.id("textures/gui/container/bow_core.png");
	private static final Identifier VINES_TEX = FloralShadowMod.id("textures/gui/container/bow_core_vines.png");
	private static final Identifier WINGS_TEX = FloralShadowMod.id("textures/gui/container/bow_core_wings.png");
	private static final int GUI_W = 176;
	private static final int GUI_H = 196;
	private static final int BOOKMARK_X = 148;
	private static final int BOOKMARK_Y = 5;
	private static final long WING_UNFURL_MS = 480L;

	// 平滑主题渐变与侧翼展开状态
	private boolean initializedTheme = false;
	private int lastThemeKey = Integer.MIN_VALUE;
	private int curWingIdx = 0;
	private int prevWingIdx = 0;
	private long wingUnfurlStartMs = 0L;
	private long lastFrameMs = 0L;
	private long awakenBurstStartMs = 0L;
	private int awakenBurstRgb = 0x7AE088;

	private int curVineRgb = 0x56B45A;
	private int curChamberTopRgb = 0xD8EED4;
	private int curChamberBotRgb = 0xB8D8B8;
	private float curChamberAlpha = 0.24F;
	private int curGlowRgb = 0x86DC88;
	private float curBloomFactor = 0.0F;

	public BowCoreScreen(BowCoreMenu menu, Inventory playerInventory, Component title) {
		super(menu, playerInventory, title, GUI_W, GUI_H);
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
		ItemStack core = this.menu.getSocketedCoreStack();
		int titleInk = 0xFF344838;
		if (!core.isEmpty() && core.getItem() instanceof BlossomCoreItem coreItem && !BlossomCoreItem.isDepleted(core)) {
			titleInk = 0xFF000000 | darkenInk(coreItem.getCoreType().primaryColor());
		}
		graphics.text(this.font, this.title, this.titleLabelX, this.titleLabelY, titleInk, false);
		graphics.text(this.font, this.playerInventoryTitle, this.inventoryLabelX, this.inventoryLabelY, 0xFF4C564E, false);

		int locked = this.menu.getLockedHotbarSlot();
		if (locked >= 0 && locked < 9) {
			FloralGuiArt.drawLockedSlotBadge(graphics, 8 + locked * 18, 172);
		}
	}

	@Override
	public void extractBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
		super.extractBackground(graphics, mouseX, mouseY, partialTick);
		int x = this.leftPos;
		int y = this.topPos;
		long nowMs = System.currentTimeMillis();
		float dt = this.lastFrameMs == 0L ? 0.016F : Mth.clamp((nowMs - this.lastFrameMs) / 1000.0F, 0.001F, 0.1F);
		this.lastFrameMs = nowMs;
		float timeSec = (nowMs % 3_600_000L) / 1000.0F;

		ItemStack coreStack = this.menu.getSocketedCoreStack();
		FlowerCoreType coreType = (coreStack.getItem() instanceof BlossomCoreItem ci) ? ci.getCoreType() : null;
		boolean depleted = coreType != null && BlossomCoreItem.isDepleted(coreStack);
		boolean withered = coreType != null && !depleted && BlossomCoreItem.isWithered(coreStack);
		boolean sunInDaylight = isPlayerInSunlight();

		ThemePalette target = resolveTheme(coreType, withered, depleted, sunInDaylight);
		int themeKey = coreType == null ? -1 : (depleted ? 20 : (withered ? 10 + coreType.id() : coreType.id()));
		int targetWingIdx = coreType == null ? 0 : (coreType.id() + 1);

		if (!this.initializedTheme) {
			this.curVineRgb = target.vineRgb;
			this.curChamberTopRgb = target.chamberTopRgb;
			this.curChamberBotRgb = target.chamberBotRgb;
			this.curChamberAlpha = target.chamberAlpha;
			this.curGlowRgb = target.glowRgb;
			this.curBloomFactor = (coreType != null && !depleted) ? 1.0F : 0.0F;
			this.curWingIdx = targetWingIdx;
			this.prevWingIdx = targetWingIdx;
			this.lastThemeKey = themeKey;
			this.initializedTheme = true;
		} else {
			if (targetWingIdx != this.curWingIdx) {
				this.prevWingIdx = this.curWingIdx;
				this.curWingIdx = targetWingIdx;
				this.wingUnfurlStartMs = nowMs;
			}
			if (themeKey != this.lastThemeKey) {
				if (coreType != null && !depleted) {
					this.awakenBurstStartMs = nowMs;
					this.awakenBurstRgb = target.glowRgb;
				}
				this.lastThemeKey = themeKey;
			}
			float smooth = 1.0F - (float) Math.exp(-dt * 8.5);
			this.curVineRgb = FloralGuiArt.lerpRgb(this.curVineRgb, target.vineRgb, smooth);
			this.curChamberTopRgb = FloralGuiArt.lerpRgb(this.curChamberTopRgb, target.chamberTopRgb, smooth);
			this.curChamberBotRgb = FloralGuiArt.lerpRgb(this.curChamberBotRgb, target.chamberBotRgb, smooth);
			this.curChamberAlpha = Mth.lerp(smooth, this.curChamberAlpha, target.chamberAlpha);
			this.curGlowRgb = FloralGuiArt.lerpRgb(this.curGlowRgb, target.glowRgb, smooth);
			this.curBloomFactor = Mth.lerp(smooth, this.curBloomFactor, (coreType != null && !depleted) ? 1.0F : 0.0F);
		}

		// 1. 绘制干净中性活体灵木底匣（已移除旧的固定圆弧）
		graphics.blit(
				RenderPipelines.GUI_TEXTURED, BASE_TEX,
				x - 12, y - 10,
				0.0F, 0.0F,
				200, 216,
				400, 432,
				512, 512,
				0xFFFFFFFF
		);

		// 2. 上方弓匣密室主题氛围光晕
		int topWash = FloralGuiArt.argb(this.curChamberAlpha, this.curChamberTopRgb);
		int botWash = FloralGuiArt.argb(this.curChamberAlpha * 0.72F, this.curChamberBotRgb);
		graphics.fillGradient(x + 11, y + 24, x + 165, y + 76, topWash, botWash);

		// 3. 外框动态着色「活体藤蔓边框层」
		graphics.blit(
				RenderPipelines.GUI_TEXTURED, VINES_TEX,
				x - 12, y - 10,
				0.0F, 0.0F,
				200, 216,
				400, 432,
				512, 512,
				0xFF000000 | this.curVineRgb
		);

		// 4. 上方密室内专属 60fps 氛围粒子（位于侧翼后方，层次更通透）
		drawThemeParticles(graphics, x, y, timeSec, coreType, withered, depleted, sunInDaylight);

		// 5. 核心特色：6 形态专属 2× 高精装饰侧翼 + 切换时「从中心向左右两侧生长展开」动效！
		drawDynamicWings(graphics, x, y, nowMs, timeSec, coreType, withered, depleted, sunInDaylight);

		// 6. 沿当前核心专属侧翼轮廓游走的动态灵能流光与微动特效！
		float cx = x + 88.0F;
		float cy = y + 47.0F;
		if (coreType != null && !depleted) {
			drawWingEnergyStreams(graphics, x, y, timeSec, coreType, withered, sunInDaylight);
		}

		// 7. 中央弓心专属动态图腾（位于侧翼中央、核心槽外环）
		if (coreType == null) {
			float breath = 0.62F + 0.24F * Mth.sin(timeSec * 2.2F);
			FloralGuiArt.drawCenteredAtlas(
					graphics, FloralGuiArt.BOW_MOTIFS_TEX,
					cx, cy, timeSec * 0.28F, 15.0F, 15.0F,
					224, 128, 32, 32,
					FloralGuiArt.argb(breath, 0xFFFFFF)
			);
		} else if (!depleted) {
			drawCoreHeartTotem(graphics, cx, cy, timeSec, coreType, withered, sunInDaylight);
		}

		// 放入/切换核心瞬间的觉醒涟漪脉冲
		long burstElapsed = nowMs - this.awakenBurstStartMs;
		if (this.awakenBurstStartMs > 0L && burstElapsed >= 0L && burstElapsed < 650L) {
			float bt = burstElapsed / 650.0F;
			float fade = 1.0F - bt;
			float ringSz = 24.0F + bt * 50.0F;
			FloralGuiArt.drawCenteredWidget(
					graphics, cx, cy, bt * 1.8F, ringSz, ringSz,
					128, 0, 128, 128,
					FloralGuiArt.argb(fade * 0.85F, this.awakenBurstRgb)
			);
		}

		// 8. 放核激活时，四角外框与隔断中央盛开对应花神的专属花朵（空槽时纯净青藤无花）
		if (coreType != null && this.curBloomFactor > 0.04F) {
			int flowerU = coreType.id() * 48;
			float sc = this.curBloomFactor * (withered ? 0.82F : 1.0F);
			int tint = withered ? FloralGuiArt.argb(0.75F, 0xD2C49A) : FloralGuiArt.argb(this.curBloomFactor, 0xFFFFFF);
			float gentleSway = Mth.sin(timeSec * 1.8F) * 0.06F;

			FloralGuiArt.drawCenteredAtlas(graphics, FloralGuiArt.BOW_MOTIFS_TEX, x + 5.0F, y + 5.0F, gentleSway, 20.0F * sc, 20.0F * sc, flowerU, 0, 48, 48, tint);
			FloralGuiArt.drawCenteredAtlas(graphics, FloralGuiArt.BOW_MOTIFS_TEX, x + 171.0F, y + 6.0F, -gentleSway, 19.0F * sc, 19.0F * sc, flowerU, 0, 48, 48, tint);
			FloralGuiArt.drawCenteredAtlas(graphics, FloralGuiArt.BOW_MOTIFS_TEX, x + 5.0F, y + 191.0F, -gentleSway, 16.0F * sc, 16.0F * sc, flowerU, 0, 48, 48, tint);
			FloralGuiArt.drawCenteredAtlas(graphics, FloralGuiArt.BOW_MOTIFS_TEX, x + 171.0F, y + 191.0F, gentleSway, 16.0F * sc, 16.0F * sc, flowerU, 0, 48, 48, tint);
			FloralGuiArt.drawCenteredAtlas(graphics, FloralGuiArt.BOW_MOTIFS_TEX, x + 88.0F, y + 99.0F, 0.0F, 12.0F * sc, 12.0F * sc, flowerU, 0, 48, 48, tint);
		}

		// 9. 叶脉水晶耐久条 (x+47..129, y+70..73) + 逐阳烬实时日照/暗夜徽章（巧妙置于耐久条左侧，不与侧翼冲突！）
		if (coreType != null) {
			if (coreType == FlowerCoreType.SUN_EMBER && !depleted) {
				int crestU = sunInDaylight ? 64 : 96;
				float pulse = 1.0F + 0.06F * Mth.sin(timeSec * 3.0F);
				FloralGuiArt.drawCenteredAtlas(
						graphics, FloralGuiArt.BOW_MOTIFS_TEX,
						x + 37.5F, y + 71.5F,
						sunInDaylight ? timeSec * 0.35F : Mth.sin(timeSec * 1.5F) * 0.08F,
						10.5F * pulse, 10.5F * pulse,
						crestU, 128, 32, 32,
						0xF2FFFFFF
				);
			}
			int rem = BlossomCoreItem.getRemainingDurability(coreStack);
			int max = Math.max(1, coreStack.getMaxDamage());
			float ratio = Mth.clamp((float) rem / max, 0.0F, 1.0F);
			int barW = Math.round(ratio * 82.0F);
			if (barW > 0) {
				int barRgb = depleted ? 0x7A7268 : (withered ? 0xD89624 : this.curGlowRgb);
				graphics.fill(x + 47, y + 70, x + 47 + barW, y + 73, 0xFF000000 | darkenInk(barRgb));
				graphics.fill(x + 47, y + 70, x + 47 + barW, y + 72, 0xFF000000 | barRgb);
				graphics.fill(x + 47, y + 70, x + 47 + barW, y + 71, 0x99FFFFFF);
			}
		}

		// 10. 右上角悬停「核心插槽指南」嫩叶书签
		FloralGuiArt.drawGuideBookmark(graphics, x + BOOKMARK_X, y + BOOKMARK_Y, isGuideHovered(mouseX, mouseY), timeSec);

		// 11. 底部清晰状态缎带文字
		Component status;
		int textColor;
		if (coreType == null) {
			status = Component.translatable("gui.floral_shadow.bow_core.empty");
			textColor = 0xFF566858;
		} else if (depleted) {
			status = Component.translatable("gui.floral_shadow.bow_core.depleted");
			textColor = 0xFFB82A2A;
		} else {
			int rem = BlossomCoreItem.getRemainingDurability(coreStack);
			int max = coreStack.getMaxDamage();
			Component coreName = coreStack.getHoverName();
			if (withered) {
				status = Component.translatable("gui.floral_shadow.bow_core.withered_named", coreName, rem, max);
				textColor = 0xFFB46A14;
			} else if (coreType == FlowerCoreType.REDTHORN) {
				int crit = BlossomCoreItem.getRedthornCritPercent(coreStack);
				status = Component.translatable("gui.floral_shadow.bow_core.redthorn_status", coreName, rem, max, crit);
				textColor = 0xFF9C1630;
			} else if (coreType == FlowerCoreType.SUN_EMBER) {
				status = Component.translatable(
						sunInDaylight ? "gui.floral_shadow.bow_core.sun_day" : "gui.floral_shadow.bow_core.sun_night",
						coreName, rem, max
				);
				textColor = sunInDaylight ? 0xFFA65E0C : 0xFF6E5438;
			} else {
				status = Component.translatable("gui.floral_shadow.bow_core.active_named", coreName, rem, max);
				textColor = 0xFF000000 | darkenInk(coreType.primaryColor());
			}
		}
		int tw = this.font.width(status);
		graphics.text(this.font, status, x + (this.imageWidth - tw) / 2, y + 82, textColor, false);
	}

	/**
	 * 绘制 6 形态差异化装饰侧翼，并在切换核心时执行「从中央核心槽向左右两侧生长展开」的丝滑扫光动画！
	 */
	private void drawDynamicWings(
			GuiGraphicsExtractor graphics, int x, int y, long nowMs, float timeSec,
			FlowerCoreType coreType, boolean withered, boolean depleted, boolean sunInDaylight
	) {
		int wingX = x + 8;
		int wingY = y + 20;
		float breatheY = depleted ? 0.0F : Mth.sin(timeSec * 1.9F) * 0.55F;

		int curTint;
		if (depleted) {
			curTint = 0xD0868078;
		} else if (withered) {
			curTint = 0xE6D8C290;
		} else if (coreType == FlowerCoreType.SUN_EMBER && !sunInDaylight) {
			curTint = 0xF0D0A878;
		} else {
			curTint = 0xFFFFFFFF;
		}

		long elapsed = nowMs - this.wingUnfurlStartMs;
		boolean unfurling = this.wingUnfurlStartMs > 0L && elapsed >= 0L && elapsed < WING_UNFURL_MS && this.prevWingIdx != this.curWingIdx;

		if (unfurling) {
			float rawT = elapsed / (float) WING_UNFURL_MS;
			float ease = 1.0F - (1.0F - rawT) * (1.0F - rawT) * (1.0F - rawT); // easeOutCubic

			// 1) 旧侧翼柔和淡出
			float oldAlpha = (1.0F - ease) * 0.85F;
			if (oldAlpha > 0.02F) {
				blitWingStrip(graphics, wingX, wingY, breatheY, this.prevWingIdx, FloralGuiArt.argb(oldAlpha, 0xFFFFFF));
			}

			// 2) 新侧翼从中央 x+88 向左右两侧逐步展开绘制！
			int centerScreenX = x + 88;
			int halfSpan = Math.max(2, Math.round(ease * 80.0F));
			graphics.enableScissor(centerScreenX - halfSpan, y + 18, centerScreenX + halfSpan, y + 78);
			blitWingStrip(graphics, wingX, wingY, breatheY, this.curWingIdx, curTint);
			graphics.disableScissor();

			// 3) 展开前沿伴随一对主题色流光星尘向左右扫过！
			float sweepAlpha = Mth.sin(rawT * (float) Math.PI) * 0.92F;
			float sparkSz = 11.0F + 4.0F * (1.0F - rawT);
			FloralGuiArt.drawCenteredWidget(graphics, centerScreenX - halfSpan, y + 47.0F, rawT * 4.0F, sparkSz, sparkSz, 64, 64, 64, 64, FloralGuiArt.argb(sweepAlpha, this.curGlowRgb));
			FloralGuiArt.drawCenteredWidget(graphics, centerScreenX + halfSpan, y + 47.0F, -rawT * 4.0F, sparkSz, sparkSz, 64, 64, 64, 64, FloralGuiArt.argb(sweepAlpha, this.curGlowRgb));
		} else {
			blitWingStrip(graphics, wingX, wingY, breatheY, this.curWingIdx, curTint);
		}
	}

	private static void blitWingStrip(GuiGraphicsExtractor graphics, int drawX, int drawY, float offsetY, int stripIdx, int tintColor) {
		var pose = graphics.pose();
		pose.pushMatrix();
		pose.translate(0.0F, offsetY);
		graphics.blit(
				RenderPipelines.GUI_TEXTURED, WINGS_TEX,
				drawX, drawY,
				0.0F, (float) (stripIdx * 112),
				160, 56,
				320, 112,
				512, 1024,
				tintColor
		);
		pose.popMatrix();
	}

	/**
	 * 每种核心专属的侧翼流光与微动点缀（精准贴合 5 套截然不同的侧翼线条轨迹！）。
	 */
	private void drawWingEnergyStreams(
			GuiGraphicsExtractor graphics, int x, int y, float timeSec,
			FlowerCoreType type, boolean withered, boolean sunInDaylight
	) {
		float speed = withered ? 0.35F : 0.68F;
		float intensity = withered ? 0.42F : 0.88F;
		switch (type) {
			case REDTHORN -> {
				// 沿上扬双刃蔷薇刺翼向外疾驰的猩红火星流光
				FloralGuiArt.drawConduitFlow(graphics, x + 76, y + 45, x + 60, y + 42, x + 38, y + 38, x + 16, y + 30, timeSec, speed * 1.15F, 3, 0xFF486C, intensity);
				FloralGuiArt.drawConduitFlow(graphics, x + 100, y + 45, x + 116, y + 42, x + 138, y + 38, x + 160, y + 30, timeSec + 0.3F, speed * 1.15F, 3, 0xFF486C, intensity);
			}
			case SLUMBER -> {
				// 沿垂柳捕梦帘舒缓游走的银紫梦光 + 垂坠流苏尖端轻柔摇曳的星月微闪！
				FloralGuiArt.drawConduitFlow(graphics, x + 76, y + 43, x + 62, y + 28, x + 36, y + 29, x + 16, y + 47, timeSec, speed * 0.65F, 2, 0xE6BAFF, intensity * 0.85F);
				FloralGuiArt.drawConduitFlow(graphics, x + 100, y + 43, x + 114, y + 28, x + 140, y + 29, x + 160, y + 47, timeSec + 0.4F, speed * 0.65F, 2, 0xE6BAFF, intensity * 0.85F);
				// 两侧星月流苏微风轻摆闪烁星光
				float sway = Mth.sin(timeSec * 2.1F) * 1.4F;
				float twinkle = 0.55F + 0.40F * Mth.sin(timeSec * 3.8F);
				FloralGuiArt.drawCenteredWidget(graphics, x + 41.0F + sway, y + 64.0F, timeSec * 0.8F, 6.2F, 6.2F, 64, 64, 64, 64, FloralGuiArt.argb(twinkle * intensity, 0xFFF2C8));
				FloralGuiArt.drawCenteredWidget(graphics, x + 135.0F - sway, y + 64.0F, -timeSec * 0.8F, 6.2F, 6.2F, 64, 64, 64, 64, FloralGuiArt.argb(twinkle * intensity, 0xFFF2C8));
			}
			case ORCHID -> {
				// 沿 S 形流水丝带轻盈滑行的冰蓝晨露光珠
				FloralGuiArt.drawConduitFlow(graphics, x + 76, y + 43, x + 58, y + 27, x + 42, y + 61, x + 16, y + 38, timeSec, speed * 0.85F, 3, 0x8EF2FF, intensity);
				FloralGuiArt.drawConduitFlow(graphics, x + 100, y + 43, x + 118, y + 27, x + 134, y + 61, x + 160, y + 38, timeSec + 0.35F, speed * 0.85F, 3, 0x8EF2FF, intensity);
			}
			case SUN_EMBER -> {
				// 沿炽阳金翼羽翎向外辐射的烈日星辉（白天耀眼、夜晚柔和琥珀）
				int sunCol = sunInDaylight ? 0xFFF082 : 0xE69A4A;
				float sInt = sunInDaylight ? intensity : intensity * 0.55F;
				FloralGuiArt.drawConduitFlow(graphics, x + 76, y + 46, x + 56, y + 43, x + 36, y + 44, x + 16, y + 47, timeSec, speed * (sunInDaylight ? 1.0F : 0.55F), 3, sunCol, sInt);
				FloralGuiArt.drawConduitFlow(graphics, x + 100, y + 46, x + 120, y + 43, x + 140, y + 44, x + 160, y + 47, timeSec + 0.25F, speed * (sunInDaylight ? 1.0F : 0.55F), 3, sunCol, sInt);
			}
			case WITHER_CURSE -> {
				// 沿幽暗枯枝与魂链蜿蜒游走的青蓝魂火 + 魂晶上方跃动火苗
				FloralGuiArt.drawConduitFlow(graphics, x + 75, y + 49, x + 64, y + 61, x + 46, y + 61, x + 22, y + 51, timeSec, speed * 0.78F, 3, 0x52F6FF, intensity);
				FloralGuiArt.drawConduitFlow(graphics, x + 101, y + 49, x + 112, y + 61, x + 130, y + 61, x + 154, y + 51, timeSec + 0.38F, speed * 0.78F, 3, 0x52F6FF, intensity);
				float flicker = 0.65F + 0.32F * Mth.sin(timeSec * 6.2F);
				FloralGuiArt.drawCenteredAtlas(graphics, FloralGuiArt.BOW_MOTIFS_TEX, x + 59.0F, y + 59.0F - Mth.sin(timeSec * 4.5F) * 1.2F, 0.0F, 6.2F, 8.2F, 160, 128, 32, 32, FloralGuiArt.argb(flicker * intensity, 0x62F8FF));
				FloralGuiArt.drawCenteredAtlas(graphics, FloralGuiArt.BOW_MOTIFS_TEX, x + 117.0F, y + 59.0F - Mth.cos(timeSec * 4.5F) * 1.2F, 0.0F, 6.2F, 8.2F, 160, 128, 32, 32, FloralGuiArt.argb(flicker * intensity, 0x62F8FF));
			}
		}
	}

	private void drawCoreHeartTotem(
			GuiGraphicsExtractor graphics, float cx, float cy, float timeSec,
			FlowerCoreType type, boolean withered, boolean sunInDaylight
	) {
		float speedScale = withered ? 0.35F : 1.0F;
		float alpha = (withered ? 0.50F : 0.86F) * this.curBloomFactor;
		int col = FloralGuiArt.argb(alpha, this.curGlowRgb);

		switch (type) {
			case REDTHORN -> {
				FloralGuiArt.drawCenteredAtlas(graphics, FloralGuiArt.BOW_MOTIFS_TEX, cx, cy, timeSec * 0.75F * speedScale, 42.0F, 42.0F, 0, 64, 64, 64, col);
				FloralGuiArt.drawCenteredAtlas(graphics, FloralGuiArt.BOW_MOTIFS_TEX, cx, cy, -timeSec * 0.45F * speedScale, 32.0F, 32.0F, 0, 64, 64, 64, FloralGuiArt.argb(alpha * 0.65F, 0xFFD478));
			}
			case SLUMBER -> {
				float ripple = 1.0F + 0.08F * Mth.sin(timeSec * 2.0F);
				FloralGuiArt.drawCenteredAtlas(graphics, FloralGuiArt.BOW_MOTIFS_TEX, cx, cy, timeSec * 0.32F * speedScale, 42.0F * ripple, 42.0F * ripple, 64, 64, 64, 64, col);
				FloralGuiArt.drawCenteredAtlas(graphics, FloralGuiArt.BOW_MOTIFS_TEX, cx, cy, -timeSec * 0.22F * speedScale, 33.0F, 33.0F, 64, 64, 64, 64, FloralGuiArt.argb(alpha * 0.55F, 0xF4DAFF));
			}
			case ORCHID -> {
				float flap = 0.90F + 0.14F * Mth.sin(timeSec * 2.8F * speedScale);
				FloralGuiArt.drawCenteredAtlas(graphics, FloralGuiArt.BOW_MOTIFS_TEX, cx, cy, Mth.sin(timeSec * 1.4F) * 0.06F, 48.0F * flap, 38.0F, 128, 64, 64, 64, col);
				FloralGuiArt.drawCenteredWidget(graphics, cx, cy, timeSec * 0.35F * speedScale, 36.0F, 36.0F, 128, 0, 128, 128, FloralGuiArt.argb(alpha * 0.42F, 0xB8F8FF));
			}
			case SUN_EMBER -> {
				float dayMult = sunInDaylight ? 1.0F : 0.42F;
				float sz = sunInDaylight ? (44.0F + 2.5F * Mth.sin(timeSec * 3.5F)) : 37.0F;
				FloralGuiArt.drawCenteredAtlas(graphics, FloralGuiArt.BOW_MOTIFS_TEX, cx, cy, timeSec * 0.65F * speedScale * dayMult, sz, sz, 192, 64, 64, 64, col);
				FloralGuiArt.drawCenteredAtlas(graphics, FloralGuiArt.BOW_MOTIFS_TEX, cx, cy, -timeSec * 0.38F * speedScale * dayMult, sz * 0.78F, sz * 0.78F, 192, 64, 64, 64, FloralGuiArt.argb(alpha * 0.58F, 0xFFF8B8));
			}
			case WITHER_CURSE -> {
				FloralGuiArt.drawCenteredAtlas(graphics, FloralGuiArt.BOW_MOTIFS_TEX, cx, cy, timeSec * 0.42F * speedScale, 42.0F, 42.0F, 0, 128, 64, 64, FloralGuiArt.argb(alpha, 0x52F6FF));
				FloralGuiArt.drawCenteredAtlas(graphics, FloralGuiArt.BOW_MOTIFS_TEX, cx, cy, -timeSec * 0.28F * speedScale, 35.0F, 35.0F, 0, 128, 64, 64, FloralGuiArt.argb(alpha * 0.75F, 0x9C68FF));
			}
		}
	}

	private void drawThemeParticles(
			GuiGraphicsExtractor graphics, int x, int y, float timeSec,
			FlowerCoreType type, boolean withered, boolean depleted, boolean sunInDaylight
	) {
		graphics.enableScissor(x + 11, y + 24, x + 165, y + 76);

		if (type == null || depleted) {
			int leafRgb = depleted ? 0x8E8272 : 0x6AC86E;
			for (int i = 0; i < 6; i++) {
				float period = 7.5F + (i % 3) * 1.8F;
				float phase = ((timeSec + i * 1.9F) % period) / period;
				float fade = Mth.sin(phase * (float) Math.PI);
				float px = x + 18.0F + ((i * 27) % 140) + Mth.sin(timeSec * 0.9F + i) * 7.0F;
				float py = y + 22.0F + phase * 56.0F;
				FloralGuiArt.drawCenteredWidget(graphics, px, py, timeSec * 0.5F + i, 6.5F, 6.5F, 64, 0, 64, 64, FloralGuiArt.argb(fade * 0.34F, leafRgb));
			}
			graphics.disableScissor();
			return;
		}

		for (int i = 0; i < 9; i++) {
			float period = (type == FlowerCoreType.SLUMBER ? 6.8F : 4.8F) + (i % 4) * 1.25F;
			float phase = ((timeSec + i * 1.37F) % period) / period;
			float fade = Mth.sin(phase * (float) Math.PI);
			if (fade <= 0.03F) continue;

			float baseX = x + 16.0F + ((i * 21) % 144);
			float sway = Mth.sin(timeSec * (1.2F + (i % 3) * 0.35F) + i * 1.9F) * 8.0F;
			float px = baseX + sway;
			boolean rises = (type == FlowerCoreType.ORCHID || type == FlowerCoreType.SUN_EMBER || type == FlowerCoreType.WITHER_CURSE);
			float py = rises ? (y + 74.0F - phase * 52.0F) : (y + 22.0F + phase * 52.0F);
			float rot = timeSec * (i % 2 == 0 ? 0.85F : -0.75F) + i;
			float alpha = fade * (withered ? 0.28F : 0.52F);

			if (i % 2 == 0) {
				int pCol = withered ? 0xBCA876 : this.curGlowRgb;
				FloralGuiArt.drawCenteredWidget(graphics, px, py, rot, 6.2F, 6.8F, 0, 0, 64, 64, FloralGuiArt.argb(alpha, pCol));
			} else {
				switch (type) {
					case REDTHORN -> FloralGuiArt.drawCenteredAtlas(graphics, FloralGuiArt.BOW_MOTIFS_TEX, px, py, 0.0F, 6.0F, 7.5F, 160, 128, 32, 32, FloralGuiArt.argb(alpha, 0xFF6A48));
					case SLUMBER -> FloralGuiArt.drawCenteredAtlas(graphics, FloralGuiArt.BOW_MOTIFS_TEX, px, py, 0.0F, 6.5F, 6.5F, 192, 128, 32, 32, FloralGuiArt.argb(alpha * 0.9F, 0xE8B8FF));
					case ORCHID -> FloralGuiArt.drawCenteredAtlas(graphics, FloralGuiArt.BOW_MOTIFS_TEX, px, py, 0.0F, 5.8F, 5.8F, 192, 128, 32, 32, FloralGuiArt.argb(alpha, 0xA8F6FF));
					case SUN_EMBER -> FloralGuiArt.drawCenteredAtlas(graphics, FloralGuiArt.BOW_MOTIFS_TEX, px, py, 0.0F, 6.4F, 8.0F, 160, 128, 32, 32, FloralGuiArt.argb(alpha, sunInDaylight ? 0xFFE068 : 0xE88E42));
					case WITHER_CURSE -> FloralGuiArt.drawCenteredAtlas(graphics, FloralGuiArt.BOW_MOTIFS_TEX, px, py, 0.0F, 6.8F, 8.5F, 160, 128, 32, 32, FloralGuiArt.argb(alpha * 1.15F, 0x52F6FF));
				}
			}
		}
		graphics.disableScissor();
	}

	@Override
	protected void extractTooltip(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
		super.extractTooltip(graphics, mouseX, mouseY);
		if (this.menu.getCarried().isEmpty() && isGuideHovered(mouseX, mouseY)) {
			List<Component> lines = List.of(
					Component.translatable("gui.floral_shadow.bow_core.guide.title").withStyle(ChatFormatting.GOLD, ChatFormatting.BOLD),
					Component.translatable("gui.floral_shadow.bow_core.guide.swap").withStyle(ChatFormatting.GREEN),
					Component.translatable("gui.floral_shadow.bow_core.guide.repair").withStyle(ChatFormatting.AQUA),
					Component.translatable("gui.floral_shadow.bow_core.guide.redthorn").withStyle(ChatFormatting.RED)
			);
			graphics.setComponentTooltipForNextFrame(this.font, lines, mouseX, mouseY);
		}
	}

	private boolean isGuideHovered(int mouseX, int mouseY) {
		int gx = this.leftPos + BOOKMARK_X;
		int gy = this.topPos + BOOKMARK_Y;
		return mouseX >= gx && mouseX <= gx + 16 && mouseY >= gy && mouseY <= gy + 16;
	}

	private static boolean isPlayerInSunlight() {
		Player player = Minecraft.getInstance().player;
		if (player == null) return true;
		return FallingBlossomBowItem.isInSunlight(player.level(), player.blockPosition());
	}

	private record ThemePalette(int vineRgb, int chamberTopRgb, int chamberBotRgb, float chamberAlpha, int glowRgb) {}

	private static ThemePalette resolveTheme(FlowerCoreType type, boolean withered, boolean depleted, boolean sunInDaylight) {
		if (type == null) {
			return new ThemePalette(0x54B25A, 0xD6F0D2, 0xB4D8B4, 0.24F, 0x7CE082);
		}
		if (depleted) {
			return new ThemePalette(0x7C746A, 0x625A52, 0x423C36, 0.30F, 0x8E867C);
		}
		if (withered) {
			return new ThemePalette(0xB49242, 0xA8883C, 0x6E5624, 0.32F, 0xD6AE52);
		}
		return switch (type) {
			case REDTHORN -> new ThemePalette(0xD8284C, 0xB81C38, 0x5E0C1C, 0.38F, 0xFF486C);
			case SLUMBER -> new ThemePalette(0x9E64F2, 0x6C32C2, 0x321862, 0.38F, 0xCE9AFF);
			case ORCHID -> new ThemePalette(0x46CAF4, 0x2AA8DC, 0x16688E, 0.34F, 0x7CEAFF);
			case SUN_EMBER -> sunInDaylight
					? new ThemePalette(0xF6A422, 0xF49A1A, 0xB4560A, 0.36F, 0xFFD452)
					: new ThemePalette(0xC27E3A, 0x7A441A, 0x422410, 0.34F, 0xE89B4C);
			case WITHER_CURSE -> new ThemePalette(0x6E42C8, 0x241046, 0x0E2434, 0.56F, 0x52F6FF);
		};
	}

	private static int darkenInk(int rgb) {
		int r = (int) (((rgb >> 16) & 0xFF) * 0.68F);
		int g = (int) (((rgb >> 8) & 0xFF) * 0.68F);
		int b = (int) ((rgb & 0xFF) * 0.68F);
		return (r << 16) | (g << 8) | b;
	}
}

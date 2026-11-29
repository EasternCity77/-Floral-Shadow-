package com.floralshadow.client.gui;

import com.floralshadow.FloralShadowMod;
import com.floralshadow.core.FlowerCoreType;
import com.floralshadow.item.BlossomCoreItem;
import com.floralshadow.item.BlossomPouchItem;
import com.floralshadow.item.FallingBlossomBowItem;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.joml.Matrix3x2fStack;

/**
 * 「五核五派」高精深描边异形动态准星 HUD + 满蓄柔和四角屏幕氛围暗角：
 * 每颗花神核心拥有彻底不同的几何构型（拒绝圆形雷同！）、三色立体深描边工艺与专属力学节拍：
 * - 空弓：4 片深墨绿描边嫩叶光圈；
 * - 红棘心：5 瓣天鹅绒深描边绯红玫瑰高速旋翼 + 3 箭血棘落点标 + 暴击率微标；
 * - 眠花种：【纯纵向帷幕】上下新月雕花穹顶 + 两侧悬空摇摆鎏金星链捕梦风铃（满蓄 0.14s 时停后优雅揭幕！）；
 * - 幽兰魄：【纯横向宽翼】流线三层冰蓝兰花双翼 + 中央水镜水平标尺 + 扩散水纹 + 底部 2 颗立体露珠（提示群奶就绪）；
 * - 逐阳烬：【精密日晷狙击瞄具】4 角 45° 鎏金光学卡尺方框 + 左右弧形太阳光能计 + 顶部昼/夜双态太阳/弯月圣徽；
 * - 枯荣咒：【45° 锐角破损大菱形禁术牢笼】4 枚炭黑暗紫倒刺爪 + 诡魅双拍心跳 + 满蓄猛然向内咬合点亮 4 枚电光灵魂青符文石！
 */
public final class FloralReticleHud {
	private static final Identifier VIGNETTE_CORNER_TEX = FloralShadowMod.id("textures/gui/hud/hud_vignette_corner.png");
	private static final Identifier BURST_RING_TEX = FloralShadowMod.id("textures/gui/hud/hud_burst_ring.png");
	private static final Identifier EMPTY_LEAF_TEX = FloralShadowMod.id("textures/gui/hud/hud_empty_leaf.png");

	private static final Identifier REDTHORN_PETAL_TEX = FloralShadowMod.id("textures/gui/hud/hud_redthorn_petal.png");
	private static final Identifier REDTHORN_PIP_TEX = FloralShadowMod.id("textures/gui/hud/hud_redthorn_pip.png");

	private static final Identifier SLUMBER_ARCH_TEX = FloralShadowMod.id("textures/gui/hud/hud_slumber_arch.png");
	private static final Identifier SLUMBER_PENDULUM_TEX = FloralShadowMod.id("textures/gui/hud/hud_slumber_pendulum.png");
	private static final Identifier SLUMBER_MOON_TEX = FloralShadowMod.id("textures/gui/hud/hud_slumber_moon.png");

	private static final Identifier ORCHID_WING_TEX = FloralShadowMod.id("textures/gui/hud/hud_orchid_wing.png");
	private static final Identifier ORCHID_RULER_TEX = FloralShadowMod.id("textures/gui/hud/hud_orchid_ruler.png");
	private static final Identifier ORCHID_DEW_TEX = FloralShadowMod.id("textures/gui/hud/hud_orchid_dew.png");

	private static final Identifier SUN_CALIPER_TEX = FloralShadowMod.id("textures/gui/hud/hud_sun_caliper.png");
	private static final Identifier SUN_GAUGE_TEX = FloralShadowMod.id("textures/gui/hud/hud_sun_gauge.png");
	private static final Identifier SUN_CREST_TEX = FloralShadowMod.id("textures/gui/hud/hud_sun_crest.png");
	private static final Identifier SUN_MOON_CREST_TEX = FloralShadowMod.id("textures/gui/hud/hud_sun_moon_crest.png");

	private static final Identifier WITHER_CORNER_TEX = FloralShadowMod.id("textures/gui/hud/hud_wither_corner.png");
	private static final Identifier WITHER_RUNE_TEX = FloralShadowMod.id("textures/gui/hud/hud_wither_rune.png");

	private static final int FULL_COLOR_TINT = 0xFFFFFF;
	private static final int WITHERED_TINT = 0xB4A4A0;

	private static float fadeAlpha = 0.0F;
	private static float vignetteAlpha = 0.0F;
	private static float bloomTime = 0.0F;
	private static float drawElapsed = 0.0F;
	private static boolean wasFullCharge = false;
	private static float lastChargeProgress = 0.0F;
	private static FlowerCoreType lastCoreType = null;
	private static boolean lastWithered = false;
	private static int lastRedthornCritPct = 0;
	private static boolean lastOrchidGroupReady = false;
	private static boolean lastSunInDaylight = true;
	private static long lastFrameNanos = 0L;

	private FloralReticleHud() {}

	public static void render(GuiGraphicsExtractor graphics, DeltaTracker deltaTracker) {
		Minecraft client = Minecraft.getInstance();
		Player player = client.player;
		if (player == null || client.gui.screen() != null) {
			fadeAlpha = 0.0F;
			vignetteAlpha = 0.0F;
			wasFullCharge = false;
			return;
		}

		long now = System.nanoTime();
		float dt = lastFrameNanos == 0L ? 0.016F : Math.min(0.08F, (now - lastFrameNanos) / 1_000_000_000.0F);
		lastFrameNanos = now;

		boolean drawingBlossomBow = player.isUsingItem()
				&& player.getUseItem().getItem() instanceof FallingBlossomBowItem;

		if (drawingBlossomBow) {
			ItemStack bow = player.getUseItem();
			float partialTick = deltaTracker.getGameTimeDeltaPartialTick(true);
			int usedTicks = bow.getUseDuration(player) - player.getUseItemRemainingTicks();
			int requiredTicks = FallingBlossomBowItem.getRequiredChargeTicks(player.level(), player, bow);
			float smoothTicks = Math.max(0.0F, usedTicks + partialTick);
			float charge = Mth.clamp(smoothTicks / Math.max(1, requiredTicks), 0.0F, 1.0F);

			lastChargeProgress = charge;
			lastCoreType = FallingBlossomBowItem.getActiveCoreType(bow);
			lastWithered = FallingBlossomBowItem.isCoreWithered(bow);
			drawElapsed += dt;

			if (lastCoreType == FlowerCoreType.REDTHORN) {
				lastRedthornCritPct = BlossomCoreItem.getRedthornCritPercent(FallingBlossomBowItem.getCoreStack(bow));
			} else {
				lastRedthornCritPct = 0;
			}
			if (lastCoreType == FlowerCoreType.ORCHID) {
				lastOrchidGroupReady = player.hasInfiniteMaterials()
						|| BlossomPouchItem.hasFlowerDust(player, FlowerCoreType.ORCHID, 2);
			}
			if (lastCoreType == FlowerCoreType.SUN_EMBER) {
				lastSunInDaylight = FallingBlossomBowItem.isInSunlight(player.level(), player.blockPosition());
			}

			fadeAlpha = Math.min(1.0F, fadeAlpha + dt * 8.0F);
			if (charge >= 1.0F) {
				if (!wasFullCharge) {
					bloomTime = 0.0F;
					wasFullCharge = true;
				} else {
					bloomTime += dt;
				}
				vignetteAlpha = Math.min(1.0F, vignetteAlpha + dt * 4.5F);
			} else {
				wasFullCharge = false;
				bloomTime = 0.0F;
				vignetteAlpha = Math.max(0.0F, vignetteAlpha - dt * 5.0F);
			}
		} else {
			fadeAlpha = Math.max(0.0F, fadeAlpha - dt * 5.2F);
			vignetteAlpha = Math.max(0.0F, vignetteAlpha - dt * 5.5F);
			if (fadeAlpha <= 0.005F && vignetteAlpha <= 0.005F) {
				wasFullCharge = false;
				bloomTime = 0.0F;
				drawElapsed = 0.0F;
				return;
			}
			drawElapsed += dt;
			if (wasFullCharge) {
				bloomTime += dt;
			}
		}

		Matrix3x2fStack pose = graphics.pose();

		// 满蓄四角柔和电影氛围晕染（绝对远离准星中心，仅在屏幕四个最边缘角落微光泛晕）
		if (vignetteAlpha > 0.01F && lastCoreType != null) {
			renderFullChargeCornerVignette(graphics, pose, lastCoreType);
		}

		if (fadeAlpha <= 0.005F) {
			return;
		}

		float cx = graphics.guiWidth() / 2.0F;
		float cy = graphics.guiHeight() / 2.0F;
		float jitter = (lastWithered && drawingBlossomBow) ? Mth.sin((now / 1_000_000_000.0F) * 28.0F) * 0.65F : 0.0F;

		if (lastCoreType == null) {
			renderEmptyLeafReticle(graphics, pose, cx, cy, jitter);
			return;
		}

		switch (lastCoreType) {
			case REDTHORN -> renderRedthornReticle(graphics, pose, client, cx, cy, jitter);
			case SLUMBER -> renderSlumberReticle(graphics, pose, cx, cy, jitter);
			case ORCHID -> renderOrchidReticle(graphics, pose, cx, cy, jitter);
			case SUN_EMBER -> renderSunEmberReticle(graphics, pose, cx, cy, jitter);
			case WITHER_CURSE -> renderWitherCurseReticle(graphics, pose, cx, cy, jitter);
		}
	}

	// ==================== 电影感满蓄四角氛围晕染 ====================

	private static void renderFullChargeCornerVignette(GuiGraphicsExtractor g, Matrix3x2fStack pose, FlowerCoreType core) {
		int tintRgb = switch (core) {
			case REDTHORN -> 0xB8183A;
			case SLUMBER -> 0x8A52DC;
			case ORCHID -> 0x26A8D4;
			case SUN_EMBER -> (lastSunInDaylight && !lastWithered) ? 0xE6A01A : 0x946E2E;
			case WITHER_CURSE -> 0x4E1B6E;
		};
		if (lastWithered) {
			tintRgb = core.witheredColor();
		}
		float pulse = 0.88F + 0.12F * Mth.sin(bloomTime * 3.4F);
		float alpha = vignetteAlpha * 0.24F * pulse;
		int col = withAlpha(tintRgb, alpha);

		int sw = g.guiWidth();
		int sh = g.guiHeight();
		float cw = sw * 0.27F;
		float ch = sh * 0.30F;
		float sx = cw / 128.0F;
		float sy = ch / 128.0F;

		// 左上角
		pose.pushMatrix();
		pose.scale(sx, sy);
		g.blit(RenderPipelines.GUI_TEXTURED, VIGNETTE_CORNER_TEX, 0, 0, 0, 0, 128, 128, 128, 128, col);
		pose.popMatrix();

		// 右上角（水平镜像）
		pose.pushMatrix();
		pose.translate(sw, 0.0F);
		pose.scale(-sx, sy);
		g.blit(RenderPipelines.GUI_TEXTURED, VIGNETTE_CORNER_TEX, 0, 0, 0, 0, 128, 128, 128, 128, col);
		pose.popMatrix();

		// 左下角（垂直镜像）
		pose.pushMatrix();
		pose.translate(0.0F, sh);
		pose.scale(sx, -sy);
		g.blit(RenderPipelines.GUI_TEXTURED, VIGNETTE_CORNER_TEX, 0, 0, 0, 0, 128, 128, 128, 128, col);
		pose.popMatrix();

		// 右下角（双向镜像）
		pose.pushMatrix();
		pose.translate(sw, sh);
		pose.scale(-sx, -sy);
		g.blit(RenderPipelines.GUI_TEXTURED, VIGNETTE_CORNER_TEX, 0, 0, 0, 0, 128, 128, 128, 128, col);
		pose.popMatrix();
	}

	// ==================== 0. 无核心：深描边四叶清风光圈 ====================

	private static void renderEmptyLeafReticle(GuiGraphicsExtractor g, Matrix3x2fStack pose, float cx, float cy, float jitter) {
		float ease = easeOutCubic(lastChargeProgress);
		float radius = (wasFullCharge ? 17.0F + easeOutBack(Mth.clamp(bloomTime / 0.24F, 0.0F, 1.0F)) * 5.0F : Mth.lerp(ease, 33.0F, 17.0F)) + jitter;
		float rot = wasFullCharge ? (0.8F + bloomTime * 1.15F) : ease * 0.8F;
		int col = withAlpha(FULL_COLOR_TINT, Mth.lerp(ease, 0.40F, 0.88F) * fadeAlpha);
		for (int i = 0; i < 4; i++) {
			float a = rot + (float) (Math.PI * 0.5 * i);
			pose.pushMatrix();
			pose.translate(cx, cy);
			pose.rotate(a);
			pose.translate(0.0F, -radius);
			pose.scale(0.24F, 0.24F);
			g.blit(RenderPipelines.GUI_TEXTURED, EMPTY_LEAF_TEX, -32, -32, 0, 0, 64, 64, 64, 64, col);
			pose.popMatrix();
		}
	}

	// ==================== 1. 红棘心：五瓣深描边猩红玫瑰旋翼 + 3 连血棘散射标 ====================

	private static void renderRedthornReticle(GuiGraphicsExtractor g, Matrix3x2fStack pose, Minecraft client, float cx, float cy, float jitter) {
		FlowerCoreType t = FlowerCoreType.REDTHORN;
		int spriteRgb = lastWithered ? WITHERED_TINT : FULL_COLOR_TINT;
		int glowRgb = lastWithered ? t.witheredColor() : t.glowColor();
		float ease = easeOutCubic(lastChargeProgress);

		float radius;
		float rot;
		float scale;
		if (wasFullCharge) {
			float spring = easeOutBack(Mth.clamp(bloomTime / 0.25F, 0.0F, 1.0F));
			radius = 17.5F + spring * 6.5F + Mth.sin(bloomTime * 4.5F) * 0.8F + jitter;
			float burstKick = easeOutCubic(Mth.clamp(bloomTime / 0.34F, 0.0F, 1.0F)) * 1.65F;
			rot = 1.15F + burstKick + bloomTime * 2.85F;
			scale = 0.29F + spring * 0.06F;
		} else {
			radius = Mth.lerp(ease, 36.0F, 17.5F) + jitter;
			rot = ease * 1.15F;
			scale = Mth.lerp(ease, 0.20F, 0.29F);
		}

		// 满蓄瞬间血红冲击光波
		if (wasFullCharge && bloomTime < 0.36F) {
			float pt = bloomTime / 0.36F;
			drawCenteredScaled(g, pose, BURST_RING_TEX, cx, cy, 128, 128, pt * 0.7F,
					Mth.lerp(easeOutCubic(pt), 0.25F, 0.88F),
					withAlpha(glowRgb, (1.0F - pt) * (1.0F - pt) * 0.90F * fadeAlpha));
		}

		// 5 瓣天鹅绒深描边玫瑰花瓣
		int petalCol = withAlpha(spriteRgb, Mth.lerp(ease, 0.48F, 0.96F) * fadeAlpha);
		for (int i = 0; i < 5; i++) {
			float a = rot + (float) (Math.PI * 2.0 * i / 5.0);
			pose.pushMatrix();
			pose.translate(cx, cy);
			pose.rotate(a);
			pose.translate(0.0F, -radius);
			pose.scale(scale, scale);
			g.blit(RenderPipelines.GUI_TEXTURED, REDTHORN_PETAL_TEX, -32, -32, 0, 0, 64, 64, 64, 64, petalCol);
			pose.popMatrix();
		}

		// 满蓄：水平 3 箭分裂落点血棘标 + 暴击微标
		if (wasFullCharge) {
			float pipP = easeOutBack(Mth.clamp(bloomTime / 0.25F, 0.0F, 1.0F));
			float pipA = Mth.clamp(bloomTime / 0.14F, 0.0F, 1.0F) * 0.96F * fadeAlpha;
			int pipCol = withAlpha(spriteRgb, pipA);
			float spreadX = 24.0F + pipP * 14.0F;
			drawCenteredScaled(g, pose, REDTHORN_PIP_TEX, cx - spreadX, cy, 32, 32, (float) (-Math.PI / 2.0), 0.36F, pipCol);
			drawCenteredScaled(g, pose, REDTHORN_PIP_TEX, cx + spreadX, cy, 32, 32, (float) (Math.PI / 2.0), 0.36F, pipCol);
			drawCenteredScaled(g, pose, REDTHORN_PIP_TEX, cx, cy + 24.0F + pipP * 5.0F, 32, 32, (float) Math.PI, 0.28F, pipCol);

			if (lastRedthornCritPct > 0 && pipA > 0.2F) {
				String critLabel = "✦ " + lastRedthornCritPct + "%";
				int tw = client.font.width(critLabel);
				g.text(client.font, critLabel, (int) (cx - tw / 2.0F), (int) (cy + 36.0F), withAlpha(glowRgb, pipA * 0.94F), true);
			}
		}
	}

	// ==================== 2. 眠花种：【纯纵向帷幕】上下新月雕花穹顶 + 摇摆鎏金星链 ====================

	private static void renderSlumberReticle(GuiGraphicsExtractor g, Matrix3x2fStack pose, float cx, float cy, float jitter) {
		FlowerCoreType t = FlowerCoreType.SLUMBER;
		int spriteRgb = lastWithered ? WITHERED_TINT : FULL_COLOR_TINT;
		int glowRgb = lastWithered ? t.witheredColor() : t.glowColor();
		float ease = easeOutCubic(lastChargeProgress);

		// 呼应「满蓄先时间静止 0.14s → 随后优雅揭幕」的独一无二戏剧节奏！
		float revealTime = Math.max(0.0F, bloomTime - 0.14F);
		float archY;
		float moonY;
		float archScale;
		float swingAngle = 0.0F;

		if (wasFullCharge) {
			float open = easeOutBack(Mth.clamp(revealTime / 0.34F, 0.0F, 1.0F));
			float breathe = Mth.sin(revealTime * 2.2F) * 1.1F;
			archY = Mth.lerp(open, 20.0F, 28.5F) + breathe + jitter;
			moonY = Mth.lerp(open, 21.0F, 29.0F) + breathe + jitter;
			archScale = Mth.lerp(open, 0.42F, 0.48F);
			// 揭幕后左右鎏金星链像催眠风铃般缓慢温柔摇摆
			swingAngle = Mth.sin(revealTime * 2.3F) * 0.14F * Mth.clamp(revealTime / 0.35F, 0.0F, 1.0F);
		} else {
			archY = Mth.lerp(ease, 39.0F, 20.0F) + jitter;
			moonY = Mth.lerp(ease, 38.0F, 21.0F) + jitter;
			archScale = Mth.lerp(ease, 0.34F, 0.42F);
		}

		// 满蓄时间停顿刹那的静谧星涟漪
		if (wasFullCharge && bloomTime < 0.42F) {
			float pt = bloomTime / 0.42F;
			drawCenteredScaled(g, pose, BURST_RING_TEX, cx, cy, 128, 128, 0.0F,
					Mth.lerp(easeOutCubic(pt), 0.30F, 0.92F),
					withAlpha(glowRgb, (1.0F - pt) * 0.72F * fadeAlpha));
		}

		int mainCol = withAlpha(spriteRgb, Mth.lerp(ease, 0.48F, 0.96F) * fadeAlpha);

		// 顶部华丽新月雕花穹顶
		drawCenteredScaled(g, pose, SLUMBER_ARCH_TEX, cx, cy - archY, 160, 56, 0.0F, archScale, mainCol);

		// 底部优雅弯月托底
		drawCenteredScaled(g, pose, SLUMBER_MOON_TEX, cx, cy + moonY, 96, 44, 0.0F, archScale * 0.98F, mainCol);

		// 两侧从顶部穹顶两端自由垂下的鎏金星链捕梦风铃（以悬挂顶端为旋转支点自然摆动！）
		float anchorX = 32.0F * (archScale / 0.48F);
		float anchorY = cy - archY + 6.0F;
		float chainScale = archScale * 0.80F;
		float chainAlpha = Mth.lerp(ease, 0.25F, 0.95F) * fadeAlpha;
		int chainCol = withAlpha(spriteRgb, chainAlpha);

		// 左侧风铃星链
		pose.pushMatrix();
		pose.translate(cx - anchorX, anchorY);
		pose.rotate(-0.07F + swingAngle);
		pose.scale(chainScale, chainScale);
		g.blit(RenderPipelines.GUI_TEXTURED, SLUMBER_PENDULUM_TEX, -18, 0, 0, 0, 36, 96, 36, 96, chainCol);
		pose.popMatrix();

		// 右侧风铃星链（反相轻摆）
		pose.pushMatrix();
		pose.translate(cx + anchorX, anchorY);
		pose.rotate(0.07F - swingAngle);
		pose.scale(chainScale, chainScale);
		g.blit(RenderPipelines.GUI_TEXTURED, SLUMBER_PENDULUM_TEX, -18, 0, 0, 0, 36, 96, 36, 96, chainCol);
		pose.popMatrix();
	}

	// ==================== 3. 幽兰魄：【纯横向宽翼】冰蓝兰花双翼 + 水镜标尺 + 露珠群奶标 ====================

	private static void renderOrchidReticle(GuiGraphicsExtractor g, Matrix3x2fStack pose, float cx, float cy, float jitter) {
		FlowerCoreType t = FlowerCoreType.ORCHID;
		int spriteRgb = lastWithered ? WITHERED_TINT : FULL_COLOR_TINT;
		int glowRgb = lastWithered ? t.witheredColor() : t.glowColor();
		float ease = easeOutCubic(lastChargeProgress);

		float wingDist;
		float wingScale;
		float wingFlap = 0.0F;
		if (wasFullCharge) {
			float open = easeOutBack(Mth.clamp(bloomTime / 0.28F, 0.0F, 1.0F));
			wingDist = 23.0F + open * 11.5F + Mth.sin(bloomTime * 3.0F) * 1.1F + jitter;
			wingScale = 0.39F + open * 0.06F;
			wingFlap = Mth.sin(bloomTime * 3.2F) * 0.045F;
		} else {
			wingDist = Mth.lerp(ease, 42.0F, 23.0F) + jitter;
			wingScale = Mth.lerp(ease, 0.30F, 0.39F);
		}

		// 满蓄维持：持续向外优雅荡开双层清澈水波涟漪！
		if (wasFullCharge) {
			for (int wave = 0; wave < 2; wave++) {
				float wt = (bloomTime * 0.78F + wave * 0.5F) % 1.0F;
				float ripScale = Mth.lerp(easeOutCubic(wt), 0.26F, 0.92F);
				float ripAlpha = (1.0F - wt) * (1.0F - wt) * 0.62F * fadeAlpha;
				drawCenteredScaled(g, pose, BURST_RING_TEX, cx, cy, 128, 128, 0.0F, ripScale, withAlpha(glowRgb, ripAlpha));
			}
		}

		// 中央水平水镜校准标尺（上下彻底敞开，极具圣疗精准感）
		float rulerScale = Mth.lerp(ease, 0.38F, 0.48F) + (wasFullCharge ? 0.04F : 0.0F);
		int rulerCol = withAlpha(spriteRgb, Mth.lerp(ease, 0.35F, 0.92F) * fadeAlpha);
		drawCenteredScaled(g, pose, ORCHID_RULER_TEX, cx, cy, 192, 28, 0.0F, rulerScale, rulerCol);

		// 左右对称三层流线冰蓝兰花宽翼
		int wingCol = withAlpha(spriteRgb, Mth.lerp(ease, 0.50F, 0.98F) * fadeAlpha);
		pose.pushMatrix();
		pose.translate(cx - wingDist, cy);
		pose.rotate(-wingFlap);
		pose.scale(wingScale, wingScale);
		g.blit(RenderPipelines.GUI_TEXTURED, ORCHID_WING_TEX, -40, -72, 0, 0, 80, 144, 80, 144, wingCol);
		pose.popMatrix();

		pose.pushMatrix();
		pose.translate(cx + wingDist, cy);
		pose.rotate(wingFlap);
		pose.scale(-wingScale, wingScale);
		g.blit(RenderPipelines.GUI_TEXTURED, ORCHID_WING_TEX, -40, -72, 0, 0, 80, 144, 80, 144, wingCol);
		pose.popMatrix();

		// 底部 2 颗透亮冰蓝露珠：满蓄群奶就绪（2 份幽兰花尘）清晰指示！
		if (wasFullCharge) {
			float dewIn = easeOutBack(Mth.clamp(bloomTime / 0.25F, 0.0F, 1.0F));
			float bob = Mth.sin(bloomTime * 3.8F) * 1.3F;
			int dewCol = lastOrchidGroupReady
					? withAlpha(spriteRgb, 0.96F * fadeAlpha)
					: withAlpha(0x70828C, 0.36F * fadeAlpha);
			float ds = 0.34F * dewIn;
			drawCenteredScaled(g, pose, ORCHID_DEW_TEX, cx - 8.5F, cy + 25.0F + bob, 36, 44, 0.0F, ds, dewCol);
			drawCenteredScaled(g, pose, ORCHID_DEW_TEX, cx + 8.5F, cy + 25.0F - bob, 36, 44, 0.0F, ds, dewCol);
		}
	}

	// ==================== 4. 逐阳烬：【精密日晷狙击瞄具】4 角卡尺 + 光能弧槽 + 昼夜圣徽 ====================

	private static void renderSunEmberReticle(GuiGraphicsExtractor g, Matrix3x2fStack pose, float cx, float cy, float jitter) {
		boolean dayMode = lastSunInDaylight && !lastWithered;
		int spriteRgb = lastWithered ? WITHERED_TINT : (dayMode ? FULL_COLOR_TINT : 0xD2BC96);
		int hotRgb = dayMode ? 0xFFF7CE : 0xC99F52;
		float ease = easeOutCubic(lastChargeProgress);

		// 4 枚斜向光学卡尺沿 45° 对角线丝滑向中心校焦，满蓄刹那“咔嚓”精准锁焦！
		float boxHalf;
		float caliperScale;
		if (wasFullCharge) {
			float snap = easeOutBack(Mth.clamp(bloomTime / 0.18F, 0.0F, 1.0F));
			boxHalf = Mth.lerp(snap, 22.5F, 18.0F) + jitter;
			caliperScale = 0.34F + (dayMode ? 0.02F : 0.0F);
		} else {
			boxHalf = Mth.lerp(ease, 34.0F, 19.5F) + jitter;
			caliperScale = Mth.lerp(ease, 0.28F, 0.34F);
		}

		// 满蓄白金耀斑爆发扩散环
		if (wasFullCharge && bloomTime < 0.30F) {
			float pt = bloomTime / 0.30F;
			drawCenteredScaled(g, pose, BURST_RING_TEX, cx, cy, 128, 128, 0.0F,
					Mth.lerp(easeOutCubic(pt), 0.24F, 0.96F),
					withAlpha(hotRgb, (1.0F - pt) * 0.94F * fadeAlpha));
		}

		int mainCol = withAlpha(spriteRgb, Mth.lerp(ease, 0.50F, 0.98F) * fadeAlpha);

		// 4 枚精密光学直角卡尺（左上、右上、右下、左下）
		drawCenteredScaled(g, pose, SUN_CALIPER_TEX, cx - boxHalf, cy - boxHalf, 64, 64, 0.0F, caliperScale, mainCol);
		drawCenteredScaled(g, pose, SUN_CALIPER_TEX, cx + boxHalf, cy - boxHalf, 64, 64, (float) (Math.PI * 0.5), caliperScale, mainCol);
		drawCenteredScaled(g, pose, SUN_CALIPER_TEX, cx + boxHalf, cy + boxHalf, 64, 64, (float) Math.PI, caliperScale, mainCol);
		drawCenteredScaled(g, pose, SUN_CALIPER_TEX, cx - boxHalf, cy + boxHalf, 64, 64, (float) (Math.PI * 1.5), caliperScale, mainCol);

		// 左右弧形太阳光能刻度槽（蓄力逐渐逼近并点亮）
		float gaugeDist = wasFullCharge ? (31.5F + Mth.sin(bloomTime * 4.0F) * 0.5F) : Mth.lerp(ease, 42.0F, 33.0F);
		float gaugeScale = 0.38F;
		int gaugeCol = withAlpha(spriteRgb, Mth.lerp(ease, 0.32F, wasFullCharge ? 0.98F : 0.78F) * fadeAlpha);
		pose.pushMatrix();
		pose.translate(cx - gaugeDist, cy);
		pose.scale(gaugeScale, gaugeScale);
		g.blit(RenderPipelines.GUI_TEXTURED, SUN_GAUGE_TEX, -20, -72, 0, 0, 40, 144, 40, 144, gaugeCol);
		pose.popMatrix();

		pose.pushMatrix();
		pose.translate(cx + gaugeDist, cy);
		pose.scale(-gaugeScale, gaugeScale);
		g.blit(RenderPipelines.GUI_TEXTURED, SUN_GAUGE_TEX, -20, -72, 0, 0, 40, 144, 40, 144, gaugeCol);
		pose.popMatrix();

		// 顶部昼夜双态圣徽：白天露天加速 (+30%) 显示炽亮旋转太阳徽章；夜晚/阴暗 (-20%) 显示沉静古铜新月！
		float crestY = cy - boxHalf - 17.5F;
		float crestAlpha = Mth.lerp(ease, 0.45F, 0.98F) * fadeAlpha;
		if (dayMode) {
			float sunRot = wasFullCharge ? bloomTime * 0.95F : ease * 0.4F;
			float sunScale = wasFullCharge ? (0.37F + Mth.sin(bloomTime * 5.0F) * 0.025F) : 0.32F;
			drawCenteredScaled(g, pose, SUN_CREST_TEX, cx, crestY, 56, 56, sunRot, sunScale, withAlpha(FULL_COLOR_TINT, crestAlpha));
		} else {
			drawCenteredScaled(g, pose, SUN_MOON_CREST_TEX, cx, crestY, 56, 56, -0.15F, 0.34F, withAlpha(FULL_COLOR_TINT, crestAlpha * 0.88F));
		}
	}

	// ==================== 5. 枯荣咒：【45° 锐角破损菱形禁术牢笼 + 电光灵魂青符文石】 ====================

	private static void renderWitherCurseReticle(GuiGraphicsExtractor g, Matrix3x2fStack pose, float cx, float cy, float jitter) {
		int spriteRgb = lastWithered ? WITHERED_TINT : FULL_COLOR_TINT;
		int soulCyan = 0x56E0E8;
		float ease = easeOutCubic(lastChargeProgress);

		// 诡魅双拍心跳（扑通-扑通）
		float beatPhase = (drawElapsed * 1.55F) % 1.0F;
		float heartbeat = (beatPhase < 0.13F) ? Mth.sin(beatPhase / 0.13F * (float) Math.PI) * 2.4F
				: ((beatPhase > 0.21F && beatPhase < 0.33F) ? Mth.sin((beatPhase - 0.21F) / 0.12F * (float) Math.PI) * 1.4F : 0.0F);

		// 与其他核心彻底反其道：蓄力巨大压迫 → 满蓄瞬间向内猛然咬合锁死 + 0.14s 锐利震颤！
		float apexDist;
		float lockShake = 0.0F;
		float clawScale;
		if (wasFullCharge) {
			float lockT = easeOutCubic(Mth.clamp(bloomTime / 0.14F, 0.0F, 1.0F));
			apexDist = Mth.lerp(lockT, 34.0F, 24.5F) + heartbeat * 0.55F + jitter;
			if (bloomTime < 0.16F) {
				lockShake = Mth.sin(bloomTime * 95.0F) * (1.0F - bloomTime / 0.16F) * 1.8F;
			}
			clawScale = 0.42F;
		} else {
			apexDist = Mth.lerp(ease, 44.0F, 30.0F) + heartbeat + jitter;
			clawScale = Mth.lerp(ease, 0.34F, 0.41F);
		}

		// 满蓄瞬间向内疯狂塌缩的幽青灵魂吸能环
		if (wasFullCharge && bloomTime < 0.25F) {
			float ct = bloomTime / 0.25F;
			float collapseScale = Mth.lerp(easeOutCubic(ct), 1.05F, 0.26F);
			drawCenteredScaled(g, pose, BURST_RING_TEX, cx, cy, 128, 128, 0.0F, collapseScale,
					withAlpha(soulCyan, (1.0F - ct) * 0.92F * fadeAlpha));
		}

		// 4 枚炭黑暗紫倒刺菱形牢笼爪（正上、正右、正下、正左，构成 45° 锐角大菱形！）
		int clawCol = withAlpha(spriteRgb, Mth.lerp(ease, 0.55F, 0.98F) * fadeAlpha);
		float sCx = cx + lockShake;
		float sCy = cy - lockShake * 0.5F;
		drawCenteredScaled(g, pose, WITHER_CORNER_TEX, sCx, sCy - apexDist, 72, 72, 0.0F, clawScale, clawCol);
		drawCenteredScaled(g, pose, WITHER_CORNER_TEX, sCx + apexDist, sCy, 72, 72, (float) (Math.PI * 0.5), clawScale, clawCol);
		drawCenteredScaled(g, pose, WITHER_CORNER_TEX, sCx, sCy + apexDist, 72, 72, (float) Math.PI, clawScale, clawCol);
		drawCenteredScaled(g, pose, WITHER_CORNER_TEX, sCx - apexDist, sCy, 72, 72, (float) (Math.PI * 1.5), clawScale, clawCol);

		// 满蓄锁死瞬间：4 个菱形尖角轰然点亮刺眼电光灵魂青符文石！
		if (wasFullCharge) {
			float runePop = easeOutBack(Mth.clamp(bloomTime / 0.20F, 0.0F, 1.0F));
			float runeAlpha = Mth.clamp(bloomTime / 0.10F, 0.0F, 1.0F) * (0.85F + 0.15F * Mth.sin(bloomTime * 6.5F)) * fadeAlpha;
			int runeCol = withAlpha(FULL_COLOR_TINT, runeAlpha);
			float runeDist = apexDist + 11.5F;
			float runeScale = 0.34F * runePop;
			drawCenteredScaled(g, pose, WITHER_RUNE_TEX, sCx, sCy - runeDist, 40, 40, 0.0F, runeScale, runeCol);
			drawCenteredScaled(g, pose, WITHER_RUNE_TEX, sCx + runeDist, sCy, 40, 40, (float) (Math.PI * 0.5), runeScale, runeCol);
			drawCenteredScaled(g, pose, WITHER_RUNE_TEX, sCx, sCy + runeDist, 40, 40, (float) Math.PI, runeScale, runeCol);
			drawCenteredScaled(g, pose, WITHER_RUNE_TEX, sCx - runeDist, sCy, 40, 40, (float) (Math.PI * 1.5), runeScale, runeCol);
		}
	}

	// ==================== 通用绘制与数学缓动辅助 ====================

	private static void drawCenteredScaled(
			GuiGraphicsExtractor g,
			Matrix3x2fStack pose,
			Identifier tex,
			float x,
			float y,
			int w,
			int h,
			float rotRad,
			float scale,
			int color
	) {
		pose.pushMatrix();
		pose.translate(x, y);
		if (rotRad != 0.0F) {
			pose.rotate(rotRad);
		}
		pose.scale(scale, scale);
		g.blit(RenderPipelines.GUI_TEXTURED, tex, -w / 2, -h / 2, 0.0F, 0.0F, w, h, w, h, color);
		pose.popMatrix();
	}

	private static int withAlpha(int rgb, float alpha) {
		int a = Mth.clamp((int) (alpha * 255.0F), 0, 255);
		return (a << 24) | (rgb & 0x00FFFFFF);
	}

	private static float easeOutCubic(float t) {
		float inv = 1.0F - t;
		return 1.0F - inv * inv * inv;
	}

	private static float easeOutBack(float t) {
		float c1 = 1.70158F;
		float c3 = c1 + 1.0F;
		float x = t - 1.0F;
		return 1.0F + c3 * x * x * x + c1 * x * x;
	}
}

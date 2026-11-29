package com.floralshadow.client.gui;

import com.floralshadow.FloralShadowMod;
import com.floralshadow.core.FlowerCoreType;
import com.floralshadow.item.BlossomCoreItem;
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
 * 方案 B「花瓣光圈动态准星 HUD」（Blooming Floral Reticle）：
 * - 拉弓蓄力 0% → 100%：多片雕塑感半透明花瓣围绕准星旋转收束如相机光圈；
 * - 满蓄刹那：花冠向外弹性盛放 + 辉光脉冲环扩散，把准星正中央撑开成 100% 清澈视窗；
 * - 五大核心各有专属瓣数与色彩；红棘心满蓄额外浮现 3 个微光菱形落点标记，直观预告 3 连分裂箭弹道；
 * - 全部动画基于实帧时间平滑插值（60~144+ FPS 丝滑运行），松弦后柔和淡出不突兀。
 */
public final class FloralReticleHud {
	private static final Identifier PETAL_TEX = FloralShadowMod.id("textures/gui/hud/reticle_petal.png");
	private static final Identifier HALO_TEX = FloralShadowMod.id("textures/gui/hud/reticle_halo.png");
	private static final Identifier PIP_TEX = FloralShadowMod.id("textures/gui/hud/reticle_pip.png");

	private static final int EMPTY_LEAF_RGB = 0x9AD48E;

	// 客户端平滑动画状态
	private static float fadeAlpha = 0.0F;
	private static float bloomTime = 0.0F;
	private static boolean wasFullCharge = false;
	private static float lastChargeProgress = 0.0F;
	private static FlowerCoreType lastCoreType = null;
	private static boolean lastWithered = false;
	private static int lastRedthornCritPct = 0;
	private static long lastFrameNanos = 0L;

	private FloralReticleHud() {}

	public static void render(GuiGraphicsExtractor graphics, DeltaTracker deltaTracker) {
		Minecraft client = Minecraft.getInstance();
		Player player = client.player;
		if (player == null || client.gui.screen() != null) {
			fadeAlpha = 0.0F;
			wasFullCharge = false;
			return;
		}

		// 计算真实帧间隔 dt（秒），保证高刷屏动画同样细腻流畅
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
			if (lastCoreType == FlowerCoreType.REDTHORN) {
				ItemStack core = FallingBlossomBowItem.getCoreStack(bow);
				lastRedthornCritPct = BlossomCoreItem.getRedthornCritPercent(core);
			} else {
				lastRedthornCritPct = 0;
			}

			// 快速渐入
			fadeAlpha = Math.min(1.0F, fadeAlpha + dt * 7.5F);

			// 满蓄瞬间触发弹性盛放计时器
			if (charge >= 1.0F) {
				if (!wasFullCharge) {
					bloomTime = 0.0F;
					wasFullCharge = true;
				} else {
					bloomTime += dt;
				}
			} else {
				wasFullCharge = false;
				bloomTime = 0.0F;
			}
		} else {
			// 松弦后平滑淡出（0.22 秒）
			fadeAlpha = Math.max(0.0F, fadeAlpha - dt * 4.6F);
			if (fadeAlpha <= 0.005F) {
				wasFullCharge = false;
				bloomTime = 0.0F;
				return;
			}
			if (wasFullCharge) {
				bloomTime += dt;
			}
		}

		float cx = graphics.guiWidth() / 2.0F;
		float cy = graphics.guiHeight() / 2.0F;

		int petalCount = petalCountFor(lastCoreType);
		int baseRgb = colorFor(lastCoreType, lastWithered);
		int glowRgb = lastCoreType != null ? (lastWithered ? lastCoreType.witheredColor() : lastCoreType.glowColor()) : 0xCCF2C2;

		// ========== 1. 计算花瓣光圈半径、旋转与缩放 ==========
		float easeCharge = easeOutCubic(lastChargeProgress);
		float radius;
		float rotationRad;
		float petalScale;

		if (wasFullCharge) {
			// 满蓄瞬间：弹性向外盛放（15px -> 23px），并伴随疾风初速甩旋 + 轻快优雅的高速自转（约 150°/秒）
			float spring = easeOutBack(Mth.clamp(bloomTime / 0.26F, 0.0F, 1.0F));
			float breathe = Mth.sin(bloomTime * 4.5F) * 0.9F;
			radius = 15.0F + spring * 8.0F + breathe;
			float burstKick = easeOutCubic(Mth.clamp(bloomTime / 0.35F, 0.0F, 1.0F)) * 1.45F;
			rotationRad = 0.95F + burstKick + bloomTime * 2.65F;
			petalScale = 0.42F + spring * 0.10F;
		} else {
			// 蓄力过程：从外缘（36px）加速旋转收束至内环（15px），像相机光圈一样聚焦
			radius = Mth.lerp(easeCharge, 36.0F, 15.0F);
			rotationRad = easeCharge * 1.35F;
			petalScale = Mth.lerp(easeCharge, 0.28F, 0.42F);
		}

		// 枯萎预警时花瓣微微颤动
		if (lastWithered && drawingBlossomBow) {
			radius += Mth.sin((now / 1_000_000_000.0F) * 28.0F) * 0.6F;
		}

		Matrix3x2fStack pose = graphics.pose();

		// ========== 2. 满蓄刹那向外扩散的柔光脉冲环（0.0 ~ 0.38s） ==========
		if (wasFullCharge && bloomTime < 0.38F) {
			float pulseT = bloomTime / 0.38F;
			float pulseScale = Mth.lerp(easeOutCubic(pulseT), 0.45F, 1.45F);
			float pulseAlpha = (1.0F - pulseT) * (1.0F - pulseT) * 0.85F * fadeAlpha;
			int haloColor = withAlpha(glowRgb, pulseAlpha);

			pose.pushMatrix();
			pose.translate(cx, cy);
			pose.rotate(pulseT * 0.55F);
			pose.scale(pulseScale, pulseScale);
			graphics.blit(RenderPipelines.GUI_TEXTURED, HALO_TEX, -32, -32, 0.0F, 0.0F, 64, 64, 64, 64, haloColor);
			pose.popMatrix();
		}

		// ========== 3. 绘制环绕准星的雕塑感花瓣光圈 ==========
		float petalAlpha = Mth.lerp(easeCharge, 0.32F, 0.82F) * fadeAlpha;
		int petalColor = withAlpha(wasFullCharge ? blendRgb(baseRgb, glowRgb, 0.35F) : baseRgb, petalAlpha);

		for (int i = 0; i < petalCount; i++) {
			float angle = rotationRad + (float) (Math.PI * 2.0 * i / petalCount);
			// 花瓣默认朝上（-Y），旋转 angle 后沿径向向外盛放
			pose.pushMatrix();
			pose.translate(cx, cy);
			pose.rotate(angle);
			// 向上平移 radius，让花瓣根部紧贴光圈外缘、尖端向外绽放，中央永远净空！
			pose.translate(0.0F, -radius);
			pose.scale(petalScale, petalScale);
			graphics.blit(RenderPipelines.GUI_TEXTURED, PETAL_TEX, -16, -26, 0.0F, 0.0F, 32, 32, 32, 32, petalColor);
			pose.popMatrix();
		}

		// ========== 4. 满蓄专属战术指示器（红棘心：左右 3 连分裂箭散射落点提示） ==========
		if (wasFullCharge && lastCoreType == FlowerCoreType.REDTHORN) {
			float pipProgress = easeOutBack(Mth.clamp(bloomTime / 0.25F, 0.0F, 1.0F));
			float pipAlpha = Mth.clamp(bloomTime / 0.15F, 0.0F, 1.0F) * 0.90F * fadeAlpha;
			int pipColor = withAlpha(glowRgb, pipAlpha);
			float spreadX = 14.0F + pipProgress * 16.0F; // 左右两侧展开至 ±30px，与 3 支分裂箭落点呼应

			// 左翼分裂标记
			drawPip(graphics, pose, cx - spreadX, cy, (float) (-Math.PI / 2.0), 0.48F, pipColor);
			// 右翼分裂标记
			drawPip(graphics, pose, cx + spreadX, cy, (float) (Math.PI / 2.0), 0.48F, pipColor);
			// 正下方中箭微光标记
			drawPip(graphics, pose, cx, cy + 20.0F + pipProgress * 5.0F, (float) Math.PI, 0.38F, pipColor);

			// 若已积累红棘暴击率，在最下方轻盈显示极简暴击率微标（不干扰准星）
			if (lastRedthornCritPct > 0 && pipAlpha > 0.2F) {
				String critLabel = "✦ " + lastRedthornCritPct + "%";
				int tw = client.font.width(critLabel);
				int textColor = withAlpha(glowRgb, pipAlpha * 0.85F);
				graphics.text(client.font, critLabel, (int) (cx - tw / 2.0F), (int) (cy + 31.0F), textColor, true);
			}
		}
	}

	private static void drawPip(
			GuiGraphicsExtractor graphics,
			Matrix3x2fStack pose,
			float x,
			float y,
			float rotRad,
			float scale,
			int color
	) {
		pose.pushMatrix();
		pose.translate(x, y);
		pose.rotate(rotRad);
		pose.scale(scale, scale);
		graphics.blit(RenderPipelines.GUI_TEXTURED, PIP_TEX, -8, -8, 0.0F, 0.0F, 16, 16, 16, 16, color);
		pose.popMatrix();
	}

	private static int petalCountFor(FlowerCoreType type) {
		if (type == null) {
			return 4; // 空弓：4 片清雅落叶
		}
		return switch (type) {
			case REDTHORN -> 5;     // 玫瑰五瓣
			case SLUMBER -> 4;      // 迷幻四瓣
			case ORCHID -> 6;       // 兰花六瓣
			case SUN_EMBER -> 8;    // 阳葵八瓣日轮
			case WITHER_CURSE -> 5; // 枯玫五棘
		};
	}

	private static int colorFor(FlowerCoreType type, boolean withered) {
		if (type == null) {
			return EMPTY_LEAF_RGB;
		}
		return withered ? type.witheredColor() : type.primaryColor();
	}

	private static int withAlpha(int rgb, float alpha) {
		int a = Mth.clamp((int) (alpha * 255.0F), 0, 255);
		return (a << 24) | (rgb & 0x00FFFFFF);
	}

	private static int blendRgb(int c1, int c2, float t) {
		int r1 = (c1 >> 16) & 0xFF, g1 = (c1 >> 8) & 0xFF, b1 = c1 & 0xFF;
		int r2 = (c2 >> 16) & 0xFF, g2 = (c2 >> 8) & 0xFF, b2 = c2 & 0xFF;
		int r = (int) Mth.lerp(t, r1, r2);
		int g = (int) Mth.lerp(t, g1, g2);
		int b = (int) Mth.lerp(t, b1, b2);
		return (r << 16) | (g << 8) | b;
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

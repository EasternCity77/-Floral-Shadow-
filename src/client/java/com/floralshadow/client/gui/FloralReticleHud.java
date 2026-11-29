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
 * 「五核五派」专属动态准星 HUD：每颗花神核心拥有截然不同的几何构型、动效韵律与战术信息：
 * - 空弓：4 片清雅淡绿落叶光圈；
 * - 红棘心：5 瓣高速旋转玫瑰光圈 + 满蓄 3 枚血棘分裂落点标 + 暴击率微标；
 * - 眠花种：双层反向慢旋「捕梦网环」+ 满蓄底部浮现梦幻淡紫新月；
 * - 幽兰魄：双侧修长「兰叶翼弧」+ 持续向外荡开的同心水波涟漪 + 底部 2 颗冰蓝露珠（提示满蓄群奶就绪）；
 * - 逐阳烬：8 道长短交错「太阳日冕尖刺」+ 实时昼夜形态指示（白天炽亮双环 / 夜晚暗琥珀弯月）；
 * - 枯荣咒：5 枚向内倒扣的「暗紫枯棘咒印」，带诡魅心跳震颤，满蓄瞬间向内咔哒锁死！
 */
public final class FloralReticleHud {
	private static final Identifier PETAL_TEX = FloralShadowMod.id("textures/gui/hud/reticle_petal.png");
	private static final Identifier HALO_TEX = FloralShadowMod.id("textures/gui/hud/reticle_halo.png");
	private static final Identifier PIP_TEX = FloralShadowMod.id("textures/gui/hud/reticle_pip.png");
	private static final Identifier CRESCENT_TEX = FloralShadowMod.id("textures/gui/hud/reticle_crescent.png");
	private static final Identifier DREAM_RING_TEX = FloralShadowMod.id("textures/gui/hud/reticle_dream_ring.png");
	private static final Identifier ORCHID_WING_TEX = FloralShadowMod.id("textures/gui/hud/reticle_orchid_wing.png");
	private static final Identifier DEWDROP_TEX = FloralShadowMod.id("textures/gui/hud/reticle_dewdrop.png");
	private static final Identifier SUN_RAY_TEX = FloralShadowMod.id("textures/gui/hud/reticle_sun_ray.png");
	private static final Identifier THORN_SIGIL_TEX = FloralShadowMod.id("textures/gui/hud/reticle_thorn_sigil.png");
	private static final Identifier RIPPLE_TEX = FloralShadowMod.id("textures/gui/hud/reticle_ripple.png");

	private static final int EMPTY_LEAF_RGB = 0x9AD48E;

	private static float fadeAlpha = 0.0F;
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

			fadeAlpha = Math.min(1.0F, fadeAlpha + dt * 7.5F);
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
			fadeAlpha = Math.max(0.0F, fadeAlpha - dt * 4.8F);
			if (fadeAlpha <= 0.005F) {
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

		float cx = graphics.guiWidth() / 2.0F;
		float cy = graphics.guiHeight() / 2.0F;
		float jitter = (lastWithered && drawingBlossomBow) ? Mth.sin((now / 1_000_000_000.0F) * 28.0F) * 0.7F : 0.0F;
		Matrix3x2fStack pose = graphics.pose();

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

	// ==================== 0. 无核心：清雅四叶光圈 ====================
	private static void renderEmptyLeafReticle(GuiGraphicsExtractor g, Matrix3x2fStack pose, float cx, float cy, float jitter) {
		float ease = easeOutCubic(lastChargeProgress);
		float radius = (wasFullCharge ? 15.0F + easeOutBack(Mth.clamp(bloomTime / 0.25F, 0.0F, 1.0F)) * 6.0F : Mth.lerp(ease, 32.0F, 15.0F)) + jitter;
		float rot = wasFullCharge ? (0.8F + bloomTime * 1.1F) : ease * 0.8F;
		int col = withAlpha(EMPTY_LEAF_RGB, Mth.lerp(ease, 0.28F, 0.75F) * fadeAlpha);
		for (int i = 0; i < 4; i++) {
			float a = rot + (float) (Math.PI * 0.5 * i);
			pose.pushMatrix();
			pose.translate(cx, cy);
			pose.rotate(a);
			pose.translate(0.0F, -radius);
			pose.scale(0.35F, 0.35F);
			g.blit(RenderPipelines.GUI_TEXTURED, PETAL_TEX, -16, -26, 0, 0, 32, 32, 32, 32, col);
			pose.popMatrix();
		}
	}

	// ==================== 1. 红棘心：高速旋转五瓣玫瑰 + 3 棱分裂标 ====================
	private static void renderRedthornReticle(GuiGraphicsExtractor g, Matrix3x2fStack pose, Minecraft client, float cx, float cy, float jitter) {
		FlowerCoreType t = FlowerCoreType.REDTHORN;
		int baseRgb = lastWithered ? t.witheredColor() : t.primaryColor();
		int glowRgb = lastWithered ? t.witheredColor() : t.glowColor();
		float ease = easeOutCubic(lastChargeProgress);

		float radius;
		float rot;
		float scale;
		if (wasFullCharge) {
			float spring = easeOutBack(Mth.clamp(bloomTime / 0.25F, 0.0F, 1.0F));
			radius = 15.0F + spring * 8.0F + Mth.sin(bloomTime * 4.5F) * 0.9F + jitter;
			float burstKick = easeOutCubic(Mth.clamp(bloomTime / 0.35F, 0.0F, 1.0F)) * 1.55F;
			rot = 1.1F + burstKick + bloomTime * 2.75F;
			scale = 0.42F + spring * 0.10F;
		} else {
			radius = Mth.lerp(ease, 36.0F, 15.0F) + jitter;
			rot = ease * 1.1F;
			scale = Mth.lerp(ease, 0.28F, 0.42F);
		}

		// 满蓄爆发脉冲光环
		if (wasFullCharge && bloomTime < 0.36F) {
			float pt = bloomTime / 0.36F;
			drawCenteredScaled(g, pose, HALO_TEX, cx, cy, 64, 64, pt * 0.6F, Mth.lerp(easeOutCubic(pt), 0.45F, 1.48F),
					withAlpha(glowRgb, (1.0F - pt) * (1.0F - pt) * 0.85F * fadeAlpha));
		}

		int petalCol = withAlpha(wasFullCharge ? blendRgb(baseRgb, glowRgb, 0.35F) : baseRgb, Mth.lerp(ease, 0.35F, 0.85F) * fadeAlpha);
		for (int i = 0; i < 5; i++) {
			float a = rot + (float) (Math.PI * 2.0 * i / 5.0);
			pose.pushMatrix();
			pose.translate(cx, cy);
			pose.rotate(a);
			pose.translate(0.0F, -radius);
			pose.scale(scale, scale);
			g.blit(RenderPipelines.GUI_TEXTURED, PETAL_TEX, -16, -26, 0, 0, 32, 32, 32, 32, petalCol);
			pose.popMatrix();
		}

		// 红棘心满蓄：3 连分裂箭散射落点标记 + 暴击率微标
		if (wasFullCharge) {
			float pipP = easeOutBack(Mth.clamp(bloomTime / 0.25F, 0.0F, 1.0F));
			float pipA = Mth.clamp(bloomTime / 0.15F, 0.0F, 1.0F) * 0.92F * fadeAlpha;
			int pipCol = withAlpha(glowRgb, pipA);
			float spreadX = 14.0F + pipP * 17.0F;
			drawCenteredScaled(g, pose, PIP_TEX, cx - spreadX, cy, 16, 16, (float) (-Math.PI / 2.0), 0.50F, pipCol);
			drawCenteredScaled(g, pose, PIP_TEX, cx + spreadX, cy, 16, 16, (float) (Math.PI / 2.0), 0.50F, pipCol);
			drawCenteredScaled(g, pose, PIP_TEX, cx, cy + 21.0F + pipP * 5.0F, 16, 16, (float) Math.PI, 0.38F, pipCol);

			if (lastRedthornCritPct > 0 && pipA > 0.2F) {
				String critLabel = "✦ " + lastRedthornCritPct + "%";
				int tw = client.font.width(critLabel);
				g.text(client.font, critLabel, (int) (cx - tw / 2.0F), (int) (cy + 32.0F), withAlpha(glowRgb, pipA * 0.88F), true);
			}
		}
	}

	// ==================== 2. 眠花种：双层反向旋转捕梦网环 + 淡紫新月 ====================
	private static void renderSlumberReticle(GuiGraphicsExtractor g, Matrix3x2fStack pose, float cx, float cy, float jitter) {
		FlowerCoreType t = FlowerCoreType.SLUMBER;
		int baseRgb = lastWithered ? t.witheredColor() : t.primaryColor();
		int glowRgb = lastWithered ? t.witheredColor() : t.glowColor();
		float ease = easeOutCubic(lastChargeProgress);

		float outerScale = (wasFullCharge ? 0.92F + Mth.sin(bloomTime * 2.4F) * 0.04F : Mth.lerp(ease, 1.42F, 0.85F)) + jitter * 0.02F;
		float innerScale = (wasFullCharge ? 0.64F - Mth.sin(bloomTime * 2.4F) * 0.03F : Mth.lerp(ease, 0.42F, 0.62F));
		float cwRot = drawElapsed * 0.85F + (wasFullCharge ? bloomTime * 0.45F : 0.0F);
		float ccwRot = -drawElapsed * 1.15F - (wasFullCharge ? bloomTime * 0.70F : 0.0F);

		// 外环顺时针旋转捕梦环
		drawCenteredScaled(g, pose, DREAM_RING_TEX, cx, cy, 64, 64, cwRot, outerScale,
				withAlpha(baseRgb, Mth.lerp(ease, 0.30F, 0.82F) * fadeAlpha));
		// 内环逆时针交错催眠环
		drawCenteredScaled(g, pose, DREAM_RING_TEX, cx, cy, 64, 64, ccwRot, innerScale,
				withAlpha(glowRgb, Mth.lerp(ease, 0.25F, 0.78F) * fadeAlpha));

		// 满蓄瞬间：底部轻柔浮现一弯发光淡紫新月 + 两侧钟摆垂星
		if (wasFullCharge) {
			float moonT = easeOutBack(Mth.clamp(bloomTime / 0.32F, 0.0F, 1.0F));
			float moonA = Mth.clamp(bloomTime / 0.18F, 0.0F, 1.0F) * 0.92F * fadeAlpha;
			float bob = Mth.sin(bloomTime * 3.0F) * 1.5F;
			drawCenteredScaled(g, pose, CRESCENT_TEX, cx, cy + 20.0F + moonT * 8.0F + bob, 32, 32,
					-0.35F + Mth.sin(bloomTime * 1.8F) * 0.12F, 0.48F * moonT, withAlpha(glowRgb, moonA));
			// 两侧垂坠梦境星点
			float sideY = cy + 8.0F + Mth.cos(bloomTime * 2.6F) * 2.2F;
			drawCenteredScaled(g, pose, PIP_TEX, cx - 28.0F, sideY, 16, 16, 0.0F, 0.36F * moonT, withAlpha(glowRgb, moonA * 0.85F));
			drawCenteredScaled(g, pose, PIP_TEX, cx + 28.0F, sideY, 16, 16, 0.0F, 0.36F * moonT, withAlpha(glowRgb, moonA * 0.85F));
		}
	}

	// ==================== 3. 幽兰魄：双侧修长兰叶翼弧 + 水波涟漪 + 2 露珠群奶标 ====================
	private static void renderOrchidReticle(GuiGraphicsExtractor g, Matrix3x2fStack pose, float cx, float cy, float jitter) {
		FlowerCoreType t = FlowerCoreType.ORCHID;
		int baseRgb = lastWithered ? t.witheredColor() : t.primaryColor();
		int glowRgb = lastWithered ? t.witheredColor() : t.glowColor();
		float ease = easeOutCubic(lastChargeProgress);

		// 左右对称兰叶括号：蓄力时温柔合拢，满蓄时如花翼优雅微展
		float wingDist;
		float wingScale;
		if (wasFullCharge) {
			float open = easeOutBack(Mth.clamp(bloomTime / 0.28F, 0.0F, 1.0F));
			wingDist = 15.0F + open * 7.5F + Mth.sin(bloomTime * 3.2F) * 1.0F + jitter;
			wingScale = 0.72F + open * 0.08F;
		} else {
			wingDist = Mth.lerp(ease, 34.0F, 15.0F) + jitter;
			wingScale = Mth.lerp(ease, 0.52F, 0.72F);
		}

		int wingCol = withAlpha(wasFullCharge ? glowRgb : baseRgb, Mth.lerp(ease, 0.35F, 0.88F) * fadeAlpha);
		// 左翼
		pose.pushMatrix();
		pose.translate(cx - wingDist, cy);
		pose.scale(wingScale, wingScale);
		g.blit(RenderPipelines.GUI_TEXTURED, ORCHID_WING_TEX, -16, -32, 0, 0, 32, 64, 32, 64, wingCol);
		pose.popMatrix();

		// 右翼（水平镜像）
		pose.pushMatrix();
		pose.translate(cx + wingDist, cy);
		pose.scale(-wingScale, wingScale);
		g.blit(RenderPipelines.GUI_TEXTURED, ORCHID_WING_TEX, -16, -32, 0, 0, 32, 64, 32, 64, wingCol);
		pose.popMatrix();

		// 满蓄维持：持续向外缓缓荡开双层同心水波涟漪！
		if (wasFullCharge) {
			for (int wave = 0; wave < 2; wave++) {
				float wt = (bloomTime * 0.85F + wave * 0.5F) % 1.0F;
				float ripScale = Mth.lerp(easeOutCubic(wt), 0.42F, 1.38F);
				float ripAlpha = (1.0F - wt) * (1.0F - wt) * 0.65F * fadeAlpha;
				drawCenteredScaled(g, pose, RIPPLE_TEX, cx, cy, 64, 64, 0.0F, ripScale, withAlpha(glowRgb, ripAlpha));
			}

			// 底部 2 颗冰蓝露珠徽标：直观提示「满蓄群奶就绪（需 2 份幽兰花尘）」
			float dewAlpha = (lastOrchidGroupReady ? 0.95F : 0.28F) * fadeAlpha;
			int dewRgb = lastOrchidGroupReady ? glowRgb : 0x6A7E8A;
			float bob = Mth.sin(bloomTime * 4.0F) * 1.2F;
			drawCenteredScaled(g, pose, DEWDROP_TEX, cx - 7.0F, cy + 25.0F + bob, 16, 16, 0.0F, 0.62F, withAlpha(dewRgb, dewAlpha));
			drawCenteredScaled(g, pose, DEWDROP_TEX, cx + 7.0F, cy + 25.0F - bob, 16, 16, 0.0F, 0.62F, withAlpha(dewRgb, dewAlpha));
		}
	}

	// ==================== 4. 逐阳烬：8 尖刺太阳日轮 + 昼夜光合作用双态指示 ====================
	private static void renderSunEmberReticle(GuiGraphicsExtractor g, Matrix3x2fStack pose, float cx, float cy, float jitter) {
		FlowerCoreType t = FlowerCoreType.SUN_EMBER;
		boolean dayMode = lastSunInDaylight && !lastWithered;
		int primaryRgb = dayMode ? t.primaryColor() : t.witheredColor();
		int hotRgb = dayMode ? 0xFFF8D6 : 0xC99F52;
		float ease = easeOutCubic(lastChargeProgress);

		float radius;
		float rot;
		if (wasFullCharge) {
			float snap = easeOutBack(Mth.clamp(bloomTime / 0.22F, 0.0F, 1.0F));
			radius = 16.0F + snap * 7.5F + jitter;
			// 白天露天极速旋转，夜晚缓慢沉淀
			rot = bloomTime * (dayMode ? 1.85F : 0.45F);
		} else {
			radius = Mth.lerp(ease, 35.0F, 16.0F) + jitter;
			rot = ease * 0.785F; // 旋转 45° 锁入太阳方位
		}

		// 满蓄白金耀斑爆发环
		if (wasFullCharge && bloomTime < 0.30F) {
			float pt = bloomTime / 0.30F;
			drawCenteredScaled(g, pose, HALO_TEX, cx, cy, 64, 64, 0.0F, Mth.lerp(easeOutCubic(pt), 0.35F, 1.65F),
					withAlpha(hotRgb, (1.0F - pt) * 0.90F * fadeAlpha));
		}

		// 白天满蓄专属：内圈纤细炽白日冕环
		if (wasFullCharge && dayMode) {
			drawCenteredScaled(g, pose, RIPPLE_TEX, cx, cy, 64, 64, 0.0F, 0.64F, withAlpha(hotRgb, 0.72F * fadeAlpha));
		}

		// 8 道长短交错的太阳日冕尖刺！
		int rayCol = withAlpha(wasFullCharge ? blendRgb(primaryRgb, hotRgb, 0.45F) : primaryRgb, Mth.lerp(ease, 0.38F, 0.92F) * fadeAlpha);
		for (int i = 0; i < 8; i++) {
			boolean major = (i % 2 == 0);
			float a = rot + (float) (Math.PI * 2.0 * i / 8.0);
			float lenScale = major ? (wasFullCharge ? 0.58F : 0.44F) : (wasFullCharge ? 0.36F : 0.28F);
			pose.pushMatrix();
			pose.translate(cx, cy);
			pose.rotate(a);
			pose.translate(0.0F, -radius);
			pose.scale(0.42F, lenScale);
			g.blit(RenderPipelines.GUI_TEXTURED, SUN_RAY_TEX, -8, -28, 0, 0, 16, 32, 16, 32, rayCol);
			pose.popMatrix();
		}

		// 夜晚未触发光合作用时，底部轻显暗琥珀弯月提示（白天则不显弯月，一眼辨明加速态！）
		if (!dayMode) {
			drawCenteredScaled(g, pose, CRESCENT_TEX, cx, cy + 27.0F, 32, 32, -0.3F, 0.36F, withAlpha(0xC99F52, 0.72F * fadeAlpha));
		}
	}

	// ==================== 5. 枯荣咒：向内倒扣枯棘咒印 + 诡魅心跳 + 满蓄骤然锁死 ====================
	private static void renderWitherCurseReticle(GuiGraphicsExtractor g, Matrix3x2fStack pose, float cx, float cy, float jitter) {
		FlowerCoreType t = FlowerCoreType.WITHER_CURSE;
		int baseRgb = lastWithered ? t.witheredColor() : t.primaryColor();
		int glowRgb = lastWithered ? t.witheredColor() : t.glowColor();
		int soulCyan = 0x56E0E8;
		float ease = easeOutCubic(lastChargeProgress);

		// 诡魅双拍心跳脉冲
		float beatPhase = (drawElapsed * 1.6F) % 1.0F;
		float heartbeat = (beatPhase < 0.14F) ? Mth.sin(beatPhase / 0.14F * (float) Math.PI) * 2.2F
				: ((beatPhase > 0.22F && beatPhase < 0.34F) ? Mth.sin((beatPhase - 0.22F) / 0.12F * (float) Math.PI) * 1.3F : 0.0F);

		float radius;
		float rot;
		if (wasFullCharge) {
			// 与红棘向外盛放彻底相反：枯荣咒满蓄瞬间「向内收紧咔哒锁死」成紧致禁术印记！
			float lockT = easeOutCubic(Mth.clamp(bloomTime / 0.16F, 0.0F, 1.0F));
			radius = Mth.lerp(lockT, 28.0F, 19.5F) + heartbeat * 0.45F + jitter;
			rot = -0.55F - bloomTime * 1.45F; // 反向阴森旋转
		} else {
			radius = Mth.lerp(ease, 38.0F, 24.0F) + heartbeat + jitter;
			rot = -ease * 0.55F;
		}

		// 满蓄瞬间向内塌缩的幽青灵魂环
		if (wasFullCharge && bloomTime < 0.24F) {
			float ct = bloomTime / 0.24F;
			float collapseScale = Mth.lerp(easeOutCubic(ct), 1.45F, 0.42F);
			drawCenteredScaled(g, pose, RIPPLE_TEX, cx, cy, 64, 64, 0.0F, collapseScale,
					withAlpha(soulCyan, (1.0F - ct) * 0.85F * fadeAlpha));
		}

		// 5 枚向内倒扣的暗紫带刺枯棘（尖端直指准星外缘，如深渊獠牙锁定猎物！）
		int thornCol = withAlpha(wasFullCharge ? glowRgb : baseRgb, Mth.lerp(ease, 0.42F, 0.92F) * fadeAlpha);
		for (int i = 0; i < 5; i++) {
			float a = rot + (float) (Math.PI * 2.0 * i / 5.0);
			pose.pushMatrix();
			pose.translate(cx, cy);
			pose.rotate(a);
			pose.translate(0.0F, -radius);
			// 旋转 180° 让尖刺朝内锁定中心，同时中心永远保留 19.5px 清澈半径！
			pose.rotate((float) Math.PI);
			pose.scale(0.46F, 0.46F);
			g.blit(RenderPipelines.GUI_TEXTURED, THORN_SIGIL_TEX, -16, -24, 0, 0, 32, 32, 32, 32, thornCol);
			pose.popMatrix();
		}

		// 满蓄时外缘闪现幽青灵魂微环
		if (wasFullCharge) {
			drawCenteredScaled(g, pose, DREAM_RING_TEX, cx, cy, 64, 64, bloomTime * 0.9F, 0.72F,
					withAlpha(soulCyan, (0.35F + heartbeat * 0.12F) * fadeAlpha));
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

	private static int blendRgb(int c1, int c2, float t) {
		int r1 = (c1 >> 16) & 0xFF, g1 = (c1 >> 8) & 0xFF, b1 = c1 & 0xFF;
		int r2 = (c2 >> 16) & 0xFF, g2 = (c2 >> 8) & 0xFF, b2 = c2 & 0xFF;
		return ((int) Mth.lerp(t, r1, r2) << 16) | ((int) Mth.lerp(t, g1, g2) << 8) | (int) Mth.lerp(t, b1, b2);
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

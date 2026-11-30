package com.floralshadow.client.gui;

import com.floralshadow.FloralShadowMod;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import org.joml.Matrix3x2fStack;

/**
 * 繁花树叶主题 GUI 共用动效与高精图集绘制工具：
 * 映射 256×256 的 floral_gui_widgets.png（花瓣、嫩叶、八瓣圣阵、叶环、星芒、花苞、书签与空槽水印）。
 */
public final class FloralGuiArt {
	public static final Identifier WIDGETS_TEX = FloralShadowMod.id("textures/gui/container/floral_gui_widgets.png");
	public static final Identifier BOW_MOTIFS_TEX = FloralShadowMod.id("textures/gui/container/bow_core_motifs.png");

	private FloralGuiArt() {}

	public static int argb(float alpha, int rgb) {
		int a = Mth.clamp((int) (alpha * 255.0F), 0, 255);
		return (a << 24) | (rgb & 0x00FFFFFF);
	}

	public static int lerpRgb(int c1, int c2, float t) {
		float tc = Mth.clamp(t, 0.0F, 1.0F);
		int r1 = (c1 >> 16) & 0xFF, g1 = (c1 >> 8) & 0xFF, b1 = c1 & 0xFF;
		int r2 = (c2 >> 16) & 0xFF, g2 = (c2 >> 8) & 0xFF, b2 = c2 & 0xFF;
		int r = Math.round(Mth.lerp(tc, r1, r2));
		int g = Math.round(Mth.lerp(tc, g1, g2));
		int b = Math.round(Mth.lerp(tc, b1, b2));
		return (r << 16) | (g << 8) | b;
	}

	public static float cubicBezier(float t, float p0, float p1, float p2, float p3) {
		float u = 1.0F - t;
		return u * u * u * p0 + 3.0F * u * u * t * p1 + 3.0F * u * t * t * p2 + t * t * t * p3;
	}

	/**
	 * 以中心点 (cx, cy) 为锚点，按指定角度与逻辑宽高绘制任意 256×256 图集中的高清元件。
	 */
	public static void drawCenteredAtlas(
			GuiGraphicsExtractor graphics,
			Identifier atlas,
			float cx, float cy,
			float rotRad,
			float drawW, float drawH,
			int u, int v, int uW, int vH,
			int color
	) {
		Matrix3x2fStack pose = graphics.pose();
		pose.pushMatrix();
		pose.translate(cx, cy);
		if (rotRad != 0.0F) {
			pose.rotate(rotRad);
		}
		float sx = drawW / (float) uW;
		float sy = drawH / (float) vH;
		pose.scale(sx, sy);
		graphics.blit(
				RenderPipelines.GUI_TEXTURED, atlas,
				-uW / 2, -vH / 2,
				(float) u, (float) v,
				uW, vH,
				uW, vH,
				256, 256,
				color
		);
		pose.popMatrix();
	}

	public static void drawCenteredWidget(
			GuiGraphicsExtractor graphics,
			float cx, float cy,
			float rotRad,
			float drawW, float drawH,
			int u, int v, int uW, int vH,
			int color
	) {
		drawCenteredAtlas(graphics, WIDGETS_TEX, cx, cy, rotRad, drawW, drawH, u, v, uW, vH, color);
	}

	/**
	 * 在受保护锁定槽位（主手落芳弓 / 当前打开的缀花囊）右下角绘制精致的小巧金藤锁徽。
	 */
	static void drawLockedSlotBadge(GuiGraphicsExtractor graphics, int slotLocalX, int slotLocalY) {
		drawCenteredAtlas(
				graphics, BOW_MOTIFS_TEX,
				slotLocalX + 13.0F, slotLocalY + 13.0F,
				0.0F, 9.0F, 9.0F,
				128, 128, 32, 32,
				0xF0FFFFFF
		);
	}

	/**
	 * 在面板上方花房/圣庭区域内（已通过 enableScissor 精准裁剪）渲染常驻轻盈飘落的树叶、花瓣与微尘光点。
	 */
	static void drawAmbientFoliage(
			GuiGraphicsExtractor graphics,
			int x, int y,
			float timeSec,
			int accentRgb,
			boolean risingSpores
	) {
		graphics.enableScissor(x + 9, y + 22, x + 167, y + 96);

		// 1. 飘零的半透明嫩叶与花瓣（共 8 片，错开周期平滑淡入淡出）
		for (int i = 0; i < 8; i++) {
			float period = 7.2F + (i % 4) * 1.65F;
			float phase = ((timeSec + i * 1.93F) % period) / period; // 0..1
			float fade = Mth.sin(phase * (float) Math.PI);
			if (fade <= 0.03F) continue;

			float baseX = 16.0F + ((i * 23) % 144);
			float driftX = Mth.sin(timeSec * (0.9F + (i % 3) * 0.25F) + i * 1.7F) * 9.5F + phase * (i % 2 == 0 ? 11.0F : -9.0F);
			float px = x + baseX + driftX;
			float py = y + 20.0F + phase * 76.0F;
			float rot = timeSec * (i % 2 == 0 ? 0.65F : -0.58F) + i * 0.9F;

			boolean isLeaf = (i % 2 == 0);
			float size = isLeaf ? (6.8F + (i % 3) * 1.2F) : (5.8F + (i % 3) * 1.1F);
			int rgb = isLeaf ? (risingSpores ? 0x7CE0A0 : 0x7CC46E) : accentRgb;
			float alpha = fade * (isLeaf ? 0.30F : 0.34F);

			if (isLeaf) {
				drawCenteredWidget(graphics, px, py, rot, size, size, 64, 0, 64, 64, argb(alpha, rgb));
			} else {
				drawCenteredWidget(graphics, px, py, rot, size, size, 0, 0, 64, 64, argb(alpha, rgb));
			}
		}

		// 2. 圣庭/花房升腾的微光孢子光点（共 6 颗）
		if (risingSpores) {
			for (int i = 0; i < 6; i++) {
				float period = 4.6F + (i % 3) * 1.3F;
				float phase = ((timeSec + i * 1.47F) % period) / period;
				float fade = Mth.sin(phase * (float) Math.PI);
				if (fade <= 0.04F) continue;
				float px = x + 22.0F + ((i * 29) % 132) + Mth.sin(timeSec * 1.4F + i * 2.1F) * 5.0F;
				float py = y + 92.0F - phase * 68.0F;
				float size = 4.8F + 2.2F * Mth.sin(timeSec * 3.2F + i);
				drawCenteredWidget(graphics, px, py, timeSec * 0.5F, size, size, 64, 64, 64, 64, argb(fade * 0.42F, accentRgb));
			}
		}

		graphics.disableScissor();
	}

	/**
	 * 沿三次贝塞尔藤蔓曲线渲染流动的发光花露 / 灵能光珠。
	 */
	public static void drawConduitFlow(
			GuiGraphicsExtractor graphics,
			float x0, float y0, float x1, float y1, float x2, float y2, float x3, float y3,
			float timeSec, float speed, int count, int rgb, float intensity
	) {
		for (int i = 0; i < count; i++) {
			float t = (timeSec * speed + i / (float) count) % 1.0F;
			float fade = Mth.sin(t * (float) Math.PI);
			float bx = cubicBezier(t, x0, x1, x2, x3);
			float by = cubicBezier(t, y0, y1, y2, y3);
			float sz = 6.2F + fade * 3.8F;
			drawCenteredWidget(graphics, bx, by, t * 4.0F, sz, sz, 64, 64, 64, 64, argb(fade * 0.88F * intensity, rgb));
			drawCenteredWidget(graphics, bx, by, -t * 3.0F, sz * 0.55F, sz * 0.55F, 64, 64, 64, 64, argb(fade * 0.95F * intensity, 0xFFFFFF));
		}
	}

	/**
	 * 在右上角绘制悬停响应的「花艺/祭典小图鉴」嫩叶书签。
	 */
	static void drawGuideBookmark(GuiGraphicsExtractor graphics, int bx, int by, boolean hovered, float timeSec) {
		float bob = hovered ? Mth.sin(timeSec * 5.0F) * 0.7F : Mth.sin(timeSec * 1.8F) * 0.35F;
		float scale = hovered ? 1.08F : 1.0F;
		int u = hovered ? 64 : 32;
		drawCenteredWidget(
				graphics,
				bx + 8.0F, by + 8.0F + bob,
				hovered ? Mth.sin(timeSec * 4.0F) * 0.08F : 0.0F,
				16.0F * scale, 16.0F * scale,
				u, 128, 32, 32,
				0xFFFFFFFF
		);
	}
}

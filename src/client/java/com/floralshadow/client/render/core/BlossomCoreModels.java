package com.floralshadow.client.render.core;

import net.minecraft.client.model.Model;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;

import java.util.Set;

/**
 * M3-B 重构版五大花神核心「镂空神圣花冠圣匣 × 完整高面数 3D 灵花」全套模型库（4× 精密坐标系 · 256×256 UV）：
 * - 彻底抛弃浑浊交叉的厚重方块外壳！
 * - 每颗核心由两部分协同构成：
 *   1. BloomModel（直接复用已验收的 256×256 专属灵花图集）：完整 18~38 瓣高面数立体灵花花冠，正面微倾迎向观者，100% 清晰无遮挡！
 *   2. ReliquaryModel（专属 256×256 精雕镂空圣匣图集）：纤细鎏金/银月/珍珠水滴/八芒日轮/黑曜菱框 + 动态环绕星轨/单层脉络轻纱蝶翼/心跳碎晶！
 * - 全五核支持「充盈 / 枯萎(<20%) / 耗尽(0)」三态实时几何收瓣与光效联动！
 */
public final class BlossomCoreModels {
	private static final Set<Direction> QUAD_FACE = Set.of(Direction.NORTH);

	private BlossomCoreModels() {}

	// ==================== 通用高面数花瓣 & 精密参数化镂空金属丝框工具 ====================

	private static void addCurvedPetal3Seg(
			PartDefinition parent, String name, int texU, int texV,
			int w, int h1, int h2, int h3,
			float scaleX, float scaleY,
			float offX, float offY, float offZ,
			float baseRotX, float midBendX, float tipBendX, float twistZ
	) {
		PartDefinition s1 = parent.addOrReplaceChild(
				name,
				CubeListBuilder.create().texOffs(texU, texV)
						.addBox(-w * 0.5F, 0.0F, 0.0F, w, h1, 0.0F, QUAD_FACE),
				PartPose.offsetAndRotation(offX, offY, offZ, baseRotX, 0.0F, twistZ).scaled(scaleX, scaleY, 1.0F)
		);
		PartDefinition s2 = s1.addOrReplaceChild(
				"mid",
				CubeListBuilder.create().texOffs(texU, texV + h1)
						.addBox(-w * 0.5F, 0.0F, 0.0F, w, h2, 0.0F, QUAD_FACE),
				PartPose.offsetAndRotation(0.0F, h1 - 0.6F, 0.0F, midBendX, 0.0F, 0.0F)
		);
		s2.addOrReplaceChild(
				"tip",
				CubeListBuilder.create().texOffs(texU, texV + h1 + h2)
						.addBox(-w * 0.5F, 0.0F, 0.0F, w, h3, 0.0F, QUAD_FACE),
				PartPose.offsetAndRotation(0.0F, h2 - 0.6F, 0.0F, tipBendX, 0.0F, 0.0F)
		);
	}

	private static void addCurvedSheet2Seg(
			PartDefinition parent, String name, int texU, int texV,
			int w, int h1, int h2,
			float scaleX, float scaleY,
			float offX, float offY, float offZ,
			float rotX, float rotY, float rotZ, float bendX
	) {
		PartDefinition s1 = parent.addOrReplaceChild(
				name,
				CubeListBuilder.create().texOffs(texU, texV)
						.addBox(-w * 0.5F, 0.0F, 0.0F, w, h1, 0.0F, QUAD_FACE),
				PartPose.offsetAndRotation(offX, offY, offZ, rotX, rotY, rotZ).scaled(scaleX, scaleY, 1.0F)
		);
		s1.addOrReplaceChild(
				"tip",
				CubeListBuilder.create().texOffs(texU, texV + h1)
						.addBox(-w * 0.5F, 0.0F, 0.0F, w, h2, 0.0F, QUAD_FACE),
				PartPose.offsetAndRotation(0.0F, h1 - 0.5F, 0.0F, bendX, 0.0F, 0.0F)
		);
	}

	private static void addFiligreeBar(
			PartDefinition parent, String name, int texU, int texV,
			float x0, float y0, float x1, float y1, float z, float thick, float depth
	) {
		float dx = x1 - x0;
		float dy = y1 - y0;
		float len = Mth.sqrt(dx * dx + dy * dy) + thick * 0.52F;
		float ang = (float) Math.atan2(dy, dx);
		parent.addOrReplaceChild(
				name,
				CubeListBuilder.create().texOffs(texU, texV)
						.addBox(-len * 0.5F, -thick * 0.5F, -depth * 0.5F, len, thick, depth),
				PartPose.offsetAndRotation((x0 + x1) * 0.5F, (y0 + y1) * 0.5F, z, 0.0F, 0.0F, ang)
		);
	}

	// ==========================================================================
	// 1A. 🌹 红棘心 · 花冠本体：完整 22 瓣赤棘玫瑰花冠（迎面微倾）
	// ==========================================================================
	public static final class RedthornCoreBloomModel extends Model<CoreRenderState> {
		private final ModelPart root;
		private final ModelPart bloomHead;
		private final ModelPart[] outerPetals = new ModelPart[10];
		private final ModelPart[] midPetals = new ModelPart[7];

		public RedthornCoreBloomModel(ModelPart root) {
			super(root, RenderTypes::entityCutout);
			this.root = root;
			this.bloomHead = root.getChild("bloom_head");
			for (int i = 0; i < 10; i++) this.outerPetals[i] = this.bloomHead.getChild("out_r_" + i).getChild("petal");
			for (int i = 0; i < 7; i++) this.midPetals[i] = this.bloomHead.getChild("mid_r_" + i).getChild("petal");
		}

		public static LayerDefinition createLayerDefinition() {
			MeshDefinition mesh = new MeshDefinition();
			PartDefinition root = mesh.getRoot();

			PartDefinition head = root.addOrReplaceChild("bloom_head",
					CubeListBuilder.create()
							.texOffs(0, 72).addBox(-2.6F, -2.0F, -2.6F, 5.2F, 3.2F, 5.2F)
							.texOffs(56, 72).addBox(-2.1F, 0.5F, -2.1F, 4.2F, 4.2F, 4.2F)
							.texOffs(128, 72).addBox(-1.15F, 3.8F, -1.15F, 2.3F, 2.1F, 2.3F),
					PartPose.offsetAndRotation(0.0F, 1.5F, -1.5F, 1.18F, 0.0F, 0.0F).withScale(0.84F)
			);
			for (int i = 0; i < 5; i++) {
				float ang = (float) (Math.PI * 2.0 * i / 5.0 + 0.314);
				PartDefinition cr = head.addOrReplaceChild("calyx_" + i, CubeListBuilder.create(), PartPose.rotation(0.0F, ang, 0.0F));
				addCurvedSheet2Seg(cr, "sep", 172, 0, 14, 16, 16, 0.42F, 0.44F, 0.0F, -0.6F, 2.4F, 1.52F, 0.0F, 0.0F, 0.44F);
			}
			for (int i = 0; i < 5; i++) {
				float ang = (float) (Math.PI * 2.0 * i / 5.0);
				PartDefinition r = head.addOrReplaceChild("in_r_" + i, CubeListBuilder.create(), PartPose.rotation(0.0F, ang, 0.0F));
				addCurvedPetal3Seg(r, "petal", 40, 0, 28, 18, 18, 18, 0.28F, 0.25F, 0.0F, 0.6F, 2.05F, 0.14F, 0.20F, 0.30F, 0.22F);
			}
			for (int i = 0; i < 7; i++) {
				float ang = (float) (Math.PI * 2.0 * i / 7.0 + 0.45);
				PartDefinition r = head.addOrReplaceChild("mid_r_" + i, CubeListBuilder.create(), PartPose.rotation(0.0F, ang, 0.0F));
				addCurvedPetal3Seg(r, "petal", 40, 0, 28, 18, 18, 18, 0.39F, 0.32F, 0.0F, 0.2F, 3.65F, 0.38F, 0.30F, 0.44F, 0.14F);
			}
			for (int i = 0; i < 10; i++) {
				float ang = (float) (Math.PI * 2.0 * i / 10.0 + 0.16);
				PartDefinition r = head.addOrReplaceChild("out_r_" + i, CubeListBuilder.create(), PartPose.rotation(0.0F, ang, 0.0F));
				addCurvedPetal3Seg(r, "petal", 0, 0, 32, 20, 20, 20, 0.47F, 0.36F, 0.0F, -0.3F, 5.15F, 0.68F, 0.38F, 0.56F, 0.08F);
			}
			return LayerDefinition.create(mesh, 256, 256);
		}

		@Override
		public void setupAnim(CoreRenderState state) {
			this.resetPose();
			float t = state.animTimeSec();
			if (state.depleted()) {
				for (int i = 0; i < 10; i++) this.outerPetals[i].xRot = 0.24F;
				for (int i = 0; i < 7; i++) this.midPetals[i].xRot = 0.14F;
				return;
			}
			float breath = Mth.sin(t * 2.3F) * (state.withered() ? 0.025F : 0.065F);
			float outA = state.withered() ? 0.44F : (0.68F + breath);
			float midA = state.withered() ? 0.24F : (0.38F + breath * 0.75F);
			for (int i = 0; i < 10; i++) this.outerPetals[i].xRot = outA;
			for (int i = 0; i < 7; i++) this.midPetals[i].xRot = midA;
			this.bloomHead.yRot = Mth.sin(t * 1.3F) * 0.10F;
			this.bloomHead.zRot = Mth.cos(t * 1.1F) * 0.07F;
			this.root.y = Mth.sin(t * 1.9F) * 0.85F;
		}
	}

	// ==========================================================================
	// 1B. 🌹 红棘心 · 圣匣外框：16 段精雕鎏金镂空心形丝框 + 红宝石垂坠 + 4 悬浮绯红菱晶
	// ==========================================================================
	public static final class RedthornReliquaryModel extends Model<CoreRenderState> {
		private final ModelPart root;
		private final ModelPart rubyPendant;
		private final ModelPart gemOrbit;

		public RedthornReliquaryModel(ModelPart root) {
			super(root, RenderTypes::entityCutout);
			this.root = root;
			this.rubyPendant = root.getChild("ruby_pendant");
			this.gemOrbit = root.getChild("gem_orbit");
		}

		public static LayerDefinition createLayerDefinition() {
			MeshDefinition mesh = new MeshDefinition();
			PartDefinition root = mesh.getRoot();

			// 数学参数心形曲线（16 段精致鎏金镂空丝框，100% 开放无遮挡！）
			PartDefinition frame = root.addOrReplaceChild("heart_frame", CubeListBuilder.create(), PartPose.ZERO);
			int segs = 16;
			float[] hx = new float[segs];
			float[] hy = new float[segs];
			for (int i = 0; i < segs; i++) {
				double a = Math.PI * 2.0 * i / segs;
				hx[i] = (float) (22.5 * Math.pow(Math.sin(a), 3.0));
				hy[i] = (float) (18.2 * Math.cos(a) - 6.8 * Math.cos(2.0 * a) - 3.0 * Math.cos(3.0 * a) - 1.2 * Math.cos(4.0 * a) + 3.6);
			}
			for (int i = 0; i < segs; i++) {
				int nxt = (i + 1) % segs;
				addFiligreeBar(frame, "hf_" + i, 0, 0, hx[i], hy[i], hx[nxt], hy[nxt], 0.0F, 1.85F, 2.20F);
				// 细红金内嵌装饰丝
				if (i % 2 == 0) {
					frame.addOrReplaceChild("rivet_" + i,
							CubeListBuilder.create().texOffs(64, 0).addBox(-0.85F, -0.85F, -1.35F, 1.70F, 1.70F, 2.70F),
							PartPose.offsetAndRotation(hx[i], hy[i], 0.0F, 0.0F, 0.0F, 0.785F)
					);
				}
			}
			// 心尖底部鎏金花萼卡托
			frame.addOrReplaceChild("bottom_cusp",
					CubeListBuilder.create()
							.texOffs(0, 0).addBox(-2.8F, -22.2F, -1.5F, 5.6F, 3.0F, 3.0F)
							.texOffs(192, 0).addBox(-4.2F, -20.2F, -1.2F, 8.4F, 1.8F, 2.4F),
					PartPose.ZERO
			);

			// 底部微摆发光红宝石泪滴吊坠
			root.addOrReplaceChild("ruby_pendant",
					CubeListBuilder.create()
							.texOffs(0, 0).addBox(-0.45F, -3.2F, -0.45F, 0.90F, 3.2F, 0.90F)
							.texOffs(128, 0).addBox(-2.0F, -6.8F, -2.0F, 4.0F, 4.0F, 4.0F),
					PartPose.offset(0.0F, -21.8F, 0.0F)
			);

			// 4 枚沿心框外围悠然悬浮公转的发光绯红小菱晶
			PartDefinition orbit = root.addOrReplaceChild("gem_orbit", CubeListBuilder.create(), PartPose.ZERO);
			for (int i = 0; i < 4; i++) {
				float ang = (float) (Math.PI * 0.5 * i + Math.PI * 0.25);
				orbit.addOrReplaceChild("gem_" + i,
						CubeListBuilder.create().texOffs(128, 0).addBox(-1.45F, -1.45F, -1.45F, 2.90F, 2.90F, 2.90F),
						PartPose.offsetAndRotation(Mth.cos(ang) * 26.5F, Mth.sin(ang) * 24.5F, 0.0F, 0.785F, 0.785F, 0.0F)
				);
			}

			return LayerDefinition.create(mesh, 256, 256);
		}

		@Override
		public void setupAnim(CoreRenderState state) {
			this.resetPose();
			float t = state.animTimeSec();
			this.gemOrbit.visible = !state.depleted();
			if (state.depleted()) return;
			this.root.y = Mth.sin(t * 1.9F) * 0.85F;
			this.rubyPendant.zRot = Mth.sin(t * 2.2F) * (state.withered() ? 0.05F : 0.16F);
			this.gemOrbit.zRot = t * (state.withered() ? 0.28F : 0.72F);
		}
	}

	// ==========================================================================
	// 2A. 🥀 眠花种 · 花冠本体：12 瓣波浪丝绸梦铃花冠 + 12 根十字星芒垂丝花蕊
	// ==========================================================================
	public static final class SlumberCoreBloomModel extends Model<CoreRenderState> {
		private final ModelPart root;
		private final ModelPart bellHead;
		private final ModelPart filaments;

		public SlumberCoreBloomModel(ModelPart root) {
			super(root, RenderTypes::entityCutout);
			this.root = root;
			this.bellHead = root.getChild("bell_head");
			this.filaments = this.bellHead.getChild("filaments");
		}

		public static LayerDefinition createLayerDefinition() {
			MeshDefinition mesh = new MeshDefinition();
			PartDefinition root = mesh.getRoot();

			// 柔和前倾 96° 迎向观者，璀璨 12 根星芒花丝一览无余！
			PartDefinition bell = root.addOrReplaceChild("bell_head",
					CubeListBuilder.create()
							.texOffs(0, 72).addBox(-2.8F, -1.6F, -2.8F, 5.6F, 3.0F, 5.6F)
							.texOffs(56, 72).addBox(-2.3F, 0.8F, -2.3F, 4.6F, 3.8F, 4.6F),
					PartPose.offsetAndRotation(0.0F, 4.5F, -5.5F, 1.66F, 0.0F, 0.0F).withScale(0.76F)
			);
			for (int i = 0; i < 4; i++) {
				float ang = (float) (Math.PI * 0.5 * i + Math.PI * 0.25);
				PartDefinition cr = bell.addOrReplaceChild("calyx_" + i, CubeListBuilder.create(), PartPose.rotation(0.0F, ang, 0.0F));
				addCurvedSheet2Seg(cr, "sep", 172, 0, 14, 16, 16, 0.42F, 0.36F, 0.0F, -0.4F, 2.4F, 1.05F, 0.0F, 0.0F, 0.32F);
			}
			for (int i = 0; i < 6; i++) {
				float ang = (float) (Math.PI * 2.0 * i / 6.0);
				float wave = (i % 2 == 0) ? 0.07F : -0.07F;
				PartDefinition r = bell.addOrReplaceChild("in_b_" + i, CubeListBuilder.create(), PartPose.rotation(0.0F, ang, 0.0F));
				addCurvedPetal3Seg(r, "petal", 40, 0, 28, 18, 18, 18, 0.48F, 0.37F, 0.0F, 0.4F, 2.45F, 0.48F + wave, 0.26F, 0.36F, wave);
			}
			for (int i = 0; i < 6; i++) {
				float ang = (float) (Math.PI * 2.0 * i / 6.0 + Math.PI / 6.0);
				float wave = (i % 2 == 0) ? -0.09F : 0.09F;
				PartDefinition r = bell.addOrReplaceChild("out_b_" + i, CubeListBuilder.create(), PartPose.rotation(0.0F, ang, 0.0F));
				addCurvedPetal3Seg(r, "petal", 0, 0, 32, 20, 20, 20, 0.56F, 0.42F, 0.0F, -0.2F, 3.55F, 0.72F + wave, 0.30F, 0.45F, -wave);
			}
			PartDefinition fils = bell.addOrReplaceChild("filaments", CubeListBuilder.create(), PartPose.offset(0.0F, 2.8F, 0.0F));
			for (int i = 0; i < 12; i++) {
				float ang = (float) (Math.PI * 2.0 * i / 12.0);
				float rad = (i % 2 == 0) ? 1.75F : 3.20F;
				float len = (i % 2 == 0) ? 17.8F : 14.0F;
				PartDefinition f = fils.addOrReplaceChild("fil_" + i, CubeListBuilder.create(), PartPose.rotation(0.0F, ang, 0.0F));
				f.addOrReplaceChild("stalk",
						CubeListBuilder.create()
								.texOffs(56, 72).addBox(-0.30F, 0.0F, rad - 0.30F, 0.60F, len, 0.60F)
								.texOffs(128, 72).addBox(-1.15F, len - 0.45F, rad - 0.42F, 2.30F, 0.90F, 0.84F)
								.texOffs(128, 72).addBox(-0.42F, len - 1.15F, rad - 0.42F, 0.84F, 2.30F, 0.84F)
								.texOffs(128, 72).addBox(-0.42F, len - 0.45F, rad - 1.15F, 0.84F, 0.90F, 2.30F),
						PartPose.rotation(0.20F + (i % 3) * 0.06F, 0.0F, 0.0F)
				);
			}
			return LayerDefinition.create(mesh, 256, 256);
		}

		@Override
		public void setupAnim(CoreRenderState state) {
			this.resetPose();
			float t = state.animTimeSec();
			if (state.depleted()) return;
			this.root.y = Mth.sin(t * 1.7F) * 0.90F;
			this.bellHead.zRot = Mth.sin(t * 1.9F) * (state.withered() ? 0.04F : 0.11F);
			this.bellHead.xRot = 1.66F + Mth.cos(t * 1.5F) * 0.06F;
			this.filaments.zRot = Mth.sin(t * 1.9F - 0.45F) * 0.08F;
		}
	}

	// ==========================================================================
	// 2B. 🥀 眠花种 · 圣匣外框：渐变新月银金弯弧 + 摇摆星坠 + 双 ±26° 纤细星轨环（零糊块！）
	// ==========================================================================
	public static final class SlumberReliquaryModel extends Model<CoreRenderState> {
		private final ModelPart root;
		private final ModelPart starCharm;
		private final ModelPart ringA;
		private final ModelPart ringB;

		public SlumberReliquaryModel(ModelPart root) {
			super(root, RenderTypes::entityCutout);
			this.root = root;
			this.starCharm = root.getChild("star_charm");
			this.ringA = root.getChild("tilt_a").getChild("ring_a");
			this.ringB = root.getChild("tilt_b").getChild("ring_b");
		}

		public static LayerDefinition createLayerDefinition() {
			MeshDefinition mesh = new MeshDefinition();
			PartDefinition root = mesh.getRoot();

			// 14 段平滑渐尖的银金镂空新月弯弧（月腹厚实、月角纤细优雅！）
			PartDefinition moon = root.addOrReplaceChild("crescent_arch", CubeListBuilder.create(), PartPose.ZERO);
			int segs = 14;
			double startA = Math.toRadians(112.0);
			double endA = Math.toRadians(378.0);
			for (int i = 0; i < segs; i++) {
				double f0 = i / (double) segs;
				double f1 = (i + 1) / (double) segs;
				double a0 = startA + (endA - startA) * f0;
				double a1 = startA + (endA - startA) * f1;
				float x0 = (float) (Math.cos(a0) * 21.8);
				float y0 = (float) (Math.sin(a0) * 21.8);
				float x1 = (float) (Math.cos(a1) * 21.8);
				float y1 = (float) (Math.sin(a1) * 21.8);
				float midF = (float) ((f0 + f1) * 0.5);
				float thick = 1.05F + 1.85F * Mth.sin((float) (Math.PI * midF));
				addFiligreeBar(moon, "m_" + i, (i % 3 == 0) ? 64 : 0, 0, x0, y0, x1, y1, 0.0F, thick, 2.0F);
			}

			// 月底摇摆四角星坠饰
			root.addOrReplaceChild("star_charm",
					CubeListBuilder.create()
							.texOffs(64, 0).addBox(-0.45F, -4.2F, -0.45F, 0.90F, 4.2F, 0.90F)
							.texOffs(128, 0).addBox(-0.65F, -8.8F, -0.65F, 1.30F, 5.20F, 1.30F)
							.texOffs(128, 0).addBox(-2.60F, -6.85F, -0.65F, 5.20F, 1.30F, 1.30F)
							.texOffs(128, 0).addBox(-0.65F, -6.85F, -2.60F, 1.30F, 1.30F, 5.20F),
					PartPose.offset(0.0F, -21.8F, 0.0F)
			);

			// 双 ±26° 极纤细 16 段星轨光环（0.95 单位极细线，零浑浊雾感，纯璀璨星辉！）
			PartDefinition ta = root.addOrReplaceChild("tilt_a", CubeListBuilder.create(), PartPose.rotation(0.45F, 0.0F, 0.34F));
			buildSlenderStarOrbit(ta.addOrReplaceChild("ring_a", CubeListBuilder.create(), PartPose.ZERO), 24.8F);

			PartDefinition tb = root.addOrReplaceChild("tilt_b", CubeListBuilder.create(), PartPose.rotation(-0.45F, 0.38F, -0.34F));
			buildSlenderStarOrbit(tb.addOrReplaceChild("ring_b", CubeListBuilder.create(), PartPose.ZERO), 27.6F);

			return LayerDefinition.create(mesh, 256, 256);
		}

		private static void buildSlenderStarOrbit(PartDefinition ring, float radius) {
			int segs = 16;
			float segLen = (float) (2.0 * Math.PI * radius / segs) + 0.45F;
			for (int i = 0; i < segs; i++) {
				float ang = (float) (Math.PI * 2.0 * i / segs);
				PartDefinition s = ring.addOrReplaceChild("s_" + i, CubeListBuilder.create(), PartPose.rotation(0.0F, ang, 0.0F));
				s.addOrReplaceChild("wire",
						CubeListBuilder.create().texOffs(64, 0).addBox(-segLen * 0.5F, -0.45F, radius - 0.45F, segLen, 0.90F, 0.90F),
						PartPose.ZERO
				);
				if (i % 4 == 0) {
					s.addOrReplaceChild("star",
							CubeListBuilder.create().texOffs(128, 0).addBox(-1.25F, -1.25F, radius - 1.25F, 2.50F, 2.50F, 2.50F),
							PartPose.rotation(0.0F, 0.0F, 0.785F)
					);
				}
			}
		}

		@Override
		public void setupAnim(CoreRenderState state) {
			this.resetPose();
			float t = state.animTimeSec();
			this.ringA.visible = !state.depleted();
			this.ringB.visible = !state.depleted();
			if (state.depleted()) return;
			float sp = state.withered() ? 0.32F : 0.92F;
			this.root.y = Mth.sin(t * 1.7F) * 0.90F;
			this.starCharm.zRot = Mth.sin(t * 2.0F) * (state.withered() ? 0.05F : 0.17F);
			this.ringA.yRot = t * sp;
			this.ringB.yRot = -t * sp * 0.78F;
		}
	}

	// ==========================================================================
	// 3A. 🪷 幽兰魄 · 花冠本体：华丽复瓣 3D 蝴蝶兰主花（双层蝶翼 + 3 片立体卷唇 + 双纤细兰须！）
	// ==========================================================================
	public static final class OrchidCoreBloomModel extends Model<CoreRenderState> {
		private final ModelPart root;
		private final ModelPart wingL;
		private final ModelPart wingR;

		public OrchidCoreBloomModel(ModelPart root) {
			super(root, RenderTypes::entityCutout);
			this.root = root;
			ModelPart fl = root.getChild("orchid_hero");
			this.wingL = fl.getChild("wing_l");
			this.wingR = fl.getChild("wing_r");
		}

		public static LayerDefinition createLayerDefinition() {
			MeshDefinition mesh = new MeshDefinition();
			PartDefinition root = mesh.getRoot();

			PartDefinition fl = root.addOrReplaceChild("orchid_hero",
					CubeListBuilder.create()
							.texOffs(56, 72).addBox(-1.75F, -1.75F, -0.5F, 3.50F, 3.50F, 2.40F)
							.texOffs(128, 72).addBox(-1.05F, -1.05F, 1.6F, 2.10F, 2.10F, 1.65F),
					PartPose.offset(0.0F, -1.5F, 0.5F).withScale(1.18F)
			);
			fl.addOrReplaceChild("whisker_l",
					CubeListBuilder.create().texOffs(128, 72).addBox(-0.22F, -5.2F, -0.22F, 0.44F, 5.20F, 0.44F),
					PartPose.offsetAndRotation(-0.9F, -0.6F, 2.0F, -0.62F, 0.28F, 0.56F)
			);
			fl.addOrReplaceChild("whisker_r",
					CubeListBuilder.create().texOffs(128, 72).addBox(-0.22F, -5.2F, -0.22F, 0.44F, 5.20F, 0.44F),
					PartPose.offsetAndRotation(0.9F, -0.6F, 2.0F, -0.62F, -0.28F, -0.56F)
			);
			addCurvedPetal3Seg(fl, "dorsal_sepal", 0, 0, 32, 20, 20, 20, 0.36F, 0.24F, 0.0F, 0.8F, -0.1F, -0.18F, -0.18F, -0.24F, 0.0F);

			PartDefinition wl = fl.addOrReplaceChild("wing_l", CubeListBuilder.create(), PartPose.offsetAndRotation(-0.9F, 0.5F, 0.35F, 0.0F, 0.26F, 1.26F));
			addCurvedSheet2Seg(wl, "outer_wing", 80, 0, 24, 22, 22, 0.72F, 0.48F, 0.0F, 0.0F, 0.0F, 0.14F, 0.0F, 0.0F, -0.34F);
			addCurvedSheet2Seg(wl, "inner_veil", 40, 0, 28, 27, 27, 0.44F, 0.29F, 0.6F, 0.4F, 0.75F, 0.30F, 0.12F, -0.14F, -0.24F);

			PartDefinition wr = fl.addOrReplaceChild("wing_r", CubeListBuilder.create(), PartPose.offsetAndRotation(0.9F, 0.5F, 0.35F, 0.0F, -0.26F, -1.26F));
			addCurvedSheet2Seg(wr, "outer_wing", 80, 0, 24, 22, 22, 0.72F, 0.48F, 0.0F, 0.0F, 0.0F, 0.14F, 0.0F, 0.0F, -0.34F);
			addCurvedSheet2Seg(wr, "inner_veil", 40, 0, 28, 27, 27, 0.44F, 0.29F, -0.6F, 0.4F, 0.75F, 0.30F, -0.12F, 0.14F, -0.24F);

			addCurvedSheet2Seg(fl, "lower_sepal_l", 40, 0, 28, 27, 27, 0.34F, 0.25F, -0.8F, -0.8F, -0.35F, -0.20F, 0.14F, 2.44F, -0.26F);
			addCurvedSheet2Seg(fl, "lower_sepal_r", 40, 0, 28, 27, 27, 0.34F, 0.25F, 0.8F, -0.8F, -0.35F, -0.20F, -0.14F, -2.44F, -0.26F);

			addCurvedSheet2Seg(fl, "lip_tongue", 112, 0, 20, 18, 18, 0.50F, 0.38F, 0.0F, -0.8F, 1.1F, -0.78F, 0.0F, 3.14159F, -0.48F);
			addCurvedSheet2Seg(fl, "lip_cheek_l", 112, 0, 20, 18, 18, 0.32F, 0.28F, -1.2F, -0.4F, 1.3F, -0.42F, 0.78F, 2.55F, -0.32F);
			addCurvedSheet2Seg(fl, "lip_cheek_r", 112, 0, 20, 18, 18, 0.32F, 0.28F, 1.2F, -0.4F, 1.3F, -0.42F, -0.78F, -2.55F, -0.32F);

			return LayerDefinition.create(mesh, 256, 256);
		}

		@Override
		public void setupAnim(CoreRenderState state) {
			this.resetPose();
			float t = state.animTimeSec();
			if (state.depleted()) return;
			this.root.y = Mth.sin(t * 2.0F) * 0.90F;
			float flap = Mth.sin(t * (state.withered() ? 1.6F : 3.4F)) * (state.withered() ? 0.06F : 0.18F);
			this.wingL.yRot = 0.26F + flap;
			this.wingR.yRot = -0.26F - flap;
		}
	}

	// ==========================================================================
	// 3B. 🪷 幽兰魄 · 圣匣外框：16 段珍珠银镂空水滴挂框 + 底部自转冰蓝露珠晶
	// ==========================================================================
	public static final class OrchidReliquaryModel extends Model<CoreRenderState> {
		private final ModelPart root;
		private final ModelPart dewDrop;

		public OrchidReliquaryModel(ModelPart root) {
			super(root, RenderTypes::entityCutout);
			this.root = root;
			this.dewDrop = root.getChild("dew_drop");
		}

		public static LayerDefinition createLayerDefinition() {
			MeshDefinition mesh = new MeshDefinition();
			PartDefinition root = mesh.getRoot();

			// 16 段柔美水滴形珍珠银镂空丝框（顶端收尖、底部圆润承托蝴蝶兰）
			PartDefinition frame = root.addOrReplaceChild("teardrop_frame", CubeListBuilder.create(), PartPose.ZERO);
			int segs = 16;
			float[] tx = new float[segs];
			float[] ty = new float[segs];
			for (int i = 0; i < segs; i++) {
				double a = Math.PI * 2.0 * i / segs;
				// a = 0 顶端尖点 (0, +24), a = PI 底部圆腹 (0, -23)
				double pinch = 0.20 + 0.80 * Math.pow(Math.sin(a * 0.5), 0.85);
				tx[i] = (float) (20.5 * Math.sin(a) * pinch);
				ty[i] = (float) (24.0 * Math.cos(a));
			}
			for (int i = 0; i < segs; i++) {
				int nxt = (i + 1) % segs;
				addFiligreeBar(frame, "td_" + i, (i % 4 == 0) ? 64 : 0, 0, tx[i], ty[i], tx[nxt], ty[nxt], 0.0F, 1.75F, 2.0F);
			}
			// 顶部珍珠冠尖饰
			frame.addOrReplaceChild("pearl_finial",
					CubeListBuilder.create()
							.texOffs(0, 0).addBox(-1.6F, 23.2F, -1.6F, 3.2F, 3.2F, 3.2F)
							.texOffs(128, 0).addBox(-1.1F, 26.2F, -1.1F, 2.2F, 2.6F, 2.2F),
					PartPose.ZERO
			);
			// 底部自转悬浮冰蓝露珠晶
			root.addOrReplaceChild("dew_drop",
					CubeListBuilder.create()
							.texOffs(128, 0).addBox(-2.0F, -2.0F, -2.0F, 4.0F, 4.0F, 4.0F)
							.texOffs(64, 0).addBox(-1.1F, 1.6F, -1.1F, 2.2F, 2.2F, 2.2F),
					PartPose.offsetAndRotation(0.0F, -27.5F, 0.0F, 0.0F, 0.785F, 0.0F)
			);

			return LayerDefinition.create(mesh, 256, 256);
		}

		@Override
		public void setupAnim(CoreRenderState state) {
			this.resetPose();
			float t = state.animTimeSec();
			if (state.depleted()) return;
			this.root.y = Mth.sin(t * 2.0F) * 0.90F;
			this.dewDrop.y = -27.5F + Mth.sin(t * 2.8F + 1.0F) * 1.1F;
			this.dewDrop.yRot = t * 1.3F;
		}
	}

	// ==========================================================================
	// 3C. 🪷 幽兰魄 · 单层极薄脉络轻纱蝶翼层（零穿插半透明！纯粹仙气蝴蝶兰羽翼！）
	// ==========================================================================
	public static final class OrchidGossamerWingsModel extends Model<CoreRenderState> {
		private final ModelPart root;
		private final ModelPart wingL;
		private final ModelPart wingR;

		public OrchidGossamerWingsModel(ModelPart root) {
			super(root, RenderTypes::entityTranslucent);
			this.root = root;
			this.wingL = root.getChild("gossamer_l");
			this.wingR = root.getChild("gossamer_r");
		}

		public static LayerDefinition createLayerDefinition() {
			MeshDefinition mesh = new MeshDefinition();
			PartDefinition root = mesh.getRoot();

			// 右侧双层脉络轻纱羽翼（映射 256×256 中 (0, 64) 64×48 羽翼精灵，优雅微后掠！）
			PartDefinition wr = root.addOrReplaceChild("gossamer_r", CubeListBuilder.create(), PartPose.offset(17.5F, -2.0F, -1.5F));
			wr.addOrReplaceChild("upper",
					CubeListBuilder.create().texOffs(0, 64).addBox(0.0F, -24.0F, 0.0F, 64.0F, 48.0F, 0.0F, QUAD_FACE),
					PartPose.offsetAndRotation(0.0F, 5.5F, 0.0F, 0.0F, 0.22F, 0.34F).scaled(0.32F, 0.32F, 1.0F)
			);
			wr.addOrReplaceChild("lower",
					CubeListBuilder.create().texOffs(0, 64).addBox(0.0F, -24.0F, 0.0F, 64.0F, 48.0F, 0.0F, QUAD_FACE),
					PartPose.offsetAndRotation(-1.5F, -5.5F, 0.0F, 0.0F, 0.18F, -0.36F).scaled(0.24F, 0.24F, 1.0F)
			);

			// 左侧镜像脉络轻纱羽翼（绕 Y 转 180° 并对称微后掠！）
			PartDefinition wl = root.addOrReplaceChild("gossamer_l", CubeListBuilder.create(), PartPose.offset(-17.5F, -2.0F, -1.5F));
			wl.addOrReplaceChild("upper",
					CubeListBuilder.create().texOffs(0, 64).addBox(0.0F, -24.0F, 0.0F, 64.0F, 48.0F, 0.0F, QUAD_FACE),
					PartPose.offsetAndRotation(0.0F, 5.5F, 0.0F, 0.0F, 3.14159F - 0.22F, -0.34F).scaled(0.32F, 0.32F, 1.0F)
			);
			wl.addOrReplaceChild("lower",
					CubeListBuilder.create().texOffs(0, 64).addBox(0.0F, -24.0F, 0.0F, 64.0F, 48.0F, 0.0F, QUAD_FACE),
					PartPose.offsetAndRotation(1.5F, -5.5F, 0.0F, 0.0F, 3.14159F - 0.18F, 0.36F).scaled(0.24F, 0.24F, 1.0F)
			);

			return LayerDefinition.create(mesh, 256, 256);
		}

		@Override
		public void setupAnim(CoreRenderState state) {
			this.resetPose();
			float t = state.animTimeSec();
			this.root.visible = !state.depleted();
			if (state.depleted()) return;
			this.root.y = Mth.sin(t * 2.0F) * 0.90F;
			float flap = Mth.sin(t * (state.withered() ? 1.6F : 3.4F)) * (state.withered() ? 0.07F : 0.22F);
			this.wingR.yRot = -flap;
			this.wingL.yRot = flap;
		}
	}

	// ==========================================================================
	// 4A. 🌻 逐阳烬 · 花冠本体：完整 3 层 38 瓣炽阳圣莲葵 + 16 发光日冕花丝冠
	// ==========================================================================
	public static final class SunEmberCoreBloomModel extends Model<CoreRenderState> {
		private final ModelPart root;
		private final ModelPart[] outerFlames = new ModelPart[14];
		private final ModelPart[] midFlames = new ModelPart[14];
		private final ModelPart[] innerLotus = new ModelPart[10];
		private final ModelPart stamenCrown;

		public SunEmberCoreBloomModel(ModelPart root) {
			super(root, RenderTypes::entityCutout);
			this.root = root;
			ModelPart head = root.getChild("sun_head");
			for (int i = 0; i < 14; i++) {
				this.outerFlames[i] = head.getChild("fl_out_" + i).getChild("petal");
				this.midFlames[i] = head.getChild("fl_mid_" + i).getChild("petal");
			}
			for (int i = 0; i < 10; i++) {
				this.innerLotus[i] = head.getChild("lot_in_" + i).getChild("petal");
			}
			this.stamenCrown = head.getChild("stamen_crown");
		}

		public static LayerDefinition createLayerDefinition() {
			MeshDefinition mesh = new MeshDefinition();
			PartDefinition root = mesh.getRoot();

			PartDefinition head = root.addOrReplaceChild("sun_head",
					CubeListBuilder.create()
							.texOffs(0, 72).addBox(-4.6F, -3.2F, -4.6F, 9.2F, 3.6F, 9.2F)
							.texOffs(56, 72).addBox(-4.2F, 0.0F, -4.2F, 8.4F, 3.2F, 8.4F)
							.texOffs(56, 72).addBox(-2.8F, 2.6F, -2.8F, 5.6F, 2.2F, 5.6F)
							.texOffs(128, 72).addBox(-1.9F, 4.2F, -1.9F, 3.8F, 3.2F, 3.8F),
					PartPose.offsetAndRotation(0.0F, 0.0F, -2.5F, 1.38F, 0.0F, 0.0F).withScale(0.70F)
			);
			PartDefinition crown = head.addOrReplaceChild("stamen_crown", CubeListBuilder.create(), PartPose.offset(0.0F, 2.8F, 0.0F));
			for (int i = 0; i < 16; i++) {
				float ang = (float) (Math.PI * 2.0 * i / 16.0);
				boolean inner = (i % 2 == 0);
				float rad = inner ? 2.4F : 4.2F;
				float len = inner ? 12.2F : 9.4F;
				float tilt = inner ? 0.24F : 0.50F;
				PartDefinition st = crown.addOrReplaceChild("st_" + i, CubeListBuilder.create(), PartPose.rotation(0.0F, ang, 0.0F));
				st.addOrReplaceChild("fil",
						CubeListBuilder.create()
								.texOffs(56, 72).addBox(-0.34F, 0.0F, rad - 0.34F, 0.68F, len, 0.68F)
								.texOffs(128, 72).addBox(-0.88F, len - 0.5F, rad - 0.88F, 1.76F, 1.76F, 1.76F),
						PartPose.rotation(tilt, 0.0F, 0.0F)
				);
			}
			for (int i = 0; i < 10; i++) {
				float ang = (float) (Math.PI * 2.0 * i / 10.0);
				PartDefinition r = head.addOrReplaceChild("lot_in_" + i, CubeListBuilder.create(), PartPose.rotation(0.0F, ang, 0.0F));
				addCurvedSheet2Seg(r, "petal", 80, 0, 24, 22, 22, 0.44F, 0.40F, 0.0F, 0.8F, 4.5F, 0.34F, 0.0F, 0.0F, -0.22F);
			}
			for (int i = 0; i < 14; i++) {
				float ang = (float) (Math.PI * 2.0 * i / 14.0 + 0.22);
				PartDefinition r = head.addOrReplaceChild("fl_mid_" + i, CubeListBuilder.create(), PartPose.rotation(0.0F, ang, 0.0F));
				addCurvedPetal3Seg(r, "petal", 40, 0, 28, 18, 18, 18, 0.44F, 0.44F, 0.0F, 0.2F, 6.2F, 0.68F, 0.28F, 0.34F, 0.04F);
			}
			for (int i = 0; i < 14; i++) {
				float ang = (float) (Math.PI * 2.0 * i / 14.0);
				PartDefinition r = head.addOrReplaceChild("fl_out_" + i, CubeListBuilder.create(), PartPose.rotation(0.0F, ang, 0.0F));
				addCurvedPetal3Seg(r, "petal", 0, 0, 32, 20, 20, 20, 0.48F, 0.52F, 0.0F, -0.4F, 7.6F, 1.06F, 0.26F, 0.32F, -0.04F);
			}
			return LayerDefinition.create(mesh, 256, 256);
		}

		@Override
		public void setupAnim(CoreRenderState state) {
			this.resetPose();
			float t = state.animTimeSec();
			if (state.depleted()) {
				for (int i = 0; i < 14; i++) {
					this.outerFlames[i].xRot = 0.48F;
					this.midFlames[i].xRot = 0.28F;
				}
				for (int i = 0; i < 10; i++) this.innerLotus[i].xRot = 0.12F;
				return;
			}
			boolean day = state.sunInDaylight() && !state.withered();
			float breath = Mth.sin(t * 2.4F) * 0.05F;
			float outA = day ? (1.06F + breath) : 0.74F;
			float midA = day ? (0.68F + breath * 0.8F) : 0.46F;
			float inA = day ? (0.34F + breath * 0.5F) : 0.16F;
			for (int i = 0; i < 14; i++) {
				this.outerFlames[i].xRot = outA;
				this.midFlames[i].xRot = midA;
			}
			for (int i = 0; i < 10; i++) this.innerLotus[i].xRot = inA;
			this.stamenCrown.yRot = t * (day ? 0.65F : 0.22F);
			this.root.y = Mth.sin(t * 2.0F) * 0.85F;
		}
	}

	// ==========================================================================
	// 4B. 🌻 逐阳烬 · 圣匣外框：16 段象牙鎏金镂空八芒日轮星仪环（昼夜变速！）
	// ==========================================================================
	public static final class SunEmberReliquaryModel extends Model<CoreRenderState> {
		private final ModelPart root;
		private final ModelPart astrolabe;
		private final ModelPart innerHalo;

		public SunEmberReliquaryModel(ModelPart root) {
			super(root, RenderTypes::entityCutout);
			this.root = root;
			this.astrolabe = root.getChild("astrolabe");
			this.innerHalo = root.getChild("inner_halo");
		}

		public static LayerDefinition createLayerDefinition() {
			MeshDefinition mesh = new MeshDefinition();
			PartDefinition root = mesh.getRoot();

			// 外层镂空 16 段象牙鎏金日轮圆环 + 8 芒交替长短金光针
			PartDefinition astro = root.addOrReplaceChild("astrolabe", CubeListBuilder.create(), PartPose.ZERO);
			int segs = 16;
			float r = 24.4F;
			for (int i = 0; i < segs; i++) {
				double a0 = Math.PI * 2.0 * i / segs;
				double a1 = Math.PI * 2.0 * (i + 1) / segs;
				addFiligreeBar(astro, "ar_" + i, 0, 0,
						(float) (Math.cos(a0) * r), (float) (Math.sin(a0) * r),
						(float) (Math.cos(a1) * r), (float) (Math.sin(a1) * r),
						0.0F, 1.75F, 2.0F);
				if (i % 2 == 0) {
					boolean major = (i % 4 == 0);
					float rayLen = major ? 7.6F : 4.4F;
					PartDefinition ray = astro.addOrReplaceChild("ray_" + i, CubeListBuilder.create(), PartPose.rotation(0.0F, 0.0F, (float) a0));
					ray.addOrReplaceChild("spike",
							CubeListBuilder.create()
									.texOffs(64, 0).addBox(r + 0.4F, -0.85F, -0.85F, rayLen, 1.70F, 1.70F)
									.texOffs(128, 0).addBox(r + rayLen - 0.6F, -1.15F, -1.15F, 2.30F, 2.30F, 2.30F),
							PartPose.ZERO
					);
				}
			}

			// 内层逆旋超细白金四芒定位星环
			PartDefinition inner = root.addOrReplaceChild("inner_halo", CubeListBuilder.create(), PartPose.offset(0.0F, 0.0F, -3.5F));
			for (int i = 0; i < 8; i++) {
				double a0 = Math.PI * 2.0 * i / 8.0;
				double a1 = Math.PI * 2.0 * (i + 1) / 8.0;
				addFiligreeBar(inner, "ih_" + i, 64, 0,
						(float) (Math.cos(a0) * 19.6), (float) (Math.sin(a0) * 19.6),
						(float) (Math.cos(a1) * 19.6), (float) (Math.sin(a1) * 19.6),
						0.0F, 0.95F, 1.10F);
			}

			return LayerDefinition.create(mesh, 256, 256);
		}

		@Override
		public void setupAnim(CoreRenderState state) {
			this.resetPose();
			float t = state.animTimeSec();
			this.innerHalo.visible = !state.depleted();
			if (state.depleted()) return;
			boolean day = state.sunInDaylight() && !state.withered();
			this.root.y = Mth.sin(t * 2.0F) * 0.85F;
			this.astrolabe.zRot = t * (day ? 1.15F : 0.34F);
			this.innerHalo.zRot = -t * (day ? 0.85F : 0.25F);
		}
	}

	// ==========================================================================
	// 5A. 🥀 枯荣咒 · 花冠本体：18 瓣残缺焦边暗紫枯玫 + 跃动魂青火心 + 3 片飘散残瓣
	// ==========================================================================
	public static final class WitherCurseCoreBloomModel extends Model<CoreRenderState> {
		private final ModelPart root;
		private final ModelPart soulCore;
		private final ModelPart detachedOrbit;

		public WitherCurseCoreBloomModel(ModelPart root) {
			super(root, RenderTypes::entityCutout);
			this.root = root;
			ModelPart head = root.getChild("wither_head");
			this.soulCore = head.getChild("soul_core");
			this.detachedOrbit = head.getChild("detached_orbit");
		}

		public static LayerDefinition createLayerDefinition() {
			MeshDefinition mesh = new MeshDefinition();
			PartDefinition root = mesh.getRoot();

			PartDefinition head = root.addOrReplaceChild("wither_head",
					CubeListBuilder.create().texOffs(0, 72).addBox(-2.5F, -2.0F, -2.5F, 5.0F, 3.0F, 5.0F),
					PartPose.offsetAndRotation(0.0F, 0.8F, -1.5F, 1.24F, 0.0F, 0.0F).withScale(0.84F)
			);
			head.addOrReplaceChild("soul_core",
					CubeListBuilder.create()
							.texOffs(56, 72).addBox(-1.9F, 0.4F, -1.9F, 3.8F, 4.5F, 3.8F)
							.texOffs(128, 72).addBox(-1.1F, 3.6F, -1.1F, 2.2F, 3.4F, 2.2F),
					PartPose.ZERO
			);
			for (int i = 0; i < 4; i++) {
				float ang = (float) (Math.PI * 2.0 * i / 4.0);
				PartDefinition r = head.addOrReplaceChild("win_" + i, CubeListBuilder.create(), PartPose.rotation(0.0F, ang, 0.0F));
				addCurvedPetal3Seg(r, "p", 40, 0, 28, 18, 18, 18, 0.30F, 0.27F, 0.0F, 0.5F, 2.1F, 0.16F, 0.24F, 0.36F, 0.18F);
			}
			for (int i = 0; i < 6; i++) {
				float ang = (float) (Math.PI * 2.0 * i / 6.0 + 0.52);
				PartDefinition r = head.addOrReplaceChild("wmid_" + i, CubeListBuilder.create(), PartPose.rotation(0.0F, ang, 0.0F));
				addCurvedPetal3Seg(r, "p", 40, 0, 28, 18, 18, 18, 0.42F, 0.33F, 0.0F, 0.1F, 3.6F, 0.44F, 0.32F, 0.48F, -0.14F);
			}
			for (int i = 0; i < 8; i++) {
				float ang = (float) (Math.PI * 2.0 * i / 8.0 + 0.20);
				PartDefinition r = head.addOrReplaceChild("wout_" + i, CubeListBuilder.create(), PartPose.rotation(0.0F, ang, 0.0F));
				addCurvedPetal3Seg(r, "p", 0, 0, 32, 20, 20, 20, 0.50F, 0.37F, 0.0F, -0.4F, 5.0F, 0.78F, 0.42F, 0.62F, 0.10F);
			}
			PartDefinition orbit = head.addOrReplaceChild("detached_orbit", CubeListBuilder.create(), PartPose.offset(0.0F, 6.0F, 0.0F));
			for (int i = 0; i < 3; i++) {
				float ang = (float) (Math.PI * 2.0 * i / 3.0);
				addCurvedSheet2Seg(orbit, "dp_" + i, 80, 0, 24, 22, 22, 0.24F, 0.22F,
						Mth.cos(ang) * 16.0F, (i - 1) * 4.0F, Mth.sin(ang) * 16.0F, 0.55F + i * 0.35F, ang, 0.42F, 0.45F);
			}
			return LayerDefinition.create(mesh, 256, 256);
		}

		@Override
		public void setupAnim(CoreRenderState state) {
			this.resetPose();
			float t = state.animTimeSec();
			this.detachedOrbit.visible = !state.depleted();
			if (state.depleted()) return;
			this.root.y = Mth.sin(t * 1.6F) * 0.80F;
			this.soulCore.yScale = 0.92F + 0.18F * Mth.sin(t * 6.5F);
			this.soulCore.yRot = -t * 1.15F;
			this.detachedOrbit.yRot = -t * (state.withered() ? 0.30F : 0.75F);
		}
	}

	// ==========================================================================
	// 5B. 🥀 枯荣咒 · 圣匣外框：镂空菱形黑曜石封印框 + 4 悬浮心跳符文碎晶 + 2 公转灵魂青晶
	// ==========================================================================
	public static final class WitherCurseReliquaryModel extends Model<CoreRenderState> {
		private final ModelPart root;
		private final ModelPart[] shards = new ModelPart[4];
		private final ModelPart soulOrbit;

		public WitherCurseReliquaryModel(ModelPart root) {
			super(root, RenderTypes::entityCutout);
			this.root = root;
			for (int i = 0; i < 4; i++) this.shards[i] = root.getChild("shard_" + i);
			this.soulOrbit = root.getChild("soul_orbit");
		}

		public static LayerDefinition createLayerDefinition() {
			MeshDefinition mesh = new MeshDefinition();
			PartDefinition root = mesh.getRoot();

			// 4 边镂空锻造黑曜石菱框 + 四角嵌发光灵魂青符文晶点
			PartDefinition frame = root.addOrReplaceChild("diamond_frame", CubeListBuilder.create(), PartPose.ZERO);
			float d = 24.5F;
			float[][] corners = {{0, d}, {d, 0}, {0, -d}, {-d, 0}};
			for (int i = 0; i < 4; i++) {
				int nxt = (i + 1) % 4;
				addFiligreeBar(frame, "edge_" + i, 0, 0, corners[i][0], corners[i][1], corners[nxt][0], corners[nxt][1], 0.0F, 2.35F, 2.40F);
				// 四角灵魂青符文宝石嵌槽
				frame.addOrReplaceChild("apex_" + i,
						CubeListBuilder.create()
								.texOffs(0, 0).addBox(-2.2F, -2.2F, -1.6F, 4.4F, 4.4F, 3.2F)
								.texOffs(128, 0).addBox(-1.35F, -1.35F, -1.85F, 2.70F, 2.70F, 3.70F),
						PartPose.offsetAndRotation(corners[i][0], corners[i][1], 0.0F, 0.0F, 0.0F, 0.785F)
				);
			}

			// 4 枚离体悬空黑曜石符文碎晶（随深渊心跳脉动！）
			float[][] sc = {{-18.2F, 18.2F, 0.52F}, {18.2F, 18.2F, -0.52F}, {-18.2F, -18.2F, -0.52F}, {18.2F, -18.2F, 0.52F}};
			for (int i = 0; i < 4; i++) {
				root.addOrReplaceChild("shard_" + i,
						CubeListBuilder.create()
								.texOffs(0, 0).addBox(-1.8F, -3.4F, -1.8F, 3.6F, 6.8F, 3.6F)
								.texOffs(64, 0).addBox(-1.0F, -1.5F, -2.05F, 2.0F, 3.0F, 4.1F),
						PartPose.offsetAndRotation(sc[i][0], sc[i][1], 0.0F, 0.0F, 0.0F, sc[i][2])
				);
			}

			// 2 枚公转发光灵魂青棱晶
			PartDefinition orbit = root.addOrReplaceChild("soul_orbit", CubeListBuilder.create(), PartPose.rotation(0.32F, 0.0F, -0.28F));
			orbit.addOrReplaceChild("soul_a",
					CubeListBuilder.create().texOffs(128, 0).addBox(-1.8F, -1.8F, -1.8F, 3.6F, 3.6F, 3.6F),
					PartPose.offsetAndRotation(26.0F, 0.0F, 0.0F, 0.785F, 0.785F, 0.0F)
			);
			orbit.addOrReplaceChild("soul_b",
					CubeListBuilder.create().texOffs(128, 0).addBox(-1.8F, -1.8F, -1.8F, 3.6F, 3.6F, 3.6F),
					PartPose.offsetAndRotation(-26.0F, 0.0F, 0.0F, 0.785F, 0.785F, 0.0F)
			);

			return LayerDefinition.create(mesh, 256, 256);
		}

		@Override
		public void setupAnim(CoreRenderState state) {
			this.resetPose();
			float t = state.animTimeSec();
			this.soulOrbit.visible = !state.depleted();
			if (state.depleted()) return;
			this.root.y = Mth.sin(t * 1.6F) * 0.80F;
			float beat = (float) Math.pow(Math.max(0.0, Math.sin(t * 2.5)), 4.0) * (state.withered() ? 0.5F : 2.2F);
			float[] sx = {-1, 1, -1, 1};
			float[] sy = {1, 1, -1, -1};
			for (int i = 0; i < 4; i++) {
				this.shards[i].x = sx[i] * (18.2F + beat);
				this.shards[i].y = sy[i] * (18.2F + beat) + Mth.sin(t * 2.1F + i * 1.57F) * 0.9F;
				this.shards[i].yRot = t * 1.1F * ((i % 2 == 0) ? 1.0F : -1.0F);
			}
			this.soulOrbit.yRot = -t * (state.withered() ? 0.45F : 1.45F);
		}
	}
}

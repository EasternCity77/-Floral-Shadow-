package com.floralshadow.client.render.flower;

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
 * M3-B 五朵专属灵花高面数 3D 植物精雕模型库（4× 精密体素坐标系 + 256×256 Alpha 异形剪裁曲面花瓣）：
 * - 坐标系：64 单位 = 1 方块（渲染时统一 scale 0.25F），使每片三段弧面花瓣完整采样 32×60 像素手绘植物图集，
 *   彻底消除方形方块硬角，呈现 50~100 面级柔美植物曲线与自然微风律动！
 * - 1. 🌹 赤棘玫瑰 (CrimsonRoseModel)：22 瓣三层螺旋卷边玫瑰 + 5 反折萼片 + S 弯茎 + 6 锯齿复叶 + 悬浮灵粉
 * - 2. 🥀 紫梦眠花 (SlumberPoppyModel)：天鹅颈垂首花梗 + 双层 12 瓣波浪丝绸梦铃 + 12 根发光垂丝星蕊
 * - 3. 🪷 灵韵幽兰 (SpiritOrchidModel)：5 段瀑垂拱枝 + 一枝三花（2 朵展翼蝴蝶兰 + 1 枚兰蕾）+ 弯曲兰叶
 * - 4. 🌻 曜金阳葵 (SolarSunflowerModel)：32 瓣双层尖叶放射向日葵 + 圆形斐波那契螺线花盘 + 昼夜开合微光
 * - 5. 🥀 噬魂枯玫 (WitheredRoseModel)：18 瓣残缺焦边暗紫枯玫 + 扭曲枯棘枝 + 魂青花心 + 3 片公转离体枯瓣
 */
public final class SpiritFlowerModels {
	private static final Set<Direction> QUAD_FACE = Set.of(Direction.NORTH);

	private SpiritFlowerModels() {}

	// ==================== 通用高面数曲面花瓣/叶片构建工具 ====================

	/**
	 * 添加一片三段连续弯折的 Alpha 异形曲面花瓣（无缝衔接同一张 W×(h1+h2+h3) 手绘花瓣图集）。
	 */
	private static void addCurvedPetal3Seg(
			PartDefinition parent,
			String name,
			int texU,
			int texV,
			int w,
			int h1,
			int h2,
			int h3,
			float scaleX,
			float scaleY,
			float offX,
			float offY,
			float offZ,
			float baseRotX,
			float midBendX,
			float tipBendX,
			float twistZ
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

	/**
	 * 添加一片两段弧形弯折的 Alpha 异形花瓣/叶片/萼片（完整映射 W×(h1+h2) 植物精灵）。
	 */
	private static void addCurvedSheet2Seg(
			PartDefinition parent,
			String name,
			int texU,
			int texV,
			int w,
			int h1,
			int h2,
			float scaleX,
			float scaleY,
			float offX,
			float offY,
			float offZ,
			float rotX,
			float rotY,
			float rotZ,
			float bendX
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

	private static void addPollenMotes(PartDefinition parent, float orbitR, float baseY) {
		PartDefinition motes = parent.addOrReplaceChild("pollen_motes", CubeListBuilder.create(), PartPose.offset(0.0F, baseY, 0.0F));
		for (int i = 0; i < 3; i++) {
			float ang = (float) (Math.PI * 2.0 * i / 3.0);
			float mx = Mth.cos(ang) * orbitR;
			float mz = Mth.sin(ang) * orbitR;
			float my = (i - 1) * 3.8F;
			motes.addOrReplaceChild("mote_" + i,
					CubeListBuilder.create().texOffs(128, 72).addBox(-0.85F, -0.85F, -0.85F, 1.70F, 1.70F, 1.70F),
					PartPose.offsetAndRotation(mx, my, mz, 0.785F, 0.785F, 0.0F)
			);
		}
	}

	// ==========================================================================
	// 1. 🌹 赤棘玫瑰 (CrimsonRoseModel)：22 瓣三层螺旋卷边玫瑰 + 6 锯齿复叶
	// ==========================================================================
	public static final class CrimsonRoseModel extends Model<SpiritFlowerRenderState> {
		private final ModelPart root;
		private final ModelPart stemRoot;
		private final ModelPart bloomHead;
		private final ModelPart[] outerPetals = new ModelPart[10];
		private final ModelPart[] midPetals = new ModelPart[7];
		private final ModelPart pollenMotes;

		public CrimsonRoseModel(ModelPart root) {
			super(root, RenderTypes::entityCutout);
			this.root = root;
			this.stemRoot = root.getChild("stem_s1");
			this.bloomHead = this.stemRoot.getChild("stem_s2").getChild("stem_s3").getChild("bloom_head");
			for (int i = 0; i < 10; i++) {
				this.outerPetals[i] = this.bloomHead.getChild("out_r_" + i).getChild("petal");
			}
			for (int i = 0; i < 7; i++) {
				this.midPetals[i] = this.bloomHead.getChild("mid_r_" + i).getChild("petal");
			}
			this.pollenMotes = this.bloomHead.getChild("pollen_motes");
		}

		public static LayerDefinition createLayerDefinition() {
			MeshDefinition mesh = new MeshDefinition();
			PartDefinition root = mesh.getRoot();

			// 3 段 S 型柔美玫瑰枝茎 + 2 枚极细小红金微棘 + 2 组精致锯齿复叶
			PartDefinition s1 = root.addOrReplaceChild("stem_s1",
					CubeListBuilder.create()
							.texOffs(0, 72).addBox(-1.20F, 0.0F, -1.20F, 2.40F, 12.5F, 2.40F)
							.texOffs(184, 72).addBox(1.10F, 6.5F, -0.45F, 1.45F, 1.00F, 0.90F),
					PartPose.offsetAndRotation(0.0F, -24.0F, 0.0F, 0.05F, 0.0F, 0.08F)
			);
			PartDefinition s2 = s1.addOrReplaceChild("stem_s2",
					CubeListBuilder.create()
							.texOffs(0, 72).addBox(-1.10F, 0.0F, -1.10F, 2.20F, 12.0F, 2.20F)
							.texOffs(184, 72).addBox(-2.45F, 5.2F, -0.45F, 1.45F, 1.00F, 0.90F),
					PartPose.offsetAndRotation(0.0F, 12.0F, 0.0F, -0.06F, 0.0F, -0.14F)
			);
			// 左侧三出复叶（主叶 + 左右小叶）
			addCurvedSheet2Seg(s2, "leaf_l_main", 140, 0, 24, 24, 24, 0.44F, 0.42F, -1.0F, 4.0F, 0.0F, 0.28F, -0.35F, 1.18F, 0.34F);
			addCurvedSheet2Seg(s2, "leaf_l_sub1", 140, 0, 24, 24, 24, 0.28F, 0.28F, -4.2F, 5.8F, 2.0F, 0.42F, -0.15F, 0.72F, 0.26F);
			addCurvedSheet2Seg(s2, "leaf_l_sub2", 140, 0, 24, 24, 24, 0.28F, 0.28F, -4.2F, 3.0F, -2.0F, -0.25F, -0.45F, 1.45F, 0.26F);

			PartDefinition s3 = s2.addOrReplaceChild("stem_s3",
					CubeListBuilder.create()
							.texOffs(0, 72).addBox(-1.05F, 0.0F, -1.05F, 2.10F, 10.5F, 2.10F),
					PartPose.offsetAndRotation(0.0F, 11.4F, 0.0F, 0.08F, 0.0F, 0.09F)
			);
			// 右侧三出复叶
			addCurvedSheet2Seg(s3, "leaf_r_main", 140, 0, 24, 24, 24, 0.42F, 0.40F, 1.0F, 3.2F, 0.0F, 0.22F, 0.35F, -1.12F, 0.34F);
			addCurvedSheet2Seg(s3, "leaf_r_sub1", 140, 0, 24, 24, 24, 0.26F, 0.26F, 4.0F, 5.0F, 1.8F, 0.38F, 0.20F, -0.68F, 0.24F);
			addCurvedSheet2Seg(s3, "leaf_r_sub2", 140, 0, 24, 24, 24, 0.26F, 0.26F, 4.0F, 2.4F, -1.8F, -0.20F, 0.45F, -1.42F, 0.24F);

			// 22 瓣三层螺旋卷边盛放玫瑰花冠（微微前倾迎向视线，层次一览无余！）
			PartDefinition head = s3.addOrReplaceChild("bloom_head",
					CubeListBuilder.create()
							// 翡翠花托与发光暖金玫瑰花蕊
							.texOffs(0, 72).addBox(-2.60F, -2.0F, -2.60F, 5.20F, 3.20F, 5.20F)
							.texOffs(56, 72).addBox(-2.10F, 0.5F, -2.10F, 4.20F, 4.20F, 4.20F)
							.texOffs(128, 72).addBox(-1.15F, 3.8F, -1.15F, 2.30F, 2.10F, 2.30F),
					PartPose.offsetAndRotation(0.0F, 10.2F, 0.0F, 0.34F, 0.0F, 0.0F)
			);

			// 5 片反折翡翠花萼
			for (int i = 0; i < 5; i++) {
				float ang = (float) (Math.PI * 2.0 * i / 5.0 + 0.314);
				PartDefinition cr = head.addOrReplaceChild("calyx_" + i, CubeListBuilder.create(), PartPose.rotation(0.0F, ang, 0.0F));
				addCurvedSheet2Seg(cr, "sepal", 172, 0, 14, 16, 16, 0.42F, 0.46F, 0.0F, -0.6F, 2.4F, 1.48F, 0.0F, 0.0F, 0.44F);
			}

			// 内层 5 瓣：紧裹螺旋花心（高面数 3 段卷曲！）
			for (int i = 0; i < 5; i++) {
				float ang = (float) (Math.PI * 2.0 * i / 5.0);
				PartDefinition r = head.addOrReplaceChild("in_r_" + i, CubeListBuilder.create(), PartPose.rotation(0.0F, ang, 0.0F));
				addCurvedPetal3Seg(r, "petal", 40, 0, 28, 18, 18, 18, 0.28F, 0.25F, 0.0F, 0.6F, 2.05F, 0.14F, 0.20F, 0.30F, 0.22F);
			}

			// 中层 7 瓣：饱满杯状半绽层
			for (int i = 0; i < 7; i++) {
				float ang = (float) (Math.PI * 2.0 * i / 7.0 + 0.45);
				PartDefinition r = head.addOrReplaceChild("mid_r_" + i, CubeListBuilder.create(), PartPose.rotation(0.0F, ang, 0.0F));
				addCurvedPetal3Seg(r, "petal", 40, 0, 28, 18, 18, 18, 0.39F, 0.32F, 0.0F, 0.2F, 3.65F, 0.38F, 0.30F, 0.44F, 0.14F);
			}

			// 外层 10 瓣：柔美外翻盛放玫瑰大瓣！
			for (int i = 0; i < 10; i++) {
				float ang = (float) (Math.PI * 2.0 * i / 10.0 + 0.16);
				PartDefinition r = head.addOrReplaceChild("out_r_" + i, CubeListBuilder.create(), PartPose.rotation(0.0F, ang, 0.0F));
				addCurvedPetal3Seg(r, "petal", 0, 0, 32, 20, 20, 20, 0.47F, 0.36F, 0.0F, -0.3F, 5.15F, 0.68F, 0.38F, 0.56F, 0.08F);
			}

			addPollenMotes(head, 16.5F, 8.5F);
			return LayerDefinition.create(mesh, 256, 256);
		}

		@Override
		public void setupAnim(SpiritFlowerRenderState state) {
			this.resetPose();
			float t = state.animTimeSec();
			this.stemRoot.zRot = 0.08F + Mth.sin(t * 1.7F) * 0.045F;
			this.stemRoot.xRot = 0.05F + Mth.cos(t * 1.4F) * 0.035F;
			float breath = Mth.sin(t * 2.2F) * 0.055F;
			for (int i = 0; i < 10; i++) {
				this.outerPetals[i].xRot = 0.68F + breath;
			}
			for (int i = 0; i < 7; i++) {
				this.midPetals[i].xRot = 0.38F + breath * 0.75F;
			}
			this.pollenMotes.yRot = t * 0.85F;
			this.pollenMotes.y = 8.5F + Mth.sin(t * 2.4F) * 1.4F;
			this.root.y = Mth.sin(t * 1.9F) * 0.65F;
		}
	}

	// ==========================================================================
	// 2. 🥀 紫梦眠花 (SlumberPoppyModel)：天鹅颈垂首丝绸梦铃虞美人 + 12 垂丝星蕊
	// ==========================================================================
	public static final class SlumberPoppyModel extends Model<SpiritFlowerRenderState> {
		private final ModelPart root;
		private final ModelPart stemS1;
		private final ModelPart bellHead;
		private final ModelPart filamentCluster;
		private final ModelPart pollenMotes;

		public SlumberPoppyModel(ModelPart root) {
			super(root, RenderTypes::entityCutout);
			this.root = root;
			this.stemS1 = root.getChild("stem_s1");
			ModelPart tip = this.stemS1.getChild("stem_s2").getChild("stem_s3").getChild("stem_s4").getChild("stem_s5");
			this.bellHead = tip.getChild("bell_head");
			this.filamentCluster = this.bellHead.getChild("filaments");
			this.pollenMotes = this.bellHead.getChild("pollen_motes");
		}

		public static LayerDefinition createLayerDefinition() {
			MeshDefinition mesh = new MeshDefinition();
			PartDefinition root = mesh.getRoot();

			// 5 段优雅天鹅颈弧垂花梗（整体居中于 z=0，向上舒展后圆润前拱垂绽成梦铃弧度！）
			PartDefinition s1 = root.addOrReplaceChild("stem_s1",
					CubeListBuilder.create().texOffs(0, 72).addBox(-1.05F, 0.0F, -1.05F, 2.10F, 13.0F, 2.10F),
					PartPose.offsetAndRotation(0.0F, -25.0F, -7.5F, -0.06F, 0.0F, 0.04F)
			);
			// 羽裂罂粟叶（2 片舒展于下方茎部）
			addCurvedSheet2Seg(s1, "poppy_leaf_l", 140, 0, 24, 24, 24, 0.56F, 0.56F, -0.8F, 6.5F, 0.0F, 0.25F, -0.45F, 0.92F, 0.36F);
			addCurvedSheet2Seg(s1, "poppy_leaf_r", 140, 0, 24, 24, 24, 0.52F, 0.52F, 0.8F, 9.5F, 0.5F, 0.30F, 0.45F, -0.88F, 0.34F);

			PartDefinition s2 = s1.addOrReplaceChild("stem_s2",
					CubeListBuilder.create().texOffs(0, 72).addBox(-0.98F, 0.0F, -0.98F, 1.96F, 12.5F, 1.96F),
					PartPose.offsetAndRotation(0.0F, 12.5F, 0.0F, 0.14F, 0.0F, -0.04F)
			);
			PartDefinition s3 = s2.addOrReplaceChild("stem_s3",
					CubeListBuilder.create().texOffs(0, 72).addBox(-0.92F, 0.0F, -0.92F, 1.84F, 9.5F, 1.84F),
					PartPose.offsetAndRotation(0.0F, 12.0F, 0.0F, 0.46F, 0.0F, 0.0F)
			);
			PartDefinition s4 = s3.addOrReplaceChild("stem_s4",
					CubeListBuilder.create().texOffs(0, 72).addBox(-0.88F, 0.0F, -0.88F, 1.76F, 7.5F, 1.76F),
					PartPose.offsetAndRotation(0.0F, 9.0F, 0.0F, 0.72F, 0.0F, 0.0F)
			);
			PartDefinition s5 = s4.addOrReplaceChild("stem_s5",
					CubeListBuilder.create().texOffs(0, 72).addBox(-0.85F, 0.0F, -0.85F, 1.70F, 5.5F, 1.70F),
					PartPose.offsetAndRotation(0.0F, 7.0F, 0.0F, 0.78F, 0.0F, 0.0F)
			);

			// 垂首丝绸梦铃花冠（在 s5 顶端顺重力垂绽，微微偏向观者方向露出璀璨垂丝花蕊！）
			PartDefinition bell = s5.addOrReplaceChild("bell_head",
					CubeListBuilder.create()
							.texOffs(0, 72).addBox(-2.80F, -1.6F, -2.80F, 5.60F, 3.00F, 5.60F)
							.texOffs(56, 72).addBox(-2.20F, 0.8F, -2.20F, 4.40F, 3.60F, 4.40F),
					PartPose.offsetAndRotation(0.0F, 5.2F, 0.0F, 0.62F, 0.0F, 0.0F)
			);

			// 4 片轻薄萼片托起梦铃钟顶
			for (int i = 0; i < 4; i++) {
				float ang = (float) (Math.PI * 0.5 * i + Math.PI * 0.25);
				PartDefinition cr = bell.addOrReplaceChild("calyx_" + i, CubeListBuilder.create(), PartPose.rotation(0.0F, ang, 0.0F));
				addCurvedSheet2Seg(cr, "sepal", 172, 0, 14, 16, 16, 0.42F, 0.36F, 0.0F, -0.4F, 2.4F, 0.92F, 0.0F, 0.0F, 0.28F);
			}

			// 内层 6 片波浪丝绸宽瓣（轻柔张开成梦铃内钟）
			for (int i = 0; i < 6; i++) {
				float ang = (float) (Math.PI * 2.0 * i / 6.0);
				float wave = (i % 2 == 0) ? 0.08F : -0.08F;
				PartDefinition r = bell.addOrReplaceChild("in_bell_" + i, CubeListBuilder.create(), PartPose.rotation(0.0F, ang, 0.0F));
				addCurvedPetal3Seg(r, "petal", 40, 0, 28, 18, 18, 18, 0.46F, 0.36F, 0.0F, 0.4F, 2.35F, 0.32F + wave, 0.22F, 0.34F, wave);
			}

			// 外层 6 片错角波浪丝绸大宽瓣（外裙轻扬如梦境灯笼！）
			for (int i = 0; i < 6; i++) {
				float ang = (float) (Math.PI * 2.0 * i / 6.0 + Math.PI / 6.0);
				float wave = (i % 2 == 0) ? -0.10F : 0.10F;
				PartDefinition r = bell.addOrReplaceChild("out_bell_" + i, CubeListBuilder.create(), PartPose.rotation(0.0F, ang, 0.0F));
				addCurvedPetal3Seg(r, "petal", 0, 0, 32, 20, 20, 20, 0.54F, 0.41F, 0.0F, -0.2F, 3.35F, 0.52F + wave, 0.26F, 0.42F, -wave);
			}

			// 12 根垂悬发光星芒长花丝 + 淡金花粉星珠！
			PartDefinition fils = bell.addOrReplaceChild("filaments", CubeListBuilder.create(), PartPose.offset(0.0F, 2.6F, 0.0F));
			for (int i = 0; i < 12; i++) {
				float ang = (float) (Math.PI * 2.0 * i / 12.0);
				float rad = (i % 2 == 0) ? 1.85F : 3.25F;
				float len = (i % 2 == 0) ? 14.5F : 11.5F;
				PartDefinition f = fils.addOrReplaceChild("fil_" + i, CubeListBuilder.create(), PartPose.rotation(0.0F, ang, 0.0F));
				f.addOrReplaceChild("stalk",
						CubeListBuilder.create()
								.texOffs(56, 72).addBox(-0.28F, 0.0F, rad - 0.28F, 0.56F, len, 0.56F)
								.texOffs(128, 72).addBox(-0.78F, len - 0.4F, rad - 0.78F, 1.56F, 1.56F, 1.56F),
						PartPose.rotation(0.14F + (i % 3) * 0.05F, 0.0F, 0.0F)
				);
			}

			addPollenMotes(bell, 16.0F, 12.0F);
			return LayerDefinition.create(mesh, 256, 256);
		}

		@Override
		public void setupAnim(SpiritFlowerRenderState state) {
			this.resetPose();
			float t = state.animTimeSec();
			this.stemS1.zRot = 0.04F + Mth.sin(t * 1.4F) * 0.04F;
			// 梦铃花冠如风铃般轻柔摇曳
			this.bellHead.zRot = Mth.sin(t * 2.0F) * 0.11F;
			this.bellHead.xRot = 0.62F + Mth.cos(t * 1.6F) * 0.07F;
			this.filamentCluster.zRot = Mth.sin(t * 2.0F - 0.5F) * 0.09F;
			this.pollenMotes.yRot = t * 0.65F;
			this.root.y = Mth.sin(t * 1.7F) * 0.65F;
		}
	}

	// ==========================================================================
	// 3. 🪷 灵韵幽兰 (SpiritOrchidModel)：5 段瀑垂拱枝 + 一枝三花（2 蝶兰 + 1 兰蕾）
	// ==========================================================================
	public static final class SpiritOrchidModel extends Model<SpiritFlowerRenderState> {
		private final ModelPart root;
		private final ModelPart stemS1;
		private final ModelPart mainWingL, mainWingR;
		private final ModelPart upperWingL, upperWingR;
		private final ModelPart topBud;
		private final ModelPart pollenMotes;

		public SpiritOrchidModel(ModelPart root) {
			super(root, RenderTypes::entityCutout);
			this.root = root;
			this.stemS1 = root.getChild("stem_s1");
			ModelPart s2 = this.stemS1.getChild("stem_s2");
			ModelPart s3 = s2.getChild("stem_s3");
			ModelPart s4 = s3.getChild("stem_s4");
			ModelPart s5 = s4.getChild("stem_s5");

			ModelPart b1 = s3.getChild("orchid_main");
			this.mainWingL = b1.getChild("wing_l");
			this.mainWingR = b1.getChild("wing_r");

			ModelPart b2 = s4.getChild("orchid_upper");
			this.upperWingL = b2.getChild("wing_l");
			this.upperWingR = b2.getChild("wing_r");

			this.topBud = s5.getChild("orchid_bud");
			this.pollenMotes = s4.getChild("pollen_motes");
		}

		public static LayerDefinition createLayerDefinition() {
			MeshDefinition mesh = new MeshDefinition();
			PartDefinition root = mesh.getRoot();

			// 5 段优雅瀑垂青翠兰枝 + 底部 2 片修长弯曲兰花剑叶
			PartDefinition s1 = root.addOrReplaceChild("stem_s1",
					CubeListBuilder.create().texOffs(0, 72).addBox(-0.98F, 0.0F, -0.98F, 1.96F, 11.5F, 1.96F),
					PartPose.offsetAndRotation(-2.0F, -25.0F, 0.0F, 0.05F, 0.0F, -0.06F)
			);
			// 底部 2 片修长优美弯曲兰叶
			addCurvedSheet2Seg(s1, "strap_leaf_l", 140, 0, 24, 24, 24, 0.44F, 0.68F, -0.6F, 3.0F, 0.4F, 0.18F, -0.25F, 0.72F, 0.42F);
			addCurvedSheet2Seg(s1, "strap_leaf_r", 140, 0, 24, 24, 24, 0.40F, 0.62F, 0.6F, 4.5F, -0.4F, -0.16F, 0.25F, -0.66F, 0.40F);

			PartDefinition s2 = s1.addOrReplaceChild("stem_s2",
					CubeListBuilder.create().texOffs(0, 72).addBox(-0.92F, 0.0F, -0.92F, 1.84F, 11.0F, 1.84F),
					PartPose.offsetAndRotation(0.0F, 11.0F, 0.0F, 0.08F, 0.0F, -0.10F)
			);
			PartDefinition s3 = s2.addOrReplaceChild("stem_s3",
					CubeListBuilder.create().texOffs(0, 72).addBox(-0.86F, 0.0F, -0.86F, 1.72F, 10.5F, 1.72F),
					PartPose.offsetAndRotation(0.0F, 10.5F, 0.0F, 0.14F, 0.0F, -0.16F)
			);
			PartDefinition s4 = s3.addOrReplaceChild("stem_s4",
					CubeListBuilder.create().texOffs(0, 72).addBox(-0.80F, 0.0F, -0.80F, 1.60F, 9.5F, 1.60F),
					PartPose.offsetAndRotation(0.0F, 10.0F, 0.0F, 0.22F, 0.0F, -0.22F)
			);
			PartDefinition s5 = s4.addOrReplaceChild("stem_s5",
					CubeListBuilder.create().texOffs(0, 72).addBox(-0.72F, 0.0F, -0.72F, 1.44F, 8.0F, 1.44F),
					PartPose.offsetAndRotation(0.0F, 9.0F, 0.0F, 0.28F, 0.0F, -0.24F)
			);

			// 花朵 1：主盛放 3D 蝴蝶兰（大号，面朝观者略侧转）
			buildOrchidBlossom(s3, "orchid_main", 1.00F, -2.5F, 4.5F, 2.4F, -0.18F, -0.22F, 0.14F);
			// 花朵 2：高位错落伴生蝴蝶兰（中号，朝另一侧灵动绽放）
			buildOrchidBlossom(s4, "orchid_upper", 0.78F, 2.8F, 5.5F, 1.8F, -0.12F, 0.30F, -0.18F);

			// 花朵 3：枝顶将绽发光幽兰花蕾（3 片抱合弧瓣 + 冰蓝发光露芯）
			PartDefinition bud = s5.addOrReplaceChild("orchid_bud",
					CubeListBuilder.create()
							.texOffs(128, 72).addBox(-1.35F, 1.2F, -1.35F, 2.70F, 3.60F, 2.70F),
					PartPose.offsetAndRotation(0.0F, 7.6F, 0.6F, 0.24F, 0.0F, -0.12F)
			);
			for (int i = 0; i < 3; i++) {
				float ang = (float) (Math.PI * 2.0 * i / 3.0);
				PartDefinition br = bud.addOrReplaceChild("bud_p_" + i, CubeListBuilder.create(), PartPose.rotation(0.0F, ang, 0.0F));
				addCurvedSheet2Seg(br, "p", 112, 0, 20, 18, 18, 0.28F, 0.26F, 0.0F, 0.0F, 1.35F, -0.16F, 0.0F, 0.0F, -0.45F);
			}

			addPollenMotes(s4, 15.0F, 2.0F);
			return LayerDefinition.create(mesh, 256, 256);
		}

		/**
		 * 严格还原真蝴蝶兰解剖结构（1 上萼 + 2 展翼蝶瓣 + 2 下萼 + 1 立体卷曲冰蓝唇瓣 + 发光露珠芯）！
		 */
		private static void buildOrchidBlossom(
				PartDefinition parent,
				String name,
				float scale,
				float ox, float oy, float oz,
				float rx, float ry, float rz
		) {
			PartDefinition fl = parent.addOrReplaceChild(name,
					CubeListBuilder.create()
							// 细小花梗 + 中央发光露珠蕊柱
							.texOffs(0, 72).addBox(-0.65F, -0.65F, -2.6F, 1.30F, 1.30F, 2.60F)
							.texOffs(56, 72).addBox(-1.55F, -1.55F, -0.4F, 3.10F, 3.10F, 2.20F)
							.texOffs(128, 72).addBox(-0.95F, -0.95F, 1.4F, 1.90F, 1.90F, 1.40F),
					PartPose.offsetAndRotation(ox, oy, oz, rx, ry, rz).withScale(scale)
			);

			// 上萼片（完整映射 32×60 优雅尖卵形上萼，微微后仰！）
			addCurvedSheet2Seg(fl, "dorsal_sepal", 0, 0, 32, 30, 30, 0.34F, 0.25F, 0.0F, 0.6F, 0.0F, -0.24F, 0.0F, 0.0F, -0.26F);

			// 左右一对宽大展翼蝴蝶兰主侧瓣（完整映射 24×44 蝶翼瓣，可灵动轻扇！）
			PartDefinition wl = fl.addOrReplaceChild("wing_l", CubeListBuilder.create(), PartPose.offsetAndRotation(-0.8F, 0.4F, 0.3F, 0.0F, 0.24F, 1.24F));
			addCurvedSheet2Seg(wl, "sheet", 80, 0, 24, 22, 22, 0.64F, 0.44F, 0.0F, 0.0F, 0.0F, 0.14F, 0.0F, 0.0F, -0.32F);

			PartDefinition wr = fl.addOrReplaceChild("wing_r", CubeListBuilder.create(), PartPose.offsetAndRotation(0.8F, 0.4F, 0.3F, 0.0F, -0.24F, -1.24F));
			addCurvedSheet2Seg(wr, "sheet", 80, 0, 24, 22, 22, 0.64F, 0.44F, 0.0F, 0.0F, 0.0F, 0.14F, 0.0F, 0.0F, -0.32F);

			// 下左右两片修长下萼片（完整映射 28×54 尖叶轮廓）
			addCurvedSheet2Seg(fl, "lower_sepal_l", 40, 0, 28, 27, 27, 0.30F, 0.24F, -0.6F, -0.6F, -0.3F, -0.18F, 0.12F, 2.48F, -0.24F);
			addCurvedSheet2Seg(fl, "lower_sepal_r", 40, 0, 28, 27, 27, 0.30F, 0.24F, 0.6F, -0.6F, -0.3F, -0.18F, -0.12F, -2.48F, -0.24F);

			// 中央立体卷曲霜蓝唇瓣（Labellum，向下后向前自然外翻探出！）
			addCurvedSheet2Seg(fl, "lip_petal", 112, 0, 20, 18, 18, 0.48F, 0.36F, 0.0F, -0.8F, 1.0F, -0.76F, 0.0F, 3.14159F, -0.46F);
		}

		@Override
		public void setupAnim(SpiritFlowerRenderState state) {
			this.resetPose();
			float t = state.animTimeSec();
			this.stemS1.zRot = -0.06F + Mth.sin(t * 1.5F) * 0.045F;
			float flap1 = Mth.sin(t * 3.0F) * 0.14F;
			float flap2 = Mth.sin(t * 3.0F + 1.1F) * 0.14F;
			this.mainWingL.yRot = 0.24F + flap1;
			this.mainWingR.yRot = -0.24F - flap1;
			this.upperWingL.yRot = 0.24F + flap2;
			this.upperWingR.yRot = -0.24F - flap2;
			this.topBud.zRot = -0.12F + Mth.sin(t * 2.2F) * 0.07F;
			this.pollenMotes.yRot = t * 0.80F;
			this.root.y = Mth.sin(t * 1.8F) * 0.65F;
		}
	}

	// ==========================================================================
	// 4. 🌻 曜金阳葵 (SolarSunflowerModel)：32 瓣双层放射向日葵 + 斐波那契螺线花盘
	// ==========================================================================
	public static final class SolarSunflowerModel extends Model<SpiritFlowerRenderState> {
		private final ModelPart root;
		private final ModelPart stemS1;
		private final ModelPart sunHead;
		private final ModelPart[] outerRays = new ModelPart[16];
		private final ModelPart pollenMotes;

		public SolarSunflowerModel(ModelPart root) {
			super(root, RenderTypes::entityCutout);
			this.root = root;
			this.stemS1 = root.getChild("stem_s1");
			this.sunHead = this.stemS1.getChild("stem_s2").getChild("stem_s3").getChild("sun_head");
			for (int i = 0; i < 16; i++) {
				this.outerRays[i] = this.sunHead.getChild("ray_out_" + i).getChild("petal");
			}
			this.pollenMotes = this.sunHead.getChild("pollen_motes");
		}

		public static LayerDefinition createLayerDefinition() {
			MeshDefinition mesh = new MeshDefinition();
			PartDefinition root = mesh.getRoot();

			// 挺拔微拱的向日葵花茎 + 2 片宽大立体中脉折角心形向日葵叶
			PartDefinition s1 = root.addOrReplaceChild("stem_s1",
					CubeListBuilder.create().texOffs(0, 72).addBox(-1.45F, 0.0F, -1.45F, 2.90F, 12.0F, 2.90F),
					PartPose.offsetAndRotation(0.0F, -25.0F, 0.0F, 0.04F, 0.0F, 0.04F)
			);
			PartDefinition s2 = s1.addOrReplaceChild("stem_s2",
					CubeListBuilder.create().texOffs(0, 72).addBox(-1.35F, 0.0F, -1.35F, 2.70F, 12.0F, 2.70F),
					PartPose.offsetAndRotation(0.0F, 11.6F, 0.0F, 0.05F, 0.0F, -0.06F)
			);
			addCurvedSheet2Seg(s2, "sun_leaf_l", 140, 0, 24, 24, 24, 0.68F, 0.54F, -1.2F, 3.5F, 0.0F, 0.28F, -0.35F, 1.05F, 0.36F);
			addCurvedSheet2Seg(s2, "sun_leaf_r", 140, 0, 24, 24, 24, 0.64F, 0.50F, 1.2F, 7.5F, 0.2F, 0.24F, 0.35F, -1.02F, 0.36F);

			PartDefinition s3 = s2.addOrReplaceChild("stem_s3",
					CubeListBuilder.create().texOffs(0, 72).addBox(-1.28F, 0.0F, -1.28F, 2.56F, 10.5F, 2.56F),
					PartPose.offsetAndRotation(0.0F, 11.4F, 0.0F, 0.18F, 0.0F, 0.03F)
			);

			// 灿烂向日葵花盘（正面向观者微仰迎阳！）
			PartDefinition head = s3.addOrReplaceChild("sun_head",
					CubeListBuilder.create()
							// 背后微凸翡翠花托 + 琥珀花盘实体背垫
							.texOffs(0, 72).addBox(-6.4F, -6.4F, -3.2F, 12.8F, 12.8F, 3.2F)
							.texOffs(56, 72).addBox(-7.2F, -7.2F, -0.6F, 14.4F, 14.4F, 2.2F)
							.texOffs(56, 72).addBox(-5.4F, -5.4F, 1.2F, 10.8F, 10.8F, 1.5F),
					PartPose.offsetAndRotation(0.0F, 10.5F, 2.0F, -0.18F, 0.0F, 0.0F)
			);

			// 正面 40×40 圆形 Alpha 剪裁斐波那契螺线向日葵花盘！
			head.addOrReplaceChild("seed_face",
					CubeListBuilder.create().texOffs(0, 136).addBox(-20.0F, -20.0F, 0.0F, 40.0F, 40.0F, 0.0F, QUAD_FACE),
					PartPose.offset(0.0F, 0.0F, 2.85F).withScale(0.46F)
			);

			// 背后 12 片尖翠环绕花萼苞片
			for (int i = 0; i < 12; i++) {
				float ang = (float) (Math.PI * 2.0 * i / 12.0);
				PartDefinition cr = head.addOrReplaceChild("bract_" + i, CubeListBuilder.create(), PartPose.rotation(0.0F, 0.0F, ang));
				addCurvedSheet2Seg(cr, "sep", 172, 0, 14, 16, 16, 0.36F, 0.34F, 0.0F, 6.2F, -1.6F, -0.45F, 0.0F, 0.0F, -0.35F);
			}

			// 外层 16 片灿金尖叶两段翘曲花瓣
			for (int i = 0; i < 16; i++) {
				float ang = (float) (Math.PI * 2.0 * i / 16.0);
				PartDefinition r = head.addOrReplaceChild("ray_out_" + i, CubeListBuilder.create(), PartPose.rotation(0.0F, 0.0F, ang));
				addCurvedSheet2Seg(r, "petal", 0, 0, 32, 30, 30, 0.24F, 0.27F, 0.0F, 7.6F, 0.6F, 0.14F, 0.0F, 0.0F, -0.28F);
			}

			// 内层 16 片错角浅金微光尖瓣（与外层交错叠出极高密度 32 瓣璀璨花冠！）
			for (int i = 0; i < 16; i++) {
				float ang = (float) (Math.PI * 2.0 * i / 16.0 + Math.PI / 16.0);
				PartDefinition r = head.addOrReplaceChild("ray_in_" + i, CubeListBuilder.create(), PartPose.rotation(0.0F, 0.0F, ang));
				addCurvedSheet2Seg(r, "petal", 40, 0, 28, 27, 27, 0.22F, 0.25F, 0.0F, 7.2F, 1.55F, 0.28F, 0.0F, 0.0F, -0.22F);
			}

			addPollenMotes(head, 18.5F, 0.0F);
			return LayerDefinition.create(mesh, 256, 256);
		}

		@Override
		public void setupAnim(SpiritFlowerRenderState state) {
			this.resetPose();
			float t = state.animTimeSec();
			boolean day = state.sunInDaylight();
			this.stemS1.zRot = 0.04F + Mth.sin(t * 1.5F) * 0.035F;
			// 白天露天舒展饱满，夜晚略微内敛收拢
			float rayAngle = day ? (0.10F + Mth.sin(t * 2.4F) * 0.04F) : 0.34F;
			for (int i = 0; i < 16; i++) {
				this.outerRays[i].xRot = rayAngle;
			}
			this.pollenMotes.zRot = t * (day ? 1.15F : 0.42F);
			this.root.y = Mth.sin(t * 1.8F) * 0.60F;
		}
	}

	// ==========================================================================
	// 5. 🥀 噬魂枯玫 (WitheredRoseModel)：18 瓣锯齿焦边暗紫枯玫 + 3 片公转离体枯瓣
	// ==========================================================================
	public static final class WitheredRoseModel extends Model<SpiritFlowerRenderState> {
		private final ModelPart root;
		private final ModelPart stemS1;
		private final ModelPart soulCore;
		private final ModelPart detachedOrbit;

		public WitheredRoseModel(ModelPart root) {
			super(root, RenderTypes::entityCutout);
			this.root = root;
			this.stemS1 = root.getChild("stem_s1");
			ModelPart head = this.stemS1.getChild("stem_s2").getChild("stem_s3").getChild("stem_s4").getChild("wither_head");
			this.soulCore = head.getChild("soul_core");
			this.detachedOrbit = head.getChild("detached_orbit");
		}

		public static LayerDefinition createLayerDefinition() {
			MeshDefinition mesh = new MeshDefinition();
			PartDefinition root = mesh.getRoot();

			// 4 段扭曲苍劲的黑棘古藤茎 + 微卷暗叶 + 极细黑曜小刺
			PartDefinition s1 = root.addOrReplaceChild("stem_s1",
					CubeListBuilder.create()
							.texOffs(0, 72).addBox(-1.10F, 0.0F, -1.10F, 2.20F, 9.5F, 2.20F)
							.texOffs(184, 72).addBox(-2.2F, 5.0F, -0.4F, 1.3F, 0.9F, 0.8F),
					PartPose.offsetAndRotation(0.0F, -24.5F, 0.0F, 0.08F, 0.0F, -0.14F)
			);
			PartDefinition s2 = s1.addOrReplaceChild("stem_s2",
					CubeListBuilder.create()
							.texOffs(0, 72).addBox(-1.05F, 0.0F, -1.05F, 2.10F, 9.5F, 2.10F),
					PartPose.offsetAndRotation(0.0F, 9.0F, 0.0F, -0.10F, 0.0F, 0.26F)
			);
			addCurvedSheet2Seg(s2, "wleaf_l", 140, 0, 24, 24, 24, 0.42F, 0.40F, -1.0F, 4.0F, 0.0F, 0.32F, -0.35F, 1.28F, 0.48F);

			PartDefinition s3 = s2.addOrReplaceChild("stem_s3",
					CubeListBuilder.create()
							.texOffs(0, 72).addBox(-1.00F, 0.0F, -1.00F, 2.00F, 9.0F, 2.00F)
							.texOffs(184, 72).addBox(0.9F, 4.2F, -0.4F, 1.3F, 0.9F, 0.8F),
					PartPose.offsetAndRotation(0.0F, 9.0F, 0.0F, 0.14F, 0.0F, -0.22F)
			);
			addCurvedSheet2Seg(s3, "wleaf_r", 140, 0, 24, 24, 24, 0.38F, 0.36F, 1.0F, 3.5F, 0.0F, 0.26F, 0.35F, -1.24F, 0.52F);

			PartDefinition s4 = s3.addOrReplaceChild("stem_s4",
					CubeListBuilder.create().texOffs(0, 72).addBox(-0.95F, 0.0F, -0.95F, 1.90F, 7.5F, 1.90F),
					PartPose.offsetAndRotation(0.0F, 8.6F, 0.0F, 0.18F, 0.0F, 0.14F)
			);

			// 微微低垂含怨的 18 瓣锯齿暗紫凋零玫瑰花冠
			PartDefinition head = s4.addOrReplaceChild("wither_head",
					CubeListBuilder.create()
							.texOffs(0, 72).addBox(-2.50F, -2.0F, -2.50F, 5.00F, 3.00F, 5.00F),
					PartPose.offsetAndRotation(0.0F, 7.2F, 0.0F, 0.46F, 0.0F, 0.0F)
			);

			// 花心深处跃动的灵魂青死灵火蕊
			head.addOrReplaceChild("soul_core",
					CubeListBuilder.create()
							.texOffs(56, 72).addBox(-1.90F, 0.4F, -1.90F, 3.80F, 4.50F, 3.80F)
							.texOffs(128, 72).addBox(-1.10F, 3.6F, -1.10F, 2.20F, 3.40F, 2.20F),
					PartPose.ZERO
			);

			// 5 片卷曲暗色枯萼
			for (int i = 0; i < 5; i++) {
				float ang = (float) (Math.PI * 2.0 * i / 5.0);
				PartDefinition cr = head.addOrReplaceChild("wcalyx_" + i, CubeListBuilder.create(), PartPose.rotation(0.0F, ang, 0.0F));
				addCurvedSheet2Seg(cr, "sep", 172, 0, 14, 16, 16, 0.40F, 0.44F, 0.0F, -0.6F, 2.3F, 1.62F, 0.0F, 0.0F, 0.56F);
			}

			// 内层 4 瓣 + 中层 6 瓣 + 外层 8 瓣 = 18 片三段残缺焦边黑紫玫瑰瓣！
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

			// 3 片刚刚脱落、绕花冠缓慢公转悬浮飘散的微缩残瓣 + 灵魂青微粒！
			PartDefinition orbit = head.addOrReplaceChild("detached_orbit", CubeListBuilder.create(), PartPose.offset(0.0F, 6.5F, 0.0F));
			for (int i = 0; i < 3; i++) {
				float ang = (float) (Math.PI * 2.0 * i / 3.0);
				float rx = Mth.cos(ang) * 15.8F;
				float rz = Mth.sin(ang) * 15.8F;
				float ry = (i - 1) * 4.2F;
				addCurvedSheet2Seg(orbit, "drift_petal_" + i, 80, 0, 24, 22, 22, 0.24F, 0.22F, rx, ry, rz, 0.55F + i * 0.35F, ang, 0.42F, 0.45F);
			}

			return LayerDefinition.create(mesh, 256, 256);
		}

		@Override
		public void setupAnim(SpiritFlowerRenderState state) {
			this.resetPose();
			float t = state.animTimeSec();
			this.stemS1.zRot = -0.14F + Mth.sin(t * 1.3F) * 0.04F;
			float flameScale = 0.92F + 0.16F * Mth.sin(t * 6.5F);
			this.soulCore.yScale = flameScale;
			this.soulCore.yRot = -t * 1.1F;
			this.detachedOrbit.yRot = -t * 0.72F;
			this.detachedOrbit.y = 6.5F + Mth.sin(t * 1.9F) * 1.6F;
			this.root.y = Mth.sin(t * 1.6F) * 0.55F;
		}
	}
}

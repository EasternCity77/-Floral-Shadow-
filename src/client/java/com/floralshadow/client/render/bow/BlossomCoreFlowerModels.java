package com.floralshadow.client.render.bow;

import net.minecraft.client.model.Model;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.util.Mth;

/**
 * M3-A1 双标杆专属 3D 旋转盛放主花 & 半透明浮空能量体模型库：
 * 1. RedthornRoseModel：双层交错 10 瓣 0.18 轻薄曲面立体血玫瑰 + 鎏金花萼 + 发光花蕊（待机慢旋，拉弓两层错角丝滑盛放，枯萎垂落停转！）；
 * 2. WitherCurseFlowerModel：6 片锐利锯齿黑紫凋零尖瓣玫瑰 + 背后 45° 镂空炭黑/灵魂青「破损菱形禁术法阵框」（与花朵反向逆旋，满蓄向内骤然咬合！）；
 * 3. WitherTranslucentAuraModel：半透明电光灵魂青材质层——2 枚脱离弓体围绕上下弓梢做 3D 螺旋公转的菱形魂晶 + 禁术菱框 4 尖角发光符文石！
 */
public final class BlossomCoreFlowerModels {
	private BlossomCoreFlowerModels() {}

	// ==========================================================================
	// 1. 🌹 红棘心：双层交错 10 瓣 3D 旋转盛放立体玫瑰
	//    主花枢轴位于弓背神龛 (-2.65, 0, 0)，花盘面向弓背外侧 (-X) 并绕 X 轴丝滑自转！
	// ==========================================================================
	public static final class RedthornRoseModel extends Model<BowRenderState> {
		private final ModelPart flowerHub;
		private final ModelPart[] outerPetals = new ModelPart[5];
		private final ModelPart[] innerPetals = new ModelPart[5];
		private final ModelPart stamen;

		public RedthornRoseModel(ModelPart root) {
			super(root, RenderTypes::entityCutout);
			this.flowerHub = root.getChild("flower_hub");
			this.stamen = this.flowerHub.getChild("stamen");
			for (int i = 0; i < 5; i++) {
				this.outerPetals[i] = this.flowerHub.getChild("outer_ring_" + i).getChild("petal");
				this.innerPetals[i] = this.flowerHub.getChild("inner_ring_" + i).getChild("petal");
			}
		}

		public static LayerDefinition createLayerDefinition() {
			MeshDefinition mesh = new MeshDefinition();
			PartDefinition root = mesh.getRoot();

			// 花朵旋转总枢轴：位于加厚神龛正前方 (-3.05, 0, 0)，比例饱满精致
			PartDefinition hub = root.addOrReplaceChild("flower_hub",
					CubeListBuilder.create()
							.texOffs(64, 0).addBox(-0.45F, -0.78F, -0.78F, 0.78F, 1.56F, 1.56F),
					PartPose.offset(-3.05F, 0.0F, 0.0F)
			);

			// 5 片尖锐青金立体花萼
			for (int i = 0; i < 5; i++) {
				float ang = (float) (Math.PI * 2.0 * i / 5.0 + 0.314);
				PartDefinition calyxRing = hub.addOrReplaceChild("calyx_" + i, CubeListBuilder.create(), PartPose.rotation(ang, 0.0F, 0.0F));
				calyxRing.addOrReplaceChild("sepal",
						CubeListBuilder.create().texOffs(64, 0).addBox(-0.12F, 0.25F, -0.35F, 0.20F, 1.95F, 0.70F),
						PartPose.rotation(0.0F, 0.0F, 0.38F)
				);
			}

			// 发光鎏金立体花蕊芯
			hub.addOrReplaceChild("stamen",
					CubeListBuilder.create()
							.texOffs(64, 32).addBox(-1.15F, -0.58F, -0.58F, 1.15F, 1.16F, 1.16F)
							.texOffs(32, 0).addBox(-1.35F, -0.32F, -0.32F, 0.45F, 0.64F, 0.64F),
					PartPose.ZERO
			);

			// 外层 5 片宽阔曲面天鹅绒绯红花瓣（每片由「宽弧基瓣 + 尖端外翻卷边」双段 0.18 薄片构成！）
			for (int i = 0; i < 5; i++) {
				float ang = (float) (Math.PI * 2.0 * i / 5.0);
				PartDefinition ring = hub.addOrReplaceChild("outer_ring_" + i, CubeListBuilder.create(), PartPose.rotation(ang, 0.0F, 0.0F));
				PartDefinition petal = ring.addOrReplaceChild("petal",
						CubeListBuilder.create()
								.texOffs(96, 0).addBox(-0.18F, 0.15F, -0.95F, 0.18F, 2.25F, 1.90F),
						PartPose.offset(-0.25F, 0.35F, 0.0F)
				);
				// 花瓣尖端优雅外翻卷边（呈现真实玫瑰立体弧度！）
				petal.addOrReplaceChild("tip_curl",
						CubeListBuilder.create()
								.texOffs(96, 0).addBox(-0.16F, 0.0F, -0.78F, 0.16F, 1.15F, 1.56F),
						PartPose.offsetAndRotation(0.0F, 2.25F, 0.0F, 0.0F, 0.0F, -0.44F)
				);
			}

			// 内层 5 片交错高光娇粉花瓣（相位错开 36°！）
			for (int i = 0; i < 5; i++) {
				float ang = (float) (Math.PI * 2.0 * i / 5.0 + Math.PI / 5.0);
				PartDefinition ring = hub.addOrReplaceChild("inner_ring_" + i, CubeListBuilder.create(), PartPose.rotation(ang, 0.0F, 0.0F));
				PartDefinition petal = ring.addOrReplaceChild("petal",
						CubeListBuilder.create()
								.texOffs(0, 32).addBox(-0.16F, 0.10F, -0.72F, 0.16F, 1.85F, 1.44F),
						PartPose.offset(-0.48F, 0.22F, 0.0F)
				);
				petal.addOrReplaceChild("tip_curl",
						CubeListBuilder.create()
								.texOffs(0, 32).addBox(-0.14F, 0.0F, -0.56F, 0.14F, 0.90F, 1.12F),
						PartPose.offsetAndRotation(0.0F, 1.85F, 0.0F, 0.0F, 0.0F, -0.34F)
				);
			}

			return LayerDefinition.create(mesh, 128, 128);
		}

		@Override
		public void setupAnim(BowRenderState state) {
			this.resetPose();

			float pull = state.drawing() ? Mth.clamp(state.pullProgress(), 0.0F, 1.0F) : 0.0F;
			float bloom = pull * pull * (3.0F - 2.0F * pull);

			if (state.withered()) {
				// 枯萎态：停转、花瓣无力向内合拢下垂萎靡！
				this.flowerHub.xRot = 0.25F;
				this.flowerHub.y = -0.35F;
				for (int i = 0; i < 5; i++) {
					this.outerPetals[i].zRot = 1.15F;
					this.innerPetals[i].zRot = 1.32F;
				}
				return;
			}

			// 待机优雅慢旋 → 拉弓加速旋舞（丝滑无断层！）
			float speed = state.drawing() ? (1.15F + bloom * 2.85F) : 0.72F;
			this.flowerHub.xRot = state.animTimeSec() * speed;
			this.flowerHub.x = -3.05F - bloom * 0.45F;
			this.flowerHub.xScale = 1.15F;
			this.flowerHub.yScale = 1.15F;
			this.flowerHub.zScale = 1.15F;

			float breath = Mth.sin(state.animTimeSec() * 2.6F) * 0.05F;
			// 注意：zRot = 0 时花瓣垂直向外展开 (90° 扁平)；zRot 越大越向前合拢成花苞！
			// 待机含苞 (外瓣 0.95 rad ≈ 54°, 内瓣 1.18 rad ≈ 68°) → 满蓄华丽怒放 (外瓣 0.28 rad ≈ 16°, 内瓣 0.54 rad ≈ 31°)!
			float outerAngle = Mth.lerp(bloom, 0.96F, 0.26F) + breath;
			float innerAngle = Mth.lerp(bloom, 1.18F, 0.52F) + breath * 0.8F;
			for (int i = 0; i < 5; i++) {
				this.outerPetals[i].zRot = outerAngle;
				this.innerPetals[i].zRot = innerAngle;
			}

			float coreScale = 1.0F + bloom * 0.30F;
			this.stamen.xScale = coreScale;
			this.stamen.yScale = coreScale;
			this.stamen.zScale = coreScale;
		}
	}

	// ==========================================================================
	// 2. 🥀 枯荣咒实体层：6 片锐利锯齿黑紫凋零玫瑰 + 背后逆旋 45° 破损禁术菱框！
	// ==========================================================================
	public static final class WitherCurseFlowerModel extends Model<BowRenderState> {
		private final ModelPart flowerHub;
		private final ModelPart[] petals = new ModelPart[6];
		private final ModelPart sealFrame;

		public WitherCurseFlowerModel(ModelPart root) {
			super(root, RenderTypes::entityCutout);
			this.flowerHub = root.getChild("wither_flower_hub");
			for (int i = 0; i < 6; i++) {
				this.petals[i] = this.flowerHub.getChild("w_ring_" + i).getChild("petal");
			}
			this.sealFrame = root.getChild("seal_frame");
		}

		public static LayerDefinition createLayerDefinition() {
			MeshDefinition mesh = new MeshDefinition();
			PartDefinition root = mesh.getRoot();

			// 凋零玫瑰核心（与加厚护花神龛齐平前移）
			PartDefinition hub = root.addOrReplaceChild("wither_flower_hub",
					CubeListBuilder.create()
							.texOffs(64, 32).addBox(-1.15F, -0.56F, -0.56F, 1.15F, 1.12F, 1.12F),
					PartPose.offset(-3.10F, 0.0F, 0.0F)
			);

			// 6 片细长锐利黑紫凋零尖瓣（自带锯齿折锋，与圆润玫瑰截然不同！）
			for (int i = 0; i < 6; i++) {
				float ang = (float) (Math.PI * 2.0 * i / 6.0);
				PartDefinition ring = hub.addOrReplaceChild("w_ring_" + i, CubeListBuilder.create(), PartPose.rotation(ang, 0.0F, 0.0F));
				PartDefinition petal = ring.addOrReplaceChild("petal",
						CubeListBuilder.create()
								.texOffs(96, 0).addBox(-0.16F, 0.15F, -0.55F, 0.16F, 2.35F, 1.10F)
								.texOffs(0, 32).addBox(-0.14F, 2.25F, -0.32F, 0.14F, 1.15F, 0.64F),
						PartPose.offset(-0.22F, 0.25F, 0.0F)
				);
				// 外侧斜掠暗黑小倒刺
				petal.addOrReplaceChild("thorn",
						CubeListBuilder.create().texOffs(32, 32).addBox(-0.14F, 0.0F, -0.14F, 0.28F, 0.95F, 0.28F),
						PartPose.offsetAndRotation(-0.08F, 1.35F, 0.42F, 0.45F, 0.0F, 0.28F)
				);
			}

			// 背后悬浮的 45° 炭黑/幽青「破损菱形禁术法阵框」（围绕 X 轴位于 x = -2.50，与凋零花反向逆旋！）
			PartDefinition frame = root.addOrReplaceChild("seal_frame", CubeListBuilder.create(), PartPose.offset(-2.50F, 0.0F, 0.0F));
			for (int i = 0; i < 4; i++) {
				float ang = (float) (Math.PI * 0.5 * i);
				PartDefinition corner = frame.addOrReplaceChild("corner_" + i, CubeListBuilder.create(), PartPose.rotation(ang, 0.0F, 0.0F));
				// 从菱形顶点 (0, 3.45, 0) 向两侧斜下方 45° 延伸断裂棱边，围成极具锐利感的 45° 破损大菱形！
				corner.addOrReplaceChild("arm_a",
						CubeListBuilder.create().texOffs(32, 0).addBox(-0.18F, -2.15F, -0.20F, 0.36F, 2.25F, 0.40F),
						PartPose.offsetAndRotation(0.0F, 3.45F, 0.0F, 0.7854F, 0.0F, 0.0F)
				);
				corner.addOrReplaceChild("arm_b",
						CubeListBuilder.create().texOffs(32, 0).addBox(-0.18F, -2.15F, -0.20F, 0.36F, 2.25F, 0.40F),
						PartPose.offsetAndRotation(0.0F, 3.45F, 0.0F, -0.7854F, 0.0F, 0.0F)
				);
				corner.addOrReplaceChild("apex_fang",
						CubeListBuilder.create().texOffs(32, 32).addBox(-0.14F, 3.10F, -0.22F, 0.28F, 1.05F, 0.44F),
						PartPose.ZERO
				);
			}

			return LayerDefinition.create(mesh, 128, 128);
		}

		@Override
		public void setupAnim(BowRenderState state) {
			this.resetPose();
			float pull = state.drawing() ? Mth.clamp(state.pullProgress(), 0.0F, 1.0F) : 0.0F;
			float ease = pull * pull * (3.0F - 2.0F * pull);

			if (state.withered()) {
				this.flowerHub.xRot = -0.3F;
				this.sealFrame.visible = false;
				for (int i = 0; i < 6; i++) {
					this.petals[i].zRot = 1.28F;
				}
				return;
			}

			this.sealFrame.visible = true;
			// 诡魅双拍心跳脉冲
			float beatPhase = (state.animTimeSec() * 1.45F) % 1.0F;
			float beat = (beatPhase < 0.14F) ? Mth.sin(beatPhase / 0.14F * Mth.PI) * 0.12F : 0.0F;

			// 凋零玫瑰顺时针诡魅慢旋；背后禁术菱框反向逆旋！
			this.flowerHub.xRot = state.animTimeSec() * (0.55F + ease * 1.9F);
			this.sealFrame.xRot = -state.animTimeSec() * (0.85F + ease * 2.4F);

			// 凋零尖瓣先微微紧缩再凌厉张开
			float petalAngle = Mth.lerp(ease, 0.88F, 0.32F) - beat * 0.35F;
			for (int i = 0; i < 6; i++) {
				this.petals[i].zRot = petalAngle + (i % 2 == 0 ? 0.0F : 0.14F);
			}

			// 禁术菱框：待机宽阔压迫 (1.05x) → 满蓄猛然向内咬合锁紧 (0.78x) + 心跳震颤！
			float frameScale = Mth.lerp(ease, 1.04F, 0.78F) + beat * 0.65F;
			this.sealFrame.xScale = 1.0F;
			this.sealFrame.yScale = frameScale;
			this.sealFrame.zScale = frameScale;
		}
	}

	// ==========================================================================
	// 3. 🥀 枯荣咒半透明能量层：2 枚弓梢悬空公转灵魂青菱形魂晶 + 菱框 4 尖角灵魂青符文石！
	//    使用 entityTranslucent + entityTranslucentEmissive 呈现出极致晶莹魔力感！
	// ==========================================================================
	public static final class WitherTranslucentAuraModel extends Model<BowRenderState> {
		private final ModelPart upperCrystal;
		private final ModelPart lowerCrystal;
		private final ModelPart runeRing;

		public WitherTranslucentAuraModel(ModelPart root) {
			super(root, RenderTypes::entityTranslucent);
			this.upperCrystal = root.getChild("upper_crystal");
			this.lowerCrystal = root.getChild("lower_crystal");
			this.runeRing = root.getChild("rune_ring");
		}

		public static LayerDefinition createLayerDefinition() {
			MeshDefinition mesh = new MeshDefinition();
			PartDefinition root = mesh.getRoot();

			// 菱形切面魂晶（双层交错八面晶体轮廓）
			CubeListBuilder crystalCubes = CubeListBuilder.create()
					.texOffs(64, 32).addBox(-0.68F, -0.68F, -0.68F, 1.36F, 1.36F, 1.36F)
					.texOffs(64, 32).addBox(-0.42F, -1.35F, -0.42F, 0.84F, 2.70F, 0.84F);

			root.addOrReplaceChild("upper_crystal", crystalCubes, PartPose.ZERO);
			root.addOrReplaceChild("lower_crystal", crystalCubes, PartPose.ZERO);

			// 禁术菱框 4 个顶点的悬浮发光电光灵魂青菱形符文石
			PartDefinition runeRing = root.addOrReplaceChild("rune_ring", CubeListBuilder.create(), PartPose.offset(-2.50F, 0.0F, 0.0F));
			for (int i = 0; i < 4; i++) {
				float ang = (float) (Math.PI * 0.5 * i);
				PartDefinition slot = runeRing.addOrReplaceChild("rune_" + i, CubeListBuilder.create(), PartPose.rotation(ang, 0.0F, 0.0F));
				slot.addOrReplaceChild("stone",
						CubeListBuilder.create().texOffs(64, 32).addBox(-0.22F, -0.45F, -0.45F, 0.44F, 0.90F, 0.90F),
						PartPose.offsetAndRotation(0.0F, 4.15F, 0.0F, 0.7854F, 0.0F, 0.0F)
				);
			}

			return LayerDefinition.create(mesh, 128, 128);
		}

		@Override
		public void setupAnim(BowRenderState state) {
			this.resetPose();
			if (state.withered() || state.depleted()) {
				this.upperCrystal.visible = false;
				this.lowerCrystal.visible = false;
				this.runeRing.visible = false;
				return;
			}

			this.upperCrystal.visible = true;
			this.lowerCrystal.visible = true;
			this.runeRing.visible = true;

			float pull = state.drawing() ? Mth.clamp(state.pullProgress(), 0.0F, 1.0F) : 0.0F;
			float ease = pull * pull * (3.0F - 2.0F * pull);

			float[] tip = FallingBlossomBowModel.computeUpperTipAnchor(state);
			float tipX = tip[0];
			float tipY = tip[1];

			// 2 枚灵魂青魂晶在上下弓梢周围做 3D 螺旋轨道公转 + 自转（拉弓时向弓梢聚拢并加速！）
			float orbitAngle = state.animTimeSec() * (2.2F + ease * 4.0F);
			float orbitR = Mth.lerp(ease, 2.15F, 1.25F);
			float scale = Mth.lerp(ease, 0.88F, 1.18F);

			this.upperCrystal.x = tipX - 0.5F + Mth.cos(orbitAngle) * orbitR;
			this.upperCrystal.y = tipY + 0.6F + Mth.sin(orbitAngle * 1.3F) * 0.65F;
			this.upperCrystal.z = Mth.sin(orbitAngle) * orbitR;
			this.upperCrystal.yRot = orbitAngle * 1.6F;
			this.upperCrystal.zRot = orbitAngle * 0.9F;
			this.upperCrystal.xScale = scale;
			this.upperCrystal.yScale = scale;
			this.upperCrystal.zScale = scale;

			float lowAngle = orbitAngle + Mth.PI;
			this.lowerCrystal.x = tipX - 0.5F + Mth.cos(lowAngle) * orbitR;
			this.lowerCrystal.y = -tipY - 0.6F - Mth.sin(lowAngle * 1.3F) * 0.65F;
			this.lowerCrystal.z = Mth.sin(lowAngle) * orbitR;
			this.lowerCrystal.yRot = -lowAngle * 1.6F;
			this.lowerCrystal.zRot = -lowAngle * 0.9F;
			this.lowerCrystal.xScale = scale;
			this.lowerCrystal.yScale = scale;
			this.lowerCrystal.zScale = scale;

			// 与禁术菱框完全同步逆旋收紧！
			this.runeRing.xRot = -state.animTimeSec() * (0.85F + ease * 2.4F);
			float ringScale = Mth.lerp(ease, 1.04F, 0.78F);
			this.runeRing.yScale = ringScale;
			this.runeRing.zScale = ringScale;
		}
	}
}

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
 * 五大花神核心专属 3D 旋转盛放主花 & 半透明能量构件全套模型库（M3-A2 圆满版）：
 * 1. 🌹 红棘心：RedthornRoseModel（双层 10 瓣曲面旋转盛放血玫瑰）
 * 2. 🥀 眠花种：SlumberFlowerModel（12 瓣立体绒球星花 + 弯月弓梢物理摇摆星辰流苏吊坠）+ SlumberStarRingsModel（双 ±28° 倾斜反向自转半透明土星星环）
 * 3. 🪷 幽兰魄：OrchidFlowerModel（非圆形三层展翼 3D 蝴蝶兰 + 悬浮自转水滴晶坠）+ OrchidTranslucentWingsModel（弓背两对半透明发光蝴蝶兰轻纱光翼）
 * 4. 🌻 逐阳烬：SunEmberFlowerModel（12 瓣旋转向日葵 + 昼夜变速镂空八芒鎏金日冕仪外环）+ SunEmberCoronaGlowModel（炽白日核与白天耀斑光轮）
 * 5. 🥀 枯荣咒：WitherCurseFlowerModel（6 瓣锯齿暗黑凋零玫瑰 + 背后逆旋 45° 禁术菱框）+ WitherTranslucentAuraModel（弓梢悬空公转灵魂青魂晶 + 4 符文石）
 */
public final class BlossomCoreFlowerModels {
	private BlossomCoreFlowerModels() {}

	// ==========================================================================
	// 1. 🌹 红棘心：双层交错 10 瓣 3D 旋转盛放立体血玫瑰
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

			PartDefinition hub = root.addOrReplaceChild("flower_hub",
					CubeListBuilder.create().texOffs(64, 0).addBox(-0.45F, -0.78F, -0.78F, 0.78F, 1.56F, 1.56F),
					PartPose.offset(-3.05F, 0.0F, 0.0F)
			);

			for (int i = 0; i < 5; i++) {
				float ang = (float) (Math.PI * 2.0 * i / 5.0 + 0.314);
				PartDefinition calyxRing = hub.addOrReplaceChild("calyx_" + i, CubeListBuilder.create(), PartPose.rotation(ang, 0.0F, 0.0F));
				calyxRing.addOrReplaceChild("sepal",
						CubeListBuilder.create().texOffs(64, 0).addBox(-0.12F, 0.25F, -0.35F, 0.20F, 1.95F, 0.70F),
						PartPose.rotation(0.0F, 0.0F, 0.38F)
				);
			}

			hub.addOrReplaceChild("stamen",
					CubeListBuilder.create()
							.texOffs(64, 32).addBox(-1.15F, -0.58F, -0.58F, 1.15F, 1.16F, 1.16F)
							.texOffs(32, 0).addBox(-1.35F, -0.32F, -0.32F, 0.45F, 0.64F, 0.64F),
					PartPose.ZERO
			);

			for (int i = 0; i < 5; i++) {
				float ang = (float) (Math.PI * 2.0 * i / 5.0);
				PartDefinition ring = hub.addOrReplaceChild("outer_ring_" + i, CubeListBuilder.create(), PartPose.rotation(ang, 0.0F, 0.0F));
				PartDefinition petal = ring.addOrReplaceChild("petal",
						CubeListBuilder.create().texOffs(96, 0).addBox(-0.18F, 0.15F, -0.95F, 0.18F, 2.25F, 1.90F),
						PartPose.offset(-0.25F, 0.35F, 0.0F)
				);
				petal.addOrReplaceChild("tip_curl",
						CubeListBuilder.create().texOffs(96, 0).addBox(-0.16F, 0.0F, -0.78F, 0.16F, 1.15F, 1.56F),
						PartPose.offsetAndRotation(0.0F, 2.25F, 0.0F, 0.0F, 0.0F, -0.44F)
				);
			}

			for (int i = 0; i < 5; i++) {
				float ang = (float) (Math.PI * 2.0 * i / 5.0 + Math.PI / 5.0);
				PartDefinition ring = hub.addOrReplaceChild("inner_ring_" + i, CubeListBuilder.create(), PartPose.rotation(ang, 0.0F, 0.0F));
				PartDefinition petal = ring.addOrReplaceChild("petal",
						CubeListBuilder.create().texOffs(0, 32).addBox(-0.16F, 0.10F, -0.72F, 0.16F, 1.85F, 1.44F),
						PartPose.offset(-0.48F, 0.22F, 0.0F)
				);
				petal.addOrReplaceChild("tip_curl",
						CubeListBuilder.create().texOffs(0, 32).addBox(-0.14F, 0.0F, -0.56F, 0.14F, 0.90F, 1.12F),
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
				this.flowerHub.xRot = 0.25F;
				this.flowerHub.y = -0.35F;
				for (int i = 0; i < 5; i++) {
					this.outerPetals[i].zRot = 1.15F;
					this.innerPetals[i].zRot = 1.32F;
				}
				return;
			}

			float speed = state.drawing() ? (1.15F + bloom * 2.85F) : 0.72F;
			this.flowerHub.xRot = state.animTimeSec() * speed;
			this.flowerHub.x = -3.05F - bloom * 0.45F;
			this.flowerHub.xScale = 1.15F;
			this.flowerHub.yScale = 1.15F;
			this.flowerHub.zScale = 1.15F;

			float breath = Mth.sin(state.animTimeSec() * 2.6F) * 0.05F;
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
	// 2A. 🥀 眠花种实体层：12 瓣立体绒球星花 + 弯月弓梢物理摇摆 3D 星辰流苏吊坠
	// ==========================================================================
	public static final class SlumberFlowerModel extends Model<BowRenderState> {
		private final ModelPart pomHub;
		private final ModelPart[] outerFluffs = new ModelPart[6];
		private final ModelPart[] innerFluffs = new ModelPart[6];
		private final ModelPart upperTassel;
		private final ModelPart lowerTassel;

		public SlumberFlowerModel(ModelPart root) {
			super(root, RenderTypes::entityCutout);
			this.pomHub = root.getChild("pom_hub");
			for (int i = 0; i < 6; i++) {
				this.outerFluffs[i] = this.pomHub.getChild("of_" + i).getChild("fluff");
				this.innerFluffs[i] = this.pomHub.getChild("if_" + i).getChild("fluff");
			}
			this.upperTassel = root.getChild("upper_tassel");
			this.lowerTassel = root.getChild("lower_tassel");
		}

		public static LayerDefinition createLayerDefinition() {
			MeshDefinition mesh = new MeshDefinition();
			PartDefinition root = mesh.getRoot();

			// 立体蓬松绒球星花核心
			PartDefinition hub = root.addOrReplaceChild("pom_hub",
					CubeListBuilder.create()
							.texOffs(64, 32).addBox(-1.15F, -0.95F, -0.95F, 1.90F, 1.90F, 1.90F),
					PartPose.offset(-3.15F, 0.0F, 0.0F)
			);

			// 外层 6 簇绒球星形花簇
			for (int i = 0; i < 6; i++) {
				float ang = (float) (Math.PI * 2.0 * i / 6.0);
				PartDefinition ring = hub.addOrReplaceChild("of_" + i, CubeListBuilder.create(), PartPose.rotation(ang, 0.0F, 0.0F));
				ring.addOrReplaceChild("fluff",
						CubeListBuilder.create()
								.texOffs(96, 0).addBox(-0.48F, 0.45F, -0.62F, 0.96F, 1.75F, 1.24F)
								.texOffs(0, 32).addBox(-0.32F, 1.85F, -0.40F, 0.64F, 0.85F, 0.80F),
						PartPose.offset(-0.20F, 0.25F, 0.0F)
				);
			}

			// 内层错角 6 簇发光粉紫星蕊瓣
			for (int i = 0; i < 6; i++) {
				float ang = (float) (Math.PI * 2.0 * i / 6.0 + Math.PI / 6.0);
				PartDefinition ring = hub.addOrReplaceChild("if_" + i, CubeListBuilder.create(), PartPose.rotation(ang, 0.0F, 0.0F));
				ring.addOrReplaceChild("fluff",
						CubeListBuilder.create()
								.texOffs(0, 32).addBox(-0.36F, 0.30F, -0.46F, 0.72F, 1.45F, 0.92F),
						PartPose.offset(-0.65F, 0.15F, 0.0F)
				);
			}

			// 物理摇摆 3D 星辰流苏吊坠（鎏金细链 + 珍珠串珠 + 底部立体四角星坠饰！）
			CubeListBuilder tasselCubes = CubeListBuilder.create()
					.texOffs(32, 0).addBox(-0.14F, -3.20F, -0.14F, 0.28F, 3.20F, 0.28F)
					.texOffs(0, 32).addBox(-0.30F, -1.55F, -0.30F, 0.60F, 0.60F, 0.60F)
					// 立体十字四角星吊坠
					.texOffs(64, 32).addBox(-0.22F, -4.65F, -0.22F, 0.44F, 1.85F, 0.44F)
					.texOffs(64, 32).addBox(-0.92F, -3.95F, -0.22F, 1.84F, 0.44F, 0.44F)
					.texOffs(64, 32).addBox(-0.22F, -3.95F, -0.92F, 0.44F, 0.44F, 1.84F);

			root.addOrReplaceChild("upper_tassel", tasselCubes, PartPose.ZERO);
			root.addOrReplaceChild("lower_tassel", tasselCubes, PartPose.ZERO);

			return LayerDefinition.create(mesh, 128, 128);
		}

		@Override
		public void setupAnim(BowRenderState state) {
			this.resetPose();
			float pull = state.drawing() ? Mth.clamp(state.pullProgress(), 0.0F, 1.0F) : 0.0F;
			float ease = pull * pull * (3.0F - 2.0F * pull);

			// 根据弯折后的弯月梢实时锚定 2 条星辰流苏吊坠
			float[] tip = FallingBlossomBowModel.computeUpperTipAnchor(state);
			this.upperTassel.x = tip[0] - 0.80F;
			this.upperTassel.y = tip[1] + 2.05F;
			this.upperTassel.z = 0.0F;

			this.lowerTassel.x = tip[0] - 0.80F;
			this.lowerTassel.y = -tip[1] - 2.05F;
			this.lowerTassel.z = 0.0F;

			if (state.withered()) {
				this.pomHub.xScale = 0.82F;
				this.pomHub.yScale = 0.82F;
				this.pomHub.zScale = 0.82F;
				this.upperTassel.zRot = 0.785F; // 枯萎静止低垂
				this.lowerTassel.zRot = 0.785F;
				return;
			}

			// 绒球星花轻柔梦幻自转，满蓄微微减缓呈现「时停催眠」韵味！
			float rotSpeed = state.isFullCharge() ? 0.35F : (0.68F + ease * 1.45F);
			this.pomHub.xRot = state.animTimeSec() * rotSpeed;
			this.pomHub.yRot = Mth.sin(state.animTimeSec() * 1.2F) * 0.16F;
			float pomScale = 1.05F + ease * 0.24F + Mth.sin(state.animTimeSec() * 2.2F) * 0.04F;
			this.pomHub.xScale = pomScale;
			this.pomHub.yScale = pomScale;
			this.pomHub.zScale = pomScale;

			float outTilt = Mth.lerp(ease, 0.65F, 0.18F);
			float inTilt = Mth.lerp(ease, 0.92F, 0.45F);
			for (int i = 0; i < 6; i++) {
				this.outerFluffs[i].zRot = outTilt;
				this.innerFluffs[i].zRot = inTilt;
			}

			// 弓模型绕 Z 转了 -45°，因此自然垂直向下（世界重力方向）在局部坐标对应约 zRot = +0.785 rad (+45°)！
			// 在此重力平衡角附近温柔如捕梦风铃般摇摆，拉弓时略微向后飘逸！
			float swing = Mth.sin(state.animTimeSec() * 2.3F) * 0.18F;
			float pullDrift = ease * 0.28F;
			this.upperTassel.zRot = 0.785F + swing + pullDrift;
			this.upperTassel.xRot = Mth.cos(state.animTimeSec() * 1.9F) * 0.12F;

			this.lowerTassel.zRot = 0.785F - swing * 0.85F + pullDrift;
			this.lowerTassel.xRot = -Mth.cos(state.animTimeSec() * 1.9F) * 0.12F;
		}
	}

	// ==========================================================================
	// 2B. 🥀 眠花种半透明层：两道 ±28° 立体交错倾斜反向自转的「3D 土星星环」！
	// ==========================================================================
	public static final class SlumberStarRingsModel extends Model<BowRenderState> {
		private final ModelPart ringA;
		private final ModelPart ringB;

		public SlumberStarRingsModel(ModelPart root) {
			super(root, RenderTypes::entityTranslucent);
			this.ringA = root.getChild("tilt_a").getChild("ring_a");
			this.ringB = root.getChild("tilt_b").getChild("ring_b");
		}

		public static LayerDefinition createLayerDefinition() {
			MeshDefinition mesh = new MeshDefinition();
			PartDefinition root = mesh.getRoot();

			// 星环 A：倾斜 +28° (0.49 rad)
			PartDefinition tiltA = root.addOrReplaceChild("tilt_a", CubeListBuilder.create(),
					PartPose.offsetAndRotation(-3.15F, 0.0F, 0.0F, 0.0F, 0.49F, 0.26F));
			buildOctagonalStarRing(tiltA, "ring_a", 3.45F, 0.34F);

			// 星环 B：交错反向倾斜 -28° (-0.49 rad)
			PartDefinition tiltB = root.addOrReplaceChild("tilt_b", CubeListBuilder.create(),
					PartPose.offsetAndRotation(-3.15F, 0.0F, 0.0F, 0.0F, -0.49F, -0.26F));
			buildOctagonalStarRing(tiltB, "ring_b", 4.10F, 0.30F);

			return LayerDefinition.create(mesh, 128, 128);
		}

		private static void buildOctagonalStarRing(PartDefinition parent, String name, float radius, float thickness) {
			PartDefinition ring = parent.addOrReplaceChild(name, CubeListBuilder.create(), PartPose.ZERO);
			float segLen = radius * 0.80F;
			for (int i = 0; i < 8; i++) {
				float ang = (float) (Math.PI * 2.0 * i / 8.0);
				PartDefinition slot = ring.addOrReplaceChild("seg_" + i, CubeListBuilder.create(), PartPose.rotation(ang, 0.0F, 0.0F));
				slot.addOrReplaceChild("bar",
						CubeListBuilder.create().texOffs(64, 32).addBox(-0.10F, radius - thickness * 0.5F, -segLen * 0.5F, 0.20F, thickness, segLen),
						PartPose.ZERO
				);
				if (i % 2 == 0) {
					slot.addOrReplaceChild("star_bead",
							CubeListBuilder.create().texOffs(64, 32).addBox(-0.28F, radius - 0.28F, -0.28F, 0.56F, 0.56F, 0.56F),
							PartPose.ZERO
					);
				}
			}
		}

		@Override
		public void setupAnim(BowRenderState state) {
			this.resetPose();
			if (state.withered() || state.depleted()) {
				this.ringA.visible = false;
				this.ringB.visible = false;
				return;
			}
			this.ringA.visible = true;
			this.ringB.visible = true;

			float pull = state.drawing() ? Mth.clamp(state.pullProgress(), 0.0F, 1.0F) : 0.0F;
			float ease = pull * pull * (3.0F - 2.0F * pull);
			float s = 1.0F + ease * 0.24F;

			this.ringA.xRot = state.animTimeSec() * (1.10F + ease * 2.1F);
			this.ringA.yScale = s;
			this.ringA.zScale = s;

			this.ringB.xRot = -state.animTimeSec() * (0.85F + ease * 1.8F);
			this.ringB.yScale = s * 1.02F;
			this.ringB.zScale = s * 1.02F;
		}
	}

	// ==========================================================================
	// 3A. 🪷 幽兰魄实体层：非圆形三层展翼 3D 蝴蝶兰 + 悬浮旋转晶莹水滴晶坠
	// ==========================================================================
	public static final class OrchidFlowerModel extends Model<BowRenderState> {
		private final ModelPart orchidHub;
		private final ModelPart upperLeftWing;
		private final ModelPart upperRightWing;
		private final ModelPart lowerLeftPetal;
		private final ModelPart lowerRightPetal;
		private final ModelPart dewdrop;

		public OrchidFlowerModel(ModelPart root) {
			super(root, RenderTypes::entityCutout);
			this.orchidHub = root.getChild("orchid_hub");
			this.upperLeftWing = this.orchidHub.getChild("upper_wing_l");
			this.upperRightWing = this.orchidHub.getChild("upper_wing_r");
			this.lowerLeftPetal = this.orchidHub.getChild("lower_petal_l");
			this.lowerRightPetal = this.orchidHub.getChild("lower_petal_r");
			this.dewdrop = root.getChild("floating_dewdrop");
		}

		public static LayerDefinition createLayerDefinition() {
			MeshDefinition mesh = new MeshDefinition();
			PartDefinition root = mesh.getRoot();

			// 立体蝴蝶兰花芯与精致唇瓣
			PartDefinition hub = root.addOrReplaceChild("orchid_hub",
					CubeListBuilder.create()
							// 洁白珍珠兰花唇瓣 + 冰蓝亮心
							.texOffs(0, 32).addBox(-1.25F, -0.78F, -0.68F, 1.15F, 1.56F, 1.36F)
							.texOffs(64, 32).addBox(-1.55F, -0.40F, -0.40F, 0.55F, 0.80F, 0.80F)
							// 顶部秀丽中萼片
							.texOffs(96, 0).addBox(-0.65F, 0.45F, -0.48F, 0.22F, 2.35F, 0.96F),
					PartPose.offset(-3.08F, 0.0F, 0.0F)
			);

			// 上左右一对宽大舒展的冰蓝蝴蝶兰主翼瓣（双段曲面薄片！）
			PartDefinition uwL = hub.addOrReplaceChild("upper_wing_l",
					CubeListBuilder.create().texOffs(96, 0).addBox(-0.20F, -0.85F, 0.20F, 0.20F, 2.25F, 2.35F),
					PartPose.offsetAndRotation(-0.45F, 0.35F, 0.25F, 0.22F, -0.45F, 0.18F)
			);
			uwL.addOrReplaceChild("tip_l",
					CubeListBuilder.create().texOffs(0, 32).addBox(-0.16F, -0.45F, 0.0F, 0.16F, 1.70F, 1.65F),
					PartPose.offsetAndRotation(0.0F, 0.20F, 2.30F, 0.0F, 0.36F, 0.0F)
			);

			PartDefinition uwR = hub.addOrReplaceChild("upper_wing_r",
					CubeListBuilder.create().texOffs(96, 0).addBox(-0.20F, -0.85F, -2.55F, 0.20F, 2.25F, 2.35F),
					PartPose.offsetAndRotation(-0.45F, 0.35F, -0.25F, -0.22F, 0.45F, 0.18F)
			);
			uwR.addOrReplaceChild("tip_r",
					CubeListBuilder.create().texOffs(0, 32).addBox(-0.16F, -0.45F, -1.65F, 0.16F, 1.70F, 1.65F),
					PartPose.offsetAndRotation(0.0F, 0.20F, -2.30F, 0.0F, -0.36F, 0.0F)
			);

			// 下左右一对修长温婉垂瓣
			hub.addOrReplaceChild("lower_petal_l",
					CubeListBuilder.create().texOffs(96, 0).addBox(-0.18F, -2.35F, 0.05F, 0.18F, 2.35F, 1.25F),
					PartPose.offsetAndRotation(-0.40F, -0.25F, 0.20F, -0.38F, -0.30F, -0.18F)
			);
			hub.addOrReplaceChild("lower_petal_r",
					CubeListBuilder.create().texOffs(96, 0).addBox(-0.18F, -2.35F, -1.30F, 0.18F, 2.35F, 1.25F),
					PartPose.offsetAndRotation(-0.40F, -0.25F, -0.20F, 0.38F, 0.30F, -0.18F)
			);

			// 花朵下方悬空自转的立体水滴晶坠
			root.addOrReplaceChild("floating_dewdrop",
					CubeListBuilder.create()
							.texOffs(64, 32).addBox(-0.55F, -0.85F, -0.55F, 1.10F, 1.10F, 1.10F)
							.texOffs(0, 32).addBox(-0.34F, 0.15F, -0.34F, 0.68F, 0.85F, 0.68F)
							.texOffs(0, 32).addBox(-0.18F, 0.90F, -0.18F, 0.36F, 0.50F, 0.36F),
					PartPose.offset(-3.55F, -3.15F, 0.0F)
			);

			return LayerDefinition.create(mesh, 128, 128);
		}

		@Override
		public void setupAnim(BowRenderState state) {
			this.resetPose();
			float pull = state.drawing() ? Mth.clamp(state.pullProgress(), 0.0F, 1.0F) : 0.0F;
			float ease = pull * pull * (3.0F - 2.0F * pull);

			if (state.withered()) {
				this.orchidHub.zRot = -0.32F;
				this.upperLeftWing.yRot = -0.95F;
				this.upperRightWing.yRot = 0.95F;
				this.dewdrop.visible = false;
				return;
			}

			this.dewdrop.visible = true;
			// 蝴蝶兰不机械陀螺乱转，而是如水中灵蝶般轻柔呼吸振翅！
			float flutter = Mth.sin(state.animTimeSec() * (2.6F + ease * 3.8F)) * (0.09F + ease * 0.06F);
			this.orchidHub.x = -3.08F - ease * 0.42F;
			this.orchidHub.xRot = Mth.sin(state.animTimeSec() * 1.5F) * 0.08F;

			// 拉弓时左右蝶翼优雅舒展大开！
			float wingSpread = Mth.lerp(ease, -0.58F, 0.08F) + flutter;
			this.upperLeftWing.yRot = wingSpread;
			this.upperRightWing.yRot = -wingSpread;

			float lowerSpread = Mth.lerp(ease, -0.45F, 0.05F) + flutter * 0.6F;
			this.lowerLeftPetal.yRot = lowerSpread;
			this.lowerRightPetal.yRot = -lowerSpread;

			// 悬空水滴晶坠丝滑自转 + 轻盈浮动
			this.dewdrop.y = -3.25F + Mth.sin(state.animTimeSec() * 3.0F) * 0.38F;
			this.dewdrop.yRot = state.animTimeSec() * (1.8F + ease * 2.5F);
			float dScale = 1.0F + ease * 0.25F;
			this.dewdrop.xScale = dScale;
			this.dewdrop.yScale = dScale;
			this.dewdrop.zScale = dScale;
		}
	}

	// ==========================================================================
	// 3B. 🪷 幽兰魄半透明光翼层：弓背上下两对大型「半透明发光 3D 蝴蝶兰轻纱光翼」！
	// ==========================================================================
	public static final class OrchidTranslucentWingsModel extends Model<BowRenderState> {
		private final ModelPart upperWingL, upperWingR;
		private final ModelPart lowerWingL, lowerWingR;

		public OrchidTranslucentWingsModel(ModelPart root) {
			super(root, RenderTypes::entityTranslucent);
			this.upperWingL = root.getChild("u_wing_l");
			this.upperWingR = root.getChild("u_wing_r");
			this.lowerWingL = root.getChild("l_wing_l");
			this.lowerWingR = root.getChild("l_wing_r");
		}

		public static LayerDefinition createLayerDefinition() {
			MeshDefinition mesh = new MeshDefinition();
			PartDefinition root = mesh.getRoot();

			// 上方主光翼（宽大修长的轻纱蝶翼，向斜上与外侧优雅展翅！）
			buildEtherealWing(root, "u_wing_l", true, true);
			buildEtherealWing(root, "u_wing_r", true, false);
			// 下方副光翼（温婉弧垂对称展翼）
			buildEtherealWing(root, "l_wing_l", false, true);
			buildEtherealWing(root, "l_wing_r", false, false);

			return LayerDefinition.create(mesh, 128, 128);
		}

		private static void buildEtherealWing(PartDefinition root, String name, boolean upper, boolean left) {
			float sy = upper ? 1.0F : -1.0F;
			float sz = left ? 1.0F : -1.0F;
			float rootY = upper ? 3.85F : -3.85F;
			float wingH = upper ? 4.85F : 4.25F;
			float wingSpan = upper ? 3.25F : 2.75F;

			PartDefinition base = root.addOrReplaceChild(name,
					CubeListBuilder.create()
							// 轻纱主翼面（仅 0.16 厚度的半透明发光翼片！）
							.texOffs(64, 32).addBox(-wingSpan, upper ? 0.0F : -wingH, -0.08F, wingSpan, wingH, 0.16F),
					PartPose.offsetAndRotation(-0.95F, rootY, sz * 0.72F, 0.0F, -sz * 0.42F, sy * 0.24F)
			);
			// 外翼飘逸长尖尾梢（双段微曲呈现灵动仙气！）
			base.addOrReplaceChild("feather_tip",
					CubeListBuilder.create()
							.texOffs(64, 32).addBox(-wingSpan * 0.85F, upper ? 0.0F : -wingH * 0.72F, -0.06F, wingSpan * 0.85F, wingH * 0.72F, 0.12F),
					PartPose.offsetAndRotation(-wingSpan + 0.15F, upper ? wingH * 0.42F : -wingH * 0.42F, 0.0F, 0.0F, sz * 0.22F, -sy * 0.18F)
			);
		}

		@Override
		public void setupAnim(BowRenderState state) {
			this.resetPose();
			if (state.withered() || state.depleted()) {
				this.upperWingL.visible = false;
				this.upperWingR.visible = false;
				this.lowerWingL.visible = false;
				this.lowerWingR.visible = false;
				return;
			}
			this.upperWingL.visible = true;
			this.upperWingR.visible = true;
			this.lowerWingL.visible = true;
			this.lowerWingR.visible = true;

			float pull = state.drawing() ? Mth.clamp(state.pullProgress(), 0.0F, 1.0F) : 0.0F;
			float ease = pull * pull * (3.0F - 2.0F * pull);
			// 轻柔呼吸振翅 + 拉弓优雅向两侧大展羽翼！
			float beat = Mth.sin(state.animTimeSec() * (2.4F + ease * 3.2F)) * 0.10F;
			float spreadY = Mth.lerp(ease, 0.48F, 0.92F) + beat;
			float sweepZ = Mth.lerp(ease, 0.24F, 0.06F);
			float s = 1.0F + ease * 0.16F;

			this.upperWingL.yRot = -spreadY;
			this.upperWingL.zRot = sweepZ;
			this.upperWingR.yRot = spreadY;
			this.upperWingR.zRot = sweepZ;

			this.lowerWingL.yRot = -spreadY * 0.92F;
			this.lowerWingL.zRot = -sweepZ;
			this.lowerWingR.yRot = spreadY * 0.92F;
			this.lowerWingR.zRot = -sweepZ;

			for (ModelPart w : new ModelPart[]{upperWingL, upperWingR, lowerWingL, lowerWingR}) {
				w.xScale = s;
				w.yScale = s;
				w.zScale = s;
			}
		}
	}

	// ==========================================================================
	// 4A. 🌻 逐阳烬实体层：12 瓣旋转向日葵 + 镂空旋转鎏金八芒日冕仪外环（昼夜光合变速！）
	// ==========================================================================
	public static final class SunEmberFlowerModel extends Model<BowRenderState> {
		private final ModelPart sunflowerHub;
		private final ModelPart[] petals = new ModelPart[12];
		private final ModelPart coronaAstrolabe;

		public SunEmberFlowerModel(ModelPart root) {
			super(root, RenderTypes::entityCutout);
			this.sunflowerHub = root.getChild("sunflower_hub");
			for (int i = 0; i < 12; i++) {
				this.petals[i] = this.sunflowerHub.getChild("sun_p_" + i).getChild("petal");
			}
			this.coronaAstrolabe = root.getChild("corona_astrolabe");
		}

		public static LayerDefinition createLayerDefinition() {
			MeshDefinition mesh = new MeshDefinition();
			PartDefinition root = mesh.getRoot();

			// 中央饱满焦金向日葵花盘
			PartDefinition hub = root.addOrReplaceChild("sunflower_hub",
					CubeListBuilder.create()
							.texOffs(0, 0).addBox(-0.62F, -1.15F, -1.15F, 0.85F, 2.30F, 2.30F)
							.texOffs(32, 0).addBox(-0.85F, -0.82F, -0.82F, 0.38F, 1.64F, 1.64F),
					PartPose.offset(-3.28F, 0.0F, 0.0F)
			);

			// 12 瓣长短交错尖瓣鎏金立体向日葵瓣！
			for (int i = 0; i < 12; i++) {
				boolean major = (i % 2 == 0);
				float ang = (float) (Math.PI * 2.0 * i / 12.0);
				float pLen = major ? 2.45F : 1.85F;
				float pW = major ? 0.88F : 0.72F;
				PartDefinition ring = hub.addOrReplaceChild("sun_p_" + i, CubeListBuilder.create(), PartPose.rotation(ang, 0.0F, 0.0F));
				ring.addOrReplaceChild("petal",
						CubeListBuilder.create()
								.texOffs(major ? 96 : 0, major ? 0 : 32).addBox(-0.16F, 0.72F, -pW * 0.5F, 0.16F, pLen, pW),
						PartPose.offset(major ? -0.35F : -0.52F, 0.0F, 0.0F)
				);
			}

			// 背后悬浮的「镂空旋转鎏金八芒日冕仪外环」（机械神圣器美学！）
			PartDefinition astrolabe = root.addOrReplaceChild("corona_astrolabe", CubeListBuilder.create(), PartPose.offset(-2.55F, 0.0F, 0.0F));
			float ringR = 3.95F;
			float segLen = ringR * 0.78F;
			for (int i = 0; i < 8; i++) {
				boolean cardinal = (i % 2 == 0);
				float ang = (float) (Math.PI * 2.0 * i / 8.0);
				PartDefinition slot = astrolabe.addOrReplaceChild("astro_" + i, CubeListBuilder.create(), PartPose.rotation(ang, 0.0F, 0.0F));
				// 镂空鎏金外圈骨架
				slot.addOrReplaceChild("rim",
						CubeListBuilder.create().texOffs(32, 0).addBox(-0.18F, ringR - 0.24F, -segLen * 0.5F, 0.36F, 0.48F, segLen),
						PartPose.ZERO
				);
				// 长短交错向外放射的 8 道日冕尖刺！
				float spikeLen = cardinal ? 1.85F : 1.15F;
				float spikeW = cardinal ? 0.52F : 0.38F;
				slot.addOrReplaceChild("ray",
						CubeListBuilder.create().texOffs(32, 32).addBox(-0.14F, ringR + 0.10F, -spikeW * 0.5F, 0.28F, spikeLen, spikeW),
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
			boolean dayMode = state.sunInDaylight() && !state.withered();

			if (state.withered()) {
				this.coronaAstrolabe.visible = false;
				for (int i = 0; i < 12; i++) {
					this.petals[i].zRot = 1.05F;
				}
				return;
			}

			this.coronaAstrolabe.visible = true;
			// 呼应光合作用！白天露天高速炽热旋转，夜晚/室内明显沉静慢旋！
			float flowerSpeed = dayMode ? (1.25F + ease * 2.6F) : (0.35F + ease * 0.70F);
			float ringSpeed = dayMode ? (2.10F + ease * 3.8F) : (0.42F + ease * 0.85F);

			this.sunflowerHub.xRot = state.animTimeSec() * flowerSpeed;
			this.sunflowerHub.x = -3.28F - ease * 0.42F;

			// 12 片金瓣蓄力整齐向四周盛放！
			float baseAngle = dayMode ? Mth.lerp(ease, 0.62F, 0.12F) : Mth.lerp(ease, 0.85F, 0.38F);
			for (int i = 0; i < 12; i++) {
				this.petals[i].zRot = baseAngle + (i % 2 == 0 ? 0.0F : 0.14F);
			}

			// 镂空鎏金日冕外环反向独立自转，满蓄微微扩张！
			this.coronaAstrolabe.xRot = -state.animTimeSec() * ringSpeed;
			float astroScale = (dayMode ? 1.06F : 0.90F) + ease * 0.14F;
			this.coronaAstrolabe.yScale = astroScale;
			this.coronaAstrolabe.zScale = astroScale;
		}
	}

	// ==========================================================================
	// 4B. 🌻 逐阳烬半透明日核光轮 & 烈阳羽翼层：炽白太阳核心 + 白天耀斑光轮 + 弓臂两侧层叠烈阳金焰羽翼！
	// ==========================================================================
	public static final class SunEmberCoronaGlowModel extends Model<BowRenderState> {
		private final ModelPart solarCore;
		private final ModelPart haloRing;
		private final ModelPart[] flareWings = new ModelPart[4];

		public SunEmberCoronaGlowModel(ModelPart root) {
			super(root, RenderTypes::entityTranslucent);
			this.solarCore = root.getChild("solar_core");
			this.haloRing = root.getChild("halo_ring");
			this.flareWings[0] = root.getChild("flare_u_l");
			this.flareWings[1] = root.getChild("flare_u_r");
			this.flareWings[2] = root.getChild("flare_l_l");
			this.flareWings[3] = root.getChild("flare_l_r");
		}

		public static LayerDefinition createLayerDefinition() {
			MeshDefinition mesh = new MeshDefinition();
			PartDefinition root = mesh.getRoot();

			// 炽白八面太阳核球
			root.addOrReplaceChild("solar_core",
					CubeListBuilder.create()
							.texOffs(64, 32).addBox(-0.78F, -0.78F, -0.78F, 1.56F, 1.56F, 1.56F),
					PartPose.offset(-3.78F, 0.0F, 0.0F)
			);

			// 轻盈半透明白金光环
			PartDefinition halo = root.addOrReplaceChild("halo_ring", CubeListBuilder.create(), PartPose.offset(-3.35F, 0.0F, 0.0F));
			for (int i = 0; i < 8; i++) {
				float ang = (float) (Math.PI * 2.0 * i / 8.0);
				PartDefinition s = halo.addOrReplaceChild("h_" + i, CubeListBuilder.create(), PartPose.rotation(ang, 0.0F, 0.0F));
				s.addOrReplaceChild("arc",
						CubeListBuilder.create().texOffs(64, 32).addBox(-0.08F, 2.75F, -1.10F, 0.16F, 0.34F, 2.20F),
						PartPose.ZERO
				);
			}

			// 沿弓臂两侧向后斜掠燃烧的 4 组「层叠半透明烈阳金焰光翼」（第一人称正面清晰壮观，彻底告别单调素净！）
			buildSolarFlareWing(root, "flare_u_l", true, true);
			buildSolarFlareWing(root, "flare_u_r", true, false);
			buildSolarFlareWing(root, "flare_l_l", false, true);
			buildSolarFlareWing(root, "flare_l_r", false, false);

			return LayerDefinition.create(mesh, 128, 128);
		}

		private static void buildSolarFlareWing(PartDefinition root, String name, boolean upper, boolean left) {
			float sy = upper ? 1.0F : -1.0F;
			float sz = left ? 1.0F : -1.0F;
			// 阶梯层叠的 3 片锐利炽金太阳火羽，紧顺弓臂外弧斜掠展翼！
			PartDefinition g = root.addOrReplaceChild(name,
					CubeListBuilder.create()
							// 内层宽羽
							.texOffs(64, 32).addBox(-2.10F, upper ? 0.0F : -3.40F, -0.09F, 2.10F, 3.40F, 0.18F)
							// 中层长羽
							.texOffs(64, 32).addBox(-3.15F, upper ? 1.65F : -4.85F, -0.07F, 1.85F, 3.20F, 0.14F)
							// 外梢炽白耀尖羽
							.texOffs(64, 32).addBox(-3.95F, upper ? 3.55F : -6.15F, -0.06F, 1.35F, 2.60F, 0.12F),
					PartPose.offsetAndRotation(-0.85F, sy * 3.60F, sz * 0.92F, 0.0F, -sz * 0.28F, -sy * 0.18F)
			);
			g.addOrReplaceChild("inner_spark",
					CubeListBuilder.create().texOffs(64, 32).addBox(-1.45F, upper ? 0.70F : -2.55F, -0.11F, 1.45F, 1.85F, 0.22F),
					PartPose.ZERO
			);
		}

		@Override
		public void setupAnim(BowRenderState state) {
			this.resetPose();
			if (state.withered() || state.depleted()) {
				this.solarCore.visible = false;
				this.haloRing.visible = false;
				for (ModelPart w : this.flareWings) w.visible = false;
				return;
			}
			this.solarCore.visible = true;
			boolean dayMode = state.sunInDaylight();
			float pull = state.drawing() ? Mth.clamp(state.pullProgress(), 0.0F, 1.0F) : 0.0F;
			float ease = pull * pull * (3.0F - 2.0F * pull);

			this.solarCore.x = -3.78F - ease * 0.45F;
			this.solarCore.xRot = state.animTimeSec() * (dayMode ? 3.0F : 0.9F);
			this.solarCore.yRot = state.animTimeSec() * (dayMode ? 2.1F : 0.6F);
			float coreScale = (dayMode ? 1.02F : 0.70F) + ease * 0.48F;
			this.solarCore.xScale = coreScale;
			this.solarCore.yScale = coreScale;
			this.solarCore.zScale = coreScale;

			this.haloRing.visible = dayMode || pull > 0.30F;
			this.haloRing.xRot = state.animTimeSec() * (dayMode ? 2.6F : 0.9F);
			float hScale = 0.88F + ease * 0.42F;
			this.haloRing.yScale = hScale;
			this.haloRing.zScale = hScale;

			// 层叠烈阳金焰光翼：白天露天绚烂舒展微颤，蓄力更加盛大耀眼；夜晚则收敛小巧微光！
			float flicker = Mth.sin(state.animTimeSec() * (dayMode ? 7.5F : 2.2F)) * 0.06F;
			float wingScale = (dayMode ? 1.00F : 0.62F) + ease * 0.24F + flicker * 0.5F;
			float wingSpread = (dayMode ? 0.34F : 0.18F) + ease * 0.26F + flicker;
			for (int i = 0; i < 4; i++) {
				ModelPart w = this.flareWings[i];
				w.visible = true;
				boolean isLeft = (i % 2 == 0);
				w.yRot = isLeft ? -wingSpread : wingSpread;
				w.xScale = wingScale;
				w.yScale = wingScale;
				w.zScale = wingScale;
			}
		}
	}

	// ==========================================================================
	// 5A. 🥀 枯荣咒实体层：6 片锐利锯齿黑紫凋零玫瑰 + 背后逆旋 45° 破损禁术菱框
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

			PartDefinition hub = root.addOrReplaceChild("wither_flower_hub",
					CubeListBuilder.create().texOffs(64, 32).addBox(-1.15F, -0.56F, -0.56F, 1.15F, 1.12F, 1.12F),
					PartPose.offset(-3.10F, 0.0F, 0.0F)
			);

			for (int i = 0; i < 6; i++) {
				float ang = (float) (Math.PI * 2.0 * i / 6.0);
				PartDefinition ring = hub.addOrReplaceChild("w_ring_" + i, CubeListBuilder.create(), PartPose.rotation(ang, 0.0F, 0.0F));
				PartDefinition petal = ring.addOrReplaceChild("petal",
						CubeListBuilder.create()
								.texOffs(96, 0).addBox(-0.16F, 0.15F, -0.55F, 0.16F, 2.35F, 1.10F)
								.texOffs(0, 32).addBox(-0.14F, 2.25F, -0.32F, 0.14F, 1.15F, 0.64F),
						PartPose.offset(-0.22F, 0.25F, 0.0F)
				);
				petal.addOrReplaceChild("thorn",
						CubeListBuilder.create().texOffs(32, 32).addBox(-0.14F, 0.0F, -0.14F, 0.28F, 0.95F, 0.28F),
						PartPose.offsetAndRotation(-0.08F, 1.35F, 0.42F, 0.45F, 0.0F, 0.28F)
				);
			}

			PartDefinition frame = root.addOrReplaceChild("seal_frame", CubeListBuilder.create(), PartPose.offset(-2.50F, 0.0F, 0.0F));
			for (int i = 0; i < 4; i++) {
				float ang = (float) (Math.PI * 0.5 * i);
				PartDefinition corner = frame.addOrReplaceChild("corner_" + i, CubeListBuilder.create(), PartPose.rotation(ang, 0.0F, 0.0F));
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
			float beatPhase = (state.animTimeSec() * 1.45F) % 1.0F;
			float beat = (beatPhase < 0.14F) ? Mth.sin(beatPhase / 0.14F * Mth.PI) * 0.12F : 0.0F;

			this.flowerHub.xRot = state.animTimeSec() * (0.55F + ease * 1.9F);
			this.sealFrame.xRot = -state.animTimeSec() * (0.85F + ease * 2.4F);

			float petalAngle = Mth.lerp(ease, 0.88F, 0.32F) - beat * 0.35F;
			for (int i = 0; i < 6; i++) {
				this.petals[i].zRot = petalAngle + (i % 2 == 0 ? 0.0F : 0.14F);
			}

			float frameScale = Mth.lerp(ease, 1.04F, 0.78F) + beat * 0.65F;
			this.sealFrame.xScale = 1.0F;
			this.sealFrame.yScale = frameScale;
			this.sealFrame.zScale = frameScale;
		}
	}

	// ==========================================================================
	// 5B. 🥀 枯荣咒半透明能量层：2 枚弓梢悬空公转灵魂青菱形魂晶 + 4 尖角符文石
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

			CubeListBuilder crystalCubes = CubeListBuilder.create()
					.texOffs(64, 32).addBox(-0.68F, -0.68F, -0.68F, 1.36F, 1.36F, 1.36F)
					.texOffs(64, 32).addBox(-0.42F, -1.35F, -0.42F, 0.84F, 2.70F, 0.84F);

			root.addOrReplaceChild("upper_crystal", crystalCubes, PartPose.ZERO);
			root.addOrReplaceChild("lower_crystal", crystalCubes, PartPose.ZERO);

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

			this.runeRing.xRot = -state.animTimeSec() * (0.85F + ease * 2.4F);
			float ringScale = Mth.lerp(ease, 1.04F, 0.78F);
			this.runeRing.yScale = ringScale;
			this.runeRing.zScale = ringScale;
		}
	}
}

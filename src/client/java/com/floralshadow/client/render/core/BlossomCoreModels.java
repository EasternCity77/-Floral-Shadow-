package com.floralshadow.client.render.core;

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
 * M3-B1 五大花神核心「异形切面晶壳 × 封印微缩 3D 真花」全套 10 组雕塑模型库（128×128 UV）：
 * 每颗核心彻底独立建模（绝不换色！），均拆分为：
 * - SolidModel（实体层 + 局部自发光层）：专属金属托座/外框 + 晶壳内部实时自转呼吸的微缩 3D 实体花朵；
 * - CrystalModel（半透明切面晶壳 + 环绕光翼/星环/魂晶层）：先绘内部花朵、后绘外部晶壳，通透呈现宝石封印真花质感！
 *
 * 五核完整三态响应：充盈态（饱满旋花微光）/ 枯萎预警态（花瓣微收、转速放缓）/ 耗尽态（静止垂落、熄灭黯淡）。
 */
public final class BlossomCoreModels {
	private BlossomCoreModels() {}

	// ==========================================================================
	// 1A. 🌹 红棘心 · 实体层：鎏金花萼底座 + 侧抱金爪 + 内部双层 10 瓣 3D 旋转血玫瑰
	// ==========================================================================
	public static final class RedthornCoreSolidModel extends Model<CoreRenderState> {
		private final ModelPart root;
		private final ModelPart flowerHub;
		private final ModelPart[] outerPetals = new ModelPart[5];
		private final ModelPart[] innerPetals = new ModelPart[5];

		public RedthornCoreSolidModel(ModelPart root) {
			super(root, RenderTypes::entityCutout);
			this.root = root;
			this.flowerHub = root.getChild("flower_hub");
			for (int i = 0; i < 5; i++) {
				this.outerPetals[i] = this.flowerHub.getChild("out_r_" + i).getChild("petal");
				this.innerPetals[i] = this.flowerHub.getChild("in_r_" + i).getChild("petal");
			}
		}

		public static LayerDefinition createLayerDefinition() {
			MeshDefinition mesh = new MeshDefinition();
			PartDefinition root = mesh.getRoot();

			// 底部雕花鎏金莲萼托座 + 底部红宝石坠饰 + 两侧贴合心形腰身的细金爪
			PartDefinition mount = root.addOrReplaceChild("mount",
					CubeListBuilder.create()
							.texOffs(0, 0).addBox(-1.30F, -4.45F, -1.30F, 2.60F, 0.90F, 2.60F)
							.texOffs(0, 0).addBox(-0.75F, -5.20F, -0.75F, 1.50F, 0.85F, 1.50F)
							.texOffs(64, 32).addBox(-0.55F, -6.05F, -0.55F, 1.10F, 0.95F, 1.10F),
					PartPose.ZERO
			);

			// 4 片优雅斜翘包裹心尖底部的鎏金翡翠花萼托叶
			for (int i = 0; i < 4; i++) {
				float ang = (float) (Math.PI * 0.5 * i + Math.PI * 0.25);
				PartDefinition sepalRing = mount.addOrReplaceChild("calyx_" + i, CubeListBuilder.create(), PartPose.rotation(0.0F, ang, 0.0F));
				sepalRing.addOrReplaceChild("leaf",
						CubeListBuilder.create()
								.texOffs(64, 0).addBox(-0.62F, 0.0F, -0.22F, 1.24F, 2.25F, 0.44F)
								.texOffs(0, 0).addBox(-0.36F, 1.75F, -0.26F, 0.72F, 0.90F, 0.52F),
						PartPose.offsetAndRotation(0.0F, -4.05F, 0.95F, 0.56F, 0.0F, 0.0F)
				);
			}

			// 左右两道紧贴心形两侧腰线的柔弧金丝扣
			mount.addOrReplaceChild("clasp_l",
					CubeListBuilder.create().texOffs(0, 0).addBox(-0.32F, -1.65F, -0.45F, 0.64F, 3.30F, 0.90F),
					PartPose.offsetAndRotation(-3.35F, -0.55F, 0.0F, 0.0F, 0.0F, 0.24F)
			);
			mount.addOrReplaceChild("clasp_r",
					CubeListBuilder.create().texOffs(0, 0).addBox(-0.32F, -1.65F, -0.45F, 0.64F, 3.30F, 0.90F),
					PartPose.offsetAndRotation(3.35F, -0.55F, 0.0F, 0.0F, 0.0F, -0.24F)
			);

			// 封印于心形晶壳正中的 3D 双层 10 瓣旋转血玫瑰
			PartDefinition hub = root.addOrReplaceChild("flower_hub",
					CubeListBuilder.create()
							.texOffs(64, 0).addBox(-0.72F, -0.80F, -0.72F, 1.44F, 0.72F, 1.44F)
							.texOffs(32, 32).addBox(-0.62F, -0.20F, -0.62F, 1.24F, 1.15F, 1.24F),
					PartPose.offset(0.0F, 0.15F, 0.0F)
			);

			for (int i = 0; i < 5; i++) {
				float ang = (float) (Math.PI * 2.0 * i / 5.0);
				PartDefinition r = hub.addOrReplaceChild("out_r_" + i, CubeListBuilder.create(), PartPose.rotation(0.0F, ang, 0.0F));
				PartDefinition p = r.addOrReplaceChild("petal",
						CubeListBuilder.create().texOffs(96, 0).addBox(-0.82F, 0.0F, -0.14F, 1.64F, 1.65F, 0.28F),
						PartPose.offset(0.0F, -0.15F, 0.45F)
				);
				p.addOrReplaceChild("tip",
						CubeListBuilder.create().texOffs(96, 0).addBox(-0.64F, 0.0F, -0.12F, 1.28F, 0.85F, 0.24F),
						PartPose.offsetAndRotation(0.0F, 1.60F, 0.0F, 0.42F, 0.0F, 0.0F)
				);
			}

			for (int i = 0; i < 5; i++) {
				float ang = (float) (Math.PI * 2.0 * i / 5.0 + Math.PI / 5.0);
				PartDefinition r = hub.addOrReplaceChild("in_r_" + i, CubeListBuilder.create(), PartPose.rotation(0.0F, ang, 0.0F));
				r.addOrReplaceChild("petal",
						CubeListBuilder.create().texOffs(0, 32).addBox(-0.62F, 0.0F, -0.12F, 1.24F, 1.45F, 0.24F),
						PartPose.offset(0.0F, 0.05F, 0.28F)
				);
			}

			return LayerDefinition.create(mesh, 128, 128);
		}

		@Override
		public void setupAnim(CoreRenderState state) {
			this.resetPose();
			float t = state.animTimeSec();
			if (state.depleted()) {
				this.flowerHub.y = -0.35F;
				this.flowerHub.xRot = 0.28F;
				for (int i = 0; i < 5; i++) {
					this.outerPetals[i].xRot = 0.22F;
					this.innerPetals[i].xRot = 0.12F;
				}
				return;
			}
			float speed = state.withered() ? 0.35F : 1.05F;
			float bob = Mth.sin(t * 2.2F) * (state.withered() ? 0.12F : 0.26F);
			this.flowerHub.y = 0.15F + bob;
			this.flowerHub.yRot = t * speed;
			this.flowerHub.xRot = 0.32F + Mth.sin(t * 1.4F) * 0.08F;

			float breath = Mth.sin(t * 2.6F) * 0.07F;
			float outTilt = state.withered() ? 0.38F : (0.76F + breath);
			float inTilt = state.withered() ? 0.20F : (0.44F + breath * 0.8F);
			for (int i = 0; i < 5; i++) {
				this.outerPetals[i].xRot = outTilt;
				this.innerPetals[i].xRot = inTilt;
			}
			this.root.y = Mth.sin(t * 1.9F) * 0.22F;
		}
	}

	// ==========================================================================
	// 1B. 🌹 红棘心 · 半透明晶壳层：经典立体心形泪滴红水晶
	// ==========================================================================
	public static final class RedthornCoreCrystalModel extends Model<CoreRenderState> {
		private final ModelPart root;
		private final ModelPart cleftCrown;

		public RedthornCoreCrystalModel(ModelPart root) {
			super(root, RenderTypes::entityTranslucent);
			this.root = root;
			this.cleftCrown = root.getChild("cleft_crown");
		}

		public static LayerDefinition createLayerDefinition() {
			MeshDefinition mesh = new MeshDefinition();
			PartDefinition root = mesh.getRoot();

			// 心形水晶下部尖锥 + 倒角中腹 + 左右圆润上心瓣（顶部中央自然凹槽构成心形剪影！）
			root.addOrReplaceChild("heart_tip",
					CubeListBuilder.create()
							.texOffs(96, 32).addBox(-1.10F, -4.10F, -1.05F, 2.20F, 1.35F, 2.10F)
							.texOffs(96, 32).addBox(-2.25F, -2.85F, -1.75F, 4.50F, 1.65F, 3.50F),
					PartPose.ZERO
			);
			root.addOrReplaceChild("heart_belly",
					CubeListBuilder.create()
							.texOffs(96, 32).addBox(-3.25F, -1.30F, -2.35F, 6.50F, 3.15F, 4.70F)
							.texOffs(96, 32).addBox(-3.65F, -0.55F, -1.75F, 7.30F, 2.15F, 3.50F),
					PartPose.ZERO
			);
			root.addOrReplaceChild("heart_lobe_l",
					CubeListBuilder.create()
							.texOffs(96, 32).addBox(-1.95F, -1.25F, -2.05F, 3.90F, 3.10F, 4.10F),
					PartPose.offsetAndRotation(-1.82F, 2.30F, 0.0F, 0.0F, 0.0F, 0.24F)
			);
			root.addOrReplaceChild("heart_lobe_r",
					CubeListBuilder.create()
							.texOffs(96, 32).addBox(-1.95F, -1.25F, -2.05F, 3.90F, 3.10F, 4.10F),
					PartPose.offsetAndRotation(1.82F, 2.30F, 0.0F, 0.0F, 0.0F, -0.24F)
			);
			// 心槽上方悬浮的微缩菱晶星点
			root.addOrReplaceChild("cleft_crown",
					CubeListBuilder.create().texOffs(64, 32).addBox(-0.52F, -0.52F, -0.52F, 1.04F, 1.04F, 1.04F),
					PartPose.offsetAndRotation(0.0F, 4.45F, 0.0F, 0.785F, 0.785F, 0.0F)
			);

			return LayerDefinition.create(mesh, 128, 128);
		}

		@Override
		public void setupAnim(CoreRenderState state) {
			this.resetPose();
			float t = state.animTimeSec();
			this.cleftCrown.visible = !state.depleted();
			if (state.depleted()) {
				return;
			}
			this.root.y = Mth.sin(t * 1.9F) * 0.22F;
			this.cleftCrown.y = 4.45F + Mth.sin(t * 3.1F) * 0.28F;
			this.cleftCrown.yRot = t * 1.6F;
		}
	}

	// ==========================================================================
	// 2A. 🥀 眠花种 · 实体层：月牙银金弯托 + 摇摆星辰吊坠 + 内部 12 瓣梦幻绒球星花
	// ==========================================================================
	public static final class SlumberCoreSolidModel extends Model<CoreRenderState> {
		private final ModelPart root;
		private final ModelPart pomHub;
		private final ModelPart starCharm;

		public SlumberCoreSolidModel(ModelPart root) {
			super(root, RenderTypes::entityCutout);
			this.root = root;
			this.pomHub = root.getChild("pom_hub");
			this.starCharm = root.getChild("star_charm");
		}

		public static LayerDefinition createLayerDefinition() {
			MeshDefinition mesh = new MeshDefinition();
			PartDefinition root = mesh.getRoot();

			// 下方优美的弧形新月银金托座（5 段弧面弯月，贴合紫晶球底）
			PartDefinition moon = root.addOrReplaceChild("crescent_cradle",
					CubeListBuilder.create()
							.texOffs(0, 0).addBox(-1.35F, -4.35F, -0.55F, 2.70F, 0.78F, 1.10F),
					PartPose.ZERO
			);
			moon.addOrReplaceChild("arc_l1",
					CubeListBuilder.create().texOffs(0, 0).addBox(-2.05F, -0.35F, -0.45F, 2.15F, 0.70F, 0.90F),
					PartPose.offsetAndRotation(-1.15F, -3.95F, 0.0F, 0.0F, 0.0F, -0.48F)
			);
			moon.addOrReplaceChild("arc_l2",
					CubeListBuilder.create().texOffs(32, 0).addBox(-1.65F, -0.28F, -0.35F, 1.75F, 0.56F, 0.70F),
					PartPose.offsetAndRotation(-2.90F, -3.02F, 0.0F, 0.0F, 0.0F, -1.04F)
			);
			moon.addOrReplaceChild("arc_r1",
					CubeListBuilder.create().texOffs(0, 0).addBox(-0.10F, -0.35F, -0.45F, 2.15F, 0.70F, 0.90F),
					PartPose.offsetAndRotation(1.15F, -3.95F, 0.0F, 0.0F, 0.0F, 0.48F)
			);
			moon.addOrReplaceChild("arc_r2",
					CubeListBuilder.create().texOffs(32, 0).addBox(-0.10F, -0.28F, -0.35F, 1.75F, 0.56F, 0.70F),
					PartPose.offsetAndRotation(2.90F, -3.02F, 0.0F, 0.0F, 0.0F, 1.04F)
			);

			// 弯月底部悬挂的物理微摆四角星坠饰
			root.addOrReplaceChild("star_charm",
					CubeListBuilder.create()
							.texOffs(32, 0).addBox(-0.16F, -1.30F, -0.16F, 0.32F, 1.30F, 0.32F)
							.texOffs(64, 32).addBox(-0.22F, -2.55F, -0.22F, 0.44F, 1.45F, 0.44F)
							.texOffs(64, 32).addBox(-0.72F, -2.05F, -0.22F, 1.44F, 0.44F, 0.44F)
							.texOffs(64, 32).addBox(-0.22F, -2.05F, -0.72F, 0.44F, 0.44F, 1.44F),
					PartPose.offset(0.0F, -4.35F, 0.0F)
			);

			// 内部封印 12 簇蓬松绒球星花
			PartDefinition hub = root.addOrReplaceChild("pom_hub",
					CubeListBuilder.create()
							.texOffs(32, 32).addBox(-0.82F, -0.82F, -0.82F, 1.64F, 1.64F, 1.64F),
					PartPose.ZERO
			);
			for (int i = 0; i < 6; i++) {
				float ang = (float) (Math.PI * 2.0 * i / 6.0);
				PartDefinition r = hub.addOrReplaceChild("out_tuft_" + i, CubeListBuilder.create(), PartPose.rotation(0.0F, ang, 0.0F));
				r.addOrReplaceChild("tuft",
						CubeListBuilder.create()
								.texOffs(96, 0).addBox(-0.55F, -0.55F, 0.55F, 1.10F, 1.10F, 1.15F),
						PartPose.rotation((i % 2 == 0) ? 0.36F : -0.36F, 0.0F, 0.0F)
				);
			}
			for (int i = 0; i < 6; i++) {
				float ang = (float) (Math.PI * 2.0 * i / 6.0 + Math.PI / 6.0);
				PartDefinition r = hub.addOrReplaceChild("in_tuft_" + i, CubeListBuilder.create(), PartPose.rotation(0.0F, ang, 0.0F));
				r.addOrReplaceChild("tuft",
						CubeListBuilder.create()
								.texOffs(0, 32).addBox(-0.42F, -0.42F, 0.45F, 0.84F, 0.84F, 0.95F),
						PartPose.rotation((i % 2 == 0) ? -0.68F : 0.68F, 0.0F, 0.0F)
				);
			}

			return LayerDefinition.create(mesh, 128, 128);
		}

		@Override
		public void setupAnim(CoreRenderState state) {
			this.resetPose();
			float t = state.animTimeSec();
			if (state.depleted()) {
				return;
			}
			float speed = state.withered() ? 0.25F : 0.72F;
			this.root.y = Mth.sin(t * 1.7F) * 0.24F;
			this.pomHub.yRot = t * speed;
			this.pomHub.xRot = Mth.sin(t * 1.3F) * 0.22F;
			this.pomHub.zRot = Mth.cos(t * 1.1F) * 0.18F;
			float sc = state.withered() ? 0.84F : (1.0F + Mth.sin(t * 2.4F) * 0.05F);
			this.pomHub.xScale = sc;
			this.pomHub.yScale = sc;
			this.pomHub.zScale = sc;
			this.starCharm.zRot = Mth.sin(t * 2.1F) * (state.withered() ? 0.05F : 0.18F);
		}
	}

	// ==========================================================================
	// 2B. 🥀 眠花种 · 半透明晶壳层：多面切面紫晶球 + 双 ±26° 反向自转土星星环
	// ==========================================================================
	public static final class SlumberCoreCrystalModel extends Model<CoreRenderState> {
		private final ModelPart root;
		private final ModelPart ringA;
		private final ModelPart ringB;

		public SlumberCoreCrystalModel(ModelPart root) {
			super(root, RenderTypes::entityTranslucent);
			this.root = root;
			this.ringA = root.getChild("ring_a_tilt").getChild("ring_a");
			this.ringB = root.getChild("ring_b_tilt").getChild("ring_b");
		}

		public static LayerDefinition createLayerDefinition() {
			MeshDefinition mesh = new MeshDefinition();
			PartDefinition root = mesh.getRoot();

			// 3 组正交倒角晶块拼合成柔润的多面体紫水晶球（通透饱满！）
			root.addOrReplaceChild("crystal_orb",
					CubeListBuilder.create()
							.texOffs(96, 32).addBox(-3.15F, -2.45F, -2.45F, 6.30F, 4.90F, 4.90F)
							.texOffs(96, 32).addBox(-2.45F, -3.15F, -2.45F, 4.90F, 6.30F, 4.90F)
							.texOffs(96, 32).addBox(-2.45F, -2.45F, -3.15F, 4.90F, 4.90F, 6.30F),
					PartPose.ZERO
			);

			PartDefinition tiltA = root.addOrReplaceChild("ring_a_tilt", CubeListBuilder.create(), PartPose.rotation(0.45F, 0.0F, 0.30F));
			buildStarRing(tiltA.addOrReplaceChild("ring_a", CubeListBuilder.create(), PartPose.ZERO), 4.65F);

			PartDefinition tiltB = root.addOrReplaceChild("ring_b_tilt", CubeListBuilder.create(), PartPose.rotation(-0.45F, 0.40F, -0.32F));
			buildStarRing(tiltB.addOrReplaceChild("ring_b", CubeListBuilder.create(), PartPose.ZERO), 5.25F);

			return LayerDefinition.create(mesh, 128, 128);
		}

		private static void buildStarRing(PartDefinition ring, float radius) {
			int segs = 8;
			float segLen = (float) (2.0 * Math.PI * radius / segs) + 0.20F;
			for (int i = 0; i < segs; i++) {
				float ang = (float) (Math.PI * 2.0 * i / segs);
				PartDefinition s = ring.addOrReplaceChild("seg_" + i, CubeListBuilder.create(), PartPose.rotation(0.0F, ang, 0.0F));
				s.addOrReplaceChild("bar",
						CubeListBuilder.create().texOffs(64, 32).addBox(-segLen * 0.5F, -0.20F, radius - 0.24F, segLen, 0.40F, 0.48F),
						PartPose.ZERO
				);
				if (i % 2 == 0) {
					s.addOrReplaceChild("star",
							CubeListBuilder.create().texOffs(64, 32).addBox(-0.40F, -0.40F, radius - 0.40F, 0.80F, 0.80F, 0.80F),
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
			if (state.depleted()) {
				return;
			}
			float speed = state.withered() ? 0.35F : 1.05F;
			this.root.y = Mth.sin(t * 1.7F) * 0.24F;
			this.ringA.yRot = t * speed;
			this.ringB.yRot = -t * speed * 0.82F;
		}
	}

	// ==========================================================================
	// 3A. 🪷 幽兰魄 · 实体层：珍珠银冠 + 底部水露坠 + 内部展翼轻扇 3D 蝴蝶兰
	// ==========================================================================
	public static final class OrchidCoreSolidModel extends Model<CoreRenderState> {
		private final ModelPart root;
		private final ModelPart orchidHub;
		private final ModelPart upperWingL;
		private final ModelPart upperWingR;
		private final ModelPart dewDrop;

		public OrchidCoreSolidModel(ModelPart root) {
			super(root, RenderTypes::entityCutout);
			this.root = root;
			this.orchidHub = root.getChild("orchid_hub");
			this.upperWingL = this.orchidHub.getChild("upper_wing_l");
			this.upperWingR = this.orchidHub.getChild("upper_wing_r");
			this.dewDrop = root.getChild("dew_drop");
		}

		public static LayerDefinition createLayerDefinition() {
			MeshDefinition mesh = new MeshDefinition();
			PartDefinition root = mesh.getRoot();

			// 顶部精致珍珠银冠扣 + 弧形银边护翼
			PartDefinition crown = root.addOrReplaceChild("pearl_crown",
					CubeListBuilder.create()
							.texOffs(0, 0).addBox(-1.25F, 4.10F, -1.25F, 2.50F, 0.90F, 2.50F)
							.texOffs(32, 0).addBox(-0.78F, 4.95F, -0.78F, 1.56F, 0.85F, 1.56F)
							.texOffs(64, 32).addBox(-0.42F, 5.75F, -0.42F, 0.84F, 0.72F, 0.84F),
					PartPose.ZERO
			);
			crown.addOrReplaceChild("side_arc_l",
					CubeListBuilder.create().texOffs(0, 0).addBox(-0.28F, -1.80F, -0.42F, 0.56F, 3.60F, 0.84F),
					PartPose.offsetAndRotation(-2.75F, -1.35F, 0.0F, 0.0F, 0.0F, 0.16F)
			);
			crown.addOrReplaceChild("side_arc_r",
					CubeListBuilder.create().texOffs(0, 0).addBox(-0.28F, -1.80F, -0.42F, 0.56F, 3.60F, 0.84F),
					PartPose.offsetAndRotation(2.75F, -1.35F, 0.0F, 0.0F, 0.0F, -0.16F)
			);

			// 底部悬空轻颤的冰蓝露珠
			root.addOrReplaceChild("dew_drop",
					CubeListBuilder.create()
							.texOffs(64, 32).addBox(-0.55F, -0.55F, -0.55F, 1.10F, 1.10F, 1.10F)
							.texOffs(32, 0).addBox(-0.32F, 0.45F, -0.32F, 0.64F, 0.55F, 0.64F),
					PartPose.offset(0.0F, -5.25F, 0.0F)
			);

			// 内部封印非圆形三层展翼 3D 蝴蝶兰（可扇动双翅！）
			PartDefinition hub = root.addOrReplaceChild("orchid_hub",
					CubeListBuilder.create()
							.texOffs(32, 32).addBox(-0.52F, -0.52F, -0.52F, 1.04F, 1.04F, 1.04F),
					PartPose.offset(0.0F, -0.75F, 0.0F)
			);
			// 上侧舒展双蝶翼瓣
			hub.addOrReplaceChild("upper_wing_l",
					CubeListBuilder.create()
							.texOffs(96, 0).addBox(-2.05F, -0.45F, -0.16F, 2.05F, 1.85F, 0.32F)
							.texOffs(0, 32).addBox(-1.75F, 1.10F, -0.12F, 1.45F, 0.72F, 0.24F),
					PartPose.offsetAndRotation(-0.18F, 0.15F, 0.0F, 0.0F, 0.26F, 0.22F)
			);
			hub.addOrReplaceChild("upper_wing_r",
					CubeListBuilder.create()
							.texOffs(96, 0).addBox(0.0F, -0.45F, -0.16F, 2.05F, 1.85F, 0.32F)
							.texOffs(0, 32).addBox(0.30F, 1.10F, -0.12F, 1.45F, 0.72F, 0.24F),
					PartPose.offsetAndRotation(0.18F, 0.15F, 0.0F, 0.0F, -0.26F, -0.22F)
			);
			// 下侧斜垂双兰瓣 + 霜白中央唇瓣
			hub.addOrReplaceChild("lower_petal_l",
					CubeListBuilder.create().texOffs(0, 32).addBox(-1.45F, -1.35F, -0.14F, 1.45F, 1.35F, 0.28F),
					PartPose.offsetAndRotation(-0.15F, -0.15F, 0.12F, 0.18F, 0.22F, -0.18F)
			);
			hub.addOrReplaceChild("lower_petal_r",
					CubeListBuilder.create().texOffs(0, 32).addBox(0.0F, -1.35F, -0.14F, 1.45F, 1.35F, 0.28F),
					PartPose.offsetAndRotation(0.15F, -0.15F, 0.12F, 0.18F, -0.22F, 0.18F)
			);
			hub.addOrReplaceChild("lip_petal",
					CubeListBuilder.create().texOffs(0, 32).addBox(-0.55F, -1.35F, -0.35F, 1.10F, 1.35F, 0.45F),
					PartPose.offsetAndRotation(0.0F, -0.25F, 0.28F, -0.38F, 0.0F, 0.0F)
			);

			return LayerDefinition.create(mesh, 128, 128);
		}

		@Override
		public void setupAnim(CoreRenderState state) {
			this.resetPose();
			float t = state.animTimeSec();
			if (state.depleted()) {
				this.orchidHub.y = -1.15F;
				return;
			}
			float speed = state.withered() ? 0.30F : 0.85F;
			this.root.y = Mth.sin(t * 2.0F) * 0.25F;
			this.orchidHub.yRot = t * speed;
			this.orchidHub.y = -0.75F + Mth.sin(t * 2.6F) * 0.20F;
			float flap = Mth.sin(t * (state.withered() ? 1.8F : 4.2F)) * (state.withered() ? 0.08F : 0.24F);
			this.upperWingL.yRot = 0.26F + flap;
			this.upperWingR.yRot = -0.26F - flap;
			this.dewDrop.y = -5.25F + Mth.sin(t * 3.0F + 1.2F) * 0.28F;
			this.dewDrop.yRot = -t * 1.4F;
		}
	}

	// ==========================================================================
	// 3B. 🪷 幽兰魄 · 半透明晶壳层：纵长水滴冰晶瓶 + 两侧轻纱发光蝴蝶兰双翼
	// ==========================================================================
	public static final class OrchidCoreCrystalModel extends Model<CoreRenderState> {
		private final ModelPart root;
		private final ModelPart wingL;
		private final ModelPart wingR;

		public OrchidCoreCrystalModel(ModelPart root) {
			super(root, RenderTypes::entityTranslucent);
			this.root = root;
			this.wingL = root.getChild("wing_l");
			this.wingR = root.getChild("wing_r");
		}

		public static LayerDefinition createLayerDefinition() {
			MeshDefinition mesh = new MeshDefinition();
			PartDefinition root = mesh.getRoot();

			// 优雅收尖的水滴状冰晶瓶身
			root.addOrReplaceChild("drop_shell",
					CubeListBuilder.create()
							.texOffs(96, 32).addBox(-2.25F, -4.05F, -2.25F, 4.50F, 1.35F, 4.50F)
							.texOffs(96, 32).addBox(-2.85F, -2.90F, -2.65F, 5.70F, 3.50F, 5.30F)
							.texOffs(96, 32).addBox(-2.05F, 0.50F, -1.95F, 4.10F, 2.10F, 3.90F)
							.texOffs(96, 32).addBox(-1.25F, 2.55F, -1.25F, 2.50F, 1.75F, 2.50F),
					PartPose.ZERO
			);

			// 两侧优雅展开的半透明轻纱双层蝶翼
			PartDefinition wl = root.addOrReplaceChild("wing_l", CubeListBuilder.create(), PartPose.offset(-2.65F, -0.35F, 0.0F));
			wl.addOrReplaceChild("upper",
					CubeListBuilder.create().texOffs(64, 32).addBox(-3.60F, 0.0F, -0.22F, 3.60F, 3.20F, 0.44F),
					PartPose.rotation(0.0F, 0.25F, 0.20F)
			);
			wl.addOrReplaceChild("lower",
					CubeListBuilder.create().texOffs(64, 32).addBox(-2.75F, -2.45F, -0.18F, 2.75F, 2.45F, 0.36F),
					PartPose.rotation(0.0F, 0.18F, -0.22F)
			);

			PartDefinition wr = root.addOrReplaceChild("wing_r", CubeListBuilder.create(), PartPose.offset(2.65F, -0.35F, 0.0F));
			wr.addOrReplaceChild("upper",
					CubeListBuilder.create().texOffs(64, 32).addBox(0.0F, 0.0F, -0.22F, 3.60F, 3.20F, 0.44F),
					PartPose.rotation(0.0F, -0.25F, -0.20F)
			);
			wr.addOrReplaceChild("lower",
					CubeListBuilder.create().texOffs(64, 32).addBox(0.0F, -2.45F, -0.18F, 2.75F, 2.45F, 0.36F),
					PartPose.rotation(0.0F, -0.18F, 0.22F)
			);

			return LayerDefinition.create(mesh, 128, 128);
		}

		@Override
		public void setupAnim(CoreRenderState state) {
			this.resetPose();
			float t = state.animTimeSec();
			this.wingL.visible = !state.depleted();
			this.wingR.visible = !state.depleted();
			if (state.depleted()) {
				return;
			}
			this.root.y = Mth.sin(t * 2.0F) * 0.25F;
			float flap = Mth.sin(t * (state.withered() ? 1.8F : 3.8F)) * (state.withered() ? 0.08F : 0.24F);
			this.wingL.yRot = flap;
			this.wingR.yRot = -flap;
		}
	}

	// ==========================================================================
	// 4A. 🌻 逐阳烬 · 实体层：象牙金六角冠座 + 昼夜变速镂空八芒日轮环 + 12 瓣向日葵
	// ==========================================================================
	public static final class SunEmberCoreSolidModel extends Model<CoreRenderState> {
		private final ModelPart root;
		private final ModelPart astrolabeRing;
		private final ModelPart sunflowerHub;

		public SunEmberCoreSolidModel(ModelPart root) {
			super(root, RenderTypes::entityCutout);
			this.root = root;
			this.astrolabeRing = root.getChild("astrolabe_ring");
			this.sunflowerHub = root.getChild("sunflower_hub");
		}

		public static LayerDefinition createLayerDefinition() {
			MeshDefinition mesh = new MeshDefinition();
			PartDefinition root = mesh.getRoot();

			// 顶底象牙鎏金六角雕花晶帽与尖饰（明亮暖金，微阶梯错层彻底防 Z-fighting！）
			PartDefinition caps = root.addOrReplaceChild("caps", CubeListBuilder.create(), PartPose.ZERO);
			for (int i = 0; i < 3; i++) {
				float ang = (float) (Math.PI * i / 3.0);
				float eps = i * 0.012F;
				PartDefinition hex = caps.addOrReplaceChild("hex_cap_" + i, CubeListBuilder.create(), PartPose.rotation(0.0F, ang, 0.0F));
				hex.addOrReplaceChild("top_plate",
						CubeListBuilder.create().texOffs(0, 0).addBox(-2.65F, 3.25F + eps, -1.55F, 5.30F, 0.85F - eps * 2.0F, 3.10F),
						PartPose.ZERO
				);
				hex.addOrReplaceChild("bot_plate",
						CubeListBuilder.create().texOffs(0, 0).addBox(-2.65F, -4.10F + eps, -1.55F, 5.30F, 0.85F - eps * 2.0F, 3.10F),
						PartPose.ZERO
				);
			}
			caps.addOrReplaceChild("spires",
					CubeListBuilder.create()
							.texOffs(32, 0).addBox(-0.85F, 4.10F, -0.85F, 1.70F, 1.15F, 1.70F)
							.texOffs(32, 0).addBox(-0.85F, -5.25F, -0.85F, 1.70F, 1.15F, 1.70F),
					PartPose.ZERO
			);

			// 竖立环绕六角晶柱外围的镂空 8 芒鎏金日轮星仪环（感知昼夜光照动态变速！）
			PartDefinition ring = root.addOrReplaceChild("astrolabe_ring", CubeListBuilder.create(), PartPose.ZERO);
			float r = 4.95F;
			for (int i = 0; i < 8; i++) {
				float ang = (float) (Math.PI * 2.0 * i / 8.0);
				PartDefinition seg = ring.addOrReplaceChild("ray_" + i, CubeListBuilder.create(), PartPose.rotation(0.0F, 0.0F, ang));
				seg.addOrReplaceChild("arc",
						CubeListBuilder.create().texOffs(0, 0).addBox(-2.05F, r - 0.24F, -0.24F, 4.10F, 0.48F, 0.48F),
						PartPose.ZERO
				);
				seg.addOrReplaceChild("sun_fin",
						CubeListBuilder.create()
								.texOffs(32, 0).addBox(-0.34F, r + 0.20F, -0.22F, 0.68F, (i % 2 == 0) ? 1.40F : 0.85F, 0.44F),
						PartPose.ZERO
				);
			}

			// 内部封印 12 瓣灿烂 3D 向日葵
			PartDefinition flower = root.addOrReplaceChild("sunflower_hub",
					CubeListBuilder.create()
							.texOffs(32, 32).addBox(-0.85F, -0.85F, -0.45F, 1.70F, 1.70F, 0.90F)
							.texOffs(64, 0).addBox(-0.65F, -0.65F, -0.65F, 1.30F, 1.30F, 0.35F),
					PartPose.ZERO
			);
			for (int i = 0; i < 6; i++) {
				float ang = (float) (Math.PI * 2.0 * i / 6.0);
				PartDefinition p = flower.addOrReplaceChild("sp_out_" + i, CubeListBuilder.create(), PartPose.rotation(0.0F, 0.0F, ang));
				p.addOrReplaceChild("blade",
						CubeListBuilder.create().texOffs(96, 0).addBox(-0.44F, 0.65F, -0.14F, 0.88F, 1.45F, 0.28F),
						PartPose.rotation(-0.20F, 0.0F, 0.0F)
				);
			}
			for (int i = 0; i < 6; i++) {
				float ang = (float) (Math.PI * 2.0 * i / 6.0 + Math.PI / 6.0);
				PartDefinition p = flower.addOrReplaceChild("sp_in_" + i, CubeListBuilder.create(), PartPose.rotation(0.0F, 0.0F, ang));
				p.addOrReplaceChild("blade",
						CubeListBuilder.create().texOffs(0, 32).addBox(-0.36F, 0.55F, 0.05F, 0.72F, 1.20F, 0.24F),
						PartPose.rotation(-0.35F, 0.0F, 0.0F)
				);
			}

			return LayerDefinition.create(mesh, 128, 128);
		}

		@Override
		public void setupAnim(CoreRenderState state) {
			this.resetPose();
			float t = state.animTimeSec();
			if (state.depleted()) {
				return;
			}
			boolean day = state.sunInDaylight();
			float ringSpeed = state.withered() ? 0.25F : (day ? 1.45F : 0.42F);
			this.root.y = Mth.sin(t * 2.1F) * 0.22F;
			this.astrolabeRing.zRot = t * ringSpeed;
			this.astrolabeRing.yRot = Mth.sin(t * 0.9F) * 0.24F;
			this.sunflowerHub.yRot = t * (day ? 1.15F : 0.45F);
			this.sunflowerHub.zRot = -t * (day ? 0.55F : 0.20F);
		}
	}

	// ==========================================================================
	// 4B. 🌻 逐阳烬 · 半透明晶壳层：真正六角切面太阳棱柱晶石 + 日冕微光瓣
	// ==========================================================================
	public static final class SunEmberCoreCrystalModel extends Model<CoreRenderState> {
		private final ModelPart root;
		private final ModelPart coronaGlow;

		public SunEmberCoreCrystalModel(ModelPart root) {
			super(root, RenderTypes::entityTranslucent);
			this.root = root;
			this.coronaGlow = root.getChild("corona_glow");
		}

		public static LayerDefinition createLayerDefinition() {
			MeshDefinition mesh = new MeshDefinition();
			PartDefinition root = mesh.getRoot();

			// 3 组互成 60° 交叠的切面晶柱，构成货真价实的六角棱柱水晶（微小错层防顶底共面闪烁）
			for (int i = 0; i < 3; i++) {
				float ang = (float) (Math.PI * i / 3.0);
				float eps = i * 0.012F;
				root.addOrReplaceChild("hex_prism_" + i,
						CubeListBuilder.create().texOffs(96, 32).addBox(-2.55F, -3.35F + eps, -1.48F, 5.10F, 6.70F - eps * 2.0F, 2.96F),
						PartPose.rotation(0.0F, ang, 0.0F)
				);
			}
			// 4 道轻盈旋转日冕光焰羽翼（白天露天明亮舒展）
			PartDefinition corona = root.addOrReplaceChild("corona_glow", CubeListBuilder.create(), PartPose.ZERO);
			for (int i = 0; i < 4; i++) {
				float ang = (float) (Math.PI * 0.5 * i + Math.PI * 0.25);
				PartDefinition wing = corona.addOrReplaceChild("flare_" + i, CubeListBuilder.create(), PartPose.rotation(0.0F, 0.0F, ang));
				wing.addOrReplaceChild("pane",
						CubeListBuilder.create().texOffs(64, 32).addBox(-0.65F, 3.60F, -0.15F, 1.30F, 2.30F, 0.30F),
						PartPose.ZERO
				);
			}

			return LayerDefinition.create(mesh, 128, 128);
		}

		@Override
		public void setupAnim(CoreRenderState state) {
			this.resetPose();
			float t = state.animTimeSec();
			this.coronaGlow.visible = !state.depleted() && !state.withered();
			if (state.depleted()) {
				return;
			}
			this.root.y = Mth.sin(t * 2.1F) * 0.22F;
			boolean day = state.sunInDaylight();
			this.coronaGlow.zRot = -t * (day ? 0.95F : 0.32F);
			float sc = day ? (1.02F + Mth.sin(t * 4.0F) * 0.08F) : 0.72F;
			this.coronaGlow.xScale = sc;
			this.coronaGlow.yScale = sc;
			this.coronaGlow.zScale = sc;
		}
	}

	// ==========================================================================
	// 5A. 🥀 枯荣咒 · 实体层：菱形黑曜石符文封印匣 + 四角悬浮碎晶 + 6 瓣暗紫凋零玫瑰
	// ==========================================================================
	public static final class WitherCurseCoreSolidModel extends Model<CoreRenderState> {
		private final ModelPart root;
		private final ModelPart witherRose;
		private final ModelPart[] floatingShards = new ModelPart[4];

		public WitherCurseCoreSolidModel(ModelPart root) {
			super(root, RenderTypes::entityCutout);
			this.root = root;
			this.witherRose = root.getChild("wither_rose");
			for (int i = 0; i < 4; i++) {
				this.floatingShards[i] = root.getChild("shard_" + i);
			}
		}

		public static LayerDefinition createLayerDefinition() {
			MeshDefinition mesh = new MeshDefinition();
			PartDefinition root = mesh.getRoot();

			// 上下左右 4 组黑曜石封印卡扣 + 青色灵魂符文裂隙（无杂乱尖刺，建筑感极强！）
			PartDefinition frame = root.addOrReplaceChild("seal_frame", CubeListBuilder.create(), PartPose.ZERO);
			// 上下尖顶黑曜石封印帽
			frame.addOrReplaceChild("cap_top",
					CubeListBuilder.create()
							.texOffs(0, 0).addBox(-1.35F, 3.60F, -1.35F, 2.70F, 1.35F, 2.70F)
							.texOffs(32, 0).addBox(-0.65F, 4.10F, -1.42F, 1.30F, 0.55F, 2.84F)
							.texOffs(0, 0).addBox(-0.75F, 4.95F, -0.75F, 1.50F, 0.95F, 1.50F),
					PartPose.ZERO
			);
			frame.addOrReplaceChild("cap_bot",
					CubeListBuilder.create()
							.texOffs(0, 0).addBox(-1.35F, -4.95F, -1.35F, 2.70F, 1.35F, 2.70F)
							.texOffs(32, 0).addBox(-0.65F, -4.65F, -1.42F, 1.30F, 0.55F, 2.84F)
							.texOffs(0, 0).addBox(-0.75F, -5.90F, -0.75F, 1.50F, 0.95F, 1.50F),
					PartPose.ZERO
			);
			// 左右菱腰黑曜石夹扣
			frame.addOrReplaceChild("clamp_l",
					CubeListBuilder.create()
							.texOffs(0, 0).addBox(-4.35F, -1.10F, -1.10F, 1.25F, 2.20F, 2.20F)
							.texOffs(32, 0).addBox(-4.42F, -0.45F, -0.45F, 1.38F, 0.90F, 0.90F),
					PartPose.ZERO
			);
			frame.addOrReplaceChild("clamp_r",
					CubeListBuilder.create()
							.texOffs(0, 0).addBox(3.10F, -1.10F, -1.10F, 1.25F, 2.20F, 2.20F)
							.texOffs(32, 0).addBox(3.04F, -0.45F, -0.45F, 1.38F, 0.90F, 0.90F),
					PartPose.ZERO
			);

			// 4 枚悬空离体黑曜石符文碎晶（分布于四角，随心跳呼吸律动！）
			float[][] shardCoords = {
					{-3.95F, 3.35F, 0.48F},
					{3.95F, 3.35F, -0.48F},
					{-3.95F, -3.35F, -0.48F},
					{3.95F, -3.35F, 0.48F}
			};
			for (int i = 0; i < 4; i++) {
				root.addOrReplaceChild("shard_" + i,
						CubeListBuilder.create()
								.texOffs(0, 0).addBox(-0.55F, -1.05F, -0.55F, 1.10F, 2.10F, 1.10F)
								.texOffs(64, 32).addBox(-0.32F, -0.45F, -0.62F, 0.64F, 0.90F, 1.24F),
						PartPose.offsetAndRotation(shardCoords[i][0], shardCoords[i][1], 0.0F, 0.0F, 0.0F, shardCoords[i][2])
				);
			}

			// 内部封印 6 瓣锯齿暗紫凋零玫瑰 + 灵魂青发光死灵花蕊
			PartDefinition rose = root.addOrReplaceChild("wither_rose",
					CubeListBuilder.create()
							.texOffs(32, 32).addBox(-0.68F, -0.68F, -0.68F, 1.36F, 1.36F, 1.36F),
					PartPose.ZERO
			);
			for (int i = 0; i < 6; i++) {
				float ang = (float) (Math.PI * 2.0 * i / 6.0);
				PartDefinition pr = rose.addOrReplaceChild("wp_" + i, CubeListBuilder.create(), PartPose.rotation(0.0F, ang, 0.0F));
				pr.addOrReplaceChild("petal",
						CubeListBuilder.create()
								.texOffs((i % 2 == 0) ? 96 : 0, (i % 2 == 0) ? 0 : 32)
								.addBox(-0.64F, -0.25F, 0.40F, 1.28F, 1.55F, 0.26F),
						PartPose.rotation(0.62F, 0.0F, (i % 2 == 0) ? 0.14F : -0.14F)
				);
			}

			return LayerDefinition.create(mesh, 128, 128);
		}

		@Override
		public void setupAnim(CoreRenderState state) {
			this.resetPose();
			float t = state.animTimeSec();
			if (state.depleted()) {
				return;
			}
			float speed = state.withered() ? 0.28F : 0.82F;
			this.root.y = Mth.sin(t * 1.6F) * 0.20F;
			this.witherRose.yRot = -t * speed;
			this.witherRose.xRot = 0.26F + Mth.sin(t * 1.3F) * 0.10F;

			// 深渊心跳律动（低频双拍脉动感）
			float beat = (float) Math.pow(Math.max(0.0, Math.sin(t * 2.6)), 4.0) * (state.withered() ? 0.12F : 0.42F);
			float[] sx = {-1.0F, 1.0F, -1.0F, 1.0F};
			float[] sy = {1.0F, 1.0F, -1.0F, -1.0F};
			for (int i = 0; i < 4; i++) {
				this.floatingShards[i].x = sx[i] * (3.95F + beat);
				this.floatingShards[i].y = sy[i] * (3.35F + beat * 0.85F) + Mth.sin(t * 2.2F + i * 1.57F) * 0.24F;
				this.floatingShards[i].yRot = t * 1.2F * ((i % 2 == 0) ? 1.0F : -1.0F);
			}
		}
	}

	// ==========================================================================
	// 5B. 🥀 枯荣咒 · 半透明晶壳层：锐利菱形八面紫晶 + 2 枚环绕灵魂青魂晶
	// ==========================================================================
	public static final class WitherCurseCoreCrystalModel extends Model<CoreRenderState> {
		private final ModelPart root;
		private final ModelPart soulOrbit;

		public WitherCurseCoreCrystalModel(ModelPart root) {
			super(root, RenderTypes::entityTranslucent);
			this.root = root;
			this.soulOrbit = root.getChild("soul_orbit");
		}

		public static LayerDefinition createLayerDefinition() {
			MeshDefinition mesh = new MeshDefinition();
			PartDefinition root = mesh.getRoot();

			// 45° 旋转菱形双锥切面黑紫水晶
			root.addOrReplaceChild("diamond_core",
					CubeListBuilder.create()
							.texOffs(96, 32).addBox(-2.65F, -2.65F, -2.45F, 5.30F, 5.30F, 4.90F),
					PartPose.rotation(0.0F, 0.0F, 0.785398F)
			);
			root.addOrReplaceChild("diamond_cross",
					CubeListBuilder.create()
							.texOffs(96, 32).addBox(-2.45F, -2.65F, -2.65F, 4.90F, 5.30F, 5.30F),
					PartPose.rotation(0.785398F, 0.0F, 0.0F)
			);

			// 2 枚公转灵魂青棱晶
			PartDefinition orbit = root.addOrReplaceChild("soul_orbit", CubeListBuilder.create(), PartPose.rotation(0.32F, 0.0F, -0.28F));
			orbit.addOrReplaceChild("soul_a",
					CubeListBuilder.create().texOffs(64, 32).addBox(-0.62F, -0.62F, -0.62F, 1.24F, 1.24F, 1.24F),
					PartPose.offsetAndRotation(4.95F, 0.0F, 0.0F, 0.785F, 0.785F, 0.0F)
			);
			orbit.addOrReplaceChild("soul_b",
					CubeListBuilder.create().texOffs(64, 32).addBox(-0.62F, -0.62F, -0.62F, 1.24F, 1.24F, 1.24F),
					PartPose.offsetAndRotation(-4.95F, 0.0F, 0.0F, 0.785F, 0.785F, 0.0F)
			);

			return LayerDefinition.create(mesh, 128, 128);
		}

		@Override
		public void setupAnim(CoreRenderState state) {
			this.resetPose();
			float t = state.animTimeSec();
			this.soulOrbit.visible = !state.depleted();
			if (state.depleted()) {
				return;
			}
			this.root.y = Mth.sin(t * 1.6F) * 0.20F;
			this.soulOrbit.yRot = -t * (state.withered() ? 0.55F : 1.65F);
		}
	}
}

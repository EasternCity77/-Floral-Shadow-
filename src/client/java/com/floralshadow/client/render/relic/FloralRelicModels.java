package com.floralshadow.client.render.relic;

import com.floralshadow.core.FlowerCoreType;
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
 * M3-B5 11 件花艺圣物（5 花尘 + 5 凝露 + 春息结晶）4× 精致高面数动态 3D 模型库（64 单位 = 1 方块）：
 * - 5 种花尘：彻底摒弃笨重实心堆叠，改为「纤细双叶/月弧轻托 + 掌心盘旋的轻盈星尘微光星云（菱形晶尘与十字星芒）+ 4 片飘飞丝绸微花瓣」；
 * - 5 种凝露：整体大幅收窄拉长，精雕为 5 款纤细修长的高定琉璃圣露细瓶（红棘细腰瓶 / 眠花弯月长颈瓶 / 幽兰蝶翼细笛瓶 / 逐阳细棱日冕瓶 / 枯荣细尖双环魂瓶）；
 * - 春息结晶：修长双尖多棱翡翠晶柱 + 逆旋鎏金藤环 + 环绕嫩绿春叶。
 */
public final class FloralRelicModels {
	private static final Set<Direction> QUAD_FACE = Set.of(Direction.NORTH);

	private FloralRelicModels() {}

	/** 添加一片两段弧形弯折的 Alpha 剪裁植物叶片/花瓣/蝶翼（完整采样 64×48 图块）。 */
	private static void addCurvedQuad(
			PartDefinition parent, String name,
			int texU, int texV,
			float scaleX, float scaleY,
			float ox, float oy, float oz,
			float baseRotX, float tipBendX, float rotY, float rotZ
	) {
		PartDefinition seg1 = parent.addOrReplaceChild(
				name,
				CubeListBuilder.create().texOffs(texU, texV)
						.addBox(-32.0F, 0.0F, 0.0F, 64.0F, 24.0F, 0.0F, QUAD_FACE),
				PartPose.offsetAndRotation(ox, oy, oz, baseRotX, rotY, rotZ).scaled(scaleX, scaleY, 1.0F)
		);
		seg1.addOrReplaceChild(
				"tip",
				CubeListBuilder.create().texOffs(texU, texV + 24)
						.addBox(-32.0F, 0.0F, 0.0F, 64.0F, 24.0F, 0.0F, QUAD_FACE),
				PartPose.offsetAndRotation(0.0F, 23.4F, 0.0F, tipBendX, 0.0F, 0.0F)
		);
	}

	/** 绕圆环拼出一圈超细精致金属/符文丝环。 */
	private static void addFineHaloRing(
			PartDefinition parent, String prefix,
			int segments, float radius, float segW, float thickness,
			int texU, int texV
	) {
		for (int i = 0; i < segments; i++) {
			float ang = (float) (Math.PI * 2.0 * i / segments);
			float sx = Mth.cos(ang) * radius;
			float sz = Mth.sin(ang) * radius;
			parent.addOrReplaceChild(
					prefix + "_" + i,
					CubeListBuilder.create().texOffs(texU, texV)
							.addBox(-segW * 0.5F, -thickness * 0.5F, -thickness * 0.5F, segW, thickness, thickness),
					PartPose.offsetAndRotation(sx, 0.0F, sz, 0.0F, -ang + (float) (Math.PI * 0.5), 0.0F)
			);
		}
	}

	/** 添加一颗双十字交叉的 3D 立体发光星芒（从任意视角看都是璀璨微尘星光，绝无方块感！）。 */
	private static void addStarCross(
			PartDefinition parent, String name,
			int texU, int texV, float scale,
			float ox, float oy, float oz, float rotY
	) {
		PartDefinition node = parent.addOrReplaceChild(name, CubeListBuilder.create(), PartPose.offsetAndRotation(ox, oy, oz, 0.0F, rotY, 0.0F));
		node.addOrReplaceChild("q1",
				CubeListBuilder.create().texOffs(texU, texV).addBox(-32.0F, -24.0F, 0.0F, 64.0F, 48.0F, 0.0F, QUAD_FACE),
				PartPose.ZERO.scaled(scale, scale, 1.0F)
		);
		node.addOrReplaceChild("q2",
				CubeListBuilder.create().texOffs(texU, texV).addBox(-32.0F, -24.0F, 0.0F, 64.0F, 48.0F, 0.0F, QUAD_FACE),
				PartPose.rotation(0.0F, (float) (Math.PI * 0.5), 0.0F).scaled(scale, scale, 1.0F)
		);
	}

	// =========================================================================
	// 1. FIVE AIRY SWIRLING STARDUST FLOWER DUSTS (Zero Chunky Blocks!)
	// =========================================================================
	public static final class FlowerDustModel extends Model<FloralRelicRenderState> {
		private final ModelPart rootGroup;
		private final ModelPart innerSwirl;
		private final ModelPart outerSwirl;
		private final ModelPart[] risingStars = new ModelPart[6];

		public FlowerDustModel(ModelPart root) {
			super(root, RenderTypes::entityCutout);
			this.rootGroup = root.getChild("group");
			this.innerSwirl = this.rootGroup.getChild("inner_swirl");
			this.outerSwirl = this.rootGroup.getChild("outer_swirl");
			for (int i = 0; i < 6; i++) {
				this.risingStars[i] = this.rootGroup.getChild("rstar_" + i);
			}
		}

		public static LayerDefinition createLayerDefinition(FlowerCoreType type) {
			MeshDefinition mesh = new MeshDefinition();
			PartDefinition root = mesh.getRoot();
			int rowV = type.id() * 48; // 0, 48, 96, 144, 192 in relic_dusts.png

			PartDefinition group = root.addOrReplaceChild("group", CubeListBuilder.create(), PartPose.offset(0.0F, -8.0F, 0.0F));

			// 1. 精致轻薄的植物托底（绝非厚重泥块，而是两片/三片优雅弯曲的纤细叶片或弯月微托！）
			int leafCount = (type == FlowerCoreType.SUN_EMBER) ? 5 : (type == FlowerCoreType.ORCHID ? 2 : 3);
			for (int l = 0; l < leafCount; l++) {
				float ang = (float) (Math.PI * 2.0 * l / leafCount) + 0.35F;
				float sx = (type == FlowerCoreType.ORCHID) ? 0.22F : 0.17F;
				float sy = (type == FlowerCoreType.ORCHID) ? 0.44F : 0.32F;
				PartDefinition holder = group.addOrReplaceChild("cradle_" + l, CubeListBuilder.create(), PartPose.rotation(0.0F, ang, 0.0F));
				addCurvedQuad(holder, "leaf", 64, rowV, sx, sy, 0.0F, 0.5F, 1.5F, 1.32F, -0.40F, 0.0F, 0.0F);
			}
			// 眠花尘加一弯纤细银紫新月丝弧
			if (type == FlowerCoreType.SLUMBER) {
				PartDefinition crescent = group.addOrReplaceChild("slumber_arc", CubeListBuilder.create(), PartPose.offset(0.0F, 3.0F, 0.0F));
				for (int c = 0; c < 6; c++) {
					float a = -1.15F + c * 0.46F;
					crescent.addOrReplaceChild("arc_" + c,
							CubeListBuilder.create().texOffs(192, rowV).addBox(-0.9F, -0.9F, -0.9F, 1.8F, 1.8F, 1.8F),
							PartPose.offsetAndRotation(Mth.cos(a) * 11.5F, -Mth.cos(a * 0.85F) * 2.5F + 1.5F, Mth.sin(a) * 11.5F, 0.0F, -a, 0.0F)
					);
				}
			}

			// 2. 掌心上方盘旋的「轻盈发光花尘星云」——内层微粒螺旋（10 颗超细菱形晶尘 + 中心璀璨星芒，完全无堆叠方块！）
			PartDefinition inner = group.addOrReplaceChild("inner_swirl", CubeListBuilder.create(), PartPose.offset(0.0F, 9.5F, 0.0F));
			addStarCross(inner, "core_star", 0, rowV, 0.15F, 0.0F, 0.0F, 0.0F, 0.0F);
			for (int i = 0; i < 10; i++) {
				float a = (float) (Math.PI * 2.0 * i / 10.0);
				float r = 3.2F + (i % 3) * 2.2F;
				float yOff = (i - 4.5F) * 1.1F;
				if (i % 2 == 0) {
					addStarCross(inner, "st_" + i, 0, rowV, 0.075F + (i % 3) * 0.015F, Mth.cos(a) * r, yOff, Mth.sin(a) * r, a);
				} else {
					inner.addOrReplaceChild("gr_" + i,
							CubeListBuilder.create().texOffs(192, rowV).addBox(-0.85F, -0.85F, -0.85F, 1.7F, 1.7F, 1.7F),
							PartPose.offsetAndRotation(Mth.cos(a) * r, yOff, Mth.sin(a) * r, 0.78F, a, 0.78F)
					);
				}
			}

			// 3. 外层逆旋轻舞的 4 片丝绸微花瓣 + 6 颗外围细碎星砂！
			PartDefinition outer = group.addOrReplaceChild("outer_swirl", CubeListBuilder.create(), PartPose.offset(0.0F, 11.0F, 0.0F));
			for (int p = 0; p < 4; p++) {
				float a = (float) (Math.PI * 0.5 * p);
				PartDefinition arm = outer.addOrReplaceChild("p_arm_" + p, CubeListBuilder.create(), PartPose.rotation(0.0F, a, 0.0F));
				addCurvedQuad(arm, "petal", 128, rowV, 0.11F, 0.17F, 0.0F, (p % 2 == 0 ? 1.5F : -2.2F), 9.5F, 0.48F, 0.26F, 0.0F, 0.42F);
			}
			for (int d = 0; d < 6; d++) {
				float a = (float) (Math.PI * 2.0 * d / 6.0 + 0.4);
				float r = 8.0F + (d % 2) * 3.0F;
				outer.addOrReplaceChild("od_" + d,
						CubeListBuilder.create().texOffs(192, rowV).addBox(-0.65F, -0.65F, -0.65F, 1.3F, 1.3F, 1.3F),
						PartPose.offsetAndRotation(Mth.cos(a) * r, (d - 2.5F) * 1.4F, Mth.sin(a) * r, 0.6F, a, 0.6F)
				);
			}

			// 4. 6 颗缓缓升腾消散的璀璨十字星尘微光
			for (int m = 0; m < 6; m++) {
				float a = (float) (Math.PI * 2.0 * m / 6.0);
				float r = 3.5F + (m % 3) * 2.6F;
				addStarCross(group, "rstar_" + m, 0, rowV, 0.085F, Mth.cos(a) * r, 8.0F + m * 1.6F, Mth.sin(a) * r, a);
			}

			return LayerDefinition.create(mesh, 256, 256);
		}

		@Override
		public void setupAnim(FloralRelicRenderState state) {
			this.resetPose();
			float t = state.animTimeSec();
			this.rootGroup.y += Mth.sin(t * 2.3F) * 1.2F;
			this.innerSwirl.yRot = t * 1.45F;
			this.outerSwirl.yRot = -t * 0.95F;
			for (int i = 0; i < 6; i++) {
				float phase = (t * 0.48F + i / 6.0F) % 1.0F;
				this.risingStars[i].y += phase * 11.0F;
				float sc = Mth.sin(phase * (float) Math.PI) * 1.15F;
				this.risingStars[i].xScale = sc;
				this.risingStars[i].yScale = sc;
				this.risingStars[i].zScale = sc;
				this.risingStars[i].yRot = t * 2.6F + i;
			}
		}
	}

	// =========================================================================
	// 2. FIVE SLENDER, EXQUISITE 3D BLOSSOM DEW CRYSTAL PHIALS (~45% Slimmer!)
	// =========================================================================
	public static final class BlossomDewModel extends Model<FloralRelicRenderState> {
		private final FlowerCoreType type;
		private final ModelPart bodyGroup;
		private final ModelPart orbitHalo;
		private final ModelPart orbitHalo2;

		public BlossomDewModel(ModelPart root, FlowerCoreType type) {
			super(root, RenderTypes::entityCutout);
			this.type = type;
			this.bodyGroup = root.getChild("bottle");
			this.orbitHalo = this.bodyGroup.getChild("orbit_halo");
			this.orbitHalo2 = this.bodyGroup.hasChild("orbit_halo_2") ? this.bodyGroup.getChild("orbit_halo_2") : null;
		}

		public static LayerDefinition createLayerDefinition(FlowerCoreType type) {
			MeshDefinition mesh = new MeshDefinition();
			PartDefinition root = mesh.getRoot();
			int rowV = type.id() * 48; // 0..192 in relic_dews.png

			PartDefinition bottle = root.addOrReplaceChild("bottle", CubeListBuilder.create(), PartPose.offset(0.0F, -16.0F, 0.0F));
			PartDefinition orbit = bottle.addOrReplaceChild("orbit_halo", CubeListBuilder.create(), PartPose.offset(0.0F, 16.0F, 0.0F));

			switch (type) {
				case REDTHORN -> {
					// 1. 红棘凝露：修长细颈红宝石香水瓶（精致古铜小足 + 纤细八棱心肩红宝石瓶身 + 细长颈 + 玫瑰花苞晶塞）
					bottle.addOrReplaceChild("foot", CubeListBuilder.create().texOffs(64, rowV).addBox(-3.6F, 0.0F, -3.6F, 7.2F, 1.8F, 7.2F), PartPose.ZERO);
					bottle.addOrReplaceChild("stem", CubeListBuilder.create().texOffs(64, rowV).addBox(-1.8F, 1.8F, -1.8F, 3.6F, 3.2F, 3.6F), PartPose.ZERO);
					bottle.addOrReplaceChild("low", CubeListBuilder.create().texOffs(0, rowV).addBox(-3.4F, 5.0F, -3.4F, 6.8F, 5.5F, 6.8F), PartPose.rotation(0.0F, (float) (Math.PI * 0.25), 0.0F));
					bottle.addOrReplaceChild("mid", CubeListBuilder.create().texOffs(0, rowV).addBox(-4.8F, 9.5F, -4.4F, 9.6F, 8.5F, 8.8F), PartPose.ZERO);
					bottle.addOrReplaceChild("mid_r", CubeListBuilder.create().texOffs(0, rowV).addBox(-4.4F, 10.0F, -4.4F, 8.8F, 7.5F, 8.8F), PartPose.rotation(0.0F, (float) (Math.PI * 0.25), 0.0F));
					bottle.addOrReplaceChild("shoulder", CubeListBuilder.create().texOffs(0, rowV).addBox(-3.6F, 17.5F, -3.6F, 7.2F, 3.5F, 7.2F), PartPose.rotation(0.0F, (float) (Math.PI * 0.25), 0.0F));
					// 精致纤细长颈 + 古铜颈环 + 红宝石花苞塞
					bottle.addOrReplaceChild("neck", CubeListBuilder.create().texOffs(64, rowV).addBox(-1.7F, 20.5F, -1.7F, 3.4F, 7.5F, 3.4F), PartPose.ZERO);
					bottle.addOrReplaceChild("collar", CubeListBuilder.create().texOffs(64, rowV).addBox(-2.8F, 26.8F, -2.8F, 5.6F, 1.5F, 5.6F), PartPose.ZERO);
					bottle.addOrReplaceChild("stopper", CubeListBuilder.create().texOffs(192, rowV).addBox(-2.3F, 28.3F, -2.3F, 4.6F, 5.2F, 4.6F), PartPose.rotation(0.0F, (float) (Math.PI * 0.25), 0.0F));
					// 3 片精致微玫瑰花瓣轻盈环绕细瓶
					for (int i = 0; i < 3; i++) {
						float a = (float) (Math.PI * 2.0 * i / 3.0);
						PartDefinition arm = orbit.addOrReplaceChild("p_" + i, CubeListBuilder.create(), PartPose.rotation(0.0F, a, 0.0F));
						addCurvedQuad(arm, "petal", 128, rowV, 0.09F, 0.14F, 0.0F, -1.0F, 9.2F, 0.35F, 0.25F, 0.0F, 0.28F);
					}
				}
				case SLUMBER -> {
					// 2. 眠花凝露：星月长颈泪滴安神细瓶（精致紫晶泪滴瓶肚 + 纤细长颈 + 超细银月弯弧 + 星钻晶塞）
					bottle.addOrReplaceChild("base", CubeListBuilder.create().texOffs(64, rowV).addBox(-3.2F, 0.0F, -3.2F, 6.4F, 1.8F, 6.4F), PartPose.ZERO);
					bottle.addOrReplaceChild("bulb_a", CubeListBuilder.create().texOffs(0, rowV).addBox(-4.8F, 1.8F, -4.8F, 9.6F, 11.5F, 9.6F), PartPose.ZERO);
					bottle.addOrReplaceChild("bulb_b", CubeListBuilder.create().texOffs(0, rowV).addBox(-4.8F, 3.0F, -4.8F, 9.6F, 9.2F, 9.6F), PartPose.rotation(0.0F, (float) (Math.PI * 0.25), 0.0F));
					bottle.addOrReplaceChild("taper", CubeListBuilder.create().texOffs(0, rowV).addBox(-3.2F, 12.8F, -3.2F, 6.4F, 4.2F, 6.4F), PartPose.rotation(0.0F, (float) (Math.PI * 0.25), 0.0F));
					bottle.addOrReplaceChild("neck", CubeListBuilder.create().texOffs(64, rowV).addBox(-1.6F, 17.0F, -1.6F, 3.2F, 10.5F, 3.2F), PartPose.ZERO);
					bottle.addOrReplaceChild("collar", CubeListBuilder.create().texOffs(64, rowV).addBox(-2.7F, 26.2F, -2.7F, 5.4F, 1.4F, 5.4F), PartPose.ZERO);
					bottle.addOrReplaceChild("stopper", CubeListBuilder.create().texOffs(192, rowV).addBox(-2.0F, 27.6F, -2.0F, 4.0F, 5.5F, 4.0F), PartPose.rotation(0.0F, (float) (Math.PI * 0.25), 0.0F));
					// 超细银紫弯月丝弧轻拥细瓶一侧（纤细优雅，不厚重！）
					PartDefinition moon = bottle.addOrReplaceChild("moon_arc", CubeListBuilder.create(), PartPose.offset(0.0F, 11.0F, 0.0F));
					for (int m = 0; m < 7; m++) {
						float a = (float) (Math.PI * 0.58 + m * 0.36);
						float th = 1.2F + 0.85F * Mth.sin((m / 6.0F) * (float) Math.PI);
						moon.addOrReplaceChild("m_" + m,
								CubeListBuilder.create().texOffs(64, rowV).addBox(-th * 0.5F, -th * 0.5F, -0.9F, th, th, 1.8F),
								PartPose.offsetAndRotation(Mth.cos(a) * 9.2F, Mth.sin(a) * 10.2F, 0.0F, 0.0F, 0.0F, a)
						);
					}
					for (int i = 0; i < 3; i++) {
						float a = (float) (Math.PI * 2.0 * i / 3.0);
						orbit.addOrReplaceChild("star_" + i,
								CubeListBuilder.create().texOffs(192, rowV).addBox(-1.0F, -1.0F, -1.0F, 2.0F, 2.0F, 2.0F),
								PartPose.offsetAndRotation(Mth.cos(a) * 10.0F, (i - 1) * 4.5F, Mth.sin(a) * 10.0F, 0.6F, a, 0.6F)
						);
					}
				}
				case ORCHID -> {
					// 3. 幽兰凝露：超纤细笛形蝶翼晨露瓶（极纤优雅天青管瓶 + 金细环 + 瓶肩精致冰蓝蝶翼 + 纤尖晶塞）
					bottle.addOrReplaceChild("base", CubeListBuilder.create().texOffs(64, rowV).addBox(-3.0F, 0.0F, -3.0F, 6.0F, 1.8F, 6.0F), PartPose.ZERO);
					bottle.addOrReplaceChild("flute_low", CubeListBuilder.create().texOffs(0, rowV).addBox(-3.8F, 1.8F, -3.8F, 7.6F, 11.0F, 7.6F), PartPose.ZERO);
					bottle.addOrReplaceChild("flute_mid", CubeListBuilder.create().texOffs(0, rowV).addBox(-3.5F, 3.0F, -3.5F, 7.0F, 15.0F, 7.0F), PartPose.rotation(0.0F, (float) (Math.PI * 0.25), 0.0F));
					bottle.addOrReplaceChild("flute_top", CubeListBuilder.create().texOffs(0, rowV).addBox(-2.6F, 17.5F, -2.6F, 5.2F, 4.5F, 5.2F), PartPose.ZERO);
					bottle.addOrReplaceChild("waist_gold", CubeListBuilder.create().texOffs(64, rowV).addBox(-4.2F, 11.0F, -4.2F, 8.4F, 1.4F, 8.4F), PartPose.ZERO);
					bottle.addOrReplaceChild("neck", CubeListBuilder.create().texOffs(64, rowV).addBox(-1.6F, 22.0F, -1.6F, 3.2F, 5.8F, 3.2F), PartPose.ZERO);
					bottle.addOrReplaceChild("collar", CubeListBuilder.create().texOffs(64, rowV).addBox(-2.8F, 26.8F, -2.8F, 5.6F, 1.4F, 5.6F), PartPose.ZERO);
					bottle.addOrReplaceChild("stopper", CubeListBuilder.create().texOffs(192, rowV).addBox(-1.8F, 28.2F, -1.8F, 3.6F, 6.5F, 3.6F), PartPose.rotation(0.0F, (float) (Math.PI * 0.25), 0.0F));
					// 精致轻盈的冰蓝蝴蝶兰小晶翼（纤巧优雅！）
					PartDefinition wings = bottle.addOrReplaceChild("orchid_wings", CubeListBuilder.create(), PartPose.offset(0.0F, 20.0F, 0.0F));
					addCurvedQuad(wings, "wing_lu", 128, rowV, 0.16F, 0.24F, -3.2F, 1.5F, 0.0F, 0.12F, 0.22F, 0.20F, 1.15F);
					addCurvedQuad(wings, "wing_ru", 128, rowV, 0.16F, 0.24F, 3.2F, 1.5F, 0.0F, 0.12F, 0.22F, -0.20F, -1.15F);
					addCurvedQuad(wings, "wing_ll", 128, rowV, 0.11F, 0.18F, -3.0F, -2.5F, 0.3F, 0.08F, 0.18F, 0.16F, 2.05F);
					addCurvedQuad(wings, "wing_rl", 128, rowV, 0.11F, 0.18F, 3.0F, -2.5F, 0.3F, 0.08F, 0.18F, -0.16F, -2.05F);
					for (int i = 0; i < 3; i++) {
						float a = (float) (Math.PI * 2.0 * i / 3.0);
						orbit.addOrReplaceChild("dew_" + i,
								CubeListBuilder.create().texOffs(192, rowV).addBox(-0.9F, -0.9F, -0.9F, 1.8F, 1.8F, 1.8F),
								PartPose.offset(Mth.cos(a) * 8.2F, (i - 1) * 4.0F, Mth.sin(a) * 8.2F)
						);
					}
				}
				case SUN_EMBER -> {
					// 4. 逐阳凝露：鎏金细棱纺锤太阳瓶（上下收尖的炽金纺锤细瓶 + 纤细 8 芒金丝日冕光轮 + 金钻冠塞）
					bottle.addOrReplaceChild("foot", CubeListBuilder.create().texOffs(64, rowV).addBox(-3.2F, 0.0F, -3.2F, 6.4F, 1.8F, 6.4F), PartPose.ZERO);
					bottle.addOrReplaceChild("spindle_low", CubeListBuilder.create().texOffs(0, rowV).addBox(-3.2F, 1.8F, -3.2F, 6.4F, 6.5F, 6.4F), PartPose.rotation(0.0F, (float) (Math.PI * 0.25), 0.0F));
					bottle.addOrReplaceChild("spindle_mid", CubeListBuilder.create().texOffs(0, rowV).addBox(-4.4F, 7.8F, -4.4F, 8.8F, 9.5F, 8.8F), PartPose.ZERO);
					bottle.addOrReplaceChild("spindle_rot", CubeListBuilder.create().texOffs(0, rowV).addBox(-4.4F, 8.4F, -4.4F, 8.8F, 8.2F, 8.8F), PartPose.rotation(0.0F, (float) (Math.PI * 0.25), 0.0F));
					bottle.addOrReplaceChild("spindle_top", CubeListBuilder.create().texOffs(0, rowV).addBox(-3.0F, 17.0F, -3.0F, 6.0F, 4.5F, 6.0F), PartPose.rotation(0.0F, (float) (Math.PI * 0.25), 0.0F));
					bottle.addOrReplaceChild("neck", CubeListBuilder.create().texOffs(64, rowV).addBox(-1.6F, 21.2F, -1.6F, 3.2F, 6.4F, 3.2F), PartPose.ZERO);
					bottle.addOrReplaceChild("collar", CubeListBuilder.create().texOffs(64, rowV).addBox(-2.8F, 26.5F, -2.8F, 5.6F, 1.4F, 5.6F), PartPose.ZERO);
					bottle.addOrReplaceChild("stopper", CubeListBuilder.create().texOffs(192, rowV).addBox(-2.2F, 27.9F, -2.2F, 4.4F, 5.4F, 4.4F), PartPose.rotation(0.0F, (float) (Math.PI * 0.25), 0.0F));
					// 精细超薄 8 芒鎏金日冕金丝轮（半径缩至 10.0，丝宽仅 1.2！）
					PartDefinition corona = orbit.addOrReplaceChild("corona_ring", CubeListBuilder.create(), PartPose.offsetAndRotation(0.0F, -3.0F, 0.0F, (float) (Math.PI * 0.5), 0.0F, 0.0F));
					addFineHaloRing(corona, "ring", 8, 9.8F, 5.8F, 1.2F, 64, rowV);
					for (int r = 0; r < 8; r++) {
						float a = (float) (Math.PI * 2.0 * r / 8.0);
						corona.addOrReplaceChild("ray_" + r,
								CubeListBuilder.create().texOffs(192, rowV).addBox(-0.85F, -0.75F, 0.0F, 1.7F, 1.5F, 3.6F),
								PartPose.offsetAndRotation(Mth.cos(a) * 9.8F, 0.0F, Mth.sin(a) * 9.8F, 0.0F, -a + (float) (Math.PI * 0.5), 0.0F)
						);
					}
				}
				case WITHER_CURSE -> {
					// 5. 枯荣凝露：冥夜细尖魂火长瓶（纤长菱尖黑曜细瓶 + 跃动青蓝魂火芯 + 双重极细逆旋幽青符文丝环 + 尖冠塞）
					bottle.addOrReplaceChild("tip_bot", CubeListBuilder.create().texOffs(0, rowV).addBox(-2.2F, 0.5F, -2.2F, 4.4F, 5.5F, 4.4F), PartPose.rotation(0.0F, (float) (Math.PI * 0.25), 0.0F));
					bottle.addOrReplaceChild("body_low", CubeListBuilder.create().texOffs(0, rowV).addBox(-3.8F, 5.5F, -3.8F, 7.6F, 8.0F, 7.6F), PartPose.rotation(0.0F, (float) (Math.PI * 0.25), 0.0F));
					bottle.addOrReplaceChild("body_up", CubeListBuilder.create().texOffs(0, rowV).addBox(-4.2F, 12.5F, -4.2F, 8.4F, 6.5F, 8.4F), PartPose.rotation(0.0F, (float) (Math.PI * 0.25), 0.0F));
					bottle.addOrReplaceChild("soul_core", CubeListBuilder.create().texOffs(192, rowV).addBox(-2.6F, 11.5F, -2.6F, 5.2F, 6.8F, 5.2F), PartPose.rotation(0.35F, 0.78F, 0.35F));
					bottle.addOrReplaceChild("body_cap", CubeListBuilder.create().texOffs(64, rowV).addBox(-3.0F, 18.8F, -3.0F, 6.0F, 3.2F, 6.0F), PartPose.rotation(0.0F, (float) (Math.PI * 0.25), 0.0F));
					bottle.addOrReplaceChild("neck", CubeListBuilder.create().texOffs(64, rowV).addBox(-1.5F, 21.8F, -1.5F, 3.0F, 6.2F, 3.0F), PartPose.ZERO);
					bottle.addOrReplaceChild("collar", CubeListBuilder.create().texOffs(64, rowV).addBox(-2.5F, 26.8F, -2.5F, 5.0F, 1.3F, 5.0F), PartPose.ZERO);
					bottle.addOrReplaceChild("stopper", CubeListBuilder.create().texOffs(192, rowV).addBox(-1.8F, 28.1F, -1.8F, 3.6F, 6.5F, 3.6F), PartPose.rotation(0.0F, (float) (Math.PI * 0.25), 0.0F));
					// 双层超细倾斜逆旋幽青符文丝环（厚度仅 1.0，极其精致！）
					PartDefinition ring1 = orbit.addOrReplaceChild("r1", CubeListBuilder.create(), PartPose.offsetAndRotation(0.0F, -2.0F, 0.0F, 0.42F, 0.0F, 0.28F));
					addFineHaloRing(ring1, "a", 8, 9.6F, 5.4F, 1.0F, 192, rowV);
					PartDefinition orbit2 = bottle.addOrReplaceChild("orbit_halo_2", CubeListBuilder.create(), PartPose.offset(0.0F, 14.0F, 0.0F));
					PartDefinition ring2 = orbit2.addOrReplaceChild("r2", CubeListBuilder.create(), PartPose.rotation(-0.46F, 0.0F, -0.32F));
					addFineHaloRing(ring2, "b", 8, 8.2F, 4.6F, 0.9F, 64, rowV);
				}
			}
			return LayerDefinition.create(mesh, 256, 256);
		}

		@Override
		public void setupAnim(FloralRelicRenderState state) {
			this.resetPose();
			float t = state.animTimeSec();
			this.bodyGroup.y += Mth.sin(t * 2.0F) * 1.1F;
			float speed = (this.type == FlowerCoreType.SUN_EMBER && !state.sunInDaylight()) ? 0.35F : 1.0F;
			if (this.type == FlowerCoreType.SUN_EMBER) {
				this.orbitHalo.zRot = t * 0.85F * speed;
			} else {
				this.orbitHalo.yRot = t * 1.05F * speed;
			}
			if (this.orbitHalo2 != null) {
				this.orbitHalo2.yRot = -t * 1.35F;
			}
		}
	}

	// =========================================================================
	// 3. SPRING BREATH CRYSTAL 3D SPIRE MODEL (Sleek Double-Terminated Emerald Crystal!)
	// =========================================================================
	public static final class SpringCrystalModel extends Model<FloralRelicRenderState> {
		private final ModelPart spire;
		private final ModelPart goldRing;
		private final ModelPart leafOrbit;
		private final ModelPart[] motes = new ModelPart[4];

		public SpringCrystalModel(ModelPart root) {
			super(root, RenderTypes::entityCutout);
			this.spire = root.getChild("spire");
			this.goldRing = this.spire.getChild("gold_ring");
			this.leafOrbit = this.spire.getChild("leaf_orbit");
			for (int i = 0; i < 4; i++) {
				this.motes[i] = this.spire.getChild("smote_" + i);
			}
		}

		public static LayerDefinition createLayerDefinition() {
			MeshDefinition mesh = new MeshDefinition();
			PartDefinition root = mesh.getRoot();

			PartDefinition spire = root.addOrReplaceChild("spire", CubeListBuilder.create(), PartPose.offset(0.0F, -17.0F, 0.0F));

			// 修长优雅的双尖多棱翡翠晶柱（更精巧的晶石比例！）
			spire.addOrReplaceChild("bot_tip", CubeListBuilder.create().texOffs(0, 0).addBox(-3.0F, 2.0F, -3.0F, 6.0F, 6.5F, 6.0F), PartPose.rotation(0.0F, (float) (Math.PI * 0.25), 0.0F));
			spire.addOrReplaceChild("prism_a", CubeListBuilder.create().texOffs(0, 0).addBox(-6.0F, 8.0F, -6.0F, 12.0F, 19.0F, 12.0F), PartPose.ZERO);
			spire.addOrReplaceChild("prism_b", CubeListBuilder.create().texOffs(0, 0).addBox(-6.0F, 9.0F, -6.0F, 12.0F, 17.0F, 12.0F), PartPose.rotation(0.0F, (float) (Math.PI * 0.25), 0.0F));
			spire.addOrReplaceChild("top_tip", CubeListBuilder.create().texOffs(0, 0).addBox(-3.2F, 26.8F, -3.2F, 6.4F, 6.8F, 6.4F), PartPose.rotation(0.0F, (float) (Math.PI * 0.25), 0.0F));
			spire.addOrReplaceChild("top_point", CubeListBuilder.create().texOffs(0, 0).addBox(-1.6F, 33.2F, -1.6F, 3.2F, 3.5F, 3.2F), PartPose.ZERO);

			// 超细斜倾鎏金花藤环
			PartDefinition ringHolder = spire.addOrReplaceChild("gold_ring", CubeListBuilder.create(), PartPose.offsetAndRotation(0.0F, 17.5F, 0.0F, 0.36F, 0.0F, 0.22F));
			addFineHaloRing(ringHolder, "gr", 10, 11.4F, 5.4F, 1.3F, 128, 0);

			// 3 片环绕生机翡翠春叶
			PartDefinition leaves = spire.addOrReplaceChild("leaf_orbit", CubeListBuilder.create(), PartPose.offset(0.0F, 16.0F, 0.0F));
			for (int i = 0; i < 3; i++) {
				float a = (float) (Math.PI * 2.0 * i / 3.0);
				PartDefinition arm = leaves.addOrReplaceChild("larm_" + i, CubeListBuilder.create(), PartPose.rotation(0.0F, a, 0.0F));
				arm.addOrReplaceChild("leaf",
						CubeListBuilder.create().texOffs(192, 0).addBox(-32.0F, 0.0F, 0.0F, 64.0F, 64.0F, 0.0F, QUAD_FACE),
						PartPose.offsetAndRotation(0.0F, -3.0F + i * 2.2F, 11.5F, 0.42F, 0.0F, 0.38F).scaled(0.13F, 0.16F, 1.0F)
				);
			}

			// 4 颗升腾翠白春息微光
			for (int m = 0; m < 4; m++) {
				float a = (float) (Math.PI * 0.5 * m + 0.5);
				spire.addOrReplaceChild("smote_" + m,
						CubeListBuilder.create().texOffs(0, 0).addBox(-1.1F, -1.1F, -1.1F, 2.2F, 2.2F, 2.2F),
						PartPose.offset(Mth.cos(a) * 10.5F, 9.0F + m * 5.0F, Mth.sin(a) * 10.5F)
				);
			}

			return LayerDefinition.create(mesh, 256, 256);
		}

		@Override
		public void setupAnim(FloralRelicRenderState state) {
			this.resetPose();
			float t = state.animTimeSec();
			this.spire.y += Mth.sin(t * 2.1F) * 1.4F;
			this.goldRing.yRot = t * 1.1F;
			this.leafOrbit.yRot = -t * 0.85F;
			for (int i = 0; i < 4; i++) {
				float phase = (t * 0.42F + i * 0.25F) % 1.0F;
				this.motes[i].y += phase * 13.0F;
				float sc = Mth.sin(phase * (float) Math.PI) * 1.15F;
				this.motes[i].xScale = sc;
				this.motes[i].yScale = sc;
				this.motes[i].zScale = sc;
			}
		}
	}
}

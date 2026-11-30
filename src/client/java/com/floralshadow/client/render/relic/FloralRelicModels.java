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
 * M3-B5 11 件花艺圣物（5 花尘 + 5 凝露 + 春息结晶）4× 高精动态 3D 模型库（64 单位 = 1 方块）：
 * - 严守「开放式雕花托架 + 发光晶芯 + 零厚度 Alpha 丝绸花瓣/叶片」管线，彻底杜绝半透明盒子发雾；
 * - 5 种花尘：无容器叶片/月弧/炎莲托起的立体晶粉堆 + 公转微花瓣 + 升腾星尘；
 * - 5 种凝露：5 款截然不同的宝石香水圣瓶（红棘心形杯 / 眠花弯月圆球 / 幽兰蝶翼泪滴 / 逐阳日冕金轮 / 枯荣冥夜双环魂瓶）；
 * - 春息结晶：双尖多棱翡翠晶柱 + 逆旋鎏金藤环 + 环绕嫩绿春叶 + 升腾生机微光。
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

	/** 绕圆环拼出一圈 8/10 瓣精细金属/符文装饰光环。 */
	private static void addHaloRing(
			PartDefinition parent, String prefix,
			int segments, float radius, float segW, float segH, float segD,
			int texU, int texV
	) {
		for (int i = 0; i < segments; i++) {
			float ang = (float) (Math.PI * 2.0 * i / segments);
			float sx = Mth.cos(ang) * radius;
			float sz = Mth.sin(ang) * radius;
			parent.addOrReplaceChild(
					prefix + "_" + i,
					CubeListBuilder.create().texOffs(texU, texV)
							.addBox(-segW * 0.5F, -segH * 0.5F, -segD * 0.5F, segW, segH, segD),
					PartPose.offsetAndRotation(sx, 0.0F, sz, 0.0F, -ang + (float) (Math.PI * 0.5), 0.0F)
			);
		}
	}

	// =========================================================================
	// 1. FIVE BESPOKE 3D FLOWER DUSTS (No Bottle! Leaf/Crescent Cradled Pollen!)
	// =========================================================================
	public static final class FlowerDustModel extends Model<FloralRelicRenderState> {
		private final ModelPart rootGroup;
		private final ModelPart orbitPetals;
		private final ModelPart[] motes = new ModelPart[5];

		public FlowerDustModel(ModelPart root) {
			super(root, RenderTypes::entityCutout);
			this.rootGroup = root.getChild("group");
			this.orbitPetals = this.rootGroup.getChild("orbit_petals");
			for (int i = 0; i < 5; i++) {
				this.motes[i] = this.rootGroup.getChild("mote_" + i);
			}
		}

		public static LayerDefinition createLayerDefinition(FlowerCoreType type) {
			MeshDefinition mesh = new MeshDefinition();
			PartDefinition root = mesh.getRoot();
			int rowV = type.id() * 48; // 0, 48, 96, 144, 192 in relic_dusts.png

			PartDefinition group = root.addOrReplaceChild("group", CubeListBuilder.create(), PartPose.offset(0.0F, -10.0F, 0.0F));

			// 1. 立体多层璀璨晶粉尖堆（底座 + 中层错角 + 尖顶 + 4 颗散落晶粒）
			group.addOrReplaceChild("mound_base",
					CubeListBuilder.create().texOffs(0, rowV).addBox(-13.0F, 0.0F, -13.0F, 26.0F, 6.0F, 26.0F),
					PartPose.ZERO
			);
			group.addOrReplaceChild("mound_base_rot",
					CubeListBuilder.create().texOffs(0, rowV).addBox(-11.5F, 1.0F, -11.5F, 23.0F, 7.0F, 23.0F),
					PartPose.rotation(0.0F, (float) (Math.PI * 0.25), 0.0F)
			);
			group.addOrReplaceChild("mound_mid",
					CubeListBuilder.create().texOffs(0, rowV).addBox(-9.0F, 6.0F, -9.0F, 18.0F, 8.0F, 18.0F),
					PartPose.rotation(0.0F, 0.35F, 0.0F)
			);
			group.addOrReplaceChild("mound_peak",
					CubeListBuilder.create().texOffs(0, rowV).addBox(-5.2F, 13.0F, -5.2F, 10.4F, 7.0F, 10.4F),
					PartPose.rotation(0.0F, (float) (Math.PI * 0.25), 0.0F)
			);
			group.addOrReplaceChild("mound_tip",
					CubeListBuilder.create().texOffs(192, rowV).addBox(-2.6F, 19.0F, -2.6F, 5.2F, 4.5F, 5.2F),
					PartPose.rotation(0.0F, 0.2F, 0.0F)
			);
			// 四周散落小晶粒
			for (int g = 0; g < 4; g++) {
				float a = (float) (Math.PI * 0.5 * g + 0.45);
				group.addOrReplaceChild("grain_" + g,
						CubeListBuilder.create().texOffs(192, rowV).addBox(-2.2F, 0.0F, -2.2F, 4.4F, 3.0F, 4.4F),
						PartPose.offsetAndRotation(Mth.cos(a) * 15.5F, 0.0F, Mth.sin(a) * 15.5F, 0.0F, a, 0.0F)
				);
			}

			// 2. 五种花尘各自专属的底托植物造型（叶子托 / 弯月托 / 兰叶舟 / 烈焰莲托 / 暗影枯叶）
			int leafCount = switch (type) {
				case ORCHID -> 2;     // 修长双兰叶舟
				case SUN_EMBER -> 6;  // 六瓣烈焰莲托
				case SLUMBER -> 4;    // 紫梦星月托
				default -> 4;         // 四向玫瑰叶 / 暗影枯叶
			};
			for (int l = 0; l < leafCount; l++) {
				float ang = (float) (Math.PI * 2.0 * l / leafCount) + (type == FlowerCoreType.ORCHID ? 0.0F : 0.4F);
				float sx = (type == FlowerCoreType.ORCHID) ? 0.34F : (type == FlowerCoreType.SUN_EMBER ? 0.22F : 0.28F);
				float sy = (type == FlowerCoreType.ORCHID) ? 0.62F : 0.48F;
				PartDefinition holder = group.addOrReplaceChild("cradle_" + l, CubeListBuilder.create(), PartPose.rotation(0.0F, ang, 0.0F));
				addCurvedQuad(holder, "leaf", 64, rowV, sx, sy, 0.0F, 1.0F, 4.0F, 1.38F, -0.35F, 0.0F, 0.0F);
			}
			// 眠花尘额外加一弯优雅银紫星月托弧
			if (type == FlowerCoreType.SLUMBER) {
				PartDefinition crescent = group.addOrReplaceChild("slumber_arc", CubeListBuilder.create(), PartPose.offset(0.0F, 4.0F, 0.0F));
				for (int c = 0; c < 6; c++) {
					float a = -1.2F + c * 0.48F;
					crescent.addOrReplaceChild("arc_" + c,
							CubeListBuilder.create().texOffs(192, rowV).addBox(-2.0F, -2.0F, -2.0F, 4.0F, 4.0F, 4.0F),
							PartPose.offsetAndRotation(Mth.cos(a) * 18.0F, -Mth.cos(a * 0.9F) * 4.0F + 2.0F, Mth.sin(a) * 18.0F, 0.0F, -a, 0.0F)
					);
				}
			}

			// 3. 绕花尘堆轻柔公转的三片精致 3D 丝绸微花瓣
			PartDefinition orbit = group.addOrReplaceChild("orbit_petals", CubeListBuilder.create(), PartPose.offset(0.0F, 16.0F, 0.0F));
			for (int p = 0; p < 3; p++) {
				float a = (float) (Math.PI * 2.0 * p / 3.0);
				PartDefinition arm = orbit.addOrReplaceChild("p_arm_" + p, CubeListBuilder.create(), PartPose.rotation(0.0F, a, 0.0F));
				addCurvedQuad(arm, "petal", 128, rowV, 0.16F, 0.24F, 0.0F, (p - 1) * 3.0F, 14.5F, 0.52F, 0.28F, 0.0F, 0.35F);
			}

			// 4. 5 颗从花尘堆上方升腾呼吸的璀璨花粉微粒
			for (int m = 0; m < 5; m++) {
				float a = (float) (Math.PI * 2.0 * m / 5.0);
				group.addOrReplaceChild("mote_" + m,
						CubeListBuilder.create().texOffs(192, rowV).addBox(-1.6F, -1.6F, -1.6F, 3.2F, 3.2F, 3.2F),
						PartPose.offset(Mth.cos(a) * (7.0F + (m % 2) * 4.5F), 20.0F + m * 2.2F, Mth.sin(a) * (7.0F + (m % 2) * 4.5F))
				);
			}

			return LayerDefinition.create(mesh, 256, 256);
		}

		@Override
		public void setupAnim(FloralRelicRenderState state) {
			this.resetPose();
			float t = state.animTimeSec();
			this.rootGroup.y += Mth.sin(t * 2.2F) * 1.4F;
			this.orbitPetals.yRot = t * 1.15F;
			for (int i = 0; i < 5; i++) {
				float phase = ((t * 0.45F + i * 0.2F) % 1.0F);
				this.motes[i].y += phase * 11.0F;
				float sc = Mth.sin(phase * (float) Math.PI) * 1.15F;
				this.motes[i].xScale = sc;
				this.motes[i].yScale = sc;
				this.motes[i].zScale = sc;
				this.motes[i].yRot = t * 2.4F + i;
			}
		}
	}

	// =========================================================================
	// 2. FIVE BESPOKE 3D BLOSSOM DEW JEWELED PERFUME BOTTLES (Zero Foggy Boxes!)
	// =========================================================================
	public static final class BlossomDewModel extends Model<FloralRelicRenderState> {
		private final FlowerCoreType type;
		private final ModelPart bodyGroup;
		private final ModelPart orbitHalo;
		private final ModelPart orbitHalo2; // optional for Wither Curse twin rings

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

			PartDefinition bottle = root.addOrReplaceChild("bottle", CubeListBuilder.create(), PartPose.offset(0.0F, -18.0F, 0.0F));
			PartDefinition orbit = bottle.addOrReplaceChild("orbit_halo", CubeListBuilder.create(), PartPose.offset(0.0F, 18.0F, 0.0F));

			switch (type) {
				case REDTHORN -> {
					// 1. 红棘凝露：绯红心形宝石香水杯（古铜荆棘杯座 + 双瓣心形宽肩瓶身 + 玫瑰花苞晶塞）
					bottle.addOrReplaceChild("foot_base", CubeListBuilder.create().texOffs(64, rowV).addBox(-9.0F, 0.0F, -9.0F, 18.0F, 3.0F, 18.0F), PartPose.ZERO);
					bottle.addOrReplaceChild("foot_stem", CubeListBuilder.create().texOffs(64, rowV).addBox(-4.5F, 3.0F, -4.5F, 9.0F, 4.0F, 9.0F), PartPose.ZERO);
					// 心形下尖 -> 宽肩双瓣红宝石瓶体
					bottle.addOrReplaceChild("heart_low", CubeListBuilder.create().texOffs(0, rowV).addBox(-7.5F, 7.0F, -6.5F, 15.0F, 6.0F, 13.0F), PartPose.ZERO);
					bottle.addOrReplaceChild("heart_mid", CubeListBuilder.create().texOffs(0, rowV).addBox(-12.5F, 12.0F, -8.0F, 25.0F, 9.0F, 16.0F), PartPose.ZERO);
					bottle.addOrReplaceChild("heart_lobe_l", CubeListBuilder.create().texOffs(0, rowV).addBox(-13.0F, 19.0F, -7.2F, 12.0F, 6.5F, 14.4F), PartPose.ZERO);
					bottle.addOrReplaceChild("heart_lobe_r", CubeListBuilder.create().texOffs(0, rowV).addBox(1.0F, 19.0F, -7.2F, 12.0F, 6.5F, 14.4F), PartPose.ZERO);
					// 古铜雕花瓶颈与红玫瑰花苞晶塞
					bottle.addOrReplaceChild("neck", CubeListBuilder.create().texOffs(64, rowV).addBox(-4.5F, 24.5F, -4.5F, 9.0F, 6.0F, 9.0F), PartPose.ZERO);
					bottle.addOrReplaceChild("collar", CubeListBuilder.create().texOffs(64, rowV).addBox(-6.5F, 29.0F, -6.5F, 13.0F, 2.5F, 13.0F), PartPose.ZERO);
					bottle.addOrReplaceChild("stopper", CubeListBuilder.create().texOffs(192, rowV).addBox(-4.8F, 31.5F, -4.8F, 9.6F, 7.5F, 9.6F), PartPose.rotation(0.0F, (float) (Math.PI * 0.25), 0.0F));
					// 绕心形瓶身缓旋的 4 片绯红微玫瑰瓣
					for (int i = 0; i < 4; i++) {
						float a = (float) (Math.PI * 0.5 * i);
						PartDefinition arm = orbit.addOrReplaceChild("p_" + i, CubeListBuilder.create(), PartPose.rotation(0.0F, a, 0.0F));
						addCurvedQuad(arm, "petal", 128, rowV, 0.16F, 0.26F, 0.0F, -2.0F, 16.0F, 0.35F, 0.30F, 0.0F, 0.25F);
					}
				}
				case SLUMBER -> {
					// 2. 眠花凝露：星月圆肚安神露瓶（三轴交叠紫晶满月球 + 银紫新月环抱托架 + 弯月晶塞）
					bottle.addOrReplaceChild("orb_a", CubeListBuilder.create().texOffs(0, rowV).addBox(-11.0F, 7.0F, -11.0F, 22.0F, 22.0F, 22.0F), PartPose.ZERO);
					bottle.addOrReplaceChild("orb_b", CubeListBuilder.create().texOffs(0, rowV).addBox(-12.5F, 10.5F, -9.0F, 25.0F, 15.0F, 18.0F), PartPose.ZERO);
					bottle.addOrReplaceChild("orb_c", CubeListBuilder.create().texOffs(0, rowV).addBox(-9.0F, 10.5F, -12.5F, 18.0F, 15.0F, 25.0F), PartPose.ZERO);
					// 银紫新月怀抱托架（绕左侧至底部半弧）
					PartDefinition moon = bottle.addOrReplaceChild("moon_cradle", CubeListBuilder.create(), PartPose.offset(0.0F, 18.0F, 0.0F));
					for (int m = 0; m < 7; m++) {
						float a = (float) (Math.PI * 0.62 + m * 0.36);
						float thick = 3.2F + 2.4F * Mth.sin((m / 6.0F) * (float) Math.PI);
						moon.addOrReplaceChild("m_" + m,
								CubeListBuilder.create().texOffs(64, rowV).addBox(-thick * 0.5F, -thick * 0.5F, -2.5F, thick, thick, 5.0F),
								PartPose.offsetAndRotation(Mth.cos(a) * 16.8F, Mth.sin(a) * 16.8F, 0.0F, 0.0F, 0.0F, a)
						);
					}
					bottle.addOrReplaceChild("neck", CubeListBuilder.create().texOffs(64, rowV).addBox(-4.2F, 28.5F, -4.2F, 8.4F, 5.0F, 8.4F), PartPose.ZERO);
					bottle.addOrReplaceChild("collar", CubeListBuilder.create().texOffs(64, rowV).addBox(-6.0F, 32.0F, -6.0F, 12.0F, 2.2F, 12.0F), PartPose.ZERO);
					bottle.addOrReplaceChild("stopper", CubeListBuilder.create().texOffs(192, rowV).addBox(-4.0F, 34.2F, -4.0F, 8.0F, 6.8F, 8.0F), PartPose.rotation(0.0F, (float) (Math.PI * 0.25), 0.0F));
					// 环绕圆球缓旋的 4 颗梦幻星辰微光
					for (int i = 0; i < 4; i++) {
						float a = (float) (Math.PI * 0.5 * i);
						orbit.addOrReplaceChild("star_" + i,
								CubeListBuilder.create().texOffs(192, rowV).addBox(-2.0F, -2.0F, -2.0F, 4.0F, 4.0F, 4.0F),
								PartPose.offsetAndRotation(Mth.cos(a) * 18.5F, (i % 2 == 0 ? 5.0F : -5.0F), Mth.sin(a) * 18.5F, 0.6F, a, 0.6F)
						);
					}
				}
				case ORCHID -> {
					// 3. 幽兰凝露：蝶翼修长晨露圣瓶（修长泪滴天青瓶 + 瓶肩左右展翅四片半透明冰蓝蝶翼 + 兰蕾晶塞）
					bottle.addOrReplaceChild("base", CubeListBuilder.create().texOffs(64, rowV).addBox(-7.0F, 0.0F, -7.0F, 14.0F, 3.0F, 14.0F), PartPose.ZERO);
					bottle.addOrReplaceChild("spire_low", CubeListBuilder.create().texOffs(0, rowV).addBox(-8.5F, 3.0F, -8.5F, 17.0F, 10.0F, 17.0F), PartPose.ZERO);
					bottle.addOrReplaceChild("spire_mid", CubeListBuilder.create().texOffs(0, rowV).addBox(-7.0F, 13.0F, -7.0F, 14.0F, 10.0F, 14.0F), PartPose.rotation(0.0F, (float) (Math.PI * 0.25), 0.0F));
					bottle.addOrReplaceChild("spire_top", CubeListBuilder.create().texOffs(0, rowV).addBox(-5.0F, 22.0F, -5.0F, 10.0F, 7.0F, 10.0F), PartPose.ZERO);
					bottle.addOrReplaceChild("collar", CubeListBuilder.create().texOffs(64, rowV).addBox(-6.2F, 28.0F, -6.2F, 12.4F, 2.8F, 12.4F), PartPose.ZERO);
					bottle.addOrReplaceChild("stopper", CubeListBuilder.create().texOffs(192, rowV).addBox(-3.6F, 30.8F, -3.6F, 7.2F, 9.5F, 7.2F), PartPose.rotation(0.0F, (float) (Math.PI * 0.25), 0.0F));
					// 瓶肩两侧展开两对精致冰蓝蝴蝶兰晶翼（Alpha 透空零厚度羽翼！）
					PartDefinition wings = bottle.addOrReplaceChild("orchid_wings", CubeListBuilder.create(), PartPose.offset(0.0F, 22.0F, 0.0F));
					addCurvedQuad(wings, "wing_lu", 128, rowV, 0.28F, 0.42F, -6.0F, 2.0F, 0.0F, 0.15F, 0.25F, 0.25F, 1.15F);
					addCurvedQuad(wings, "wing_ru", 128, rowV, 0.28F, 0.42F, 6.0F, 2.0F, 0.0F, 0.15F, 0.25F, -0.25F, -1.15F);
					addCurvedQuad(wings, "wing_ll", 128, rowV, 0.20F, 0.30F, -5.5F, -4.0F, 0.5F, 0.10F, 0.20F, 0.20F, 2.05F);
					addCurvedQuad(wings, "wing_rl", 128, rowV, 0.20F, 0.30F, 5.5F, -4.0F, 0.5F, 0.10F, 0.20F, -0.20F, -2.05F);
					// 环绕清泉露珠
					for (int i = 0; i < 4; i++) {
						float a = (float) (Math.PI * 0.5 * i);
						orbit.addOrReplaceChild("dew_" + i,
								CubeListBuilder.create().texOffs(192, rowV).addBox(-1.8F, -1.8F, -1.8F, 3.6F, 3.6F, 3.6F),
								PartPose.offset(Mth.cos(a) * 14.5F, (i - 1.5F) * 4.0F, Mth.sin(a) * 14.5F)
						);
					}
				}
				case SUN_EMBER -> {
					// 4. 逐阳凝露：炽阳日冕太阳圣瓶（八棱炽金太阳瓶 + 外围旋转 8 芒鎏金日冕光轮 + 太阳神冠塞）
					bottle.addOrReplaceChild("sun_core", CubeListBuilder.create().texOffs(0, rowV).addBox(-9.5F, 9.0F, -9.5F, 19.0F, 19.0F, 19.0F), PartPose.ZERO);
					bottle.addOrReplaceChild("sun_rot", CubeListBuilder.create().texOffs(0, rowV).addBox(-9.5F, 9.0F, -9.5F, 19.0F, 19.0F, 19.0F), PartPose.rotation(0.0F, (float) (Math.PI * 0.25), 0.0F));
					bottle.addOrReplaceChild("base", CubeListBuilder.create().texOffs(64, rowV).addBox(-8.5F, 5.5F, -8.5F, 17.0F, 3.5F, 17.0F), PartPose.ZERO);
					bottle.addOrReplaceChild("neck", CubeListBuilder.create().texOffs(64, rowV).addBox(-4.5F, 28.0F, -4.5F, 9.0F, 4.5F, 9.0F), PartPose.ZERO);
					bottle.addOrReplaceChild("collar", CubeListBuilder.create().texOffs(64, rowV).addBox(-6.5F, 31.0F, -6.5F, 13.0F, 2.2F, 13.0F), PartPose.ZERO);
					bottle.addOrReplaceChild("stopper", CubeListBuilder.create().texOffs(192, rowV).addBox(-4.6F, 33.2F, -4.6F, 9.2F, 7.0F, 9.2F), PartPose.rotation(0.0F, (float) (Math.PI * 0.25), 0.0F));
					// 围绕瓶身正面/侧面旋转的 8 芒炽金日冕圣轮！
					PartDefinition corona = orbit.addOrReplaceChild("corona_ring", CubeListBuilder.create(), PartPose.rotation((float) (Math.PI * 0.5), 0.0F, 0.0F));
					addHaloRing(corona, "ring", 8, 16.5F, 9.5F, 2.6F, 2.6F, 64, rowV);
					for (int r = 0; r < 8; r++) {
						float a = (float) (Math.PI * 2.0 * r / 8.0);
						corona.addOrReplaceChild("ray_" + r,
								CubeListBuilder.create().texOffs(192, rowV).addBox(-2.0F, -1.6F, 0.0F, 4.0F, 3.2F, 6.5F),
								PartPose.offsetAndRotation(Mth.cos(a) * 16.5F, 0.0F, Mth.sin(a) * 16.5F, 0.0F, -a + (float) (Math.PI * 0.5), 0.0F)
						);
					}
				}
				case WITHER_CURSE -> {
					// 5. 枯荣凝露：冥夜双环魂火圣瓶（尖底菱形黑曜瓶 + 跃动青蓝魂火芯 + 双重逆旋倾斜符文环 + 暗影王冠塞）
					bottle.addOrReplaceChild("tip_bot", CubeListBuilder.create().texOffs(0, rowV).addBox(-4.5F, 2.0F, -4.5F, 9.0F, 6.0F, 9.0F), PartPose.rotation(0.0F, (float) (Math.PI * 0.25), 0.0F));
					bottle.addOrReplaceChild("body_low", CubeListBuilder.create().texOffs(0, rowV).addBox(-8.5F, 7.5F, -8.5F, 17.0F, 9.0F, 17.0F), PartPose.rotation(0.0F, (float) (Math.PI * 0.25), 0.0F));
					bottle.addOrReplaceChild("body_up", CubeListBuilder.create().texOffs(0, rowV).addBox(-10.0F, 15.0F, -10.0F, 20.0F, 8.5F, 20.0F), PartPose.rotation(0.0F, (float) (Math.PI * 0.25), 0.0F));
					bottle.addOrReplaceChild("soul_core", CubeListBuilder.create().texOffs(192, rowV).addBox(-5.2F, 14.5F, -5.2F, 10.4F, 10.4F, 10.4F), PartPose.rotation(0.4F, 0.78F, 0.4F));
					bottle.addOrReplaceChild("body_cap", CubeListBuilder.create().texOffs(64, rowV).addBox(-6.5F, 23.0F, -6.5F, 13.0F, 4.5F, 13.0F), PartPose.rotation(0.0F, (float) (Math.PI * 0.25), 0.0F));
					bottle.addOrReplaceChild("neck", CubeListBuilder.create().texOffs(64, rowV).addBox(-4.0F, 27.5F, -4.0F, 8.0F, 5.0F, 8.0F), PartPose.ZERO);
					bottle.addOrReplaceChild("stopper", CubeListBuilder.create().texOffs(192, rowV).addBox(-3.5F, 32.5F, -3.5F, 7.0F, 8.5F, 7.0F), PartPose.rotation(0.0F, (float) (Math.PI * 0.25), 0.0F));
					// 双层倾斜逆旋幽青符文光环！
					PartDefinition ring1 = orbit.addOrReplaceChild("r1", CubeListBuilder.create(), PartPose.rotation(0.42F, 0.0F, 0.28F));
					addHaloRing(ring1, "a", 8, 17.5F, 8.5F, 2.0F, 2.0F, 192, rowV);
					PartDefinition orbit2 = bottle.addOrReplaceChild("orbit_halo_2", CubeListBuilder.create(), PartPose.offset(0.0F, 18.0F, 0.0F));
					PartDefinition ring2 = orbit2.addOrReplaceChild("r2", CubeListBuilder.create(), PartPose.rotation(-0.46F, 0.0F, -0.32F));
					addHaloRing(ring2, "b", 8, 15.0F, 7.2F, 1.8F, 1.8F, 64, rowV);
				}
			}
			return LayerDefinition.create(mesh, 256, 256);
		}

		@Override
		public void setupAnim(FloralRelicRenderState state) {
			this.resetPose();
			float t = state.animTimeSec();
			this.bodyGroup.y += Mth.sin(t * 2.0F) * 1.4F;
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
	// 3. SPRING BREATH CRYSTAL 3D SPIRE MODEL (Double-Terminated Emerald Crystal!)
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

			PartDefinition spire = root.addOrReplaceChild("spire", CubeListBuilder.create(), PartPose.offset(0.0F, -20.0F, 0.0F));

			// 双尖多棱翡翠晶柱（下尖 + 粗棱柱身 + 45° 错角切面 + 上尖！）
			spire.addOrReplaceChild("bot_tip", CubeListBuilder.create().texOffs(0, 0).addBox(-4.2F, 2.0F, -4.2F, 8.4F, 7.5F, 8.4F), PartPose.rotation(0.0F, (float) (Math.PI * 0.25), 0.0F));
			spire.addOrReplaceChild("prism_a", CubeListBuilder.create().texOffs(0, 0).addBox(-8.5F, 8.5F, -8.5F, 17.0F, 23.0F, 17.0F), PartPose.ZERO);
			spire.addOrReplaceChild("prism_b", CubeListBuilder.create().texOffs(0, 0).addBox(-8.5F, 9.5F, -8.5F, 17.0F, 21.0F, 17.0F), PartPose.rotation(0.0F, (float) (Math.PI * 0.25), 0.0F));
			spire.addOrReplaceChild("top_tip", CubeListBuilder.create().texOffs(0, 0).addBox(-4.6F, 31.0F, -4.6F, 9.2F, 8.0F, 9.2F), PartPose.rotation(0.0F, (float) (Math.PI * 0.25), 0.0F));
			spire.addOrReplaceChild("top_point", CubeListBuilder.create().texOffs(0, 0).addBox(-2.2F, 38.5F, -2.2F, 4.4F, 4.0F, 4.4F), PartPose.ZERO);

			// 斜倾环抱晶腰的鎏金花藤光环
			PartDefinition ringHolder = spire.addOrReplaceChild("gold_ring", CubeListBuilder.create(), PartPose.offsetAndRotation(0.0F, 20.0F, 0.0F, 0.36F, 0.0F, 0.22F));
			addHaloRing(ringHolder, "gr", 10, 15.8F, 7.4F, 2.2F, 2.2F, 128, 0);

			// 3 片环绕生机翡翠春叶（Alpha 剪裁 64×64 叶片）
			PartDefinition leaves = spire.addOrReplaceChild("leaf_orbit", CubeListBuilder.create(), PartPose.offset(0.0F, 18.0F, 0.0F));
			for (int i = 0; i < 3; i++) {
				float a = (float) (Math.PI * 2.0 * i / 3.0);
				PartDefinition arm = leaves.addOrReplaceChild("larm_" + i, CubeListBuilder.create(), PartPose.rotation(0.0F, a, 0.0F));
				arm.addOrReplaceChild("leaf",
						CubeListBuilder.create().texOffs(192, 0).addBox(-32.0F, 0.0F, 0.0F, 64.0F, 64.0F, 0.0F, QUAD_FACE),
						PartPose.offsetAndRotation(0.0F, -4.0F + i * 3.0F, 15.5F, 0.42F, 0.0F, 0.38F).scaled(0.18F, 0.22F, 1.0F)
				);
			}

			// 4 颗升腾翠白春息微光
			for (int m = 0; m < 4; m++) {
				float a = (float) (Math.PI * 0.5 * m + 0.5);
				spire.addOrReplaceChild("smote_" + m,
						CubeListBuilder.create().texOffs(0, 0).addBox(-1.6F, -1.6F, -1.6F, 3.2F, 3.2F, 3.2F),
						PartPose.offset(Mth.cos(a) * 14.5F, 10.0F + m * 6.0F, Mth.sin(a) * 14.5F)
				);
			}

			return LayerDefinition.create(mesh, 256, 256);
		}

		@Override
		public void setupAnim(FloralRelicRenderState state) {
			this.resetPose();
			float t = state.animTimeSec();
			this.spire.y += Mth.sin(t * 2.1F) * 1.8F;
			this.goldRing.yRot = t * 1.1F;
			this.leafOrbit.yRot = -t * 0.85F;
			for (int i = 0; i < 4; i++) {
				float phase = (t * 0.42F + i * 0.25F) % 1.0F;
				this.motes[i].y += phase * 16.0F;
				float sc = Mth.sin(phase * (float) Math.PI) * 1.2F;
				this.motes[i].xScale = sc;
				this.motes[i].yScale = sc;
				this.motes[i].zScale = sc;
			}
		}
	}
}

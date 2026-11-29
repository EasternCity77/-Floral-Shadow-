package com.floralshadow.client.render.bow;

import com.floralshadow.core.FlowerCoreType;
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
 * 落芳弓 M3-A2 全六态（空弓 + 五大花神核心）高精 5 段棱角倒角流线反曲弓骨骼（128×128 UV）：
 * 每颗花神核心在共享高精流线反曲主干的基础上，拥有截然不同的弓身外挂雕塑、反曲弓梢剪影与 3D 搭弦箭矢：
 * 0. 🍃 空弓：纤细斜绕翠绿嫩藤 + 轻薄多角度舒展叶片 + 简约原木箭；
 * 1. 🌹 红棘心：鎏金荆棘护手刺冠 + 弓臂外脊锋锐后掠血红棘刃 + 血玫瑰刀刃梢 + 血棘倒钩战矛箭；
 * 2. 🥀 眠花种：柔金月牙护翼 + 星藤星饰 + 镂空 C 形弯月牙弓梢（配套独立物理摇摆星辰吊坠）+ 弯月星羽箭；
 * 3. 🪷 幽兰魄：珍珠水滴护翼 + 修长贴脊冰兰叶 + 优雅回卷水波浪花梢（配套半透明发光蝴蝶兰双翼）+ 水晶蝶羽箭；
 * 4. 🌻 逐阳烬：鎏金太阳神阶梯护盾 + 日晷刻度金鳍刃 + 锋锐双棱炽金日炎翼刃梢 + 三棱炽白太阳光枪箭；
 * 5. 🥀 枯荣咒：打破对称！不对称扭曲漆黑枯木枝杈 + 惨白骨棘 + 残缺魔爪梢 + 灵魂青鬼火长矛箭！
 */
public final class FallingBlossomBowModel extends Model<BowRenderState> {
	// 5 段流线反曲弓臂精确 FK 常量（单位：体素，1.0 = 1/16 方块）
	private static final float ROOT_Y = 2.3F;
	private static final float L1 = 2.6F;
	private static final float L2 = 2.7F;
	private static final float L3 = 2.6F;
	private static final float L4 = 2.3F;
	private static final float TIP_ANCHOR_X = 0.35F;
	private static final float TIP_ANCHOR_Y = 1.65F;

	private static final float A1_BASE = -8.0F;
	private static final float A2_REL = -14.0F;
	private static final float A3_REL = -16.0F;
	private static final float A4_REL = 20.0F;
	private static final float A5_REL = 36.0F;

	private static final float BEND_S1 = -4.5F;
	private static final float BEND_S2 = -4.0F;
	private static final float BEND_S3 = -3.0F;
	private static final float MAX_STRING_PULL = 6.4F;

	private final ModelPart upperS1, upperS2, upperS3;
	private final ModelPart lowerS1, lowerS2, lowerS3;

	// 六套核心专属弓身外挂构件组
	private final ModelPart[] emptyDecorParts;
	private final ModelPart[] redthornDecorParts;
	private final ModelPart[] slumberDecorParts;
	private final ModelPart[] orchidDecorParts;
	private final ModelPart[] sunEmberDecorParts;
	private final ModelPart[] witherDecorParts;

	// 动态悬浮微调子骨骼（枯荣悬浮黑曜石符文片 & 逐阳悬浮聚焦白金棱镜片）
	private final ModelPart[] witherFloatingShards;
	private final ModelPart[] sunFloatingPrisms;

	// 实时动态双段发光弓弦 + 6 套专属立体箭矢
	private final ModelPart upperString;
	private final ModelPart lowerString;
	private final ModelPart arrowRoot;
	private final ModelPart arrowDefault;
	private final ModelPart arrowRedthorn;
	private final ModelPart arrowSlumber;
	private final ModelPart arrowOrchid;
	private final ModelPart arrowSunEmber;
	private final ModelPart arrowWither;

	public FallingBlossomBowModel(ModelPart root) {
		super(root, RenderTypes::entityCutout);

		ModelPart grip = root.getChild("grip");

		this.upperS1 = root.getChild("upper_s1");
		this.upperS2 = this.upperS1.getChild("upper_s2");
		this.upperS3 = this.upperS2.getChild("upper_s3");
		ModelPart upperS4 = this.upperS3.getChild("upper_s4");
		ModelPart upperS5 = upperS4.getChild("upper_s5");

		this.lowerS1 = root.getChild("lower_s1");
		this.lowerS2 = this.lowerS1.getChild("lower_s2");
		this.lowerS3 = this.lowerS2.getChild("lower_s3");
		ModelPart lowerS4 = this.lowerS3.getChild("lower_s4");
		ModelPart lowerS5 = lowerS4.getChild("lower_s5");

		this.emptyDecorParts = new ModelPart[]{
				grip.getChild("grip_empty"),
				upperS1.getChild("u1_empty"), upperS2.getChild("u2_empty"), upperS4.getChild("u4_empty"), upperS5.getChild("u5_empty"),
				lowerS1.getChild("l1_empty"), lowerS2.getChild("l2_empty"), lowerS4.getChild("l4_empty"), lowerS5.getChild("l5_empty")
		};
		this.redthornDecorParts = new ModelPart[]{
				grip.getChild("grip_redthorn"),
				upperS1.getChild("u1_redthorn"), upperS2.getChild("u2_redthorn"), upperS3.getChild("u3_redthorn"), upperS5.getChild("u5_redthorn"),
				lowerS1.getChild("l1_redthorn"), lowerS2.getChild("l2_redthorn"), lowerS3.getChild("l3_redthorn"), lowerS5.getChild("l5_redthorn")
		};
		this.slumberDecorParts = new ModelPart[]{
				grip.getChild("grip_slumber"),
				upperS1.getChild("u1_slumber"), upperS2.getChild("u2_slumber"), upperS3.getChild("u3_slumber"), upperS5.getChild("u5_slumber"),
				lowerS1.getChild("l1_slumber"), lowerS2.getChild("l2_slumber"), lowerS3.getChild("l3_slumber"), lowerS5.getChild("l5_slumber")
		};
		this.orchidDecorParts = new ModelPart[]{
				grip.getChild("grip_orchid"),
				upperS1.getChild("u1_orchid"), upperS2.getChild("u2_orchid"), upperS3.getChild("u3_orchid"), upperS5.getChild("u5_orchid"),
				lowerS1.getChild("l1_orchid"), lowerS2.getChild("l2_orchid"), lowerS3.getChild("l3_orchid"), lowerS5.getChild("l5_orchid")
		};
		this.sunEmberDecorParts = new ModelPart[]{
				grip.getChild("grip_sun"),
				upperS1.getChild("u1_sun"), upperS2.getChild("u2_sun"), upperS3.getChild("u3_sun"), upperS5.getChild("u5_sun"),
				lowerS1.getChild("l1_sun"), lowerS2.getChild("l2_sun"), lowerS3.getChild("l3_sun"), lowerS5.getChild("l5_sun")
		};
		this.witherDecorParts = new ModelPart[]{
				grip.getChild("grip_wither"),
				upperS1.getChild("u1_wither"), upperS2.getChild("u2_wither"), upperS3.getChild("u3_wither"), upperS5.getChild("u5_wither"),
				lowerS1.getChild("l1_wither"), lowerS2.getChild("l2_wither"), lowerS4.getChild("l4_wither"), lowerS5.getChild("l5_wither")
		};
		this.witherFloatingShards = new ModelPart[]{
				upperS1.getChild("u1_wither").getChild("shard"),
				upperS2.getChild("u2_wither").getChild("shard"),
				lowerS1.getChild("l1_wither").getChild("shard"),
				lowerS2.getChild("l2_wither").getChild("shard")
		};
		this.sunFloatingPrisms = new ModelPart[]{
				upperS1.getChild("u1_sun").getChild("prism"),
				upperS2.getChild("u2_sun").getChild("prism"),
				lowerS1.getChild("l1_sun").getChild("prism"),
				lowerS2.getChild("l2_sun").getChild("prism")
		};

		this.upperString = root.getChild("upper_string");
		this.lowerString = root.getChild("lower_string");
		this.arrowRoot = root.getChild("arrow_root");
		this.arrowDefault = this.arrowRoot.getChild("arrow_default");
		this.arrowRedthorn = this.arrowRoot.getChild("arrow_redthorn");
		this.arrowSlumber = this.arrowRoot.getChild("arrow_slumber");
		this.arrowOrchid = this.arrowRoot.getChild("arrow_orchid");
		this.arrowSunEmber = this.arrowRoot.getChild("arrow_sun");
		this.arrowWither = this.arrowRoot.getChild("arrow_wither");
	}

	/**
	 * 纯函数 5 段正向运动学：精确计算当前弯折态下的上弓梢弦槽坐标 [tipX, tipY]，
	 * 供弓弦、眠花悬垂摇摆星坠与枯荣公转魂晶实时共享。
	 */
	public static float[] computeUpperTipAnchor(BowRenderState state) {
		float pull = state.drawing() ? Mth.clamp(state.pullProgress(), 0.0F, 1.0F) : 0.0F;
		float smoothPull = pull * pull * (3.0F - 2.0F * pull);
		float fullVibe = state.isFullCharge() ? Mth.sin(state.animTimeSec() * 40.0F) * 0.006F : 0.0F;

		float a1 = A1_BASE * Mth.DEG_TO_RAD + (smoothPull * BEND_S1) * Mth.DEG_TO_RAD + fullVibe;
		float a2 = a1 + A2_REL * Mth.DEG_TO_RAD + (smoothPull * BEND_S2) * Mth.DEG_TO_RAD;
		float a3 = a2 + A3_REL * Mth.DEG_TO_RAD + (smoothPull * BEND_S3) * Mth.DEG_TO_RAD;
		float a4 = a3 + A4_REL * Mth.DEG_TO_RAD;
		float a5 = a4 + A5_REL * Mth.DEG_TO_RAD;

		float x = 0.0F;
		float y = ROOT_Y;
		x += -L1 * Mth.sin(a1); y += L1 * Mth.cos(a1);
		x += -L2 * Mth.sin(a2); y += L2 * Mth.cos(a2);
		x += -L3 * Mth.sin(a3); y += L3 * Mth.cos(a3);
		x += -L4 * Mth.sin(a4); y += L4 * Mth.cos(a4);
		float tipX = x + TIP_ANCHOR_X * Mth.cos(a5) - TIP_ANCHOR_Y * Mth.sin(a5);
		float tipY = y + TIP_ANCHOR_X * Mth.sin(a5) + TIP_ANCHOR_Y * Mth.cos(a5);
		return new float[]{tipX, tipY};
	}

	public static LayerDefinition createLayerDefinition() {
		MeshDefinition mesh = new MeshDefinition();
		PartDefinition root = mesh.getRoot();

		// ==================== 1. 中央精雕八角握把 + 双阶护环 + 神龛托座 ====================
		PartDefinition grip = root.addOrReplaceChild("grip",
				CubeListBuilder.create()
						.texOffs(96, 32).addBox(-1.15F, -2.45F, -0.82F, 1.98F, 4.9F, 1.64F)
						.texOffs(96, 32).addBox(-0.85F, -2.45F, -1.08F, 1.38F, 4.9F, 2.16F)
						.texOffs(32, 0).addBox(-1.72F, 1.72F, -1.25F, 2.85F, 0.85F, 2.50F)
						.texOffs(32, 0).addBox(-1.45F, 2.40F, -1.02F, 2.38F, 0.52F, 2.04F)
						.texOffs(32, 0).addBox(-1.72F, -2.57F, -1.25F, 2.85F, 0.85F, 2.50F)
						.texOffs(32, 0).addBox(-1.45F, -2.92F, -1.02F, 2.38F, 0.52F, 2.04F)
						.texOffs(32, 0).addBox(-2.65F, -1.40F, -1.12F, 1.78F, 2.80F, 2.24F)
						.texOffs(32, 6).addBox(-2.98F, -0.82F, -0.78F, 0.65F, 1.64F, 1.56F),
				PartPose.ZERO
		);

		buildGripDecorations(grip);

		// ==================== 2. 上反曲 5 段棱角流线弓臂 + 6 套零雷同核心异形外挂 ====================
		PartDefinition u1 = root.addOrReplaceChild("upper_s1",
				beveledLimbCubes(1.72F, L1 + 0.30F, 1.38F, true),
				PartPose.offsetAndRotation(0.0F, ROOT_Y, 0.0F, 0.0F, 0.0F, A1_BASE * Mth.DEG_TO_RAD)
		);
		addEmptyUpperVine(u1, "u1_empty", 1.1F, 1.15F, 1.0F);
		addRedthornLimbArmorAndBud(u1, "u1_redthorn", true, L1, 1.72F, 1.38F, true, 1.0F);
		addSlumberLimbOrnament(u1, "u1_slumber", 1.2F, true, 0.82F);
		addOrchidLimbLeaf(u1, "u1_orchid", 1.15F, true, 1.0F);
		addSunOpticalRail(u1, "u1_sun", true, L1, 1.72F, 1.38F, true);
		addWitherObsidianShard(u1, "u1_wither", true, L1, 1.72F, 1.38F, 1.0F);

		PartDefinition u2 = u1.addOrReplaceChild("upper_s2",
				beveledLimbCubes(1.54F, L2 + 0.28F, 1.22F, true),
				PartPose.offsetAndRotation(0.0F, L1, 0.0F, 0.0F, 0.0F, A2_REL * Mth.DEG_TO_RAD)
		);
		addEmptyUpperVine(u2, "u2_empty", 1.2F, -1.02F, -1.0F);
		addRedthornLimbArmorAndBud(u2, "u2_redthorn", true, L2, 1.54F, 1.22F, true, -1.0F);
		addSlumberLimbOrnament(u2, "u2_slumber", 1.3F, true, 0.75F);
		addOrchidLimbLeaf(u2, "u2_orchid", 1.25F, true, -1.0F);
		addSunOpticalRail(u2, "u2_sun", true, L2, 1.54F, 1.22F, true);
		addWitherObsidianShard(u2, "u2_wither", true, L2, 1.54F, 1.22F, -1.0F);

		PartDefinition u3 = u2.addOrReplaceChild("upper_s3",
				beveledLimbCubes(1.32F, L3 + 0.26F, 1.06F, true),
				PartPose.offsetAndRotation(0.0F, L2, 0.0F, 0.0F, 0.0F, A3_REL * Mth.DEG_TO_RAD)
		);
		addRedthornLimbArmorAndBud(u3, "u3_redthorn", true, L3, 1.32F, 1.06F, false, 1.0F);
		addSlumberLimbOrnament(u3, "u3_slumber", 1.15F, true, 0.65F);
		addOrchidLimbLeaf(u3, "u3_orchid", 1.15F, true, 1.0F);
		addSunOpticalRail(u3, "u3_sun", true, L3, 1.32F, 1.06F, false);
		addWitherChainBand(u3, "u3_wither", true, L3, 1.32F, 1.06F);

		PartDefinition u4 = u3.addOrReplaceChild("upper_s4",
				beveledLimbCubes(1.10F, L4 + 0.24F, 0.88F, true),
				PartPose.offsetAndRotation(0.0F, L3, 0.0F, 0.0F, 0.0F, A4_REL * Mth.DEG_TO_RAD)
		);
		addEmptyUpperVine(u4, "u4_empty", 1.0F, 0.80F, 1.0F);

		PartDefinition u5 = u4.addOrReplaceChild("upper_s5",
				CubeListBuilder.create()
						.texOffs(32, 0).addBox(-0.48F, -0.18F, -0.40F, 0.96F, 2.25F, 0.80F)
						.texOffs(32, 0).addBox(-0.34F, -0.18F, -0.52F, 0.68F, 2.10F, 1.04F)
						.texOffs(32, 6).addBox(0.22F, 1.38F, -0.32F, 0.45F, 0.54F, 0.64F),
				PartPose.offsetAndRotation(0.0F, L4, 0.0F, 0.0F, 0.0F, A5_REL * Mth.DEG_TO_RAD)
		);
		buildTipDecorations(u5, true);

		// ==================== 3. 下反曲 5 段棱角流线弓臂 + 6 套零雷同核心异形外挂 ====================
		PartDefinition l1 = root.addOrReplaceChild("lower_s1",
				beveledLimbCubes(1.72F, L1 + 0.30F, 1.38F, false),
				PartPose.offsetAndRotation(0.0F, -ROOT_Y, 0.0F, 0.0F, 0.0F, -A1_BASE * Mth.DEG_TO_RAD)
		);
		addEmptyLowerVine(l1, "l1_empty", -1.1F, -1.15F, -1.0F);
		addRedthornLimbArmorAndBud(l1, "l1_redthorn", false, L1, 1.72F, 1.38F, true, -1.0F);
		addSlumberLimbOrnament(l1, "l1_slumber", -1.2F, false, 0.82F);
		addOrchidLimbLeaf(l1, "l1_orchid", -1.15F, false, -1.0F);
		addSunOpticalRail(l1, "l1_sun", false, L1, 1.72F, 1.38F, true);
		addWitherObsidianShard(l1, "l1_wither", false, L1, 1.72F, 1.38F, -1.0F);

		PartDefinition l2 = l1.addOrReplaceChild("lower_s2",
				beveledLimbCubes(1.54F, L2 + 0.28F, 1.22F, false),
				PartPose.offsetAndRotation(0.0F, -L1, 0.0F, 0.0F, 0.0F, -A2_REL * Mth.DEG_TO_RAD)
		);
		addEmptyLowerVine(l2, "l2_empty", -1.2F, 1.02F, 1.0F);
		addRedthornLimbArmorAndBud(l2, "l2_redthorn", false, L2, 1.54F, 1.22F, true, 1.0F);
		addSlumberLimbOrnament(l2, "l2_slumber", -1.3F, false, 0.75F);
		addOrchidLimbLeaf(l2, "l2_orchid", -1.25F, false, 1.0F);
		addSunOpticalRail(l2, "l2_sun", false, L2, 1.54F, 1.22F, true);
		addWitherObsidianShard(l2, "l2_wither", false, L2, 1.54F, 1.22F, 1.0F);

		PartDefinition l3 = l2.addOrReplaceChild("lower_s3",
				beveledLimbCubes(1.32F, L3 + 0.26F, 1.06F, false),
				PartPose.offsetAndRotation(0.0F, -L2, 0.0F, 0.0F, 0.0F, -A3_REL * Mth.DEG_TO_RAD)
		);
		addRedthornLimbArmorAndBud(l3, "l3_redthorn", false, L3, 1.32F, 1.06F, false, -1.0F);
		addSlumberLimbOrnament(l3, "l3_slumber", -1.15F, false, 0.65F);
		addOrchidLimbLeaf(l3, "l3_orchid", -1.15F, false, -1.0F);
		addSunOpticalRail(l3, "l3_sun", false, L3, 1.32F, 1.06F, false);

		PartDefinition l4 = l3.addOrReplaceChild("lower_s4",
				beveledLimbCubes(1.10F, L4 + 0.24F, 0.88F, false),
				PartPose.offsetAndRotation(0.0F, -L3, 0.0F, 0.0F, 0.0F, -A4_REL * Mth.DEG_TO_RAD)
		);
		addEmptyLowerVine(l4, "l4_empty", -1.0F, -0.80F, -1.0F);
		addWitherChainBand(l4, "l4_wither", false, L4, 1.10F, 0.88F);

		PartDefinition l5 = l4.addOrReplaceChild("lower_s5",
				CubeListBuilder.create()
						.texOffs(32, 0).addBox(-0.48F, -2.07F, -0.40F, 0.96F, 2.25F, 0.80F)
						.texOffs(32, 0).addBox(-0.34F, -1.92F, -0.52F, 0.68F, 2.10F, 1.04F)
						.texOffs(32, 6).addBox(0.22F, -1.92F, -0.32F, 0.45F, 0.54F, 0.64F),
				PartPose.offsetAndRotation(0.0F, -L4, 0.0F, 0.0F, 0.0F, -A5_REL * Mth.DEG_TO_RAD)
		);
		buildTipDecorations(l5, false);

		// ==================== 4. 锐利清晰动态双段发光弓弦 ====================
		root.addOrReplaceChild("upper_string",
				CubeListBuilder.create().texOffs(0, 64).addBox(-0.18F, 0.0F, -0.18F, 0.36F, 1.0F, 0.36F),
				PartPose.ZERO
		);
		root.addOrReplaceChild("lower_string",
				CubeListBuilder.create().texOffs(0, 64).addBox(-0.18F, 0.0F, -0.18F, 0.36F, 1.0F, 0.36F),
				PartPose.ZERO
		);

		// ==================== 5. 六套核心专属 3D 立体搭弦箭矢 ====================
		buildArrowVariants(root);

		return LayerDefinition.create(mesh, 128, 128);
	}

	private static void buildGripDecorations(PartDefinition grip) {
		// 0. 空弓：纤细斜绕嫩藤 + 微型嫩叶
		PartDefinition gripEmpty = grip.addOrReplaceChild("grip_empty", CubeListBuilder.create(), PartPose.ZERO);
		gripEmpty.addOrReplaceChild("ge_vine1",
				CubeListBuilder.create().texOffs(64, 0).addBox(-1.32F, -0.20F, -1.18F, 2.35F, 0.40F, 2.36F),
				PartPose.offsetAndRotation(0.0F, 0.72F, 0.0F, 0.25F, 0.0F, 0.30F)
		);
		gripEmpty.addOrReplaceChild("ge_vine2",
				CubeListBuilder.create().texOffs(64, 0).addBox(-1.32F, -0.20F, -1.18F, 2.35F, 0.40F, 2.36F),
				PartPose.offsetAndRotation(0.0F, -0.72F, 0.0F, -0.25F, 0.0F, -0.28F)
		);
		gripEmpty.addOrReplaceChild("ge_leaf",
				CubeListBuilder.create().texOffs(64, 0).addBox(-1.55F, -0.52F, -0.11F, 1.55F, 1.05F, 0.22F),
				PartPose.offsetAndRotation(-2.25F, 1.15F, 1.05F, 0.35F, -0.45F, 0.45F)
		);

		// 1. 🌹 红棘心：华丽鎏金弧形花瓣护盾（优雅包裹护手与中央玫瑰底座，彻底告别竖插小棍！）
		PartDefinition gripRed = grip.addOrReplaceChild("grip_redthorn", CubeListBuilder.create(), PartPose.ZERO);
		for (int sy : new int[]{1, -1}) {
			float yBase = sy > 0 ? 1.25F : -1.25F;
			// 贴合弓肩的宽薄弧形鎏金玫瑰瓣护甲翼
			gripRed.addOrReplaceChild("gr_petal_shield_" + (sy > 0 ? "u" : "d"),
					CubeListBuilder.create()
							.texOffs(32, 0).addBox(-0.65F, sy > 0 ? 0.0F : -2.15F, -1.42F, 0.55F, 2.15F, 2.84F)
							.texOffs(96, 0).addBox(-0.92F, sy > 0 ? 0.25F : -1.85F, -1.05F, 0.36F, 1.60F, 2.10F),
					PartPose.offsetAndRotation(-1.85F, yBase, 0.0F, 0.0F, 0.0F, -sy * 0.24F)
			);
		}
		for (int sz : new int[]{1, -1}) {
			gripRed.addOrReplaceChild("gr_cheek_" + (sz > 0 ? "l" : "r"),
					CubeListBuilder.create().texOffs(32, 0).addBox(-2.45F, -1.55F, -0.18F, 2.15F, 3.10F, 0.36F),
					PartPose.offsetAndRotation(0.0F, 0.0F, sz * 1.24F, 0.0F, -sz * 0.14F, 0.0F)
			);
		}

		// 2. 🥀 眠花种：柔金月牙托弧 + 珍珠星扣护手
		PartDefinition gripSlumber = grip.addOrReplaceChild("grip_slumber", CubeListBuilder.create(), PartPose.ZERO);
		gripSlumber.addOrReplaceChild("gs_arc_u",
				CubeListBuilder.create()
						.texOffs(32, 0).addBox(-0.25F, 0.0F, -0.52F, 0.50F, 2.55F, 1.04F)
						.texOffs(64, 32).addBox(-0.42F, 2.35F, -0.42F, 0.84F, 0.84F, 0.84F),
				PartPose.offsetAndRotation(-2.25F, 1.15F, 0.0F, 0.0F, 0.0F, 0.52F)
		);
		gripSlumber.addOrReplaceChild("gs_arc_d",
				CubeListBuilder.create()
						.texOffs(32, 0).addBox(-0.25F, -2.55F, -0.52F, 0.50F, 2.55F, 1.04F)
						.texOffs(64, 32).addBox(-0.42F, -3.19F, -0.42F, 0.84F, 0.84F, 0.84F),
				PartPose.offsetAndRotation(-2.25F, -1.15F, 0.0F, 0.0F, 0.0F, -0.52F)
		);

		// 3. 🪷 幽兰魄：珍珠白银水滴轻翼护手
		PartDefinition gripOrchid = grip.addOrReplaceChild("grip_orchid", CubeListBuilder.create(), PartPose.ZERO);
		for (int sz : new int[]{1, -1}) {
			gripOrchid.addOrReplaceChild("go_fin_" + (sz > 0 ? "l" : "r"),
					CubeListBuilder.create()
							.texOffs(32, 0).addBox(-1.65F, -1.85F, -0.16F, 1.75F, 3.70F, 0.32F)
							.texOffs(96, 0).addBox(-2.25F, -1.15F, -0.11F, 0.85F, 2.30F, 0.22F),
					PartPose.offsetAndRotation(-1.15F, 0.0F, sz * 1.18F, 0.0F, -sz * 0.28F, 0.0F)
			);
		}

		// 4. 🌻 逐阳烬：硬核鎏金太阳神阶梯护盾 + 紧贴流线折面光学翼板（零竖刺！）
		PartDefinition gripSun = grip.addOrReplaceChild("grip_sun", CubeListBuilder.create(), PartPose.ZERO);
		gripSun.addOrReplaceChild("gsun_shield",
				CubeListBuilder.create()
						.texOffs(32, 0).addBox(-2.95F, -2.25F, -1.45F, 1.15F, 4.50F, 2.90F)
						.texOffs(32, 32).addBox(-3.28F, -1.55F, -1.02F, 0.52F, 3.10F, 2.04F),
				PartPose.ZERO
		);
		for (int sz : new int[]{1, -1}) {
			gripSun.addOrReplaceChild("gsun_plate_" + (sz > 0 ? "l" : "r"),
					CubeListBuilder.create()
							.texOffs(32, 0).addBox(-2.60F, -2.45F, -0.18F, 1.80F, 4.90F, 0.36F)
							.texOffs(0, 32).addBox(-2.35F, -1.85F, -0.22F, 0.55F, 3.70F, 0.44F),
					PartPose.offsetAndRotation(0.0F, 0.0F, sz * 1.38F, 0.0F, -sz * 0.16F, 0.0F)
			);
		}

		// 5. 🥀 枯荣咒：冷峻黑曜石阶梯重甲护框 + 嵌入其中的电光灵魂青能量狭缝（彻底告别灰白骨棍！）
		PartDefinition gripWither = grip.addOrReplaceChild("grip_wither", CubeListBuilder.create(), PartPose.ZERO);
		gripWither.addOrReplaceChild("gw_cowl",
				CubeListBuilder.create()
						.texOffs(32, 0).addBox(-2.85F, -2.35F, -1.42F, 1.45F, 4.70F, 2.84F)
						.texOffs(0, 0).addBox(-1.95F, -2.85F, -1.55F, 2.65F, 0.72F, 3.10F)
						.texOffs(0, 0).addBox(-1.95F, 2.13F, -1.55F, 2.65F, 0.72F, 3.10F)
						// 嵌入护框两侧的电光灵魂青发光能量狭缝！
						.texOffs(64, 32).addBox(-2.55F, -1.65F, -1.52F, 0.48F, 3.30F, 3.04F),
				PartPose.ZERO
		);
	}

	private static void buildTipDecorations(PartDefinition tip, boolean upward) {
		String p = upward ? "u5_" : "l5_";
		float s = upward ? 1.0F : -1.0F;

		// 0. 空弓梢：双叶嫩蕾
		PartDefinition empty = tip.addOrReplaceChild(p + "empty", CubeListBuilder.create(), PartPose.ZERO);
		empty.addOrReplaceChild("bud",
				CubeListBuilder.create().texOffs(96, 0).addBox(-0.48F, upward ? 1.92F : -3.17F, -0.48F, 0.96F, 1.25F, 0.96F),
				PartPose.ZERO
		);
		empty.addOrReplaceChild("leaf",
				CubeListBuilder.create().texOffs(64, 0).addBox(-0.92F, upward ? 1.55F : -3.00F, -0.11F, 1.05F, 1.45F, 0.22F),
				PartPose.rotation(0.0F, s * 0.35F, s * 0.40F)
		);

		// 1. 🌹 红棘梢：鎏金镶边绯红玫瑰花蕾卷梢（顺着反曲流线收口，端庄华丽！）
		PartDefinition red = tip.addOrReplaceChild(p + "redthorn", CubeListBuilder.create(), PartPose.ZERO);
		red.addOrReplaceChild("rose_cap",
				CubeListBuilder.create()
						.texOffs(32, 0).addBox(-0.62F, upward ? 1.55F : -2.75F, -0.58F, 1.18F, 1.20F, 1.16F)
						.texOffs(96, 0).addBox(-0.56F, upward ? 2.45F : -3.85F, -0.56F, 1.12F, 1.40F, 1.12F)
						.texOffs(0, 32).addBox(-0.36F, upward ? 3.50F : -4.45F, -0.36F, 0.72F, 0.95F, 0.72F),
				PartPose.ZERO
		);

		// 2. 🥀 眠花梢：极富辨识度的 3 段雕花「C 形弯月牙弧刃梢」！
		PartDefinition slumber = tip.addOrReplaceChild(p + "slumber", CubeListBuilder.create(), PartPose.ZERO);
		PartDefinition moonBase = slumber.addOrReplaceChild("moon_base",
				CubeListBuilder.create().texOffs(32, 0).addBox(-0.45F, upward ? 0.0F : -2.10F, -0.22F, 0.85F, 2.10F, 0.44F),
				PartPose.offsetAndRotation(-0.15F, s * 1.75F, 0.0F, 0.0F, 0.0F, s * 0.52F)
		);
		PartDefinition moonMid = moonBase.addOrReplaceChild("moon_mid",
				CubeListBuilder.create().texOffs(32, 32).addBox(-0.38F, upward ? 0.0F : -1.95F, -0.18F, 0.72F, 1.95F, 0.36F),
				PartPose.offsetAndRotation(0.0F, s * 1.95F, 0.0F, 0.0F, 0.0F, -s * 0.85F)
		);
		moonMid.addOrReplaceChild("moon_horn",
				CubeListBuilder.create().texOffs(0, 32).addBox(-0.24F, upward ? 0.0F : -1.55F, -0.14F, 0.46F, 1.55F, 0.28F),
				PartPose.offsetAndRotation(0.0F, s * 1.80F, 0.0F, 0.0F, 0.0F, -s * 0.72F)
		);
		// 月牙内环镶嵌微光星珠
		slumber.addOrReplaceChild("moon_pearl",
				CubeListBuilder.create().texOffs(64, 32).addBox(-0.42F, upward ? 2.55F : -3.39F, -0.42F, 0.84F, 0.84F, 0.84F),
				PartPose.ZERO
		);

		// 3. 🪷 幽兰梢：优雅回卷水波浪花卷梢 + 晶莹冰蓝珠！
		PartDefinition orchid = tip.addOrReplaceChild(p + "orchid", CubeListBuilder.create(), PartPose.ZERO);
		PartDefinition wave1 = orchid.addOrReplaceChild("wave_1",
				CubeListBuilder.create().texOffs(96, 0).addBox(-0.38F, upward ? 0.0F : -2.05F, -0.16F, 0.76F, 2.05F, 0.32F),
				PartPose.offsetAndRotation(-0.10F, s * 1.75F, 0.0F, 0.0F, 0.0F, s * 0.36F)
		);
		wave1.addOrReplaceChild("wave_curl",
				CubeListBuilder.create().texOffs(0, 32).addBox(-0.28F, upward ? 0.0F : -1.65F, -0.13F, 0.56F, 1.65F, 0.26F),
				PartPose.offsetAndRotation(0.0F, s * 1.90F, 0.0F, 0.0F, 0.0F, s * 0.92F)
		);
		orchid.addOrReplaceChild("tip_drop",
				CubeListBuilder.create().texOffs(64, 32).addBox(-0.45F, upward ? 2.10F : -3.10F, -0.45F, 0.90F, 1.00F, 0.90F),
				PartPose.offsetAndRotation(0.20F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F)
		);

		// 4. 🌻 逐阳梢：流线鎏金单锋光学棱镜梢（干练神圣，无杂乱小杈！）
		PartDefinition sun = tip.addOrReplaceChild(p + "sun", CubeListBuilder.create(), PartPose.ZERO);
		sun.addOrReplaceChild("sun_prism_tip",
				CubeListBuilder.create()
						.texOffs(32, 0).addBox(-0.56F, upward ? 1.45F : -3.70F, -0.42F, 1.12F, 2.25F, 0.84F)
						.texOffs(0, 32).addBox(-0.36F, upward ? 3.40F : -5.10F, -0.24F, 0.72F, 1.70F, 0.48F)
						.texOffs(64, 32).addBox(-0.42F, upward ? 2.15F : -3.15F, -0.48F, 0.84F, 1.00F, 0.96F),
				PartPose.ZERO
		);

		// 5. 🥀 枯荣梢：冷冽黑曜石切面尖梢 + 电光灵魂青能量核缝！
		PartDefinition wither = tip.addOrReplaceChild(p + "wither", CubeListBuilder.create(), PartPose.ZERO);
		wither.addOrReplaceChild("obsidian_tip",
				CubeListBuilder.create()
						.texOffs(0, 0).addBox(-0.56F, upward ? 1.55F : -3.55F, -0.44F, 1.12F, 2.00F, 0.88F)
						.texOffs(32, 0).addBox(-0.40F, upward ? 3.25F : -4.75F, -0.30F, 0.80F, 1.50F, 0.60F)
						.texOffs(64, 32).addBox(-0.62F, upward ? 2.05F : -3.35F, -0.18F, 1.24F, 1.30F, 0.36F),
				PartPose.ZERO
		);
	}

	private static void buildArrowVariants(PartDefinition root) {
		PartDefinition arrowRoot = root.addOrReplaceChild("arrow_root", CubeListBuilder.create(), PartPose.ZERO);

		// 0. 空弓默认箭
		arrowRoot.addOrReplaceChild("arrow_default",
				CubeListBuilder.create()
						.texOffs(32, 64).addBox(-13.8F, -0.28F, -0.28F, 13.8F, 0.56F, 0.56F)
						.texOffs(64, 64).addBox(-3.2F, -1.25F, -0.10F, 2.9F, 2.5F, 0.20F)
						.texOffs(64, 64).addBox(-3.2F, -0.10F, -1.25F, 2.9F, 0.20F, 2.5F)
						.texOffs(96, 64).addBox(-15.4F, -0.75F, -0.28F, 2.2F, 1.5F, 0.56F)
						.texOffs(96, 64).addBox(-16.3F, -0.35F, -0.22F, 1.2F, 0.7F, 0.44F),
				PartPose.ZERO
		);

		// 1. 🌹 红棘心：猩红倒钩血矛箭
		PartDefinition arrowRed = arrowRoot.addOrReplaceChild("arrow_redthorn",
				CubeListBuilder.create()
						.texOffs(32, 64).addBox(-14.2F, -0.28F, -0.28F, 14.2F, 0.56F, 0.56F)
						.texOffs(64, 64).addBox(-3.8F, -1.45F, -0.10F, 3.5F, 2.9F, 0.20F)
						.texOffs(64, 64).addBox(-3.8F, -0.10F, -1.45F, 3.5F, 0.20F, 2.9F)
						.texOffs(32, 0).addBox(-13.5F, -0.48F, -0.48F, 0.9F, 0.96F, 0.96F)
						.texOffs(96, 64).addBox(-16.2F, -0.82F, -0.24F, 2.9F, 1.64F, 0.48F)
						.texOffs(96, 64).addBox(-17.4F, -0.36F, -0.18F, 1.5F, 0.72F, 0.36F),
				PartPose.ZERO
		);
		arrowRed.addOrReplaceChild("ar_barb_u",
				CubeListBuilder.create().texOffs(32, 32).addBox(-0.22F, 0.0F, -0.12F, 0.44F, 1.85F, 0.24F),
				PartPose.offsetAndRotation(-14.2F, 0.35F, 0.0F, 0.0F, 0.0F, -0.92F)
		);
		arrowRed.addOrReplaceChild("ar_barb_d",
				CubeListBuilder.create().texOffs(32, 32).addBox(-0.22F, -1.85F, -0.12F, 0.44F, 1.85F, 0.24F),
				PartPose.offsetAndRotation(-14.2F, -0.35F, 0.0F, 0.0F, 0.0F, 0.92F)
		);

		// 2. 🥀 眠花种：弯月星辰梦幻箭（箭首带横置弯月弧 + 发光星尖！）
		PartDefinition arrowSlumber = arrowRoot.addOrReplaceChild("arrow_slumber",
				CubeListBuilder.create()
						.texOffs(32, 64).addBox(-14.0F, -0.26F, -0.26F, 14.0F, 0.52F, 0.52F)
						.texOffs(64, 64).addBox(-3.6F, -1.35F, -0.10F, 3.3F, 2.7F, 0.20F)
						.texOffs(64, 64).addBox(-3.6F, -0.10F, -1.35F, 3.3F, 0.20F, 2.7F)
						.texOffs(64, 32).addBox(-16.2F, -0.68F, -0.68F, 1.4F, 1.36F, 1.36F)
						.texOffs(96, 64).addBox(-17.2F, -0.35F, -0.35F, 1.3F, 0.70F, 0.70F),
				PartPose.ZERO
		);
		arrowSlumber.addOrReplaceChild("as_crescent_u",
				CubeListBuilder.create().texOffs(32, 0).addBox(-0.20F, 0.0F, -0.15F, 0.40F, 1.65F, 0.30F),
				PartPose.offsetAndRotation(-14.4F, 0.30F, 0.0F, 0.0F, 0.0F, 0.55F)
		);
		arrowSlumber.addOrReplaceChild("as_crescent_d",
				CubeListBuilder.create().texOffs(32, 0).addBox(-0.20F, -1.65F, -0.15F, 0.40F, 1.65F, 0.30F),
				PartPose.offsetAndRotation(-14.4F, -0.30F, 0.0F, 0.0F, 0.0F, -0.55F)
		);

		// 3. 🪷 幽兰魄：晶莹冰蓝蝶羽月光箭
		arrowRoot.addOrReplaceChild("arrow_orchid",
				CubeListBuilder.create()
						.texOffs(32, 64).addBox(-14.2F, -0.25F, -0.25F, 14.2F, 0.50F, 0.50F)
						// 宽阔柔美蝶翼翎羽
						.texOffs(64, 64).addBox(-4.2F, -1.85F, -0.09F, 3.8F, 3.70F, 0.18F)
						.texOffs(64, 64).addBox(-4.2F, -0.09F, -1.85F, 3.8F, 0.18F, 3.70F)
						// 水滴切面冰晶箭镞
						.texOffs(64, 32).addBox(-16.0F, -0.82F, -0.32F, 2.2F, 1.64F, 0.64F)
						.texOffs(96, 64).addBox(-17.3F, -0.40F, -0.20F, 1.6F, 0.80F, 0.40F),
				PartPose.ZERO
		);

		// 4. 🌻 逐阳烬：三棱炽白太阳光枪箭！
		PartDefinition arrowSun = arrowRoot.addOrReplaceChild("arrow_sun",
				CubeListBuilder.create()
						.texOffs(32, 64).addBox(-14.6F, -0.30F, -0.30F, 14.6F, 0.60F, 0.60F)
						.texOffs(32, 0).addBox(-13.8F, -0.62F, -0.62F, 1.1F, 1.24F, 1.24F)
						.texOffs(64, 64).addBox(-4.0F, -1.55F, -0.10F, 3.7F, 3.1F, 0.20F)
						.texOffs(64, 64).addBox(-4.0F, -0.10F, -1.55F, 3.7F, 0.20F, 3.1F)
						// 炽白锋利十字太阳光枪刃！
						.texOffs(96, 64).addBox(-17.2F, -0.92F, -0.22F, 3.6F, 1.84F, 0.44F)
						.texOffs(96, 64).addBox(-17.2F, -0.22F, -0.92F, 3.6F, 0.44F, 1.84F)
						.texOffs(0, 32).addBox(-18.6F, -0.36F, -0.36F, 1.8F, 0.72F, 0.72F),
				PartPose.ZERO
		);
		arrowSun.addOrReplaceChild("asun_flare",
				CubeListBuilder.create().texOffs(32, 32).addBox(-0.18F, -1.45F, -0.18F, 0.36F, 2.90F, 0.36F),
				PartPose.offsetAndRotation(-13.6F, 0.0F, 0.0F, 0.7854F, 0.0F, 0.0F)
		);

		// 5. 🥀 枯荣咒：黑曜骨节 + 灵魂青鬼火长矛箭
		PartDefinition arrowWither = arrowRoot.addOrReplaceChild("arrow_wither",
				CubeListBuilder.create()
						.texOffs(32, 64).addBox(-14.4F, -0.26F, -0.26F, 14.4F, 0.52F, 0.52F)
						.texOffs(32, 32).addBox(-6.5F, -0.44F, -0.44F, 0.7F, 0.88F, 0.88F)
						.texOffs(32, 32).addBox(-11.2F, -0.44F, -0.44F, 0.7F, 0.88F, 0.88F)
						.texOffs(64, 64).addBox(-3.6F, -1.55F, -0.10F, 3.2F, 3.1F, 0.20F)
						.texOffs(64, 64).addBox(-3.6F, -0.10F, -1.55F, 3.2F, 0.20F, 3.1F)
						.texOffs(64, 32).addBox(-16.6F, -0.78F, -0.22F, 3.2F, 1.56F, 0.44F)
						.texOffs(64, 32).addBox(-16.6F, -0.22F, -0.78F, 3.2F, 0.44F, 1.56F)
						.texOffs(96, 64).addBox(-18.0F, -0.32F, -0.32F, 1.7F, 0.64F, 0.64F),
				PartPose.ZERO
		);
		arrowWither.addOrReplaceChild("aw_spur",
				CubeListBuilder.create().texOffs(32, 32).addBox(-0.18F, 0.0F, -0.18F, 0.36F, 1.6F, 0.36F),
				PartPose.offsetAndRotation(-13.4F, 0.2F, 0.0F, 0.0F, 0.0F, -1.08F)
		);
	}

	private static CubeListBuilder beveledLimbCubes(float widthX, float lenY, float depthZ, boolean upward) {
		float yStart = upward ? -0.14F : -(lenY - 0.14F);
		// 彻底移除多余的凸起接头方箍，让 5 段十字八角流线弓臂浑然一体、光滑高级！
		return CubeListBuilder.create()
				.texOffs(0, 0).addBox(-widthX * 0.5F, yStart, -depthZ * 0.36F, widthX, lenY + 0.08F, depthZ * 0.72F)
				.texOffs(0, 4).addBox(-widthX * 0.34F, yStart, -depthZ * 0.5F, widthX * 0.68F, lenY + 0.08F, depthZ);
	}

	private static void addEmptyUpperVine(PartDefinition parent, String name, float y, float zLeaf, float zSign) {
		PartDefinition g = parent.addOrReplaceChild(name, CubeListBuilder.create(), PartPose.ZERO);
		g.addOrReplaceChild("vine",
				CubeListBuilder.create().texOffs(64, 0).addBox(-0.92F, -0.18F, -0.78F, 1.84F, 0.36F, 1.56F),
				PartPose.offsetAndRotation(0.0F, y, 0.0F, 0.28F * zSign, 0.0F, 0.36F)
		);
		g.addOrReplaceChild("leaf",
				CubeListBuilder.create().texOffs(64, 0).addBox(-1.12F, -0.28F, -0.09F, 1.12F, 1.42F, 0.18F),
				PartPose.offsetAndRotation(-0.68F, y + 0.25F, zLeaf * 0.58F, 0.28F * zSign, -0.45F * zSign, 0.55F)
		);
	}

	private static void addEmptyLowerVine(PartDefinition parent, String name, float y, float zLeaf, float zSign) {
		PartDefinition g = parent.addOrReplaceChild(name, CubeListBuilder.create(), PartPose.ZERO);
		g.addOrReplaceChild("vine",
				CubeListBuilder.create().texOffs(64, 0).addBox(-0.92F, -0.18F, -0.78F, 1.84F, 0.36F, 1.56F),
				PartPose.offsetAndRotation(0.0F, y, 0.0F, 0.28F * zSign, 0.0F, -0.36F)
		);
		g.addOrReplaceChild("leaf",
				CubeListBuilder.create().texOffs(64, 0).addBox(-1.12F, -1.14F, -0.09F, 1.12F, 1.42F, 0.18F),
				PartPose.offsetAndRotation(-0.68F, y - 0.25F, zLeaf * 0.58F, -0.28F * zSign, -0.45F * zSign, -0.55F)
		);
	}

	// 🌹 红棘心精修弓臂：彻底去掉丑黄方箍！改为光滑暗绯弓背 + 极细亮金流线脊线 + 饱满 3D 迷你血玫瑰与翠绿卷叶！
	private static void addRedthornLimbArmorAndBud(
			PartDefinition parent, String name, boolean upward, float segLen, float wX, float dZ, boolean withMiniRose, float zSide
	) {
		PartDefinition g = parent.addOrReplaceChild(name, CubeListBuilder.create(), PartPose.ZERO);
		float yStart = upward ? 0.0F : -segLen;
		float midY = upward ? segLen * 0.52F : -segLen * 0.52F;
		float s = upward ? 1.0F : -1.0F;

		// 1. 仅在弓背外侧铺设一道极纤细的亮金嵌边脊线 + 深红内脊（绝不再一圈圈套粗黄环！）
		g.addOrReplaceChild("crimson_spine",
				CubeListBuilder.create()
						.texOffs(96, 0).addBox(-wX * 0.55F, yStart, -0.22F, 0.24F, segLen + 0.16F, 0.44F)
						.texOffs(32, 0).addBox(-wX * 0.58F, yStart + 0.15F, -0.10F, 0.14F, segLen - 0.10F, 0.20F),
				PartPose.ZERO
		);

		// 2. 面向第一人称与两侧清晰可见的精致 3D 立体小血玫瑰簇 + 紧贴弓身的翠绿玫瑰小叶！
		if (withMiniRose) {
			float budX = -wX * 0.42F;
			float budZ = zSide * (dZ * 0.52F + 0.12F);
			PartDefinition rose = g.addOrReplaceChild("mini_rose",
					CubeListBuilder.create()
							// 立体 3D 小血玫瑰花托 + 双层娇艳玫瑰花瓣（正对侧面与斜前清晰可见！）
							.texOffs(64, 0).addBox(-0.55F, -0.68F, -0.18F, 1.10F, 1.36F, 0.36F)
							.texOffs(96, 0).addBox(-0.62F, -0.62F, zSide > 0 ? 0.08F : -0.76F, 1.24F, 1.24F, 0.68F)
							.texOffs(0, 32).addBox(-0.38F, -0.38F, zSide > 0 ? 0.56F : -0.96F, 0.76F, 0.76F, 0.40F),
					PartPose.offsetAndRotation(budX, midY, budZ, 0.0F, zSide * 0.22F, s * 0.12F)
			);
			// 两片优雅贴弓舒展的翠绿玫瑰叶
			rose.addOrReplaceChild("leaf_a",
					CubeListBuilder.create().texOffs(64, 0).addBox(-0.42F, 0.55F, -0.12F, 0.84F, 1.35F, 0.22F),
					PartPose.rotation(0.0F, 0.0F, 0.32F)
			);
			rose.addOrReplaceChild("leaf_b",
					CubeListBuilder.create().texOffs(64, 0).addBox(-0.42F, -1.90F, -0.12F, 0.84F, 1.35F, 0.22F),
					PartPose.rotation(0.0F, 0.0F, -0.32F)
			);
		}
	}

	// 🥀 眠花种弓臂星藤金带 + 镶嵌发光菱星珠
	private static void addSlumberLimbOrnament(PartDefinition parent, String name, float y, boolean upward, float xOut) {
		PartDefinition g = parent.addOrReplaceChild(name, CubeListBuilder.create(), PartPose.ZERO);
		float s = upward ? 1.0F : -1.0F;
		g.addOrReplaceChild("ribbon",
				CubeListBuilder.create().texOffs(32, 0).addBox(-xOut - 0.10F, -0.16F, -0.72F, (xOut + 0.10F) * 2.0F, 0.32F, 1.44F),
				PartPose.offsetAndRotation(0.0F, y, 0.0F, 0.18F * s, 0.0F, 0.24F * s)
		);
		g.addOrReplaceChild("star_stud",
				CubeListBuilder.create().texOffs(64, 32).addBox(-0.42F, -0.42F, -0.42F, 0.84F, 0.84F, 0.84F),
				PartPose.offsetAndRotation(-xOut - 0.18F, y, 0.0F, 0.7854F, 0.0F, 0.7854F)
		);
	}

	// 🪷 幽兰魄弓臂修长冰蓝兰叶贴脊装饰
	private static void addOrchidLimbLeaf(PartDefinition parent, String name, float y, boolean upward, float zSide) {
		PartDefinition g = parent.addOrReplaceChild(name, CubeListBuilder.create(), PartPose.ZERO);
		float s = upward ? 1.0F : -1.0F;
		g.addOrReplaceChild("orchid_blade",
				CubeListBuilder.create().texOffs(96, 0).addBox(-0.72F, upward ? -0.20F : -2.35F, -0.10F, 0.88F, 2.55F, 0.20F),
				PartPose.offsetAndRotation(-0.68F, y, zSide * 0.56F, s * 0.16F * zSide, -0.25F * zSide, s * 0.36F)
		);
	}

	// 🌻 逐阳烬华丽圣器弓臂：双侧圣白金浮雕能量槽 + 发光白金太阳铭文镶板 + 悬浮聚焦棱镜（第一人称侧面一眼惊艳！）
	private static void addSunOpticalRail(
			PartDefinition parent, String name, boolean upward, float segLen, float wX, float dZ, boolean withPrism
	) {
		PartDefinition g = parent.addOrReplaceChild(name, CubeListBuilder.create(), PartPose.ZERO);
		float yStart = upward ? 0.0F : -segLen;
		float midY = upward ? segLen * 0.50F : -segLen * 0.50F;

		// 1. 弓臂左右两侧面（第一人称正视可见！）镶嵌璀璨鎏金压条 + 炽白太阳能量条 + 棱形日芒浮雕宝石！
		g.addOrReplaceChild("side_inlay",
				CubeListBuilder.create()
						// 弓背发光炽金轨道
						.texOffs(32, 0).addBox(-wX * 0.58F, yStart, dZ * 0.18F, 0.34F, segLen + 0.15F, 0.30F)
						.texOffs(32, 0).addBox(-wX * 0.58F, yStart, -dZ * 0.18F - 0.30F, 0.34F, segLen + 0.15F, 0.30F)
						.texOffs(64, 32).addBox(-wX * 0.54F, yStart + 0.10F, -0.18F, 0.24F, segLen - 0.10F, 0.36F)
						// 左右两侧清晰可见的炽白金太阳光脉导槽（彻底告别素色暗棕木棍！）
						.texOffs(64, 32).addBox(-0.24F, yStart + 0.15F, dZ * 0.46F, 0.48F, segLen - 0.25F, 0.18F)
						.texOffs(64, 32).addBox(-0.24F, yStart + 0.15F, -dZ * 0.46F - 0.18F, 0.48F, segLen - 0.25F, 0.18F)
						// 侧面鎏金菱形日徽浮雕框
						.texOffs(32, 0).addBox(-0.45F, midY - 0.42F, dZ * 0.48F, 0.90F, 0.84F, 0.24F)
						.texOffs(32, 0).addBox(-0.45F, midY - 0.42F, -dZ * 0.48F - 0.24F, 0.90F, 0.84F, 0.24F),
				PartPose.ZERO
		);

		// 2. 悬浮聚焦白金光学棱镜片（加宽配鎏金镜框，清晰锐利！）
		if (withPrism) {
			g.addOrReplaceChild("prism",
					CubeListBuilder.create()
							.texOffs(64, 32).addBox(-0.24F, -0.92F, -0.62F, 0.36F, 1.84F, 1.24F)
							.texOffs(32, 0).addBox(-0.16F, -1.08F, -0.72F, 0.22F, 0.30F, 1.44F)
							.texOffs(32, 0).addBox(-0.16F, 0.78F, -0.72F, 0.22F, 0.30F, 1.44F),
					PartPose.offset(-wX * 0.58F - 0.56F, midY, 0.0F)
			);
		}
	}

	// 🥀 枯荣咒全新弓臂：光滑黑曜石魔骨 + 炭黑禁术链环 + 微离弓身悬浮的「带电光青光缝黑曜石符文碎片」（零骨棍！）
	private static void addWitherObsidianShard(
			PartDefinition parent, String name, boolean upward, float segLen, float wX, float dZ, float tiltSign
	) {
		PartDefinition g = parent.addOrReplaceChild(name, CubeListBuilder.create(), PartPose.ZERO);
		float midY = upward ? segLen * 0.52F : -segLen * 0.52F;

		// 紧箍弓身的交叉炭黑禁术铁链环 + 两侧电光灵魂青符文钉
		g.addOrReplaceChild("chain_a",
				CubeListBuilder.create()
						.texOffs(32, 0).addBox(-wX * 0.56F, -0.20F, -dZ * 0.56F, wX * 1.12F, 0.40F, dZ * 1.12F)
						.texOffs(64, 32).addBox(-wX * 0.60F, -0.16F, -0.18F, 0.22F, 0.32F, 0.36F),
				PartPose.offsetAndRotation(0.0F, midY, 0.0F, 0.24F * tiltSign, 0.0F, 0.18F * tiltSign)
		);

		// 脱离弓背微浮的黑曜石符文装甲碎片（外炭黑棱板 + 内侧炽亮电光灵魂青能量狭缝！）
		g.addOrReplaceChild("shard",
				CubeListBuilder.create()
						.texOffs(0, 0).addBox(-0.36F, -0.95F, -0.52F, 0.42F, 1.90F, 1.04F)
						.texOffs(32, 0).addBox(-0.46F, -0.68F, -0.34F, 0.24F, 1.36F, 0.68F)
						// 面向弓身内侧的发光电光灵魂青核心能量层！
						.texOffs(64, 32).addBox(0.02F, -0.78F, -0.38F, 0.16F, 1.56F, 0.76F),
				PartPose.offset(-wX * 0.55F - 0.62F, midY, tiltSign * 0.12F)
		);
	}

	private static void addWitherChainBand(
			PartDefinition parent, String name, boolean upward, float segLen, float wX, float dZ
	) {
		PartDefinition g = parent.addOrReplaceChild(name, CubeListBuilder.create(), PartPose.ZERO);
		float midY = upward ? segLen * 0.50F : -segLen * 0.50F;
		g.addOrReplaceChild("chain_ring",
				CubeListBuilder.create()
						.texOffs(32, 0).addBox(-wX * 0.58F, -0.22F, -dZ * 0.58F, wX * 1.16F, 0.44F, dZ * 1.16F)
						.texOffs(64, 32).addBox(-wX * 0.62F, -0.14F, -dZ * 0.30F, 0.24F, 0.28F, dZ * 0.60F),
				PartPose.offsetAndRotation(0.0F, midY, 0.0F, -0.22F, 0.0F, 0.16F)
		);
	}

	@Override
	public void setupAnim(BowRenderState state) {
		this.resetPose();

		FlowerCoreType visualCore = state.depleted() ? null : state.socketedCore();
		setGroupVisible(this.emptyDecorParts, visualCore == null);
		setGroupVisible(this.redthornDecorParts, visualCore == FlowerCoreType.REDTHORN);
		setGroupVisible(this.slumberDecorParts, visualCore == FlowerCoreType.SLUMBER);
		setGroupVisible(this.orchidDecorParts, visualCore == FlowerCoreType.ORCHID);
		setGroupVisible(this.sunEmberDecorParts, visualCore == FlowerCoreType.SUN_EMBER);
		setGroupVisible(this.witherDecorParts, visualCore == FlowerCoreType.WITHER_CURSE);

		float pull = state.drawing() ? Mth.clamp(state.pullProgress(), 0.0F, 1.0F) : 0.0F;
		float smoothPull = pull * pull * (3.0F - 2.0F * pull);
		float fullVibe = state.isFullCharge() ? Mth.sin(state.animTimeSec() * 40.0F) * 0.006F : 0.0F;

		float d1 = (smoothPull * BEND_S1) * Mth.DEG_TO_RAD + fullVibe;
		float d2 = (smoothPull * BEND_S2) * Mth.DEG_TO_RAD;
		float d3 = (smoothPull * BEND_S3) * Mth.DEG_TO_RAD;

		this.upperS1.zRot = A1_BASE * Mth.DEG_TO_RAD + d1;
		this.upperS2.zRot = A2_REL * Mth.DEG_TO_RAD + d2;
		this.upperS3.zRot = A3_REL * Mth.DEG_TO_RAD + d3;

		this.lowerS1.zRot = -this.upperS1.zRot;
		this.lowerS2.zRot = -this.upperS2.zRot;
		this.lowerS3.zRot = -this.upperS3.zRot;

		// 枯荣咒：4 块悬浮黑曜石符文碎片随心跳呼吸微浮，拉弓时向弓身紧贴震颤！
		if (visualCore == FlowerCoreType.WITHER_CURSE && !state.withered()) {
			float beatPhase = (state.animTimeSec() * 1.45F) % 1.0F;
			float beat = (beatPhase < 0.14F) ? Mth.sin(beatPhase / 0.14F * Mth.PI) * 0.16F : 0.0F;
			float pullTighten = smoothPull * 0.30F;
			float shake = state.isFullCharge() ? Mth.sin(state.animTimeSec() * 52.0F) * 0.04F : 0.0F;
			for (int i = 0; i < this.witherFloatingShards.length; i++) {
				ModelPart shard = this.witherFloatingShards[i];
				float hover = Mth.sin(state.animTimeSec() * 2.4F + i * 1.3F) * 0.12F;
				shard.x += pullTighten - beat - hover + shake;
				shard.yRot = Mth.sin(state.animTimeSec() * 1.8F + i) * 0.10F;
			}
		}

		// 逐阳烬：4 枚悬浮聚焦白金棱镜片随拉弓精准向导轨贴合校焦！
		if (visualCore == FlowerCoreType.SUN_EMBER && !state.withered()) {
			float dayBoost = state.sunInDaylight() ? 1.0F : 0.35F;
			float focusSlide = smoothPull * 0.32F;
			for (int i = 0; i < this.sunFloatingPrisms.length; i++) {
				ModelPart prism = this.sunFloatingPrisms[i];
				float hover = Mth.sin(state.animTimeSec() * 3.0F * dayBoost + i * 1.5F) * 0.08F;
				prism.x += focusSlide - hover;
			}
		}

		float[] tip = computeUpperTipAnchor(state);
		float tipX = tip[0];
		float tipY = tip[1];
		float nockX = tipX + smoothPull * MAX_STRING_PULL;

		positionStringSegment(this.upperString, nockX, 0.0F, tipX, tipY);
		positionStringSegment(this.lowerString, nockX, 0.0F, tipX, -tipY);

		boolean showArrow = state.drawing() && pull > 0.02F;
		this.arrowRoot.visible = showArrow;
		if (showArrow) {
			this.arrowRoot.x = nockX;
			this.arrowRoot.y = 0.0F;
			this.arrowRoot.z = 0.0F;
			this.arrowDefault.visible = visualCore == null;
			this.arrowRedthorn.visible = visualCore == FlowerCoreType.REDTHORN;
			this.arrowSlumber.visible = visualCore == FlowerCoreType.SLUMBER;
			this.arrowOrchid.visible = visualCore == FlowerCoreType.ORCHID;
			this.arrowSunEmber.visible = visualCore == FlowerCoreType.SUN_EMBER;
			this.arrowWither.visible = visualCore == FlowerCoreType.WITHER_CURSE;
		}
	}

	private static void setGroupVisible(ModelPart[] parts, boolean visible) {
		for (ModelPart p : parts) {
			p.visible = visible;
		}
	}

	private static void positionStringSegment(ModelPart seg, float startX, float startY, float endX, float endY) {
		float dx = endX - startX;
		float dy = endY - startY;
		float len = Mth.sqrt(dx * dx + dy * dy);
		seg.x = startX;
		seg.y = startY;
		seg.z = 0.0F;
		seg.zRot = (float) Math.atan2(-dx, dy);
		seg.yScale = Math.max(0.01F, len);
	}
}

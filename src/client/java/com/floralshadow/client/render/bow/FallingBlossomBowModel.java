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
 * 落芳弓 M3-A1 高精 5 段棱角倒角流线反曲弓主干 + 核心专属三维异形外挂骨骼（128×128 UV）：
 * - 告别粗方砖硬拼：上下弓臂均升级为 5 段渐细双层十字倒角流线曲面 + 金属衔接箍环；
 * - 分布式柔性弯弓物理：拉弓时 5 段弓臂按弹性曲线渐进弯折，FK 正向运动学精确追踪弓梢弦槽并死锁细发光 V 字弦；
 * - 「五核五形」异形外挂随弓臂同步弯曲（M3-A1 率先精雕 3 态剪影）：
 *   1. 空弓：0.30 纤细螺旋翠绿藤条 + 0.16 轻薄多角度舒展嫩叶 + 简约原木箭；
 *   2. 🌹 红棘心：鎏金荆棘护手刺冠 + 弓臂外脊 8 根锋锐后掠血红棘刃 + 血玫瑰尖瓣弓梢 + 血棘倒钩战矛箭；
 *   3. 🥀 枯荣咒：打破对称！不对称扭曲漆黑枯木枝杈 + 惨白尖利骨棘 + 残缺黑曜石魔爪梢 + 灵魂青鬼火长矛箭！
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

	// 分布式柔性弯曲角度（总弯折 11.5° 自然分配到 s1/s2/s3 三段，呈现优雅弓弧！）
	private static final float BEND_S1 = -4.5F;
	private static final float BEND_S2 = -4.0F;
	private static final float BEND_S3 = -3.0F;
	private static final float MAX_STRING_PULL = 6.4F;

	// 弓臂骨骼引用（用于动态弯曲与显隐各核心专属外挂）
	private final ModelPart upperS1, upperS2, upperS3;
	private final ModelPart lowerS1, lowerS2, lowerS3;

	// 各核心专属弓身外挂构件组
	private final ModelPart[] emptyDecorParts;
	private final ModelPart[] redthornDecorParts;
	private final ModelPart[] witherDecorParts;

	// 实时动态双段发光弓弦 + 3 套专属立体箭矢
	private final ModelPart upperString;
	private final ModelPart lowerString;
	private final ModelPart arrowRoot;
	private final ModelPart arrowDefault;
	private final ModelPart arrowRedthorn;
	private final ModelPart arrowWither;

	public FallingBlossomBowModel(ModelPart root) {
		super(root, RenderTypes::entityCutout);

		ModelPart grip = root.getChild("grip");
		ModelPart gripEmpty = grip.getChild("grip_empty");
		ModelPart gripRedthorn = grip.getChild("grip_redthorn");
		ModelPart gripWither = grip.getChild("grip_wither");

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
				gripEmpty,
				upperS1.getChild("u1_empty"), upperS2.getChild("u2_empty"), upperS4.getChild("u4_empty"), upperS5.getChild("u5_empty"),
				lowerS1.getChild("l1_empty"), lowerS2.getChild("l2_empty"), lowerS4.getChild("l4_empty"), lowerS5.getChild("l5_empty")
		};
		this.redthornDecorParts = new ModelPart[]{
				gripRedthorn,
				upperS1.getChild("u1_redthorn"), upperS2.getChild("u2_redthorn"), upperS3.getChild("u3_redthorn"), upperS5.getChild("u5_redthorn"),
				lowerS1.getChild("l1_redthorn"), lowerS2.getChild("l2_redthorn"), lowerS3.getChild("l3_redthorn"), lowerS5.getChild("l5_redthorn")
		};
		this.witherDecorParts = new ModelPart[]{
				gripWither,
				upperS1.getChild("u1_wither"), upperS2.getChild("u2_wither"), upperS3.getChild("u3_wither"), upperS5.getChild("u5_wither"),
				lowerS1.getChild("l1_wither"), lowerS2.getChild("l2_wither"), lowerS4.getChild("l4_wither"), lowerS5.getChild("l5_wither")
		};

		this.upperString = root.getChild("upper_string");
		this.lowerString = root.getChild("lower_string");
		this.arrowRoot = root.getChild("arrow_root");
		this.arrowDefault = this.arrowRoot.getChild("arrow_default");
		this.arrowRedthorn = this.arrowRoot.getChild("arrow_redthorn");
		this.arrowWither = this.arrowRoot.getChild("arrow_wither");
	}

	/**
	 * 纯函数 5 段正向运动学：根据当前 BowRenderState 精确计算上弓梢弦槽坐标 [tipX, tipY]，
	 * 供弓弦与枯荣咒悬空公转魂晶共用，彻底避免 26.3 延迟渲染队列的跨帧状态竞争。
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

		// ==================== 1. 中央精雕收腰八角握把 + 双阶护环 + 神龛托座（饱满史诗体量） ====================
		PartDefinition grip = root.addOrReplaceChild("grip",
				CubeListBuilder.create()
						// 十字倒角八角丝绸缠绕握把（力量感饱满且带精细八角倒角）
						.texOffs(96, 32).addBox(-1.15F, -2.45F, -0.82F, 1.98F, 4.9F, 1.64F)
						.texOffs(96, 32).addBox(-0.85F, -2.45F, -1.08F, 1.38F, 4.9F, 2.16F)
						// 上下两阶精工金属护手箍环
						.texOffs(32, 0).addBox(-1.72F, 1.72F, -1.25F, 2.85F, 0.85F, 2.50F)
						.texOffs(32, 0).addBox(-1.45F, 2.40F, -1.02F, 2.38F, 0.52F, 2.04F)
						.texOffs(32, 0).addBox(-1.72F, -2.57F, -1.25F, 2.85F, 0.85F, 2.50F)
						.texOffs(32, 0).addBox(-1.45F, -2.92F, -1.02F, 2.38F, 0.52F, 2.04F)
						// 弓背正前流线雕花主花神龛底座（向 -X 伸出优雅承托花朵）
						.texOffs(32, 0).addBox(-2.65F, -1.40F, -1.12F, 1.78F, 2.80F, 2.24F)
						.texOffs(32, 6).addBox(-2.98F, -0.82F, -0.78F, 0.65F, 1.64F, 1.56F),
				PartPose.ZERO
		);

		// 握把外挂 - 空弓：纤细斜绕翠绿嫩藤 + 微型双叶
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

		// 握把外挂 - 🌹 红棘心：华丽鎏金荆棘护手刺冠（4 根微弯尖刺护翼环抱中央玫瑰！）
		PartDefinition gripRed = grip.addOrReplaceChild("grip_redthorn", CubeListBuilder.create(), PartPose.ZERO);
		gripRed.addOrReplaceChild("gr_wing_ul",
				CubeListBuilder.create()
						.texOffs(32, 0).addBox(-0.28F, 0.0F, -0.28F, 0.56F, 2.8F, 0.56F)
						.texOffs(32, 32).addBox(-0.22F, 2.45F, -0.22F, 0.44F, 1.55F, 0.44F),
				PartPose.offsetAndRotation(-1.95F, 1.55F, 1.05F, 0.32F, 0.28F, 0.72F)
		);
		gripRed.addOrReplaceChild("gr_wing_ur",
				CubeListBuilder.create()
						.texOffs(32, 0).addBox(-0.28F, 0.0F, -0.28F, 0.56F, 2.8F, 0.56F)
						.texOffs(32, 32).addBox(-0.22F, 2.45F, -0.22F, 0.44F, 1.55F, 0.44F),
				PartPose.offsetAndRotation(-1.95F, 1.55F, -1.05F, -0.32F, -0.28F, 0.72F)
		);
		gripRed.addOrReplaceChild("gr_wing_dl",
				CubeListBuilder.create()
						.texOffs(32, 0).addBox(-0.28F, -2.8F, -0.28F, 0.56F, 2.8F, 0.56F)
						.texOffs(32, 32).addBox(-0.22F, -4.0F, -0.22F, 0.44F, 1.55F, 0.44F),
				PartPose.offsetAndRotation(-1.95F, -1.55F, 1.05F, -0.32F, 0.28F, -0.72F)
		);
		gripRed.addOrReplaceChild("gr_wing_dr",
				CubeListBuilder.create()
						.texOffs(32, 0).addBox(-0.28F, -2.8F, -0.28F, 0.56F, 2.8F, 0.56F)
						.texOffs(32, 32).addBox(-0.22F, -4.0F, -0.22F, 0.44F, 1.55F, 0.44F),
				PartPose.offsetAndRotation(-1.95F, -1.55F, -1.05F, 0.32F, -0.28F, -0.72F)
		);

		// 握把外挂 - 🥀 枯荣咒：不对称残缺黑曜石骨笼护爪（惨白尖骨刺斜伸护持凋零玫瑰）
		PartDefinition gripWither = grip.addOrReplaceChild("grip_wither", CubeListBuilder.create(), PartPose.ZERO);
		gripWither.addOrReplaceChild("gw_bone_top",
				CubeListBuilder.create()
						.texOffs(32, 32).addBox(-0.30F, 0.0F, -0.30F, 0.60F, 3.1F, 0.60F)
						.texOffs(32, 32).addBox(-0.21F, 2.75F, -0.21F, 0.42F, 1.55F, 0.42F),
				PartPose.offsetAndRotation(-2.0F, 1.75F, 0.90F, 0.42F, 0.15F, 0.92F)
		);
		gripWither.addOrReplaceChild("gw_bone_mid",
				CubeListBuilder.create().texOffs(32, 32).addBox(-0.26F, -2.75F, -0.26F, 0.52F, 2.75F, 0.52F),
				PartPose.offsetAndRotation(-1.85F, -1.35F, -1.0F, 0.52F, -0.20F, -1.05F)
		);
		gripWither.addOrReplaceChild("gw_thorn_spike",
				CubeListBuilder.create().texOffs(64, 0).addBox(-0.28F, 0.0F, -0.28F, 0.56F, 2.4F, 0.56F),
				PartPose.offsetAndRotation(-1.55F, -2.15F, 0.85F, -0.35F, 0.40F, -0.62F)
		);

		// ==================== 2. 上反曲 5 段棱角流线弓臂（饱满力量感 + 优雅八角锥度） ====================
		PartDefinition u1 = root.addOrReplaceChild("upper_s1",
				beveledLimbCubes(1.72F, L1 + 0.30F, 1.38F, true),
				PartPose.offsetAndRotation(0.0F, ROOT_Y, 0.0F, 0.0F, 0.0F, A1_BASE * Mth.DEG_TO_RAD)
		);
		addEmptyUpperVine(u1, "u1_empty", 1.1F, 1.15F, 1.0F);
		addRedthornUpperSpike(u1, "u1_redthorn", 1.25F, 2.35F, 0.72F, -0.82F);
		addWitherUpperBranch1(u1, "u1_wither");

		PartDefinition u2 = u1.addOrReplaceChild("upper_s2",
				beveledLimbCubes(1.54F, L2 + 0.28F, 1.22F, true),
				PartPose.offsetAndRotation(0.0F, L1, 0.0F, 0.0F, 0.0F, A2_REL * Mth.DEG_TO_RAD)
		);
		addEmptyUpperVine(u2, "u2_empty", 1.2F, -1.02F, -1.0F);
		addRedthornUpperSpike(u2, "u2_redthorn", 1.35F, 2.65F, 0.66F, -0.74F);
		addWitherUpperBranch2(u2, "u2_wither");

		PartDefinition u3 = u2.addOrReplaceChild("upper_s3",
				beveledLimbCubes(1.32F, L3 + 0.26F, 1.06F, true),
				PartPose.offsetAndRotation(0.0F, L2, 0.0F, 0.0F, 0.0F, A3_REL * Mth.DEG_TO_RAD)
		);
		addRedthornUpperSpike(u3, "u3_redthorn", 1.15F, 2.35F, 0.58F, -0.64F);
		addWitherUpperBoneSpur(u3, "u3_wither");

		PartDefinition u4 = u3.addOrReplaceChild("upper_s4",
				beveledLimbCubes(1.10F, L4 + 0.24F, 0.88F, true),
				PartPose.offsetAndRotation(0.0F, L3, 0.0F, 0.0F, 0.0F, A4_REL * Mth.DEG_TO_RAD)
		);
		addEmptyUpperVine(u4, "u4_empty", 1.0F, 0.80F, 1.0F);

		PartDefinition u5 = u4.addOrReplaceChild("upper_s5",
				CubeListBuilder.create()
						// 精雕鎏金反曲弓梢主骨 + 弦槽卡扣
						.texOffs(32, 0).addBox(-0.48F, -0.18F, -0.40F, 0.96F, 2.25F, 0.80F)
						.texOffs(32, 0).addBox(-0.34F, -0.18F, -0.52F, 0.68F, 2.10F, 1.04F)
						.texOffs(32, 6).addBox(0.22F, 1.38F, -0.32F, 0.45F, 0.54F, 0.64F),
				PartPose.offsetAndRotation(0.0F, L4, 0.0F, 0.0F, 0.0F, A5_REL * Mth.DEG_TO_RAD)
		);
		// 空弓上梢：微雕双叶嫩蕾
		PartDefinition u5Empty = u5.addOrReplaceChild("u5_empty", CubeListBuilder.create(), PartPose.ZERO);
		u5Empty.addOrReplaceChild("u5_bud",
				CubeListBuilder.create().texOffs(96, 0).addBox(-0.48F, 1.92F, -0.48F, 0.96F, 1.25F, 0.96F),
				PartPose.ZERO
		);
		u5Empty.addOrReplaceChild("u5_leaf",
				CubeListBuilder.create().texOffs(64, 0).addBox(-0.92F, 1.55F, -0.11F, 1.05F, 1.45F, 0.22F),
				PartPose.rotation(0.0F, 0.35F, 0.40F)
		);
		// 红棘上梢：顺着反曲流线优雅前掠收尖的血玫瑰刀刃梢！
		PartDefinition u5Red = u5.addOrReplaceChild("u5_redthorn", CubeListBuilder.create(), PartPose.ZERO);
		u5Red.addOrReplaceChild("u5_blade",
				CubeListBuilder.create()
						.texOffs(32, 32).addBox(-0.55F, 1.55F, -0.20F, 0.95F, 2.20F, 0.40F)
						.texOffs(96, 0).addBox(-0.42F, 3.30F, -0.14F, 0.68F, 1.55F, 0.28F),
				PartPose.rotation(0.0F, 0.0F, -0.18F)
		);
		// 枯荣上梢：漆黑锯齿骨爪弯钩梢！
		PartDefinition u5Wither = u5.addOrReplaceChild("u5_wither", CubeListBuilder.create(), PartPose.ZERO);
		u5Wither.addOrReplaceChild("u5_hook",
				CubeListBuilder.create()
						.texOffs(32, 0).addBox(-0.52F, 1.65F, -0.28F, 0.80F, 2.05F, 0.56F)
						.texOffs(32, 32).addBox(-1.12F, 2.95F, -0.18F, 1.15F, 0.62F, 0.36F)
						.texOffs(64, 32).addBox(-0.36F, 3.35F, -0.22F, 0.62F, 0.95F, 0.44F),
				PartPose.rotation(0.0F, 0.0F, -0.20F)
		);

		// ==================== 3. 下反曲 5 段棱角流线弓臂（流线主干镜像，枯荣外挂故意非对称！） ====================
		PartDefinition l1 = root.addOrReplaceChild("lower_s1",
				beveledLimbCubes(1.72F, L1 + 0.30F, 1.38F, false),
				PartPose.offsetAndRotation(0.0F, -ROOT_Y, 0.0F, 0.0F, 0.0F, -A1_BASE * Mth.DEG_TO_RAD)
		);
		addEmptyLowerVine(l1, "l1_empty", -1.1F, -1.15F, -1.0F);
		addRedthornLowerSpike(l1, "l1_redthorn", -1.25F, 2.35F, 0.72F, -0.82F);
		addWitherLowerBranch1(l1, "l1_wither");

		PartDefinition l2 = l1.addOrReplaceChild("lower_s2",
				beveledLimbCubes(1.54F, L2 + 0.28F, 1.22F, false),
				PartPose.offsetAndRotation(0.0F, -L1, 0.0F, 0.0F, 0.0F, -A2_REL * Mth.DEG_TO_RAD)
		);
		addEmptyLowerVine(l2, "l2_empty", -1.2F, 1.02F, 1.0F);
		addRedthornLowerSpike(l2, "l2_redthorn", -1.35F, 2.65F, 0.66F, -0.74F);
		addWitherLowerBranch2(l2, "l2_wither");

		PartDefinition l3 = l2.addOrReplaceChild("lower_s3",
				beveledLimbCubes(1.32F, L3 + 0.26F, 1.06F, false),
				PartPose.offsetAndRotation(0.0F, -L2, 0.0F, 0.0F, 0.0F, -A3_REL * Mth.DEG_TO_RAD)
		);
		addRedthornLowerSpike(l3, "l3_redthorn", -1.15F, 2.35F, 0.58F, -0.64F);

		PartDefinition l4 = l3.addOrReplaceChild("lower_s4",
				beveledLimbCubes(1.10F, L4 + 0.24F, 0.88F, false),
				PartPose.offsetAndRotation(0.0F, -L3, 0.0F, 0.0F, 0.0F, -A4_REL * Mth.DEG_TO_RAD)
		);
		addEmptyLowerVine(l4, "l4_empty", -1.0F, -0.80F, -1.0F);
		addWitherLowerAsymClaw(l4, "l4_wither");

		PartDefinition l5 = l4.addOrReplaceChild("lower_s5",
				CubeListBuilder.create()
						.texOffs(32, 0).addBox(-0.48F, -2.07F, -0.40F, 0.96F, 2.25F, 0.80F)
						.texOffs(32, 0).addBox(-0.34F, -1.92F, -0.52F, 0.68F, 2.10F, 1.04F)
						.texOffs(32, 6).addBox(0.22F, -1.92F, -0.32F, 0.45F, 0.54F, 0.64F),
				PartPose.offsetAndRotation(0.0F, -L4, 0.0F, 0.0F, 0.0F, -A5_REL * Mth.DEG_TO_RAD)
		);
		PartDefinition l5Empty = l5.addOrReplaceChild("l5_empty", CubeListBuilder.create(), PartPose.ZERO);
		l5Empty.addOrReplaceChild("l5_bud",
				CubeListBuilder.create().texOffs(96, 0).addBox(-0.48F, -3.17F, -0.48F, 0.96F, 1.25F, 0.96F),
				PartPose.ZERO
		);
		l5Empty.addOrReplaceChild("l5_leaf",
				CubeListBuilder.create().texOffs(64, 0).addBox(-0.92F, -3.00F, -0.11F, 1.05F, 1.45F, 0.22F),
				PartPose.rotation(0.0F, -0.35F, -0.40F)
		);
		PartDefinition l5Red = l5.addOrReplaceChild("l5_redthorn", CubeListBuilder.create(), PartPose.ZERO);
		l5Red.addOrReplaceChild("l5_blade",
				CubeListBuilder.create()
						.texOffs(32, 32).addBox(-0.55F, -3.75F, -0.20F, 0.95F, 2.20F, 0.40F)
						.texOffs(96, 0).addBox(-0.42F, -4.85F, -0.14F, 0.68F, 1.55F, 0.28F),
				PartPose.rotation(0.0F, 0.0F, 0.18F)
		);
		PartDefinition l5Wither = l5.addOrReplaceChild("l5_wither", CubeListBuilder.create(), PartPose.ZERO);
		l5Wither.addOrReplaceChild("l5_hook",
				CubeListBuilder.create()
						.texOffs(32, 0).addBox(-0.52F, -3.70F, -0.28F, 0.80F, 2.05F, 0.56F)
						.texOffs(32, 32).addBox(-1.26F, -3.55F, -0.18F, 1.25F, 0.62F, 0.36F)
						.texOffs(64, 32).addBox(-0.34F, -4.45F, -0.22F, 0.58F, 1.15F, 0.44F),
				PartPose.rotation(0.0F, 0.0F, 0.24F)
		);

		// ==================== 4. 锐利清晰动态双段发光弓弦（0.36×0.36 稳定抗锯齿光丝） ====================
		root.addOrReplaceChild("upper_string",
				CubeListBuilder.create().texOffs(0, 64).addBox(-0.18F, 0.0F, -0.18F, 0.36F, 1.0F, 0.36F),
				PartPose.ZERO
		);
		root.addOrReplaceChild("lower_string",
				CubeListBuilder.create().texOffs(0, 64).addBox(-0.18F, 0.0F, -0.18F, 0.36F, 1.0F, 0.36F),
				PartPose.ZERO
		);

		// ==================== 5. 核心专属 3D 立体搭弦箭矢 ====================
		PartDefinition arrowRoot = root.addOrReplaceChild("arrow_root", CubeListBuilder.create(), PartPose.ZERO);

		// 默认/过渡箭
		arrowRoot.addOrReplaceChild("arrow_default",
				CubeListBuilder.create()
						.texOffs(32, 64).addBox(-13.8F, -0.26F, -0.26F, 13.8F, 0.52F, 0.52F)
						.texOffs(64, 64).addBox(-3.2F, -1.25F, -0.10F, 2.9F, 2.5F, 0.20F)
						.texOffs(64, 64).addBox(-3.2F, -0.10F, -1.25F, 2.9F, 0.20F, 2.5F)
						.texOffs(96, 64).addBox(-15.4F, -0.75F, -0.28F, 2.2F, 1.5F, 0.56F)
						.texOffs(96, 64).addBox(-16.3F, -0.35F, -0.22F, 1.2F, 0.7F, 0.44F),
				PartPose.ZERO
		);

		// 🌹 红棘心专属：猩红玫瑰倒钩血矛箭！
		PartDefinition arrowRed = arrowRoot.addOrReplaceChild("arrow_redthorn",
				CubeListBuilder.create()
						.texOffs(32, 64).addBox(-14.2F, -0.28F, -0.28F, 14.2F, 0.56F, 0.56F)
						// 四片优雅斜掠绯红玫瑰翎羽
						.texOffs(64, 64).addBox(-3.8F, -1.45F, -0.10F, 3.5F, 2.9F, 0.20F)
						.texOffs(64, 64).addBox(-3.8F, -0.10F, -1.45F, 3.5F, 0.20F, 2.9F)
						// 鎏金箭颈箍
						.texOffs(32, 0).addBox(-13.5F, -0.48F, -0.48F, 0.9F, 0.96F, 0.96F)
						// 凌厉长棱血矛尖
						.texOffs(96, 64).addBox(-16.2F, -0.82F, -0.24F, 2.9F, 1.64F, 0.48F)
						.texOffs(96, 64).addBox(-17.4F, -0.36F, -0.18F, 1.5F, 0.72F, 0.36F),
				PartPose.ZERO
		);
		// 双侧后掠血棘倒钩刃！
		arrowRed.addOrReplaceChild("ar_barb_u",
				CubeListBuilder.create().texOffs(32, 32).addBox(-0.22F, 0.0F, -0.12F, 0.44F, 1.85F, 0.24F),
				PartPose.offsetAndRotation(-14.2F, 0.35F, 0.0F, 0.0F, 0.0F, -0.92F)
		);
		arrowRed.addOrReplaceChild("ar_barb_d",
				CubeListBuilder.create().texOffs(32, 32).addBox(-0.22F, -1.85F, -0.12F, 0.44F, 1.85F, 0.24F),
				PartPose.offsetAndRotation(-14.2F, -0.35F, 0.0F, 0.0F, 0.0F, 0.92F)
		);

		// 🥀 枯荣咒专属：黑曜骨节箭杆 + 破损暗紫棘羽 + 电光灵魂青鬼火长枪尖！
		PartDefinition arrowWither = arrowRoot.addOrReplaceChild("arrow_wither",
				CubeListBuilder.create()
						.texOffs(32, 64).addBox(-14.4F, -0.26F, -0.26F, 14.4F, 0.52F, 0.52F)
						// 惨白骨节环点缀箭杆
						.texOffs(32, 32).addBox(-6.5F, -0.44F, -0.44F, 0.7F, 0.88F, 0.88F)
						.texOffs(32, 32).addBox(-11.2F, -0.44F, -0.44F, 0.7F, 0.88F, 0.88F)
						// 撕裂状暗紫羽翼
						.texOffs(64, 64).addBox(-3.6F, -1.55F, -0.10F, 3.2F, 3.1F, 0.20F)
						.texOffs(64, 64).addBox(-3.6F, -0.10F, -1.55F, 3.2F, 0.20F, 3.1F)
						// 电光灵魂青超长菱形鬼火尖刃！
						.texOffs(64, 32).addBox(-16.6F, -0.78F, -0.22F, 3.2F, 1.56F, 0.44F)
						.texOffs(64, 32).addBox(-16.6F, -0.22F, -0.78F, 3.2F, 0.44F, 1.56F)
						.texOffs(96, 64).addBox(-18.0F, -0.32F, -0.32F, 1.7F, 0.64F, 0.64F),
				PartPose.ZERO
		);
		arrowWither.addOrReplaceChild("aw_spur",
				CubeListBuilder.create().texOffs(32, 32).addBox(-0.18F, 0.0F, -0.18F, 0.36F, 1.6F, 0.36F),
				PartPose.offsetAndRotation(-13.4F, 0.2F, 0.0F, 0.0F, 0.0F, -1.08F)
		);

		return LayerDefinition.create(mesh, 128, 128);
	}

	/**
	 * 双层十字倒角流线木弓臂段（宽薄主木 + 窄厚倒角脊 + 端头精致金属箍环，彻底告别生硬方砖感！）
	 */
	private static CubeListBuilder beveledLimbCubes(float widthX, float lenY, float depthZ, boolean upward) {
		float yStart = upward ? -0.12F : -(lenY - 0.12F);
		float ringY = upward ? (lenY - 0.52F) : -(lenY - 0.16F);
		return CubeListBuilder.create()
				// 宽薄主木骨
				.texOffs(0, 0).addBox(-widthX * 0.5F, yStart, -depthZ * 0.36F, widthX, lenY, depthZ * 0.72F)
				// 窄厚倒角木脊（形成八角精致横截面）
				.texOffs(0, 4).addBox(-widthX * 0.34F, yStart, -depthZ * 0.5F, widthX * 0.68F, lenY, depthZ)
				// 段落衔接处纤细雕花金属卡箍
				.texOffs(32, 0).addBox(-widthX * 0.56F, ringY, -depthZ * 0.54F, widthX * 1.12F, 0.38F, depthZ * 1.08F);
	}

	private static void addEmptyUpperVine(PartDefinition parent, String name, float y, float zLeaf, float zSign) {
		PartDefinition g = parent.addOrReplaceChild(name, CubeListBuilder.create(), PartPose.ZERO);
		// 贴合饱满弓臂的纤细斜绕藤条
		g.addOrReplaceChild("vine",
				CubeListBuilder.create().texOffs(64, 0).addBox(-0.92F, -0.18F, -0.78F, 1.84F, 0.36F, 1.56F),
				PartPose.offsetAndRotation(0.0F, y, 0.0F, 0.28F * zSign, 0.0F, 0.36F)
		);
		// 轻薄多角度舒展雕刻叶片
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

	private static void addRedthornUpperSpike(PartDefinition parent, String name, float y, float len, float baseW, float xOffset) {
		PartDefinition g = parent.addOrReplaceChild(name, CubeListBuilder.create(), PartPose.ZERO);
		// 沿弓背外脊后掠斜刺的锋利双层血红玫瑰棘刃！
		g.addOrReplaceChild("spike",
				CubeListBuilder.create()
						.texOffs(32, 32).addBox(-baseW * 0.5F, 0.0F, -0.20F, baseW, len * 0.65F, 0.40F)
						.texOffs(96, 0).addBox(-baseW * 0.32F, len * 0.55F, -0.14F, baseW * 0.64F, len * 0.55F, 0.28F),
				PartPose.offsetAndRotation(xOffset, y, 0.0F, 0.0F, 0.0F, 0.68F)
		);
		// 纤细红棘藤环
		g.addOrReplaceChild("band",
				CubeListBuilder.create().texOffs(64, 0).addBox(-0.90F, -0.16F, -0.76F, 1.80F, 0.32F, 1.52F),
				PartPose.offsetAndRotation(0.0F, y - 0.35F, 0.0F, 0.22F, 0.0F, 0.28F)
		);
	}

	private static void addRedthornLowerSpike(PartDefinition parent, String name, float y, float len, float baseW, float xOffset) {
		PartDefinition g = parent.addOrReplaceChild(name, CubeListBuilder.create(), PartPose.ZERO);
		g.addOrReplaceChild("spike",
				CubeListBuilder.create()
						.texOffs(32, 32).addBox(-baseW * 0.5F, -len * 0.65F, -0.20F, baseW, len * 0.65F, 0.40F)
						.texOffs(96, 0).addBox(-baseW * 0.32F, -len * 1.10F, -0.14F, baseW * 0.64F, len * 0.55F, 0.28F),
				PartPose.offsetAndRotation(xOffset, y, 0.0F, 0.0F, 0.0F, -0.68F)
		);
		g.addOrReplaceChild("band",
				CubeListBuilder.create().texOffs(64, 0).addBox(-0.90F, -0.16F, -0.76F, 1.80F, 0.32F, 1.52F),
				PartPose.offsetAndRotation(0.0F, y + 0.35F, 0.0F, -0.22F, 0.0F, -0.28F)
		);
	}

	// 枯荣咒专属不对称扭曲枯木枝与惨白骨棘
	private static void addWitherUpperBranch1(PartDefinition parent, String name) {
		PartDefinition g = parent.addOrReplaceChild(name, CubeListBuilder.create(), PartPose.ZERO);
		g.addOrReplaceChild("branch",
				CubeListBuilder.create()
						.texOffs(0, 0).addBox(-0.28F, 0.0F, -0.28F, 0.56F, 2.55F, 0.56F)
						.texOffs(32, 32).addBox(-0.21F, 2.25F, -0.21F, 0.42F, 1.55F, 0.42F),
				PartPose.offsetAndRotation(-0.78F, 1.1F, 0.42F, 0.32F, 0.15F, 0.85F)
		);
	}

	private static void addWitherUpperBranch2(PartDefinition parent, String name) {
		PartDefinition g = parent.addOrReplaceChild(name, CubeListBuilder.create(), PartPose.ZERO);
		g.addOrReplaceChild("twig",
				CubeListBuilder.create()
						.texOffs(0, 0).addBox(-0.26F, 0.0F, -0.26F, 0.52F, 3.15F, 0.52F)
						.texOffs(64, 0).addBox(-0.78F, 1.55F, -0.22F, 0.84F, 0.48F, 0.44F),
				PartPose.offsetAndRotation(-0.72F, 0.9F, -0.34F, -0.28F, -0.20F, 0.95F)
		);
		g.addOrReplaceChild("bone_fang",
				CubeListBuilder.create().texOffs(32, 32).addBox(-0.21F, 0.0F, -0.21F, 0.42F, 2.35F, 0.42F),
				PartPose.offsetAndRotation(-0.76F, 2.1F, 0.38F, 0.25F, 0.0F, 0.55F)
		);
	}

	private static void addWitherUpperBoneSpur(PartDefinition parent, String name) {
		PartDefinition g = parent.addOrReplaceChild(name, CubeListBuilder.create(), PartPose.ZERO);
		g.addOrReplaceChild("spur",
				CubeListBuilder.create().texOffs(32, 32).addBox(-0.21F, 0.0F, -0.21F, 0.42F, 2.15F, 0.42F),
				PartPose.offsetAndRotation(-0.62F, 1.2F, 0.0F, 0.0F, 0.0F, 0.78F)
		);
	}

	private static void addWitherLowerBranch1(PartDefinition parent, String name) {
		PartDefinition g = parent.addOrReplaceChild(name, CubeListBuilder.create(), PartPose.ZERO);
		g.addOrReplaceChild("claw",
				CubeListBuilder.create().texOffs(32, 32).addBox(-0.24F, -2.45F, -0.24F, 0.48F, 2.45F, 0.48F),
				PartPose.offsetAndRotation(-0.76F, -1.4F, -0.38F, -0.35F, 0.15F, -0.92F)
		);
	}

	private static void addWitherLowerBranch2(PartDefinition parent, String name) {
		PartDefinition g = parent.addOrReplaceChild(name, CubeListBuilder.create(), PartPose.ZERO);
		g.addOrReplaceChild("gnarl",
				CubeListBuilder.create()
						.texOffs(0, 0).addBox(-0.28F, -2.85F, -0.28F, 0.56F, 2.85F, 0.56F)
						.texOffs(32, 32).addBox(-0.19F, -4.15F, -0.19F, 0.38F, 1.55F, 0.38F),
				PartPose.offsetAndRotation(-0.70F, -1.1F, 0.42F, 0.30F, -0.18F, -0.78F)
		);
	}

	private static void addWitherLowerAsymClaw(PartDefinition parent, String name) {
		PartDefinition g = parent.addOrReplaceChild(name, CubeListBuilder.create(), PartPose.ZERO);
		g.addOrReplaceChild("back_barb",
				CubeListBuilder.create().texOffs(32, 32).addBox(-0.19F, -2.0F, -0.19F, 0.38F, 2.0F, 0.38F),
				PartPose.offsetAndRotation(0.46F, -1.0F, 0.0F, 0.0F, 0.0F, 0.82F)
		);
	}

	@Override
	public void setupAnim(BowRenderState state) {
		this.resetPose();

		FlowerCoreType visualCore = state.depleted() ? null : state.socketedCore();
		boolean isRedthorn = visualCore == FlowerCoreType.REDTHORN;
		boolean isWither = visualCore == FlowerCoreType.WITHER_CURSE;
		boolean useEmptyDecor = !isRedthorn && !isWither;

		setGroupVisible(this.emptyDecorParts, useEmptyDecor);
		setGroupVisible(this.redthornDecorParts, isRedthorn);
		setGroupVisible(this.witherDecorParts, isWither);

		float pull = state.drawing() ? Mth.clamp(state.pullProgress(), 0.0F, 1.0F) : 0.0F;
		float smoothPull = pull * pull * (3.0F - 2.0F * pull);
		float fullVibe = state.isFullCharge() ? Mth.sin(state.animTimeSec() * 40.0F) * 0.006F : 0.0F;

		// 分布式 3 段渐进弹性弯曲（弧线无比优雅真实！）
		float d1 = (smoothPull * BEND_S1) * Mth.DEG_TO_RAD + fullVibe;
		float d2 = (smoothPull * BEND_S2) * Mth.DEG_TO_RAD;
		float d3 = (smoothPull * BEND_S3) * Mth.DEG_TO_RAD;

		this.upperS1.zRot = A1_BASE * Mth.DEG_TO_RAD + d1;
		this.upperS2.zRot = A2_REL * Mth.DEG_TO_RAD + d2;
		this.upperS3.zRot = A3_REL * Mth.DEG_TO_RAD + d3;

		this.lowerS1.zRot = -this.upperS1.zRot;
		this.lowerS2.zRot = -this.upperS2.zRot;
		this.lowerS3.zRot = -this.upperS3.zRot;

		float[] tip = computeUpperTipAnchor(state);
		float tipX = tip[0];
		float tipY = tip[1];

		float nockX = tipX + smoothPull * MAX_STRING_PULL;
		positionStringSegment(this.upperString, nockX, 0.0F, tipX, tipY);
		positionStringSegment(this.lowerString, nockX, 0.0F, tipX, -tipY);

		// 核心专属 3D 立体箭矢
		boolean showArrow = state.drawing() && pull > 0.02F;
		this.arrowRoot.visible = showArrow;
		if (showArrow) {
			this.arrowRoot.x = nockX;
			this.arrowRoot.y = 0.0F;
			this.arrowRoot.z = 0.0F;
			this.arrowDefault.visible = useEmptyDecor;
			this.arrowRedthorn.visible = isRedthorn;
			this.arrowWither.visible = isWither;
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

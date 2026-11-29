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
 * 落芳弓 3D 优雅反曲藤蔓弓骨骼模型（M3.1 原版 Minecraft 精致体素风）：
 * - 局部坐标系以中央握把为原点 (0,0,0)：+Y 上弓臂、-Y 下弓臂、-X 弓背朝前（射箭方向）、+X 拉弦方向、±Z 左右立体宽度；
 * - 6 套专属体素皮肤共用一套精密 UV 图集（64×64）；
 * - 实时物理动画：
 *   1. 双 S 反曲上下弓臂随 pullProgress 柔和受力向后弯折（0° → ±11°）；
 *   2. 正向运动学精确追踪弓梢弦槽 3D 坐标，驱动上下两段发光弦 144Hz 丝滑绷紧成 V 字（零脱节、零穿模）；
 *   3. 拉弓时自动搭上 3D 立体花光箭随搭弦点同步后拉；
 *   4. 弓背中央预留「花神核心神龛基座」（M3.1 为 3D 自转结晶胚胎占位，M3.2 直接在此枢轴接入 5 朵专属 3D 旋转盛放主花！）。
 */
public final class FallingBlossomBowModel extends Model<BowRenderState> {
	// 与骨骼定义完全一致的正向运动学常数（单位：体素，1.0 = 1/16 格）
	private static final float LIMB_ROOT_Y = 2.8F;
	private static final float SHOULDER_LEN = 4.3F;
	private static final float BELLY_LEN = 4.1F;
	private static final float TIP_ANCHOR_X = 0.55F;
	private static final float TIP_ANCHOR_Y = 2.35F;

	private static final float BASE_SHOULDER_DEG = -15.0F;
	private static final float BASE_BELLY_DEG = -22.0F;
	private static final float BASE_TIP_DEG = 50.0F;
	private static final float MAX_BEND_DEG = 10.5F;
	private static final float MAX_STRING_PULL = 6.2F;

	private final ModelPart upperLimb;
	private final ModelPart lowerLimb;
	private final ModelPart upperString;
	private final ModelPart lowerString;
	private final ModelPart nockedArrow;
	private final ModelPart coreGem;

	public FallingBlossomBowModel(ModelPart root) {
		super(root, RenderTypes::entityCutout);
		ModelPart grip = root.getChild("grip");
		this.coreGem = grip.getChild("core_gem");
		this.upperLimb = root.getChild("upper_limb");
		this.lowerLimb = root.getChild("lower_limb");
		this.upperString = root.getChild("upper_string");
		this.lowerString = root.getChild("lower_string");
		this.nockedArrow = root.getChild("nocked_arrow");
	}

	public static LayerDefinition createLayerDefinition() {
		MeshDefinition mesh = new MeshDefinition();
		PartDefinition root = mesh.getRoot();

		// ==================== 1. 中央雕刻握把 + 鎏金护手 + 护花神龛 ====================
		PartDefinition grip = root.addOrReplaceChild("grip",
				CubeListBuilder.create()
						// 皮革/丝绸交叉缠绕主握把
						.texOffs(0, 44).addBox(-1.2F, -2.8F, -0.95F, 2.0F, 5.6F, 1.9F)
						// 上下鎏金立体护手箍环
						.texOffs(24, 0).addBox(-2.2F, 2.0F, -1.25F, 3.2F, 1.15F, 2.5F)
						.texOffs(24, 0).addBox(-2.2F, -3.15F, -1.25F, 3.2F, 1.15F, 2.5F)
						// 弓背前方护花雕花托座（朝 -X 突出）
						.texOffs(24, 0).addBox(-2.75F, -1.6F, -1.1F, 1.65F, 3.2F, 2.2F)
						// 护座左右优雅侧翼装饰
						.texOffs(24, 6).addBox(-2.4F, -2.1F, -1.45F, 1.1F, 4.2F, 0.45F)
						.texOffs(24, 6).addBox(-2.4F, -2.1F, 1.0F, 1.1F, 4.2F, 0.45F)
						// 握把侧边攀爬青藤装饰带
						.texOffs(44, 0).addBox(-1.45F, -1.2F, -1.15F, 2.45F, 0.9F, 2.3F)
						.texOffs(44, 4).addBox(-1.45F, 0.7F, -1.15F, 2.45F, 0.85F, 2.3F),
				PartPose.ZERO
		);

		// M3.1 发光花芯结晶占位体（位于 (-3.35, 0, 0)，M3.2 将在此枢轴升级为 5 朵专属 3D 旋转盛放主花！）
		grip.addOrReplaceChild("core_gem",
				CubeListBuilder.create()
						.texOffs(0, 24).addBox(-0.95F, -0.95F, -0.95F, 1.9F, 1.9F, 1.9F)
						.texOffs(24, 2).addBox(-0.45F, -1.35F, -0.45F, 0.9F, 2.7F, 0.9F),
				PartPose.offset(-3.35F, 0.0F, 0.0F)
		);

		// ==================== 2. 上反曲藤蔓弓臂（3 段 S 形优雅反曲） ====================
		PartDefinition upperLimb = root.addOrReplaceChild("upper_limb",
				CubeListBuilder.create(),
				PartPose.offset(0.0F, LIMB_ROOT_Y, 0.0F)
		);

		PartDefinition upperShoulder = upperLimb.addOrReplaceChild("upper_shoulder",
				CubeListBuilder.create()
						// 第 1 段木弓肩
						.texOffs(0, 0).addBox(-1.0F, 0.0F, -0.85F, 1.9F, 4.55F, 1.7F)
						// 立体缠绕青藤环 + 错落侧向青叶
						.texOffs(44, 0).addBox(-1.25F, 1.15F, -1.08F, 2.35F, 1.25F, 2.16F)
						.texOffs(44, 6).addBox(-1.65F, 2.3F, 0.45F, 1.0F, 1.55F, 0.85F)
						.texOffs(44, 8).addBox(-1.55F, 0.55F, -1.25F, 0.9F, 1.3F, 0.75F),
				PartPose.rotation(0.0F, 0.0F, BASE_SHOULDER_DEG * Mth.DEG_TO_RAD)
		);

		PartDefinition upperBelly = upperShoulder.addOrReplaceChild("upper_belly",
				CubeListBuilder.create()
						// 第 2 段渐细木弓腹
						.texOffs(0, 4).addBox(-0.85F, 0.0F, -0.7F, 1.6F, 4.35F, 1.4F)
						// 弓腹青藤 + 发光侧芽花苞
						.texOffs(44, 2).addBox(-1.1F, 1.35F, -0.92F, 2.1F, 1.15F, 1.84F)
						.texOffs(0, 26).addBox(-1.45F, 2.15F, -0.55F, 1.0F, 1.15F, 1.1F),
				PartPose.offsetAndRotation(0.0F, SHOULDER_LEN, 0.0F, 0.0F, 0.0F, BASE_BELLY_DEG * Mth.DEG_TO_RAD)
		);

		upperBelly.addOrReplaceChild("upper_tip",
				CubeListBuilder.create()
						// 第 3 段向外优雅反翘的金属包边弓梢
						.texOffs(24, 0).addBox(-0.65F, -0.2F, -0.58F, 1.25F, 3.2F, 1.16F)
						// 弓梢末端饱满立雕花苞
						.texOffs(0, 24).addBox(-0.95F, 2.15F, -0.82F, 1.65F, 1.65F, 1.64F)
						// 弦槽精致小扣钩
						.texOffs(24, 8).addBox(0.35F, 2.05F, -0.45F, 0.6F, 0.7F, 0.9F),
				PartPose.offsetAndRotation(0.0F, BELLY_LEN, 0.0F, 0.0F, 0.0F, BASE_TIP_DEG * Mth.DEG_TO_RAD)
		);

		// ==================== 3. 下反曲藤蔓弓臂（与上弓臂严格镜像对称，藤叶错落灵动） ====================
		PartDefinition lowerLimb = root.addOrReplaceChild("lower_limb",
				CubeListBuilder.create(),
				PartPose.offset(0.0F, -LIMB_ROOT_Y, 0.0F)
		);

		PartDefinition lowerShoulder = lowerLimb.addOrReplaceChild("lower_shoulder",
				CubeListBuilder.create()
						.texOffs(0, 0).addBox(-1.0F, -4.55F, -0.85F, 1.9F, 4.55F, 1.7F)
						.texOffs(44, 0).addBox(-1.25F, -2.4F, -1.08F, 2.35F, 1.25F, 2.16F)
						.texOffs(44, 6).addBox(-1.65F, -3.85F, -1.3F, 1.0F, 1.55F, 0.85F)
						.texOffs(44, 8).addBox(-1.55F, -1.85F, 0.5F, 0.9F, 1.3F, 0.75F),
				PartPose.rotation(0.0F, 0.0F, -BASE_SHOULDER_DEG * Mth.DEG_TO_RAD)
		);

		PartDefinition lowerBelly = lowerShoulder.addOrReplaceChild("lower_belly",
				CubeListBuilder.create()
						.texOffs(0, 4).addBox(-0.85F, -4.35F, -0.7F, 1.6F, 4.35F, 1.4F)
						.texOffs(44, 2).addBox(-1.1F, -2.5F, -0.92F, 2.1F, 1.15F, 1.84F)
						.texOffs(0, 26).addBox(-1.45F, -3.3F, -0.55F, 1.0F, 1.15F, 1.1F),
				PartPose.offsetAndRotation(0.0F, -SHOULDER_LEN, 0.0F, 0.0F, 0.0F, -BASE_BELLY_DEG * Mth.DEG_TO_RAD)
		);

		lowerBelly.addOrReplaceChild("lower_tip",
				CubeListBuilder.create()
						.texOffs(24, 0).addBox(-0.65F, -3.0F, -0.58F, 1.25F, 3.2F, 1.16F)
						.texOffs(0, 24).addBox(-0.95F, -3.8F, -0.82F, 1.65F, 1.65F, 1.64F)
						.texOffs(24, 8).addBox(0.35F, -2.75F, -0.45F, 0.6F, 0.7F, 0.9F),
				PartPose.offsetAndRotation(0.0F, -BELLY_LEN, 0.0F, 0.0F, 0.0F, -BASE_TIP_DEG * Mth.DEG_TO_RAD)
		);

		// ==================== 4. 实时动态双段发光弓弦（单位长 1.0，每帧由 FK 精确拉伸旋转连接弓梢与搭弦点！） ====================
		root.addOrReplaceChild("upper_string",
				CubeListBuilder.create()
						.texOffs(20, 24).addBox(-0.22F, 0.0F, -0.22F, 0.44F, 1.0F, 0.44F),
				PartPose.ZERO
		);
		root.addOrReplaceChild("lower_string",
				CubeListBuilder.create()
						.texOffs(20, 24).addBox(-0.22F, 0.0F, -0.22F, 0.44F, 1.0F, 0.44F),
				PartPose.ZERO
		);

		// ==================== 5. 搭弦 3D 立体花光箭（箭尾在原点 (0,0,0) 贴紧搭弦点，箭身沿 -X 指向正前方） ====================
		root.addOrReplaceChild("nocked_arrow",
				CubeListBuilder.create()
						// 立体箭杆（长 13.4 体素）
						.texOffs(36, 24).addBox(-13.4F, -0.35F, -0.35F, 13.4F, 0.7F, 0.7F)
						// 箭尾十字 4 片立体花瓣尾羽
						.texOffs(44, 24).addBox(-3.4F, -1.55F, -0.18F, 3.1F, 3.1F, 0.36F)
						.texOffs(44, 24).addBox(-3.4F, -0.18F, -1.55F, 3.1F, 0.36F, 3.1F)
						// 箭首双层立体棱形结晶箭镞
						.texOffs(54, 24).addBox(-15.0F, -0.95F, -0.55F, 2.2F, 1.9F, 1.1F)
						.texOffs(54, 24).addBox(-15.0F, -0.55F, -0.95F, 2.2F, 1.1F, 1.9F)
						.texOffs(56, 26).addBox(-16.1F, -0.45F, -0.45F, 1.25F, 0.9F, 0.9F),
				PartPose.ZERO
		);

		return LayerDefinition.create(mesh, 64, 64);
	}

	@Override
	public void setupAnim(BowRenderState state) {
		this.resetPose();

		float pull = state.drawing() ? Mth.clamp(state.pullProgress(), 0.0F, 1.0F) : 0.0F;
		// 柔和的三次缓动，让拉弓中后段张力感极其舒服自然
		float smoothPull = pull * pull * (3.0F - 2.0F * pull);

		// 满蓄时极轻微的蓄势微颤（不影响瞄准，只增添实感）
		float fullVibe = state.isFullCharge() ? Mth.sin(state.animTimeSec() * 38.0F) * 0.008F : 0.0F;
		float bendRad = -(smoothPull * MAX_BEND_DEG) * Mth.DEG_TO_RAD + fullVibe;

		// 1. 上下弓臂柔和向后弯折
		this.upperLimb.zRot = bendRad;
		this.lowerLimb.zRot = -bendRad;

		// 2. 正向运动学精确求取当前弯折状态下的上弦槽坐标 (tipX, tipY)
		float a1 = BASE_SHOULDER_DEG * Mth.DEG_TO_RAD + bendRad;
		float a2 = a1 + BASE_BELLY_DEG * Mth.DEG_TO_RAD;
		float a3 = a2 + BASE_TIP_DEG * Mth.DEG_TO_RAD;

		float p1x = -SHOULDER_LEN * Mth.sin(a1);
		float p1y = LIMB_ROOT_Y + SHOULDER_LEN * Mth.cos(a1);

		float p2x = p1x - BELLY_LEN * Mth.sin(a2);
		float p2y = p1y + BELLY_LEN * Mth.cos(a2);

		float tipX = p2x + TIP_ANCHOR_X * Mth.cos(a3) - TIP_ANCHOR_Y * Mth.sin(a3);
		float tipY = p2y + TIP_ANCHOR_X * Mth.sin(a3) + TIP_ANCHOR_Y * Mth.cos(a3);

		// 搭弦点随拉弓进度沿 +X 方向（朝向射手）平滑后拉
		float nockX = tipX + smoothPull * MAX_STRING_PULL;

		// 3. 精确计算并拉伸旋转上下两段发光弓弦，死死锁在弦槽与搭弦点之间！
		positionStringSegment(this.upperString, nockX, 0.0F, tipX, tipY);
		positionStringSegment(this.lowerString, nockX, 0.0F, tipX, -tipY);

		// 4. 搭弦 3D 立体花光箭（仅拉弓时出现，贴紧搭弦点平滑后拉）
		this.nockedArrow.visible = state.drawing() && pull > 0.02F;
		if (this.nockedArrow.visible) {
			this.nockedArrow.x = nockX;
			this.nockedArrow.y = 0.0F;
			this.nockedArrow.z = 0.0F;
		}

		// 5. 中央核心神龛晶体占位体（无核心或耐久归零时隐藏；未枯萎时丝滑自转，拉弓加速；枯萎时停转下沉）
		boolean showCore = state.socketedCore() != null && !state.depleted();
		this.coreGem.visible = showCore;
		if (showCore) {
			if (state.withered()) {
				this.coreGem.xRot = 0.35F;
				this.coreGem.yRot = 0.35F;
				this.coreGem.zRot = 0.45F;
				this.coreGem.y = -0.35F;
			} else {
				float spinSpeed = state.drawing() ? (1.6F + pull * 3.2F) : 1.05F;
				float angle = state.animTimeSec() * spinSpeed;
				this.coreGem.xRot = angle;
				this.coreGem.yRot = angle * 0.72F;
				this.coreGem.zRot = Mth.HALF_PI * 0.5F + Mth.sin(state.animTimeSec() * 2.4F) * 0.12F;
				// 蓄力时微微向前浮起呼吸
				this.coreGem.x = -3.35F - smoothPull * 0.45F;
				float scale = 1.0F + smoothPull * 0.22F;
				this.coreGem.xScale = scale;
				this.coreGem.yScale = scale;
				this.coreGem.zScale = scale;
			}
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

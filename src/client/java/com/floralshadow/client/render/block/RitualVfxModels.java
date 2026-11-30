package com.floralshadow.client.render.block;

import com.floralshadow.FloralShadowMod;
import net.minecraft.client.model.Model;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.core.Direction;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;

import java.util.Set;

/**
 * M3-B2 花神石台 & 萃花台共用实时立体法阵、莲华光冠与玻璃烧瓶动态精华液模型库（256×256 ritual_vfx.png）。
 * 所有动画完全由不可变 VfxState 在 setupAnim 中确定性计算，100% 适配 26.3 延迟 SubmitNodeCollector。
 */
public final class RitualVfxModels {
	public static final Identifier RITUAL_VFX_TEX = FloralShadowMod.id("textures/entity/block/ritual_vfx.png");
	private static final Set<Direction> QUAD_FACE = Set.of(Direction.NORTH);

	private RitualVfxModels() {}

	public record VfxState(float spinRad, float scale, float progress, float animTimeSec, boolean active) {}

	/**
	 * 水平展开的 8 瓣花神神圣魔法光阵（映射 256×256 中 (0,0) 128×128）。
	 */
	public static final class SacredMagicCircleModel extends Model<VfxState> {
		private final ModelPart disk;

		public SacredMagicCircleModel(ModelPart root) {
			super(root, RenderTypes::entityTranslucentEmissive);
			this.disk = root.getChild("disk");
		}

		public static LayerDefinition createLayerDefinition() {
			MeshDefinition mesh = new MeshDefinition();
			PartDefinition root = mesh.getRoot();
			// 以 Y 轴旋转自转，子面绕 X 转 90° 平铺于水平面！
			PartDefinition disk = root.addOrReplaceChild("disk", CubeListBuilder.create(), PartPose.ZERO);
			disk.addOrReplaceChild("quad",
					CubeListBuilder.create().texOffs(0, 0).addBox(-64.0F, -64.0F, 0.0F, 128.0F, 128.0F, 0.0F, QUAD_FACE),
					PartPose.rotation((float) (Math.PI * 0.5), 0.0F, 0.0F)
			);
			return LayerDefinition.create(mesh, 256, 256);
		}

		@Override
		public void setupAnim(VfxState state) {
			this.resetPose();
			this.disk.yRot = state.spinRad();
			float s = state.scale();
			this.disk.xScale = s;
			this.disk.yScale = s;
			this.disk.zScale = s;
		}
	}

	/**
	 * 祭坛仪式升腾绽放的 8 瓣半透明白玉莲华光冠（映射 (128,0) 64×64）。
	 */
	public static final class LotusLightCrownModel extends Model<VfxState> {
		private final ModelPart hub;
		private final ModelPart[] petals = new ModelPart[8];

		public LotusLightCrownModel(ModelPart root) {
			super(root, RenderTypes::entityTranslucentEmissive);
			this.hub = root.getChild("hub");
			for (int i = 0; i < 8; i++) {
				this.petals[i] = this.hub.getChild("lp_" + i).getChild("blade");
			}
		}

		public static LayerDefinition createLayerDefinition() {
			MeshDefinition mesh = new MeshDefinition();
			PartDefinition root = mesh.getRoot();
			PartDefinition hub = root.addOrReplaceChild("hub", CubeListBuilder.create(), PartPose.ZERO);
			for (int i = 0; i < 8; i++) {
				float ang = (float) (Math.PI * 2.0 * i / 8.0);
				PartDefinition r = hub.addOrReplaceChild("lp_" + i, CubeListBuilder.create(), PartPose.rotation(0.0F, ang, 0.0F));
				r.addOrReplaceChild("blade",
						CubeListBuilder.create().texOffs(128, 0).addBox(-32.0F, 0.0F, 0.0F, 64.0F, 64.0F, 0.0F, QUAD_FACE),
						PartPose.offsetAndRotation(0.0F, 0.0F, 18.0F, 0.45F, 0.0F, 0.0F).scaled(0.32F, 0.42F, 1.0F)
				);
			}
			return LayerDefinition.create(mesh, 256, 256);
		}

		@Override
		public void setupAnim(VfxState state) {
			this.resetPose();
			this.hub.yRot = state.spinRad();
			float s = state.scale();
			this.hub.xScale = s;
			this.hub.yScale = s;
			this.hub.zScale = s;
			float open = Mth.lerp(state.progress(), 0.25F, 0.88F) + Mth.sin(state.animTimeSec() * 3.0F) * 0.06F;
			for (int i = 0; i < 8; i++) {
				this.petals[i].xRot = open;
			}
		}
	}

	/**
	 * 萃花台左侧两只透明玻璃凝露烧瓶内部实时变色、脉动升腾的发光花露精华液（映射 (192,0) 64×64）！
	 * 坐标精确对齐 floral_extractor.json 两只烧瓶内部空腔：
	 * - 烧瓶 1（高烧瓶）：[2.25..4.95, 13.30..16.05, 3.25..5.95]
	 * - 烧瓶 2（圆肚瓶）：[2.45..5.15, 13.30..15.45, 9.65..12.35]
	 */
	public static final class ExtractorFlaskLiquidModel extends Model<VfxState> {
		private final ModelPart liquidTall;
		private final ModelPart liquidRound;

		public ExtractorFlaskLiquidModel(ModelPart root) {
			super(root, RenderTypes::entityTranslucent);
			this.liquidTall = root.getChild("liquid_tall");
			this.liquidRound = root.getChild("liquid_round");
		}

		public static LayerDefinition createLayerDefinition() {
			MeshDefinition mesh = new MeshDefinition();
			PartDefinition root = mesh.getRoot();

			// 基准坐标系 16 单位 = 1 方块（无需额外缩放，直接贴合方块模型！）
			root.addOrReplaceChild("liquid_tall",
					CubeListBuilder.create().texOffs(192, 0).addBox(-1.32F, 0.0F, -1.32F, 2.64F, 2.65F, 2.64F),
					PartPose.offset(3.60F, 13.30F, 4.60F)
			);
			root.addOrReplaceChild("liquid_round",
					CubeListBuilder.create().texOffs(192, 0).addBox(-1.32F, 0.0F, -1.32F, 2.64F, 2.15F, 2.64F),
					PartPose.offset(3.80F, 13.30F, 11.00F)
			);
			return LayerDefinition.create(mesh, 256, 256);
		}

		@Override
		public void setupAnim(VfxState state) {
			this.resetPose();
			float t = state.animTimeSec();
			if (state.active()) {
				float p = state.progress();
				float bubble1 = 0.06F * Mth.sin(t * 7.5F);
				float bubble2 = 0.06F * Mth.cos(t * 6.8F + 1.2F);
				this.liquidTall.yScale = Mth.clamp(0.45F + p * 0.50F + bubble1, 0.25F, 0.98F);
				this.liquidRound.yScale = Mth.clamp(0.88F - p * 0.35F + bubble2, 0.25F, 0.98F);
			} else {
				this.liquidTall.yScale = 0.54F + 0.03F * Mth.sin(t * 1.8F);
				this.liquidRound.yScale = 0.62F + 0.03F * Mth.cos(t * 1.6F);
			}
		}
	}
}
